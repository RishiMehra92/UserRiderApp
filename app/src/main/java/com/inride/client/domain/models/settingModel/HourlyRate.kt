package com.inride.client.domain.models.settingModel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class HourlyRate(
    @SerializedName("id") @Expose var id: Int? = null,
    @SerializedName("hours") @Expose var hours: Double? = null,
    @SerializedName("display_value") @Expose var displayValue: String? = null,
    @SerializedName("fare") @Expose var fare: Int? = null,
    @SerializedName("max_distance") @Expose var maxDistance: Int? = null,
    @SerializedName("region_id") @Expose var regionId: Int? = null,
    @SerializedName("vehicle_type_id") @Expose var vehicleTypeId: Int? = null,
    @SerializedName("city_id") @Expose var cityId: Int? = null,
    @SerializedName("created_at") @Expose var createdAt: String? = null,
    @SerializedName("updated_at") @Expose var updatedAt: String? = null,
    @SerializedName("is_active") @Expose var isActive: Int? = null
)
