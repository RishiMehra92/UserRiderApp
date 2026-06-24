package com.inride.client.presentation.arriving.repository

import android.content.Context
import com.inride.client.core.util.AppLogger
import com.google.gson.JsonObject
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.RequestETAModel
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Call
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for all API calls used in the Arriving Driver screen.
 * Moves network logic out of the Activity into a testable, injectable layer.
 */
@Singleton
class ArrivingDriverRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val logger = AppLogger.create<ArrivingDriverRepository>()

    private fun getApiService(): ApiInterface =
        ApiClient.client.create(ApiInterface::class.java)

    private fun getAccessToken(): String =
        Preferences.get(context, Preferences.ACCESS_TOKEN) ?: ""

    private fun getLatitude(): String =
        Preferences.get(context, Preferences.KEY_LATITUDE) ?: "0.0"

    private fun getLongitude(): String =
        Preferences.get(context, Preferences.KEY_LONGITUDE) ?: "0.0"

    // ─── Driver ETA ─────────────────────────────────────────────────────

    suspend fun getDriverETA(
        engagementId: String,
        latitude: String,
        longitude: String,
        locale: String
    ): Result<JsonObject> = safeApiCall {
        val model = RequestETAModel().apply {
            this.engagementId = engagementId
            this.latitude = latitude
            this.longitude = longitude
            this.locale = locale
        }
        getApiService().getDriverETA(model)
    }

    // ─── Fare Management ────────────────────────────────────────────────

    suspend fun acceptUpdatedFare(
        engagementId: String,
        fare: String
    ): Result<JsonObject> {
        android.util.Log.d("UPDATED_FARE_API", "accept_clicked")
        return safeApiCall {
            val params = buildBaseParams()
            params["engagement_id"] = engagementId.ifBlank { getPreference(Preferences.KEY_ACTIVE_ENGAGEMENT_ID) }
            val roundedFare = fare.toDoubleOrNull()?.let { kotlin.math.round(it).toLong().toString() } ?: fare
            params["fare"] = roundedFare
            params["latitude"] = getLatitude()
            params["longitude"] = getLongitude()
            params["access_token"] = getAccessToken() // Explicitly ensure token is present
            android.util.Log.d("UPDATED_FARE_API", "api_params_prepared")
            getApiService().acceptUpdatedFare(params)
        }.onSuccess {
            android.util.Log.d("UPDATED_FARE_API", "accept_success")
        }.onFailure {
            android.util.Log.d("UPDATED_FARE_API", "accept_failed")
        }
    }

    suspend fun declineUpdatedFare(
        engagementId: String,
        fare: String
    ): Result<JsonObject> {
        android.util.Log.d("UPDATED_FARE_API", "reject_clicked")
        return safeApiCall {
            val params = buildBaseParams()
            params["engagement_id"] = engagementId.ifBlank { getPreference(Preferences.KEY_ACTIVE_ENGAGEMENT_ID) }
            val roundedFare = fare.toDoubleOrNull()?.let { kotlin.math.round(it).toLong().toString() } ?: fare
            params["fare"] = roundedFare
            params["latitude"] = getLatitude()
            params["longitude"] = getLongitude()
            params["access_token"] = getAccessToken() // Explicitly ensure token is present
            android.util.Log.d("UPDATED_FARE_API", "api_params_prepared")
            getApiService().declinedUpdatedFare(params)
        }.onSuccess {
            android.util.Log.d("UPDATED_FARE_API", "reject_success")
        }.onFailure {
            android.util.Log.d("UPDATED_FARE_API", "reject_failed")
        }
    }

    suspend fun updateMyFare(
        engagementId: String,
        fare: String
    ): Result<JsonObject> = safeApiCall {
        val params = buildBaseParams()
        params["engagement_id"] = engagementId.ifBlank { getPreference(Preferences.KEY_ACTIVE_ENGAGEMENT_ID) }
        val roundedFare = fare.toDoubleOrNull()?.let { kotlin.math.round(it).toLong().toString() } ?: fare
        params["fare"] = roundedFare
        params["latitude"] = getLatitude()
        params["longitude"] = getLongitude()
        params["access_token"] = getAccessToken() // Explicitly ensure token is present
        getApiService().updatedMyFare(params)
    }

    // ─── Emergency ──────────────────────────────────────────────────────

    suspend fun sendEmergencyAlert(
        engagementId: String
    ): Result<JsonObject> = safeApiCall {
        val params = HashMap<String, String>()
        params["access_token"] = getAccessToken()
        params["latitude"] = getLatitude()
        params["longitude"] = getLongitude()
        params["engagement_id"] = engagementId
        params["product_type"] = "1"
        getApiService().emergencyAlert(params)
    }

    suspend fun disableEmergencyAlert(
        engagementId: String
    ): Result<JsonObject> = safeApiCall {
        val params = HashMap<String, String>()
        params["engagement_id"] = engagementId
        params["access_token"] = getAccessToken()
        getApiService().emergencyAlertDisable(params)
    }

    // ─── Ride Cancellation ──────────────────────────────────────────────

    suspend fun cancelRideBid(
        sessionId: String,
        cancellationReason: String
    ): Result<JsonObject> = safeApiCall {
        val params = buildBaseParams()
        params["session_id"] = sessionId
        params["cancellation_reasons"] = cancellationReason
        getApiService().cancleRequestBid(params)
    }

    suspend fun cancelRide(
        engagementId: String,
        cancellationReason: String
    ): Result<JsonObject> = withContext(Dispatchers.IO) {
        try {
            val params = HashMap<String, String>()
            params["access_token"] = getAccessToken()
            params["latitude"] = getLatitude()
            params["longitude"] = getLongitude()
            params["engagement_id"] = engagementId
            params["cancellation_reasons"] = cancellationReason
            val response = getApiService().cancelRide(params).execute()
            if (response.isSuccessful && response.body() != null) {
                // Convert FeedCommonResponse to JsonObject for consistency
                val json = JsonObject().apply {
                    addProperty("flag", response.body()?.flag ?: 0)
                    addProperty("message", response.body()?.message ?: "")
                }
                Result.success(json)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Unknown error"
                logger.e("API error: ${response.code()} - $errorMsg")
                Result.failure(Exception("API error: ${response.code()}"))
            }
        } catch (e: Exception) {
            logger.e("Network error: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun startBid(params: Map<String, String>): Result<JsonObject> = withContext(Dispatchers.IO) {
        try {
            val response = getApiService().startBid(params)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Unknown error"
                logger.e("startBid API error: ${response.code()} - $errorMsg")
                Result.failure(Exception("API error: ${response.code()}"))
            }
        } catch (e: Exception) {
            logger.e("startBid Network error: ${e.message}", e)
            Result.failure(e)
        }
    }


    // ─── Location Updates ──────────────────────────────────────────────
    suspend fun updateLocationAPI(params: Map<String, String>): Result<JsonObject> = safeApiCall {
        val mutableParams = java.util.HashMap(params)
        HomeUtil.addDefaultParams(mutableParams)
        getApiService().UpdateLocationAPI(mutableParams)
    }



    // ─── Polyline Data ──────────────────────────────────────────────────

    suspend fun getPolylineFromGoogle(
        url: String
    ): Result<JsonObject> = safeApiCall {
        getApiService().getGoogleDirection(url)
    }

    suspend fun getPolylineFromOpenStreet(
        srcLat: Double, srcLng: Double,
        destLat: Double, destLng: Double
    ): Result<JsonObject> = safeApiCall {
        getApiService().createPolyLine(
            srcLng.toString(), srcLat.toString(),
            destLng.toString(), destLat.toString(),
            "full", "geojson", "true"
        )
    }

    // ─── Preferences Helpers ────────────────────────────────────────────

    fun getPreference(key: String): String =
        Preferences.getAsString(context, key)

    fun savePreference(key: String, value: String) =
        Preferences.save(context, key, value)

    fun getLastEngagementJson(): String =
        Preferences.get(context, Preferences.LAST_ENGAGEMENT_DATA) ?: ""

    fun getSessionData(): String =
        Preferences.get(context, Preferences.LAST_SESSION_DATA) ?: ""

    // ─── Internal Helpers ───────────────────────────────────────────────

    private fun buildBaseParams(): HashMap<String, String> {
        val params = HashMap<String, String>()
        params["access_token"] = getAccessToken()
        params["operator_token"] = "249469694e7e17f335cf23e203dd64ba"
        params["latitude"] = getLatitude()
        params["longitude"] = getLongitude()
        return params
    }

    /**
     * Wraps a Retrofit Call in a safe coroutine block.
     * Executes the Call synchronously on IO dispatcher.
     * Returns Result.success on 200-level response, Result.failure otherwise.
     */
    private suspend fun <T> safeApiCall(
        call: () -> Call<T>
    ): Result<T> = withContext(Dispatchers.IO) {
        try {
            val response = call().execute()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Unknown error"
                logger.e("API error: ${response.code()} - $errorMsg")
                Result.failure(Exception("API error: ${response.code()}"))
            }
        } catch (e: Exception) {
            logger.e("Network error: ${e.message}", e)
            Result.failure(e)
        }
    }
}
