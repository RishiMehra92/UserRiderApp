package com.inride.client.domain.models.chatscreen

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class ChatListModel(
    @SerializedName("chat_message_id") @Expose var chatMessageId: Int? = null,
    @SerializedName("thread") @Expose var thread: Int? = null,
    @SerializedName("receiver_id") @Expose var receiverId: Int? = null,
    @SerializedName("sender_id") @Expose var senderId: Int? = null,
    @SerializedName("message") @Expose var message: String? = null,
    @SerializedName("engagement_id") @Expose var engagementId: Int? = null,
    @SerializedName("attachment") @Expose var attachment: Any? = null,
    @SerializedName("attachment_type") @Expose var attachmentType: Any? = null,
    @SerializedName("status") @Expose var status: Int? = null,
    @SerializedName("is_sender_read") @Expose var isSenderRead: Int? = null,
    @SerializedName("created_at") @Expose var createdAt: String? = null,
    @SerializedName("updated_at") @Expose var updatedAt: String? = null,
    @SerializedName("thumbnail") @Expose var thumbnail: Any? = null
)
