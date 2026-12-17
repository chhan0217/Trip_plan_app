package com.example.tripplan.presentation.carousel

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor

data class CardTransform(val translationX: Float, val rotationY: Float, val scale: Float)

/** All distances supplied to these functions use the same unit, normally pixels. */
data class CarouselGeometry(val previous: Float, val next: Float, val spacing: Float, val angle: Float, val backScale: Float)

private fun position(index: Int, geometry: CarouselGeometry): Float = when {
    index < 0 -> geometry.previous + (index + 1) * geometry.spacing
    index == 0 -> 0f
    else -> geometry.next + (index - 1) * geometry.spacing
}
private fun lerp(a: Float, b: Float, fraction: Float) = a + (b - a) * fraction
fun calculateTranslationX(index: Int, ratio: Float, geometry: CarouselGeometry): Float {
    val focus = floor(ratio).toInt()
    val relative = index - focus
    return lerp(position(relative, geometry), position(relative - 1, geometry), ratio - focus)
}
fun calculateRotationY(index: Int, ratio: Float, geometry: CarouselGeometry): Float {
    val focus = floor(ratio).toInt()
    val relative = index - focus
    fun angle(i: Int) = if (i == 0) 0f else geometry.angle
    return lerp(angle(relative), angle(relative - 1), ratio - focus)
}
fun calculateScale(index: Int, ratio: Float, geometry: CarouselGeometry): Float {
    val focus = floor(ratio).toInt()
    val relative = index - focus
    fun scale(i: Int) = if (i == 0) 1f else geometry.backScale
    return lerp(scale(relative), scale(relative - 1), ratio - focus)
}
fun calculateCardTransform(index: Int, ratio: Float, geometry: CarouselGeometry) = CardTransform(
    calculateTranslationX(index, ratio, geometry), calculateRotationY(index, ratio, geometry), calculateScale(index, ratio, geometry),
)
fun calculateHitTest(x: Float, y: Float, centerX: Float, centerY: Float, width: Float, height: Float, transform: CardTransform): Boolean {
    val halfWidth = width * transform.scale * abs(cos(Math.toRadians(transform.rotationY.toDouble())).toFloat()) / 2f
    val halfHeight = height * transform.scale / 2f
    return abs(x - centerX - transform.translationX) <= halfWidth && abs(y - centerY) <= halfHeight
}
fun clampCarouselRatio(ratio: Float, count: Int) = ratio.coerceIn(0f, (count - 1).coerceAtLeast(0).toFloat())

/** The card closest to the current focus is drawn and hit-tested first. */
fun calculateCardLayer(index: Int, focusedIndex: Int): Float = -abs(index - focusedIndex).toFloat() - index * 0.00001f
