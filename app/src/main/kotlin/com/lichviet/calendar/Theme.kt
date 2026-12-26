package com.lichviet.calendar

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

val ACCENTS = listOf(
    "Đỏ son" to Color(0xFF9F1D20), "Hổ phách" to Color(0xFF8A5300),
    "Hồng sen" to Color(0xFFA81D5B), "Tím Huế" to Color(0xFF5B2D8E),
    "Xanh lam" to Color(0xFF1F55A5), "Xanh ngọc" to Color(0xFF00705F),
    "Xanh trúc" to Color(0xFF3A6B22), "Nâu trầm" to Color(0xFF6B4030),
)

fun scheme(accent: Color, dark: Boolean): ColorScheme = if (dark) {
    val primary = lerp(accent, Color.White, 0.55f)
    val card = Color(0xFF1C1F1E)
    darkColorScheme(
        primary = primary, onPrimary = Color(0xFF101312),
        primaryContainer = lerp(accent, Color.Black, 0.35f), onPrimaryContainer = Color.White,
        secondaryContainer = lerp(accent, Color.Black, 0.55f), onSecondaryContainer = Color.White,
        tertiary = Color(0xFFFFB86B), background = Color(0xFF101312), surface = Color(0xFF101312),
        surfaceContainer = card, surfaceContainerHigh = card, surfaceContainerHighest = card,
        surfaceContainerLow = card,
    )
} else {
    val card = Color.White
    val page = lerp(accent, Color.White, 0.95f)
    lightColorScheme(
        primary = accent, onPrimary = Color.White,
        primaryContainer = lerp(accent, Color.White, 0.82f), onPrimaryContainer = Color(0xFF14201D),
        secondaryContainer = lerp(accent, Color.White, 0.86f), onSecondaryContainer = Color(0xFF14201D),
        tertiary = Color(0xFF9A5B00), background = page, surface = page,
        surfaceContainer = card, surfaceContainerHigh = card, surfaceContainerHighest = card,
        surfaceContainerLow = card,
    )
}
