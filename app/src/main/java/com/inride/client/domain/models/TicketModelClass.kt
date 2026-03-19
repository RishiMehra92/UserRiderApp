package com.inride.client.domain.models

import com.google.gson.annotations.SerializedName

data class TicketModelClass(
    @SerializedName("reg_as")
    var reg_as: String? = null,

    @SerializedName("access_token")
    var access_Token: String? = null,

    @SerializedName("operator_token")
    var operator_token: String? = null,

    var login_type: String = "0",
    var device_type: String = "1"
) {
    constructor(reg_as: String?, access_Token: String?, operator_token: String?) : this(
        reg_as = reg_as,
        access_Token = access_Token,
        operator_token = operator_token,
        login_type = "0",
        device_type = "1"
    )
}
