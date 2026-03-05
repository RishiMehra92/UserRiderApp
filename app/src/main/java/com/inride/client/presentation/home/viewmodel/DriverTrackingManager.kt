//package com.inride.client.presentation.home.helper
//
//import android.content.Context
//import android.util.Log
//import com.google.android.gms.maps.GoogleMap
//import com.google.android.gms.maps.model.LatLng
//import com.google.android.gms.maps.model.Marker
//import com.google.gson.Gson
//import com.inride.client.Models.driveNearby.AnimationCarUtils.carAnimator
//import com.inride.client.Models.driveNearby.MapUtils.getCarBitmap
//import com.inride.client.Models.regionfare.Driver
//import com.inride.client.Utils.MyApplication
//import com.inride.client.common.Preferences
//import com.inride.client.presentation.home.repository.RideRepository
//import com.inride.client.responseModel.driverLook.DriverLookUpModel
//import com.inride.client.retrofit.ApiResponseFlags
//import com.inride.client.retrofit.Constants
//import com.google.android.gms.maps.model.BitmapDescriptorFactory
//import com.google.android.gms.maps.model.MarkerOptions
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//import java.util.*
//
//class DriverTrackingManager(
//    private val context: Context,
//    private val rideRepository: RideRepository
//) {
//
//    interface DriverTrackingCallback {
//        fun onDriverLookUpSuccess(response: DriverLookUpModel)
//        fun onDriverLookUpError(flag: Int)
//        fun onDriverLookUpFailure(throwable: Throwable)
//        fun onSessionExpired()
//    }
//
//    var callback: DriverTrackingCallback? = null
//    var mDriverList: ArrayList<Driver?> = ArrayList()
//    var findDriverETATimer: Timer? = null
//    var findDriverETATimerTaskETA: TimerTask? = null
//    var checkDriveStatusTimer: Timer? = null
//    var checkDriveStatusTimerTaskETA: TimerTask? = null
//
//    fun findDriverETATimerStart(
//        sourceLat: Double, sourceLng: Double,
//        destLat: Double, destLng: Double,
//        rideDistance: String, rideTime: String,
//        isScheduleON: Boolean, scheduleDateTimeFormate: String,
//        appliedPromo: Int
//    ) {
//        val timerStr = Preferences.get(context, Preferences.KEY_CUSTOMER_LOCATION_TIMER)
//        val initialTimer = timerStr.toIntOrNull() ?: 10000
//        try {
//            findDriverETATimer = Timer()
//            findDriverETATimerTaskETA = object : TimerTask() {
//                override fun run() {
//                    try {
//                        callGetDriverLookUp(
//                            sourceLat, sourceLng, destLat, destLng,
//                            rideDistance, rideTime,
//                            isScheduleON, scheduleDateTimeFormate, appliedPromo
//                        )
//                    } catch (e: Exception) {
//                        e.printStackTrace()
//                    }
//                }
//            }
//            findDriverETATimer!!.scheduleAtFixedRate(findDriverETATimerTaskETA, initialTimer.toLong(), initialTimer.toLong())
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    fun cancelFindDriverETATime() {
//        try {
//            findDriverETATimerTaskETA?.cancel()
//            findDriverETATimerTaskETA = null
//            findDriverETATimer?.cancel()
//            findDriverETATimer?.purge()
//            findDriverETATimer = null
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    fun checkDriveStatusTimerStart(onCheckStatus: () -> Unit) {
//        val timerStr = Preferences.get(context, Preferences.KEY_CUSTOMER_LOCATION_TIMER)
//        val initialTimer = timerStr.toIntOrNull() ?: 10000
//        try {
//            checkDriveStatusTimer = Timer()
//            checkDriveStatusTimerTaskETA = object : TimerTask() {
//                override fun run() {
//                    try {
//                        onCheckStatus()
//                    } catch (e: Exception) {
//                        e.printStackTrace()
//                    }
//                }
//            }
//            checkDriveStatusTimer!!.scheduleAtFixedRate(checkDriveStatusTimerTaskETA, initialTimer.toLong(), initialTimer.toLong())
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    fun cancelDriveStatusETATime() {
//        try {
//            checkDriveStatusTimerTaskETA?.cancel()
//            checkDriveStatusTimerTaskETA = null
//            checkDriveStatusTimer?.cancel()
//            checkDriveStatusTimer?.purge()
//            checkDriveStatusTimer = null
//        } catch (e: Exception) {
//            e.printStackTrace()
//        }
//    }
//
//    private fun callGetDriverLookUp(
//        sourceLat: Double, sourceLng: Double,
//        destLat: Double, destLng: Double,
//        rideDistance: String, rideTime: String,
//        isScheduleON: Boolean, scheduleDateTimeFormate: String,
//        appliedPromo: Int
//    ) {
//        if (!MyApplication.getInstance().isOnline()) return
//        try {
//            val call = rideRepository.getDriverLookUp(
//                context, sourceLat, sourceLng, destLat, destLng,
//                rideDistance, rideTime,
//                isScheduleON, scheduleDateTimeFormate, appliedPromo
//            )
//            call.enqueue(object : Callback<DriverLookUpModel?> {
//                override fun onResponse(call: Call<DriverLookUpModel?>, response: Response<DriverLookUpModel?>) {
//                    try {
//                        val body = response.body() ?: return
//                        Log.i("DriverTracking-Response", Gson().toJson(body))
//                        when {
//                            body.flag == 200 -> callback?.onDriverLookUpSuccess(body)
//                            body.flag == ApiResponseFlags.SESSIONEXPIRED401.ordinal ||
//                                body.flag == ApiResponseFlags.SESSION_EXPIRED101.ordinal ->
//                                callback?.onSessionExpired()
//                            body.flag == ApiResponseFlags.AUTH_LOGIN_FAILURE.ordinal ->
//                                callback?.onDriverLookUpError(body.flag)
//                        }
//                    } catch (e: Exception) {
//                        e.printStackTrace()
//                    }
//                }
//
//                override fun onFailure(call: Call<DriverLookUpModel?>, t: Throwable) {
//                    Constants.BASE_URL = Preferences.get(context, Preferences.REMOTE_BASE_URL)
//                    t.printStackTrace()
//                    callback?.onDriverLookUpFailure(t)
//                }
//            })
//        } catch (e: Exception) {
//            Constants.BASE_URL = Preferences.get(context, Preferences.REMOTE_BASE_URL)
//            e.printStackTrace()
//        }
//    }
//
//    fun updateBusLocation(type: String, pastLatLng: LatLng, newLatLng: LatLng, marker: Marker?) {
//        marker ?: return
//        val toRotation = com.google.maps.android.SphericalUtil.computeHeading(pastLatLng, newLatLng).toFloat()
//        carAnimator(marker, marker.position, newLatLng, toRotation, context)
//    }
//
//    fun addCarMarkerAndGet(mMap: GoogleMap?, latLng: LatLng): Marker? {
//        mMap ?: return null
//        val options = MarkerOptions()
//            .position(latLng)
//            .flat(true)
//            .icon(BitmapDescriptorFactory.fromBitmap(getCarBitmap(context)))
//        return mMap.addMarker(options)
//    }
//}