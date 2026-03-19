package com.inride.client.domain.models.hometab

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class List(
    @SerializedName("address_name") @Expose var addressName: String? = null,
    @SerializedName("latitude") @Expose var latitude: Double? = 0.0,
    @SerializedName("longitude") @Expose var longitude: Double? = null,
    @SerializedName("address_des") @Expose var addressDes: String? = null,
    @SerializedName("bg_color") @Expose var bg_color: Int = 0,
    var distanceBetween: String? = null,
    var distanceBetweenInFlaot: Float = 0.0f,
    var addressID: Int = 0,
    var isFavorite: Boolean = false
)
