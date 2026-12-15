package com.namazpadho.app

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.ContextCompat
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
            // 0 = notification, 1 = location, 2 = full-screen (box)
            var step by remember { mutableStateOf(0) }
            val ctx = LocalContext.current
            val notifLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { step = 1 }
            val locLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) { step = 2 }
            LaunchedEffect(step) {
                if (step == 0) {
                    if (Build.VERSION.SDK_INT >= 33 &&
                        ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED
                    ) {
                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        step = 1
                    }
                } else if (step == 1) {
                    val fine = ContextCompat.checkSelfPermission(
                        ctx, Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    val coarse = ContextCompat.checkSelfPermission(
                        ctx, Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!fine && !coarse) {
                        locLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    } else {
                        step = 2
                    }
                }
            }
             LaunchedEffect(app.city, app.address, app.lang, app.hijriAdj, app.first, app.last, app.hanafi, app.method, app.loggedIn) {
                if (app.loggedIn) {
                    NotifCfg.save(ctx, app)
                    NotifSched.schedule(ctx)
                }
            }
                        LaunchedEffect(step, app.loggedIn, app.autoLoc) {
                if (step >= 2 && app.loggedIn && app.autoLoc) {
                    while (true) {
                        autoLocate(ctx, app, false)
                        delay(5 * 60000L)
                    }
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
                        !app.loggedIn -> LoginScreenNew(app)
                        else -> HomeScreen(app)
                    }
                    // Teesra step: Full-screen ijazat ka box (tap par seedha settings)
                    if (step >= 2) PermissionPrompt()
                }
            }
        }
    }
}
