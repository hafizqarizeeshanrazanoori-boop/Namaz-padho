package com.namazpadho.app

import android.content.Context
import android.location.Geocoder
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Rates {
    private const val DATA_KEY = "579b464db66ec23bdd000001c9c0af1e4e3a4cc74b7503739e86459e "
    private const val RES = "9ef84268-d588-465a-a308-a864a43d0070"

    var silverPerGram by mutableStateOf(152.57)
    var wheatPerKg by mutableStateOf(30.0)
    var wheatDate by mutableStateOf("")
    var silverDate by mutableStateOf("")
    var wheatPlace by mutableStateOf("")
    private var loaded = false

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")
    private fun key(d: String) = d.substring(6) + d.substring(3, 5) + d.substring(0, 2)

    fun daysAgo(date: String): Int {
        val d = try { SimpleDateFormat("dd/MM/yyyy", Locale.US).parse(date) } catch (e: Exception) { null }
            ?: return -1
        return ((System.currentTimeMillis() - d.time) / 86400000L).toInt().coerceAtLeast(0)
    }

    fun load(c: Context) {
        if (loaded) return
        loaded = true
        val p = c.getSharedPreferences("rates", 0)
        p.getString("silver", null)?.toDoubleOrNull()?.let { silverPerGram = it }
        p.getString("wheat", null)?.toDoubleOrNull()?.let { wheatPerKg = it }
        wheatDate = p.getString("wheatDate", "") ?: ""
        silverDate = p.getString("silverDate", "") ?: ""
        wheatPlace = p.getString("wheatPlace", "") ?: ""
    }

    private fun get(u: String): String? = try {
        val cn = URL(u).openConnection() as HttpURLConnection
        cn.connectTimeout = 15000
        cn.readTimeout = 15000
        cn.inputStream.bufferedReader().use { it.readText() }
    } catch (e: Exception) { null }

    private fun fetchSilver(): Double? = try {
        val usd = JSONObject(get("https://api.gold-api.com/price/XAG")!!).getDouble("price")
        val inr = JSONObject(get("https://open.er-api.com/v6/latest/USD")!!)
            .getJSONObject("rates").getDouble("INR")
        usd / 31.1035 * inr
    } catch (e: Exception) { null }

    // returns Triple(kg rate, date, market)
    private fun fetchWheat(state: String, district: String): Triple<Double, String, String>? {
        for (d in listOf(district, "")) {
            try {
                var u = "https://api.data.gov.in/resource/$RES?api-key=$DATA_KEY&format=json&limit=200" +
                    "&filters[commodity]=Wheat&filters[state.keyword]=${enc(state)}"
                if (d.isNotEmpty()) u += "&filters[district]=${enc(d)}"
                val arr = JSONObject(get(u) ?: continue).optJSONArray("records") ?: continue
                if (arr.length() == 0) continue
                var best = ""
                for (i in 0 until arr.length()) {
                    val dt = arr.getJSONObject(i).getString("arrival_date")
                    if (best == "" || key(dt) > key(best)) best = dt
                }
                var sum = 0.0; var n = 0; var mk = ""
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    if (o.getString("arrival_date") != best) continue
                    val m = o.optString("modal_price").toDoubleOrNull() ?: continue
                    if (n == 0) mk = o.optString("market")
                    sum += m; n++
                }
                if (n > 0) return Triple(sum / n / 100.0, best, mk)
            } catch (e: Exception) { }
        }
        return null
    }

    private fun place(c: Context): Pair<String, String> {
        return try {
            val a = Geocoder(c, Locale.US)
                .getFromLocation(PrayerCalc.lat, PrayerCalc.lon, 1)?.firstOrNull()
            var st = a?.adminArea ?: ""
            if (st == "Delhi") st = "NCT of Delhi"
            Pair(st, (a?.subAdminArea ?: "").replace(" District", ""))
        } catch (e: Exception) { Pair("", "") }
    }

    suspend fun sync(c: Context): Boolean {
        val s = withContext(Dispatchers.IO) { fetchSilver() }
        val w = withContext(Dispatchers.IO) {
            val (st, di) = place(c)
            if (st.isEmpty()) null else fetchWheat(st, di)
        }
        val p = c.getSharedPreferences("rates", 0).edit()
        if (s != null) {
            silverPerGram = s
            silverDate = SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date())
            p.putString("silver", s.toString()).putString("silverDate", silverDate)
        }
        if (w != null) {
            wheatPerKg = w.first
            wheatDate = w.second
            wheatPlace = w.third
            p.putString("wheat", w.first.toString()).putString("wheatDate", w.second)
                .putString("wheatPlace", w.third)
        }
        p.apply()
        return s != null || w != null
    }
}
