package com.inride.client.domain.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.math.BigInteger

data class RequestRideModel(
    @SerializedName("flag")
    @Expose
    var flag: Int? = null,

    @SerializedName("error")
    @Expose
    var error: String? = null,

    @SerializedName("log")
    @Expose
    var log: String? = null,

    @SerializedName("message")
    @Expose
    var message: String? = null,

    @SerializedName("order_id")
    @Expose
    var orderId: Int? = null,

    @SerializedName("session_id")
    @Expose
    var sessionId: BigInteger? = null,

    @SerializedName("latitude")
    @Expose
    var latitude: Double? = null,

    @SerializedName("longitude")
    @Expose
    var longitude: Double? = null,

    @SerializedName("drop_location_address")
    @Expose
    var dropLocationAddress: String? = null,

    @SerializedName("start_time")
    @Expose
    var startTime: String? = null,

    @SerializedName("reverse_bid")
    @Expose
    var reverseBid: Int? = null,

    @SerializedName("reverse_bid_time_interval")
    @Expose
    var reverseBidTimeInterval: Int? = null,

    @SerializedName("gps_lock_status")
    @Expose
    var gpsLockStatus: Int? = null,

    @SerializedName("tip_amount")
    @Expose
    var tipAmount: Int? = null
)
