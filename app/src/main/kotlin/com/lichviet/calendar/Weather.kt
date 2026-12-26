package com.lichviet.calendar

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.LocalDateTime
import java.util.Locale
import kotlin.math.roundToInt

data class Place(val name: String, val lat: Double, val lon: Double)

val CITIES = listOf(
    Place("Hà Nội", 21.03, 105.85), Place("TP. Hồ Chí Minh", 10.78, 106.70), Place("Hải Phòng", 20.86, 106.68),
    Place("Đà Nẵng", 16.05, 108.21), Place("Cần Thơ", 10.03, 105.79), Place("Huế", 16.46, 107.59),
    Place("Nha Trang", 12.24, 109.19), Place("Đà Lạt", 11.94, 108.46), Place("Vinh", 18.68, 105.68),
    Place("Bắc Ninh", 21.19, 106.08),
)

data class Hour(val time: LocalDateTime, val temp: Int, val code: Int)
data class Day(val date: String, val code: Int, val min: Int, val max: Int, val uv: Double?, val rain: Int?)

data class Forecast(
    val temp: Int,
    val feels: Int,
    val humidity: Int,
    val wind: Int,
    val code: Int,
    val utcOffsetSeconds: Int,
    val hours: List<Hour>,
    val days: List<Day>,
    val aqi: Int?,
    val pm25: Double?,
)

fun weatherText(code: Int): Pair<String, String> = when (code) {
    0 -> "☀️" to "Trời quang"
    1, 2 -> "🌤️" to "Ít mây"
    3 -> "☁️" to "Nhiều mây"
    45, 48 -> "🌫️" to "Sương mù"
    in 51..57 -> "🌦️" to "Mưa phùn"
    in 61..67 -> "🌧️" to "Mưa"
    in 71..77, 85, 86 -> "🌨️" to "Tuyết"
    in 80..82 -> "🌧️" to "Mưa rào"
    in 95..99 -> "⛈️" to "Dông"
    else -> "❔" to "Không rõ"
}

/** Thang AQI của Mỹ. */
fun aqiText(aqi: Int): String = when {
    aqi <= 50 -> "Tốt"
    aqi <= 100 -> "Trung bình"
    aqi <= 150 -> "Không tốt cho người nhạy cảm"
    aqi <= 200 -> "Không tốt"
    aqi <= 300 -> "Rất không tốt"
    else -> "Nguy hại"
}

private fun JSONArray.intAt(i: Int): Int? = if (isNull(i)) null else getDouble(i).roundToInt()

fun parseForecast(weather: String, air: String?): Forecast {
    val root = JSONObject(weather)
    val now = root.getJSONObject("current")
    val h = root.getJSONObject("hourly")
    val d = root.getJSONObject("daily")
    val hours = h.getJSONArray("time").let { times ->
        (0 until times.length()).mapNotNull { i ->
            val temp = h.getJSONArray("temperature_2m").intAt(i) ?: return@mapNotNull null
            Hour(LocalDateTime.parse(times.getString(i)), temp, h.getJSONArray("weather_code").intAt(i) ?: -1)
        }
    }
    val days = d.getJSONArray("time").let { times ->
        (0 until times.length()).mapNotNull { i ->
            val min = d.getJSONArray("temperature_2m_min").intAt(i) ?: return@mapNotNull null
            val max = d.getJSONArray("temperature_2m_max").intAt(i) ?: return@mapNotNull null
            val uv = d.optJSONArray("uv_index_max")?.let { if (it.isNull(i)) null else it.getDouble(i) }
            val rain = d.optJSONArray("precipitation_probability_max")?.intAt(i)
            Day(times.getString(i), d.getJSONArray("weather_code").intAt(i) ?: -1, min, max, uv, rain)
        }
    }
    val airNow = air?.let { runCatching { JSONObject(it).getJSONObject("current") }.getOrNull() }
    return Forecast(
        temp = now.getDouble("temperature_2m").roundToInt(),
        feels = now.getDouble("apparent_temperature").roundToInt(),
        humidity = now.getDouble("relative_humidity_2m").roundToInt(),
        wind = now.getDouble("wind_speed_10m").roundToInt(),
        code = now.getInt("weather_code"),
        utcOffsetSeconds = root.getInt("utc_offset_seconds"),
        hours = hours,
        days = days,
        aqi = airNow?.takeIf { !it.isNull("us_aqi") }?.getDouble("us_aqi")?.roundToInt(),
        pm25 = airNow?.takeIf { !it.isNull("pm2_5") }?.getDouble("pm2_5"),
    )
}

/** Gọi Open-Meteo và lưu phản hồi gốc để xem khi mất mạng. Các hàm mạng phải chạy ngoài luồng chính. */
class WeatherStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("weather", Context.MODE_PRIVATE)

    var place: Place?
        get() = prefs.getString("name", null)?.let {
            Place(it, prefs.getString("lat", "0")!!.toDouble(), prefs.getString("lon", "0")!!.toDouble())
        }
        set(v) {
            if (v == null) return
            // Đổi địa điểm thì bỏ dữ liệu cũ để không hiện nhầm thời tiết nơi khác.
            prefs.edit().clear().putString("name", v.name)
                .putString("lat", v.lat.toString()).putString("lon", v.lon.toString()).apply()
        }

    val updatedAt: Long get() = prefs.getLong("at", 0)

    fun cached(): Forecast? = prefs.getString("weather", null)?.let {
        runCatching { parseForecast(it, prefs.getString("air", null)) }.getOrNull()
    }

    fun refresh(place: Place): Forecast {
        // Làm tròn khoảng 1 km: đủ cho dự báo, không gửi vị trí chính xác.
        val at = String.format(Locale.US, "latitude=%.2f&longitude=%.2f&timezone=auto", place.lat, place.lon)
        val weather = fetch(
            "https://api.open-meteo.com/v1/forecast?$at&forecast_days=7" +
                "&current=temperature_2m,apparent_temperature,relative_humidity_2m,weather_code,wind_speed_10m" +
                "&hourly=temperature_2m,weather_code" +
                "&daily=weather_code,temperature_2m_max,temperature_2m_min,uv_index_max,precipitation_probability_max",
        )
        val air = runCatching {
            fetch("https://air-quality-api.open-meteo.com/v1/air-quality?$at&current=us_aqi,pm2_5")
        }.getOrNull()
        val result = parseForecast(weather, air)
        // Người dùng có thể đã đổi địa điểm trong lúc chờ.
        if (this.place == place) {
            prefs.edit().putString("weather", weather).putString("air", air)
                .putLong("at", System.currentTimeMillis()).apply()
        }
        return result
    }

    fun search(query: String): List<Place> {
        val q = URLEncoder.encode(query.trim(), "UTF-8")
        val results = JSONObject(
            fetch("https://geocoding-api.open-meteo.com/v1/search?name=$q&count=8&language=vi"),
        ).optJSONArray("results") ?: return emptyList()
        return (0 until results.length()).map { i ->
            val r = results.getJSONObject(i)
            val region = listOf(r.optString("admin1"), r.optString("country")).filter { it.isNotEmpty() }
            Place(
                (listOf(r.getString("name")) + region).distinct().joinToString(", "),
                r.getDouble("latitude"), r.getDouble("longitude"),
            )
        }
    }

    private fun fetch(url: String): String {
        var last: Exception? = null
        repeat(2) {
            val connection = URL(url).openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = 10_000
                connection.readTimeout = 10_000
                check(connection.responseCode == 200) { "HTTP ${connection.responseCode}" }
                return connection.inputStream.bufferedReader().use { it.readText() }
            } catch (e: Exception) {
                last = e
            } finally {
                connection.disconnect()
            }
        }
        throw last!!
    }
}
