package com.inride.client.domain.models.verifyOTP

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class ChasingPromotion(
    @SerializedName("title") @Expose val title: String = "",
    @SerializedName("sub_desc") @Expose val subDesc: String = "",
    @SerializedName("terms_n_conds") @Expose val termsNConds: String = "",
    @SerializedName("discount_maximum") @Expose val discountMaximum: Int = 0,
    @SerializedName("is_selected") @Expose val isSelected: Int = 0,
    @SerializedName("ride_count") @Expose val rideCount: Int = 0,
    /** Lower bound of the ride range for this tier (inclusive). Highlight if ride_count >= fromRides. */
    @SerializedName("fromRides") @Expose val fromRides: Int = 0,
    /** Upper bound of the ride range for this tier (inclusive). */
    @SerializedName("toRides") @Expose val toRides: Int = 0,
    @SerializedName("cashbackeyList") @Expose val cashbackeyList: List<ChasingCashbackey> = emptyList()
)

data class ChasingCashbackey(
    @SerializedName("key") @Expose val key: String = "",
    @SerializedName("values") @Expose val values: String = ""
)
