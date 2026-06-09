package com.inride.client.domain.models.verifyOTP

import com.google.gson.annotations.SerializedName

data class StoriesData(
    @SerializedName("story_type") var story_type: String? = null,
    @SerializedName("imageURL_ar") var imageURL_ar: String? = null,
    @SerializedName("imageURL") var imageURL: String? = null,
    @SerializedName("videoURL") var videoURL: String? = null,
    @SerializedName("videoURL_ar") var videoURL_ar: String? = null,
    @SerializedName("title") var title: String? = null,
    @SerializedName("title_ar") var title_ar: String? = null,
    @SerializedName("linkText") var linkText: String? = null,
    @SerializedName("linkText_ar") var linkText_ar: String? = null,
    @SerializedName("linkURL") var linkURL: String? = null
)
