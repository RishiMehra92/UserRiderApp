package com.inride.client.presentation.schedule

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Data(
    @SerializedName("pickup_id") @Expose var pickupId: Int? = null,
    @SerializedName("latitude") @Expose var latitude: Double? = null,
    @SerializedName("longitude") @Expose var longitude: Double? = null,
    @SerializedName("op_drop_latitude") @Expose var opDropLatitude: Double? = null,
    @SerializedName("op_drop_longitude") @Expose var opDropLongitude: Double? = null,
    @SerializedName("preferred_payment_mode") @Expose var preferredPaymentMode: Int? = null,
    @SerializedName("pickup_location_address") @Expose var pickupLocationAddress: String? = null,
    @SerializedName("drop_location_address") @Expose var dropLocationAddress: String? = null,
    @SerializedName("pickup_time") @Expose var pickupTime: String? = null,
    @SerializedName("status") @Expose var status: Int? = null,
    @SerializedName("modifiable") @Expose var modifiable: Int? = null,
    @SerializedName("vehicle_name") @Expose var vehicleName: String? = null,
    @SerializedName("ride_type") @Expose var rideType: Int? = null,
    @SerializedName("scheduled_icon") @Expose var scheduledIcon: String? = null
)
