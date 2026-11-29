package com.namazpadho.app

import java.util.Calendar

object ThemePick {
    // mode: -1 = Auto (waqt ke hisaab se), warna Themes.all ka number
    fun pick(mode: Int): AppTheme {
        if (mode in Themes.all.indices) return Themes.all[mode]
        val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (h) {
            in 5..10 -> Themes.all[5]
            in 11..15 -> Themes.all[3]
            in 16..19 -> Themes.all[2]
            else -> Themes.all[4]
        }
    }
}
