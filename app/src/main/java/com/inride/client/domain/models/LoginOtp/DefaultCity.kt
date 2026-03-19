package com.inride.client.domain.models.LoginOtp

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class DefaultCity(
    @SerializedName("google_place_id")
    @Expose
    var googlePlaceId: String? = null,

    @SerializedName("latitude")
    @Expose
    var latitude: String? = null,

    @SerializedName("longitude")
    @Expose
    var longitude: String? = null,

    @SerializedName("name")
    @Expose
    var name: String? = null,

    @SerializedName("description")
    @Expose
    var description: String? = null,

    @SerializedName("ANDROID_icon")
    @Expose
    var ANDROID_icon: String? = null
)
