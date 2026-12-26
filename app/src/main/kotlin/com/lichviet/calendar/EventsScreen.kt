package com.lichviet.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.lichviet.calendar.events.CalendarEvent
import com.lichviet.calendar.events.EventRules
import com.lichviet.calendar.events.Occurrence
import java.time.LocalDate

@Composable
fun EventsScreen(events: List<CalendarEvent>, today: LocalDate, onEdit: (Long) -> Unit) {
    var past by rememberSaveable { mutableStateOf(false) }
    val items = remember(events, today, past) {
        events.mapNotNull { e ->
            val next = EventRules.next(e, today)
            // "Đã qua": sự kiện một lần đã diễn ra.
            val date = if (past) EventRules.anchor(e)?.takeIf { next == null } else next
            date?.let { Occurrence(it, e.title, e.id) }
        }.sortedBy { if (past) -it.date.toEpochDay() else it.date.toEpochDay() }
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Sự kiện", style = MaterialTheme.typography.headlineMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(!past, { past = false }, { Text("Sắp tới") })
            FilterChip(past, { past = true }, { Text("Đã qua") })
        }
        Button({ onEdit(0) }, Modifier.fillMaxWidth().testTag("addEvent")) { Text("+ Thêm sự kiện") }
        if (items.isEmpty()) {
            Text(
                if (past) "Chưa có sự kiện một lần nào đã qua."
                else "Chưa có sự kiện. Thêm ngày giỗ hoặc sinh nhật âm lịch, app sẽ tự tính ngày dương mỗi năm.",
            )
        } else {
            InfoCard { items.forEach { item -> OccurrenceRow(item, today) { onEdit(item.eventId!!) } } }
        }
    }
}
