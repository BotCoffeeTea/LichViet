package com.lichviet.calendar

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lichviet.calendar.lunar.LunarCalendar
import com.lichviet.calendar.lunar.Traditions
import java.text.Normalizer
import java.time.LocalDate

/** Bỏ dấu để tìm "gio" vẫn ra "giỗ". */
fun String.plain(): String = Normalizer.normalize(lowercase(), Normalizer.Form.NFD)
    .replace(Regex("\\p{Mn}+"), "").replace('đ', 'd')

@Composable
fun PrayerScreen(date: LocalDate, settings: Settings, onClose: () -> Unit) {
    var open by rememberSaveable { mutableIntStateOf(-1) }
    var query by rememberSaveable { mutableStateOf("") }
    val back = { if (open >= 0) open = -1 else onClose() }
    BackHandler(onBack = back)
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.systemBarsPadding().imePadding()) {
            TextButton(back, Modifier.padding(8.dp)) { Text("‹ Quay lại") }
            // Mỗi bài có vị trí cuộn riêng.
            key(open) {
                Column(
                    Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (open < 0) {
                        Text("Văn khấn", style = MaterialTheme.typography.headlineMedium)
                        OutlinedTextField(
                            query, { query = it }, Modifier.fillMaxWidth().testTag("prayerSearch"),
                            label = { Text("Tìm bài khấn") }, singleLine = true,
                        )
                        val q = query.trim().plain()
                        PRAYERS.forEachIndexed { i, p ->
                            if ("${p.title} ${p.occasion} ${p.description}".plain().contains(q)) {
                                InfoCard {
                                    Column(Modifier.fillMaxWidth().clickable { open = i }) {
                                        Text(p.title, fontWeight = FontWeight.Bold)
                                        Text("${p.occasion} · ${p.description}", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    } else {
                        PrayerDetail(PRAYERS[open], date, settings)
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerDetail(prayer: Prayer, date: LocalDate, settings: Settings) {
    val context = LocalContext.current
    var deceased by rememberSaveable { mutableStateOf("") }
    var size by rememberSaveable { mutableIntStateOf(17) }
    val lunar = LunarCalendar.solarToLunar(date)
    val text = prayer.fill(
        settings.name, settings.address,
        "ngày ${lunar.day} tháng ${lunar.month}${if (lunar.leap) " nhuận" else ""}",
        "${Traditions.yearGanzhi(lunar.year)}",
        deceased,
    )
    Text(prayer.title, style = MaterialTheme.typography.headlineSmall)
    Text("Điền theo ngày ${date.full()}. Bài tham khảo, mỗi gia đình có thể đọc theo nếp riêng.")
    OutlinedTextField(settings.name, { settings.name = it }, Modifier.fillMaxWidth(), label = { Text("Tên chủ lễ") })
    OutlinedTextField(settings.address, { settings.address = it }, Modifier.fillMaxWidth(), label = { Text("Địa chỉ") })
    if ("{huonglinh}" in prayer.body) {
        OutlinedTextField(deceased, { deceased = it }, Modifier.fillMaxWidth(), label = { Text("Người được giỗ") })
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton({ size = (size - 2).coerceAtLeast(13) }) { Text("A−") }
        TextButton({ size = (size + 2).coerceAtMost(29) }) { Text("A+") }
        TextButton({
            context.getSystemService(ClipboardManager::class.java)
                .setPrimaryClip(ClipData.newPlainText(prayer.title, text))
        }) { Text("Sao chép") }
        TextButton({ share(context, "${prayer.title}\n\n$text") }) { Text("Chia sẻ") }
    }
    InfoCard { Text(text, fontSize = size.sp, lineHeight = (size * 1.5f).sp) }
}

private fun share(context: Context, text: String) {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    context.startActivity(Intent.createChooser(send, null))
}
