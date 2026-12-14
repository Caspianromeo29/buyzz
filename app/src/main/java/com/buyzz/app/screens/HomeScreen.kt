package com.buyzz.app.screens

import com.buyzz.app.components.categoryKeyFor

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.buyzz.app.buttons.CartIconButton
import com.buyzz.app.components.AddressBar
import com.buyzz.app.components.ProductImage
import com.buyzz.app.components.formatRupees
import com.buyzz.app.data.CatalogLoader
import com.buyzz.app.data.DriveSync
import androidx.compose.ui.graphics.Brush
import com.buyzz.app.ui.theme.paletteFor
import com.buyzz.app.data.RewardStore
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.*
import com.buyzz.app.data.Product
import com.buyzz.app.data.Session
import com.buyzz.app.data.UserDataStore
import com.buyzz.app.data.beautySubCategories
import com.buyzz.app.data.electronicsSubCategories
import com.buyzz.app.data.fashionSubCategories
import com.buyzz.app.data.furnitureSubCategories
import com.buyzz.app.data.homeDecorSubCategories
import com.buyzz.app.data.toysKidsSubCategories
import com.buyzz.app.navigation.Routes
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlin.random.Random
import com.buyzz.app.components.RemoteImage
import androidx.compose.foundation.background
import androidx.compose.material.icons.outlined.Chair
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.ShoppingBasket
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Toys
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.outlined.TwoWheeler

data class Category(val name: String, val color: Color, val keyword: String)

data class HomePick(val subCategory: String, val categoryKey: String)

val buyzzCategories = listOf(
    Category("Groceries", Color(0xFF4CAF50), "fresh groceries basket"),
    Category("Fashion", Color(0xFFE91E63), "fashion clothing store"),
    Category("Electronics", Color(0xFF2196F3), "electronics gadgets"),
    Category("Home & Decor", Color(0xFF9C27B0), "home decor interior"),
    Category("Beauty", Color(0xFFFF9800), "beauty cosmetics"),
    Category("Bikes", Color(0xFFD32F2F), "sports motorcycle"),
    Category("Cars", Color(0xFF607D8B), "luxury car"),
    Category("Furniture", Color(0xFF795548), "modern furniture living room"),
    Category("Toys & Kids", Color(0xFF00BCD4), "colorful kids toys")
)


private fun categoryNameFor(key: String): String =
    buyzzCategories.first { categoryKeyFor(it.name) == key }.name

private fun subNamesFor(name: String): List<String> = when (name) {
    "Groceries" -> listOf(
        "Fruits", "Snacks & Munchies", "Beverages", "Bakery & Biscuits",
        "Spices & Masalas", "Oil & Ghee", "Fresh Vegetables", "Meat & Fish"
    )
    "Fashion" -> fashionSubCategories.map { it.name }
    "Electronics" -> electronicsSubCategories.map { it.name }
    "Home & Decor" -> homeDecorSubCategories.map { it.name }
    "Beauty" -> beautySubCategories.map { it.name }
    "Bikes" -> listOf("Ducati", "Kawasaki", "Yamaha", "Honda", "BMW", "Triumph", "KTM", "Harley-Davidson")
    "Cars" -> listOf("Ferrari", "Lamborghini", "Porsche", "Mercedes-Benz", "BMW", "Audi", "Tesla", "Toyota")
    "Furniture" -> furnitureSubCategories.map { it.name }
    else -> toysKidsSubCategories.map { it.name }
}

private val dealPicks = listOf(
    HomePick("Fruits", "grocery"),
    HomePick("Footwear", "fashion"),
    HomePick("Audio", "electronics"),
    HomePick("Lighting", "homedecor"),
    HomePick("Makeup", "beauty"),
    HomePick("Gaming", "electronics"),
    HomePick("Beds & Mattresses", "furniture"),
    HomePick("RC & Vehicles", "toyskids"),
    HomePick("Mobiles & Accessories", "electronics"),
    HomePick("Sofas & Seating", "furniture"),
    HomePick("Soft Toys", "toyskids"),
    HomePick("Porsche", "cars"),
    HomePick("Skincare", "beauty"),
    HomePick("Ethnic Wear", "fashion"),
    HomePick("Snacks & Munchies", "grocery"),
    HomePick("Wall Decor", "homedecor")
)


private suspend fun realDeal(context: Context): Pair<Product, String>? {
    val day = System.currentTimeMillis() / 86_400_000L
    for (i in dealPicks.indices) {
        val pick = dealPicks[((day + i) % dealPicks.size).toInt()]
        val name = buyzzCategories.firstOrNull { categoryKeyFor(it.name) == pick.categoryKey }?.name ?: continue
        val all = CatalogLoader.load(context, name)
        val list = all.filter { it.subCategory == pick.subCategory }.ifEmpty { all }
        if (list.isNotEmpty()) return list[(day % list.size).toInt()] to pick.categoryKey
    }
    return null
}

@Composable
fun HomeScreen(navController: NavController, onCategoryClick: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val user = FirebaseAuth.getInstance().currentUser

    val consentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (DriveSync.onConsentResult(context, result.data)) {
            scope.launch { DriveSync.syncNow() }
        }
    }

    LaunchedEffect(user?.uid) {
        val u = user
        if (u != null && Session.needsStart(u.uid)) {
            Session.markStarted(u.uid)
            UserDataStore.init(context, u.uid)
            DriveSync.start()
            val pending = DriveSync.authorize(context, u.email)
            if (pending != null) {
                consentLauncher.launch(IntentSenderRequest.Builder(pending.intentSender).build())
            } else {
                DriveSync.syncNow()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        TopBar(navController)
        DailyDealBanner(navController)
        Spacer(modifier = Modifier.height(20.dp))
        DailyRewardCard()
        Spacer(modifier = Modifier.height(20.dp))
        CategoryStrip(onCategoryClick = onCategoryClick)
        Spacer(modifier = Modifier.height(20.dp))
        buyzzCategories.forEach { category ->
            CategoryRowSection(category, navController, onCategoryClick)
            Spacer(modifier = Modifier.height(20.dp))
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun TopBar(navController: NavController) {
    val user = FirebaseAuth.getInstance().currentUser
    val photo = com.buyzz.app.components.effectivePhoto(UserDataStore.profile.photoUri)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Buyzz",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFF4D2E)
            )
            AddressBar(textColor = Color.Black)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = Color(0xFF555555),
                modifier = Modifier
                    .size(30.dp)
                    .clickable { navController.navigate("search") }
            )
            Spacer(modifier = Modifier.width(16.dp))
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEEEEEE))
                    .clickable { navController.navigate(Routes.PROFILE) },
                contentAlignment = Alignment.Center
            ) {
                if (photo.isNotBlank()) {
                    AsyncImage(
                        model = com.buyzz.app.components.photoModel(photo),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = Color(0xFF555555),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(4.dp))
            CartIconButton(navController, Color(0xFF555555))
        }
    }
}

@Composable
fun DailyDealBanner(navController: NavController) {
    val context = LocalContext.current
    var revealed by rememberSaveable { mutableStateOf(false) }
    var deal by remember { mutableStateOf<Pair<Product, String>?>(null) }

    LaunchedEffect(Unit) {
        realDeal(context)?.let { deal = it }
    }

    val giftTransition = rememberInfiniteTransition(label = "gift")
    val giftAngle by giftTransition.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 2400
                0f at 0
                -12f at 100
                12f at 200
                -12f at 300
                12f at 400
                0f at 500
                0f at 2400
            }
        ),
        label = "giftAngle"
    )

    val current = deal ?: return
    val product = current.first
    val categoryKey = current.second

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(140.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFFFFD54F), Color(0xFFFFB300), Color(0xFFFF8F00))
                )
            )
            .clickable {
                if (!revealed) {
                    revealed = true
                } else {
                    navController.navigate("product_detail/${product.id}/$categoryKey")
                }
            }
            .padding(16.dp)
    ) {
        if (!revealed) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Today's Surprise Deal",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1A1A)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tap to reveal what's inside",
                        fontSize = 14.sp,
                        color = Color(0xFF444444)
                    )
                }
                Text(text = "🎁", fontSize = 52.sp, modifier = Modifier.graphicsLayer { rotationZ = giftAngle })
            }
        } else {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProductImage(
                    product = product,
                    modifier = Modifier
                        .size(108.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(verticalArrangement = Arrangement.Center) {
                    Text(
                        text = "Today's Surprise Deal",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF7A5A00)
                    )
                    Text(
                        text = product.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1A1A),
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = formatRupees(product.price),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A1A1A)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = formatRupees(product.originalPrice),
                            fontSize = 12.sp,
                            color = Color(0xFF6B5300),
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFF4D2E), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${product.discountPercent}% OFF · Grab it",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DailyRewardCard() {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    var showScratch by remember { mutableStateOf(false) }
    var scratchKey by remember { mutableStateOf<String?>(null) }
    val canClaim = RewardStore.canClaimToday
    val cards = RewardStore.cards
    val streak = RewardStore.streak

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF1B2A4E), Color(0xFF3949AB))))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (streak > 0) "Day $streak streak" else "Start your streak",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (canClaim) "Claim today's scratch card" else if (cards > 0) "$cards scratch card(s) waiting" else "Come back tomorrow",
                fontSize = 13.sp,
                color = Color(0xFFC5CAE9)
            )
        }
        if (canClaim || cards > 0) {
            Box(
                modifier = Modifier
                    .background(Color(0xFFFFC107), RoundedCornerShape(10.dp))
                    .clickable {
                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                        if (canClaim) {
                            RewardStore.claimDaily()
                        } else {
                            scratchKey = null
                            showScratch = true
                        }
                    }
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = if (canClaim) "Claim" else "Scratch",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1A1A)
                )
            }
        }
    }

    if (showScratch) {
        val key = scratchKey
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showScratch = false; scratchKey = null },
            title = { Text(if (key == null) "Scratch card" else "You got a sticker!") },
            text = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (key == null) {
                        Box(
                            modifier = Modifier
                                .size(150.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.linearGradient(listOf(Color(0xFFFFD54F), Color(0xFFFF8F00))))
                                .clickable {
                                    scratchKey = RewardStore.scratchCard()
                                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Tap to scratch", fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))
                        }
                    } else {
                        val p = paletteFor(key)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(110.dp)
                                    .background(Brush.linearGradient(listOf(p.primary, p.deep)), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (key) {
                                        "grocery" -> "Groceries"
                                        "fashion" -> "Fashion"
                                        "electronics" -> "Electronics"
                                        "homedecor" -> "Home"
                                        "beauty" -> "Beauty"
                                        "bikes" -> "Bikes"
                                        "cars" -> "Cars"
                                        "furniture" -> "Furniture"
                                        else -> "Toys"
                                    },
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Added to your sticker album", fontSize = 13.sp, color = Color(0xFF555555))
                        }
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    if (key != null && RewardStore.cards > 0) scratchKey = null else { showScratch = false; scratchKey = null }
                }) { Text(if (key != null && RewardStore.cards > 0) "Scratch another" else "Done") }
            },
            dismissButton = {
                if (key != null && RewardStore.cards > 0) {
                    androidx.compose.material3.TextButton(onClick = { showScratch = false; scratchKey = null }) { Text("Close") }
                }
            }
        )
    }
}

@Composable
fun CategoryStrip(onCategoryClick: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        buyzzCategories.forEach { category ->
            CategoryCard(category, onClick = { onCategoryClick(category.name) })
        }
    }
}

@Composable
fun CategoryCard(category: Category, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(88.dp)
            .clickable { onClick() }
    ) {
        val icon: ImageVector = when (category.name) {
            "Groceries" -> Icons.Outlined.ShoppingBasket
            "Fashion" -> Icons.Outlined.Checkroom
            "Electronics" -> Icons.Outlined.Devices
            "Home & Decor" -> Icons.Outlined.Lightbulb
            "Beauty" -> Icons.Outlined.Spa
            "Bikes" -> Icons.Outlined.TwoWheeler
            "Cars" -> Icons.Outlined.DirectionsCar
            "Furniture" -> Icons.Outlined.Chair
            else -> Icons.Outlined.Toys
        }
        Box(
            modifier = Modifier
                .size(60.dp)
                .background(category.color.copy(alpha = 0.14f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = category.color, modifier = Modifier.size(30.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = category.name,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF1A1A1A),
            maxLines = 1
        )
    }
}

@Composable
fun CategoryRowSection(
    category: Category,
    navController: NavController,
    onCategoryClick: (String) -> Unit
) {
    val context = LocalContext.current
    val key = categoryKeyFor(category.name)
    var items by remember(category.name) {
        mutableStateOf(emptyList<Product>())
    }

    LaunchedEffect(category.name) {
        val real = CatalogLoader.load(context, category.name)
        if (real.size >= 4) {
            val day = System.currentTimeMillis() / 86_400_000L
            items = real.shuffled(Random(day)).take(8)
        }
    }

    if (items.isEmpty()) return

    val palette = paletteFor(key)

    Column(
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(listOf(palette.soft, Color.White)))
            .padding(vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${category.name} Deals",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = palette.deep
            )
            Text(
                text = "See all",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = category.color,
                modifier = Modifier.clickable { onCategoryClick(category.name) }
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items.forEach { product ->
                HomeProductCard(product, category.color) {
                    navController.navigate("product_detail/${product.id}/$key")
                }
            }
        }
    }
}

@Composable
fun HomeProductCard(product: Product, badgeColor: Color, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(140.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
        ) {
            ProductImage(
                product = product,
                modifier = Modifier.fillMaxSize()
            )
            if (product.discountPercent > 0) Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .background(badgeColor, RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${product.discountPercent}% OFF",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = product.name,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF1A1A1A),
            maxLines = 1
        )
        Column {
            Text(
                text = formatRupees(product.price),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A),
                maxLines = 1,
                softWrap = false
            )
            if (product.originalPrice > product.price) {
                Text(
                    text = formatRupees(product.originalPrice),
                    fontSize = 11.sp,
                    color = Color(0xFF999999),
                    textDecoration = TextDecoration.LineThrough,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
