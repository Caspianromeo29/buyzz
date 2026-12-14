package com.buyzz.app.data

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CartStoreTest {
    private val product = Product(
        id = "p1",
        name = "Test",
        category = "Groceries",
        price = 80,
        discountPercent = 20,
        originalPrice = 100,
        rating = 4f,
        reviewCount = 1,
        seller = "Shop",
        imageKeyword = "",
        description = ""
    )

    @Before
    fun reset() {
        CartStore.clear()
        CartStore.buyNowItem = null
    }

    @Test
    fun totalsFollowQuantity() {
        CartStore.setQty(product, 3)
        assertEquals(3, CartStore.totalCount())
        assertEquals(240, CartStore.totalPrice())
        assertEquals(60, CartStore.totalSavings())
    }

    @Test
    fun zeroQuantityRemovesItem() {
        CartStore.setQty(product, 2)
        CartStore.setQty(product, 0)
        assertEquals(0, CartStore.totalCount())
    }

    @Test
    fun buyNowReplacesCartAtCheckout() {
        CartStore.setQty(product, 3)
        CartStore.buyNowItem = CartItem(product, 1)
        assertEquals(80, CartStore.checkoutTotal())
    }
}
