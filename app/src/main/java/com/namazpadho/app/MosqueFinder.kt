package com.namazpadho.app

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import org.json.JSONObject
import kotlin.math.*

data class Masjid(val name: String, val lat: Double, val lon: Double, val km: Double)

object MosqueFinder {

    var lastError = ""
    var allErrors = ""

    private val servers = listOf(
        "https://overpass-api.de/api/interpreter",
        "https://overpass.kumi.systems/api/interpreter",
        "https://overpass.openstreetmap.fr/api/interpreter"
    )

    fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return 2 * r * asin(sqrt(a))
    }

    // Background thread se call karna. Error par null deta hai.
    fun findOne(server: String, lat: Double, lon: Double, radiusM: Int): List<Masjid>? {
        return try {
            val q = "[out:json][timeout:25];" +
                "nwr[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"]" +
                "(around:$radiusM,$lat,$lon);out center;"
            val conn = URL(server).openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.doOutput = true
            conn.connectTimeout = 15000
            conn.readTimeout = 30000
            conn.setRequestProperty("User-Agent", "NamazPadho/1.0")
            conn.outputStream.use {
                it.write(("data=" + URLEncoder.encode(q, "UTF-8")).toByteArray())
            }
            if (conn.responseCode != 200) {
                lastError = "server code " + conn.responseCode
                return null
            }
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            val arr = JSONObject(text).getJSONArray("elements")
            val list = ArrayList<Masjid>()
            for (i in 0 until arr.length()) {
                val e = arr.getJSONObject(i)
                val tags = e.optJSONObject("tags")
                val name = tags?.optString("name")?.takeIf { it.isNotBlank() }
                    ?: tags?.optString("name:en")?.takeIf { it.isNotBlank() }
                    ?: "Masjid"
                val mLat: Double
                val mLon: Double
                if (e.has("lat")) {
                    mLat = e.getDouble("lat"); mLon = e.getDouble("lon")
                } else if (e.has("center")) {
                    val c = e.getJSONObject("center")
                    mLat = c.getDouble("lat"); mLon = c.getDouble("lon")
                } else continue
                list.add(Masjid(name, mLat, mLon, distanceKm(lat, lon, mLat, mLon)))
            }
            list.sortedBy { it.km }.take(20)
        } catch (e: Exception) {
            lastError = e.toString()
            null
        }
    }

    fun find(lat: Double, lon: Double, radiusM: Int = 5000): List<Masjid>? {
        lastError = ""
        allErrors = ""
        for (s in servers) {
            val r = findOne(s, lat, lon, radiusM)
            if (r != null) return r
            allErrors += s.substringAfter("//").substringBefore("/") + ": " + lastError + "\n"
        }
        return null
    }
}
