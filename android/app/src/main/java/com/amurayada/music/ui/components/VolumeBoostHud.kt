package com.amurayada.music.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeMute
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amurayada.music.R
import com.amurayada.music.ui.theme.LocalAuraPalette
import kotlin.math.roundToInt

@Composable
fun VolumeBoostHud(
    visible: Boolean,
    percent: Int,
    onPercentChange: (Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAuraPalette.current
    val amberText = if (palette.isDark) Color(0xFFFFB300) else Color(0xFFD97706)
    val activeColor = when {
        percent > 200 -> Color(0xFFFF5252)
        percent > 100 -> amberText
        else -> palette.accent
    }
    val icon = when {
        percent <= 0 -> Icons.AutoMirrored.Rounded.VolumeMute
        percent <= 50 -> Icons.AutoMirrored.Rounded.VolumeDown
        percent <= 100 -> Icons.AutoMirrored.Rounded.VolumeUp
        else -> Icons.Rounded.GraphicEq
    }

    val clampedPercent = percent.coerceIn(0, 300)
    val animatedFraction by animateFloatAsState(
        targetValue = clampedPercent / 300f,
        animationSpec = tween(durationMillis = 90),
        label = "volumeHudFraction"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(150)) + slideInVertically(tween(180)) { -it / 2 },
            exit = fadeOut(tween(140)) + slideOutVertically(tween(160)) { -it / 2 }
        ) {
            Surface(
                color = palette.cardBg.copy(alpha = 0.94f),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(
                    1.dp,
                    if (percent > 100) activeColor.copy(alpha = 0.55f) else palette.border
                ),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 380.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Cabecera compacta: icono + título + pill de porcentaje + cerrar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(activeColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = "Volumen",
                                    tint = activeColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = if (percent > 100) {
                                    stringResource(R.string.super_volume_title)
                                } else {
                                    stringResource(R.string.volume_title)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (percent > 100) activeColor else palette.textPrimary,
                                letterSpacing = 0.6.sp
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = activeColor.copy(alpha = 0.16f),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = "$clampedPercent%",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = activeColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(palette.textPrimary.copy(alpha = 0.08f))
                                    .clickable { onDismiss() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.close_label),
                                    tint = palette.textSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    // Barra continua redondeada (sin thumb vertical grueso)
                    var trackWidthPx by remember { mutableIntStateOf(1) }
                    val currentOnPercentChange by rememberUpdatedState(onPercentChange)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .onSizeChanged { trackWidthPx = it.width.coerceAtLeast(1) }
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    val ratio = (offset.x / trackWidthPx.toFloat()).coerceIn(0f, 1f)
                                    currentOnPercentChange((ratio * 300f).roundToInt().coerceIn(0, 300))
                                }
                            }
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures { change, _ ->
                                    change.consume()
                                    val ratio = (change.position.x / trackWidthPx.toFloat()).coerceIn(0f, 1f)
                                    currentOnPercentChange((ratio * 300f).roundToInt().coerceIn(0, 300))
                                }
                            },
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(palette.trackBg)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(animatedFraction.coerceIn(0f, 1f))
                                    .clip(CircleShape)
                                    .background(activeColor)
                            )
                        }
                    }

                    // Chips cápsula de acceso rápido (100% / 200% / 300%)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(100, 200, 300).forEach { preset ->
                            val selected = (preset == 100 && clampedPercent in 95..105) ||
                                (preset == 200 && clampedPercent in 195..205) ||
                                (preset == 300 && clampedPercent >= 295)
                            val presetColor = when (preset) {
                                200 -> Color(0xFFFFB300)
                                300 -> Color(0xFFFF5252)
                                else -> palette.accent
                            }
                            val selectedTextColor = when (preset) {
                                300 -> Color.White
                                200 -> Color.Black
                                else -> palette.onAccent
                            }
                            Surface(
                                onClick = { onPercentChange(preset) },
                                shape = CircleShape,
                                color = if (selected) presetColor else palette.chipUnselectedBg,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) presetColor else palette.chipUnselectedBorder
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "$preset%",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) selectedTextColor else palette.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
