package com.inride.client.domain.models

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by Parminder Saini on 26/03/17.
 */
open class FeedCommonResponse(
    @SerializedName("flag")
    @Expose
    open var flag: Int = 0,

    @SerializedName("message")
    @Expose
    open var message: String? = null,

    @SerializedName("error")
    @Expose
    open var error: String? = null
)
