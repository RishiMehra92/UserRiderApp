package com.inride.client.domain.models.LoginOtp

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class Menu(
    @SerializedName("id") @Expose var id: String? = null,
    @SerializedName("tag") @Expose var tag: String? = null,
    @SerializedName("name") @Expose var name: String? = null,
    @SerializedName("min_appversion") @Expose var minAppversion: Int? = null,
    @SerializedName("max_appversion") @Expose var maxAppversion: Int? = null,
    @SerializedName("show_in_account") @Expose var showInAccount: Int? = null,
    @SerializedName("is_new") @Expose var isNew: Int? = null
)
