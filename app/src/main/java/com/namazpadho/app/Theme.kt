package com.namazpadho.app

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

data class AppTheme(
    val name: String,
    val bg: Color,
    val bar: Color,
    val card: Color,
    val accent: Color,
    val onAccent: Color,
    val text: Color,
    val subText: Color,
    val line: Color,
    val mosque: Int
)

object Themes {
    val all = listOf(
        AppTheme("Green", Color(0xFF0F4D44), Color(0xFF0B3D36), Color(0xFF17645A), Color(0xFF2ED08A), Color(0xFF04281F), Color.White, Color(0xFFC5E6DC), Color(0xFF2C7F73), R.drawable.mosque_green),
        AppTheme("Golden", Color(0xFF4A3410), Color(0xFF3A290C), Color(0xFF5E4416), Color(0xFFF2B33D), Color(0xFF2B1D00), Color.White, Color(0xFFF0DDB3), Color(0xFF8A6A25), R.drawable.mosque),
        AppTheme("Sunset", Color(0xFF3D1A5B), Color(0xFF2E1247), Color(0xFF51286F), Color(0xFFE0469C), Color.White, Color.White, Color(0xFFE3C9F0), Color(0xFF7C4A9C), R.drawable.mosque_sunset),
        AppTheme("Light", Color(0xFFF3F8FF), Color.White, Color.White, Color(0xFF2F80ED), Color.White, Color(0xFF14243A), Color(0xFF6B7A90), Color(0xFFD5E2F2), R.drawable.mosque_light),
        AppTheme("Night", Color(0xFF0A1B3D), Color(0xFF081530), Color(0xFF11295A), Color(0xFF2F80ED), Color.White, Color.White, Color(0xFFB5C6E6), Color(0xFF22408A), R.drawable.mosque_night),
        AppTheme("Pastel", Color(0xFFFBF6E9), Color.White, Color.White, Color(0xFF7BD9A5), Color(0xFF0C3A28), Color(0xFF2A3A33), Color(0xFF7C8A83), Color(0xFFE3E8D6), R.drawable.mosque_pastel)
    )
}

val LocalTheme = compositionLocalOf { Themes.all[3] }

object C {
    val Deep = Color(0xFF04210C)
    val Green = Color(0xFF0B4D1A)
    val Bright = Color(0xFF5FE03A)
    val Gold = Color(0xFFFFD640)
}
