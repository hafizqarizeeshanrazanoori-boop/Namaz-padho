package com.namazpadho.app

import android.app.Activity
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = AppState(getSharedPreferences("namaz", Context.MODE_PRIVATE))
        setContent {
            var splash by remember { mutableStateOf(true) }
            var tick by remember { mutableStateOf(0) }
            LaunchedEffect(Unit) {
                while (true) {
                    delay(60000)
                    tick++
                }
            }
            val theme = remember(app.themeMode, tick) { ThemePick.pick(app.themeMode) }
            val light = theme.bg.luminance() > 0.5f
            val view = LocalView.current
            SideEffect {
                val w = (view.context as Activity).window
                val c = WindowCompat.getInsetsController(w, view)
                c.isAppearanceLightStatusBars = light
                c.isAppearanceLightNavigationBars = light
            }
            val dir = if (app.lang in L.rtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            CompositionLocalProvider(
                LocalLayoutDirection provides dir,
                LocalTheme provides theme
            ) {
                Box(Modifier.fillMaxSize().background(theme.bg)) {
                    when {
                        splash -> SplashScreen { splash = false }
                        !app.loggedIn -> LoginScreen(app)
                        else -> HomeScreen(app)
                    }
                }
            }
        }
    }
}
