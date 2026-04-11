package com.inride.client.core.util

import com.inride.client.core.util.AppLogger
import com.inride.client.core.network.retrofit.Constants
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Reusable reverse-geocode helper.
 * Tries REVERSE_GEOCODE_URL first, then public Nominatim as fallback.
 *
 * Usage:
 *   // On a background thread or with a latch (blocking):
 *   val address = AddressUtil.fetchAddressSync(lat, lng)
 *
 *   // With a callback (non-blocking):
 *   AddressUtil.fetchAddress(lat, lng) { address -> ... }
 */
object AddressUtil {

    private val logger = AppLogger.create<AddressUtil>()

    /**
     * Blocking reverse geocode — call from a background thread or use the latch internally.
     * Tries REVERSE_GEOCODE_URL first, then public Nominatim.
     * Returns display_name or empty string on failure.
     */
    fun fetchAddressSync(lat: Double, lng: Double): String {
        val locale = LocaleHelper.getLanguage(MyApplication.getInstance()) ?: "en"

        val urls = listOf(
            "${Constants.REVERSE_GEOCODE_URL}?lat=$lat&lon=$lng&zoom=18&format=json&accept-language=$locale",
            "https://nominatim.openstreetmap.org/reverse?lat=$lat&lon=$lng&zoom=18&format=json&accept-language=$locale"
        )

        val latch = CountDownLatch(1)
        var result = ""

        Thread {
            for (url in urls) {
                try {
                    logger.d("fetchAddressSync trying: $url")
                    val connection = URL(url).openConnection() as HttpURLConnection
                    connection.connectTimeout = 4000
                    connection.readTimeout = 4000
                    connection.setRequestProperty("User-Agent", "InRide-Android-App")
                    connection.connect()

                    if (connection.responseCode == 200) {
                        val responseText = connection.inputStream.bufferedReader().readText()
                        val json = JSONObject(responseText)
                        val displayName = json.optString("display_name", "")
                        if (displayName.isNotEmpty()) {
                            result = displayName
                            logger.d("fetchAddressSync success from: $url")
                            break
                        }
                    }
                    connection.disconnect()
                } catch (e: Exception) {
                    logger.e("fetchAddressSync failed for $url", e)
                }
            }
            latch.countDown()
        }.start()

        try {
            latch.await(5, TimeUnit.SECONDS)
        } catch (_: InterruptedException) {
            logger.e("fetchAddressSync timed out")
        }
        return result
    }

    /**
     * Non-blocking reverse geocode with callback on the calling thread's handler.
     * Callback receives the address string (empty on failure).
     */
    fun fetchAddress(lat: Double, lng: Double, callback: (String) -> Unit) {
        Thread {
            val address = fetchAddressSync(lat, lng)
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                callback(address)
            }
        }.start()
    }

    /**
     * Checks for exact server placeholder strings.
     * These are specific patterns the backend sends when no address is set.
     */
    fun isServerPlaceholder(address: String?): Boolean {
        if (address.isNullOrBlank()) return true
        val upper = address.trim().uppercase()
        return upper == "NULL" ||
                upper == "NO_PICKUP_ADDRESS" ||
                upper == "NO_DROP_ADDRESS" ||
                upper == "NO_DESTINATION_ADDRESS" ||
                upper == "NOT_AVAILABLE" ||
                upper == "N/A"
    }

    /**
     * Returns the address if it's valid, otherwise returns a fallback.
     */
    fun safeAddress(address: String?, fallback: String): String {
        return if (isServerPlaceholder(address)) fallback else address!!
    }

    /**
     * Set of keys in Preferences that represent address names.
     */
    private val ADDRESS_KEYS = setOf(
        Constants.KEY_PICKUP_LOCATION_ADDRESS,
        "KEY_SOURCE_NAME",
        "KEY_DESTINATION_NAME",
        "KEY_DESTINATION_NAME_DISPLAY",
        "KEY_DESTINATION_NAME_SHORT",
        "KEY_SOURCE_NAME_SHORT"
    )

    /**
     * Checks if a value should be filtered out before being saved to Preferences.
     */
    fun shouldFilterSave(key: String, value: String): Boolean {
        if (!ADDRESS_KEYS.contains(key)) return false
        return isServerPlaceholder(value)
    }
}
