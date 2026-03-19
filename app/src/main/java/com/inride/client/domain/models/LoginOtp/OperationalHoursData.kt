package com.inride.client.domain.models.LoginOtp

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class OperationalHoursData(
    @SerializedName("is_operation_available") @Expose var isOperationAvailable: Int? = null,
    @SerializedName("start_operation_time") @Expose var startOperationTime: String? = null,
    @SerializedName("end_operation_time") @Expose var endOperationTime: String? = null,
    @SerializedName("day_id") @Expose var dayId: Any? = null
)
