package com.inride.client.domain.models.verifyOTP

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class PopupData(
    @SerializedName("popup_url") @Expose var popupUrl: String? = null,
    @SerializedName("goto_url") @Expose var gotoUrl: String? = null
)
