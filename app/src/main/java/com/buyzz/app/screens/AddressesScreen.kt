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
import com.buyzz.app.data.UserDataStore
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.filled.Add
import com.buyzz.app.components.AddressEditorDialog
import com.buyzz.app.components.AddressRow
import com.buyzz.app.data.Address
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import com.buyzz.app.components.AddressFlowDialog
import androidx.compose.ui.graphics.Brush
import kotlinx.coroutines.delay
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.border
import androidx.compose.animation.core.animateFloat

private val Orange = Color(0xFFFF4D2E)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressesScreen(navController: NavController) {
    var editing by remember { mutableStateOf<Address?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Addresses", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editing = null
                    showEditor = true
                },
                containerColor = Orange
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White)
            }
        }
    ) { padding ->
        if (UserDataStore.addresses.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                val bob = androidx.compose.animation.core.rememberInfiniteTransition(label = "bob")
                val dy by bob.animateFloat(
                    initialValue = -8f,
                    targetValue = 8f,
                    animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                        androidx.compose.animation.core.tween(900, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                        androidx.compose.animation.core.RepeatMode.Reverse
                    ),
                    label = "bobY"
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .graphicsLayer { translationY = dy }
                            .size(96.dp)
                            .background(
                                Brush.linearGradient(listOf(Color(0xFF2979FF), Color(0xFF1B2A4E))),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(44.dp))
                    }
                    Spacer(Modifier.height(18.dp))
                    Text("No saved addresses yet", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B2A4E))
                    Spacer(Modifier.height(4.dp))
                    Text("Tap + to add your first one", fontSize = 13.sp, color = Color(0xFF888888))
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                UserDataStore.addresses.forEachIndexed { index, address ->
                    var shown by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        delay(index * 80L)
                        shown = true
                    }
                    val a by androidx.compose.animation.core.animateFloatAsState(
                        if (shown) 1f else 0f,
                        androidx.compose.animation.core.tween(380),
                        label = "addrIn"
                    )
                    val isSel = address.id == UserDataStore.selectedAddress()?.id
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = a
                                translationY = (1f - a) * 60f
                            }
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (isSel) Brush.linearGradient(listOf(Color(0xFFE8F1FF), Color.White))
                                else Brush.linearGradient(listOf(Color(0xFFFFFCF7), Color(0xFFFFFCF7)))
                            )
                            .border(
                                if (isSel) 2.dp else 1.dp,
                                if (isSel) Color(0xFF2979FF) else Color(0xFFEDE7DC),
                                RoundedCornerShape(18.dp)
                            )
                    ) {
                        AddressRow(
                        address = address,
                        selected = address.id == UserDataStore.selectedAddress()?.id,
                        onClick = { UserDataStore.selectAddress(address.id) },
                        onEdit = {
                            editing = address
                            showEditor = true
                        },
                        onDelete = { UserDataStore.deleteAddress(address.id) }
                    )
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }

    if (showEditor) {
        if (editing == null) {
            AddressFlowDialog(
                onDismiss = { showEditor = false },
                onSaved = {
                    UserDataStore.saveAddress(it)
                    showEditor = false
                }
            )
        } else {
            AddressEditorDialog(
                initial = editing,
                onDismiss = { showEditor = false },
                onSave = {
                    UserDataStore.saveAddress(it)
                    showEditor = false
                }
            )
        }
    }
}
