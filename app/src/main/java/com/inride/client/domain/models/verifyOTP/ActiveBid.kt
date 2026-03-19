package com.inride.client.domain.models.verifyOTP

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class ActiveBid(
    @SerializedName("request_id") @Expose var requestId: Int? = null,
    @SerializedName("driver_id") @Expose var driverId: Int? = null,
    @SerializedName("customer_id") @Expose var customerId: Int? = null,
    @SerializedName("session_id") @Expose var sessionId: Int? = null,
    @SerializedName("created_on") @Expose var createdOn: String? = null,
    @SerializedName("notification_log") @Expose var notificationLog: String? = null,
    @SerializedName("session_started") @Expose var sessionStarted: Int? = null
)
