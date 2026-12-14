package com.buyzz.app.screens

import com.buyzz.app.components.categoryKeyFor


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.buyzz.app.components.ProductImage
import com.buyzz.app.components.formatRupees
import com.buyzz.app.data.CatalogLoader
import com.buyzz.app.data.Product
import com.buyzz.app.data.WishlistStore
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.buyzz.app.ui.theme.paletteFor
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WishlistScreen(navController: NavController) {
    val context = LocalContext.current
    var products by remember { mutableStateOf<List<Product>?>(null) }

    LaunchedEffect(Unit) {
        products = CatalogLoader.byIds(context, WishlistStore.ids(context))
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { Text("My Wishlist", fontSize = 18.sp, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        val list = products
        if (list == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Loading...", color = Color(0xFF888888))
            }
        } else if (list.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                val beat = rememberInfiniteTransition(label = "beat")
                val s by beat.animateFloat(
                    initialValue = 1f,
                    targetValue = 1.15f,
                    animationSpec = infiniteRepeatable(
                        tween(700, easing = FastOutSlowInEasing),
                        RepeatMode.Reverse
                    ),
                    label = "beatScale"
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = s
                                scaleY = s
                            }
                            .size(104.dp)
                            .background(
                                Brush.linearGradient(listOf(Color(0xFFFF6FA3), Color(0xFFE91E63))),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(50.dp))
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("Your wishlist is empty", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B2A4E))
                    Spacer(Modifier.height(4.dp))
                    Text("Tap the heart on any product to save it here", fontSize = 13.sp, color = Color(0xFF888888))
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                itemsIndexed(list) { index, p ->
                    val pal = paletteFor(categoryKeyFor(p.category))
                    val haptic = LocalHapticFeedback.current
                    var shown by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        delay((index % 6) * 70L)
                        shown = true
                    }
                    val a by animateFloatAsState(shown.let { if (it) 1f else 0f }, tween(380), label = "wishIn")
                    Column(
                        modifier = Modifier
                            .graphicsLayer {
                                alpha = a
                                translationY = (1f - a) * 60f
                                scaleX = 0.92f + 0.08f * a
                                scaleY = 0.92f + 0.08f * a
                            }
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.verticalGradient(listOf(pal.soft, Color.White)))
                            .border(1.dp, pal.soft, RoundedCornerShape(18.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                navController.navigate("product_detail/${p.id}/${categoryKeyFor(p.category)}")
                            }
                            .padding(8.dp)
                    ) {
                        Box {
                            ProductImage(
                                product = p,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(3f / 4f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF5F5F5))
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(28.dp)
                                    .background(Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Favorite, contentDescription = null, tint = Color(0xFFE91E63), modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(p.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = pal.deep, maxLines = 2)
                        Spacer(Modifier.height(2.dp))
                        Text(formatRupees(p.price), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = pal.primary)
                    }
                }
            }
        }
    }
}