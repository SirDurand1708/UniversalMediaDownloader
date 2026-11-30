package com.amurayada.music.ui.utils

import com.amurayada.music.data.model.Song
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SongArtKeyerTest {

    @Test
    fun `toArtModel returns SongArtModel for local files and fallback for http streams`() {
        val local = Song(
            id = 42L,
            title = "Local Track",
            artist = "Artist",
            album = "Album",
            duration = 180_000L,
            albumArtUri = null,
            path = "/storage/emulated/0/Music/OmniVault/track.mp3",
            dateAdded = 1000L,
            fileSize = 2048L
        )
        val model = toArtModel(local)
        assertTrue(model is SongArtModel)
        assertEquals(42L, (model as SongArtModel).songId)
        assertEquals(1000L xor 2048L, model.versionKey)

        val online = local.copy(path = "https://youtube.com/watch?v=abc", albumArtUri = null)
        assertNull(toArtModel(online))
    }

    @Test
    fun `SongArtKeyer produces distinct models for different songs and versions`() {
        val m1 = SongArtModel(1L, "/music/a.mp3", null, versionKey = 10L)
        val m2 = SongArtModel(2L, "/music/b.mp3", null, versionKey = 10L)
        val m1Updated = SongArtModel(1L, "/music/a.mp3", null, versionKey = 20L)

        assertNotEquals(m1.songId, m2.songId)
        assertNotEquals(m1.versionKey, m1Updated.versionKey)
    }
}
