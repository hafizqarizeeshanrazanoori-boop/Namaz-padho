package com.namazpadho.app

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.platform.LocalView
import androidx.compose.runtime.SideEffect
import android.view.Gravity
import androidx.core.content.ContextCompat

private fun locationAllowed(ctx: Context): Boolean {
    return ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
}

private fun fullScreenAllowed(ctx: Context): Boolean {
    if (Build.VERSION.SDK_INT < 34) return true
    return try {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.javaClass.getMethod("canUseFullScreenIntent").invoke(nm) as Boolean
    } catch (e: Exception) {
        true
    }
}

private fun openAppSettings(ctx: Context) {
    try {
        ctx.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + ctx.packageName))
        )
    } catch (e: Exception) {
    }
}

@Composable
fun PermissionPrompt() {
    val th = LocalTheme.current
    val ctx = LocalContext.current
    var tick by remember { mutableStateOf(0) }
    var skipped by remember { mutableStateOf(false) }

    val locLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        tick++
        // Popup se na mile to seedha app ki settings khol do
        if (!locationAllowed(ctx)) openAppSettings(ctx)
    }

    // Settings se wapas aane par dobara jaanch
    DisposableEffect(Unit) {
        val lc = (ctx as? androidx.lifecycle.LifecycleOwner)?.lifecycle
        val obs = androidx.lifecycle.LifecycleEventObserver { _, e ->
            if (e == androidx.lifecycle.Lifecycle.Event.ON_RESUME) tick++
        }
        lc?.addObserver(obs)
        onDispose { lc?.removeObserver(obs) }
    }

    val locOk = tick >= 0 && locationAllowed(ctx)
    val fsOk = tick >= 0 && fullScreenAllowed(ctx)
    if (skipped || (locOk && fsOk)) return

    Dialog(onDismissRequest = { skipped = true }) {
    val win = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect { win?.setGravity(Gravity.CENTER) }
        Column(
            Modifier.clip(RoundedCornerShape(24.dp))
                .background(th.card)
                .padding(20.dp)
        ) {
            Text(
                "Kuch ijazat chahiye",
                color = th.text,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Neeche ke option par tap karein aur allow kar dein.",
                color = th.subText,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(10.dp))
            if (!locOk) {
                Text(
                    "📍 Location allow karein (namaz ke sahi waqt ke liye)",
                    color = th.accent,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth().clickable {
                        locLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }.padding(vertical = 10.dp)
                )
            }
            if (!fsOk) {
                Text(
                    "📞 Full-screen notification allow karein (call screen apne aap kholne ke liye)",
                    color = th.accent,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth().clickable {
                        try {
                            ctx.startActivity(
                                Intent("android.settings.MANAGE_APP_USE_FULL_SCREEN_INTENT")
                                    .setData(Uri.parse("package:" + ctx.packageName))
                            )
                        } catch (e: Exception) {
                            openAppSettings(ctx)
                        }
                    }.padding(vertical = 10.dp)
                )
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End
            ) {
                TextButton(onClick = { skipped = true }) {
                    Text("Baad mein", color = th.subText)
                }
            }
        }
    }
}
