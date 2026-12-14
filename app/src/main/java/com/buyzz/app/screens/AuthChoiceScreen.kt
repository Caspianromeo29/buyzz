package com.buyzz.app.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buyzz.app.R
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch
import com.buyzz.app.data.DriveSync
import com.buyzz.app.data.UserDataStore

@Composable
fun AuthChoiceScreen(onSignedIn: () -> Unit) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()

    val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestIdToken(context.getString(R.string.default_web_client_id))
        .requestEmail()
        .build()
    val googleClient: GoogleSignInClient = GoogleSignIn.getClient(context, gso)

    val driveConsentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        DriveSync.onConsentResult(context, result.data)
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        try {
            val account = GoogleSignIn.getSignedInAccountFromIntent(result.data).result
            val credential = GoogleAuthProvider.getCredential(account.idToken, null)
            auth.signInWithCredential(credential).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    kotlinx.coroutines.MainScope().launch {
                        val pendingIntent = DriveSync.authorize(context, account.email)
                        pendingIntent?.let {
                            driveConsentLauncher.launch(
                                androidx.activity.result.IntentSenderRequest.Builder(it.intentSender).build()
                            )
                        }
                        DriveSync.start()
                        DriveSync.syncNow()
                        if (UserDataStore.profile.photoUri.isBlank() && account.photoUrl != null) {
                            UserDataStore.updateProfile(UserDataStore.profile.copy(photoUri = account.photoUrl.toString()))
                        }
                        onSignedIn()
                    }
                }
            }
        } catch (e: ApiException) {
            android.util.Log.w("Buyzz", e)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_buyzz),
            contentDescription = null,
            modifier = Modifier.size(120.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Welcome to Buyzz",
            style = TextStyle(
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A)
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Shop anything, spend nothing",
            style = TextStyle(
                fontSize = 15.sp,
                color = Color(0xFF888888)
            )
        )
        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick = { launcher.launch(googleClient.signInIntent) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4D2E))
        ) {
            Text("Continue with Google", fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "By continuing, you agree to our Terms & Conditions and Privacy Policy",
            style = TextStyle(
                fontSize = 12.sp,
                color = Color(0xFFAAAAAA),
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}