package com.inride.client.core.util

import java.security.MessageDigest
import java.security.NoSuchAlgorithmException

object SHA256Convertor {
    @Throws(NoSuchAlgorithmException::class)
    fun getSHA256String(token: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(token.toByteArray())

        val byteData = md.digest()

        val sb = StringBuilder()
        for (b in byteData) {
            sb.append(((b.toInt() and 0xff) + 0x100).toString(16).substring(1))
        }

        return sb.toString()
    }
}
