package com.inride.client.presentation.home.helper

import android.app.Dialog
import android.content.Context
import android.util.Log
import android.view.View
import android.widget.TextView
import com.google.gson.Gson
import com.inride.client.NewSchedule.ScheduleNewModel
import com.inride.client.Utils.MyApplication
import com.inride.client.adapters.VehiclesRegionAdapter
import com.inride.client.common.Preferences
import com.inride.client.presentation.home.repository.RideRepository
import com.inride.client.retrofit.ApiResponseFlags
import com.inride.client.retrofit.Constants
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ScheduleManager(
    private val context: Context,
    private val rideRepository: RideRepository
) {

    interface ScheduleCallback {
        fun onScheduleSuccess(response: Response<ScheduleNewModel?>)
        fun onScheduleError(flag: Int, message: String?)
        fun onScheduleFailure(throwable: Throwable)
        fun onSessionExpired()
    }

    var callback: ScheduleCallback? = null
    var scheduleDateTime: String = ""
    var scheduleDateTimeFormate: String = ""

    fun callScheduleRideApi(
        vehiclesRegionAdapter: VehiclesRegionAdapter,
        sourceLat: Double, sourceLng: Double,
        destLat: Double, destLng: Double,
        utcScheduleDateTime: String
    ) {
        if (!MyApplication.getInstance().isOnline()) return
        try {
            val selectedRegion = vehiclesRegionAdapter.selectedRegion
            val call = selectedRegion.fare?.toDouble()?.let {
                rideRepository.scheduleNewRide(
                    context, sourceLat, sourceLng, destLat, destLng,
                    utcScheduleDateTime,
                    selectedRegion.regionId, selectedRegion.rideDistance,
                    selectedRegion.vehicleType, it
                )
            }
            call?.enqueue(object : Callback<ScheduleNewModel?> {
                override fun onResponse(call: Call<ScheduleNewModel?>, response: Response<ScheduleNewModel?>) {
                    Log.i("Schedule-Response", Gson().toJson(response.body()))
                    try {
                        val body = response.body() ?: return
                        when {
                            body.flag == 143 -> callback?.onScheduleSuccess(response)
                            body.flag == 103 -> callback?.onScheduleError(body.flag, body.error)
                            body.flag == ApiResponseFlags.SESSIONEXPIRED401.ordinal ||
                                    body.flag == ApiResponseFlags.SESSION_EXPIRED101.ordinal ->
                                callback?.onSessionExpired()

                            body.flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.ordinal ->
                                callback?.onScheduleError(body.flag, "Auth failure")

                            else -> callback?.onScheduleError(body.flag, "Unknown error")
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<ScheduleNewModel?>, t: Throwable) {
                    t.printStackTrace()
                    callback?.onScheduleFailure(t)
                }
            })
        } catch (e: Exception) {
            Constants.BASE_URL = Preferences.get(context, Preferences.REMOTE_BASE_URL)
            e.printStackTrace()
        }
    }
}