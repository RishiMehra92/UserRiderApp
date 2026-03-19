package com.inride.client.domain.models.LoginOtp

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Status(
    @SerializedName("flag") @Expose var flag: Int? = null,
    @SerializedName("last_engagement_info") @Expose var lastEngagementInfo: List<LastEngagementInfo>? = null
)
