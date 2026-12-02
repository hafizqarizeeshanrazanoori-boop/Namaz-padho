package com.namazpadho.app

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun NearbyMasjidPage(
    lat: Double,
    lon: Double,
    cityName: String,
    onLocationClick: () -> Unit,
    bg: Color = Color(0xFF0B1F14),
    card: Color = Color(0xFF123524),
    accent: Color = Color(0xFF2ECC71),
    textColor: Color = Color.White,
    subColor: Color = Color(0xFFB0C4B8)
) {
    val context = LocalContext.current
    var loading by remember { mutableStateOf(true) }
    var list by remember { mutableStateOf<List<Masjid>?>(null) }
    var retry by remember { mutableStateOf(0) }

    LaunchedEffect(lat, lon, retry) {
        loading = true
        list = withContext(Dispatchers.IO) { MosqueFinder.find(lat, lon) }
        loading = false
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(bg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // 1. Tutorial video ki jagah (16:9)
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(20.dp))
                .background(card)
                .border(2.dp, accent, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("▶", color = accent, fontSize = 40.sp)
                Spacer(Modifier.height(6.dp))
                Text("Tutorial video jald aayegi", color = subColor, fontSize = 14.sp)
            }
        }

        Spacer(Modifier.height(14.dp))

        // 2. Location ki patti
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(30.dp))
                .background(card)
                .border(1.5.dp, accent, RoundedCornerShape(30.dp))
                .clickable { onLocationClick() }
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("📍 Your Location", color = textColor, fontSize = 17.sp, modifier = Modifier.weight(1f))
            Text("$cityName ▾", color = textColor, fontSize = 16.sp)
        }

        Spacer(Modifier.height(14.dp))

        // 3. Masjid ki list
        if (loading) {
            Text("Masjid dhoondh rahe hain...", color = subColor, fontSize = 15.sp,
                modifier = Modifier.padding(8.dp))
        } else if (list == null) {
            Text("Internet ya server ki problem. Dobara try karein.", color = subColor,
                fontSize = 15.sp, modifier = Modifier.padding(8.dp))
            Text("Retry", color = accent, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { retry++ }.padding(8.dp))
        } else if (list!!.isEmpty()) {
            Text("Aas-paas koi masjid nahi mili.", color = subColor, fontSize = 15.sp,
                modifier = Modifier.padding(8.dp))
        } else {
            list!!.forEach { m ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(card)
                        .border(1.5.dp, accent, RoundedCornerShape(24.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(52.dp).clip(CircleShape).border(2.dp, accent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Text("🕌", fontSize = 26.sp) }

                    Spacer(Modifier.width(12.dp))

                    Column(Modifier.weight(1f)) {
                        Text(m.name, color = textColor, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text(String.format("%.1f km", m.km), color = subColor, fontSize = 14.sp)
                    }

                    Text(
                        "View Map",
                        color = textColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(accent)
                            .clickable {
                                val uri = Uri.parse(
                                    "geo:${m.lat},${m.lon}?q=${m.lat},${m.lon}(${Uri.encode(m.name)})"
                                )
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                } catch (e: Exception) { }
                            }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
