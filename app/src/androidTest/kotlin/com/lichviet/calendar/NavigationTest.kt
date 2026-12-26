package com.lichviet.calendar

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class NavigationTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun switchesTabsAndSelectsDay() {
        compose.onNodeWithTag("solarDay").assertIsDisplayed()
        compose.onNodeWithTag("tab1").performClick()
        compose.onNodeWithTag("monthTitle").assertIsDisplayed()
        compose.onNodeWithTag("day-1").performClick()
        compose.onNodeWithTag("tab0").performClick()
        compose.onNodeWithTag("solarDay").assertIsDisplayed()
        compose.onNodeWithText("Can Chi và tiết khí").assertExists()
    }
}
