package com.buyzz.app.screens

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.ui.graphics.Brush
import com.buyzz.app.data.RewardStore
import com.buyzz.app.ui.theme.paletteFor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StickerAlbumScreen(navController: NavController) {
    val names = mapOf(
        "grocery" to "Groceries", "fashion" to "Fashion", "electronics" to "Electronics",
        "homedecor" to "Home & Decor", "beauty" to "Beauty", "bikes" to "Bikes",
        "cars" to "Cars", "furniture" to "Furniture", "toyskids" to "Toys & Kids"
    )
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sticker Album", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                RewardStore.stickersOwned.toString() + " of 9 collected",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B2A4E)
            )
            Text(
                "Earn scratch cards from the daily reward and from every order.",
                fontSize = 13.sp,
                color = Color(0xFF777777)
            )
            Spacer(Modifier.height(16.dp))
            RewardStore.categoryKeys.chunked(3).forEach { rowKeys ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowKeys.forEach { k ->
                        val count = RewardStore.stickerCount(k)
                        val p = paletteFor(k)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (count > 0) p.soft else Color(0xFFF2F2F5))
                                .padding(vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(
                                        if (count > 0) Brush.linearGradient(listOf(p.primary, p.deep))
                                        else Brush.linearGradient(listOf(Color(0xFFD9D9E0), Color(0xFFC4C4CC))),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    if (count > 0) names[k].orEmpty().take(1) else "?",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                if (count > 0) names[k].orEmpty() else "Locked",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (count > 0) p.deep else Color(0xFF9E9E9E),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            if (count > 1) {
                                Text("x$count", fontSize = 11.sp, color = p.deep)
                            }
                        }
                    }
                }
            }
        }
    }
}
