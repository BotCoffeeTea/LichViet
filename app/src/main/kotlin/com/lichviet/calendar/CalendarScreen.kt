package com.lichviet.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lichviet.calendar.lunar.LunarCalendar
import com.lichviet.calendar.lunar.Traditions
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun CalendarScreen(selected: LocalDate, today: LocalDate, onSelect: (LocalDate) -> Unit) {
    val month = YearMonth.from(selected)
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(8.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            TextButton({ onSelect(selected.minusMonths(1).clamped()) }) { Text("‹ Trước") }
            Text(
                "Tháng ${month.monthValue}/${month.year}",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.testTag("monthTitle"),
            )
            TextButton({ onSelect(selected.plusMonths(1).clamped()) }) { Text("Sau ›") }
        }
        TextButton({ onSelect(today) }) { Text("Về hôm nay") }
        Row(Modifier.fillMaxWidth()) {
            listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN").forEach {
                Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
            }
        }
        val blanks = month.atDay(1).dayOfWeek.value - 1
        val cells = List(blanks) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
        cells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { date ->
                    if (date == null) Spacer(Modifier.weight(1f))
                    else DayCell(date, date == selected, date == today, Modifier.weight(1f)) { onSelect(date) }
                }
                repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        val lunar = LunarCalendar.solarToLunar(selected)
        Column(Modifier.padding(8.dp)) {
            InfoCard("${selected.dayOfMonth}/${selected.monthValue}/${selected.year}") {
                Text("Âm lịch ${lunar.label()} năm ${Traditions.yearGanzhi(lunar.year)}")
                Text("Ngày ${Traditions.dayGanzhi(selected)}", color = colors.primary)
                Traditions.holidays(selected, lunar).forEach { Text(it) }
            }
        }
    }
}

@Composable
private fun DayCell(date: LocalDate, selected: Boolean, today: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val lunar = LunarCalendar.solarToLunar(date)
    val colors = MaterialTheme.colorScheme
    val holiday = Traditions.holidays(date, lunar).isNotEmpty()
    val special = lunar.day == 1 || lunar.day == 15
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier
            .padding(2.dp)
            .heightIn(min = 52.dp)
            .clip(shape)
            .background(if (selected) colors.primaryContainer else Color.Transparent)
            .border(1.dp, if (today) colors.primary else Color.Transparent, shape)
            .clickable(onClick = onClick)
            .testTag("day-${date.dayOfMonth}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            "${date.dayOfMonth}${if (holiday) "•" else ""}",
            color = if (holiday || date.dayOfWeek.value == 7) colors.tertiary else colors.onSurface,
        )
        Text(
            if (lunar.day == 1) lunar.label().substringBefore(" ") else "${lunar.day}",
            style = MaterialTheme.typography.labelSmall,
            color = if (special) colors.tertiary else colors.onSurfaceVariant,
            fontWeight = if (special) FontWeight.Bold else FontWeight.Normal,
        )
    }
}
