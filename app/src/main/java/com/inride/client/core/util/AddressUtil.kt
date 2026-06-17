package com.inride.client.core.util

import com.inride.client.core.common.Preferences
import com.inride.client.core.util.AppLogger
import com.inride.client.core.network.retrofit.Constants
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.GlobalScope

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
        val threads = mutableListOf<Thread>()

        for (url in urls) {
            val t = Thread {
                try {
                    logger.d("fetchAddressSync trying parallel: $url")
                    val connection = URL(url).openConnection() as HttpURLConnection
                    connection.connectTimeout = 3000
                    connection.readTimeout = 3000
                    connection.setRequestProperty("User-Agent", "InRide-Android-App")
                    connection.connect()

                    if (connection.responseCode == 200) {
                        val responseText = connection.inputStream.bufferedReader().readText()
                        val json = JSONObject(responseText)
                        val displayName = json.optString("display_name", "")
                        if (displayName.isNotEmpty()) {
                            synchronized(latch) {
                                if (result.isEmpty()) {
                                    result = displayName
                                    logger.d("fetchAddressSync success from: $url")
                                    latch.countDown()
                                }
                            }
                        }
                    }
                    connection.disconnect()
                } catch (e: Exception) {
                    logger.e("fetchAddressSync failed for $url", e)
                }
            }
            threads.add(t)
            t.start()
        }

        try {
            // CRITICAL: If called on the Main Thread, we must NOT block for long.
            // The system ANR threshold is 5s. If this takes 5s, it's a guaranteed crash.
            val isMainThread = android.os.Looper.myLooper() == android.os.Looper.getMainLooper()
            val timeout = if (isMainThread) 800L else 5000L
            
            if (isMainThread) {
                android.util.Log.e("ANR_TRACE", "CRITICAL: fetchAddressSync called on MAIN THREAD.")
                logger.w("CRITICAL: fetchAddressSync called on MAIN THREAD. Capping timeout to ${timeout}ms to avoid ANR.")
            }

            // Wait for any thread to finish
            latch.await(timeout, TimeUnit.MILLISECONDS)
        } catch (_: InterruptedException) {
            logger.e("fetchAddressSync interrupted")
        }

        // If no success after timeout, ensure latch is down so threads don't block indefinitely (if they were)
        // Note: Threads aren't blocked on the latch, they are just independent.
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
     * Suspendable reverse geocode that runs on Dispatchers.IO.
     * Use this instead of fetchAddressSync to avoid blocking the main thread.
     */
    suspend fun fetchAddressAsync(lat: Double, lng: Double): String = withContext(Dispatchers.IO) {
        val startMs = System.currentTimeMillis()
        android.util.Log.d("ANR_TRACE", "async_address_start lat=$lat, lng=$lng")
        val result = fetchAddressSync(lat, lng)
        val durationMs = System.currentTimeMillis() - startMs
        android.util.Log.d("ANR_TRACE", "async_address_done durationMs=$durationMs")
        result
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
                upper == "N/A" ||
                upper == "EMPTY"
    }

    /**
     * Checks if the address is either a server placeholder or a generic UI label.
     */
    fun isPlaceHolderLabel(address: String?, context: android.content.Context): Boolean {
        if (isServerPlaceholder(address)) return true
        
        // Search the string for "Current Location" (English and local)
        val currentLocationLabel = context.getString(com.inride.client.R.string.current_location)
        val loadingLabel = context.getString(com.inride.client.R.string.loading_view)
        val selectedLocationLabel = context.getString(com.inride.client.R.string.selected_location)
        val input = address?.trim() ?: ""
        if (input.equals(currentLocationLabel.trim(), ignoreCase = true)) return true
        if (input.equals(loadingLabel.trim(), ignoreCase = true)) return true
        if (input.equals(selectedLocationLabel.trim(), ignoreCase = true)) return true
        
        // Common fallbacks to prevent leaking these into the API
        val commonLabels = listOf("Current Location", "موقعي الحالي", "الموقع الحالي", "Where To?", "من أين؟", "Choose on map", "Set on map")
        if (commonLabels.any { it.equals(input, ignoreCase = true) }) return true
        
        return false
    }

    /**
     * Returns the address if it's valid, otherwise returns a fallback.
     */
    fun safeAddress(address: String?, fallback: String): String {
        return if (isServerPlaceholder(address)) fallback else address ?: fallback
    }

    /**
     * Context-aware version of safeAddress that also filters out localized UI labels
     * like "Current Location" before sending to API.
     */
    fun safeAddress(context: android.content.Context, address: String?, fallback: String): String {
        return if (isPlaceHolderLabel(address, context)) fallback else address ?: fallback
    }

    /**
     * Best-effort current-location display string for the UI.
     * Prefers the stored geocoded address, then resolves from current GPS coordinates.
     */
    fun getCurrentLocationDisplayAddress(
        context: android.content.Context,
        fallbackLabel: String = ""
    ): String {
        val lat = Preferences.get(context, Preferences.KEY_LATITUDE).toDoubleOrNull() ?: 0.0
        val lng = Preferences.get(context, Preferences.KEY_LONGITUDE).toDoubleOrNull() ?: 0.0
        
        // Strategy: Always prefer resolving a fresh address from current GPS coordinates
        // to avoid "Chandigarh fallback" issues where a stale cached address persists.
        if (lat != 0.0 && lng != 0.0) {
            val isMainThread = android.os.Looper.myLooper() == android.os.Looper.getMainLooper()
            if (isMainThread) {
                // Fire and forget to avoid ANR
                kotlinx.coroutines.GlobalScope.launch(Dispatchers.IO) {
                    val resolved = fetchAddressSync(lat, lng)
                    if (resolved.isNotBlank()) {
                        withContext(Dispatchers.Main) {
                            // Only update if the user hasn't explicitly selected a different custom location
                            val isManual = Preferences.get(context, Preferences.KEY_SOURCE_IS_CUSTOM) == "true"
                            if (!isManual) {
                                syncPickupAddress(context, resolved, isRealCurrentLocation = true)
                            } else {
                                android.util.Log.d("AddressUtil", "getCurrentLocationDisplayAddress: suppressed background sync (manual pickup active)")
                            }
                        }
                    }
                }
            } else {
                val resolved = fetchAddressSync(lat, lng)
                android.util.Log.d("WhereToSmoothness", "getCurrentLocationDisplayAddress: Resolved fresh address='$resolved' for lat=$lat, lng=$lng")
                if (resolved.isNotBlank()) {
                    syncPickupAddress(context, resolved, isRealCurrentLocation = true)
                    return resolved
                }
            }
        }

        // Fallback 1: Use cached geocoded address if it exists and isn't a placeholder
        val cachedAddress = Preferences.get(context, Preferences.KEY_CURRENT_LOCATION) ?: ""
        android.util.Log.d("WhereToSmoothness", "getCurrentLocationDisplayAddress: Falling back to cache='$cachedAddress'")
        if (!isPlaceHolderLabel(cachedAddress, context) && cachedAddress.isNotBlank()) {
            return cachedAddress
        }

        // Fallback 2: Localized "Current Location" label
        val fallback = fallbackLabel.ifBlank { context.getString(com.inride.client.R.string.current_location) }
        android.util.Log.d("ANR_TRACE", "address_fallback_used getCurrentLocationDisplayAddress using '$fallback'")
        return fallback
    }

    /**
     * Suspendable best-effort current-location display string for the UI.
     */
    suspend fun getCurrentLocationDisplayAddressAsync(
        context: android.content.Context,
        fallbackLabel: String = ""
    ): String {
        val lat = Preferences.get(context, Preferences.KEY_LATITUDE).toDoubleOrNull() ?: 0.0
        val lng = Preferences.get(context, Preferences.KEY_LONGITUDE).toDoubleOrNull() ?: 0.0
        
        if (lat != 0.0 && lng != 0.0) {
            val resolved = fetchAddressAsync(lat, lng)
            if (resolved.isNotBlank()) {
                // Must switch to main to access context for string res in syncPickupAddress if it calls it, but syncPickupAddress is safe here
                withContext(Dispatchers.Main) {
                    val isManual = Preferences.get(context, Preferences.KEY_SOURCE_IS_CUSTOM) == "true"
                    if (!isManual) {
                        syncPickupAddress(context, resolved, isRealCurrentLocation = true)
                    }
                }
                return resolved
            }
        }

        val cachedAddress = Preferences.get(context, Preferences.KEY_CURRENT_LOCATION) ?: ""
        if (!isPlaceHolderLabel(cachedAddress, context) && cachedAddress.isNotBlank()) {
            return cachedAddress
        }

        val fallback = fallbackLabel.ifBlank { context.getString(com.inride.client.R.string.current_location) }
        android.util.Log.d("ANR_TRACE", "address_fallback_used getCurrentLocationDisplayAddressAsync using '$fallback'")
        return fallback
    }

    /**
     * Set of keys in Preferences that represent address names.
     */
    private val ADDRESS_KEYS = setOf(
        Constants.KEY_PICKUP_LOCATION_ADDRESS,
        "KEY_SOURCE_NAME",
        "KEY_CURRENT_LOCATION",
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

    /**
     * Centralized logic to get the most "real" pickup address for API calls.
     * Filters out localized placeholders and server-side markers.
     * If only coordinates are available, it triggers a synchronous geocode to resolve them.
     */
    fun getActualPickupAddress(context: android.content.Context): String {
        val sourceSource = Preferences.get(context, Preferences.KEY_SOURCE_SOURCE) ?: ""
        val sourceName = Preferences.get(context, "KEY_SOURCE_NAME") ?: ""
        
        if (sourceSource == "SEARCH_RESULT" && sourceName.isNotEmpty()) {
            return sourceName
        }
        val geocodedPlace = Preferences.get(context, Preferences.KEY_CURRENT_LOCATION) ?: ""
        
        var resolved = if (isPlaceHolderLabel(sourceName, context)) {
            if (isPlaceHolderLabel(geocodedPlace, context)) "" else geocodedPlace
        } else {
            sourceName
        }
        
        // If we still don't have a human-readable address, try to resolve from current lat/lng
        if (resolved.isBlank() || isCoordinateString(resolved)) {
            val latStr = Preferences.get(context, Preferences.KEY_LATITUDE)
            val lngStr = Preferences.get(context, Preferences.KEY_LONGITUDE)
            
            val lat = latStr?.toDoubleOrNull() ?: 0.0
            val lng = lngStr?.toDoubleOrNull() ?: 0.0
            
            if (lat != 0.0 && lng != 0.0) {
                val isMainThread = android.os.Looper.myLooper() == android.os.Looper.getMainLooper()
                if (isMainThread) {
                    kotlinx.coroutines.GlobalScope.launch(Dispatchers.IO) {
                        val freshAddress = fetchAddressSync(lat, lng)
                        if (freshAddress.isNotBlank()) {
                            withContext(Dispatchers.Main) {
                                val isManual = Preferences.get(context, Preferences.KEY_SOURCE_IS_CUSTOM) == "true"
                                if (!isManual) {
                                    syncPickupAddress(context, freshAddress, isRealCurrentLocation = true)
                                }
                            }
                        }
                    }
                } else {
                    logger.d("getActualPickupAddress: Resolving coordinates synchronously ($lat, $lng)")
                    val freshAddress = fetchAddressSync(lat, lng)
                    if (freshAddress.isNotBlank()) {
                        resolved = freshAddress
                        // Sync back to preferences so other activities see it immediately
                        val isManual = Preferences.get(context, Preferences.KEY_SOURCE_IS_CUSTOM) == "true"
                        if (!isManual) {
                            syncPickupAddress(context, freshAddress, isRealCurrentLocation = true)
                        }
                    }
                }
            }
        }
        
        if (resolved.isNotBlank()) return resolved
        
        // Final fallback: use formatted coordinates if available (though fetchAddressSync should have worked)
        val lat = Preferences.get(context, Preferences.KEY_LATITUDE)
        val lng = Preferences.get(context, Preferences.KEY_LONGITUDE)
        val fallback = if (!lat.isNullOrBlank() && lat != "0.0" && !lng.isNullOrBlank() && lng != "0.0") {
            context.getString(com.inride.client.R.string.selected_location)
        } else {
            sourceName // If all else fails, return the original label
        }
        android.util.Log.d("ANR_TRACE", "address_fallback_used getActualPickupAddress using '$fallback'")
        return fallback
    }

    /**
     * Suspendable version of getActualPickupAddress.
     */
    suspend fun getActualPickupAddressAsync(context: android.content.Context): String {
        val sourceName = Preferences.get(context, "KEY_SOURCE_NAME") ?: ""
        val geocodedPlace = Preferences.get(context, Preferences.KEY_CURRENT_LOCATION) ?: ""
        
        var resolved = if (isPlaceHolderLabel(sourceName, context)) {
            if (isPlaceHolderLabel(geocodedPlace, context)) "" else geocodedPlace
        } else {
            sourceName
        }
        
        if (resolved.isBlank() || isCoordinateString(resolved)) {
            val latStr = Preferences.get(context, Preferences.KEY_LATITUDE)
            val lngStr = Preferences.get(context, Preferences.KEY_LONGITUDE)
            
            val lat = latStr?.toDoubleOrNull() ?: 0.0
            val lng = lngStr?.toDoubleOrNull() ?: 0.0
            
            if (lat != 0.0 && lng != 0.0) {
                logger.d("getActualPickupAddressAsync: Resolving coordinates asynchronously ($lat, $lng)")
                val freshAddress = fetchAddressAsync(lat, lng)
                if (freshAddress.isNotBlank()) {
                    resolved = freshAddress
                    withContext(Dispatchers.Main) {
                        val isManual = Preferences.get(context, Preferences.KEY_SOURCE_IS_CUSTOM) == "true"
                        if (!isManual) {
                            syncPickupAddress(context, freshAddress, isRealCurrentLocation = true)
                        }
                    }
                }
            }
        }
        
        if (resolved.isNotBlank()) return resolved
        
        val lat = Preferences.get(context, Preferences.KEY_LATITUDE)
        val lng = Preferences.get(context, Preferences.KEY_LONGITUDE)
        val fallback = if (!lat.isNullOrBlank() && lat != "0.0" && !lng.isNullOrBlank() && lng != "0.0") {
            context.getString(com.inride.client.R.string.selected_location)
        } else {
            sourceName
        }
        android.util.Log.d("ANR_TRACE", "address_fallback_used getActualPickupAddressAsync using '$fallback'")
        return fallback
    }

    /**
     * Checks if the string matches the pattern "(lat, lng)"
     */
    fun isCoordinateString(s: String?): Boolean {
        if (s.isNullOrBlank()) return false
        return s.startsWith("(") && s.endsWith(")") && s.contains(",")
    }

    /**
     * Updates all relevant pickup address keys in Preferences to keep them in sync.
     * @param isRealCurrentLocation If true, updates both the session pickup name AND the 
     *                             persistent GPS geocode cache (KEY_CURRENT_LOCATION).
     */
    fun syncPickupAddress(context: android.content.Context, address: String, isRealCurrentLocation: Boolean = false) {
        if (address.isBlank() || isPlaceHolderLabel(address, context)) return
        
        // If we are trying to sync a background geocoded address, but the user has 
        // already manually selected a custom location, we must block this overwrite.
        if (isRealCurrentLocation && Preferences.get(context, Preferences.KEY_SOURCE_IS_CUSTOM) == "true") {
            android.util.Log.d("AddressUtil", "syncPickupAddress: suppressed overwrite of custom pickup '$address'")
            return
        }

        Preferences.save(context, "KEY_SOURCE_NAME", address)
        if (isRealCurrentLocation) {
            Preferences.save(context, Preferences.KEY_CURRENT_LOCATION, address)
        }
        
        // Also update short name if it's too long
        val shortName = if (address.length > 30) {
            val parts = address.split(",")
            if (parts.isNotEmpty()) parts[0].trim() else address
        } else {
            address
        }
        Preferences.save(context, "KEY_SOURCE_NAME_SHORT", shortName)
    }

    /**
     * Updates all relevant destination address keys in Preferences to keep them in sync.
     */
    fun syncDestinationAddress(context: android.content.Context, address: String) {
        if (address.isBlank() || isPlaceHolderLabel(address, context)) return

        Preferences.save(context, Preferences.KEY_DESTINATION_NAME, address)
        Preferences.save(context, Preferences.KEY_DESTINATION_NAME_DISPLAY, address)

        val shortName = if (address.length > 30) {
            val parts = address.split(",")
            if (parts.isNotEmpty()) parts[0].trim() else address
        } else {
            address
        }
        Preferences.save(context, Preferences.KEY_DESTINATION_NAME_SHORT, shortName)
    }

    /**
     * Resolves a destination address from coordinates and synchronizes it into Preferences.
     * Falls back to the provided address only when reverse geocoding fails.
     */
    fun resolveAndSyncDestinationAddress(
        context: android.content.Context,
        lat: Double,
        lng: Double,
        fallback: String = ""
    ): String {
        val destSource = Preferences.get(context, Preferences.KEY_DESTINATION_SOURCE) ?: ""
        val oldDestAddress = Preferences.get(context, Preferences.KEY_DESTINATION_NAME) ?: ""

        if (destSource == "SEARCH_RESULT" && oldDestAddress.isNotEmpty()) {
            android.util.Log.d(
                "DESTINATION_ADDRESS_GUARD",
                "source=$destSource\n" +
                "old_destination_address=$oldDestAddress\n" +
                "reverse_geocode_address=\n" +
                "overwrite_blocked=true\n" +
                "final_destination_address=$oldDestAddress"
            )
            return oldDestAddress
        }

        if (lat == 0.0 || lng == 0.0) return fallback

        val isMainThread = android.os.Looper.myLooper() == android.os.Looper.getMainLooper()
        if (isMainThread) {
            kotlinx.coroutines.GlobalScope.launch(Dispatchers.IO) {
                val resolved = fetchAddressSync(lat, lng).ifBlank { fallback }
                android.util.Log.d(
                    "DESTINATION_ADDRESS_GUARD",
                    "source=$destSource\n" +
                    "old_destination_address=$oldDestAddress\n" +
                    "reverse_geocode_address=$resolved\n" +
                    "overwrite_blocked=false\n" +
                    "final_destination_address=${resolved.ifBlank { oldDestAddress }}"
                )
                if (resolved.isNotBlank()) {
                    withContext(Dispatchers.Main) {
                        syncDestinationAddress(context, resolved)
                    }
                }
            }
            return fallback
        } else {
            val resolved = fetchAddressSync(lat, lng).ifBlank { fallback }
            android.util.Log.d(
                "DESTINATION_ADDRESS_GUARD",
                "source=$destSource\n" +
                "old_destination_address=$oldDestAddress\n" +
                "reverse_geocode_address=$resolved\n" +
                "overwrite_blocked=false\n" +
                "final_destination_address=${resolved.ifBlank { oldDestAddress }}"
            )
            if (resolved.isNotBlank()) {
                syncDestinationAddress(context, resolved)
            }
            return resolved
        }
    }

    suspend fun resolveAndSyncDestinationAddressAsync(
        context: android.content.Context,
        lat: Double,
        lng: Double,
        fallback: String = ""
    ): String {
        val destSource = Preferences.get(context, Preferences.KEY_DESTINATION_SOURCE) ?: ""
        val oldDestAddress = Preferences.get(context, Preferences.KEY_DESTINATION_NAME) ?: ""

        if (destSource == "SEARCH_RESULT" && oldDestAddress.isNotEmpty()) {
            android.util.Log.d(
                "DESTINATION_ADDRESS_GUARD",
                "source=$destSource\n" +
                "old_destination_address=$oldDestAddress\n" +
                "reverse_geocode_address=\n" +
                "overwrite_blocked=true\n" +
                "final_destination_address=$oldDestAddress"
            )
            return oldDestAddress
        }

        if (lat == 0.0 || lng == 0.0) return fallback

        val resolved = fetchAddressAsync(lat, lng).ifBlank { fallback }
        android.util.Log.d(
            "DESTINATION_ADDRESS_GUARD",
            "source=$destSource\n" +
            "old_destination_address=$oldDestAddress\n" +
            "reverse_geocode_address=$resolved\n" +
            "overwrite_blocked=false\n" +
            "final_destination_address=${resolved.ifBlank { oldDestAddress }}"
        )
        if (resolved.isNotBlank()) {
            withContext(Dispatchers.Main) {
                syncDestinationAddress(context, resolved)
            }
        }
        return resolved
    }

    /**
     * Centralized logic to get the most "real" drop address for API calls.
     */
    fun getActualDropAddress(context: android.content.Context): String {
        val destSource = Preferences.get(context, Preferences.KEY_DESTINATION_SOURCE) ?: ""
        val destName = Preferences.get(context, "KEY_DESTINATION_NAME") ?: ""
        if (destSource == "SEARCH_RESULT" && destName.isNotEmpty()) {
            return destName
        }

        var resolved = if (isPlaceHolderLabel(destName, context)) "" else destName

        val lat = Preferences.get(context, Preferences.KEY_DESTINATION_LAT).toDoubleOrNull() ?: 0.0
        val lng = Preferences.get(context, Preferences.KEY_DESTINATION_LONG).toDoubleOrNull() ?: 0.0

        if ((resolved.isBlank() || isCoordinateString(resolved)) && lat != 0.0 && lng != 0.0) {
            resolved = resolveAndSyncDestinationAddress(context, lat, lng, resolved)
        }

        return resolved
    }

    suspend fun getActualDropAddressAsync(context: android.content.Context): String {
        val destSource = Preferences.get(context, Preferences.KEY_DESTINATION_SOURCE) ?: ""
        val destName = Preferences.get(context, "KEY_DESTINATION_NAME") ?: ""
        if (destSource == "SEARCH_RESULT" && destName.isNotEmpty()) {
            return destName
        }

        var resolved = if (isPlaceHolderLabel(destName, context)) "" else destName

        val lat = Preferences.get(context, Preferences.KEY_DESTINATION_LAT).toDoubleOrNull() ?: 0.0
        val lng = Preferences.get(context, Preferences.KEY_DESTINATION_LONG).toDoubleOrNull() ?: 0.0

        if ((resolved.isBlank() || isCoordinateString(resolved)) && lat != 0.0 && lng != 0.0) {
            resolved = resolveAndSyncDestinationAddressAsync(context, lat, lng, resolved)
        }

        return resolved
    }
}
