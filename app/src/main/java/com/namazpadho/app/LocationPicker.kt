package com.namazpadho.app

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@SuppressLint("MissingPermission")
private fun lastLocation(ctx: Context): Location? {
    val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    var best: Location? = null
    for (p in lm.getProviders(true)) {
        val l = try {
            lm.getLastKnownLocation(p)
        } catch (e: SecurityException) {
            null
        }
        if (l != null) {
            val b = best
            if (b == null || l.accuracy < b.accuracy) best = l
        }
    }
    return best
}

@Suppress("DEPRECATION")
private fun cityName(ctx: Context, lat: Double, lon: Double): String {
    return try {
        val list = Geocoder(ctx, Locale.getDefault()).getFromLocation(lat, lon, 1)
        val a = list?.firstOrNull()
        a?.locality ?: a?.subAdminArea ?: a?.adminArea ?: "My Location"
    } catch (e: Exception) {
        "My Location"
    }
}

@Composable
fun LocationDialog(app: AppState, onClose: () -> Unit) {
    val th = LocalTheme.current
    val ctx = LocalContext.current
    val lang = app.lang
    val scope = rememberCoroutineScope()
    var msg by remember { mutableStateOf("") }

    fun useGps() {
        scope.launch {
            val loc = lastLocation(ctx)
            if (loc == null) {
                msg = "Turn on GPS and try again"
                return@launch
            }
            val name = withContext(Dispatchers.IO) { cityName(ctx, loc.latitude, loc.longitude) }
            app.chooseCity(name, loc.latitude, loc.longitude)
            onClose()
        }
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { ok ->
        if (ok) useGps() else msg = tr("location_denied", lang)
    }

    AlertDialog(
        onDismissRequest = onClose,
        containerColor = th.card,
        titleContentColor = th.text,
        textContentColor = th.text,
        title = { Text(tr("location", lang)) },
        text = {
            Column {
                Text(
                    "📍 " + tr("my_location", lang),
                    color = th.accent,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                        .clickable {
                            val has = ContextCompat.checkSelfPermission(
                                ctx,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (has) useGps() else launcher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }
                        .padding(vertical = 10.dp)
                )
                if (msg.isNotEmpty()) Text(msg, color = th.subText, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Text(tr("choose_city", lang), color = th.subText, fontSize = 13.sp)
                LazyColumn(Modifier.height(280.dp)) {
                    items(Cities.all) { c ->
                        val on = c.name == app.city
                        Text(
                            (if (on) "✓ " else "") + c.name,
                            color = if (on) th.accent else th.text,
                            fontSize = 17.sp,
                            modifier = Modifier.fillMaxWidth()
                                .clickable {
                                    app.chooseCity(c.name, c.lat, c.lon)
                                    onClose()
                                }
                                .padding(vertical = 9.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) {
                Text(L.t("close", lang), color = th.accent)
            }
        }
    )
}
