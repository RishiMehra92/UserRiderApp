package com.inride.client.data.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.inride.client.core.util.AppLogger
import com.inride.client.domain.models.FeedCommonResponse
import com.inride.client.core.base.BaseRepository
import com.inride.client.core.base.BaseResult
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.data.cache.ApiCacheManager
import com.inride.client.data.remote.request.RequestRideReasoneModel
import com.inride.client.data.remote.response.reasonModel.ReasonListModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Repository for RatingScreen — fetches ride reasons, submits rating,
 * and updates polyline after ride completion.
 *
 * Caching strategy for get-ride-reason (reasons change very infrequently):
 *   L1 — companion-object in-memory cache: instant, no disk I/O, cleared on process death
 *   L2 — ApiCacheManager disk cache (SharedPreferences, 24h TTL): survives process restarts
 *
 * Both caches are locale-aware. If the user switches language, the next call
 * re-fetches from network and repopulates both caches.
 */
class RatingRepository @Inject constructor(
    private val apiServiceNew: ApiInterface,
    @ApplicationContext private val context: Context
) : BaseRepository() {

    private val logger = AppLogger.create<RatingRepository>()

    companion object {
        // L1 cache — in-memory, fast
        private var cachedReasons: ReasonListModel? = null
        private var cachedLocale: String? = null
    }

    /**
     * Returns ride reasons, preferring cached data over a network call.
     *
     * Priority:
     * 1. L1 memory cache (same locale) → immediate, no I/O
     * 2. L2 disk cache within 24h TTL (same locale) → fast parse, no network
     * 3. Network fetch → saves to both caches
     */
    suspend fun getRideReason(request: RequestRideReasoneModel): BaseResult<ReasonListModel> {
        val locale = request.locale ?: ""

        // ── L1: memory cache ────────────────────────────────────────
        val memoryCached = cachedReasons
        if (memoryCached != null && cachedLocale == locale) {
            logger.d("RideReasons: L1 memory cache HIT (locale=$locale)")
            return BaseResult.Success(memoryCached)
        }

        // ── L2: disk cache ──────────────────────────────────────────
        val diskCached = getDiskCachedReasons(locale)
        if (diskCached != null) {
            logger.d("RideReasons: L2 disk cache HIT (locale=$locale)")
            // Populate L1 from disk so next call is memory-fast
            cachedReasons = diskCached
            cachedLocale = locale
            return BaseResult.Success(diskCached)
        }

        // ── Network fetch ───────────────────────────────────────────
        logger.d("RideReasons: cache miss — fetching from network (locale=$locale)")
        val result = execute { apiServiceNew.getRideReason(request) }
        if (result is BaseResult.Success && result.data.flag == 143) {
            saveToCache(locale, result.data)
        }
        return result
    }

    /**
     * Background refresh: fetches from network and updates caches without
     * returning cached data (caller already has cached data on screen).
     * Used to keep the disk cache warm after TTL approaches expiry.
     */
    suspend fun refreshRideReasonsInBackground(request: RequestRideReasoneModel): BaseResult<ReasonListModel> {
        val locale = request.locale ?: ""
        logger.d("RideReasons: background refresh (locale=$locale)")
        val result = execute { apiServiceNew.getRideReason(request) }
        if (result is BaseResult.Success && result.data.flag == 143) {
            saveToCache(locale, result.data)
        }
        return result
    }

    /**
     * Returns true if the disk cache exists but is older than half the TTL
     * (12h), indicating a background refresh would be worthwhile.
     */
    fun isDiskCacheStale(locale: String): Boolean {
        val cachedLocaleOnDisk = Preferences.get(context, ApiCacheManager.KEY_RIDE_REASONS_LOCALE)
        if (cachedLocaleOnDisk != locale) return true
        val tsStr = Preferences.get(context, ApiCacheManager.KEY_RIDE_REASONS_TIMESTAMP) ?: return true
        val ts = tsStr.toLongOrNull() ?: return true
        val age = System.currentTimeMillis() - ts
        return age > ApiCacheManager.TTL_RIDE_REASONS / 2  // stale after 12h
    }

    // ── Private helpers ─────────────────────────────────────────────

    private fun getDiskCachedReasons(locale: String): ReasonListModel? {
        // Locale check — if the language changed, treat as a miss
        val cachedLocaleOnDisk = Preferences.get(context, ApiCacheManager.KEY_RIDE_REASONS_LOCALE)
        if (cachedLocaleOnDisk != locale) {
            logger.d("RideReasons: disk cache locale mismatch ($cachedLocaleOnDisk vs $locale)")
            return null
        }

        val json = ApiCacheManager.get(
            context,
            ApiCacheManager.KEY_RIDE_REASONS_CACHE,
            ApiCacheManager.KEY_RIDE_REASONS_TIMESTAMP,
            ApiCacheManager.TTL_RIDE_REASONS
        ) ?: return null

        return try {
            Gson().fromJson(json, ReasonListModel::class.java)
        } catch (e: Exception) {
            logger.e("RideReasons: disk cache parse error", e)
            null
        }
    }

    private fun saveToCache(locale: String, data: ReasonListModel) {
        // L1
        cachedReasons = data
        cachedLocale = locale
        // L2
        try {
            val json = Gson().toJson(data)
            ApiCacheManager.put(
                context,
                ApiCacheManager.KEY_RIDE_REASONS_CACHE,
                ApiCacheManager.KEY_RIDE_REASONS_TIMESTAMP,
                json
            )
            Preferences.save(context, ApiCacheManager.KEY_RIDE_REASONS_LOCALE, locale)
            logger.d("RideReasons: saved to disk cache (locale=$locale, ${json.length} chars)")
        } catch (e: Exception) {
            logger.e("RideReasons: failed to save disk cache", e)
        }
    }

    suspend fun rateTheDriver(params: Map<String, String>): BaseResult<FeedCommonResponse> {
        return execute { apiServiceNew.rateTheDriver(params) }
    }

    suspend fun updatePolyLine(params: Map<String, String>): BaseResult<JsonObject> {
        return execute { apiServiceNew.updatePolyLine(params) }
    }
}
