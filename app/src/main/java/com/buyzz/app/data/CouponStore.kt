package com.buyzz.app.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class Coupon(
    val code: String,
    val title: String,
    val percent: Int,
    val flat: Int,
    val maxOff: Int,
    val minOrder: Int
)

object CouponStore {
    val all = listOf(
        Coupon("WELCOME100", "Flat Rs 100 off on orders above Rs 499", 0, 100, 100, 499),
        Coupon("BUYZZ10", "10% off up to Rs 500 on orders above Rs 999", 10, 0, 500, 999),
        Coupon("FESTIVE15", "15% off up to Rs 1,500 on orders above Rs 2,999", 15, 0, 1500, 2999),
        Coupon("SUPER20", "20% off up to Rs 3,000 on orders above Rs 9,999", 20, 0, 3000, 9999)
    )

    var applied by mutableStateOf<Coupon?>(null)

    fun find(code: String): Coupon? =
        all.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) }

    fun discount(coupon: Coupon?, total: Int): Int {
        if (coupon == null || total < coupon.minOrder) return 0
        val raw = if (coupon.percent > 0) total * coupon.percent / 100 else coupon.flat
        return minOf(raw, coupon.maxOff, total)
    }

    fun check(code: String, total: Int): String? {
        val c = find(code) ?: return "Invalid coupon code"
        if (total < c.minOrder) return "Add items worth Rs ${c.minOrder - total} more to use ${c.code}"
        return null
    }
}