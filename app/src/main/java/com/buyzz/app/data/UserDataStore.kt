package com.buyzz.app.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class UserProfile(
    val name: String = "",
    val photoUri: String = "",
    val gender: String = "",
    val dob: String = "",
    val city: String = "",
    val mobile: String = ""
)

data class Address(
    val id: String = UUID.randomUUID().toString(),
    val label: String = "Home",
    val fullName: String = "",
    val phone: String = "",
    val line1: String = "",
    val line2: String = "",
    val city: String = "",
    val state: String = "",
    val pincode: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0
) {
    fun summary(): String {
        val parts = listOf(line1, city, pincode).filter { it.isNotBlank() }
        return parts.joinToString(", ")
    }

    fun full(): String {
        val parts = listOf(line1, line2, city, state, pincode).filter { it.isNotBlank() }
        return parts.joinToString(", ")
    }
}

data class OrderItem(
    val productId: String,
    val name: String,
    val imageUrl: String,
    val imageKeyword: String,
    val category: String,
    val price: Int,
    val originalPrice: Int,
    val qty: Int
)

data class Order(
    val id: String,
    val time: Long,
    val status: String,
    val items: List<OrderItem>,
    val address: Address?,
    val subtotal: Int,
    val savings: Int,
    val total: Int
)

object UserDataStore {
    private var file: File? = null

    var profile by mutableStateOf(UserProfile())
        private set

    val addresses = mutableStateListOf<Address>()
    val orders = mutableStateListOf<Order>()

    var rewards by mutableStateOf("{}")
        private set

    fun updateRewards(json: String) {
        rewards = json
        persist()
    }

    var selectedAddressId by mutableStateOf("")
        private set

    var lastModified = 0L
        private set

    var onChanged: (() -> Unit)? = null

    fun init(context: Context, uid: String) {
        profile = UserProfile()
        addresses.clear()
        orders.clear()
        selectedAddressId = ""
        lastModified = 0L
        rewards = "{}"
        val f = File(context.filesDir, "userdata_$uid.json")
        file = f
        if (f.exists()) applyJson(f.readText(), true)
    }

    fun toJson(): String {
        val root = JSONObject()
        root.put("lastModified", lastModified)
        root.put("selectedAddressId", selectedAddressId)
        root.put("profile", JSONObject().apply {
            put("name", profile.name)
            put("photoUri", profile.photoUri)
            put("gender", profile.gender)
            put("dob", profile.dob)
            put("city", profile.city)
            put("mobile", profile.mobile)
        })
        root.put("rewards", rewards)
        root.put("addresses", JSONArray().apply { addresses.forEach { put(addressToJson(it)) } })
        root.put("orders", JSONArray().apply { orders.forEach { put(orderToJson(it)) } })
        return root.toString()
    }

    fun applyJson(text: String, force: Boolean = false): Boolean {
        val root = try {
            JSONObject(text)
        } catch (e: Exception) {
            android.util.Log.w("Buyzz", e)
            return false
        }
        val remote = root.optLong("lastModified")
        if (!force && remote <= lastModified) return false
        val p = root.optJSONObject("profile")
        profile = if (p == null) UserProfile() else UserProfile(
            name = p.optString("name"),
            photoUri = p.optString("photoUri"),
            gender = p.optString("gender"),
            dob = p.optString("dob"),
            city = p.optString("city"),
            mobile = p.optString("mobile")
        )
        addresses.clear()
        val a = root.optJSONArray("addresses")
        if (a != null) for (i in 0 until a.length()) addresses.add(addressFromJson(a.getJSONObject(i)))
        orders.clear()
        val o = root.optJSONArray("orders")
        if (o != null) for (i in 0 until o.length()) orders.add(orderFromJson(o.getJSONObject(i)))
        selectedAddressId = root.optString("selectedAddressId")
        rewards = root.optString("rewards", "{}").ifBlank { "{}" }
        lastModified = remote
        file?.writeText(toJson())
        return true
    }

    private fun persist() {
        lastModified = System.currentTimeMillis()
        file?.writeText(toJson())
        onChanged?.invoke()
    }

    fun updateProfile(newProfile: UserProfile) {
        profile = newProfile
        persist()
    }

    fun selectedAddress(): Address? =
        addresses.firstOrNull { it.id == selectedAddressId } ?: addresses.firstOrNull()

    fun selectAddress(id: String) {
        selectedAddressId = id
        persist()
    }

    fun saveAddress(address: Address) {
        val index = addresses.indexOfFirst { it.id == address.id }
        if (index >= 0) addresses[index] = address else addresses.add(address)
        if (selectedAddressId.isBlank() || addresses.size == 1) selectedAddressId = address.id
        persist()
    }

    fun deleteAddress(id: String) {
        addresses.removeAll { it.id == id }
        if (selectedAddressId == id) selectedAddressId = addresses.firstOrNull()?.id ?: ""
        persist()
    }

    fun placeOrder(items: List<CartItem>, extraOff: Int = 0): Order {
        val orderItems = items.map {
            OrderItem(
                productId = it.product.id,
                name = it.product.name,
                imageUrl = it.product.imageUrl,
                imageKeyword = it.product.imageKeyword,
                category = it.product.category,
                price = it.product.price,
                originalPrice = it.product.originalPrice,
                qty = it.qty
            )
        }
        val total = orderItems.sumOf { it.price * it.qty }
        val savings = orderItems.sumOf { (it.originalPrice - it.price) * it.qty }
        val now = System.currentTimeMillis()
        val order = Order(
            id = "BZ" + now.toString().takeLast(9),
            time = now,
            status = "Placed",
            items = orderItems,
            address = selectedAddress(),
            subtotal = total + savings,
            savings = savings + extraOff,
            total = total - extraOff
        )
        orders.add(0, order)
        persist()
        return order
    }

    fun wipe() {
        onChanged = null
        profile = UserProfile()
        addresses.clear()
        orders.clear()
        selectedAddressId = ""
        file?.delete()
    }

    fun clearAll() {
        profile = UserProfile()
        addresses.clear()
        orders.clear()
        selectedAddressId = ""
        persist()
    }

    private fun addressToJson(a: Address) = JSONObject().apply {
        put("id", a.id)
        put("label", a.label)
        put("fullName", a.fullName)
        put("phone", a.phone)
        put("line1", a.line1)
        put("line2", a.line2)
        put("city", a.city)
        put("state", a.state)
        put("pincode", a.pincode)
        put("lat", a.lat)
        put("lng", a.lng)
    }

    private fun addressFromJson(o: JSONObject) = Address(
        id = o.optString("id"),
        label = o.optString("label"),
        fullName = o.optString("fullName"),
        phone = o.optString("phone"),
        line1 = o.optString("line1"),
        line2 = o.optString("line2"),
        city = o.optString("city"),
        state = o.optString("state"),
        pincode = o.optString("pincode"),
        lat = o.optDouble("lat", 0.0),
        lng = o.optDouble("lng", 0.0)
    )

    private fun orderToJson(order: Order) = JSONObject().apply {
        put("id", order.id)
        put("time", order.time)
        put("status", order.status)
        put("subtotal", order.subtotal)
        put("savings", order.savings)
        put("total", order.total)
        order.address?.let { put("address", addressToJson(it)) }
        put("items", JSONArray().apply {
            order.items.forEach {
                put(JSONObject().apply {
                    put("productId", it.productId)
                    put("name", it.name)
                    put("imageUrl", it.imageUrl)
                    put("imageKeyword", it.imageKeyword)
                    put("category", it.category)
                    put("price", it.price)
                    put("originalPrice", it.originalPrice)
                    put("qty", it.qty)
                })
            }
        })
    }

    private fun orderFromJson(o: JSONObject): Order {
        val arr = o.optJSONArray("items")
        val items = ArrayList<OrderItem>()
        if (arr != null) for (i in 0 until arr.length()) {
            val it = arr.getJSONObject(i)
            items.add(
                OrderItem(
                    productId = it.optString("productId"),
                    name = it.optString("name"),
                    imageUrl = it.optString("imageUrl"),
                    imageKeyword = it.optString("imageKeyword"),
                    category = it.optString("category"),
                    price = it.optInt("price"),
                    originalPrice = it.optInt("originalPrice"),
                    qty = it.optInt("qty")
                )
            )
        }
        return Order(
            id = o.optString("id"),
            time = o.optLong("time"),
            status = o.optString("status"),
            items = items,
            address = o.optJSONObject("address")?.let { addressFromJson(it) },
            subtotal = o.optInt("subtotal"),
            savings = o.optInt("savings"),
            total = o.optInt("total")
        )
    }
}