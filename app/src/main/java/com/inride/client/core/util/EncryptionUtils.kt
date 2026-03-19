package com.inride.client.core.util

import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

object EncryptionUtils {
    private const val ALGORITHM = "AES"
    private const val TRANSFORMATION = "AES/CBC/PKCS5Padding"
    private const val ENCRYPTION_KEY = "your-32-byte-long-encryption-key" // Replace with your key

    // Decrypt method
    @JvmStatic
    fun decrypt(encryptedData: String?): String? {
        if (encryptedData.isNullOrEmpty()) return null
        return try {
            // Split the IV and the encrypted data
            val parts = encryptedData.split(":")
            if (parts.size != 2) {
                throw IllegalArgumentException("Invalid encrypted data format.")
            }

            // Convert IV and encrypted data from hex to bytes
            val iv = hexToBytes(parts[0])
            val encryptedBytes = hexToBytes(parts[1])

            // Create AES key and initialize Cipher for decryption
            val secretKeySpec = SecretKeySpec(ENCRYPTION_KEY.toByteArray(Charsets.UTF_8), ALGORITHM)
            val ivParameterSpec = IvParameterSpec(iv)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivParameterSpec)

            // Perform decryption
            val decryptedBytes = cipher.doFinal(encryptedBytes)
            String(decryptedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
            null // Return null or handle the error as needed
        }
    }

    // Utility method to convert hex string to byte array
    private fun hexToBytes(hex: String): ByteArray {
        val len = hex.length
        val bytes = ByteArray(len / 2)
        for (i in 0 until len step 2) {
            bytes[i / 2] = ((Character.digit(hex[i], 16) shl 4) +
                    Character.digit(hex[i + 1], 16)).toByte()
        }
        return bytes
    }

    @JvmStatic
    fun encrypt(hex: String): String {
        return hex
    }
}
