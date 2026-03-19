package com.inride.client.domain.models.chatscreen

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class SupportChatListModel(
    @SerializedName("id") @Expose var id: Int? = null,
    @SerializedName("room_id") @Expose var roomId: Int? = null,
    @SerializedName("message") @Expose var message: String? = null,
    @SerializedName("message_type") @Expose var messageType: Int? = null,
    @SerializedName("sender_id") @Expose var senderId: Int? = null,
    @SerializedName("sender_type") @Expose var senderType: Int? = null,
    @SerializedName("created_at") @Expose var createdAt: String? = null,
    @SerializedName("chat_details") @Expose var chat_details: String? = null,
    @SerializedName("is_read") @Expose var isRead: Int? = null,
    var isPlay: Boolean = false
)
