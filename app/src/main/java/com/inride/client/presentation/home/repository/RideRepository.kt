package com.inride.client.presentation.home.repository

import android.content.Context
import android.util.Log
import com.inride.client.HomeUtil
import com.inride.client.Models.regionfare.RegionFareModel
import com.inride.client.NewSchedule.ScheduleNewModel
import com.inride.client.common.Preferences
import com.inride.client.responseModel.driverLook.DriverLookUpModel
import com.inride.client.retrofit.ApiClient
import com.inride.client.retrofit.ApiInterface
import com.google.gson.JsonObject
import org.json.JSONObject
import retrofit2.Call
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RideRepository @Inject constructor() {

    private val apiInterface: ApiInterface by lazy {
        ApiClient.getClient().create(ApiInterface::class.java)
    }

    fun getRegionFare(
        context: Context,
        sourceLat: Double, sourceLng: Double,
        destLat: Double, destLng: Double,
        rideDistance: String, rideTime: String,
        requestType: String,
        isScheduleON: Boolean, scheduleDateTimeFormate: String,
        appliedPromo: Int
    ): Call<RegionFareModel> {
        val params = HashMap<String, String>().apply {
            put("client_id", "EEBUOvQq7RRJBxJm")
            put("operator_token", "249469694e7e17f335cf23e203dd64ba")
            put("ride_distance", rideDistance)
            put("access_token", Preferences.get(context, Preferences.ACCESS_TOKEN))
            put("drop_location_address", Preferences.get(context, Preferences.KEY_DESTINATION_NAME) + "")
            put("latitude", sourceLat.toString())
            put("op_drop_latitude", destLat.toString())
            put("pickup_location_address", Preferences.get(context, Preferences.KEY_SOURCE_NAME))
            put("op_drop_longitude", destLng.toString())
            put("longitude", sourceLng.toString())
            put("ride_time", rideTime)
            put("requestType", requestType)
            if (isScheduleON) {
                put("start_date", scheduleDateTimeFormate)
                put("promo_to_apply", "-1")
                put("promo_applied", "0")
            } else {
                if (appliedPromo != 0) {
                    put("promo_to_apply", appliedPromo.toString())
                    put("promo_applied", "1")
                } else {
                    put("promo_to_apply", "-1")
                    put("promo_applied", "0")
                }
            }
        }
        HomeUtil().putDefaultParams(params)
        Log.i("RideRepo-RegionFare", "${JSONObject(params as Map<Any, Any>)}")
        return apiInterface.getRegionFare(params)
    }

    fun getDriverLookUp(
        context: Context,
        sourceLat: Double, sourceLng: Double,
        destLat: Double, destLng: Double,
        rideDistance: String, rideTime: String,
        isScheduleON: Boolean, scheduleDateTimeFormate: String,
        appliedPromo: Int
    ): Call<DriverLookUpModel> {
        val params = HashMap<String, String>().apply {
            put("client_id", "EEBUOvQq7RRJBxJm")
            put("access_token", Preferences.get(context, Preferences.ACCESS_TOKEN))
            put("operator_token", "249469694e7e17f335cf23e203dd64ba")
            put("drop_location_address", Preferences.get(context, Preferences.KEY_DESTINATION_NAME) + "")
            put("ride_distance", rideDistance)
            put("latitude", sourceLat.toString())
            put("op_drop_latitude", destLat.toString())
            put("pickup_location_address", Preferences.get(context, Preferences.KEY_SOURCE_NAME))
            put("ride_time", rideTime)
            put("requestType", "LOOP")
            put("op_drop_longitude", destLng.toString())
            put("longitude", sourceLng.toString())
            if (isScheduleON) {
                put("start_date", scheduleDateTimeFormate)
                put("promo_to_apply", "-1")
                put("promo_applied", "0")
            } else {
                if (appliedPromo != 0) {
                    put("promo_to_apply", appliedPromo.toString())
                    put("promo_applied", "1")
                } else {
                    put("promo_to_apply", "-1")
                    put("promo_applied", "0")
                }
            }
        }
        HomeUtil().putDefaultParams(params)
        Log.i("RideRepo-DriverLookUp", "${JSONObject(params as Map<Any, Any>)}")
        return apiInterface.getDriverLookUp(params)
    }

    fun startBid(
        context: Context,
        region: com.inride.client.Models.regionfare.Region,
        enteredAmount: Double?,
        sourceLat: Double, sourceLng: Double,
        destLat: Double, destLng: Double,
        appliedPromo: Int,
        paymentPreference: String?
    ): Call<JsonObject> {
        val params = HashMap<String, String>().apply {
            put("client_id", "EEBUOvQq7RRJBxJm")
            put("access_token", Preferences.get(context, Preferences.ACCESS_TOKEN))
            put("operator_token", "249469694e7e17f335cf23e203dd64ba")
            put("drop_location_address", Preferences.get(context, Preferences.KEY_DESTINATION_NAME) + "")
            put("ride_distance", region.rideDistance.toString())
            put("latitude", sourceLat.toString())
            put("op_drop_latitude", destLat.toString())
            put("pickup_location_address", Preferences.get(context, Preferences.KEY_SOURCE_NAME) + "")
            val shortPickup = Preferences.get(context, Preferences.KEY_SOURCE_NAME_SHORT)
            if (shortPickup.equals("", ignoreCase = true)) {
                put("short_picup_address", Preferences.get(context, Preferences.KEY_SOURCE_NAME) + "")
            } else {
                put("short_picup_address", shortPickup + "")
            }
            val shortDrop = Preferences.get(context, Preferences.KEY_DESTINATION_NAME_SHORT)
            if (shortDrop.equals("", ignoreCase = true)) {
                put("short_drop_address", Preferences.get(context, Preferences.KEY_DESTINATION_NAME) + "")
            } else {
                put("short_drop_address", shortDrop + "")
            }
            if (appliedPromo != 0) {
                put("promo_to_apply", appliedPromo.toString())
                put("promo_applied", "1")
            } else {
                put("promo_to_apply", "-1")
                put("promo_applied", "0")
            }
            put("ride_time", "20")
            put("op_drop_longitude", destLng.toString())
            put("longitude", sourceLng.toString())
            put("region_id", region.regionId.toString())
            put("customer_vat", region.vehicleTax.toString())
            put("fare", enteredAmount.toString())
            put("customer_base_fare", region.fare.toString())
            put("current_latitude", Preferences.get(context, Preferences.KEY_LATITUDE))
            put("current_longitude", Preferences.get(context, Preferences.KEY_LONGITUDE))
            put("payment_preference", paymentPreference ?: "1")
        }
        HomeUtil().putDefaultParams(params)
        Log.i("RideRepo-StartBid", "${JSONObject(params as Map<Any, Any>)}")
        return apiInterface.startBid(params)
    }

    fun startBidHourly(
        context: Context,
        region: com.inride.client.Models.regionfare.Region,
        sourceLat: Double, sourceLng: Double,
        destLat: Double, destLng: Double,
        paymentPreference: String?
    ): Call<JsonObject> {
        val params = HashMap<String, String>().apply {
            put("client_id", "EEBUOvQq7RRJBxJm")
            put("access_token", Preferences.get(context, Preferences.ACCESS_TOKEN))
            put("operator_token", "249469694e7e17f335cf23e203dd64ba")
            put("drop_location_address", Preferences.get(context, Preferences.KEY_DESTINATION_NAME) + "")
            put("ride_distance", region.rideDistance.toString())
            put("latitude", sourceLat.toString())
            put("op_drop_latitude", destLat.toString())
            put("pickup_location_address", Preferences.get(context, Preferences.KEY_SOURCE_NAME) + "")
            val shortPickup = Preferences.get(context, Preferences.KEY_SOURCE_NAME_SHORT)
            if (shortPickup.equals("", ignoreCase = true)) {
                put("short_picup_address", Preferences.get(context, Preferences.KEY_SOURCE_NAME) + "")
            } else {
                put("short_picup_address", shortPickup + "")
            }
            val shortDrop = Preferences.get(context, Preferences.KEY_DESTINATION_NAME_SHORT)
            if (shortDrop.equals("", ignoreCase = true)) {
                put("short_drop_address", Preferences.get(context, Preferences.KEY_DESTINATION_NAME) + "")
            } else {
                put("short_drop_address", shortDrop + "")
            }
            put("ride_time", "20")
            put("op_drop_longitude", destLng.toString())
            put("longitude", sourceLng.toString())
            put("region_id", region.regionId.toString())
            put("fare", region.fare.toString())
            put("current_latitude", Preferences.get(context, Preferences.KEY_LATITUDE))
            put("current_longitude", Preferences.get(context, Preferences.KEY_LONGITUDE))
            put("payment_preference", paymentPreference ?: "1")
        }
        HomeUtil().putDefaultParams(params)
        Log.i("RideRepo-StartBidHourly", "${JSONObject(params as Map<Any, Any>)}")
        return apiInterface.startBid(params)
    }

    fun scheduleNewRide(
        context: Context,
        sourceLat: Double, sourceLng: Double,
        destLat: Double, destLng: Double,
        utcScheduleDateTime: String,
        regionId: Int, rideDistance: Double, vehicleType: Int, fare: Double
    ): Call<ScheduleNewModel> {
        val params = HashMap<String, String>().apply {
            put("client_id", "EEBUOvQq7RRJBxJm")
            put("access_token", Preferences.get(context, Preferences.ACCESS_TOKEN))
            put("operator_token", "249469694e7e17f335cf23e203dd64ba")
            put("drop_location_address", Preferences.get(context, Preferences.KEY_DESTINATION_NAME) + "")
            put("latitude", sourceLat.toString())
            put("op_drop_latitude", destLat.toString())
            put("pickup_location_address", Preferences.get(context, Preferences.KEY_SOURCE_NAME))
            put("promo_to_apply", "-1")
            put("pickup_time", utcScheduleDateTime)
            put("op_drop_longitude", destLng.toString())
            put("longitude", sourceLng.toString())
            put("region_id", regionId.toString())
            put("preferred_payment_mode", "1")
            put("ride_distance", rideDistance.toString())
            put("vehicle_type", vehicleType.toString())
            put("fare", fare.toString())
        }
        HomeUtil().putDefaultParams(params)
        Log.i("RideRepo-Schedule", "${JSONObject(params as Map<Any, Any>)}")
        return apiInterface.scheduleNewRide(params)
    }

    fun isInRide(context: Context, currentLat: Double, currentLng: Double): Call<com.inride.client.Models.isInRide.IsInRideModel> {
        val params = HashMap<String, String>().apply {
            put("client_id", "EEBUOvQq7RRJBxJm")
            put("access_token", Preferences.get(context, Preferences.ACCESS_TOKEN))
            put("operator_token", "249469694e7e17f335cf23e203dd64ba")
            put("latitude", currentLat.toString())
            put("longitude", currentLng.toString())
        }
        HomeUtil().putDefaultParams(params)
        Log.i("RideRepo-IsInRide", "${JSONObject(params as Map<Any, Any>)}")
        return apiInterface.isInRide(params)
    }

    fun getUserCurrentStatus(context: Context): Call<com.inride.client.Models.RideResponse.RideStatusResponse> {
        val params = HashMap<String, String>().apply {
            put("access_token", Preferences.get(context, Preferences.ACCESS_TOKEN))
            put("device_name", com.inride.client.Utils.MyApplication.getInstance().deviceName())
            put("os_version", com.inride.client.Utils.MyApplication.getInstance().osVersion())
            put("country", com.inride.client.Utils.MyApplication.getInstance().country())
            put("latitude", Preferences.get(context, Preferences.KEY_LATITUDE))
            put("longitude", Preferences.get(context, Preferences.KEY_LONGITUDE))
            put("login_type", "0")
        }
        HomeUtil().putDefaultParams(params)
        Log.i("RideRepo-CurrentStatus", "${JSONObject(params as Map<Any, Any>)}")
        return apiInterface.getUserCurrentStatus(params)
    }
}