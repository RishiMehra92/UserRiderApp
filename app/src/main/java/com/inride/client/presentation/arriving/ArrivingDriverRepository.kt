package com.inride.client.presentation.arriving

import android.content.Context
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.inride.client.core.util.HomeUtil
import com.inride.client.domain.models.LoginOtp.LastEngagementInfo
import com.inride.client.domain.models.RequestETAModel
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse
import com.inride.client.core.util.EncryptionUtils
import com.inride.client.core.util.MyApplication
import com.inride.client.core.util.Utils
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.retrofit.ApiClient
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.core.network.retrofit.ApiResponseFlags
import com.inride.client.core.network.retrofit.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * Repository for ArrivingDriver API calls.
 * Wraps Retrofit callbacks with suspendCancellableCoroutine for clean coroutine usage.
 * Uses old ApiClient static factories (not Hilt-injected) matching the Java codebase.
 */
@Singleton
class ArrivingDriverRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val apiInterface: ApiInterface
        get() = ApiClient.getClient().create(ApiInterface::class.java)

    private companion object {
        const val CLIENT_ID = "EEBUOvQq7RRJBxJm"
        const val OPERATOR_TOKEN = "249469694e7e17f335cf23e203dd64ba"
        const val POLYGON_TYPE_ARRIVAL = "ARRIVAL"
        const val ACTION_TYPE_CLIENT = "CLIENT"
        const val LOGIN_TYPE_DEFAULT = "0"
        const val PRODUCT_TYPE_RIDE = "1"
        const val CANCELLATION_REASON = "changed the plan"
    }

    // ==================== Emergency APIs ====================

    suspend fun emergencyAlert(engagementId: String): ApiResult<JSONObject> =
        withContext(Dispatchers.IO) {
            if (!MyApplication.getInstance().isOnline()) return@withContext ApiResult.NetworkError
            val params = buildEmergencyParams(engagementId)
            wrapJsonCall { apiInterface.emergencyAlert(params) }
        }

    suspend fun emergencyAlertDisable(engagementId: String): ApiResult<JSONObject> =
        withContext(Dispatchers.IO) {
            if (!MyApplication.getInstance().isOnline()) return@withContext ApiResult.NetworkError
            val params = buildEmergencyParams(engagementId)
            wrapJsonCall { apiInterface.emergencyAlertDisable(params) }
        }

    // ==================== ETA API ====================

    suspend fun getDriverETA(engagementId: String): ApiResult<JSONObject> =
        withContext(Dispatchers.IO) {
            if (!MyApplication.getInstance().isOnline()) return@withContext ApiResult.NetworkError
            val model = RequestETAModel().apply {
                setEngagementId(engagementId)
                locale = Preferences.get(context, Preferences.KEY_LANGUAGE)
                latitude = Preferences.get(context, Preferences.KEY_LATITUDE)
                longitude = Preferences.get(context, Preferences.KEY_LONGITUDE)
            }
            wrapJsonCall { apiInterface.getDriverETA(model) }
        }

    // ==================== Polyline APIs ====================

    suspend fun updatePolyLine(engagementId: String, encodedPath: String): ApiResult<JSONObject> =
        withContext(Dispatchers.IO) {
            if (!MyApplication.getInstance().isOnline()) return@withContext ApiResult.NetworkError
            val params = HashMap<String, String>().apply {
                put("client_id", CLIENT_ID)
                put("access_token", getAccessToken())
                put("operator_token", OPERATOR_TOKEN)
                put(Constants.KEY_ENGAGEMENT_ID, engagementId)
                put("action_type", ACTION_TYPE_CLIENT)
                put("encoded_path", encodedPath)
                put("polygon_type", POLYGON_TYPE_ARRIVAL)
            }
            HomeUtil.addDefaultParams(params)
            wrapJsonCall { apiInterface.updatePolyLine(params) }
        }

    suspend fun fetchOpenStreetPolyline(
        sourceLng: Double,
        sourceLat: Double,
        destLng: Double,
        destLat: Double
    ): ApiResult<List<LatLng>> =
        withContext(Dispatchers.IO) {
            if (!MyApplication.getInstance().isOnline()) return@withContext ApiResult.NetworkError
            val openStreetApi = ApiClient.getOpenStreetPolylineClient().create(ApiInterface::class.java)
            try {
                suspendCancellableCoroutine<ApiResult<List<LatLng>>> { cont ->
                    val call = openStreetApi.createPolyLine(
                        sourceLng.toString(), sourceLat.toString(),
                        destLng.toString(), destLat.toString(),
                        "full", "polyline", "true"
                    )
                    cont.invokeOnCancellation { call.cancel() }
                    call.enqueue(object : Callback<JsonObject> {
                        override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                            if (response.isSuccessful && response.body() != null) {
                                val list = Utils.getLatLngListFromOSM(response.body().toString())
                                cont.resume(ApiResult.Success(list ?: emptyList()))
                            } else {
                                cont.resume(ApiResult.Error("OpenStreet polyline failed", -1))
                            }
                        }

                        override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                            cont.resume(ApiResult.Error(t.message ?: "Network error", -1))
                        }
                    })
                }
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Unknown error", -1)
            }
        }

    suspend fun fetchGooglePolyline(
        googleKey: String,
        sourceLat: Double, sourceLng: Double,
        destLat: Double, destLng: Double
    ): ApiResult<String> =
        withContext(Dispatchers.IO) {
            if (!MyApplication.getInstance().isOnline()) return@withContext ApiResult.NetworkError
            val url = Utils.makeURL(googleKey, sourceLat, sourceLng, destLat, destLng)
            try {
                suspendCancellableCoroutine<ApiResult<String>> { cont ->
                    val call = apiInterface.getGoogleDirection(url)
                    cont.invokeOnCancellation { call.cancel() }
                    call.enqueue(object : Callback<JsonObject> {
                        override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                            if (response.isSuccessful && response.body() != null) {
                                cont.resume(ApiResult.Success(response.body().toString()))
                            } else {
                                cont.resume(ApiResult.Error("Google direction failed", -1))
                            }
                        }

                        override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                            cont.resume(ApiResult.Error(t.message ?: "Network error", -1))
                        }
                    })
                }
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Unknown error", -1)
            }
        }

    suspend fun fetchSelfServerPolyline(
        serverUrl: String,
        sourceLat: Double, sourceLng: Double,
        destLat: Double, destLng: Double
    ): ApiResult<String> =
        withContext(Dispatchers.IO) {
            if (!MyApplication.getInstance().isOnline()) return@withContext ApiResult.NetworkError
            val url = Utils.makeURLForSelf(serverUrl, sourceLat, sourceLng, destLat, destLng)
            try {
                suspendCancellableCoroutine<ApiResult<String>> { cont ->
                    val call = apiInterface.getGoogleDirection(url)
                    cont.invokeOnCancellation { call.cancel() }
                    call.enqueue(object : Callback<JsonObject> {
                        override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                            if (response.isSuccessful && response.body() != null) {
                                cont.resume(ApiResult.Success(response.body().toString()))
                            } else {
                                cont.resume(ApiResult.Error("Self server polyline failed", -1))
                            }
                        }

                        override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                            cont.resume(ApiResult.Error(t.message ?: "Network error", -1))
                        }
                    })
                }
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Unknown error", -1)
            }
        }

    // ==================== Fare APIs ====================

    suspend fun acceptUpdatedFare(rideId: Long, fare: String): ApiResult<JSONObject> =
        withContext(Dispatchers.IO) {
            if (!MyApplication.getInstance().isOnline()) return@withContext ApiResult.NetworkError
            val params = buildFareParams(fare, rideId.toString())
            wrapJsonCall { apiInterface.acceptUpdatedFare(params) }
        }

    suspend fun declinedUpdatedFare(rideId: Long, fare: String): ApiResult<JSONObject> =
        withContext(Dispatchers.IO) {
            if (!MyApplication.getInstance().isOnline()) return@withContext ApiResult.NetworkError
            val params = buildFareParams(fare, rideId.toString())
            wrapJsonCall { apiInterface.declinedUpdatedFare(params) }
        }

    suspend fun updatedMyFare(engagementId: String, fare: String): ApiResult<JSONObject> =
        withContext(Dispatchers.IO) {
            if (!MyApplication.getInstance().isOnline()) return@withContext ApiResult.NetworkError
            val params = buildFareParams(fare, engagementId)
            wrapJsonCall { apiInterface.updatedMyFare(params) }
        }

    // ==================== Cancel Request ====================

    suspend fun cancelRequest(sessionId: String): ApiResult<JSONObject> =
        withContext(Dispatchers.IO) {
            if (!MyApplication.getInstance().isOnline()) return@withContext ApiResult.NetworkError
            val params = HashMap<String, String>().apply {
                put("access_token", getAccessToken())
                put("os_version", MyApplication.getInstance().osVersion())
                put("latitude", Preferences.get(context, Preferences.KEY_LATITUDE))
                put("longitude", Preferences.get(context, Preferences.KEY_LONGITUDE))
                put("operator_token", OPERATOR_TOKEN)
                put("login_type", LOGIN_TYPE_DEFAULT)
                put("session_id", sessionId)
                put("cancellation_reasons", CANCELLATION_REASON)
            }
            HomeUtil().putDefaultParams(params)
            wrapJsonCall { apiInterface.cancleRequestBid(params) }
        }

    // ==================== Login API ====================

    suspend fun loginUsingAccessToken(params: HashMap<String, String>): ApiResult<VerifyOTPResponse> =
        withContext(Dispatchers.IO) {
            if (!MyApplication.getInstance().isOnline()) return@withContext ApiResult.NetworkError
            try {
                suspendCancellableCoroutine<ApiResult<VerifyOTPResponse>> { cont ->
                    val call = apiInterface.loginUsingAccessToken(params)
                    cont.invokeOnCancellation { call.cancel() }
                    call.enqueue(object : Callback<VerifyOTPResponse> {
                        override fun onResponse(
                            call: Call<VerifyOTPResponse>,
                            response: Response<VerifyOTPResponse>
                        ) {
                            try {
                                if (response.isSuccessful && response.body() != null) {
                                    cont.resume(ApiResult.Success(response.body()!!))
                                } else {
                                    cont.resume(ApiResult.Error("Login failed", response.code()))
                                }
                            } catch (e: Exception) {
                                cont.resume(ApiResult.Error(e.message ?: "Parse error", -1))
                            }
                        }

                        override fun onFailure(call: Call<VerifyOTPResponse>, t: Throwable) {
                            cont.resume(ApiResult.Error(t.message ?: "Network error", -1))
                        }
                    })
                }
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Unknown error", -1)
            }
        }

    // ==================== Helper Methods ====================

    /**
     * Generic wrapper for Retrofit Call<JsonObject> → ApiResult<JSONObject>.
     * Parses response body into JSONObject for easy flag/message extraction.
     */
    private suspend fun wrapJsonCall(
        call: () -> Call<JsonObject>
    ): ApiResult<JSONObject> {
        return try {
            suspendCancellableCoroutine { cont ->
                val retrofitCall = call()
                cont.invokeOnCancellation { retrofitCall.cancel() }
                retrofitCall.enqueue(object : Callback<JsonObject> {
                    override fun onResponse(c: Call<JsonObject>, response: Response<JsonObject>) {
                        try {
                            if (response.isSuccessful && response.body() != null) {
                                val jObj = JSONObject(response.body().toString())
                                val flag = jObj.optInt("flag", -1)
                                if (flag == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    flag == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()
                                ) {
                                    cont.resume(ApiResult.SessionExpired(flag))
                                } else {
                                    cont.resume(ApiResult.Success(jObj))
                                }
                            } else {
                                cont.resume(ApiResult.Error("Request failed", response.code()))
                            }
                        } catch (e: Exception) {
                            cont.resume(ApiResult.Error(e.message ?: "Parse error", -1))
                        }
                    }

                    override fun onFailure(c: Call<JsonObject>, t: Throwable) {
                        cont.resume(ApiResult.Error(t.message ?: "Network error", -1))
                    }
                })
            }
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Unknown error", -1)
        }
    }

    private fun buildEmergencyParams(engagementId: String): HashMap<String, String> =
        HashMap<String, String>().apply {
            put(Constants.KEY_ACCESS_TOKEN, getAccessToken())
            put(Constants.KEY_ENGAGEMENT_ID, engagementId)
            put("product_type", PRODUCT_TYPE_RIDE)
            put("latitude", Preferences.get(context, Preferences.KEY_LATITUDE))
            put("longitude", Preferences.get(context, Preferences.KEY_LONGITUDE))
            put("client_id", CLIENT_ID)
        }.also { HomeUtil.addDefaultParams(it) }

    private fun buildFareParams(fare: String, engagementId: String): HashMap<String, String> =
        HashMap<String, String>().apply {
            put("client_id", CLIENT_ID)
            put("access_token", getAccessToken())
            put("operator_token", OPERATOR_TOKEN)
            put("login_type", LOGIN_TYPE_DEFAULT)
            put("latitude", Preferences.get(context, Preferences.KEY_LATITUDE))
            put("longitude", Preferences.get(context, Preferences.KEY_LONGITUDE))
            put("current_latitude", Preferences.get(context, Preferences.KEY_LATITUDE))
            put("current_longitude", Preferences.get(context, Preferences.KEY_LONGITUDE))
            put("fare", fare)
            put("engagement_id", engagementId)
        }.also { HomeUtil().putDefaultParams(it) }

    private fun getAccessToken(): String =
        Preferences.get(context, Preferences.ACCESS_TOKEN)
}

// ==================== Result Types ====================

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String, val flag: Int = -1) : ApiResult<Nothing>()
    data class SessionExpired(val flag: Int) : ApiResult<Nothing>()
    data object NetworkError : ApiResult<Nothing>()
}

data class ETAResponse(
    val rideTime: Int,
    val startLatitude: Double,
    val startLongitude: Double,
    val status: Int
)
