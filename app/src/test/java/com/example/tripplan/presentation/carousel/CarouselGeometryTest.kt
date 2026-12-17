package com.example.tripplan.presentation.carousel

import org.junit.Assert.*
import org.junit.Test

class CarouselGeometryTest {
    private val geometry = CarouselGeometry(-90f, 90f, 30f, -45f, .85f)
    private fun close(expected: Float, actual: Float) = assertEquals(expected, actual, .001f)
    @Test fun transformsInterpolate() {
        close(0f, calculateTranslationX(0, 0f, geometry))
        close(45f, calculateTranslationX(1, .5f, geometry))
        close(-22.5f, calculateRotationY(1, .5f, geometry))
        close(.925f, calculateScale(1, .5f, geometry))
        close(0f, calculateTranslationX(1, 1f, geometry))
        close(-27f, calculateTranslationX(2, 2.3f, geometry))
    }
    @Test fun boundariesAreContinuous() {
        for (index in 0..5) {
            val left = calculateCardTransform(index, .99999f, geometry)
            val right = calculateCardTransform(index, 1f, geometry)
            assertEquals(left.translationX, right.translationX, .01f)
            assertEquals(left.rotationY, right.rotationY, .01f)
            assertEquals(left.scale, right.scale, .01f)
        }
    }
    @Test fun hitTestAndClamping() {
        val front = calculateCardTransform(0, 0f, geometry)
        val back = calculateCardTransform(1, 0f, geometry)
        assertTrue(calculateHitTest(0f, 0f, 0f, 0f, 240f, 360f, front))
        assertTrue(calculateHitTest(80f, 0f, 0f, 0f, 240f, 360f, back))
        assertFalse(calculateHitTest(500f, 500f, 0f, 0f, 240f, 360f, front))
        close(0f, clampCarouselRatio(2f, 0))
        close(0f, clampCarouselRatio(-1f, 1))
        close(2f, clampCarouselRatio(8f, 3))
    }
    @Test fun countReductionClampsState() {
        val state = CarouselState(4)
        state.updateCount(2)
        assertEquals(1, state.currentIndex)
        assertEquals(1, state.settledIndex)
        state.updateCount(0)
        assertEquals(0, state.currentIndex)
    }
    @Test fun focusedCardIsAbovePastAndFutureCards() {
        for (focus in 0..3) {
            for (index in 0..3) {
                if (index != focus) assertTrue(calculateCardLayer(focus, focus) > calculateCardLayer(index, focus))
            }
        }
    }
}
