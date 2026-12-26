@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.lichviet.calendar

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.lichviet.calendar.events.CalendarEvent
import com.lichviet.calendar.events.EventRules
import com.lichviet.calendar.events.REMINDER_OFFSETS
import com.lichviet.calendar.events.Repeat
import com.lichviet.calendar.lunar.LunarCalendar
import java.time.LocalDate

private val REPEAT_LABELS = listOf("Không lặp", "Hằng ngày", "Hằng tuần", "Hằng tháng", "Hằng năm")

fun newEvent(date: LocalDate): CalendarEvent {
    val lunar = LunarCalendar.solarToLunar(date)
    return CalendarEvent(0, "", true, lunar.day, lunar.month, lunar.year, lunar.leap)
}

@Composable
fun EventEditor(
    initial: CalendarEvent,
    onClose: () -> Unit,
    onSave: (CalendarEvent) -> Unit,
    onDelete: () -> Unit,
) {
    var title by rememberSaveable { mutableStateOf(initial.title) }
    var lunar by rememberSaveable { mutableStateOf(initial.lunar) }
    var day by rememberSaveable { mutableStateOf(initial.day) }
    var month by rememberSaveable { mutableStateOf(initial.month) }
    var year by rememberSaveable { mutableStateOf(initial.year.toString()) }
    var leap by rememberSaveable { mutableStateOf(initial.leap) }
    var repeat by rememberSaveable { mutableStateOf(initial.repeat.ordinal) }
    var reminders by rememberSaveable { mutableStateOf(initial.reminders.joinToString(",")) }
    var note by rememberSaveable { mutableStateOf(initial.note) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    val chosen = reminders.split(',').mapNotNull(String::toIntOrNull).toSet()
    val event = CalendarEvent(
        initial.id, title.trim(), lunar, day, month, year.toIntOrNull() ?: 0, lunar && leap,
        Repeat.entries[repeat], chosen, note.trim(),
    )
    val anchor = EventRules.anchor(event)
    BackHandler(onBack = onClose)

    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.systemBarsPadding().imePadding()) {
            Row(
                Modifier.fillMaxWidth().padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClose) { Text("Hủy") }
                Text(if (initial.id == 0L) "Sự kiện mới" else "Sửa sự kiện", style = MaterialTheme.typography.titleLarge)
                TextButton(
                    { onSave(event) },
                    enabled = event.title.isNotEmpty() && anchor != null,
                    modifier = Modifier.testTag("saveEvent"),
                ) { Text("Lưu") }
            }
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    title, { title = it }, Modifier.fillMaxWidth().testTag("eventTitle"),
                    label = { Text("Tên sự kiện") }, singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Đổi loại lịch thì quy đổi để vẫn là cùng một ngày.
                    FilterChip(lunar, {
                        if (!lunar && anchor != null) {
                            val l = LunarCalendar.solarToLunar(anchor)
                            day = l.day; month = l.month; year = l.year.toString(); leap = l.leap
                        }
                        lunar = true
                    }, { Text("Âm lịch") })
                    FilterChip(!lunar, {
                        if (lunar && anchor != null) {
                            day = anchor.dayOfMonth; month = anchor.monthValue; year = anchor.year.toString()
                        }
                        lunar = false
                    }, { Text("Dương lịch") })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Picker("Ngày $day", (1..if (lunar) 30 else 31).map { "$it" }) { day = it + 1 }
                    Picker("Tháng $month", (1..12).map { "$it" }) { month = it + 1 }
                    OutlinedTextField(
                        year, { year = it.filter(Char::isDigit).take(4) }, Modifier.weight(1f),
                        label = { Text("Năm") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                }
                if (lunar) FilterChip(leap, { leap = !leap }, { Text("Tháng nhuận") })
                Text(
                    anchor?.let { "Ngày dương: ${it.full()}" } ?: "Ngày này không tồn tại.",
                    color = if (anchor == null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
                Picker("Lặp lại: ${REPEAT_LABELS[repeat]}", REPEAT_LABELS) { repeat = it }
                Text("Nhắc nhở")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    REMINDER_OFFSETS.forEach { offset ->
                        FilterChip(
                            offset in chosen,
                            { reminders = (if (offset in chosen) chosen - offset else chosen + offset).joinToString(",") },
                            { Text(if (offset == 0) "Đúng ngày" else "Trước $offset ngày") },
                        )
                    }
                }
                OutlinedTextField(note, { note = it }, Modifier.fillMaxWidth(), label = { Text("Ghi chú") }, minLines = 3)
                if (initial.id != 0L) {
                    OutlinedButton({ confirmDelete = true }, Modifier.fillMaxWidth()) { Text("Xóa sự kiện") }
                }
            }
        }
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Xóa sự kiện này?") },
            confirmButton = { TextButton(onDelete) { Text("Xóa") } },
            dismissButton = { TextButton({ confirmDelete = false }) { Text("Giữ lại") } },
        )
    }
}

@Composable
fun Picker(label: String, options: List<String>, onPick: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedButton({ open = true }) { Text("$label ▾") }
        DropdownMenu(open, { open = false }) {
            options.forEachIndexed { i, text ->
                DropdownMenuItem({ Text(text) }, { open = false; onPick(i) })
            }
        }
    }
}
