package com.inride.client.presentation.promotion.Pmodel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class PromotionModel(
    @SerializedName("flag")
    @Expose
    var flag: Int? = null,

    @SerializedName("coupons")
    @Expose
    var coupons: List<Any>? = null,

    @SerializedName("promotions")
    @Expose
    var promotions: List<Promotion>? = null,

    @SerializedName("common_promotions")
    @Expose
    var commonPromotions: List<Any>? = null,

    @SerializedName("common_coupons")
    @Expose
    var commonCoupons: List<Any>? = null,

    @SerializedName("autos_promotions")
    @Expose
    var autosPromotions: List<AutosPromotion>? = null,

    @SerializedName("autos_coupons")
    @Expose
    var autosCoupons: List<Any>? = null,

    @SerializedName("fresh_promotions")
    @Expose
    var freshPromotions: List<Any>? = null,

    @SerializedName("fresh_coupons")
    @Expose
    var freshCoupons: List<Any>? = null,

    @SerializedName("meals_promotions")
    @Expose
    var mealsPromotions: List<Any>? = null,

    @SerializedName("meals_coupons")
    @Expose
    var mealsCoupons: List<Any>? = null,

    @SerializedName("delivery_promotions")
    @Expose
    var deliveryPromotions: List<Any>? = null,

    @SerializedName("delivery_coupons")
    @Expose
    var deliveryCoupons: List<Any>? = null,

    @SerializedName("grocery_promotions")
    @Expose
    var groceryPromotions: List<Any>? = null,

    @SerializedName("grocery_coupons")
    @Expose
    var groceryCoupons: List<Any>? = null,

    @SerializedName("menus_promotions")
    @Expose
    var menusPromotions: List<Any>? = null,

    @SerializedName("menus_coupons")
    @Expose
    var menusCoupons: List<Any>? = null,

    @SerializedName("pay_promotions")
    @Expose
    var payPromotions: List<Any>? = null,

    @SerializedName("pay_coupons")
    @Expose
    var payCoupons: List<Any>? = null,

    @SerializedName("pros_promotions")
    @Expose
    var prosPromotions: List<Any>? = null,

    @SerializedName("pros_coupons")
    @Expose
    var prosCoupons: List<Any>? = null,

    @SerializedName("fatafat_promotions")
    @Expose
    var fatafatPromotions: List<Any>? = null,

    @SerializedName("fatafat_coupons")
    @Expose
    var fatafatCoupons: List<Any>? = null,

    @SerializedName("head")
    @Expose
    var head: String? = null,

    @SerializedName("invite_message")
    @Expose
    var inviteMessage: String? = null,

    @SerializedName("getFreeRides")
    @Expose
    var getFreeRides: GetFreeRides? = null
)
