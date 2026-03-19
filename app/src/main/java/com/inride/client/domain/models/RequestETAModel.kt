package com.inride.client.domain.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by Ankit on 4/29/16.
 */
data class RequestETAModel(
    @SerializedName("engagement_id")
    @Expose
    var engagementId: String? = null,

    @SerializedName("driver_id")
    @Expose
    var driver_id: String? = null,

    @SerializedName("latitude")
    @Expose
    var latitude: String? = null,

    @SerializedName("longitude")
    @Expose
    var longitude: String? = null,

    @SerializedName("is_ror")
    @Expose
    var isRoR: String? = "0",

    var locale: String? = null
)
