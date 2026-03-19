package com.inride.client.domain.models.verifyOTP

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class PromoSetting(
    @SerializedName("promo_id") @Expose var promo_id: Int = 0,
    @SerializedName("promo_code") @Expose var promo_code: String? = null,
    @SerializedName("promo_title") @Expose var promo_title: String? = null,
    @SerializedName("promo_desc") @Expose var promo_desc: String? = null,
    @SerializedName("promo_icon") @Expose var promo_icon: String? = null,
    @SerializedName("popup_colur_code") @Expose var popup_colur_code: String? = null,
    @SerializedName("promo_title_ar") @Expose var promo_title_ar: String? = null,
    @SerializedName("promo_desc_ar") @Expose var promo_desc_ar: String? = null
)
