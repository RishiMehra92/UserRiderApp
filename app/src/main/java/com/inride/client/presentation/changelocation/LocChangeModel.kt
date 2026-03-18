package com.inride.client.presentation.changelocation

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class LocChangeModel {

    @SerializedName("flag")
    @Expose
    var flag: Int? = null

    @SerializedName("message")
    @Expose
    var message: String? = null
}
