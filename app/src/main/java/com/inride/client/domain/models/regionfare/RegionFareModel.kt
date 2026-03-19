package com.inride.client.domain.models.regionfare

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class RegionFareModel(
    @SerializedName("flag") @Expose var flag: Int? = null,
    @SerializedName("drivers") @Expose var drivers: List<Driver>? = null,
    @SerializedName("currency") @Expose var currency: String? = null,
    @SerializedName("message") @Expose var message: String? = null,
    @SerializedName("distance_unit") @Expose var distanceUnit: String? = null,
    @SerializedName("working_thirldparty_map") @Expose var working_thirldparty_map: String? = null,
    @SerializedName("regions") @Expose var regions: List<Region>? = null,
    @SerializedName("dropLocationInfo") @Expose var dropLocationInfo: DropLocationInfo? = null,
    @SerializedName("customerrideTime") @Expose var customerrideTime: Int = 0,
    @SerializedName("customerRideDistance") @Expose var customerRideDistance: Double = 0.0,
    @SerializedName("cashback") @Expose var cashback: Cashback? = null
)
