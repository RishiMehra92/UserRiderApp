package com.inride.client.domain.models.RideResponse

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.inride.client.domain.models.verifyOTP.MapPriority
import com.inride.client.domain.models.verifyOTP.ReverseApiPriority

data class RideStatusResponse(
    @SerializedName("flag") @Expose var flag: Int? = null,
    @SerializedName("encryptData") @Expose var encryptData: String? = null,
    @SerializedName("last_engagement_info") @Expose var lastEngagementInfo: List<LastEngagementInfo>? = null,
    @SerializedName("fugu_channel_name") @Expose var fuguChannelName: String? = null,
    @SerializedName("fugu_channel_id") @Expose var fuguChannelId: String? = null,
    @SerializedName("fugu_tags") @Expose var fuguTags: List<String>? = null,
    @SerializedName("locale_texts") @Expose var localeTexts: String? = null,
    @SerializedName("mapPriority") @Expose var mapPriority: List<MapPriority>? = null,
    @SerializedName("reverseApiPriority") @Expose var reverseApiPriority: List<ReverseApiPriority>? = null,
    @SerializedName("searchPriority") @Expose var searchPriority: List<ReverseApiPriority>? = null,
    @SerializedName("last_ride") @Expose var lastRide: LastRide? = null,
    @SerializedName("feedback_info") @Expose var feedbackInfo: List<FeedbackInfo>? = null,
    @SerializedName("error") @Expose var error: String? = null,
    @SerializedName("message") @Expose var message: String? = null
)
