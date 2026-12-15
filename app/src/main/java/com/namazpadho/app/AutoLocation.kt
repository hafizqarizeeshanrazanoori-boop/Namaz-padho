package com.namazpadho.app

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.util.Consumer
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

@SuppressLint("MissingPermission")
private fun lastKnown(ctx: Context): Location? {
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

// Taza (fresh) location: pehle GPS, phir network, aakhir mein last known
@SuppressLint("MissingPermission")
private suspend fun freshLocation(ctx: Context): Location? {
    val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val fine = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    if (!fine && !coarse) return null
    val providers = ArrayList<String>()
    if (fine && lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) providers.add(LocationManager.GPS_PROVIDER)
    if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) providers.add(LocationManager.NETWORK_PROVIDER)
    for (p in providers) {
        val l = withTimeoutOrNull(12000L) {
            suspendCancellableCoroutine<Location?> { cont ->
                val cs = android.os.CancellationSignal()
                cont.invokeOnCancellation { cs.cancel() }
                try {
                    LocationManagerCompat.getCurrentLocation(
                        lm, p, cs, ContextCompat.getMainExecutor(ctx),
                        Consumer<Location?> { loc -> if (cont.isActive) cont.resume(loc) }
                    )
                } catch (e: Exception) {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
        if (l != null) return l
    }
    return lastKnown(ctx)
}

// Chhota naam (city) aur poora pata (mohalla, gaon/sheher, zila, state, pincode)
@Suppress("DEPRECATION")
fun fullAddress(ctx: Context, lat: Double, lon: Double): Pair<String, String> {
    return try {
        val list = Geocoder(ctx, Locale.getDefault()).getFromLocation(lat, lon, 5)
        val a = list?.firstOrNull()
        if (a == null) {
            Pair("My Location", "")
        } else {
            val short = a.locality ?: a.subAdminArea ?: a.adminArea ?: "My Location"
            val parts = ArrayList<String>()
            fun add(s: String?) {
                val t = s?.trim()
                if (t.isNullOrBlank()) return
                if (parts.any { it.contains(t, true) || t.contains(it, true) }) return
                parts.add(t)
            }
            val road = list.firstOrNull { !it.thoroughfare.isNullOrBlank() }?.thoroughfare
            val pin = list.firstOrNull { !it.postalCode.isNullOrBlank() }?.postalCode
            add(a.featureName)
            add(road)
            add(a.subLocality)
            add(a.locality)
            if (a.locality.isNullOrBlank()) add(a.subAdminArea)
            add(listOfNotNull(a.adminArea, pin).joinToString(" "))
            val full = if (parts.isEmpty()) (a.getAddressLine(0) ?: "") else parts.joinToString(", ")
            Pair(short, full)
        }
    } catch (e: Exception) {
        Pair("My Location", "")
    }
}

// true = location mil gayi. force = false ho to 2 km se kam hilne par kuch nahi badalta
suspend fun autoLocate(ctx: Context, app: AppState, force: Boolean): Boolean {
    val loc = freshLocation(ctx) ?: return false
    if (!force && app.address.isNotEmpty()) {
        val r = FloatArray(1)
        Location.distanceBetween(PrayerCalc.lat, PrayerCalc.lon, loc.latitude, loc.longitude, r)
        if (r[0] < 2000f) return true
    }
    val pair = withContext(Dispatchers.IO) { fullAddress(ctx, loc.latitude, loc.longitude) }
    app.chooseAuto(pair.first, loc.latitude, loc.longitude, pair.second)
    return true
}
