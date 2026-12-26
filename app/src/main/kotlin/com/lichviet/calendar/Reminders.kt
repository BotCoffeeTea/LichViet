package com.lichviet.calendar

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lichviet.calendar.events.EventRules
import com.lichviet.calendar.events.Reminder
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.time.LocalDateTime

private const val ACTION_REMIND = "com.lichviet.calendar.REMIND"
private const val CHANNEL = "reminders"

/**
 * Chỉ giữ một báo thức cho ngày có lời nhắc gần nhất nên không bao giờ trùng.
 * Dùng báo thức không chính xác (không cần quyền đặc biệt): có thể trễ vài phút.
 */
object Reminders {
    private val lock = Mutex()

    private fun alarmIntent(context: Context, day: Long) = PendingIntent.getBroadcast(
        context, 0,
        Intent(context, ReminderReceiver::class.java).setAction(ACTION_REMIND).putExtra("day", day),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    suspend fun reschedule(context: Context) = lock.withLock {
        val settings = Settings(context)
        val events = AppDatabase.get(context).events().all().map { it.toEvent() }
        val alarms = context.getSystemService(AlarmManager::class.java)
        alarms.cancel(alarmIntent(context, 0))

        val now = LocalDateTime.now(VN_ZONE)
        val today = now.toLocalDate()
        // Quá giờ nhắc hơn 3 tiếng hoặc đã gửi hôm nay thì tính từ ngày mai.
        val skipToday = settings.lastNotified >= today.toEpochDay() ||
            now.isAfter(today.atTime(settings.reminderHour, 0).plusHours(3))
        val first = if (skipToday) today.plusDays(1) else today
        val day = (0L..400L).asSequence().map(first::plusDays)
            .firstOrNull { EventRules.remindersOn(it, events, settings.moonDays, settings.newYearsEve).isNotEmpty() }
            ?: return@withLock
        val at = day.atTime(settings.reminderHour, 0).atZone(VN_ZONE).toInstant().toEpochMilli()
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, alarmIntent(context, day.toEpochDay()))
    }

    suspend fun deliver(context: Context, day: LocalDate) {
        val settings = Settings(context)
        if (settings.lastNotified >= day.toEpochDay()) return
        // Báo thức đến quá muộn (máy tắt lâu) thì bỏ qua thay vì nhắc sai ngày.
        if (day != LocalDate.now(VN_ZONE)) return
        val events = AppDatabase.get(context).events().all().map { it.toEvent() }
        EventRules.remindersOn(day, events, settings.moonDays, settings.newYearsEve).forEach { show(context, it) }
        settings.lastNotified = day.toEpochDay()
    }

    @SuppressLint("MissingPermission")
    private fun show(context: Context, reminder: Reminder) {
        val manager = context.getSystemService(NotificationManager::class.java)
        if (!manager.areNotificationsEnabled()) return
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, "Nhắc sự kiện", NotificationManager.IMPORTANCE_DEFAULT),
        )
        val date = reminder.occurrence.date
        val whenText = if (reminder.daysBefore == 0) "Hôm nay" else "Còn ${reminder.daysBefore} ngày"
        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = Notification.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notify)
            .setContentTitle(reminder.occurrence.title)
            .setContentText("$whenText · ${date.dayOfMonth}/${date.monthValue}/${date.year}")
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        manager.notify("${reminder.occurrence.eventId}-$date".hashCode(), notification)
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        val app = context.applicationContext
        appScope.launch {
            try {
                if (intent.action == ACTION_REMIND) {
                    Reminders.deliver(app, LocalDate.ofEpochDay(intent.getLongExtra("day", 0)))
                }
                Reminders.reschedule(app)
            } finally {
                pending.finish()
            }
        }
    }
}
