package com.inride.client.domain.models.regionfare

import com.google.android.gms.maps.model.Marker
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Driver(
    @SerializedName("driver_id") @Expose var driverId: Int? = null,
    @SerializedName("latitude") @Expose var latitude: Double? = null,
    @SerializedName("longitude") @Expose var longitude: Double? = null,
    @SerializedName("vehicle_type") @Expose var vehicleType: Int? = null,
    @SerializedName("bearing") @Expose var bearing: Double? = null,
    @SerializedName("history_icon") @Expose var historyIcon: String? = null,
    @SerializedName("distance") @Expose var distance: Double? = null,
    @SerializedName("region_id") @Expose var region_id: Int? = null,
    var isDriverAvailable: Boolean = true,
    var marker: Marker? = null
)
