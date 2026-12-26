package com.lichviet.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lichviet.calendar.events.Occurrence
import com.lichviet.calendar.lunar.LunarCalendar
import com.lichviet.calendar.lunar.LunarDate
import java.time.LocalDate
import java.time.temporal.ChronoUnit

val WEEKDAYS = listOf("Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy", "Chủ nhật")

fun LunarDate.label() = "$day/$month${if (leap) " (nhuận)" else ""}"

fun LocalDate.full() = "${WEEKDAYS[dayOfWeek.value - 1]}, $dayOfMonth/$monthValue/$year"

private val FIRST_DAY = LocalDate.of(LunarCalendar.SUPPORTED_YEARS.first, 1, 1)
private val LAST_DAY = LocalDate.of(LunarCalendar.SUPPORTED_YEARS.last, 12, 31)

fun LocalDate.clamped(): LocalDate = coerceIn(FIRST_DAY, LAST_DAY)

@Composable
fun InfoCard(title: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            title?.let { Text(it, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
            content()
        }
    }
}

/** Một dòng sự kiện: ô ngày, tên và số ngày còn lại. */
@Composable
fun OccurrenceRow(item: Occurrence, today: LocalDate, onOpen: (() -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onOpen != null) Modifier.clickable(onClick = onOpen) else Modifier)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(colors.secondaryContainer)
                .widthIn(min = 48.dp)
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("${item.date.dayOfMonth}", fontWeight = FontWeight.Bold)
            Text("Th${item.date.monthValue}", style = MaterialTheme.typography.labelSmall)
        }
        Column(Modifier.weight(1f)) {
            Text(item.title, fontWeight = FontWeight.SemiBold)
            Text(item.date.full(), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
        val days = ChronoUnit.DAYS.between(today, item.date)
        Text(
            when {
                days == 0L -> "Hôm nay"
                days > 0 -> "$days ngày"
                else -> "${-days} ngày trước"
            },
            color = if (days == 0L) colors.primary else colors.onSurfaceVariant,
        )
    }
}
