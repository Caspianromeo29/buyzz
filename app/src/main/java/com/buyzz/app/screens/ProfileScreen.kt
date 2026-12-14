package com.buyzz.app.screens

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.buyzz.app.data.UserDataStore
import com.buyzz.app.navigation.Routes
import androidx.compose.ui.platform.LocalContext
import com.buyzz.app.data.Session
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.buyzz.app.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.filled.Add
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import com.buyzz.app.data.DriveSync
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.buyzz.app.components.effectivePhoto
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import com.buyzz.app.components.photoModel
import androidx.compose.ui.graphics.Brush
import com.buyzz.app.data.RewardStore
import com.buyzz.app.ui.theme.paletteFor

private val Orange = Color(0xFFFF4D2E)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController) {
    val profile = UserDataStore.profile

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile", fontWeight = FontWeight.Bold) },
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
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xFFE8EAF6), Color.White)))
                    .clickable { navController.navigate(Routes.EDIT_PROFILE) }
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF0F0F0)),
                    contentAlignment = Alignment.Center
                ) {
                    if (effectivePhoto(profile.photoUri).isNotBlank()) {
                        AsyncImage(
                            model = photoModel(effectivePhoto(profile.photoUri)),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            Icons.Filled.Person,
                            contentDescription = null,
                            tint = Color(0xFFAAAAAA),
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = profile.name.ifBlank { "Add your name" },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Edit my profile",
                    fontSize = 13.sp,
                    color = Orange,
                    fontWeight = FontWeight.Medium
                )
            }

            val shownValue by androidx.compose.animation.core.animateFloatAsState(
                RewardStore.totalValue.toFloat(),
                androidx.compose.animation.core.tween(900),
                label = "totalValue"
            )
            val toNext = RewardStore.ordersToNextLevel
            val progress = if (toNext == 0) 1f else RewardStore.orderCount.toFloat() / (RewardStore.orderCount + toNext)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF1B2A4E), Color(0xFF3949AB))))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(RewardStore.levelName, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(
                            if (toNext == 0) "Top level reached" else "$toNext more order(s) to level up",
                            fontSize = 12.sp,
                            color = Color(0xFFC5CAE9)
                        )
                    }
                    Text(
                        "Streak " + RewardStore.streak,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFC107)
                    )
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = Color(0xFFFFC107),
                    trackColor = Color(0x33FFFFFF)
                )
                Spacer(Modifier.height(14.dp))
                Text("Total value ordered", fontSize = 12.sp, color = Color(0xFFC5CAE9))
                Text(
                    "\u20B9" + java.text.NumberFormat.getIntegerInstance(java.util.Locale("en", "IN")).format(shownValue.toLong()),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    "Sticker album  " + RewardStore.stickersOwned + "/9  >",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFC5CAE9),
                    modifier = Modifier.clickable { navController.navigate(Routes.STICKERS) }
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    RewardStore.categoryKeys.forEach { k ->
                        val owned = RewardStore.stickerCount(k) > 0
                        val p = paletteFor(k)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(
                                    if (owned) Brush.linearGradient(listOf(p.primary, p.deep))
                                    else Brush.linearGradient(listOf(Color(0x33FFFFFF), Color(0x33FFFFFF))),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (owned && RewardStore.stickerCount(k) > 1) {
                                Text("x" + RewardStore.stickerCount(k), fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            val trophies = listOf(
                Triple("First order", RewardStore.orderCount >= 1, Color(0xFFFF4D2E)),
                Triple("5 orders", RewardStore.orderCount >= 5, Color(0xFF2979FF)),
                Triple("7-day streak", RewardStore.bestStreak >= 7, Color(0xFFFFB300)),
                Triple("30-day streak", RewardStore.bestStreak >= 30, Color(0xFFE91E63)),
                Triple("All stickers", RewardStore.stickersOwned >= 9, Color(0xFF8E24AA)),
                Triple("1 lakh ordered", RewardStore.totalValue >= 100000L, Color(0xFF00897B))
            )
            Text(
                "Trophy shelf  " + trophies.count { it.second } + "/" + trophies.size,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B2A4E),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                trophies.forEach { t ->
                    Column(
                        modifier = Modifier
                            .width(84.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (t.second) t.third.copy(alpha = 0.12f) else Color(0xFFF2F2F5))
                            .padding(vertical = 12.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    if (t.second) Brush.linearGradient(listOf(t.third, t.third.copy(alpha = 0.6f)))
                                    else Brush.linearGradient(listOf(Color(0xFFD9D9E0), Color(0xFFC4C4CC))),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (t.second) "\u2605" else "?", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            t.first,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (t.second) Color(0xFF1B2A4E) else Color(0xFF9E9E9E),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            maxLines = 2
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))

            ProfileRow("My Orders") { navController.navigate(Routes.ORDERS) }
            ProfileRow("My Addresses") { navController.navigate(Routes.ADDRESSES) }
            ProfileRow("My Wishlist") { navController.navigate(Routes.WISHLIST) }
            ProfileRow("Privacy Policy") { navController.navigate(Routes.PRIVACY) }
            ProfileRow("Terms & Conditions") { navController.navigate(Routes.TERMS) }
            ProfileRow("Help") { navController.navigate(Routes.HELP) }
            ProfileRow("Version", showArrow = false, trailing = "1.0.0") {}

            Spacer(Modifier.height(24.dp))

            val context = LocalContext.current
            var showDelete by remember { mutableStateOf(false) }
            var deleting by remember { mutableStateOf(false) }
            var deleteFailed by remember { mutableStateOf(false) }
            val deleteScope = rememberCoroutineScope()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDelete = true }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Delete account")
            }
            Spacer(Modifier.height(8.dp))
            if (showDelete) {
                AlertDialog(
                    onDismissRequest = { if (!deleting) showDelete = false },
                    title = { Text("Delete account?") },
                    text = {
                        Text(
                            if (deleteFailed) "Could not delete your account. Check your connection and try again."
                            else "This permanently deletes your account and all saved data. This cannot be undone."
                        )
                    },
                    confirmButton = {
                        TextButton(
                            enabled = !deleting,
                            onClick = {
                                deleting = true
                                deleteFailed = false
                                deleteScope.launch {
                                    val user = FirebaseAuth.getInstance().currentUser
                                    var ok = user != null
                                    if (ok && DriveSync.isReady) ok = DriveSync.deleteRemote()
                                    if (ok) {
                                        val gso2 = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                                            .requestIdToken(context.getString(R.string.default_web_client_id))
                                            .requestEmail()
                                            .build()
                                        val client2 = GoogleSignIn.getClient(context, gso2)
                                        ok = try {
                                            user!!.delete().await()
                                            true
                                        } catch (e: Exception) {
                                            android.util.Log.w("Buyzz", e)
                                            try {
                                                val acc = client2.silentSignIn().await()
                                                user!!.reauthenticate(GoogleAuthProvider.getCredential(acc.idToken, null)).await()
                                                user.delete().await()
                                                true
                                            } catch (e2: Exception) {
                                                false
                                            }
                                        }
                                        if (ok) {
                                            try { client2.signOut().await() } catch (e: Exception) { android.util.Log.w("Buyzz", e) }
                                            Session.end()
                                            UserDataStore.wipe()
                                        }
                                    }
                                    deleting = false
                                    if (ok) {
                                        showDelete = false
                                        navController.navigate(Routes.AUTH_CHOICE) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    } else {
                                        deleteFailed = true
                                    }
                                }
                            }
                        ) { Text(if (deleting) "Deleting..." else "Delete") }
                    },
                    dismissButton = {
                        TextButton(
                            enabled = !deleting,
                            onClick = { showDelete = false; deleteFailed = false }
                        ) { Text("Cancel") }
                    }
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFFFEBEE))
                    .clickable {
                        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                            .requestEmail()
                            .build()
                        GoogleSignIn.getClient(context, gso).signOut()
                        FirebaseAuth.getInstance().signOut()
                        Session.end()
                        DriveSync.reset()
                        UserDataStore.clearAll()
                        navController.navigate(Routes.AUTH_CHOICE) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Logout", color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ProfileRow(
    label: String,
    showArrow: Boolean = true,
    trailing: String? = null,
    onClick: () -> Unit
) {
    val accent = when (label) {
        "My Orders" -> Color(0xFFFF4D2E)
        "My Addresses" -> Color(0xFF2979FF)
        "My Wishlist" -> Color(0xFFE91E63)
        "Privacy Policy" -> Color(0xFF4CAF50)
        "Terms & Conditions" -> Color(0xFF8E24AA)
        "Help" -> Color(0xFFFFB300)
        else -> Color(0xFFBBBBBB)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF7F7FC))
            .clickable(enabled = showArrow, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).background(accent, CircleShape))
            Spacer(Modifier.width(14.dp))
            Text(label, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1B2A4E))
        }
        if (trailing != null) {
            Text(trailing, fontSize = 13.sp, color = Color(0xFF999999))
        } else if (showArrow) {
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Color(0xFFBBBBBB))
        }
    }
}
