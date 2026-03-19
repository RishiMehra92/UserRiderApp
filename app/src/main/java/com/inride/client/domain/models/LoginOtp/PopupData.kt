package com.inride.client.domain.models.LoginOtp

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class PopupData(
    @SerializedName("show_popup") @Expose var showPopup: Boolean? = null,
    @SerializedName("popup_url") @Expose var popupUrl: String? = null,
    @SerializedName("popup_title") @Expose var popupTitle: String? = null,
    @SerializedName("description") @Expose var description: String? = null,
    @SerializedName("goto_url") @Expose var gotoUrl: String? = null,
    @SerializedName("start_date") @Expose var startDate: String? = null,
    @SerializedName("end_date") @Expose var endDate: String? = null,
    @SerializedName("button_text") @Expose var buttonText: String? = null
)
