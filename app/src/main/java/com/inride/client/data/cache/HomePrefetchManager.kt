package com.inride.client.data.cache

import android.content.Context
import com.inride.client.core.util.AppLogger
import com.google.gson.GsonBuilder
import com.inride.client.core.util.HomeUtil
import com.inride.client.core.common.Preferences
import com.inride.client.core.base.BaseResult
import com.inride.client.data.repository.HomeRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

/**
 * Phase 1C: Prefetches Home API data in background BEFORE navigating to HomeActivity.
 *
 * Called from SplashScreenActivity after successful login.
 * Results are cached in SharedPreferences. HomeActivity reads cache on load
 * and skips the network call if fresh data is available.
 *
 * This saves 2-3 seconds on the Home screen load time.
 */
object HomePrefetchManager {

    private val logger = AppLogger.create<HomePrefetchManager>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var isPrefetching = false

    /**
     * Start prefetching Home APIs in background.
     * Safe to call from any screen — runs on IO dispatcher.
     */
    fun prefetch(context: Context, homeRepository: HomeRepository) {
        if (isPrefetching) {
            logger.d("Already prefetching, skipping")
            return
        }
        isPrefetching = true

        val params = buildParams(context)
        logger.d("Starting background prefetch for Home APIs...")

        scope.launch {
            try {
                val cachedCity = ApiCacheManager.get(
                    context,
                    ApiCacheManager.KEY_CITY_ADDRESS_CACHE,
                    ApiCacheManager.KEY_CITY_ADDRESS_TIMESTAMP,
                    ApiCacheManager.TTL_24_HOURS
                )
                val cachedSettings = ApiCacheManager.get(
                    context,
                    ApiCacheManager.KEY_SETTINGS_CACHE,
                    ApiCacheManager.KEY_SETTINGS_TIMESTAMP,
                    ApiCacheManager.TTL_1_HOUR
                )
                val isCityCacheValid = !cachedCity.isNullOrBlank()
                val isSettingsCacheValid = !cachedSettings.isNullOrBlank()
                logger.d(
                    "Prefetch cache state: cityValid=$isCityCacheValid, settingsValid=$isSettingsCacheValid"
                )

                if (isCityCacheValid && isSettingsCacheValid) {
                    logger.d("Prefetch skipped: city_address and get_settings cache are valid")
                    return@launch
                }

                // Fetch only missing/expired data
                val tabListDeferred = if (!isCityCacheValid) async { homeRepository.callHomeTabList(params) } else null
                val settingsDeferred = if (!isSettingsCacheValid) async { homeRepository.getSetting(params) } else null

                val tabResult = tabListDeferred?.await()
                val settingsResult = settingsDeferred?.await()

                // Cache results
                if (tabResult is BaseResult.Success && tabResult.data.flag == 200) {
                    val gson = GsonBuilder().create()
                    ApiCacheManager.put(
                        context,
                        ApiCacheManager.KEY_CITY_ADDRESS_CACHE,
                        ApiCacheManager.KEY_CITY_ADDRESS_TIMESTAMP,
                        gson.toJson(tabResult.data)
                    )
                    logger.d("Prefetched city_address")
                }

                if (settingsResult is BaseResult.Success && settingsResult.data.flag == 200) {
                    val gson = GsonBuilder().create()
                    ApiCacheManager.put(
                        context,
                        ApiCacheManager.KEY_SETTINGS_CACHE,
                        ApiCacheManager.KEY_SETTINGS_TIMESTAMP,
                        gson.toJson(settingsResult.data)
                    )
                    logger.d("Prefetched get_settings")
                }
            } catch (e: Exception) {
                logger.e("Prefetch error", e)
            } finally {
                isPrefetching = false
            }
        }
    }

    private fun buildParams(context: Context): HashMap<String, String> {
        val params = HashMap<String, String>()
        params["client_id"] = "EEBUOvQq7RRJBxJm"
        params["access_token"] = Preferences.get(context, Preferences.ACCESS_TOKEN)
        params["latitude"] = Preferences.get(context, Preferences.KEY_LATITUDE)
        params["longitude"] = Preferences.get(context, Preferences.KEY_LONGITUDE)
        HomeUtil().putDefaultParams(params)
        return params
    }
}
