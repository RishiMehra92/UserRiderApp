package com.inride.client.domain.models.RideResponse

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class FeedbackInfo(
    @SerializedName("rating") @Expose var rating: Int? = null,
    @SerializedName("desc") @Expose var desc: String? = null,
    @SerializedName("image_badges") @Expose var imageBadges: List<Any>? = null,
    @SerializedName("text_badges") @Expose var textBadges: List<Any>? = null
)
