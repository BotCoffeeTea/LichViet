package com.lichviet.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.lichviet.calendar.astrology.Astrology
import com.lichviet.calendar.lunar.BRANCHES
import com.lichviet.calendar.lunar.LunarCalendar
import com.lichviet.calendar.lunar.Traditions
import java.time.LocalDate

@Composable
fun BirthCard(settings: Settings) {
    var byDate by rememberSaveable { mutableStateOf(settings.birthDate != null || settings.birthYear == 0) }
    var day by rememberSaveable { mutableStateOf(settings.birthDate?.dayOfMonth?.toString().orEmpty()) }
    var month by rememberSaveable { mutableStateOf(settings.birthDate?.monthValue?.toString().orEmpty()) }
    var year by rememberSaveable {
        mutableStateOf((settings.birthDate?.year ?: settings.birthYear.takeIf { it > 0 })?.toString().orEmpty())
    }
    val y = year.toIntOrNull()?.takeIf { it in LunarCalendar.SUPPORTED_YEARS }
    val date = if (y == null) null else runCatching { LocalDate.of(y, month.toInt(), day.toInt()) }.getOrNull()

    InfoCard("Tuổi của bạn") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(byDate, { byDate = true }, { Text("Ngày sinh dương") })
            FilterChip(!byDate, { byDate = false }, { Text("Năm sinh âm") })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (byDate) {
                Number("Ngày", day, Modifier.weight(1f)) { day = it.take(2) }
                Number("Tháng", month, Modifier.weight(1f)) { month = it.take(2) }
            }
            Number("Năm", year, Modifier.weight(1.4f).testTag("birthYear")) { year = it.take(4) }
        }
        Row {
            TextButton(
                {
                    if (byDate) {
                        settings.birthDate = date
                    } else {
                        settings.birthDate = null
                        settings.birthYear = y!!
                    }
                },
                enabled = if (byDate) date != null else y != null,
                modifier = Modifier.testTag("saveBirth"),
            ) { Text("Lưu tuổi") }
            TextButton({
                settings.birthDate = null
                settings.birthYear = 0
                day = ""; month = ""; year = ""
            }) { Text("Xóa") }
        }
        settings.lunarBirthYear?.let { born ->
            val gz = Traditions.yearGanzhi(born)
            val element = Astrology.element(born)
            val names = { list: List<Int> -> list.joinToString { BRANCHES[it] } }
            Text("Tuổi $gz (${Astrology.animal(gz.branch)})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Mệnh ${Astrology.napAm(born)} (hành ${element.label})")
            Text("Tuổi mụ năm nay: ${LunarCalendar.solarToLunar(LocalDate.now(VN_ZONE)).year - born + 1}")
            Text("Tam hợp: ${names(Astrology.tamHop(gz.branch))}")
            Text("Lục hợp: ${BRANCHES[Astrology.lucHop(gz.branch)]}")
            Text("Xung: ${BRANCHES[Astrology.xung(gz.branch)]}")
            Text("Hành sinh mệnh bạn: ${element.generatedBy.label} · Hành khắc: ${element.overcomeBy.label}")
        }
    }
}

@Composable
private fun Number(label: String, value: String, modifier: Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value, { onChange(it.filter(Char::isDigit)) }, modifier,
        label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
}
