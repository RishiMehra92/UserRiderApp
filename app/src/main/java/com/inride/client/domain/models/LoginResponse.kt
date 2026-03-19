package com.inride.client.domain.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class LoginResponse(
    @SerializedName("flag")
    @Expose
    var flag: Int? = null,

    @SerializedName("message")
    @Expose
    var message: String? = null,

    @SerializedName("otp_length")
    @Expose
    var otpLength: Int? = null,

    @SerializedName("knowlarity_missed_call_number")
    @Expose
    var knowlarityMissedCallNumber: String? = null,

    @SerializedName("otp_via_call_enabled")
    @Expose
    var otpViaCallEnabled: Int? = null
)
