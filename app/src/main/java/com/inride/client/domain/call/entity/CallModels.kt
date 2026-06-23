package com.inride.client.domain.call.entity

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class TurnCredentialsResponse(
    @SerializedName("status") val status: Int,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: TurnData?
)

@Keep
data class TurnData(
    @SerializedName("iceServers") val iceServers: List<IceServerDto>
)

@Keep
data class IceServerDto(
    @SerializedName("urls") val urls: List<String>,
    @SerializedName("username") val username: String? = null,
    @SerializedName("credential") val credential: String? = null
)

@Keep
data class ActiveCallResponse(
    @SerializedName("status") val status: Int,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: ActiveCallData?
)

@Keep
data class ActiveCallData(
    @SerializedName("engagement_id") val engagementId: String,
    @SerializedName("status") val status: String,
    @SerializedName("caller_role") val callerRole: String?,
    @SerializedName("caller_name") val callerName: String?
)
