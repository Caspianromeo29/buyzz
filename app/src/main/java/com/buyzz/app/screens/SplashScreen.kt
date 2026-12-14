package com.buyzz.app.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buyzz.app.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

val PacificoFont = FontFamily(Font(R.font.pacifico_regular))

private class SplashDot(val x: Float, val y: Float, val r: Float, val speed: Float, val color: Color)

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val drop = remember { Animatable(0f) }
    val left = remember { Animatable(0f) }
    val right = remember { Animatable(0f) }
    val exit = remember { Animatable(0f) }
    val loop = rememberInfiniteTransition(label = "splashLoop")
    val pulse by loop.animateFloat(
        initialValue = 1f,
        targetValue = 1.22f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val drift by loop.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5000, easing = LinearEasing), RepeatMode.Restart),
        label = "drift"
    )
    val dots = remember {
        val rnd = kotlin.random.Random(11)
        val palette = listOf(Color(0xFFFFC107), Color.White, Color(0xFFFFE0B2), Color(0xFFFF8A65))
        List(26) {
            SplashDot(
                x = rnd.nextFloat(),
                y = rnd.nextFloat(),
                r = 3f + rnd.nextFloat() * 7f,
                speed = 0.4f + rnd.nextFloat() * 0.9f,
                color = palette[rnd.nextInt(palette.size)].copy(alpha = 0.35f + rnd.nextFloat() * 0.4f)
            )
        }
    }

    LaunchedEffect(Unit) {
        drop.animateTo(
            1f,
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        )
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        launch { left.animateTo(1f, tween(550, easing = FastOutSlowInEasing)) }
        launch {
            delay(150)
            right.animateTo(1f, tween(550, easing = FastOutSlowInEasing))
        }
        delay(1300)
        exit.animateTo(1f, tween(350))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = 1f - exit.value
                scaleX = 1f + exit.value * 0.08f
                scaleY = 1f + exit.value * 0.08f
            }
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFF7043), Color(0xFFFF4D2E), Color(0xFFD83A1F))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            dots.forEach { d ->
                val yy = (((d.y - drift * d.speed) % 1f) + 1f) % 1f
                drawCircle(
                    color = d.color,
                    radius = d.r * density,
                    center = Offset(d.x * size.width, yy * size.height)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            Text(
                text = "Shop everything",
                color = Color.White,
                fontSize = 38.sp,
                fontFamily = PacificoFont,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.graphicsLayer {
                    alpha = left.value.coerceIn(0f, 1f)
                    translationX = (1f - left.value) * -420f
                }
            )
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(230.dp)
                        .graphicsLayer {
                            scaleX = pulse
                            scaleY = pulse
                            alpha = drop.value.coerceIn(0f, 1f)
                        }
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0x66FFFFFF), Color(0x00FFFFFF))
                            ),
                            CircleShape
                        )
                )
                Image(
                    painter = painterResource(id = R.drawable.logo_buyzz),
                    contentDescription = null,
                    modifier = Modifier
                        .size(140.dp)
                        .graphicsLayer {
                            translationY = (1f - drop.value) * -700f
                            alpha = (drop.value * 3f).coerceIn(0f, 1f)
                        }
                )
            }
            Text(
                text = "Spend nothing",
                color = Color(0xFFFFC107),
                fontSize = 38.sp,
                fontFamily = PacificoFont,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.graphicsLayer {
                    alpha = right.value.coerceIn(0f, 1f)
                    translationX = (1f - right.value) * 420f
                }
            )
        }
    }
}