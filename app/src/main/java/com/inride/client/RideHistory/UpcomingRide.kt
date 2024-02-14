package com.inride.client.RideHistory

import android.util.Log
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.inride.client.Utils.DateOperations
import com.inride.client.Utils.changeDateFormat

/**
 * Created by Parminder Saini on 17/10/18.
 */
data class UpcomingRide(@Expose @SerializedName("pickup_id") var engagementId:String,
                        @Expose @SerializedName("pickup_location_address")  var pickUpAddress:String,
                        @Expose @SerializedName("drop_location_address")  var destinationAddress:String,
                        @Expose @SerializedName("vehicle_name")  var vehicleName: String,
                        @Expose @SerializedName("scheduled_icon")  var scheduledIcon: String,
                        @Expose @SerializedName("pickup_time")  val pickUpTime:String?,
                        @Expose @SerializedName("modifiable")  val isModifiable:Int,
                        @Expose @SerializedName("fare")  val fare:Int,
                        @Expose @SerializedName("latitude")  val latitude:Double,
                        @Expose @SerializedName("longitude")  val longitude:Double,
                        @Expose @SerializedName("op_drop_latitude")  val op_drop_latitude:Double,
                        @Expose @SerializedName("op_drop_longitude")  val op_drop_longitude:Double,
                        @Expose @SerializedName("status")  val status:Int=3){

       fun getRideStatus(): String {
              return when (status) {
                     0 -> "Ride Scheduled"
                     1 -> "In Progress"
                     2 -> "Processed"
                     else -> "Cancelled"
              }
       }

       fun getDisplayTime():String{
            return  pickUpTime?.run {
                Log.i("conversionOfDateTime", "original : $this")
                Log.i("conversionOfDateTime","getDisplayTime : "+DateOperations.utcToLocalWithTZFallback(this))
                Log.i("conversionOfDateTime","getDisplayTimenew : "+DateOperations.convertDateViaFormatTZ(this))
//                DateOperations.convertDateViaFormatToLocal(DateOperations.utcToLocalWithTZFallback(this))
                Log.e("conversionOfDateTime","date_"+DateOperations.convertDateInDesiredFormat("yyyy-MM-dd HH:mm:ss","dd-MM-yyyy HH:mm:ss"
                    ,DateOperations.convertTimeDateToAmPmDateTime(DateOperations.utcToLocalWithTZFallback(this))))

                Log.e("conversionOfDateTime","date_2nd "+DateOperations.convertTimeDateToAmPmDateTime(DateOperations.utcToLocalWithTZFallback(this).changeDateFormat("yyyy-MM-dd HH:mm:ss","dd-MM-yyyy HH:mm:ss")))

//                DateOperations.convertTimeDateToAmPmDateTime(DateOperations.utcToLocalWithTZFallback(this))
                DateOperations.convertTimeDateToAmPmDateTime(DateOperations.utcToLocalWithTZFallback(this).changeDateFormat("yyyy-MM-dd HH:mm:ss","dd-MM-yyyy HH:mm:ss"))
              }?:""
       }

       fun isEditable():Boolean{
           return  isModifiable==1
       }
}


class UpcomingRideResponse(@Expose @SerializedName("data") var list: MutableList<UpcomingRide>)
       : FeedCommonResponse()



