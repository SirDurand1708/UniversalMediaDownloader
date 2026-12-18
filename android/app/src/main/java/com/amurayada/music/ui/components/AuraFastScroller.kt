package com.amurayada.music.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amurayada.music.ui.theme.LocalAuraPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Barra flotante lateral de desplazamiento rápido estilo Aura/Lark Player.
 * Aparece suavemente al hacer scroll o arrastrar y se oculta tras inactividad
 * para no restar visibilidad al listado.
 */
@Composable
fun AuraFastScroller(
    listState: LazyListState,
    totalItems: Int,
    modifier: Modifier = Modifier,
    headerItemCount: Int = 0,
    minItemsToShow: Int = 15,
    enabled: Boolean = true,
    labelForIndex: ((Int) -> String?)? = null
) {
    if (!enabled || totalItems < minItemsToShow) return

    val palette = LocalAuraPalette.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var containerHeightPx by remember { mutableIntStateOf(0) }
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    var isVisible by remember { mutableStateOf(false) }
    var scrollJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

    val thumbHeightDp = 46.dp
    val thumbHeightPx = with(density) { thumbHeightDp.toPx() }
    val topPaddingPx = with(density) { 8.dp.toPx() }
    val bottomPaddingPx = with(density) { 12.dp.toPx() }

    // Mostrar al hacer scroll y ocultar tras 1.6s de inactividad
    LaunchedEffect(listState.isScrollInProgress, isDragging) {
        if (listState.isScrollInProgress || isDragging) {
            isVisible = true
        } else if (isVisible) {
            delay(1600)
            if (!listState.isScrollInProgress && !isDragging) {
                isVisible = false
            }
        }
    }

    val currentScrollFraction by remember(totalItems, headerItemCount) {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleCount = layoutInfo.visibleItemsInfo.size
            val maxFirstIndex = (totalItems - visibleCount.coerceAtLeast(1)).coerceAtLeast(1)
            val raw = (listState.firstVisibleItemIndex - headerItemCount).coerceAtLeast(0)
            (raw.toFloat() / maxFirstIndex.toFloat()).coerceIn(0f, 1f)
        }
    }

    val effectiveFraction = if (isDragging) dragFraction else currentScrollFraction
    val usableHeightPx = (containerHeightPx - thumbHeightPx - topPaddingPx - bottomPaddingPx).coerceAtLeast(1f)
    val thumbOffsetY = (topPaddingPx + effectiveFraction * usableHeightPx).roundToInt()

    val activeTargetIndex = remember(effectiveFraction, totalItems) {
        (effectiveFraction * (totalItems - 1)).roundToInt().coerceIn(0, (totalItems - 1).coerceAtLeast(0))
    }
    val bubbleLabel = remember(isDragging, activeTargetIndex, labelForIndex) {
        if (isDragging) labelForIndex?.invoke(activeTargetIndex) else null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { containerHeightPx = it.height }
    ) {
        AnimatedVisibility(
            visible = isVisible && containerHeightPx > 0,
            enter = fadeIn() + slideInHorizontally { it / 2 },
            exit = fadeOut() + slideOutHorizontally { it / 2 },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset { IntOffset(0, thumbOffsetY) }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(end = 4.dp)
            ) {
                // Burbuja discreta con letra o indicador al arrastrar
                if (!bubbleLabel.isNullOrBlank()) {
                    Surface(
                        color = palette.accent,
                        shape = RoundedCornerShape(12.dp),
                        shadowElevation = 6.dp
                    ) {
                        Text(
                            text = bubbleLabel,
                            color = palette.onAccent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                // Píldora compacta con icono "=" estilo Lark/Aura
                Surface(
                    color = if (isDragging) palette.accent.copy(alpha = 0.28f) else palette.cardBg.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp, topEnd = 10.dp, bottomEnd = 10.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isDragging) palette.accent else palette.border
                    ),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .width(28.dp)
                        .height(thumbHeightDp)
                        .pointerInput(totalItems, usableHeightPx, headerItemCount, listState) {
                            detectVerticalDragGestures(
                                onDragStart = {
                                    isDragging = true
                                    dragFraction = currentScrollFraction
                                },
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    val next = (dragFraction + dragAmount / usableHeightPx).coerceIn(0f, 1f)
                                    dragFraction = next
                                    val target = (next * (totalItems - 1)).roundToInt()
                                        .coerceIn(0, (totalItems - 1).coerceAtLeast(0))
                                    scrollJob?.cancel()
                                    scrollJob = scope.launch {
                                        listState.scrollToItem(target + headerItemCount)
                                    }
                                },
                                onDragEnd = { isDragging = false },
                                onDragCancel = { isDragging = false }
                            )
                        }
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val barColor = if (isDragging) palette.accent else palette.textSecondary.copy(alpha = 0.85f)
                        Box(
                            modifier = Modifier
                                .width(12.dp)
                                .height(2.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(barColor)
                        )
                        Box(
                            modifier = Modifier
                                .width(12.dp)
                                .height(2.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(barColor)
                        )
                    }
                }
            }
        }
    }
}
