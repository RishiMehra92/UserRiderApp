package com.inride.client.core.network.socket

import com.google.gson.annotations.SerializedName

class Data {
    @SerializedName("sender_type")
    var senderType: String? = null

    @SerializedName("message_type")
    var messageType: Int = 0

    @SerializedName("message")
    var message: String? = null

    @SerializedName("created_at")
    var createdAt: String? = null

    @SerializedName("engagement_id")
    var engagementId: String? = null
}
