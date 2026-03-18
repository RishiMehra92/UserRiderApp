package com.inride.client.presentation.schedule

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class ScheduleNewModel(
    @SerializedName("flag") @Expose var flag: Int? = null,
    @SerializedName("data") @Expose var data: Data? = null,
    @SerializedName("error") @Expose var error: String? = null
)
