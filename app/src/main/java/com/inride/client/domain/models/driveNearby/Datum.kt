package com.inride.client.domain.models.driveNearby

import android.graphics.Bitmap
import com.google.android.gms.maps.model.Marker
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Datum(
    @SerializedName("driver_id") @Expose var driverId: Int? = null,
    @SerializedName("latitude") @Expose var latitude: Double? = null,
    @SerializedName("longitude") @Expose var longitude: Double? = null,
    @SerializedName("vehicle_type") @Expose var vehicleType: Int? = null,
    @SerializedName("region_id") @Expose var region_id: Int? = null,
    @SerializedName("bearing") @Expose var bearing: Double? = null,
    @SerializedName("distance") @Expose var distance: Double? = null,
    @SerializedName("history_icon") @Expose var history_icon: String? = null,
    var markerBitmap: Bitmap? = null,
    var marker: Marker? = null
)
