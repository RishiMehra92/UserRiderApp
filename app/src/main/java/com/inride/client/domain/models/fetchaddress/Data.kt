package com.inride.client.domain.models.fetchaddress

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Data(
    @SerializedName("recent") @Expose var recent: List<Recent>? = null,
    @SerializedName("savedAddress") @Expose var savedAddress: List<SavedAddress>? = null
)
