package com.buyzz.app.screens

import com.buyzz.app.components.formatRupees
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import com.buyzz.app.data.CatalogLoader
import com.buyzz.app.buttons.CartIconButton
import com.buyzz.app.components.ProductImage
import com.buyzz.app.data.Product
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.material3.FilterChip
import com.buyzz.app.components.categoryKeyFor
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(navController: NavController) {
    var query by rememberSaveable { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    val context = LocalContext.current
    var found by remember { mutableStateOf(emptyList<Product>()) }
    var catFilter by rememberSaveable { mutableStateOf("") }
    var sortMode by rememberSaveable { mutableStateOf(0) }
    val results = remember(found, catFilter, sortMode) {
        val base = if (catFilter.isEmpty()) found else found.filter { it.category == catFilter }
        when (sortMode) {
            1 -> base.sortedBy { it.price }
            2 -> base.sortedByDescending { it.price }
            3 -> base.sortedByDescending { it.rating }
            else -> base
        }
    }
    LaunchedEffect(query) {
        delay(250)
        found = CatalogLoader.search(context, query)
        catFilter = ""
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                modifier = Modifier.statusBarsPadding(),
                title = {
                    TextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search products, brands, categories") },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = null)
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                actions = { CartIconButton(navController) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        if (query.isBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Type to search", color = Color(0xFF888888), fontSize = 15.sp)
            }
        } else if (found.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No results for \"${query.trim()}\"", color = Color(0xFF888888), fontSize = 15.sp)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = catFilter.isEmpty(),
                                onClick = { catFilter = "" },
                                label = { Text("All") }
                            )
                            found.map { it.category }.distinct().forEach { c ->
                                FilterChip(
                                    selected = catFilter == c,
                                    onClick = { catFilter = c },
                                    label = { Text(c) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Relevance", "Price: Low to High", "Price: High to Low", "Rating").forEachIndexed { i, label ->
                                FilterChip(
                                    selected = sortMode == i,
                                    onClick = { sortMode = i },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                }
                items(results) { item ->
                    val product = item
                    Column(
                        modifier = Modifier.clickable {
                            navController.navigate("product_detail/${product.id}/${categoryKeyFor(product.category)}")
                        }
                    ) {
                        ProductImage(
                            product = product,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(3f / 4f)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = product.category,
                            fontSize = 11.sp,
                            color = Color(0xFF888888),
                            maxLines = 1
                        )
                        Text(
                            text = product.name,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${formatRupees(product.price)}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFF4D2E)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${formatRupees(product.originalPrice)}",
                                fontSize = 11.sp,
                                color = Color(0xFF999999),
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                        Text(
                            text = "${product.discountPercent}% off",
                            fontSize = 11.sp,
                            color = Color(0xFF388E3C)
                        )
                    }
                }
            }
        }
    }
}