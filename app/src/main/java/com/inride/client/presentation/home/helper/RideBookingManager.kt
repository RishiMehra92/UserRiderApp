package com.inride.client.presentation.home.helper

import android.content.Context
import android.util.Log
import android.view.View
import android.widget.RelativeLayout
import android.widget.TextView
import com.facebook.shimmer.ShimmerFrameLayout
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.inride.client.Models.regionfare.Driver
import com.inride.client.Models.regionfare.Region
import com.inride.client.Models.regionfare.RegionFareModel
import com.inride.client.Utils.MyApplication
import com.inride.client.common.Preferences
import com.inride.client.presentation.home.repository.RideRepository
import com.inride.client.retrofit.ApiResponseFlags
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * Manages ride booking flow: region fare API calls and response handling.
 * UI updates are delegated back to the Activity via callbacks.
 */
class RideBookingManager(
    private val context: Context,
    private val rideRepository: RideRepository
) {

    interface RideBookingCallback {
        fun onRegionFareSuccess(response: RegionFareModel)
        fun onRegionFareError(flag: Int, message: String?)
        fun onRegionFareFailure(throwable: Throwable)
        fun onStartBidSuccess(response: JsonObject)
        fun onStartBidError(flag: Int, message: String?)
        fun onStartBidFailure(throwable: Throwable)
        fun onSessionExpired()
    }

    var callback: RideBookingCallback? = null

    fun callApiGetRegionFare(
        sourceLat: Double, sourceLng: Double,
        destLat: Double, destLng: Double,
        isScheduleON: Boolean, scheduleDateTimeFormate: String,
        appliedPromo: Int
    ) {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val call = rideRepository.getRegionFare(
                context, sourceLat, sourceLng, destLat, destLng,
                "0", "0", "SEARCH",
                isScheduleON, scheduleDateTimeFormate, appliedPromo
            )
            call.enqueue(object : Callback<RegionFareModel?> {
                override fun onResponse(call: Call<RegionFareModel?>, response: Response<RegionFareModel?>) {
                    try {
                        val body = response.body() ?: return
                        Log.i("RideBooking-Response", Gson().toJson(body))
                        when {
                            body.flag == 200 -> callback?.onRegionFareSuccess(body)
                            body.flag == ApiResponseFlags.SESSIONEXPIRED401.ordinal ||
                                body.flag == ApiResponseFlags.SESSION_EXPIRED101.ordinal ->
                                callback?.onSessionExpired()
                            body.flag == 204 || body.flag == 205 || body.flag == 206 ->
                                callback?.onRegionFareError(body.flag, body.message)
                            body.flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.ordinal ->
                                callback?.onRegionFareError(body.flag, "Auth failure")
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<RegionFareModel?>, t: Throwable) {
                    t.printStackTrace()
                    callback?.onRegionFareFailure(t)
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun callApiStartBid(
        region: Region,
        enteredAmount: Double?,
        sourceLat: Double, sourceLng: Double,
        destLat: Double, destLng: Double,
        appliedPromo: Int,
        paymentPreference: String?
    ) {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val call = rideRepository.startBid(
                context, region, enteredAmount,
                sourceLat, sourceLng, destLat, destLng,
                appliedPromo, paymentPreference
            )
            call.enqueue(object : Callback<JsonObject?> {
                override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                    try {
                        val body = response.body() ?: return
                        callback?.onStartBidSuccess(body)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                    t.printStackTrace()
                    callback?.onStartBidFailure(t)
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun callApiStartBidHourly(
        region: Region,
        sourceLat: Double, sourceLng: Double,
        destLat: Double, destLng: Double,
        paymentPreference: String?
    ) {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val call = rideRepository.startBidHourly(
                context, region,
                sourceLat, sourceLng, destLat, destLng,
                paymentPreference
            )
            call.enqueue(object : Callback<JsonObject?> {
                override fun onResponse(call: Call<JsonObject?>, response: Response<JsonObject?>) {
                    try {
                        val body = response.body() ?: return
                        callback?.onStartBidSuccess(body)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<JsonObject?>, t: Throwable) {
                    t.printStackTrace()
                    callback?.onStartBidFailure(t)
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}