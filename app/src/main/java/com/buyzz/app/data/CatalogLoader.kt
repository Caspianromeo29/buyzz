package com.buyzz.app.data

import com.buyzz.app.BuildConfig

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

data class SubInfo(
    val key: String,
    val category: String,
    val sub: String,
    val count: Int,
    val hidden: Boolean,
    val tile: String,
    val tileLight: String
)

object CatalogLoader {
    const val BASE_URL = "http://${BuildConfig.SERVER_HOST}:8081/v1/"
    const val IMG_URL = "http://${BuildConfig.SERVER_HOST}:8081/img/"
    const val TILE_URL = "http://${BuildConfig.SERVER_HOST}:8081/tiles/"

    private val catalogNames = mapOf("Toys & Kids" to "Toys")

    private val loaded = ConcurrentHashMap<String, List<Product>>()
    private val loadedSub = ConcurrentHashMap<String, List<Product>>()

    @Volatile
    private var index: JSONObject? = null

    fun catalogName(category: String): String = catalogNames[category] ?: category

    fun products(category: String): List<Product> = loaded[category] ?: emptyList()

    fun products(category: String, subCategory: String): List<Product> =
        products(category).filter { it.subCategory == subCategory }

    suspend fun subs(context: Context, category: String): List<SubInfo> {
        val idx = loadIndex(context) ?: return emptyList()
        val arr = idx.optJSONArray("subcategories") ?: return emptyList()
        val name = catalogName(category)
        val out = ArrayList<SubInfo>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (o.optString("category") != name) continue
            out.add(
                SubInfo(
                    o.optString("key"),
                    category,
                    o.optString("sub"),
                    o.optInt("count"),
                    o.optBoolean("hidden"),
                    o.optString("tile"),
                    o.optString("tile_light")
                )
            )
        }
        return out
    }

    suspend fun load(context: Context, category: String): List<Product> {
        loaded[category]?.let { return it }
        val keys = subs(context, category).filter { !it.hidden }
        if (keys.isEmpty()) return emptyList()
        val all = coroutineScope {
            keys.map { s -> async { loadKey(context, category, s.key) } }.awaitAll().flatten()
        }
        if (all.isNotEmpty()) loaded[category] = all
        return all
    }

    suspend fun loadSub(context: Context, category: String, sub: String): List<Product> {
        val info = subs(context, category).firstOrNull { it.sub == sub } ?: return emptyList()
        return loadKey(context, category, info.key)
    }

    data class SearchEntry(val id: String, val name: String, val key: String)

    @Volatile
    private var searchEntries: List<SearchEntry>? = null

    private fun appCategoryName(catalog: String): String =
        catalogNames.entries.firstOrNull { it.value == catalog }?.key ?: catalog

    private suspend fun loadSearchEntries(context: Context): List<SearchEntry> {
        searchEntries?.let { return it }
        val text = withContext(Dispatchers.IO) { fetch(context, "search.json") } ?: return emptyList()
        val arr = try {
            JSONArray(text)
        } catch (e: Exception) {
            android.util.Log.w("Buyzz", e)
            return emptyList()
        }
        val out = ArrayList<SearchEntry>(arr.length())
        for (i in 0 until arr.length()) {
            val a = arr.optJSONArray(i) ?: continue
            if (a.length() >= 3) out.add(SearchEntry(a.optString(0), a.optString(1), a.optString(2)))
        }
        searchEntries = out
        return out
    }

    suspend fun search(context: Context, query: String): List<Product> {
        val tokens = query.trim().lowercase().split(" ").filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return emptyList()
        val hits = loadSearchEntries(context)
            .filter { e ->
                val h = e.name.lowercase()
                tokens.all { h.contains(it) }
            }
            .take(60)
        if (hits.isEmpty()) return emptyList()
        val idx = loadIndex(context) ?: return emptyList()
        val arr = idx.optJSONArray("subcategories") ?: return emptyList()
        val keyCat = HashMap<String, String>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            keyCat[o.optString("key")] = appCategoryName(o.optString("category"))
        }
        val lists = coroutineScope {
            hits.map { it.key }.distinct()
                .map { k -> async { k to loadKey(context, keyCat[k] ?: "", k) } }
                .awaitAll()
                .toMap()
        }
        return hits.mapNotNull { h -> lists[h.key]?.firstOrNull { it.id == h.id } }
    }

    suspend fun byIds(context: Context, ids: Set<String>): List<Product> {
        if (ids.isEmpty()) return emptyList()
        val hits = loadSearchEntries(context).filter { it.id in ids }
        if (hits.isEmpty()) return emptyList()
        val idx = loadIndex(context) ?: return emptyList()
        val arr = idx.optJSONArray("subcategories") ?: return emptyList()
        val keyCat = HashMap<String, String>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            keyCat[o.optString("key")] = appCategoryName(o.optString("category"))
        }
        val lists = coroutineScope {
            hits.map { it.key }.distinct()
                .map { k -> async { k to loadKey(context, keyCat[k] ?: "", k) } }
                .awaitAll()
                .toMap()
        }
        return hits.mapNotNull { h -> lists[h.key]?.firstOrNull { it.id == h.id } }
    }

    private suspend fun loadKey(context: Context, category: String, key: String): List<Product> {
        loadedSub[key]?.let { return it.map { p -> p.copy(category = category) } }
        val text = withContext(Dispatchers.IO) { fetch(context, "$key.json") } ?: return emptyList()
        val list = parse(category, text)
        if (list.isNotEmpty()) {
            loadedSub[key] = list
            ProductStore.save(list)
        }
        return list
    }

    private suspend fun loadIndex(context: Context): JSONObject? {
        index?.let { return it }
        val text = withContext(Dispatchers.IO) { fetch(context, "index.json") } ?: return null
        val obj = try {
            JSONObject(text)
        } catch (e: Exception) {
            android.util.Log.w("Buyzz", e)
            null
        }
        index = obj
        return obj
    }

    private fun fetch(context: Context, name: String): String? {
        val cache = File(context.filesDir, "catalog_v1/$name")
        try {
            val conn = URL(BASE_URL + name).openConnection() as HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 20000
            if (conn.responseCode == 200) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                cache.parentFile?.mkdirs()
                cache.writeText(body)
                return body
            }
        } catch (e: Exception) {
            android.util.Log.w("Buyzz", e)
        }
        return if (cache.exists()) cache.readText() else null
    }

    private fun strings(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val out = ArrayList<String>()
        for (i in 0 until arr.length()) {
            val s = arr.opt(i)?.toString().orEmpty()
            if (s.isNotBlank()) out.add(s)
        }
        return out
    }

    private fun parse(category: String, text: String): List<Product> {
        val arr = try {
            JSONArray(text)
        } catch (e: Exception) {
            android.util.Log.w("Buyzz", e)
            return emptyList()
        }
        val out = ArrayList<Product>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val id = o.optString("id")
            val name = o.optString("name")
            val images = strings(o.optJSONArray("images")).map { IMG_URL + it }
            if (id.isBlank() || name.isBlank() || images.isEmpty()) continue
            val price = o.optInt("price")
            var mrp = o.optInt("mrp", price)
            if (mrp < price) mrp = price
            val discount = if (mrp > price && mrp > 0) (mrp - price) * 100 / mrp else 0
            val brand = o.optString("brand")
            val specs = ArrayList<Pair<String, String>>()
            val sa = o.optJSONArray("specs")
            if (sa != null) {
                for (j in 0 until sa.length()) {
                    val pair = sa.optJSONArray(j) ?: continue
                    if (pair.length() >= 2) specs.add(pair.optString(0) to pair.optString(1))
                }
            }
            val thumb = o.optString("thumb")
            val sections = ArrayList<Pair<String, List<Pair<String, String>>>>()
            val sec = o.optJSONArray("sections")
            if (sec != null) {
                for (j in 0 until sec.length()) {
                    val so = sec.optJSONObject(j) ?: continue
                    val ra = so.optJSONArray("rows") ?: continue
                    val rows = ArrayList<Pair<String, String>>()
                    for (k in 0 until ra.length()) {
                        val pr = ra.optJSONArray(k) ?: continue
                        if (pr.length() >= 2) rows.add(pr.optString(0) to pr.optString(1))
                    }
                    if (rows.isNotEmpty()) sections.add(so.optString("title") to rows)
                }
            }
            out.add(
                Product(
                    id = id,
                    name = name,
                    category = category,
                    price = price,
                    discountPercent = discount,
                    originalPrice = mrp,
                    rating = o.optDouble("rating", 0.0).toFloat(),
                    reviewCount = o.optInt("rating_count"),
                    seller = brand.ifBlank { "Buyzz Store" },
                    imageKeyword = "",
                    description = o.optString("description"),
                    subCategory = o.optString("sub"),
                    brand = brand,
                    imageUrl = images.first(),
                    source = o.optString("source"),
                    urgencyText = "",
                    attributes = specs.toMap(),
                    quantity = o.optString("quantity"),
                    images = images,
                    thumbUrl = if (thumb.isBlank()) images.first() else IMG_URL + thumb,
                    specs = specs,
                    sections = sections,
                    deliveryDays = o.optInt("delivery_days"),
                    freeDelivery = o.optBoolean("free_delivery"),
                    offers = strings(o.optJSONArray("offers")),
                    credits = strings(o.optJSONArray("credits"))
                )
            )
        }
        return out
    }
}