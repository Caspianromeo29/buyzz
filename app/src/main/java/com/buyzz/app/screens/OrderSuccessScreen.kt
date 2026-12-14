package com.buyzz.app.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.buyzz.app.data.UserDataStore
import com.buyzz.app.navigation.Routes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlin.random.Random
import com.buyzz.app.components.categoryKeyFor
import com.buyzz.app.ui.theme.paletteFor
import com.buyzz.app.ui.theme.CategoryPalette
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.buyzz.app.components.RemoteImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
@Composable
fun OrderSuccessScreen(navController: NavController) {
    val scale = remember { Animatable(0f) }
    val fade = remember { Animatable(0f) }
    val order = UserDataStore.orders.firstOrNull()
    val haptic = LocalHapticFeedback.current
    val palette = paletteFor(categoryKeyFor(order?.items?.firstOrNull()?.category ?: ""))

    LaunchedEffect(Unit) {
        scale.animateTo(
            1f,
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        )
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        fade.animateTo(1f, tween(500))
    }

    Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(palette.soft, Color.White)))) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🎉  🎊  ✨  🎊  🎉", fontSize = 28.sp, modifier = Modifier.alpha(fade.value))
        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .size(120.dp)
                .scale(scale.value)
                .background(palette.primary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("✓", fontSize = 64.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(28.dp))
        Text(
            "Order Placed!",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.alpha(fade.value)
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Order ID ${order?.id ?: ""}",
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.alpha(fade.value)
        )
        Spacer(Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(fade.value)
                .background(Color(0xFFF5F5F5), RoundedCornerShape(12.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val itemCount = order?.items?.sumOf { it.qty } ?: 0
            Text(
                "$itemCount items  •  ${com.buyzz.app.components.formatRupees(order?.total ?: 0)}",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            if ((order?.savings ?: 0) > 0) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "You saved ₹${order?.savings} 🎉",
                    fontSize = 15.sp,
                    color = Color(0xFF388E3C),
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(6.dp))
            Text("Arriving soon 🚚", fontSize = 14.sp, color = Color.Gray)
        }

            Spacer(Modifier.height(14.dp))
            UnboxParcel(
                palette = palette,
                itemName = order?.items?.firstOrNull()?.name ?: "Your order",
                imageUrl = order?.items?.firstOrNull()?.imageUrl ?: "",
                extraCount = ((order?.items?.size ?: 1) - 1).coerceAtLeast(0)
            )
            Spacer(Modifier.height(18.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(fade.value)
                .background(Color(0xFFFF4D2E), RoundedCornerShape(12.dp))
                .clickable {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = false }
                        launchSingleTop = true
                    }
                }
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Continue Shopping", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(fade.value)
                .clickable {
                    navController.navigate(Routes.ORDERS)
                }
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Go to Orders", color = Color(0xFFFF4D2E), fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        }
        ConfettiBurst(
            colors = palette.confetti,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun UnboxParcel(palette: CategoryPalette, itemName: String, imageUrl: String, extraCount: Int, modifier: Modifier = Modifier) {
    val drop = remember { Animatable(-700f) }
    val lid = remember { Animatable(0f) }
    val reveal = remember { Animatable(0f) }
    var opened by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        delay(900)
        drop.animateTo(
            0f,
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        )
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (imageUrl.isNotBlank()) {
            Box(
                Modifier
                    .height(96.dp * reveal.value)
                    .alpha(reveal.value)
                    .graphicsLayer { scaleX = 0.6f + 0.4f * reveal.value; scaleY = 0.6f + 0.4f * reveal.value }
            ) {
                RemoteImage(
                    url = imageUrl,
                    modifier = Modifier.size(96.dp).clip(RoundedCornerShape(14.dp)),
                    contentScale = ContentScale.Fit,
                    background = Color.White
                )
            }
            Spacer(Modifier.height(6.dp))
        }
        Box(Modifier.height(44.dp), contentAlignment = Alignment.Center) {
            val label = if (opened) {
                itemName + if (extraCount > 0) "  +$extraCount more" else ""
            } else {
                "Tap the parcel to open"
            }
            val labelAlpha = if (opened) reveal.value else ((700f + drop.value) / 700f).coerceIn(0f, 1f)
            Text(
                label,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.deep,
                textAlign = TextAlign.Center,
                maxLines = 2,
                modifier = Modifier.alpha(labelAlpha).padding(horizontal = 12.dp)
            )
        }
        Box(
            modifier = Modifier
                .graphicsLayer { translationY = drop.value }
                .clickable(enabled = !opened) {
                    opened = true
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    scope.launch {
                        launch { lid.animateTo(1f, tween(450)) }
                        reveal.animateTo(1f, tween(600))
                    }
                },
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                Modifier
                    .size(96.dp, 64.dp)
                    .background(
                        Brush.verticalGradient(listOf(palette.primary, palette.deep)),
                        RoundedCornerShape(8.dp)
                    )
            )
            Box(
                Modifier
                    .size(18.dp, 64.dp)
                    .background(palette.secondary)
            )
            Box(
                Modifier
                    .padding(bottom = 64.dp)
                    .graphicsLayer {
                        translationY = -lid.value * 50f
                        rotationZ = -lid.value * 20f
                        alpha = 1f - lid.value * 0.8f
                    }
                    .size(108.dp, 18.dp)
                    .background(palette.deep, RoundedCornerShape(6.dp))
            )
        }
    }
}

private class ConfettiPiece(
    val x: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val spin: Float,
    val colorIndex: Int
)

@Composable
fun ConfettiBurst(colors: List<Color>, modifier: Modifier = Modifier) {
    val progress = remember { Animatable(0f) }
    val pieces = remember {
        List(80) {
            ConfettiPiece(
                x = Random.nextFloat(),
                vx = Random.nextFloat() * 0.3f - 0.15f,
                vy = 0.6f + Random.nextFloat() * 0.9f,
                size = 8f + Random.nextFloat() * 10f,
                spin = Random.nextFloat() * 720f,
                colorIndex = Random.nextInt(100)
            )
        }
    }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(2800, easing = LinearEasing))
    }
    Canvas(modifier) {
        val p = progress.value
        val a = (1f - p * p * p).coerceIn(0f, 1f)
        pieces.forEach {
            val px = (it.x + it.vx * p) * size.width
            val py = (-0.1f + it.vy * p * 1.3f) * size.height
            rotate(it.spin * p, Offset(px, py)) {
                drawRect(
                    color = colors[it.colorIndex % colors.size].copy(alpha = a),
                    topLeft = Offset(px, py),
                    size = Size(it.size, it.size * 1.6f)
                )
            }
        }
    }
}