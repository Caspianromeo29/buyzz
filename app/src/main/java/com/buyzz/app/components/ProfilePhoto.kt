package com.buyzz.app.components

import com.google.firebase.auth.FirebaseAuth

fun effectivePhoto(saved: String): String {
    if (saved.startsWith("file://")) {
        val path = android.net.Uri.parse(saved).path.orEmpty()
        if (path.isNotEmpty() && java.io.File(path).exists()) return saved
    } else if (saved.isNotBlank() && !saved.startsWith("content://")) {
        return saved
    }
    val g = FirebaseAuth.getInstance().currentUser?.photoUrl?.toString().orEmpty()
    return g.replace("=s96-c", "=s400-c")
}
fun photoModel(s: String): Any {
    if (s.startsWith("data:image")) {
        val b = android.util.Base64.decode(s.substringAfter(","), android.util.Base64.DEFAULT)
        return java.nio.ByteBuffer.wrap(b)
    }
    return s
}