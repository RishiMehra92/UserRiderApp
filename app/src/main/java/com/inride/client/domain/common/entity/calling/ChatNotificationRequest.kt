package com.inride.client.domain.common.entity.calling

import com.google.gson.annotations.SerializedName

data class ChatNotificationRequest(
    @SerializedName("user_id") var user_id: Int = 0,
    @SerializedName("notification_flag") var notification_flag: Int = 0,
    @SerializedName("notification_title") var notification_title: String = "",
    @SerializedName("notification_message") var notification_message: String = "",
    @SerializedName("access_token") var access_token: String = "",
    @SerializedName("user_type") var user_type: Int = 0,
    @SerializedName("sender_name") var sender_name: String = "",
    @SerializedName("sender_image") var sender_image: String = ""
)
