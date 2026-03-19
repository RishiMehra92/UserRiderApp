package com.inride.client.domain.models.verifyOTP

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class InAppPopupData(
    @SerializedName("popup_type") @Expose var popupType: String? = null,
    @SerializedName("popup_colur_code") @Expose var popupColorCode: String? = null,
    @SerializedName("title") @Expose var title: String? = null,
    @SerializedName("popup_description_en") @Expose var popupDescriptionEn: String? = null,
    @SerializedName("popup_description_ar") @Expose var popupDescriptionAr: String? = null,
    @SerializedName("popup_data") @Expose var popupData: String? = null
)
