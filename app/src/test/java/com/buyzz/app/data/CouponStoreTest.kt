package com.buyzz.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class CouponStoreTest {
    private fun coupon(code: String) = CouponStore.find(code)!!

    @Test
    fun findIgnoresCaseAndSpaces() {
        assertEquals("BUYZZ10", CouponStore.find("  buyzz10 ")?.code)
        assertNull(CouponStore.find("NOPE"))
    }

    @Test
    fun noDiscountBelowMinimumOrder() {
        assertEquals(0, CouponStore.discount(coupon("WELCOME100"), 498))
        assertEquals(100, CouponStore.discount(coupon("WELCOME100"), 499))
    }

    @Test
    fun percentDiscountIsCapped() {
        assertEquals(200, CouponStore.discount(coupon("BUYZZ10"), 2000))
        assertEquals(500, CouponStore.discount(coupon("BUYZZ10"), 100000))
    }

    @Test
    fun noCouponMeansNoDiscount() {
        assertEquals(0, CouponStore.discount(null, 5000))
    }

    @Test
    fun checkExplainsProblems() {
        assertNotNull(CouponStore.check("NOPE", 5000))
        assertNotNull(CouponStore.check("SUPER20", 100))
        assertNull(CouponStore.check("SUPER20", 9999))
    }
}
