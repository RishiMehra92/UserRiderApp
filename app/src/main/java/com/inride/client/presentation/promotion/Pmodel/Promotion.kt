package com.inride.client.presentation.promotion.Pmodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Promotion(
    @SerializedName("promo_id")
    @Expose
    var promoId: Int? = null,

    @SerializedName("title")
    @Expose
    var title: String? = null,

    @SerializedName("promo_type")
    @Expose
    var promoType: Int? = null,

    @SerializedName("multiple_locations_allowed")
    @Expose
    var multipleLocationsAllowed: Int? = null,

    @SerializedName("benefit_type")
    @Expose
    var benefitType: Int? = null,

    @SerializedName("cashback_percentage")
    @Expose
    var cashbackPercentage: Int? = null,

    @SerializedName("pickup_latitude")
    @Expose
    var pickupLatitude: Int? = null,

    @SerializedName("pickup_longitude")
    @Expose
    var pickupLongitude: Int? = null,

    @SerializedName("pickup_radius")
    @Expose
    var pickupRadius: Int? = null,

    @SerializedName("drop_latitude")
    @Expose
    var dropLatitude: Int? = null,

    @SerializedName("is_active")
    @Expose
    var isActive: Int? = null,

    @SerializedName("promo_provider")
    @Expose
    var promoProvider: Int? = null,

    @SerializedName("discount_maximum")
    @Expose
    var discountMaximum: Int? = null,

    @SerializedName("city")
    @Expose
    var city: Int? = null,

    @SerializedName("start_time")
    @Expose
    var startTime: String? = null,

    @SerializedName("end_time")
    @Expose
    var endTime: String? = null,

    @SerializedName("start_from")
    @Expose
    var startFrom: String? = null,

    @SerializedName("end_on")
    @Expose
    var endOn: String? = null,

    @SerializedName("drop_longitude")
    @Expose
    var dropLongitude: Int? = null,

    @SerializedName("drop_radius")
    @Expose
    var dropRadius: Int? = null,

    @SerializedName("locations_coordinates")
    @Expose
    var locationsCoordinates: String? = null,

    @SerializedName("max_allowed")
    @Expose
    var maxAllowed: Int? = null,

    @SerializedName("terms_n_conds")
    @Expose
    var termsNConds: String? = null,

    @SerializedName("per_user_limit")
    @Expose
    var perUserLimit: Int? = null,

    @SerializedName("is_selected")
    @Expose
    var isSelected: Int? = null,

    @SerializedName("allowed_vehicles")
    @Expose
    var allowedVehicles: List<Int>? = null,

    @SerializedName("per_day_limit")
    @Expose
    var perDayLimit: Int? = null,

    @SerializedName("operator_id")
    @Expose
    var operatorId: Int? = null,

    @SerializedName("is_pass")
    @Expose
    var isPass: Any? = null,

    @SerializedName("amount")
    @Expose
    var amount: Any? = null,

    @SerializedName("validity")
    @Expose
    var validity: Any? = null,

    @SerializedName("is_first_registration")
    @Expose
    var isFirstRegistration: Int? = null,

    @SerializedName("is_category")
    @Expose
    var isCategory: Int? = null,

    @SerializedName("category_id")
    @Expose
    var categoryId: Int? = null,

    @SerializedName("promo_image")
    @Expose
    var promoImage: String? = null,

    @SerializedName("bg_color")
    @Expose
    var bgColor: String? = null,

    @SerializedName("font_color")
    @Expose
    var fontColor: String? = null,

    @SerializedName("sub_desc")
    @Expose
    var subDesc: String? = null,

    @SerializedName("user_used_promo")
    @Expose
    var userUsedPromo: String? = null,

    @SerializedName("ride_area")
    @Expose
    var rideArea: String? = null,

    @SerializedName("num_txns")
    @Expose
    var numTxns: Int? = null,

    @SerializedName("toRides")
    @Expose
    var toRides: Int? = null,

    @SerializedName("fromRides")
    @Expose
    var fromRides: Int? = null,

    @SerializedName("ride_count")
    @Expose
    var rideCount: Int? = null,

    @SerializedName("remove_coupons")
    @Expose
    var removeCoupons: Int? = null,

    @SerializedName("todays_txns")
    @Expose
    var todaysTxns: Int? = null,

    @SerializedName("validity_text")
    @Expose
    var validityText: String? = null,

    @SerializedName("promo_text")
    @Expose
    var promoText: String? = null,

    @SerializedName("cashbackeyList")
    @Expose
    var cashbackeyList: List<Cashbackey>? = null
)
