package com.inride.client.data.cache

import android.content.Context
import com.google.gson.Gson
import com.inride.client.core.common.Preferences
import com.inride.client.core.util.AppLogger

/**
 * Shared cache helper for /v8/customer/fetch_user_address response.
 *
 * Behavior:
 * - Valid cache (<= 24h): return cache, skip API
 * - Expired/missing cache: API call allowed
 * - API failure: fallback to stale cache if parseable
 * - Corrupted cache JSON: auto-invalidate
 */
object UserAddressCacheHelper {

    private val logger = AppLogger.create<UserAddressCacheHelper>()
    private val gson = Gson()

    fun <T> getValidCache(
        context: Context,
        cacheKey: String,
        timestampKey: String,
        modelClass: Class<T>
    ): T? {
        val cached = ApiCacheManager.get(
            context = context,
            cacheKey = cacheKey,
            timestampKey = timestampKey,
            ttlMs = ApiCacheManager.TTL_24_HOURS
        ) ?: return null

        return parseOrInvalidate(context, cached, cacheKey, timestampKey, modelClass, "valid")
    }

    fun <T> getAnyCache(
        context: Context,
        cacheKey: String,
        timestampKey: String,
        modelClass: Class<T>
    ): T? {
        val cached = Preferences.get(context, cacheKey)
        if (cached.isNullOrBlank()) return null
        return parseOrInvalidate(context, cached, cacheKey, timestampKey, modelClass, "stale")
    }

    fun put(context: Context, cacheKey: String, timestampKey: String, responseJson: String) {
        if (responseJson.isBlank()) return
        ApiCacheManager.put(context, cacheKey, timestampKey, responseJson)
    }

    private fun <T> parseOrInvalidate(
        context: Context,
        json: String,
        cacheKey: String,
        timestampKey: String,
        modelClass: Class<T>,
        bucket: String
    ): T? {
        return try {
            gson.fromJson(json, modelClass)
        } catch (e: Exception) {
            logger.e("UserAddressCache: invalid $bucket cache. Invalidating $cacheKey", e)
            ApiCacheManager.invalidate(context, cacheKey, timestampKey)
            null
        }
    }
}

