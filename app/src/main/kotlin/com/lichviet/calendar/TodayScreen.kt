package com.lichviet.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lichviet.calendar.astrology.Astrology
import com.lichviet.calendar.events.CalendarEvent
import com.lichviet.calendar.events.EventRules
import com.lichviet.calendar.lunar.BRANCHES
import com.lichviet.calendar.lunar.ChineseHour
import com.lichviet.calendar.lunar.LunarCalendar
import com.lichviet.calendar.lunar.Traditions
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun TodayScreen(
    date: LocalDate,
    today: LocalDate,
    events: List<CalendarEvent>,
    birthYear: Int?,
    onSelect: (LocalDate) -> Unit,
    onEdit: (Long) -> Unit,
    onWeather: () -> Unit,
    onPrayers: () -> Unit,
) {
    val lunar = LunarCalendar.solarToLunar(date)
    val current by rememberUpdatedState(date)
    val colors = MaterialTheme.colorScheme
    val upcoming = remember(events, today) { EventRules.upcoming(events, today, 60).take(6) }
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
        // Thẻ ngày: luôn dùng nền đậm của màu chủ đạo nên chữ trắng đọc được ở cả hai chế độ.
        val base = if (colors.primaryContainer.red + colors.primaryContainer.green + colors.primaryContainer.blue < 1.5f) {
            colors.primaryContainer
        } else {
            colors.primary
        }
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(base, lerp(base, Color.Black, 0.3f))))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "${WEEKDAYS[date.dayOfWeek.value - 1]} · tháng ${date.monthValue}/${date.year}",
                color = Color.White,
            )
            Text(
                "${date.dayOfMonth}",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.testTag("solarDay"),
            )
            Text(
                "Âm lịch ${lunar.label()} · năm ${Traditions.yearGanzhi(lunar.year)}",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
            )
            EventRules.specialDays(date).forEach { Text(it, color = Color.White, fontWeight = FontWeight.Bold) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton({ onSelect(date.minusDays(1).clamped()) }) { Text("‹ Trước") }
            TextButton({ onSelect(today) }) { Text("Hôm nay") }
            TextButton({ onSelect(date.plusDays(1).clamped()) }) { Text("Sau ›") }
        }

        if (date == today) WeatherSummary(onWeather)

        InfoCard("Can Chi và tiết khí") {
            Row(Modifier.fillMaxWidth()) {
                Fact("Ngày", "${Traditions.dayGanzhi(date)}", Modifier.weight(1f))
                Fact("Tháng", "${Traditions.monthGanzhi(lunar)}", Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth()) {
                Fact("Năm", "${Traditions.yearGanzhi(lunar.year)}", Modifier.weight(1f))
                Fact("Tiết khí", Traditions.solarTerm(date), Modifier.weight(1f))
            }
            val dayGz = Traditions.dayGanzhi(date)
            Text("Tuổi hợp ngày: ${Astrology.compatibleWithDay(dayGz).joinToString { BRANCHES[it] }}")
            Text("Tuổi xung ngày: ${BRANCHES[Astrology.xung(dayGz.branch)]}")
            birthYear?.let {
                val relation = Astrology.relation(Traditions.yearGanzhi(it).branch, dayGz.branch)
                Text("Với tuổi của bạn: ${relation.label}", fontWeight = FontWeight.Bold)
            }
        }

        InfoCard("Giờ hoàng đạo") {
            val hours = Traditions.hours(date)
            val nowBranch = Traditions.hourBranch(LocalTime.now(VN_ZONE).hour)
            if (date == today) {
                val now = hours[nowBranch]
                val next = (1..11).map { hours[(nowBranch + it) % 12] }.first { it.auspicious }
                Text("Bây giờ: giờ ${now.name} (${if (now.auspicious) "hoàng đạo" else "hắc đạo"})")
                Text("Giờ tốt kế tiếp: ${next.name}, từ ${next.startHour}h", color = colors.onSurfaceVariant)
            }
            hours.chunked(3).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { HourCell(it, date == today && it.branch == nowBranch, Modifier.weight(1f)) }
                }
            }
            Text("Ô tô màu là giờ hoàng đạo.", style = MaterialTheme.typography.bodySmall)
        }

        InfoCard("Sắp tới") {
            upcoming.forEach { item -> OccurrenceRow(item, today, item.eventId?.let { id -> { onEdit(id) } }) }
            TextButton({ onEdit(0) }) { Text("+ Thêm sự kiện") }
        }

        InfoCard("Văn khấn") {
            TextButton(onPrayers, Modifier.testTag("openPrayers")) { Text("Xem các bài văn khấn ›") }
        }
    }
}

/** Chỉ hiện số liệu đã tải trong vòng 3 giờ; cũ hơn thì mời mở tab Thời tiết. */
@Composable
private fun WeatherSummary(onOpen: () -> Unit) {
    val context = LocalContext.current
    val store = remember { WeatherStore(context) }
    val place = store.place
    val fresh = System.currentTimeMillis() - store.updatedAt < 3 * 3_600_000
    val forecast = remember { store.cached() }.takeIf { fresh }
    InfoCard("Thời tiết") {
        if (place != null && forecast != null) {
            val (icon, text) = weatherText(forecast.code)
            Text("$icon ${forecast.temp}° · $text · ${place.name}")
            forecast.aqi?.let { Text("AQI $it · ${aqiText(it)}") }
        }
        TextButton(onOpen) { Text("Xem thời tiết ›") }
    }
}

@Composable
private fun Fact(label: String, value: String, modifier: Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun HourCell(hour: ChineseHour, now: Boolean, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (hour.auspicious) colors.secondaryContainer else Color.Transparent)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            if (now) "● ${hour.name}" else hour.name,
            fontWeight = if (hour.auspicious) FontWeight.Bold else FontWeight.Normal,
        )
        Text("${hour.startHour}h–${hour.endHour}h", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
    }
}
