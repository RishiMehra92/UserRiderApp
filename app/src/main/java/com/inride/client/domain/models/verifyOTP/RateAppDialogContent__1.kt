package com.inride.client.domain.models.verifyOTP

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class RateAppDialogContent__1(
    @SerializedName("title") @Expose var title: String? = null,
    @SerializedName("text") @Expose var text: String? = null,
    @SerializedName("confirm_button_text") @Expose var confirmButtonText: String? = null,
    @SerializedName("cancel_button_text") @Expose var cancelButtonText: String? = null,
    @SerializedName("url") @Expose var url: String? = null,
    @SerializedName("never_button_text") @Expose var neverButtonText: String? = null
)
