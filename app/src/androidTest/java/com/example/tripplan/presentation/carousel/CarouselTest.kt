package com.example.tripplan.presentation.carousel

import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.click
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CarouselTest {
    @get:Rule val compose = createComposeRule()

    @Test fun swipeSnapsAndTapSelectsVisibleCard() {
        lateinit var state: CarouselState
        var clicked = -1
        compose.setContent {
            state = rememberCarouselState()
            ThreeDCardCarousel((0..4).toList(), state, key = { it }, modifier = Modifier.testTag("carousel"), onCardClick = { index, _ -> clicked = index }) { Text("카드 $it") }
        }
        compose.onNodeWithTag("carousel").performTouchInput { swipeLeft(startX = width * .7f, endX = width * .3f, durationMillis = 1200) }
        compose.waitForIdle()
        compose.runOnIdle { assertEquals(1, state.settledIndex) }
        compose.onNodeWithTag("carousel").performTouchInput { click(center) }
        compose.runOnIdle { assertEquals(1, clicked) }
    }

    @Test fun focusedCardWinsOverPreviouslyViewedCards() {
        lateinit var state: CarouselState
        var clicked = -1
        compose.setContent {
            state = rememberCarouselState()
            ThreeDCardCarousel((0..3).toList(), state, key = { it }, modifier = Modifier.testTag("carousel"), onCardClick = { index, _ -> clicked = index }) { Text("카드 $it") }
        }
        for (index in 0..3) {
            compose.runOnIdle { state.scrollToItem(index) }
            compose.onNodeWithTag("carousel").performTouchInput { click(center) }
            compose.runOnIdle { assertEquals(index, clicked) }
        }
    }
}
