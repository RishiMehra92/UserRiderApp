package com.inride.client.domain.models.LoginOtp

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class LoginOtpResponse(
    @SerializedName("flag") @Expose var flag: Int? = null,
    @SerializedName("error") @Expose var error: String? = null,
    @SerializedName("message") @Expose var message: String? = null,
    @SerializedName("user_data") @Expose var userData: UserData? = null,
    @SerializedName("autos") @Expose var autos: Autos? = null,
    @SerializedName("nts_timer") @Expose var ntsTimer: Int? = null,
    @SerializedName("is_gender_enabled") @Expose var isGenderEnabled: Int? = null
)
