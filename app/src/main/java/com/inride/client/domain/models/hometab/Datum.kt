package com.inride.client.domain.models.hometab

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Datum(
    @SerializedName("type_name") @Expose var typeName: String? = null,
    @SerializedName("type_id") @Expose var typeId: Int? = null,
    @SerializedName("list") @Expose var list: kotlin.collections.List<com.inride.client.domain.models.hometab.List>? = null
)
