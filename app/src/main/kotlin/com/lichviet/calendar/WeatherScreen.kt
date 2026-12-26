package com.lichviet.calendar

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/** Vị trí gần đúng từ Android, không cần Google Play services. [done] nhận null nếu không lấy được. */
@SuppressLint("MissingPermission")
private fun currentLocation(context: Context, done: (Location?) -> Unit) {
    if (context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
        return done(null)
    }
    val manager = context.getSystemService(LocationManager::class.java)
    val provider = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
        .firstOrNull { it in manager.allProviders && manager.isProviderEnabled(it) } ?: return done(null)
    val last = manager.getLastKnownLocation(provider)
    if (last != null) return done(last)
    if (Build.VERSION.SDK_INT >= 30) {
        manager.getCurrentLocation(provider, null, context.mainExecutor) { done(it) }
    } else {
        @Suppress("DEPRECATION")
        manager.requestSingleUpdate(
            provider,
            object : LocationListener {
                override fun onLocationChanged(location: Location) = done(location)

                @Deprecated("Cần cho Android cũ")
                override fun onStatusChanged(p: String?, status: Int, extras: android.os.Bundle?) = Unit
                override fun onProviderEnabled(provider: String) = Unit
                override fun onProviderDisabled(provider: String) = Unit
            },
            Looper.getMainLooper(),
        )
    }
}

@Composable
fun WeatherScreen() {
    val context = LocalContext.current
    val store = remember { WeatherStore(context) }
    val scope = rememberCoroutineScope()
    var place by remember { mutableStateOf(store.place) }
    var forecast by remember { mutableStateOf(store.cached()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var picking by rememberSaveable { mutableStateOf(false) }
    var reload by remember { mutableIntStateOf(0) }

    fun choose(next: Place) {
        store.place = next
        place = next
        forecast = null
        picking = false
        error = null
    }

    fun locate() {
        loading = true
        error = null
        currentLocation(context) { location ->
            loading = false
            if (location == null) error = "Không lấy được vị trí. Hãy bật định vị hoặc chọn địa điểm."
            else choose(Place("Vị trí hiện tại", location.latitude, location.longitude))
        }
    }

    val askLocation = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) locate() else error = "Bạn chưa cấp quyền vị trí. Hãy chọn địa điểm bên dưới."
    }

    LaunchedEffect(place, reload) {
        val target = place ?: return@LaunchedEffect
        // Dữ liệu dưới 30 phút thì không gọi lại, trừ khi người dùng bấm làm mới.
        if (reload == 0 && forecast != null && System.currentTimeMillis() - store.updatedAt < 30 * 60_000) {
            return@LaunchedEffect
        }
        loading = true
        error = null
        val result = withContext(Dispatchers.IO) { runCatching { store.refresh(target) } }
        result.onSuccess { forecast = it }
            .onFailure { error = "Không tải được dữ liệu. Kiểm tra mạng rồi thử lại." }
        loading = false
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Thời tiết", style = MaterialTheme.typography.headlineMedium)
        Text(place?.name ?: "Chưa chọn địa điểm", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton({ picking = !picking }, Modifier.testTag("pickPlace")) { Text("Đổi địa điểm") }
            if (place != null) Button({ reload++ }, enabled = !loading) { Text("Làm mới") }
        }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        if (picking || place == null) {
            PlacePicker(store, ::choose) {
                if (context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) ==
                    PackageManager.PERMISSION_GRANTED
                ) {
                    locate()
                } else {
                    askLocation.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                }
            }
        }

        forecast?.let { f -> ForecastView(f, store.updatedAt) }
        Text(
            "Dữ liệu: Open-Meteo.com (CC BY 4.0); chất lượng không khí: Copernicus CAMS ENSEMBLE. " +
                "Là số liệu mô hình, có thể khác trạm đo tại chỗ.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun PlacePicker(store: WeatherStore, choose: (Place) -> Unit, locate: () -> Unit) {
    val scope = rememberCoroutineScope()
    var query by rememberSaveable { mutableStateOf("") }
    var found by remember { mutableStateOf<List<Place>?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    InfoCard("Chọn địa điểm") {
        Button(locate, Modifier.fillMaxWidth()) { Text("Dùng vị trí hiện tại") }
        OutlinedTextField(
            query, { query = it }, Modifier.fillMaxWidth(),
            label = { Text("Tìm thành phố, địa điểm") }, singleLine = true,
        )
        TextButton(
            {
                message = "Đang tìm…"
                found = null
                scope.launch {
                    withContext(Dispatchers.IO) { runCatching { store.search(query) } }
                        .onSuccess { found = it; message = if (it.isEmpty()) "Không tìm thấy." else null }
                        .onFailure { message = "Không tìm được. Kiểm tra mạng." }
                }
            },
            enabled = query.trim().length >= 2,
        ) { Text("Tìm") }
        message?.let { Text(it) }
        (found ?: CITIES).forEach { city ->
            TextButton({ choose(city) }) { Text(city.name) }
        }
    }
}

@Composable
private fun ForecastView(f: Forecast, updatedAt: Long) {
    val (icon, text) = weatherText(f.code)
    val zone = ZoneOffset.ofTotalSeconds(f.utcOffsetSeconds)
    val now = LocalDateTime.now(zone)
    val updated = DateTimeFormatter.ofPattern("HH:mm d/M").format(Instant.ofEpochMilli(updatedAt).atZone(VN_ZONE))
    InfoCard {
        Text("$icon ${f.temp}°", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
        Text("$text · cảm giác như ${f.feels}°")
        Text("Độ ẩm ${f.humidity}% · Gió ${f.wind} km/h")
        f.days.firstOrNull { it.date == now.toLocalDate().toString() }?.let { day ->
            Text("Cao ${day.max}° · Thấp ${day.min}°" + (day.uv?.let { " · UV ${it.toInt()}" } ?: ""))
        }
        Text("Cập nhật lúc $updated", style = MaterialTheme.typography.bodySmall)
    }
    f.aqi?.let { aqi ->
        InfoCard("Không khí") {
            Text("AQI $aqi · ${aqiText(aqi)}", style = MaterialTheme.typography.titleLarge)
            f.pm25?.let { Text("Bụi mịn PM2.5: $it µg/m³") }
        }
    }
    val hours = f.hours.filter { it.time >= now.withMinute(0).withSecond(0).withNano(0) }.take(24)
    if (hours.isNotEmpty()) {
        InfoCard("Các giờ tới") {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                hours.forEach {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${it.time.hour}h")
                        Text(weatherText(it.code).first)
                        Text("${it.temp}°", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
    val days = f.days.filter { it.date >= now.toLocalDate().toString() }
    if (days.isNotEmpty()) {
        InfoCard("Dự báo nhiều ngày") {
            days.forEach { day ->
                val date = LocalDate.parse(day.date)
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Text("${WEEKDAYS[date.dayOfWeek.value - 1]} ${date.dayOfMonth}/${date.monthValue}", Modifier.weight(1f))
                    Text("${weatherText(day.code).first} ${day.rain?.let { "$it%" } ?: ""}  ${day.min}° – ${day.max}°")
                }
            }
        }
    }
}
