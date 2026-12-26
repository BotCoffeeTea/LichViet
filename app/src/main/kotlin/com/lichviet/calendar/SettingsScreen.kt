@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.lichviet.calendar

import android.app.NotificationManager
import android.content.Intent
import android.provider.Settings as SystemSettings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

/** [onReminderChange] nhận true nếu thay đổi vừa rồi cần quyền thông báo. */
@Composable
fun SettingsScreen(settings: Settings, onReminderChange: (Boolean) -> Unit) {
    val context = LocalContext.current
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Cài đặt", style = MaterialTheme.typography.headlineMedium)
        InfoCard("Màu chủ đạo") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), maxItemsInEachRow = 4) {
                ACCENTS.forEachIndexed { i, (name, color) ->
                    Column(
                        Modifier.widthIn(min = 64.dp).clickable { settings.color = i }.testTag("color$i"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(Modifier.size(40.dp).clip(CircleShape).background(color), Alignment.Center) {
                            if (settings.color == i) Text("✓", color = Color.White)
                        }
                        Text(name, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        InfoCard("Giao diện") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Mode.entries.forEach { FilterChip(settings.mode == it, { settings.mode = it }, { Text(it.label) }) }
            }
        }
        BirthCard(settings)
        InfoCard("Lịch") {
            Toggle("Tuần bắt đầu từ Chủ nhật", settings.sundayFirst) { settings.sundayFirst = it }
            val tabs = listOf("Hôm nay", "Lịch", "Thời tiết", "Sự kiện")
            Picker("Mở ứng dụng vào: ${tabs.getOrElse(settings.startTab) { tabs[0] }}", tabs) { settings.startTab = it }
            Text("Múi giờ tính lịch: Việt Nam (UTC+7)")
        }
        InfoCard("Thông báo") {
            Toggle("Nhắc mùng 1 và ngày rằm", settings.moonDays) {
                settings.moonDays = it
                onReminderChange(it)
            }
            Toggle("Nhắc ngày giao thừa", settings.newYearsEve) {
                settings.newYearsEve = it
                onReminderChange(it)
            }
            Picker("Giờ nhắc: ${settings.reminderHour}:00", (5..21).map { "$it:00" }) {
                settings.reminderHour = it + 5
                onReminderChange(false)
            }
            val enabled = context.getSystemService(NotificationManager::class.java).areNotificationsEnabled()
            Text(if (enabled) "Thông báo đang được cho phép." else "Thông báo đang bị tắt nên app không thể nhắc.")
            TextButton({
                context.startActivity(
                    Intent(SystemSettings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(SystemSettings.EXTRA_APP_PACKAGE, context.packageName),
                )
            }) { Text("Mở cài đặt thông báo") }
            Text(
                "Giờ nhắc có thể trễ vài phút. Trên Xiaomi/Redmi/POCO, nếu không nhận được nhắc, hãy kiểm tra " +
                    "mục Tự khởi chạy (Autostart) và tiết kiệm pin của ứng dụng trong Cài đặt máy.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
        InfoCard("Thông tin") {
            Text("Phiên bản ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            Text("Bản ${BuildConfig.BUILD_TYPE} · ${BuildConfig.COMMIT} · ${BuildConfig.BUILD_DATE}")
            Text(
                "Sự kiện, tuổi, tên và địa chỉ chỉ lưu trên máy này. Khi xem thời tiết, tọa độ làm tròn " +
                    "(hoặc tên địa điểm bạn tìm) được gửi tới Open-Meteo.",
            )
        }
    }
}

@Composable
private fun Toggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Switch(checked, onChange)
    }
}
