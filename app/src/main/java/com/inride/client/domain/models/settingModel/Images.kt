package com.inride.client.domain.models.settingModel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Images(
    @SerializedName("tab_normal") @Expose var tabNormal: String? = null,
    @SerializedName("tab_highlighted") @Expose var tabHighlighted: String? = null,
    @SerializedName("ride_now_normal") @Expose var rideNowNormal: String? = null,
    @SerializedName("ride_now_highlighted") @Expose var rideNowHighlighted: String? = null,
    @SerializedName("driver_icon") @Expose var driverIcon: String? = null,
    @SerializedName("car_icon_4x") @Expose var carIcon4x: String? = null,
    @SerializedName("car_icon_6x") @Expose var carIcon6x: String? = null,
    @SerializedName("car_icon_8x") @Expose var carIcon8x: String? = null,
    @SerializedName("car_icon_10x") @Expose var carIcon10x: String? = null,
    @SerializedName("car_icon_12x") @Expose var carIcon12x: String? = null,
    @SerializedName("car_icon_14x") @Expose var carIcon14x: String? = null,
    @SerializedName("car_icon_16x") @Expose var carIcon16x: String? = null,
    @SerializedName("car_icon_18x") @Expose var carIcon18x: String? = null
)
