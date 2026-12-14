package com.buyzz.app.data

import java.util.concurrent.ConcurrentHashMap

data class Product(
    val id: String,
    val name: String,
    val category: String,
    val price: Int,
    val discountPercent: Int,
    val originalPrice: Int,
    val rating: Float,
    val reviewCount: Int,
    val seller: String,
    val imageKeyword: String,
    val description: String,
    val subCategory: String = "",
    val brand: String = "",
    val imageUrl: String = "",
    val source: String = "generated",
    val urgencyText: String = "",
    val attributes: Map<String, String> = emptyMap(),
    val quantity: String = "",
    val images: List<String> = emptyList(),
    val thumbUrl: String = "",
    val specs: List<Pair<String, String>> = emptyList(),
    val sections: List<Pair<String, List<Pair<String, String>>>> = emptyList(),
    val deliveryDays: Int = 0,
    val freeDelivery: Boolean = false,
    val offers: List<String> = emptyList(),
    val credits: List<String> = emptyList()
)

object ProductStore {
    private val products = ConcurrentHashMap<String, Product>()

    fun save(list: List<Product>) {
        list.forEach { products[it.id] = it }
    }

    fun get(id: String): Product? = products[id]

    fun all(): List<Product> = products.values.toList()
}