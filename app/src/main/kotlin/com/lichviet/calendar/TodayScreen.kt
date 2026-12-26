package com.lichviet.calendar

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lichviet.calendar.lunar.LunarCalendar
import com.lichviet.calendar.lunar.LunarDate
import com.lichviet.calendar.lunar.Traditions
import java.time.LocalDate
import java.time.LocalTime

val WEEKDAYS = listOf("Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy", "Chủ nhật")

fun LunarDate.label() = "$day/$month${if (leap) " (nhuận)" else ""}"

@Composable
fun TodayScreen(date: LocalDate, today: LocalDate, onSelect: (LocalDate) -> Unit) {
    val lunar = LunarCalendar.solarToLunar(date)
    val current by rememberUpdatedState(date)
    Column(
        Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                var drag = 0f
                detectHorizontalDragGestures(
                    onDragStart = { drag = 0f },
                    onDragEnd = {
                        if (drag > 100) onSelect(current.minusDays(1).clamped())
                        if (drag < -100) onSelect(current.plusDays(1).clamped())
                    },
                ) { _, amount -> drag += amount }
            }
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        InfoCard {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(WEEKDAYS[date.dayOfWeek.value - 1], style = MaterialTheme.typography.titleLarge)
                Text(
                    "${date.dayOfMonth}",
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("solarDay"),
                )
                Text("Tháng ${date.monthValue} năm ${date.year}")
                Text(
                    "Âm lịch: ngày ${lunar.label()} năm ${Traditions.yearGanzhi(lunar.year)}",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton({ onSelect(date.minusDays(1).clamped()) }) { Text("‹ Trước") }
                TextButton({ onSelect(today) }) { Text("Hôm nay") }
                TextButton({ onSelect(date.plusDays(1).clamped()) }) { Text("Sau ›") }
            }
        }
        InfoCard("Can Chi và tiết khí") {
            Text("Ngày ${Traditions.dayGanzhi(date)}")
            Text("Tháng ${Traditions.monthGanzhi(lunar)}")
            Text("Năm ${Traditions.yearGanzhi(lunar.year)}")
            Text("Tiết khí: ${Traditions.solarTerm(date)}")
        }
        Traditions.holidays(date, lunar).takeIf { it.isNotEmpty() }?.let { names ->
            InfoCard("Ngày lễ") { names.forEach { Text(it) } }
        }
        InfoCard("Giờ hoàng đạo") {
            val nowBranch = Traditions.hourBranch(LocalTime.now(VN_ZONE).hour)
            Traditions.hours(date).forEach { hour ->
                val now = date == today && hour.branch == nowBranch
                Text(
                    "Giờ ${hour.name} (${hour.startHour}h–${hour.endHour}h): " +
                        (if (hour.auspicious) "Hoàng đạo" else "Hắc đạo") +
                        (if (now) "  ← hiện tại" else ""),
                    fontWeight = if (hour.auspicious) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }
        Text(
            "Phiên bản ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) · " +
                "${BuildConfig.BUILD_TYPE} · ${BuildConfig.COMMIT} · ${BuildConfig.BUILD_DATE}",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

private val FIRST_DAY = LocalDate.of(LunarCalendar.SUPPORTED_YEARS.first, 1, 1)
private val LAST_DAY = LocalDate.of(LunarCalendar.SUPPORTED_YEARS.last, 12, 31)

fun LocalDate.clamped(): LocalDate = coerceIn(FIRST_DAY, LAST_DAY)

@Composable
fun InfoCard(title: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            title?.let { Text(it, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            content()
        }
    }
}
