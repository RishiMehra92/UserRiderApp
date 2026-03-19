package com.inride.client.domain.models.settingModel

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class SideMenu(
    @SerializedName("id") @Expose var id: Int? = null,
    @SerializedName("tag") @Expose var tag: String? = null,
    @SerializedName("name") @Expose var name: String? = null,
    @SerializedName("min_appversion") @Expose var minAppversion: Int? = null,
    var isNotificationShow: Boolean = false
)
