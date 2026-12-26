package com.lichviet.calendar

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import com.lichviet.calendar.events.CalendarEvent
import com.lichviet.calendar.events.Repeat
import com.lichviet.calendar.lunar.LunarCalendar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Sống cùng tiến trình: việc ghi dữ liệu không bị hủy khi đổi màn hình. */
val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

@Entity(tableName = "events")
data class EventRow(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val title: String,
    val lunar: Boolean,
    val day: Int,
    val month: Int,
    val year: Int,
    val leap: Boolean,
    val repeat: String,
    val reminders: String,
    val note: String,
) {
    fun toEvent() = CalendarEvent(
        id, title, lunar, day, month, year, leap,
        Repeat.entries.firstOrNull { it.name == repeat } ?: Repeat.NONE,
        reminders.split(',').mapNotNull(String::toIntOrNull).toSet(), note,
    )
}

fun CalendarEvent.toRow() = EventRow(
    id, title, lunar, day, month, year, leap, repeat.name, reminders.sorted().joinToString(","), note,
)

@Dao
interface EventDao {
    @Query("SELECT * FROM events ORDER BY id")
    fun watch(): Flow<List<EventRow>>

    @Query("SELECT * FROM events")
    suspend fun all(): List<EventRow>

    @Upsert
    suspend fun save(row: EventRow)

    @Query("DELETE FROM events WHERE id = :id")
    suspend fun delete(id: Long)
}

@Database(entities = [EventRow::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun events(): EventDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "lichviet.db")
                .build().also { instance = it }
        }
    }
}

enum class Mode(val label: String) { SYSTEM("Theo máy"), LIGHT("Sáng"), DARK("Tối") }

/** Cấu hình nhỏ, lưu bằng SharedPreferences; đọc được ngay trong BroadcastReceiver. */
private const val NONE = Long.MIN_VALUE

class Settings(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private var colorState by mutableStateOf(prefs.getInt("color", 5))
    private var modeState by mutableStateOf(prefs.getInt("mode", 0))
    private var startState by mutableStateOf(prefs.getInt("startPage", 0))
    private var eveState by mutableStateOf(prefs.getBoolean("newYearsEve", false))
    private var nameState by mutableStateOf(prefs.getString("name", "").orEmpty())
    private var addressState by mutableStateOf(prefs.getString("address", "").orEmpty())
    private var birthState by mutableStateOf(prefs.getLong("birthDay", NONE))
    private var birthYearState by mutableStateOf(prefs.getInt("birthYear", 0))
    private var sundayState by mutableStateOf(prefs.getBoolean("sundayFirst", false))
    private var moonState by mutableStateOf(prefs.getBoolean("moonDays", false))
    private var hourState by mutableStateOf(prefs.getInt("hour", 8))

    var color: Int
        get() = colorState
        set(v) { colorState = v; prefs.edit().putInt("color", v).apply() }
    var mode: Mode
        get() = Mode.entries.getOrElse(modeState) { Mode.SYSTEM }
        set(v) { modeState = v.ordinal; prefs.edit().putInt("mode", v.ordinal).apply() }
    var startTab: Int
        get() = startState
        set(v) { startState = v; prefs.edit().putInt("startPage", v).apply() }
    var newYearsEve: Boolean
        get() = eveState
        set(v) { eveState = v; prefs.edit().putBoolean("newYearsEve", v).apply() }
    var name: String
        get() = nameState
        set(v) { nameState = v; prefs.edit().putString("name", v).apply() }
    var address: String
        get() = addressState
        set(v) { addressState = v; prefs.edit().putString("address", v).apply() }

    /** Ngày sinh dương, nếu người dùng nhập theo ngày. */
    var birthDate: LocalDate?
        get() = birthState.takeIf { it != NONE }?.let(LocalDate::ofEpochDay)
        set(v) {
            birthState = v?.toEpochDay() ?: NONE
            prefs.edit().putLong("birthDay", birthState).apply()
        }

    /** Năm sinh âm lịch nhập trực tiếp; 0 nếu chưa nhập. */
    var birthYear: Int
        get() = birthYearState
        set(v) { birthYearState = v; prefs.edit().putInt("birthYear", v).apply() }

    /** Năm âm lịch dùng để tính tuổi: ưu tiên ngày sinh đầy đủ. */
    val lunarBirthYear: Int?
        get() = birthDate?.let { LunarCalendar.solarToLunar(it).year } ?: birthYear.takeIf { it > 0 }
    var sundayFirst: Boolean
        get() = sundayState
        set(v) { sundayState = v; prefs.edit().putBoolean("sundayFirst", v).apply() }
    var moonDays: Boolean
        get() = moonState
        set(v) { moonState = v; prefs.edit().putBoolean("moonDays", v).apply() }
    var reminderHour: Int
        get() = hourState
        set(v) { hourState = v; prefs.edit().putInt("hour", v).apply() }

    /** Ngày (epochDay) gần nhất đã gửi nhắc, để không gửi trùng. */
    var lastNotified: Long
        get() = prefs.getLong("lastNotified", 0)
        set(v) { prefs.edit().putLong("lastNotified", v).apply() }
}
