package com.buyzz.app.data

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class CartItem(val product: Product, val qty: Int)

object CartStore {
    val items = mutableStateListOf<CartItem>()

    fun setQty(product: Product, qty: Int) {
        val index = items.indexOfFirst { it.product.id == product.id }
        if (qty <= 0) {
            if (index >= 0) items.removeAt(index)
            return
        }
        if (index >= 0) {
            items[index] = items[index].copy(qty = qty)
        } else {
            items.add(CartItem(product, qty))
        }
    }

    fun qtyOf(productId: String): Int =
        items.firstOrNull { it.product.id == productId }?.qty ?: 0

    fun totalCount(): Int = items.sumOf { it.qty }

    fun totalPrice(): Int = items.sumOf { it.product.price * it.qty }

    fun totalSavings(): Int = items.sumOf { (it.product.originalPrice - it.product.price) * it.qty }

    fun clear() = items.clear()

    var buyNowItem by mutableStateOf<CartItem?>(null)

    fun checkoutItems(): List<CartItem> = buyNowItem?.let { listOf(it) } ?: items.toList()

    fun checkoutTotal(): Int = checkoutItems().sumOf { it.product.price * it.qty }
}