package com.example.tripplan.presentation.carousel

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext

@Stable
class CarouselState(initialIndex: Int = 0) {
    var ratio by mutableFloatStateOf(initialIndex.coerceAtLeast(0).toFloat()); private set
    var settledIndex by mutableIntStateOf(initialIndex.coerceAtLeast(0)); private set
    var isScrollInProgress by mutableStateOf(false); private set
    val currentIndex: Int get() = floor(ratio).toInt()
    private var itemCount = Int.MAX_VALUE
    private var animation: Job? = null
    internal fun updateCount(count: Int) {
        itemCount = count.coerceAtLeast(0)
        val clamped = clampCarouselRatio(ratio, itemCount)
        if (clamped != ratio) { animation?.cancel(); ratio = clamped; isScrollInProgress = false }
        settledIndex = settledIndex.coerceIn(0, (itemCount - 1).coerceAtLeast(0))
    }
    internal fun dragBy(delta: Float) {
        animation?.cancel(); animation = null
        isScrollInProgress = true
        ratio = clampCarouselRatio(ratio + delta, itemCount)
    }
    fun scrollToItem(index: Int) {
        animation?.cancel(); animation = null
        ratio = clampCarouselRatio(index.toFloat(), itemCount)
        settledIndex = ratio.toInt(); isScrollInProgress = false
    }
    suspend fun animateScrollToItem(index: Int) {
        animation?.cancel()
        val job = currentCoroutineContext()[Job]
        animation = job
        val target = clampCarouselRatio(index.toFloat(), itemCount)
        isScrollInProgress = true
        try {
            Animatable(ratio).animateTo(target, spring()) { ratio = clampCarouselRatio(value, itemCount) }
            settledIndex = target.roundToInt()
        } finally {
            if (animation === job) { animation = null; isScrollInProgress = false }
        }
    }
    internal fun endDragTarget(velocityRatio: Float): Int = clampCarouselRatio(ratio + velocityRatio * 0.18f, itemCount).roundToInt()
    companion object {
        val Saver = Saver<CarouselState, Int>(save = { it.settledIndex }, restore = { CarouselState(it) })
    }
}

@Composable
fun rememberCarouselState(initialIndex: Int = 0): CarouselState = rememberSaveable(saver = CarouselState.Saver) { CarouselState(initialIndex) }
