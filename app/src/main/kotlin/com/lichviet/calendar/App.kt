package com.lichviet.calendar

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.lichviet.calendar.events.CalendarEvent
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

val VN_ZONE: ZoneId = ZoneId.of("Asia/Ho_Chi_Minh")

private val TABS = listOf(
    "Hôm nay" to R.drawable.ic_today,
    "Lịch" to R.drawable.ic_month,
    "Thời tiết" to R.drawable.ic_weather,
    "Sự kiện" to R.drawable.ic_events,
    "Cài đặt" to R.drawable.ic_settings,
)

@Composable
fun LichVietApp() {
    val context = LocalContext.current
    val settings = remember { Settings(context) }
    val dark = when (settings.mode) {
        Mode.SYSTEM -> isSystemInDarkTheme()
        Mode.LIGHT -> false
        Mode.DARK -> true
    }
    LaunchedEffect(dark) {
        val style = if (dark) SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        else SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        (context as? ComponentActivity)?.enableEdgeToEdge(style, style)
    }

    val dao = remember { AppDatabase.get(context).events() }
    val events by remember { dao.watch().map { rows -> rows.map { it.toEvent() } } }
        .collectAsState(initial = emptyList())

    var tab by rememberSaveable { mutableIntStateOf(settings.startTab.coerceIn(TABS.indices)) }
    // null = đóng trình sửa; 0 = sự kiện mới.
    var editing by rememberSaveable { mutableStateOf<Long?>(null) }
    // null = luôn bám theo hôm nay, kể cả khi qua ngày mới.
    var picked by rememberSaveable { mutableStateOf<Long?>(null) }
    val today = LocalDate.now(VN_ZONE)
    val selected = picked?.let(LocalDate::ofEpochDay) ?: today
    val select: (LocalDate) -> Unit = { picked = if (it == today) null else it.toEpochDay() }

    var prayers by rememberSaveable { mutableStateOf(false) }

    var explainPermission by rememberSaveable { mutableStateOf(false) }
    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        appScope.launch { Reminders.reschedule(context.applicationContext) }
    }
    val needPermission = {
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            explainPermission = true
        }
    }
    val changed = { appScope.launch { Reminders.reschedule(context.applicationContext) }; Unit }

    MaterialTheme(colorScheme = scheme(ACCENTS[settings.color.coerceIn(ACCENTS.indices)].second, dark)) {
        val id = editing
        // Chờ dữ liệu nạp xong mới mở sự kiện cũ, tránh ghi đè bằng form trống.
        val current = events.firstOrNull { it.id == id }
        if (prayers) {
            PrayerScreen(selected, settings) { prayers = false }
        } else if (id != null && (id == 0L || current != null)) {
            EventEditor(
                initial = current ?: newEvent(selected),
                onClose = { editing = null },
                onSave = { event: CalendarEvent ->
                    editing = null
                    appScope.launch {
                        dao.save(event.toRow())
                        Reminders.reschedule(context.applicationContext)
                    }
                    if (event.reminders.isNotEmpty()) needPermission()
                },
                onDelete = {
                    editing = null
                    appScope.launch {
                        dao.delete(id)
                        Reminders.reschedule(context.applicationContext)
                    }
                },
            )
        } else {
            Scaffold(
                bottomBar = {
                    NavigationBar {
                        TABS.forEachIndexed { i, (label, icon) ->
                            NavigationBarItem(
                                selected = tab == i,
                                onClick = { tab = i },
                                icon = { Icon(painterResource(icon), contentDescription = null) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("tab$i"),
                            )
                        }
                    }
                },
            ) { padding ->
                Box(Modifier.padding(padding)) {
                    when (tab) {
                        0 -> TodayScreen(
                            selected, today, events, settings.lunarBirthYear, select, { editing = it },
                            onWeather = { tab = 2 }, onPrayers = { prayers = true },
                        )
                        1 -> CalendarScreen(selected, today, events, settings.sundayFirst, select, { editing = it })
                        2 -> WeatherScreen()
                        3 -> EventsScreen(events, today) { editing = it }
                        else -> SettingsScreen(settings) { needs ->
                            changed()
                            if (needs) needPermission()
                        }
                    }
                }
            }
        }
        if (explainPermission) {
            AlertDialog(
                onDismissRequest = { explainPermission = false },
                title = { Text("Cho phép thông báo?") },
                text = { Text("Lịch Việt cần quyền thông báo để nhắc bạn đúng ngày. Sự kiện vẫn được lưu nếu bạn từ chối.") },
                confirmButton = {
                    TextButton({
                        explainPermission = false
                        if (Build.VERSION.SDK_INT >= 33) askPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }) { Text("Tiếp tục") }
                },
                dismissButton = { TextButton({ explainPermission = false }) { Text("Để sau") } },
            )
        }
    }
}
