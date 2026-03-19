package com.inride.client.domain.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class LogouResponse(
    @SerializedName("flag")
    @Expose
    var flag: Int? = null,

    @SerializedName("message")
    @Expose
    var message: String? = null
)
