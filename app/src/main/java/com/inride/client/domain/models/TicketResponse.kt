package com.inride.client.domain.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class TicketResponse(
    @SerializedName("flag")
    @Expose
    var flag: Int? = null,

    @SerializedName("message")
    @Expose
    var message: String? = null,

    @SerializedName("data")
    @Expose
    var data: List<Datum1>? = null
)
