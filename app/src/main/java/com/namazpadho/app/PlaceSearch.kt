package com.namazpadho.app

import android.content.Context
import android.location.Geocoder
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class Place(val name: String, val full: String, val lat: Double, val lon: Double)

@Suppress("DEPRECATION")
private fun searchPlaces(ctx: Context, q: String): List<Place>? {
    return try {
        if (!Geocoder.isPresent()) return null
        val list = Geocoder(ctx, Locale("en", "IN")).getFromLocationName("$q, India", 8)
            ?: return emptyList()
        list.filter { it.hasLatitude() && it.hasLongitude() }.map { a ->
            val name = a.locality ?: a.subLocality ?: a.featureName ?: q
            val full = listOfNotNull(name, a.subAdminArea, a.adminArea).distinct().joinToString(", ")
            Place(name, full, a.latitude, a.longitude)
        }
    } catch (e: Exception) {
        null
    }
}

@Composable
fun PlaceSearchBox(app: AppState, onClose: () -> Unit) {
    val th = LocalTheme.current
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var q by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<Place>>(emptyList()) }
    var status by remember { mutableStateOf("") }

    fun go() {
        val text = q.trim()
        if (text.length < 3) {
            status = "Kam se kam 3 akshar likhein"
            return
        }
        scope.launch {
            status = "Dhoondh rahe hain..."
            results = emptyList()
            val r = withContext(Dispatchers.IO) { searchPlaces(ctx, text) }
            if (r == null) {
                status = "Search nahi chali. Internet aur Google services check karein."
            } else if (r.isEmpty()) {
                status = "Koi jagah nahi mili. Naam dusre tarah se likhein."
            } else {
                status = ""
                results = r
            }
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

    Text("🔎 Gaon / shehar dhoondhein", color = th.subText, fontSize = 13.sp)
    Spacer(Modifier.height(6.dp))
    OutlinedTextField(
        value = q,
        onValueChange = { q = it },
        singleLine = true,
        placeholder = { Text("Jaise: Sarkara Khas") },
        shape = RoundedCornerShape(24.dp),
        colors = fieldColors,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { go() }),
        modifier = Modifier.fillMaxWidth()
    )
    Text(
        "Search",
        color = th.accent,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.clickable { go() }.padding(vertical = 10.dp)
    )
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
