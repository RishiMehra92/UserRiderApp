package com.inride.client.data.cache

import android.content.Context
import com.inride.client.core.util.AppLogger
import com.inride.client.core.common.Preferences

/**
 * Lightweight cache manager for API responses using SharedPreferences.
 * Stores JSON response + timestamp. Returns cached data if within TTL.
 *
 * Phase 2 optimization:
 * - operator-settings: 24h TTL
 * - city_address: 24h TTL
 * - get_settings: 1h TTL
 */
object ApiCacheManager {

    private val logger = AppLogger.create<ApiCacheManager>()

    // TTL constants (milliseconds)
    const val TTL_24_HOURS = 24 * 60 * 60 * 1000L
    const val TTL_6_HOURS = 6 * 60 * 60 * 1000L
    const val TTL_1_HOUR = 1 * 60 * 60 * 1000L

    // TTL for login data freshness (avoid redundant calls right after login)
    const val TTL_5_MINUTES = 5 * 60 * 1000L

    // Cache keys
    const val KEY_OPERATOR_SETTINGS_CACHE = "cache_operator_settings_json"
    const val KEY_OPERATOR_SETTINGS_TIMESTAMP = "cache_operator_settings_ts"
    const val KEY_CITY_ADDRESS_CACHE = "cache_city_address_json"
    const val KEY_CITY_ADDRESS_TIMESTAMP = "cache_city_address_ts"
    const val KEY_SETTINGS_CACHE = "cache_settings_json"
    const val KEY_SETTINGS_TIMESTAMP = "cache_settings_ts"
    const val KEY_LOGIN_DATA_TIMESTAMP = "cache_login_data_ts"
    const val KEY_PREFETCH_ADDRESS_CACHE = "prefetch_address_json"
    const val KEY_PREFETCH_ADDRESS_TIMESTAMP = "prefetch_address_ts"
    const val KEY_FETCH_USER_ADDRESS_CACHE = "cache_fetch_user_address_json"
    const val KEY_FETCH_USER_ADDRESS_TIMESTAMP = "cache_fetch_user_address_ts"
    const val KEY_FETCH_USER_ADDRESS_SCHEDULE_CACHE = "cache_fetch_user_address_schedule_json"
    const val KEY_FETCH_USER_ADDRESS_SCHEDULE_TIMESTAMP = "cache_fetch_user_address_schedule_ts"

    // Ride reasons (get-ride-reason) — locale-aware, changes very infrequently
    const val KEY_RIDE_REASONS_CACHE = "cache_ride_reasons_json"
    const val KEY_RIDE_REASONS_TIMESTAMP = "cache_ride_reasons_ts"
    const val KEY_RIDE_REASONS_LOCALE = "cache_ride_reasons_locale"
    const val TTL_RIDE_REASONS = 24 * 60 * 60 * 1000L  // 24 hours

    /**
     * Save a JSON response to cache with current timestamp.
     */
    fun put(context: Context, cacheKey: String, timestampKey: String, jsonData: String) {
        // Use asynchronous save (apply) to prevent UI thread blocking during large JSON writes.
        Preferences.save(context, cacheKey, jsonData)
        Preferences.save(context, timestampKey, System.currentTimeMillis().toString())
        logger.d("Cached $cacheKey (${jsonData.length} chars)")
    }

    /**
     * Get cached JSON if within TTL, null otherwise.
     */
    fun get(context: Context, cacheKey: String, timestampKey: String, ttlMs: Long): String? {
        val cached = Preferences.get(context, cacheKey)
        if (cached.isNullOrEmpty()) return null

        val timestampStr = Preferences.get(context, timestampKey)
        if (timestampStr.isNullOrEmpty()) return null

        return try {
            val timestamp = timestampStr.toLong()
            val age = System.currentTimeMillis() - timestamp
            if (age <= ttlMs) {
                logger.d("Cache HIT for $cacheKey (age=${age / 1000}s, ttl=${ttlMs / 1000}s)")
                cached
            } else {
                logger.d("Cache EXPIRED for $cacheKey (age=${age / 1000}s, ttl=${ttlMs / 1000}s)")
                null
            }
        } catch (e: NumberFormatException) {
            null
        }
    }

    /**
     * Check if cache is valid (within TTL).
     */
    fun isValid(context: Context, timestampKey: String, ttlMs: Long): Boolean {
        val timestampStr = Preferences.get(context, timestampKey)
        if (timestampStr.isNullOrEmpty()) return false
        return try {
            val age = System.currentTimeMillis() - timestampStr.toLong()
            age <= ttlMs
        } catch (e: NumberFormatException) {
            false
        }
    }

    /**
     * Invalidate a specific cache entry.
     */
    fun invalidate(context: Context, cacheKey: String, timestampKey: String) {
        Preferences.save(context, cacheKey, "")
        Preferences.save(context, timestampKey, "")
        logger.d("Invalidated cache: $cacheKey")
    }

    /**
     * Invalidate all app caches.
     */
    fun invalidateAll(context: Context) {
        invalidate(context, KEY_OPERATOR_SETTINGS_CACHE, KEY_OPERATOR_SETTINGS_TIMESTAMP)
        invalidate(context, KEY_CITY_ADDRESS_CACHE, KEY_CITY_ADDRESS_TIMESTAMP)
        invalidate(context, KEY_SETTINGS_CACHE, KEY_SETTINGS_TIMESTAMP)
        invalidate(context, KEY_PREFETCH_ADDRESS_CACHE, KEY_PREFETCH_ADDRESS_TIMESTAMP)
        invalidate(context, KEY_FETCH_USER_ADDRESS_CACHE, KEY_FETCH_USER_ADDRESS_TIMESTAMP)
        invalidate(context, KEY_FETCH_USER_ADDRESS_SCHEDULE_CACHE, KEY_FETCH_USER_ADDRESS_SCHEDULE_TIMESTAMP)
        invalidate(context, KEY_RIDE_REASONS_CACHE, KEY_RIDE_REASONS_TIMESTAMP)
        Preferences.save(context, KEY_RIDE_REASONS_LOCALE, "")

        // Clear localized data stored directly in preferences
        Preferences.save(context, Preferences.KEY_HOME_TAB_LIST, "")
        Preferences.save(context, Preferences.BID_MESAGE, "")
        Preferences.save(context, Preferences.KEY_BIDDING_TEXT_SETTING, "")
        Preferences.save(context, Preferences.CANCELATION_REASON, "")
        Preferences.save(context, Preferences.HOURLY_LIST, "")
        Preferences.save(context, Preferences.LAST_MESSAGE, "")

        // Reset sync markers to force HomeActivity to re-fetch all address data immediately
        Preferences.save(context, Preferences.KEY_LAST_SYNC_DATE, "")
        Preferences.save(context, Preferences.KEY_LAST_SYNC_TIME, "")

        // Clear persistent regions cache so old vehicle categories are not restored in the previous language
        Preferences.save(context, "KEY_REGIONS_CACHE", "")
        Preferences.save(context, "KEY_REGIONS_CACHE_LAT", "0")
        Preferences.save(context, "KEY_REGIONS_CACHE_LNG", "0")

        // Clear in-memory session cache so old regional fares / vehicle lists are not reused
        FindDriverSessionCache.clearAll()

        logger.i("All API caches and localized preference data invalidated")
    }
}
