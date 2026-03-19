package com.inride.client.domain.models.RideResponse

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class DriverInfo(
    @SerializedName("id") @Expose var id: Int? = null,
    @SerializedName("name") @Expose var name: String? = null,
    @SerializedName("user_image") @Expose var userImage: String? = null,
    @SerializedName("phone_no") @Expose var phoneNo: String? = null,
    @SerializedName("driver_car_no") @Expose var driverCarNo: String? = null,
    @SerializedName("rating") @Expose var rating: Double? = null,
    @SerializedName("driver_car_image") @Expose var driverCarImage: String? = null
)
