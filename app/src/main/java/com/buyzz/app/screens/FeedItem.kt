package com.buyzz.app.screens

import com.buyzz.app.data.Product

sealed class FeedItem {
    class Item(val product: Product) : FeedItem()
    object Ad : FeedItem()
}

fun buildFeed(products: List<Product>, adsOn: Boolean): List<FeedItem> {
    val out = ArrayList<FeedItem>()
    products.forEachIndexed { index, product ->
        out.add(FeedItem.Item(product))
        if (adsOn && (index + 1) % 6 == 0 && index != products.lastIndex) out.add(FeedItem.Ad)
    }
    return out
}