package com.inride.client.presentation.ridehistory

import android.util.Log
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.inride.client.core.util.DateOperations
import com.inride.client.core.util.changeDateFormat

/**
 * Created by SHUBHAM JAIN on 17/10/23.
 */
data class UpcomingRide(@Expose @SerializedName("pickup_id") var engagementId: String?,
                        @Expose @SerializedName("pickup_location_address") var pickUpAddress: String?,
                        @Expose @SerializedName("drop_location_address") var destinationAddress: String?,
                        @Expose @SerializedName("vehicle_name") var vehicleName: String?,
                        @Expose @SerializedName("scheduled_icon") var scheduledIcon: String?,
                        @Expose @SerializedName("pickup_time") val pickUpTime: String?,
                        @Expose @SerializedName("modifiable") val isModifiable: Int,
                        @Expose @SerializedName("fare") val fare: Int,
                        @Expose @SerializedName("latitude") val latitude: Double,
                        @Expose @SerializedName("longitude") val longitude: Double,
                        @Expose @SerializedName("op_drop_latitude") val op_drop_latitude: Double,
                        @Expose @SerializedName("op_drop_longitude") val op_drop_longitude: Double,
                        @Expose @SerializedName("driver_name") val driver_name: String?,
                        @Expose @SerializedName("vehicle_no") val vehicle_no: String?,
                        @Expose @SerializedName("color_text") val color_text: String?,
                        @Expose @SerializedName("phone_no") val phone_no: String?,
                        @Expose @SerializedName("status_text") val status_text: String?,
                        @Expose @SerializedName("brand_text") val brand_text: String?,
                        @Expose @SerializedName("model_text") val model_text: String?,
                        @Expose @SerializedName("driver_image") val driver_image: String?,
                        @Expose @SerializedName("status") val status: Int = 3) {

       fun getRideStatus(): String {
              return when (status) {
                     0 -> "Ride Scheduled"
                     1 -> "In Progress"
                     2 -> "Processed"
                     else -> "Cancelled"
              }
       }



       fun isEditable():Boolean{
           return  isModifiable==1
       }
}


class UpcomingRideResponse(@Expose @SerializedName("data") var list: MutableList<UpcomingRide>?)
       : FeedCommonResponse()



