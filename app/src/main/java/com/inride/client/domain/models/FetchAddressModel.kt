package com.inride.client.domain.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class FetchAddressModel(
    @SerializedName("flag")
    @Expose
    var flag: Int? = null,

    @SerializedName("message")
    @Expose
    var message: String? = null,

    @SerializedName("addresses")
    @Expose
    var addresses: List<Address>? = null
)
