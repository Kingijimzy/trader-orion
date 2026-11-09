package com.orion.trader

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class OrionNavigationTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun chatHomeIsVisible() {
        compose.onNodeWithText("Hello, Trader").assertIsDisplayed()
        compose.onNodeWithText("Ask Orion anything…").assertIsDisplayed()
    }

    @Test fun drawerOpensAndShowsTradingPages() {
        compose.onNodeWithContentDescription("Open menu").performClick()
        compose.onNodeWithText("Trading desk").assertIsDisplayed()
        compose.onNodeWithText("Options lab").assertIsDisplayed()
    }

    @Test fun tradingDeskShowsPaperModeData() {
        compose.onNodeWithContentDescription("Open menu").performClick()
        compose.onNodeWithText("Trading desk").performClick()
        compose.onNodeWithText("Trading desk").assertIsDisplayed()
        compose.onNodeWithText("Equity curve · simulated").assertIsDisplayed()
    }
}
