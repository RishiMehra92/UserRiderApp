package com.inride.client.domain.models.settingModel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class BiddingText(
    @SerializedName("recommended_fare") @Expose var recommendedFare: RecommendedFare? = null,
    @SerializedName("min_fare_error") @Expose var minFareError: MinFareError? = null,
    @SerializedName("max_fare_error") @Expose var maxFareError: MaxFareError? = null
)
