package com.inride.client.domain.models.verifyOTP

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class VerifyOTPResponse(
    @SerializedName("flag") @Expose var flag: Int? = null,
    @SerializedName("message") @Expose var message: String? = null,
    @SerializedName("encryptData") @Expose var encryptedData: String? = null,
    @SerializedName("data") @Expose var data: Datum? = null
)
