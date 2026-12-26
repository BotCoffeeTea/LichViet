package com.lichviet.calendar

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import java.time.LocalDate
import java.time.ZoneId

val VN_ZONE: ZoneId = ZoneId.of("Asia/Ho_Chi_Minh")

private val Light = lightColorScheme(
    primary = Color(0xFF00695C), primaryContainer = Color(0xFFB2DFDB),
    secondaryContainer = Color(0xFFCDE9E4), tertiary = Color(0xFFB3261E),
)
private val Dark = darkColorScheme(
    primary = Color(0xFF80CBC4), primaryContainer = Color(0xFF00504A),
    secondaryContainer = Color(0xFF244B47), tertiary = Color(0xFFFFB4AB),
)

@Composable
fun LichVietApp() {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light) {
        var tab by rememberSaveable { mutableIntStateOf(0) }
        // null = luôn bám theo hôm nay, kể cả khi qua ngày mới.
        var picked by rememberSaveable { mutableStateOf<Long?>(null) }
        val today = LocalDate.now(VN_ZONE)
        val selected = picked?.let(LocalDate::ofEpochDay) ?: today
        val select: (LocalDate) -> Unit = { picked = if (it == today) null else it.toEpochDay() }

        Scaffold(
            bottomBar = {
                NavigationBar {
                    listOf("Hôm nay" to "☀", "Lịch" to "▦").forEachIndexed { i, (label, icon) ->
                        NavigationBarItem(
                            selected = tab == i,
                            onClick = { tab = i },
                            icon = { Text(icon) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("tab$i"),
                        )
                    }
                }
            },
        ) { padding ->
            Box(Modifier.padding(padding)) {
                if (tab == 0) TodayScreen(selected, today, select)
                else CalendarScreen(selected, today, select)
            }
        }
    }
}
