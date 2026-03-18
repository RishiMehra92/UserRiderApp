package com.inride.client.domain.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class Address {
    @SerializedName("addr")
    @Expose
    var addr: String? = null

    @SerializedName("type")
    @Expose
    var type: String? = null

    @SerializedName("instr")
    @Expose
    var instr: Any? = null

    @SerializedName("lat")
    @Expose
    var lat: Double? = null

    @SerializedName("lng")
    @Expose
    var lng: Double? = null

    @SerializedName("google_place_id")
    @Expose
    var googlePlaceId: String? = null

    @SerializedName("freq")
    @Expose
    var freq: Int? = null

    @SerializedName("id")
    @Expose
    var id: Int? = null

    @SerializedName("is_confirmed")
    @Expose
    var isConfirmed: Int? = null
}