package com.lichviet.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WeatherParseTest {
    private val weather = """
        {"utc_offset_seconds":25200,
         "current":{"temperature_2m":17.4,"apparent_temperature":12.0,"relative_humidity_2m":61,
                    "weather_code":3,"wind_speed_10m":18.2},
         "hourly":{"time":["2026-12-26T09:00","2026-12-26T10:00"],"temperature_2m":[17.4,null],"weather_code":[3,3]},
         "daily":{"time":["2026-12-26"],"weather_code":[61],"temperature_2m_max":[20.1],"temperature_2m_min":[13.0],
                  "uv_index_max":[null],"precipitation_probability_max":[40]}}
    """

    @Test fun parsesValuesAndSkipsMissingOnes() {
        val f = parseForecast(weather, """{"current":{"us_aqi":73,"pm2_5":7.0}}""")
        assertEquals(17, f.temp)
        assertEquals(1, f.hours.size)
        assertNull(f.days.single().uv)
        assertEquals(40, f.days.single().rain)
        assertEquals(73, f.aqi)
    }

    @Test fun worksWithoutAirQuality() {
        assertNull(parseForecast(weather, null).aqi)
        assertNull(parseForecast(weather, """{"error":true}""").aqi)
    }
}
