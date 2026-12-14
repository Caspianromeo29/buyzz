package com.buyzz.app.screens

import com.buyzz.app.components.categoryKeyFor
import com.buyzz.app.components.formatRupees
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buyzz.app.data.UserDataStore
import com.buyzz.app.navigation.Routes
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import com.buyzz.app.components.RemoteImage
import com.buyzz.app.data.CatalogLoader
import androidx.compose.ui.graphics.Brush
import com.buyzz.app.ui.theme.paletteFor
import kotlinx.coroutines.delay
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.border

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(navController: NavController) {
    val orders = UserDataStore.orders

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Orders", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        if (orders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No orders yet", color = Color(0xFF888888))
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                orders.forEachIndexed { index, order ->
                    val first = order.items.firstOrNull()
                    val p = paletteFor(categoryKeyFor(first?.category ?: ""))
                    var shown by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        delay(index * 70L)
                        shown = true
                    }
                    val a by androidx.compose.animation.core.animateFloatAsState(
                        if (shown) 1f else 0f,
                        androidx.compose.animation.core.tween(380),
                        label = "orderIn"
                    )
                    val haptic = LocalHapticFeedback.current
                    val delivered = order.status.contains("deliver", ignoreCase = true)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = a
                                translationY = (1f - a) * 60f
                            }
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.linearGradient(listOf(p.soft, Color.White)))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                navController.navigate(Routes.orderDetail(order.id))
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(76.dp)) {
                            RemoteImage(
                                url = first?.imageUrl ?: "",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            if (order.items.size > 1) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .clip(RoundedCornerShape(topStart = 10.dp, bottomEnd = 14.dp))
                                        .background(p.deep)
                                        .padding(horizontal = 7.dp, vertical = 3.dp)
                                ) {
                                    Text("+" + (order.items.size - 1), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                first?.name ?: "Order",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = p.deep,
                                maxLines = 1
                            )
                            if (order.items.size > 1) {
                                Text(
                                    "+" + (order.items.size - 1) + " more",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = p.primary
                                )
                            }
                            Text(
                                java.text.SimpleDateFormat("d MMM yyyy", java.util.Locale.ENGLISH).format(java.util.Date(order.time)),
                                fontSize = 11.sp,
                                color = Color(0xFF888888)
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    order.status,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (delivered) Color(0xFF2E7D32) else Color(0xFFE65100),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (delivered) Color(0xFFE6F6EC) else Color(0xFFFFF1E0))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                                Text(formatRupees(order.total), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B2A4E))
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(navController: NavController, orderId: String) {
    val detailContext = LocalContext.current
    val detailScope = rememberCoroutineScope()
    val order = UserDataStore.orders.firstOrNull { it.id == orderId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Order Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        if (order == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Order not found")
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, top = 12.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                paletteFor(categoryKeyFor(order.items.firstOrNull()?.category ?: "")).primary,
                                paletteFor(categoryKeyFor(order.items.firstOrNull()?.category ?: "")).deep
                            )
                        ),
                        RoundedCornerShape(18.dp)
                    )
                    .padding(18.dp)
            ) {
                Text("Order #${order.id}", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(8.dp))
                Text(
                    order.status,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x40FFFFFF))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Placed on " + java.text.SimpleDateFormat("d MMM yyyy, h:mm a", java.util.Locale.ENGLISH)
                        .format(java.util.Date(order.time)),
                    fontSize = 12.sp,
                    color = Color(0xE6FFFFFF)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, top = 12.dp)
                    .background(Color(0xFFFFFCF7), RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFFEDE7DC), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Text("Items (${order.items.sumOf { it.qty }})", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B2A4E))
                Spacer(Modifier.height(6.dp))
                order.items.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                detailScope.launch {
                                    CatalogLoader.byIds(detailContext, setOf(item.productId))
                                    navController.navigate("product_detail/${item.productId}/${categoryKeyFor(item.category)}")
                                }
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RemoteImage(
                            url = item.imageUrl,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.name, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 2)
                            Text("Qty: ${item.qty}", fontSize = 12.sp, color = Color(0xFF888888))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${formatRupees(item.price * item.qty)}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            if (item.originalPrice > item.price) {
                                Text(
                                    "${formatRupees(item.originalPrice * item.qty)}",
                                    fontSize = 11.sp,
                                    color = Color(0xFF999999),
                                    textDecoration = TextDecoration.LineThrough
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, top = 12.dp)
                    .background(Color(0xFFFFFCF7), RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFFEDE7DC), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Text("Bill Details", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B2A4E))
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("MRP Total", fontSize = 13.sp, color = Color(0xFF888888))
                    Text("${formatRupees(order.subtotal)}", fontSize = 13.sp)
                }
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Discount", fontSize = 13.sp, color = Color(0xFF888888))
                    Text("− ${formatRupees(order.savings)}", fontSize = 13.sp, color = Color(0xFF388E3C))
                }
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Delivery", fontSize = 13.sp, color = Color(0xFF888888))
                    Text("FREE", fontSize = 13.sp, color = Color(0xFF388E3C), fontWeight = FontWeight.SemiBold)
                }
                HorizontalDivider(Modifier.padding(vertical = 10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Paid", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("${formatRupees(order.total)}", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (order.address != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, top = 12.dp)
                        .background(Color(0xFFFFFCF7), RoundedCornerShape(16.dp))
                        .border(1.dp, Color(0xFFEDE7DC), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Text("Delivered to", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B2A4E))
                    Spacer(Modifier.height(6.dp))
                    Text(order.address.label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(order.address.full(), fontSize = 13.sp, color = Color(0xFF555555))
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
