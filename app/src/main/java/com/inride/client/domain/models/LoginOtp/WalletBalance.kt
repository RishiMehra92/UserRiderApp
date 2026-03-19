package com.inride.client.domain.models.LoginOtp

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class WalletBalance(
    @SerializedName("viaLogin") @Expose var viaLogin: Int? = null,
    @SerializedName("operator_token") @Expose var operatorToken: String? = null,
    @SerializedName("jugnoo_balance") @Expose var jugnooBalance: Double? = null
)
