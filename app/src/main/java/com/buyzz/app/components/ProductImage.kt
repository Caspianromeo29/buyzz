package com.buyzz.app.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.buyzz.app.data.Product
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
//import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.alpha
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent

@Composable
fun ProductImage(
    keyword: String,
    fallbackText: String,
    modifier: Modifier = Modifier,
    fallbackColor: Color = Color(0xFFF2F2F2),
    textColor: Color = Color(0xFFAAAAAA),
    fallbackSize: TextUnit = 24.sp
) {
    Box(
        modifier = modifier.background(fallbackColor),
        contentAlignment = Alignment.Center
    ) {
        Text(fallbackText, fontSize = fallbackSize, fontWeight = FontWeight.Bold, color = textColor)
    }
}

@Composable
fun ShimmerBox(modifier: Modifier = Modifier, base: Color = Color(0xFFEDE8E1), glow: Color = Color(0xFFFAF7F2)) {
    val t = rememberInfiniteTransition(label = "shimmer")
    val x by t.animateFloat(
        initialValue = -600f,
        targetValue = 1400f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmerX"
    )
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                colors = listOf(base, glow, base),
                start = androidx.compose.ui.geometry.Offset(x, 0f),
                end = androidx.compose.ui.geometry.Offset(x + 500f, 300f)
            )
        )
    )
}

@Composable
fun RemoteImage(
    url: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    background: Color = Color(0xFFF1EEE9)
) {
    Box(modifier = modifier.background(background)) {
        if (url.isNotBlank()) {
            SubcomposeAsyncImage(
                model = url,
                contentDescription = null,
                contentScale = contentScale,
                modifier = Modifier.matchParentSize()
            ) {
                val state = painter.state
                if (state is AsyncImagePainter.State.Loading) {
                    ShimmerBox(Modifier.matchParentSize())
                } else {
                    SubcomposeAsyncImageContent()
                }
            }
        } else {
            ShimmerBox(Modifier.matchParentSize())
        }
    }
}

@Composable
fun ProductImage(
    product: Product,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    full: Boolean = false
) {
    val url = if (full) product.imageUrl else product.thumbUrl.ifBlank { product.imageUrl }
    Box(modifier = modifier.background(Color.White)) {
        if (url.isNotBlank()) {
            SubcomposeAsyncImage(
                model = url,
                contentDescription = product.name,
                contentScale = contentScale,
                modifier = Modifier.matchParentSize()
            ) {
                val state = painter.state
                if (state is AsyncImagePainter.State.Loading) {
                    ShimmerBox(Modifier.matchParentSize(), Color(0xFFF0F0F0), Color(0xFFFFFFFF))
                } else {
                    SubcomposeAsyncImageContent()
                }
            }
        } else {
            ShimmerBox(Modifier.matchParentSize(), Color(0xFFF0F0F0), Color(0xFFFFFFFF))
        }
    }
}