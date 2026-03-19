package com.inride.client.domain.models.LoginOtp

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class DriverFleet(
    @SerializedName("fleet_name") @Expose var fleet_name: String? = null,
    @SerializedName("fleet_name_ar") @Expose var fleet_name_ar: String? = null,
    @SerializedName("commercial_reg_no") @Expose var commercial_reg_no: String? = null,
    @SerializedName("contact_person_name") @Expose var contact_person_name: String? = null,
    @SerializedName("company_rating") @Expose var company_rating: String? = null,
    @SerializedName("contact_number") @Expose var contact_number: String? = null
)
