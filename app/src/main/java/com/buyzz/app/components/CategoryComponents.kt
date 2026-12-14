package com.buyzz.app.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.buyzz.app.buttons.CartIconButton
import com.buyzz.app.data.CatalogLoader
import com.buyzz.app.data.Product
import com.buyzz.app.data.SubInfo
import com.buyzz.app.screens.FeedItem
import com.buyzz.app.screens.buildFeed
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.buyzz.app.ui.theme.CategoryPalette
import com.buyzz.app.ui.theme.paletteFor

fun categoryKeyFor(name: String): String {
    val n = name.lowercase()
    return when {
        n.contains("bike") -> "bikes"
        n.contains("car") -> "cars"
        n.contains("fashion") -> "fashion"
        n.contains("electronic") -> "electronics"
        n.contains("beauty") -> "beauty"
        n.contains("decor") -> "homedecor"
        n.contains("furniture") -> "furniture"
        n.contains("toy") -> "toyskids"
        n.contains("kid") -> "toyskids"
        else -> "grocery"
    }
}

@Composable
fun Modifier.worldBackground(p: CategoryPalette): Modifier {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val top by animateColorAsState(
        if (entered) p.soft else Color(0xFFFAF9FF),
        tween(600),
        label = "worldTop"
    )
    val bottom by animateColorAsState(
        if (entered) Color.White else Color(0xFFFAF9FF),
        tween(600),
        label = "worldBottom"
    )
    return this.background(Brush.verticalGradient(listOf(top, bottom)))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryHomeScreen(
    navController: NavController,
    category: String,
    onSubClick: (SubInfo) -> Unit,
    onProductClick: (Product) -> Unit
) {
    val context = LocalContext.current
    var subs by remember(category) { mutableStateOf<List<SubInfo>>(emptyList()) }
    var products by remember(category) { mutableStateOf<List<Product>>(emptyList()) }
    var shown by remember(category) { mutableStateOf(24) }
    var loading by remember(category) { mutableStateOf(true) }

    LaunchedEffect(category) {
        subs = CatalogLoader.subs(context, category).filter { !it.hidden }
        products = CatalogLoader.load(context, category).sortedBy { it.id.hashCode() }
        loading = false
    }

    val feed = remember(products, shown) {
        buildFeed(products.take(shown), false)
    }
    val palette = paletteFor(categoryKeyFor(category))

    Scaffold(
        containerColor = Color.Transparent,
        modifier = Modifier.worldBackground(palette),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = palette.deep,
                    navigationIconContentColor = palette.deep,
                    actionIconContentColor = palette.deep
                ),
                title = { Text(category, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = { CartIconButton(navController) }
            )
        }
    ) { padding ->
        if (loading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (subs.isEmpty() && products.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Could not load products. Check your connection.")
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(6),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                items(items = subs, span = { _ -> GridItemSpan(2) }) { s ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { onSubClick(s) }
                    ) {
                        RemoteImage(
                            url = CatalogLoader.TILE_URL + s.tileLight,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = s.sub,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = "Popular in $category",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                items(
                    items = feed,
                    span = { item ->
                        when (item) {
                            is FeedItem.Ad -> GridItemSpan(maxLineSpan)
                            else -> GridItemSpan(3)
                        }
                    }
                ) { item ->
                    when (item) {
                        is FeedItem.Ad -> Unit
                        is FeedItem.Item -> ProductCard(
                            product = item.product,
                            onClick = { onProductClick(item.product) }
                        )
                    }
                }
                if (shown < products.size) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        LaunchedEffect(feed.size) { shown += 24 }
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubListingScreen(
    navController: NavController,
    category: String,
    subName: String,
    onProductClick: (Product) -> Unit
) {
    val context = LocalContext.current
    var products by remember(subName) { mutableStateOf<List<Product>>(emptyList()) }
    var shown by remember(subName) { mutableStateOf(24) }
    var loading by remember(subName) { mutableStateOf(true) }

    LaunchedEffect(subName) {
        products = CatalogLoader.loadSub(context, category, subName).sortedByDescending { it.reviewCount }
        loading = false
    }

    val feed = remember(products, shown) {
        buildFeed(products.take(shown), false)
    }

    val palette = paletteFor(categoryKeyFor(category))

    Scaffold(
        containerColor = Color.Transparent,
        modifier = Modifier.worldBackground(palette),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = palette.deep,
                    navigationIconContentColor = palette.deep,
                    actionIconContentColor = palette.deep
                ),
                title = { Text(subName, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = { CartIconButton(navController) }
            )
        }
    ) { padding ->
        if (loading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                items(
                    items = feed,
                    span = { item ->
                        when (item) {
                            is FeedItem.Ad -> GridItemSpan(maxLineSpan)
                            else -> GridItemSpan(1)
                        }
                    }
                ) { item ->
                    when (item) {
                        is FeedItem.Ad -> Unit
                        is FeedItem.Item -> ProductCard(
                            product = item.product,
                            onClick = { onProductClick(item.product) }
                        )
                    }
                }
                if (shown < products.size) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        LaunchedEffect(feed.size) { shown += 24 }
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }
    }
}