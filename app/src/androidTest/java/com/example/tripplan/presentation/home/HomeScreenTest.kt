package com.example.tripplan.presentation.home

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.tripplan.presentation.create.ComposeTestActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComposeTestActivity>()

    @Test
    fun emptyState_displaysAddActionAndEmptyMessage() {
        composeRule.setContent {
            MaterialTheme { HomeScreenContent(uiState = HomeUiState(isLoading = false)) }
        }

        composeRule.onNodeWithContentDescription("새 여행 추가").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("여행 파일 가져오기").assertIsDisplayed()
        composeRule.onNodeWithText("예정되었거나 진행 중인 여행이 없습니다.").assertIsDisplayed()
    }

    @Test
    fun addTripFab_invokesAddAction() {
        var clicked = false
        composeRule.setContent {
            MaterialTheme {
                HomeScreenContent(
                    uiState = HomeUiState(isLoading = false),
                    onAddTripClick = { clicked = true },
                )
            }
        }

        composeRule.onNodeWithContentDescription("새 여행 추가").performClick()

        composeRule.runOnIdle { assertEquals(true, clicked) }
    }

    @Test
    fun tabs_showMatchingEmptyMessages() {
        composeRule.setContent {
            MaterialTheme { HomeScreenContent(uiState = HomeUiState(isLoading = false)) }
        }

        composeRule.onNodeWithText("작성 중").performClick()
        composeRule.onNodeWithText("작성 중인 여행 계획이 없습니다.").assertIsDisplayed()

        composeRule.onNodeWithText("지난 여행").performClick()
        composeRule.onNodeWithText("지난 여행이 없습니다.").assertIsDisplayed()
    }

    @Test
    fun tripCard_invokesSelectedTripId() {
        var selectedId: Long? = null
        composeRule.setContent {
            MaterialTheme {
                HomeScreenContent(
                    uiState = HomeUiState(
                        isLoading = false,
                        upcomingTrips = listOf(
                            HomeTripUiModel(7L, "제주 여행", "2026.11.09 - 2026.11.11", "제주")
                        ),
                    ),
                    onTripClick = { selectedId = it },
                )
            }
        }

        composeRule.onNodeWithText("제주 여행").performClick()

        composeRule.runOnIdle { assertEquals(7L, selectedId) }
    }

    @Test
    fun draftCard_invokesPlanningAction() {
        var selectedId: Long? = null
        composeRule.setContent {
            MaterialTheme {
                HomeScreenContent(
                    uiState = HomeUiState(
                        isLoading = false,
                        trips = listOf(
                            HomeTripUiModel(
                                9L,
                                "다낭 계획",
                                "2026.11.20 - 2026.11.23",
                                "다낭",
                                section = HomeTripSection.Draft,
                            )
                        ),
                    ),
                    onDraftTripClick = { selectedId = it },
                )
            }
        }

        composeRule.onNodeWithText("작성 중 1").performClick()
        composeRule.onNodeWithText("다낭 계획").performClick()

        composeRule.runOnIdle { assertEquals(9L, selectedId) }
    }

    @Test
    fun pastCard_showsDetailsAndInvokesSelectedTripId() {
        var selectedId: Long? = null
        composeRule.setContent {
            MaterialTheme {
                HomeScreenContent(
                    uiState = HomeUiState(
                        isLoading = false,
                        trips = listOf(
                            HomeTripUiModel(
                                id = 12L,
                                title = "지난 제주 여행",
                                dateText = "2026.07.21 - 2026.07.25",
                                placeText = "제주",
                                statusText = "여행 종료",
                                section = HomeTripSection.Past,
                            ),
                        ),
                    ),
                    onTripClick = { selectedId = it },
                )
            }
        }

        composeRule.onNodeWithText("지난 여행 1").performClick()
        composeRule.onNodeWithText("선셋").performClick()
        composeRule.onNodeWithText("나이트").performClick()
        composeRule.onNodeWithText("클래식").performClick()
        composeRule.onNodeWithText("지난 제주 여행").assertIsDisplayed()
        composeRule.onNodeWithText("2026.07.21 - 2026.07.25").assertIsDisplayed()
        composeRule.onNodeWithText("제주").assertIsDisplayed()
        composeRule.onNodeWithText("여행 종료").assertIsDisplayed()
        composeRule.onNodeWithText("지난 제주 여행").performClick()
        composeRule.runOnIdle { assertEquals(12L, selectedId) }
    }

    @Test
    fun pastCard_withoutPlace_remainsClickable() {
        var selectedId: Long? = null
        composeRule.setContent {
            MaterialTheme {
                HomeScreenContent(
                    uiState = HomeUiState(
                        isLoading = false,
                        trips = listOf(
                            HomeTripUiModel(
                                id = 13L,
                                title = "목적지 없는 여행",
                                dateText = "2026.01.01 - 2026.01.02",
                                placeText = "",
                                section = HomeTripSection.Past,
                            ),
                        ),
                    ),
                    onTripClick = { selectedId = it },
                )
            }
        }

        composeRule.onNodeWithText("지난 여행 1").performClick()
        composeRule.onNodeWithText("2026.01.01 - 2026.01.02").assertIsDisplayed()
        composeRule.onNodeWithText("목적지 없는 여행").performClick()
        composeRule.runOnIdle { assertEquals(13L, selectedId) }
    }

    @Test
    fun exchangeRateCard_showsSelectedRatesAndReferenceDate() {
        composeRule.setContent {
            MaterialTheme {
                HomeScreenContent(
                    uiState = HomeUiState(
                        isLoading = false,
                        exchangeRates = listOf(
                            HomeExchangeRateUiModel("USD", "미국 달러", 1, "1,466.8"),
                        ),
                        exchangeRateDateText = "2026.11.10 기준",
                    ),
                )
            }
        }

        composeRule.onNodeWithText("오늘의 환율").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("여행 도구").performClick()
        composeRule.onNodeWithText("오늘의 환율").assertIsDisplayed()
        composeRule.onNodeWithText("미국 달러").assertIsDisplayed()
        composeRule.onNodeWithText("1 USD = 1,466.8원").assertIsDisplayed()
        composeRule.onNodeWithText("2026.11.10 기준").assertIsDisplayed()
    }

    @Test
    fun currencySelector_invokesSelectionChange() {
        var selectedUnit: String? = null
        composeRule.setContent {
            MaterialTheme {
                HomeScreenContent(
                    uiState = HomeUiState(
                        isLoading = false,
                        availableCurrencies = listOf(
                            HomeExchangeRateUiModel("USD", "미국 달러", 1, "1,466.8"),
                            HomeExchangeRateUiModel("EUR", "유로", 1, "1,692.4"),
                        ),
                        selectedCurrencyUnits = setOf("USD"),
                        isCurrencySelectorVisible = true,
                    ),
                    onCurrencySelectionChanged = { unit, selected ->
                        if (selected) selectedUnit = unit
                    },
                )
            }
        }

        composeRule.onNodeWithText("유로 (EUR)").performClick()

        composeRule.runOnIdle { assertEquals("EUR", selectedUnit) }
    }
}
