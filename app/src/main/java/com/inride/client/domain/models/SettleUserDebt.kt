package com.inride.client.domain.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by aman on 31/01/23.
 */
class SettleUserDebt : FeedCommonResponse() {

    @SerializedName("toast_message")
    @Expose
    var toastMessage: String? = null

    @SerializedName("flag_toast_message")
    @Expose
    var showToastMessage: Int = 0

    fun getShowToastMessage(): Boolean {
        return showToastMessage != 0
    }
}
