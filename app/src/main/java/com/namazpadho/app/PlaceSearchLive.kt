package com.namazpadho.app

import android.content.Context
import android.location.Geocoder
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject

private data class LivePlace(val name: String, val full: String, val lat: Double, val lon: Double)

private fun photonSearch(q: String): List<LivePlace>? {
    return try {
        val url = "https://photon.komoot.io/api/?q=" + URLEncoder.encode(q, "UTF-8") +
            "&limit=10&lang=en&bbox=68,6,98,36"
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 10000
        conn.readTimeout = 15000
        conn.setRequestProperty("User-Agent", "NamazPadho/1.0")
        if (conn.responseCode != 200) return null
        val text = conn.inputStream.bufferedReader().use { it.readText() }
        val arr = JSONObject(text).getJSONArray("features")
        val out = ArrayList<LivePlace>()
        for (i in 0 until arr.length()) {
            val f = arr.getJSONObject(i)
            val p = f.getJSONObject("properties")
            if (p.optString("countrycode") != "IN") continue
            val name = p.optString("name")
            if (name.isBlank()) continue
            val c = f.getJSONObject("geometry").getJSONArray("coordinates")
            val full = listOf(name, p.optString("district"), p.optString("county"), p.optString("state"))
                .filter { it.isNotBlank() }
                .distinct()
                .joinToString(", ")
            out.add(LivePlace(name, full, c.getDouble(1), c.getDouble(0)))
        }
        out
    } catch (e: Exception) {
        null
    }
}

@Suppress("DEPRECATION")
private fun phoneSearch(ctx: Context, q: String): List<LivePlace>? {
    return try {
        if (!Geocoder.isPresent()) return null
        val list = Geocoder(ctx, Locale("en", "IN")).getFromLocationName("$q, India", 8)
            ?: return emptyList()
        list.filter { it.hasLatitude() && it.hasLongitude() }.map { a ->
            val name = a.locality ?: a.subLocality ?: a.featureName ?: q
            val full = listOfNotNull(name, a.subAdminArea, a.adminArea).distinct().joinToString(", ")
            LivePlace(name, full, a.latitude, a.longitude)
        }
    } catch (e: Exception) {
        null
    }
}

@Composable
fun PlaceSearchBoxLive(app: AppState, onClose: () -> Unit) {
    val th = LocalTheme.current
    val ctx = LocalContext.current
    var q by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<LivePlace>>(emptyList()) }
    var status by remember { mutableStateOf("") }

    LaunchedEffect(q) {
        val text = q.trim()
        if (text.length < 3) {
            results = emptyList()
            status = ""
            return@LaunchedEffect
        }
        delay(600)
        status = "Dhoondh rahe hain..."
        var r = withContext(Dispatchers.IO) { photonSearch(text) }
        if (r.isNullOrEmpty()) {
            val r2 = withContext(Dispatchers.IO) { phoneSearch(ctx, text) }
            if (!r2.isNullOrEmpty() || r == null) r = r2
        }
        if (r == null) {
            results = emptyList()
            status = "Search nahi chali. Internet check karein."
        } else if (r.isEmpty()) {
            results = emptyList()
            status = "Koi jagah nahi mili. Gaon ke saath district bhi likhein."
        } else {
            results = r
            status = ""
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = th.text,
        unfocusedTextColor = th.text,
        focusedBorderColor = th.accent,
        unfocusedBorderColor = th.line,
        cursorColor = th.accent,
        focusedPlaceholderColor = th.subText,
        unfocusedPlaceholderColor = th.subText
    )

    Text("🔎 Gaon / shehar likhein", color = th.subText, fontSize = 13.sp)
    Spacer(Modifier.height(6.dp))
    OutlinedTextField(
        value = q,
        onValueChange = { q = it },
        singleLine = true,
        placeholder = { Text("Jaise: Sarkara Khas Moradabad") },
        shape = RoundedCornerShape(24.dp),
        colors = fieldColors,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(6.dp))
    if (status.isNotEmpty()) Text(status, color = th.subText, fontSize = 13.sp)
    results.forEach { p ->
        Text(
            p.full,
            color = th.text,
            fontSize = 16.sp,
            modifier = Modifier.fillMaxWidth()
                .clickable {
                    app.chooseCity(p.name, p.lat, p.lon)
                    onClose()
                }
                .padding(vertical = 9.dp)
        )
    }
    Spacer(Modifier.height(8.dp))
}
