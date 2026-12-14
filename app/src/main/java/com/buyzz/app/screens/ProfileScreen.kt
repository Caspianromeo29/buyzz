package com.buyzz.app.screens

import com.buyzz.app.components.categoryKeyFor

import com.buyzz.app.components.formatRupees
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
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import com.buyzz.app.data.UserProfile
import androidx.compose.material.icons.filled.Add
import com.buyzz.app.components.AddressEditorDialog
import com.buyzz.app.components.AddressRow
import com.buyzz.app.data.Address
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.content.Intent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.text.style.TextDecoration
import com.buyzz.app.data.DriveSync
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.buyzz.app.data.HelpApi
import com.buyzz.app.components.effectivePhoto
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.buyzz.app.components.RemoteImage
import com.buyzz.app.data.CatalogLoader
import kotlinx.coroutines.launch
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import com.buyzz.app.components.AddressFlowDialog
import com.buyzz.app.components.photoModel
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.graphics.Brush
import com.buyzz.app.data.RewardStore
import com.buyzz.app.ui.theme.paletteFor
import kotlinx.coroutines.delay
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.border
import androidx.compose.animation.core.animateFloat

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
                                            try { client2.signOut().await() } catch (e: Exception) { }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(navController: NavController) {
    val current = UserDataStore.profile
    var photoUri by remember { mutableStateOf(effectivePhoto(current.photoUri)) }
    val photoContext = androidx.compose.ui.platform.LocalContext.current
    var name by remember { mutableStateOf(current.name) }
    var gender by remember { mutableStateOf(current.gender) }
    var dob by remember { mutableStateOf(current.dob) }
    var city by remember { mutableStateOf(current.city) }
    var mobile by remember { mutableStateOf(current.mobile) }
    var error by remember { mutableStateOf("") }

    val pickPhoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val bmp = photoContext.contentResolver.openInputStream(uri)?.use {
                    android.graphics.BitmapFactory.decodeStream(it)
                }
                if (bmp != null) {
                    val s = minOf(bmp.width, bmp.height)
                    val sq = android.graphics.Bitmap.createBitmap(bmp, (bmp.width - s) / 2, (bmp.height - s) / 2, s, s)
                    val small = android.graphics.Bitmap.createScaledBitmap(sq, 320, 320, true)
                    val bos = java.io.ByteArrayOutputStream()
                    small.compress(android.graphics.Bitmap.CompressFormat.JPEG, 80, bos)
                    photoUri = "data:image/jpeg;base64," + android.util.Base64.encodeToString(bos.toByteArray(), android.util.Base64.NO_WRAP)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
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
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .border(
                        3.dp,
                        Brush.sweepGradient(
                            listOf(Color(0xFFFF4D2E), Color(0xFFFFB300), Color(0xFFE91E63), Color(0xFF2979FF), Color(0xFFFF4D2E))
                        ),
                        CircleShape
                    )
                    .padding(6.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF0F0F0))
                    .clickable { pickPhoto.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (photoUri.isNotBlank()) {
                    AsyncImage(
                        model = photoModel(photoUri),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        Icons.Filled.Person,
                        contentDescription = null,
                        tint = Color(0xFFAAAAAA),
                        modifier = Modifier.size(46.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Orange),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.CameraAlt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 40) name = it },
                label = { Text("Full name") },
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(14.dp))

            Text("Gender", fontSize = 13.sp, color = Color(0xFF888888), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("Male", "Female", "Other").forEach {
                    val gColor = when (it) {
                        "Male" -> Color(0xFF2979FF)
                        "Female" -> Color(0xFFE91E63)
                        else -> Color(0xFF8E24AA)
                    }
                    val gHaptic = LocalHapticFeedback.current
                    FilterChip(
                        selected = gender == it,
                        onClick = {
                            gHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            gender = it
                        },
                        label = { Text(it, fontWeight = FontWeight.SemiBold) },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = gColor,
                            selectedLabelColor = Color.White,
                            containerColor = gColor.copy(alpha = 0.10f),
                            labelColor = gColor
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = gender == it,
                            borderColor = gColor.copy(alpha = 0.35f),
                            selectedBorderColor = gColor
                        )
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = dob,
                onValueChange = { if (it.length <= 10) dob = it },
                label = { Text("Date of birth (DD/MM/YYYY)") },
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = city,
                onValueChange = { if (it.length <= 40) city = it },
                label = { Text("City") },
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = mobile,
                onValueChange = { if (it.length <= 10) mobile = it.filter { c -> c.isDigit() } },
                label = { Text("Mobile number") },
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            if (error.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(error, color = Color(0xFFD32F2F), fontSize = 12.sp, modifier = Modifier.fillMaxWidth())
            }

            Spacer(Modifier.height(28.dp))

            Button(
                onClick = {
                    if (name.isBlank()) {
                        error = "Name is required"
                    } else {
                        UserDataStore.updateProfile(
                            UserProfile(
                                name = name.trim(),
                                photoUri = photoUri,
                                gender = gender,
                                dob = dob,
                                city = city.trim(),
                                mobile = mobile
                            )
                        )
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4D2E))
            ) {
                Text("Save", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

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
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Privacy Policy", fontWeight = FontWeight.Bold) },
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
                .padding(20.dp)
        ) {
            LegalHeader("Privacy Policy", "P", Color(0xFF4CAF50), Color(0xFF1B5E20))
            LegalSection(
                "1. Introduction",
                "This Privacy Policy explains how Buyzz ('the App', 'we', 'us') collects, uses, stores and protects your information when you use the App. By signing in and using the App, you agree to this Policy. If you do not agree, please do not use the App. Buyzz is a shopping simulator for entertainment; no real purchases, payments or deliveries take place."
            )
            LegalSection(
                "2. Information We Collect",
                "(a) Account information from Google Sign-In: your name, email address and profile photo. (b) Information you choose to provide: gender, date of birth, city, mobile number and delivery addresses. (c) App activity: simulated orders, cart, wishlist and search activity. (d) Support messages: the category, subject and description you submit through the Help section, along with your email address and, if you choose to attach one, a screenshot. (e) Technical data: device identifiers, advertising ID, app version and basic diagnostic data generated by Google services and by our content server when the App loads product data and images."
            )
            LegalSection(
                "3. How We Use Your Information",
                "We use your information to authenticate you, to personalise the App, to save and restore your profile, addresses and simulated order history, to respond to your support requests, to show advertising, to keep the App secure and to improve it. We do not sell your personal information."
            )
            LegalSection(
                "4. Where Your Data Is Stored",
                "Your profile, addresses and simulated order history are stored on your device and synced to the private app-data folder of your own Google Drive, which only you and this App can access. Your wishlist is stored on your device. Support messages and any screenshot you attach through the Help section are stored on our server and emailed to our support inbox. They are automatically deleted from our server after 7 days. Product data and images are served from our content server, which may log technical information such as IP address and request time for security and operation."
            )
            LegalSection(
                "5. Third-Party Services",
                "The App uses Google Sign-In and Firebase Authentication to sign you in and Google Drive to store your data. These services process data under their own privacy policies and terms. We do not control how they handle your data."
            )
            LegalSection(
                "6. Advertising",
                "The App does not show ads."
            )
            LegalSection(
                "7. Data Sharing and Disclosure",
                "We do not share your personal information with third parties except (a) the service providers named above, as needed to run the App, and (b) where required by law, court order or a lawful request from a government authority, or to protect our rights, users or the public."
            )
            LegalSection(
                "8. Data Retention and Deletion",
                "Data in your Drive and on your device remains until you delete it or delete your account. To delete your account, open Profile and tap Delete account, which sits above Logout. This permanently deletes your sign-in account, your backup file in Google Drive and the data saved on your device. You can also ask for deletion through the Help section. You can edit or delete your profile details and saved addresses from within the App. Logging out disconnects your Google account from the App but does not delete data already saved in your Google Drive; you can remove it from your Google account settings by managing the App's Drive data. Support messages and attached screenshots are automatically deleted from our server after 7 days. To ask for deletion of a support message, contact us through the Help section."
            )
            LegalSection(
                "9. Security",
                "We use reasonable technical measures to protect your information, including authenticated access through your Google account. However, no method of storage or transmission is completely secure, and we cannot guarantee absolute security."
            )
            LegalSection(
                "10. Your Rights",
                "Subject to applicable law, including the Information Technology Act, 2000 and the Digital Personal Data Protection Act, 2023, you may request access to, correction of, or erasure of your personal data, and may withdraw your consent at any time. You can exercise these rights through the Help section of the App."
            )
            LegalSection(
                "11. Children",
                "The App is not directed at children under 18. If you are under 18, you may use the App only with the consent and supervision of a parent or legal guardian. We do not knowingly collect personal data from children without such consent."
            )
            LegalSection(
                "12. Changes to This Policy",
                "We may update this Policy from time to time. The latest version will be available in the App with a revised date. Continued use of the App after an update means you accept the revised Policy."
            )
            LegalSection(
                "13. Contact",
                "For privacy questions, requests or complaints, use the Help section in the App."
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermsScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Terms & Conditions", fontWeight = FontWeight.Bold) },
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
                .padding(20.dp)
        ) {
            LegalHeader("Terms & Conditions", "T", Color(0xFF8E24AA), Color(0xFF4A148C))
            LegalSection(
                "1. Acceptance of Terms",
                "These Terms and Conditions form a binding agreement between you and the owner of Buyzz ('we', 'us'). By signing in or using the App, you confirm that you have read, understood and agree to these Terms and to our Privacy Policy. If you do not agree, do not use the App."
            )
            LegalSection(
                "2. Nature of the App",
                "Buyzz is a shopping simulation app for entertainment only. No real products are sold, no real payments are taken, and no real orders are accepted, fulfilled or shipped. Prices, discounts, ratings, rating counts, offers, delivery dates, order status and stock shown in the App are simulated or illustrative and do not constitute an offer, invoice, warranty or commitment of any kind. Any order, invoice or tracking you see is a simulation."
            )
            LegalSection(
                "3. Eligibility",
                "You must be at least 18 years old, or use the App with the consent and supervision of a parent or legal guardian, and be legally able to enter into a binding agreement under applicable law."
            )
            LegalSection(
                "4. Your Account",
                "You sign in using Google Sign-In. You are responsible for the security of your Google account and for all activity under it. Notify us through the Help section if you suspect unauthorised use."
            )
            LegalSection(
                "5. Ownership of Products and Third-Party Content",
                "We do not own, make, sell, distribute or endorse any product, brand, logo or image shown in the App. All product names, brand names, trademarks, logos, images and related content belong to their respective owners and brands. They are shown for illustration and simulation only. Their appearance in the App does not imply any affiliation, sponsorship, partnership or endorsement between us and any brand or owner. If you are a rights holder and want content removed, contact us through the Help section and we will review and act on your request promptly."
            )
            LegalSection(
                "6. Data Sources and Attribution",
                "Product information and images are drawn from open and publicly available sources, including Open Food Facts, Open Beauty Facts, Open Icecat, IKEA India's public product listings, Rebrickable, Wikimedia Commons and Pixabay, and are used under the terms of those sources. Open Food Facts and Open Beauty Facts data is available under the Open Database License (ODbL), and individual images may carry their own licences and credits. Some descriptions and product specifications, including vehicle specifications, are generated with the help of AI and may contain errors; please verify important details with the manufacturer or seller. We make no claim of ownership over third-party data and do not guarantee its accuracy, completeness or currency."
            )
            LegalSection(
                "7. Acceptable Use",
                "You agree not to misuse the App. This includes attempting to disrupt or reverse engineer it, accessing it by automated means, scraping or copying its content or data feeds, using it for unlawful purposes, or submitting false, abusive or harmful content through the Help section."
            )
            LegalSection(
                "8. Advertising",
                "The App is free and does not show ads."
            )
            LegalSection(
                "9. Intellectual Property",
                "Subject to Section 5, the App's design, software, name and original content are our property and are protected by applicable intellectual property laws. You receive a limited, personal, non-exclusive, non-transferable and revocable licence to use the App for personal, non-commercial purposes."
            )
            LegalSection(
                "10. Disclaimer of Warranties",
                "The App and all content are provided 'as is' and 'as available' without warranties of any kind, express or implied, including merchantability, fitness for a particular purpose, accuracy and non-infringement. We do not guarantee that the App will be uninterrupted, secure or error-free."
            )
            LegalSection(
                "11. Limitation of Liability",
                "To the fullest extent permitted by law, we are not liable for any indirect, incidental, special, consequential or punitive damages, or any loss of data, profits or goodwill, arising from your use of or inability to use the App, or from reliance on any simulated price, offer or content. Because no real transactions take place, you should never make financial decisions based on information in the App."
            )
            LegalSection(
                "12. Indemnity",
                "You agree to indemnify and hold us harmless from claims, losses and expenses arising from your breach of these Terms or your misuse of the App, to the extent permitted by law."
            )
            LegalSection(
                "13. Suspension and Termination",
                "We may suspend or end your access to the App at any time, with or without notice, if you breach these Terms or if we discontinue the App. You may stop using the App at any time."
            )
            LegalSection(
                "14. Governing Law and Disputes",
                "These Terms are governed by the laws of India. Subject to applicable law, the courts in India have jurisdiction over any dispute arising from these Terms or the App."
            )
            LegalSection(
                "15. Changes to These Terms",
                "We may update these Terms from time to time. The latest version will be shown in the App with a revised date. Continued use after changes means you accept the updated Terms."
            )
            LegalSection(
                "16. Contact",
                "For questions about these Terms, or to report content, use the Help section in the App."
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun LegalHeader(title: String, tag: String, c1: Color, c2: Color) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val a by androidx.compose.animation.core.animateFloatAsState(
        if (shown) 1f else 0f,
        androidx.compose.animation.core.tween(500),
        label = "legalHead"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = a
                scaleX = 0.92f + 0.08f * a
                scaleY = 0.92f + 0.08f * a
            }
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(c1, c2)))
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .background(Color(0x33FFFFFF), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(tag, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Last updated: 1 October 2026", fontSize = 12.sp, color = Color(0xE6FFFFFF))
        }
    }
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun LegalSection(title: String, body: String) {
    val n = title.takeWhile { it.isDigit() }.toIntOrNull() ?: 1
    val colors = listOf(
        Color(0xFFFF4D2E), Color(0xFF2979FF), Color(0xFFE91E63),
        Color(0xFF4CAF50), Color(0xFF8E24AA), Color(0xFFFFB300)
    )
    val accent = colors[(n - 1).mod(colors.size)]
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(((n - 1) % 5) * 60L)
        shown = true
    }
    val a by androidx.compose.animation.core.animateFloatAsState(
        if (shown) 1f else 0f,
        androidx.compose.animation.core.tween(380),
        label = "legalIn"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .graphicsLayer {
                alpha = a
                translationY = (1f - a) * 50f
            }
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFFFCF7))
            .border(1.dp, Color(0xFFEDE7DC), RoundedCornerShape(16.dp))
    ) {
        Box(
            Modifier
                .width(5.dp)
                .fillMaxHeight()
                .background(accent)
        )
        Column(Modifier.padding(14.dp)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B2A4E))
            Spacer(Modifier.height(6.dp))
            Text(body, fontSize = 13.sp, color = Color(0xFF555555), lineHeight = 20.sp)
        }
    }
    Spacer(Modifier.height(12.dp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(navController: NavController) {
    val scope = rememberCoroutineScope()
    var category by remember { mutableStateOf("General") }
    var subject by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var sent by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    var shot by remember { mutableStateOf<ByteArray?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch {
                val bytes = withContext(Dispatchers.IO) {
                    try {
                        val bmp = ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                        if (bmp == null) null else {
                            val sc = minOf(1f, 1280f / maxOf(bmp.width, bmp.height))
                            val out = if (sc < 1f) Bitmap.createScaledBitmap(bmp, (bmp.width * sc).toInt(), (bmp.height * sc).toInt(), true) else bmp
                            val bos = ByteArrayOutputStream()
                            out.compress(Bitmap.CompressFormat.JPEG, 80, bos)
                            bos.toByteArray()
                        }
                    } catch (e: Exception) {
                        null
                    }
                }
                if (bytes != null) shot = bytes else error = "Couldn't read that image"
            }
        }
    }

    val categories = listOf("General", "Order Issue", "App Bug", "Account", "Feedback", "Other")
    val subjectLimit = 80
    val descriptionLimit = 500

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Help", fontWeight = FontWeight.Bold) },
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
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFFFFB300), Color(0xFFFF6F00))))
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(Color(0x33FFFFFF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("?", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("How can we help?", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Send us a message below", fontSize = 12.sp, color = Color(0xE6FFFFFF))
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("Issue category", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1B2A4E))
            Spacer(Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                categories.forEach {
                    val chipColor = when (it) {
                        "General" -> Color(0xFF2979FF)
                        "Order Issue" -> Color(0xFFFF4D2E)
                        "App Bug" -> Color(0xFFE91E63)
                        "Account" -> Color(0xFF8E24AA)
                        "Feedback" -> Color(0xFF4CAF50)
                        else -> Color(0xFFFFB300)
                    }
                    val chipHaptic = LocalHapticFeedback.current
                    FilterChip(
                        selected = category == it,
                        onClick = {
                            chipHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            category = it
                        },
                        label = { Text(it, fontWeight = FontWeight.SemiBold) },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = chipColor,
                            selectedLabelColor = Color.White,
                            containerColor = chipColor.copy(alpha = 0.10f),
                            labelColor = chipColor
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = category == it,
                            borderColor = chipColor.copy(alpha = 0.35f),
                            selectedBorderColor = chipColor
                        )
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = subject,
                onValueChange = { if (it.length <= subjectLimit) subject = it },
                label = { Text("Subject") },
                shape = RoundedCornerShape(14.dp),
                supportingText = { Text("${subject.length}/$subjectLimit") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { if (it.length <= descriptionLimit) description = it },
                label = { Text("Describe your issue") },
                shape = RoundedCornerShape(14.dp),
                supportingText = { Text("${description.length}/$descriptionLimit") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            )

            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { picker.launch("image/*") }) {
                    Text(if (shot == null) "Attach screenshot" else "Change screenshot")
                }
                if (shot != null) {
                    Spacer(Modifier.width(12.dp))
                    Text("Attached", color = Color(0xFF2E7D32), fontSize = 13.sp)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Remove",
                        color = Color(0xFFD32F2F),
                        fontSize = 13.sp,
                        modifier = Modifier.clickable { shot = null }
                    )
                }
            }

            if (error.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(error, color = Color(0xFFD32F2F), fontSize = 12.sp)
            }

            if (sent) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Sent. We'll get back to you soon.",
                    color = Color(0xFF2E7D32),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFE6F6EC))
                        .padding(14.dp)
                )
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    sent = false
                    when {
                        subject.isBlank() -> error = "Enter a subject"
                        description.trim().length < 5 -> error = "Describe your issue"
                        else -> {
                            error = ""
                            sending = true
                            val body = "Category: $category\n\n$description"
                            scope.launch {
                                val ok = HelpApi.send(subject, body, FirebaseAuth.getInstance().currentUser?.email ?: "", shot)
                                sending = false
                                if (ok) {
                                    sent = true
                                    subject = ""
                                    description = ""
                                    shot = null
                                } else {
                                    error = "Couldn't send. Check your connection and try again."
                                }
                            }
                        }
                    }
                },
                enabled = !sending,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6F00))
            ) {
                Text(if (sending) "Sending..." else "Send", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}