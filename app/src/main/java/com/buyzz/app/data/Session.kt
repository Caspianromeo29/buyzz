package com.buyzz.app.data

object Session {
    private var activeUid: String? = null

    fun needsStart(uid: String): Boolean = activeUid != uid

    fun markStarted(uid: String) {
        activeUid = uid
    }

    fun end() {
        activeUid = null
        DriveSync.reset()
    }
}

object RewardStore {
    val categoryKeys = listOf(
        "grocery", "fashion", "electronics", "homedecor", "beauty",
        "bikes", "cars", "furniture", "toyskids"
    )

    private val levelNames = listOf("Window Shopper", "Browser", "Cart Collector", "Big Spender", "Mega Spender")
    private val levelAt = listOf(0, 3, 8, 20, 50)

    private fun root(): org.json.JSONObject =
        try { org.json.JSONObject(UserDataStore.rewards) } catch (e: Exception) { android.util.Log.w("Buyzz", e); org.json.JSONObject() }

    private fun today(): Long {
        val now = System.currentTimeMillis()
        return (now + java.util.TimeZone.getDefault().getOffset(now)) / 86_400_000L
    }

    private fun save(r: org.json.JSONObject) {
        UserDataStore.updateRewards(r.toString())
    }

    val canClaimToday: Boolean
        get() = root().optLong("lastDay", -1L) != today()

    val streak: Int
        get() {
            val r = root()
            val last = r.optLong("lastDay", -1L)
            return if (last >= today() - 1) r.optInt("streak", 0) else 0
        }

    val cards: Int
        get() = root().optInt("cards", 0)

    val bestStreak: Int
        get() = maxOf(root().optInt("best", 0), streak)

    val orderCount: Int
        get() = root().optInt("orders", 0)

    val totalValue: Long
        get() = root().optLong("value", 0L)

    fun stickerCount(key: String): Int =
        root().optJSONObject("stickers")?.optInt(key, 0) ?: 0

    val stickersOwned: Int
        get() = categoryKeys.count { stickerCount(it) > 0 }

    val levelIndex: Int
        get() = levelAt.indexOfLast { orderCount >= it }.coerceAtLeast(0)

    val levelName: String
        get() = levelNames[levelIndex]

    val ordersToNextLevel: Int
        get() = if (levelIndex >= levelAt.size - 1) 0 else levelAt[levelIndex + 1] - orderCount

    fun claimDaily(): Boolean {
        val r = root()
        val t = today()
        val last = r.optLong("lastDay", -1L)
        if (last == t) return false
        val next = if (last == t - 1) r.optInt("streak", 0) + 1 else 1
        var gained = 1
        if (next % 7 == 0) gained += 1
        r.put("lastDay", t)
        r.put("streak", next)
        r.put("best", maxOf(r.optInt("best", 0), next))
        r.put("cards", r.optInt("cards", 0) + gained)
        save(r)
        return true
    }

    fun scratchCard(): String? {
        val r = root()
        val n = r.optInt("cards", 0)
        if (n <= 0) return null
        val key = categoryKeys.random()
        val st = r.optJSONObject("stickers") ?: org.json.JSONObject()
        st.put(key, st.optInt(key, 0) + 1)
        r.put("stickers", st)
        r.put("cards", n - 1)
        save(r)
        return key
    }

    fun orderPlaced(total: Int) {
        val r = root()
        r.put("orders", r.optInt("orders", 0) + 1)
        r.put("value", r.optLong("value", 0L) + total)
        r.put("cards", r.optInt("cards", 0) + 1)
        save(r)
    }
}