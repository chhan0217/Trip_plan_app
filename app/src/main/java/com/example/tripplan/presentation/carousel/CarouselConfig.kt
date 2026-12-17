package com.example.tripplan.presentation.carousel

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class CarouselConfig(
    val cardWidth: Dp = 240.dp,
    val cardHeight: Dp = 360.dp,
    val previousPosition: Dp = (-90).dp,
    val nextPosition: Dp = 90.dp,
    val spacing: Dp = 30.dp,
    val dragPerCard: Dp = 240.dp,
    val backRotationY: Float = -45f,
    val backScale: Float = 0.85f,
    val cameraDistance: Float = 15f,
    val visibleBefore: Int = 3,
    val visibleAfter: Int = 7,
    val prefetch: Int = 1,
) {
    init {
        require(cardWidth > 0.dp && cardHeight > 0.dp && dragPerCard > 0.dp)
        require(backScale > 0f && cameraDistance > 0f && visibleBefore >= 0 && visibleAfter >= 0 && prefetch >= 0)
    }
}
