package com.buyzz.app.data

import android.accounts.Account
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object DriveSync {
    private const val DRIVE_SCOPE = "https://www.googleapis.com/auth/drive.appdata"
    private const val FILE_NAME = "buyzz_userdata.json"
    private const val API = "https://www.googleapis.com/drive/v3/files"
    private const val UPLOAD = "https://www.googleapis.com/upload/drive/v3/files"

    private class Unauthorized : Exception()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var appContext: Context? = null
    private var email: String? = null
    private var token: String? = null
    private var fileId: String? = null
    private var job: Job? = null

    val isReady: Boolean get() = token != null

    suspend fun authorize(context: Context, accountEmail: String?): PendingIntent? {
        appContext = context.applicationContext
        email = accountEmail
        return try {
            val builder = AuthorizationRequest.builder()
                .setRequestedScopes(listOf(Scope(DRIVE_SCOPE)))
            if (!accountEmail.isNullOrBlank()) builder.setAccount(Account(accountEmail, "com.google"))
            val result = Identity.getAuthorizationClient(context).authorize(builder.build()).await()
            if (result.hasResolution()) {
                result.pendingIntent
            } else {
                token = result.accessToken
                null
            }
        } catch (e: Exception) {
            android.util.Log.w("Buyzz", e)
            null
        }
    }

    fun onConsentResult(context: Context, data: Intent?): Boolean {
        return try {
            val result = Identity.getAuthorizationClient(context).getAuthorizationResultFromIntent(data)
            token = result.accessToken
            token != null
        } catch (e: Exception) {
            android.util.Log.w("Buyzz", e)
            false
        }
    }

    fun start() {
        UserDataStore.onChanged = {
            val json = UserDataStore.toJson()
            job?.cancel()
            job = scope.launch {
                delay(2000)
                try {
                    upload(json)
                } catch (e: Exception) {
                    android.util.Log.w("Buyzz", e)
                }
            }
        }
    }

    fun reset() {
        job?.cancel()
        UserDataStore.onChanged = null
        token = null
        fileId = null
        email = null
    }

    suspend fun syncNow() {
        withContext(Dispatchers.IO) {
            try {
                val remote = withAuth { t -> download(t) }
                var remoteModified = 0L
                if (remote != null) {
                    remoteModified = try {
                        JSONObject(remote).optLong("lastModified")
                    } catch (e: Exception) {
                        android.util.Log.w("Buyzz", e)
                        0L
                    }
                    if (remoteModified > UserDataStore.lastModified) {
                        withContext(Dispatchers.Main) { UserDataStore.applyJson(remote) }
                    }
                }
                if (UserDataStore.lastModified > remoteModified) upload(UserDataStore.toJson())
            } catch (e: Exception) {
                android.util.Log.w("Buyzz", e)
            }
        }
    }

    suspend fun deleteRemote(): Boolean = withContext(Dispatchers.IO) {
        try {
            withAuth { t ->
                val id = findFileId(t)
                if (id != null) request("DELETE", "$API/$id", t)
            }
            fileId = null
            true
        } catch (e: Exception) {
            android.util.Log.w("Buyzz", e)
            false
        }
    }

    private suspend fun upload(json: String) {
        withAuth { t ->
            val id = findFileId(t)
            if (id != null) {
                request("PATCH", "$UPLOAD/$id?uploadType=media", t, json.toByteArray(), "application/json")
            } else {
                val boundary = "buyzz_boundary"
                val meta = JSONObject()
                    .put("name", FILE_NAME)
                    .put("parents", JSONArray().put("appDataFolder"))
                    .toString()
                val body = "--$boundary\r\nContent-Type: application/json; charset=UTF-8\r\n\r\n$meta\r\n" +
                        "--$boundary\r\nContent-Type: application/json\r\n\r\n$json\r\n--$boundary--"
                val res = request(
                    "POST",
                    "$UPLOAD?uploadType=multipart",
                    t,
                    body.toByteArray(),
                    "multipart/related; boundary=$boundary"
                )
                fileId = JSONObject(res ?: "{}").optString("id").ifBlank { null }
            }
        }
    }

    private fun download(t: String): String? {
        val id = findFileId(t) ?: return null
        return request("GET", "$API/$id?alt=media", t)
    }

    private fun findFileId(t: String): String? {
        fileId?.let { return it }
        val q = URLEncoder.encode("name='$FILE_NAME'", "UTF-8")
        val res = request("GET", "$API?spaces=appDataFolder&q=$q&fields=files(id)", t) ?: return null
        val arr = JSONObject(res).optJSONArray("files")
        val id = if (arr != null && arr.length() > 0) arr.getJSONObject(0).getString("id") else null
        fileId = id
        return id
    }

    private suspend fun <T> withAuth(block: suspend (String) -> T): T {
        val t = token ?: throw Unauthorized()
        return try {
            block(t)
        } catch (e: Unauthorized) {
            android.util.Log.w("Buyzz", e)
            val ctx = appContext ?: throw e
            token = null
            authorize(ctx, email)
            val fresh = token ?: throw e
            block(fresh)
        }
    }

    private fun request(
        method: String,
        url: String,
        t: String,
        body: ByteArray? = null,
        contentType: String? = null
    ): String? {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 10000
        conn.readTimeout = 20000
        conn.setRequestProperty("Authorization", "Bearer $t")
        if (method == "PATCH") {
            conn.requestMethod = "POST"
            conn.setRequestProperty("X-HTTP-Method-Override", "PATCH")
        } else {
            conn.requestMethod = method
        }
        if (body != null) {
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", contentType)
            conn.outputStream.use { it.write(body) }
        }
        val code = conn.responseCode
        if (code == 401) throw Unauthorized()
        if (code == 404) return null
        if (code !in 200..299) throw Exception("HTTP $code")
        return conn.inputStream.bufferedReader().use { it.readText() }
    }
}