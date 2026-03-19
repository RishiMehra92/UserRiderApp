package com.inride.client.domain.models.fetchaddress

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class RecentUsed(
    @SerializedName("engagement_id") @Expose var engagementId: Int? = null,
    @SerializedName("lat") @Expose var lat: Double? = null,
    @SerializedName("lng") @Expose var lng: Double? = null,
    @SerializedName("freq") @Expose var freq: Int? = null,
    @SerializedName("addr") @Expose var addr: String? = null,
    @SerializedName("last_used_on") @Expose var lastUsedOn: String? = null
)
