package com.buyzz.app.screens

import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import com.buyzz.app.components.formatRupees
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.buyzz.app.buttons.CartIconButton
import com.buyzz.app.components.ProductImage
import com.buyzz.app.data.CartStore
import com.buyzz.app.data.ProductStore
import androidx.compose.foundation.layout.aspectRatio
import com.buyzz.app.components.ProductGallery
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import com.buyzz.app.data.CatalogLoader
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import com.buyzz.app.data.WishlistStore
import androidx.compose.material3.OutlinedButton
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.draw.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
data class DetailTheme(
    val primary: Color,
    val soft: Color,
    val accent: Color,
    val buttonText: String,
    val deliveryIcon: String,
    val deliveryTitle: String,
    val deliverySub: String,
    val returnPolicy: String,
    val sizes: List<String> = emptyList()
)

private val bookedIds = mutableSetOf<String>()

private val groceryTheme = DetailTheme(
    primary = Color(0xFF4CAF50),
    soft = Color(0xFFE0F2E9),
    accent = Color(0xFF1B8A3E),
    buttonText = "Add to Cart",
    deliveryIcon = "⚡",
    deliveryTitle = "Express Delivery",
    deliverySub = "Delivered in 30 mins",
    returnPolicy = "Non-returnable"
)

private val fashionTheme = DetailTheme(
    primary = Color(0xFFE91E63),
    soft = Color(0xFFFCE4EC),
    accent = Color(0xFFE91E63),
    buttonText = "Add to Bag",
    deliveryIcon = "🚚",
    deliveryTitle = "Free Delivery",
    deliverySub = "Delivered in 3-5 days",
    returnPolicy = "14 days easy returns"
)

private val electronicsTheme = DetailTheme(
    primary = Color(0xFF2874F0),
    soft = Color(0xFFE3F2FD),
    accent = Color(0xFF388E3C),
    buttonText = "Add to Cart",
    deliveryIcon = "🚚",
    deliveryTitle = "Free Delivery",
    deliverySub = "Delivered in 2 days",
    returnPolicy = "7 days replacement"
)

private val homeDecorTheme = DetailTheme(
    primary = Color(0xFFB5651D),
    soft = Color(0xFFF7EBDD),
    accent = Color(0xFF388E3C),
    buttonText = "Add to Cart",
    deliveryIcon = "🚚",
    deliveryTitle = "Free Delivery",
    deliverySub = "Delivered in 4-6 days",
    returnPolicy = "10 days return"
)

private val beautyTheme = DetailTheme(
    primary = Color(0xFFE80071),
    soft = Color(0xFFFCE4F0),
    accent = Color(0xFF388E3C),
    buttonText = "Add to Bag",
    deliveryIcon = "🚚",
    deliveryTitle = "Free Delivery",
    deliverySub = "Delivered in 2-4 days",
    returnPolicy = "15 days return"
)

private val carsTheme = DetailTheme(
    primary = Color(0xFF1E88E5),
    soft = Color(0xFFE3F2FD),
    accent = Color(0xFF388E3C),
    buttonText = "Book Test Drive",
    deliveryIcon = "🚗",
    deliveryTitle = "Free Test Drive",
    deliverySub = "At your doorstep, book in 2 minutes",
    returnPolicy = "Not applicable"
)

private val bikesTheme = DetailTheme(
    primary = Color(0xFFD32F2F),
    soft = Color(0xFFFFEBEE),
    accent = Color(0xFF388E3C),
    buttonText = "Buy Now",
    deliveryIcon = "🏍️",
    deliveryTitle = "Buy Now",
    deliverySub = "At your doorstep, book in 2 minutes",
    returnPolicy = "Not applicable"
)

private val furnitureTheme = DetailTheme(
    primary = Color(0xFF6D4C41),
    soft = Color(0xFFEFEBE9),
    accent = Color(0xFF388E3C),
    buttonText = "Add to Cart",
    deliveryIcon = "🚚",
    deliveryTitle = "Free Delivery & Assembly",
    deliverySub = "Delivered in 7-10 days",
    returnPolicy = "10 days return"
)

private val toysKidsTheme = DetailTheme(
    primary = Color(0xFF8E24AA),
    soft = Color(0xFFF3E5F5),
    accent = Color(0xFF388E3C),
    buttonText = "Add to Cart",
    deliveryIcon = "🎁",
    deliveryTitle = "Free Delivery",
    deliverySub = "Delivered in 3-5 days",
    returnPolicy = "7 days return"
)

fun detailThemeFor(key: String): DetailTheme = when (key) {
    "grocery" -> groceryTheme
    "fashion" -> fashionTheme
    "electronics" -> electronicsTheme
    "homedecor" -> homeDecorTheme
    "beauty" -> beautyTheme
    "cars" -> carsTheme
    "bikes" -> bikesTheme
    "furniture" -> furnitureTheme
    "toyskids" -> toysKidsTheme
    else -> groceryTheme
}

private fun fashionSizesFor(category: String): List<String> = when {
    category.contains("Footwear", ignoreCase = true) -> listOf("6", "7", "8", "9", "10", "11")
    category.contains("Watches", ignoreCase = true) -> emptyList()
    category.contains("Jewellery", ignoreCase = true) -> emptyList()
    category.contains("Bags", ignoreCase = true) -> emptyList()
    category.contains("Eyewear", ignoreCase = true) -> emptyList()
    category.contains("Accessories", ignoreCase = true) -> emptyList()
    category.contains("Kids", ignoreCase = true) -> listOf("2-3Y", "4-5Y", "6-7Y", "8-9Y")
    else -> listOf("S", "M", "L", "XL", "XXL")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(navController: NavController, productId: String, categoryKey: String) {
    val product = ProductStore.get(productId)
    val theme = detailThemeFor(categoryKey)
    var qty by remember { mutableIntStateOf(CartStore.qtyOf(productId)) }
    var selectedSize by remember { mutableStateOf("") }
    var booked by remember { mutableStateOf(bookedIds.contains(productId)) }
    val wishContext = LocalContext.current
    var wished by remember { mutableStateOf(WishlistStore.has(wishContext, productId)) }
    val haptic = LocalHapticFeedback.current
    var heartPop by remember { mutableStateOf(false) }
    val heartScale by animateFloatAsState(
        targetValue = if (heartPop) 1.35f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMedium),
        finishedListener = { heartPop = false },
        label = "heartScale"
    )
    val qtyPulse = remember { androidx.compose.animation.core.Animatable(1f) }
    val flyProgress = remember { androidx.compose.animation.core.Animatable(0f) }
    val cartBump = remember { androidx.compose.animation.core.Animatable(1f) }
    var flying by remember { mutableStateOf(false) }
    var bump by remember { mutableIntStateOf(0) }
    var btnPos by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    var cartPos by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    LaunchedEffect(flying) {
        if (flying) {
            flyProgress.snapTo(0f)
            flyProgress.animateTo(1f, androidx.compose.animation.core.tween(650, easing = androidx.compose.animation.core.FastOutSlowInEasing))
            bump++
            qty = 1
            flying = false
        }
    }
    LaunchedEffect(bump) {
        if (bump > 0) {
            cartBump.snapTo(1.45f)
            cartBump.animateTo(1f, spring(dampingRatio = Spring.DampingRatioHighBouncy))
        }
    }
    LaunchedEffect(qty) {
        if (qty > 0) {
            qtyPulse.snapTo(1.12f)
            qtyPulse.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }

    if (product == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Product not found")
        }
        return
    }
    LaunchedEffect(qty) {
        CartStore.setQty(product, qty)
    }

    val sizes = if (categoryKey == "fashion") fashionSizesFor(product.category + " " + product.subCategory) else theme.sizes

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { Text("Product Details", fontSize = 18.sp, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        wished = WishlistStore.toggle(wishContext, productId)
                        if (wished) {
                            heartPop = true
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    }) {
                        Icon(
                            if (wished) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = null,
                            modifier = Modifier.scale(heartScale),
                            tint = if (wished) Color(0xFFE91E63) else Color(0xFF444444)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .onGloballyPositioned { cartPos = it.positionInRoot() }
                            .scale(cartBump.value)
                    ) {
                        CartIconButton(navController)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = com.buyzz.app.ui.theme.paletteFor(categoryKey).soft
                )
            )
        },
        bottomBar = {
            Surface(shadowElevation = 12.dp, color = Color.White) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("${formatRupees(product.price)}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "MRP ${formatRupees(product.originalPrice)}",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                    if (categoryKey == "cars" || categoryKey == "bikes") {
                        if (!booked) {
                            Box(
                                modifier = Modifier
                                    .background(theme.primary, RoundedCornerShape(10.dp))
                                    .clickable {
                                        CartStore.buyNowItem = com.buyzz.app.data.CartItem(product, 1)
                                        navController.navigate("checkout")
                                    }
                                    .padding(horizontal = 32.dp, vertical = 14.dp)
                            ) {
                                Text(theme.buttonText, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF388E3C), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 32.dp, vertical = 14.dp)
                            ) {
                                Text("✓ Booked", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else if (qty == 0) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .border(1.5.dp, theme.primary, RoundedCornerShape(10.dp))
                                    .clickable {
                                        if (!flying) flying = true
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                    .padding(horizontal = 18.dp, vertical = 14.dp)
                            ) {
                                Box(Modifier.matchParentSize().onGloballyPositioned { btnPos = it.positionInRoot() })
                                Text(theme.buttonText, color = theme.primary, fontWeight = FontWeight.Bold)
                                if (flying) {
                                    val ft = flyProgress.value
                                    val fdx = cartPos.x - btnPos.x
                                    val fdy = cartPos.y - btnPos.y
                                    androidx.compose.ui.window.Popup(
                                        alignment = Alignment.TopStart,
                                        offset = androidx.compose.ui.unit.IntOffset(
                                            (fdx * ft).toInt(),
                                            (fdy * ft - Math.sin(Math.PI * ft) * 260.0).toInt()
                                        ),
                                        properties = androidx.compose.ui.window.PopupProperties(focusable = false, clippingEnabled = false)
                                    ) {
                                        com.buyzz.app.components.ProductImage(
                                            product = product,
                                            modifier = Modifier
                                                .size((46f - 26f * ft).dp)
                                                .clip(CircleShape)
                                                .border(2.dp, theme.primary, CircleShape)
                                        )
                                    }
                                }
                            }
                            if (categoryKey != "grocery") {
                                Box(
                                    modifier = Modifier
                                        .background(theme.primary, RoundedCornerShape(10.dp))
                                        .clickable {
                                            CartStore.buyNowItem = com.buyzz.app.data.CartItem(product, 1)
                                            navController.navigate("checkout")
                                        }
                                        .padding(horizontal = 18.dp, vertical = 14.dp)
                                ) {
                                    Text("Buy Now", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .scale(qtyPulse.value)
                                .border(1.5.dp, theme.primary, RoundedCornerShape(10.dp))
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "−",
                                fontSize = 24.sp,
                                color = theme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable {
                                        qty--
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                            Text(
                                "$qty",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(32.dp)
                            )
                            Text(
                                "+",
                                fontSize = 24.sp,
                                color = theme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable {
                                        qty++
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f)
                    .background(theme.soft),
                contentAlignment = Alignment.Center
            ) {
                ProductGallery(
                    product = product,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .background(theme.accent, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("${product.discountPercent}% OFF", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Column(Modifier.padding(16.dp)) {
                Text(product.seller, fontSize = 13.sp, color = theme.primary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(product.name, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        modifier = Modifier
                            .background(theme.accent, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${product.rating}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(2.dp))
                        Icon(Icons.Filled.Star, contentDescription = null, tint = Color.White, modifier = Modifier.height(12.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("${product.reviewCount} ratings", fontSize = 13.sp, color = Color.Gray)
                }

                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("${formatRupees(product.price)}", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "${formatRupees(product.originalPrice)}",
                        fontSize = 15.sp,
                        color = Color.Gray,
                        textDecoration = TextDecoration.LineThrough
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "${product.discountPercent}% off",
                        fontSize = 15.sp,
                        color = theme.accent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text("Inclusive of all taxes", fontSize = 12.sp, color = Color.Gray)
            }

            HorizontalDivider(thickness = 8.dp, color = Color(0xFFF5F5F5))
            if (sizes.isNotEmpty()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Select Size", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        sizes.forEach { size ->
                            val selected = size == selectedSize
                            Box(
                                modifier = Modifier
                                    .widthIn(min = 44.dp)
                                    .height(44.dp)
                                    .background(if (selected) theme.soft else Color.White, RoundedCornerShape(50))
                                    .border(1.5.dp, if (selected) theme.primary else Color(0xFFCCCCCC), RoundedCornerShape(50))
                                    .clickable { selectedSize = size }
                                    .padding(horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    size,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) theme.primary else Color.Black
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(thickness = 8.dp, color = Color(0xFFF5F5F5))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(theme.soft, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Text(theme.deliveryIcon, fontSize = 20.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    val realDelivery = product.deliveryDays > 0 && categoryKey != "cars" && categoryKey != "bikes" && categoryKey != "grocery"
                    val deliveryDate = java.time.LocalDate.now().plusDays(product.deliveryDays.toLong())
                        .format(java.time.format.DateTimeFormatter.ofPattern("EEE, d MMM", java.util.Locale.ENGLISH))
                    Text(
                        if (realDelivery && !product.freeDelivery) "Delivery" else theme.deliveryTitle,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (realDelivery) "Get it by $deliveryDate" else theme.deliverySub,
                        fontSize = 13.sp,
                        color = theme.accent
                    )
                }
            }

            HorizontalDivider(thickness = 8.dp, color = Color(0xFFF5F5F5))

            Column(Modifier.padding(16.dp)) {
                Text("Product Description", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(product.description, fontSize = 14.sp, color = Color(0xFF424242), lineHeight = 21.sp)
            }

            HorizontalDivider(thickness = 8.dp, color = Color(0xFFF5F5F5))

            if (product.offers.isNotEmpty()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Offers", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    product.offers.forEach { offer ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text("%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = theme.accent)
                            Spacer(Modifier.width(10.dp))
                            Text(offer, fontSize = 14.sp, color = Color(0xFF424242))
                        }
                    }
                }
                HorizontalDivider(thickness = 8.dp, color = Color(0xFFF5F5F5))
            }

            if (product.sections.isNotEmpty()) {
                SpecSheet(product.sections)
            }

            Column(Modifier.padding(16.dp)) {
                Text("Product Details", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                (
                        (if (product.sections.isEmpty()) product.specs.take(14) else emptyList()) + listOf(
                            "Category" to product.category,
                            "Sold by" to product.seller,
                            "Return Policy" to theme.returnPolicy
                        )
                        ).forEach { (label, value) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(label, fontSize = 14.sp, color = Color.Gray)
                        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            if (product.credits.isNotEmpty()) {
                var creditsOpen by remember(productId) { mutableStateOf(false) }
                Column(Modifier.padding(horizontal = 16.dp)) {
                    Row {
                        Text("Credits", fontSize = 11.sp, color = Color(0xFF999999))
                        if (!creditsOpen) {
                            Text(
                                "  more",
                                fontSize = 11.sp,
                                color = Color(0xFF1976D2),
                                modifier = Modifier.clickable { creditsOpen = true }
                            )
                        }
                    }
                    if (creditsOpen) {
                        Text(
                            product.credits.joinToString(", "),
                            fontSize = 11.sp,
                            color = Color(0xFF999999)
                        )
                        Text(
                            "less",
                            fontSize = 11.sp,
                            color = Color(0xFF1976D2),
                            modifier = Modifier.clickable { creditsOpen = false }
                        )
                    }
                }
            }

            val similarContext = LocalContext.current
            val similar by produceState(emptyList<com.buyzz.app.data.Product>(), productId) {
                value = CatalogLoader.loadSub(similarContext, product.category, product.subCategory)
                    .filter { it.id != productId }
                    .take(12)
            }
            if (similar.isNotEmpty()) {
                HorizontalDivider(thickness = 8.dp, color = Color(0xFFF5F5F5))
                Column(Modifier.padding(vertical = 16.dp)) {
                    Text(
                        "Similar Products",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(similar) { p ->
                            Column(
                                modifier = Modifier
                                    .width(140.dp)
                                    .clickable { navController.navigate("product_detail/${p.id}/$categoryKey") }
                            ) {
                                ProductImage(
                                    product = p,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(3f / 4f)
                                        .background(theme.soft, RoundedCornerShape(10.dp))
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(p.name, fontSize = 12.sp, maxLines = 2, fontWeight = FontWeight.Medium)
                                Text(formatRupees(p.price), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
@Composable
private fun SpecCell(row: Pair<String, String>, modifier: Modifier) {
    Column(modifier.padding(vertical = 6.dp)) {
        Text(row.first, fontSize = 12.sp, color = Color.Gray)
        Text(row.second, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        HorizontalDivider(Modifier.padding(top = 6.dp), color = Color(0xFFEEEEEE))
    }
}

@Composable
private fun SpecSheet(sections: List<Pair<String, List<Pair<String, String>>>>) {
    var open by remember { mutableStateOf(false) }
    val shown = if (open) sections else sections.take(2)
    Column(Modifier.padding(16.dp)) {
        Text("Specifications", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        shown.forEach { (title, rows) ->
            Spacer(Modifier.height(16.dp))
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            var i = 0
            while (i < rows.size) {
                val a = rows[i]
                val b = rows.getOrNull(i + 1)
                if (b != null && a.second.length <= 20 && b.second.length <= 20) {
                    Row(Modifier.fillMaxWidth()) {
                        SpecCell(a, Modifier.weight(1f))
                        Spacer(Modifier.width(16.dp))
                        SpecCell(b, Modifier.weight(1f))
                    }
                    i += 2
                } else {
                    SpecCell(a, Modifier.fillMaxWidth())
                    i += 1
                }
            }
        }
        if (sections.size > 2) {
            Spacer(Modifier.height(16.dp))
            OutlinedButton(
                onClick = { open = !open },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(if (open) "See less" else "See all specifications")
            }
        }
    }
    HorizontalDivider(thickness = 8.dp, color = Color(0xFFF5F5F5))
}