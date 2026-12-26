package com.lichviet.calendar

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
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

    @Test fun createsAndDeletesEvent() {
        val title = "Giỗ kiểm thử"
        compose.onNodeWithTag("tab3").performClick()
        compose.onNodeWithTag("addEvent").performClick()
        compose.onNodeWithTag("eventTitle").performTextInput(title)
        compose.onNodeWithTag("saveEvent").performClick()
        compose.waitForIdle()
        // Android 13+: hộp giải thích quyền thông báo hiện ra trước.
        if (compose.onAllNodesWithText("Để sau").fetchSemanticsNodes().isNotEmpty()) {
            compose.onNodeWithText("Để sau").performClick()
        }
        compose.waitUntil(5_000) { compose.onAllNodesWithText(title).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText(title).performClick()
        compose.onNodeWithText("Xóa sự kiện").performScrollTo().performClick()
        compose.onNodeWithText("Xóa").performClick()
        compose.waitUntil(5_000) { compose.onAllNodesWithText(title).fetchSemanticsNodes().isEmpty() }
    }

    @Test fun changesAccentColor() {
        compose.onNodeWithTag("tab4").performClick()
        compose.onNodeWithTag("color0").performClick()
        compose.onNodeWithTag("color5").performClick()
        compose.onNodeWithText("Màu chủ đạo").assertExists()
    }

    @Test fun showsWeatherPickerAndPrayers() {
        compose.onNodeWithTag("openPrayers").performScrollTo().performClick()
        compose.onNodeWithTag("prayerSearch").performTextInput("gio")
        compose.onNodeWithText("Ngày giỗ").performClick()
        compose.onNodeWithText("Sao chép").assertExists()
        compose.onNodeWithText("‹ Quay lại").performClick()
        compose.onNodeWithText("‹ Quay lại").performClick()
        compose.onNodeWithTag("tab2").performClick()
        compose.onNodeWithTag("pickPlace").assertExists()
    }

    @Test fun savesBirthYear() {
        compose.onNodeWithTag("tab4").performClick()
        compose.onNodeWithText("Năm sinh âm").performScrollTo().performClick()
        compose.onNodeWithTag("birthYear").performScrollTo().performTextReplacement("1990")
        compose.onNodeWithTag("saveBirth").performScrollTo().performClick()
        compose.onNodeWithText("Tuổi Canh Ngọ (Ngựa)").assertExists()
    }
}
