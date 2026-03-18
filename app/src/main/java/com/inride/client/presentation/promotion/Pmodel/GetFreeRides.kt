package com.inride.client.presentation.promotion.Pmodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class GetFreeRides(
    @SerializedName("title")
    @Expose
    var title: String? = null,

    @SerializedName("description")
    @Expose
    var description: String? = null,

    @SerializedName("bg_image")
    @Expose
    var bgImage: String? = null,

    @SerializedName("bg_color")
    @Expose
    var bgColor: String? = null,

    @SerializedName("font_color")
    @Expose
    var fontColor: String? = null,

    @SerializedName("referral_code")
    @Expose
    var referralCode: String? = null
)
