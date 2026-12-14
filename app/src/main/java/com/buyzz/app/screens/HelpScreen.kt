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
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.auth.FirebaseAuth
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.buyzz.app.data.HelpApi
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.border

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
                        android.util.Log.w("Buyzz", e)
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
