package com.amurayada.music.ui.utils

import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.MediaStore
import coil.ImageLoader
import coil.decode.DataSource
import coil.decode.ImageSource
import coil.fetch.FetchResult
import coil.fetch.Fetcher
import coil.fetch.SourceResult
import coil.key.Keyer
import coil.request.Options
import coil.size.pxOrElse
import com.amurayada.music.data.model.Song
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import okio.Buffer
import java.io.ByteArrayOutputStream
import java.io.File

data class SongArtModel(
    val songId: Long,
    val path: String,
    val fallbackUri: Uri?,
    val versionKey: Long = 0L
)

fun toArtModel(song: Song): Any? {
    val isLocalFile = song.path.isNotBlank() &&
        !song.path.startsWith("http://", ignoreCase = true) &&
        !song.path.startsWith("https://", ignoreCase = true)
    return if (isLocalFile && (song.id > 0L || song.path.startsWith("/"))) {
        SongArtModel(
            songId = song.id,
            path = song.path,
            fallbackUri = song.albumArtUri,
            versionKey = song.dateAdded xor song.fileSize
        )
    } else {
        song.albumArtUri
    }
}

class SongArtKeyer : Keyer<SongArtModel> {
    override fun key(data: SongArtModel, options: Options): String {
        val w = options.size.width.pxOrElse { 0 }
        val h = options.size.height.pxOrElse { 0 }
        return "song_art_${data.songId}_${data.path.hashCode()}_${data.versionKey}_${w}x${h}"
    }
}

class SongArtFetcher(
    private val context: Context,
    private val data: SongArtModel,
    private val options: Options
) : Fetcher {

    companion object {
        // Limita extracciones nativas simultáneas durante scroll rápido
        private val artSemaphore = Semaphore(3)
    }

    override suspend fun fetch(): FetchResult? {
        val embedded = artSemaphore.withPermit {
            extractEmbeddedArt()
        }
        if (embedded != null && embedded.isNotEmpty()) {
            val downsampled = downsampleIfNeeded(embedded)
            return SourceResult(
                source = ImageSource(Buffer().write(downsampled), context),
                mimeType = "image/jpeg",
                dataSource = DataSource.DISK
            )
        }

        val fallback = data.fallbackUri ?: return null
        return try {
            val scheme = fallback.scheme?.lowercase()
            val (bytes, sourceType) = if (scheme == "http" || scheme == "https") {
                val conn = java.net.URL(fallback.toString()).openConnection() as java.net.HttpURLConnection
                conn.connectTimeout = 5000
                conn.readTimeout = 5000
                val downloaded = try {
                    if (conn.responseCode in 200..299) {
                        conn.inputStream.use { it.readBytes() }
                    } else null
                } finally {
                    conn.disconnect()
                }
                downloaded to DataSource.NETWORK
            } else {
                val localBytes = context.contentResolver.openInputStream(fallback)?.use { it.readBytes() }
                localBytes to DataSource.DISK
            }
            if (bytes != null && bytes.isNotEmpty()) {
                val downsampled = downsampleIfNeeded(bytes)
                SourceResult(
                    source = ImageSource(Buffer().write(downsampled), context),
                    mimeType = if (sourceType == DataSource.NETWORK) "image/jpeg" else (context.contentResolver.getType(fallback) ?: "image/jpeg"),
                    dataSource = sourceType
                )
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun downsampleIfNeeded(rawBytes: ByteArray): ByteArray {
        val targetW = options.size.width.pxOrElse { 512 }.coerceIn(64, 1024)
        val targetH = options.size.height.pxOrElse { 512 }.coerceIn(64, 1024)
        return try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, boundsOpts)
            val srcW = boundsOpts.outWidth
            val srcH = boundsOpts.outHeight
            if (srcW <= 0 || srcH <= 0 || (srcW <= targetW * 2 && srcH <= targetH * 2)) {
                return rawBytes
            }
            var sampleSize = 1
            while ((srcW / (sampleSize * 2)) >= targetW && (srcH / (sampleSize * 2)) >= targetH) {
                sampleSize *= 2
            }
            if (sampleSize <= 1) return rawBytes
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            val bmp = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts) ?: return rawBytes
            try {
                ByteArrayOutputStream().use { out ->
                    bmp.compress(Bitmap.CompressFormat.JPEG, 88, out)
                    out.toByteArray()
                }
            } finally {
                bmp.recycle()
            }
        } catch (_: Exception) {
            rawBytes
        }
    }

    private fun extractEmbeddedArt(): ByteArray? {
        val retriever = MediaMetadataRetriever()
        return try {
            val file = if (!data.path.startsWith("content://")) File(data.path) else null
            when {
                data.path.startsWith("content://") -> {
                    retriever.setDataSource(context, Uri.parse(data.path))
                }
                file != null && file.exists() && file.canRead() -> {
                    retriever.setDataSource(file.absolutePath)
                }
                data.songId > 0L -> {
                    val contentUri = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        data.songId
                    )
                    retriever.setDataSource(context, contentUri)
                }
                else -> return null
            }
            retriever.embeddedPicture
        } catch (_: Exception) {
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {}
        }
    }

    class Factory(private val context: Context) : Fetcher.Factory<SongArtModel> {
        override fun create(data: SongArtModel, options: Options, imageLoader: ImageLoader): Fetcher {
            return SongArtFetcher(context.applicationContext, data, options)
        }
    }
}
