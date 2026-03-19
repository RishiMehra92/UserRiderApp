package com.inride.client.domain.models.LoginOtp

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Popup(
    @SerializedName("title") @Expose var title: String? = null,
    @SerializedName("text") @Expose var text: String? = null,
    @SerializedName("is_force") @Expose var isForce: Int? = null,
    @SerializedName("cur_version") @Expose var curVersion: Int? = null
)
