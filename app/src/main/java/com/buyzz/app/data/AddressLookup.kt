package com.buyzz.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class PinArea(val name: String, val district: String, val state: String)

data class PlaceInfo(val line: String, val city: String, val state: String, val pincode: String)

object AddressLookup {
    private fun get(url: String): String? = try {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 10000
        c.readTimeout = 15000
        c.setRequestProperty("User-Agent", "Buyzz/1.0 (com.buyzz.app)")
        c.setRequestProperty("Accept-Language", "en")
        val s = if (c.responseCode == 200) c.inputStream.bufferedReader().use { it.readText() } else null
        c.disconnect()
        s
    } catch (e: Exception) {
        android.util.Log.w("Buyzz", e)
        null
    }

    suspend fun pincode(pin: String): List<PinArea> = withContext(Dispatchers.IO) {
        val s = get("https://api.postalpincode.in/pincode/$pin") ?: return@withContext emptyList()
        try {
            val root = JSONArray(s).getJSONObject(0)
            if (root.optString("Status") != "Success") return@withContext emptyList()
            val po = root.getJSONArray("PostOffice")
            (0 until po.length()).map {
                val o = po.getJSONObject(it)
                PinArea(o.optString("Name"), o.optString("District"), o.optString("State"))
            }
        } catch (e: Exception) {
            android.util.Log.w("Buyzz", e)
            emptyList()
        }
    }

    suspend fun geocode(area: PinArea, pin: String): Pair<Double, Double>? = withContext(Dispatchers.IO) {
        val queries = listOf("${area.name}, ${area.district}, ${area.state}, India", "$pin, India")
        for (q in queries) {
            val s = get("https://nominatim.openstreetmap.org/search?format=json&limit=1&countrycodes=in&q=" + URLEncoder.encode(q, "UTF-8")) ?: continue
            try {
                val a = JSONArray(s)
                if (a.length() > 0) {
                    val o = a.getJSONObject(0)
                    return@withContext Pair(o.getString("lat").toDouble(), o.getString("lon").toDouble())
                }
            } catch (e: Exception) {
                android.util.Log.w("Buyzz", e)
            }
        }
        null
    }

    suspend fun reverse(lat: Double, lng: Double): PlaceInfo? = withContext(Dispatchers.IO) {
        val s = get("https://nominatim.openstreetmap.org/reverse?format=jsonv2&addressdetails=1&lat=$lat&lon=$lng") ?: return@withContext null
        try {
            val a = JSONObject(s).optJSONObject("address") ?: return@withContext null
            val line = listOf(a.optString("road"), a.optString("neighbourhood"), a.optString("suburb"))
                .filter { it.isNotBlank() }.distinct().joinToString(", ")
            val city = listOf(a.optString("city"), a.optString("town"), a.optString("village"), a.optString("state_district"))
                .firstOrNull { it.isNotBlank() } ?: ""
            PlaceInfo(line, city, a.optString("state"), a.optString("postcode"))
        } catch (e: Exception) {
            android.util.Log.w("Buyzz", e)
            null
        }
    }
}