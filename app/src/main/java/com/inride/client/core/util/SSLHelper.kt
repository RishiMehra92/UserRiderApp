package com.inride.client.core.util

import android.content.Context
import java.io.InputStream
import java.security.KeyStore
import java.security.cert.CertificateFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManagerFactory

object SSLHelper {
    fun getSSLContext(context: Context, certRawResource: Int): SSLContext? {
        return try {
            // Load the certificate
            val cf = CertificateFactory.getInstance("X.509")
            val caInput: InputStream = context.resources.openRawResource(certRawResource)
            val ca = caInput.use { cf.generateCertificate(it) }

            // Create a KeyStore containing the trusted certificate
            val keyStore = KeyStore.getInstance(KeyStore.getDefaultType())
            keyStore.load(null, null)
            keyStore.setCertificateEntry("ca", ca)

            // Create a TrustManager that trusts the KeyStore
            val tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
            tmf.init(keyStore)

            // Create an SSLContext that uses the custom TrustManager
            val sslContext = SSLContext.getInstance("TLS")
            sslContext.init(null, tmf.trustManagers, null)

            sslContext
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
