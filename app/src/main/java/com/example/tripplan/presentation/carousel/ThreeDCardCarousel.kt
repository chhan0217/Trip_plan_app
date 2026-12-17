package com.example.tripplan.presentation.carousel

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.zIndex
import kotlin.math.floor
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
fun <T> ThreeDCardCarousel(
    items: List<T>,
    state: CarouselState,
    key: (T) -> Any,
    modifier: Modifier = Modifier,
    config: CarouselConfig = CarouselConfig(),
    onCardClick: (Int, T) -> Unit = { _, _ -> },
    onSettledIndexChanged: (Int) -> Unit = {},
    spineContent: (@Composable (T) -> Unit)? = null,
    cardContent: @Composable (T) -> Unit,
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val dragPx = with(density) { config.dragPerCard.toPx() }
    val geometry = remember(config, density) { with(density) {
        CarouselGeometry(config.previousPosition.toPx(), config.nextPosition.toPx(), config.spacing.toPx(), config.backRotationY, config.backScale)
    } }
    val range by remember(state, items.size, config) { derivedStateOf {
        val focus = floor(state.ratio).toInt()
        val first = (focus - config.visibleBefore - config.prefetch).coerceAtLeast(0)
        val last = (focus + config.visibleAfter + config.prefetch).coerceAtMost(items.lastIndex)
        if (last < first) IntRange.EMPTY else first..last
    } }
    val frontIndex by remember(state) { derivedStateOf { state.ratio.roundToInt() } }
    LaunchedEffect(items.size) { state.updateCount(items.size) }
    LaunchedEffect(state.settledIndex, items.size) { if (items.isNotEmpty()) onSettledIndexChanged(state.settledIndex.coerceIn(items.indices)) }
    BoxWithConstraints(modifier = modifier.fillMaxWidth().height(config.cardHeight)) {
        val width = with(density) { config.cardWidth.toPx() }
        val height = with(density) { config.cardHeight.toPx() }
        val centerX = with(density) { maxWidth.toPx() / 2f }
        val centerY = height / 2f
        Box(Modifier.matchParentSize()
            .pointerInput(items, config, state, centerX, range, frontIndex, onCardClick) {
                detectTapGestures { tap ->
                    for (index in range.sortedByDescending { calculateCardLayer(it, frontIndex) }) {
                        val transform = calculateCardTransform(index, state.ratio, geometry)
                        if (calculateHitTest(tap.x, tap.y, centerX, centerY, width, height, transform)) {
                            onCardClick(index, items[index]); break
                        }
                    }
                }
            }
            .draggable(orientation = Orientation.Horizontal,
                state = rememberDraggableState { delta -> state.dragBy(-delta / dragPx) },
                onDragStarted = { state.dragBy(0f) },
                onDragStopped = { velocity -> scope.launch { state.animateScrollToItem(state.endDragTarget(-velocity / dragPx)) } },
            ), contentAlignment = Alignment.Center) {
            for (index in range) {
                val item = items[index]
                key(key(item)) {
                    Box(Modifier.size(config.cardWidth, config.cardHeight)
                        .zIndex(calculateCardLayer(index, frontIndex))
                        .graphicsLayer {
                            val ratio = state.ratio
                            translationX = calculateTranslationX(index, ratio, geometry)
                            scaleX = calculateScale(index, ratio, geometry)
                            scaleY = scaleX
                            cameraDistance = config.cameraDistance * density.density
                        }
                        .semantics { onClick { onCardClick(index, item); true } }) {
                        Box(Modifier.matchParentSize().graphicsLayer {
                            val angle = calculateRotationY(index, state.ratio, geometry)
                            rotationY = angle
                            cameraDistance = config.cameraDistance * density.density
                            if (spineContent != null) alpha = (1f - abs(angle) / abs(config.backRotationY).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
                        }) { cardContent(item) }
                        if (spineContent != null) {
                            Box(Modifier.matchParentSize().graphicsLayer {
                                alpha = (abs(calculateRotationY(index, state.ratio, geometry)) / abs(config.backRotationY).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
                            }, contentAlignment = Alignment.Center) { spineContent(item) }
                        }
                    }
                }
            }
        }
    }
}
