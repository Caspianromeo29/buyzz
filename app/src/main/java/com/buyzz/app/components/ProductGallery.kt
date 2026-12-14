package com.buyzz.app.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.buyzz.app.data.Product

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProductGallery(product: Product, modifier: Modifier = Modifier) {
    val urls = product.images.ifEmpty { listOf(product.imageUrl) }.filter { it.isNotBlank() }
    val state = rememberPagerState(pageCount = { maxOf(1, urls.size) })
    Box(modifier.background(Color.White)) {
        HorizontalPager(state = state, modifier = Modifier.fillMaxSize()) { page ->
            RemoteImage(
                url = urls.getOrElse(page) { "" },
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
                background = Color.White
            )
        }
        if (urls.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
            ) {
                repeat(urls.size) { i ->
                    Box(
                        modifier = Modifier
                            .padding(3.dp)
                            .size(if (i == state.currentPage) 8.dp else 6.dp)
                            .background(
                                if (i == state.currentPage) Color(0xFF222222) else Color(0xFFBBBBBB),
                                CircleShape
                            )
                    )
                }
            }
        }
    }
}