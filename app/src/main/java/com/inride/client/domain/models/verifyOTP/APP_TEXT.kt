package com.inride.client.domain.models.verifyOTP

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class APP_TEXT(
    @SerializedName("SESSION_TEXT") @Expose var session_text: SESSION_TEXT? = null,
    @SerializedName("MORE_OFFER") @Expose var more_offer: MORE_OFFER? = null
)
