package com.buyzz.app.data

import com.buyzz.app.BuildConfig

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.util.Base64
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
object HelpApi {
    suspend fun send(subject: String, message: String, email: String = "", screenshot: ByteArray? = null): Boolean = withContext(Dispatchers.IO) {

        try {
            val c = URL("http://${BuildConfig.SERVER_HOST}:8083/help").openConnection() as HttpURLConnection
            c.requestMethod = "POST"
            c.connectTimeout = 15000
            c.readTimeout = 30000
            c.doOutput = true
            c.setRequestProperty("Content-Type", "application/json")
            val j = JSONObject()
            j.put("subject", subject)
            j.put("message", message)
            j.put("app", "Buyzz")
            j.put("email", email)
            if (screenshot != null) j.put("screenshot", Base64.encodeToString(screenshot, Base64.NO_WRAP))
            c.outputStream.use { it.write(j.toString().toByteArray()) }
            val ok = c.responseCode == 200
            c.disconnect()
            ok
        } catch (e: Exception) {
            android.util.Log.w("Buyzz", e)
            false
        }
    }
}