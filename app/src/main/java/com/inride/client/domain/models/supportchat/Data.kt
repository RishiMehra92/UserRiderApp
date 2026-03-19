package com.inride.client.domain.models.supportchat

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.inride.client.domain.models.chatscreen.SupportChatListModel

data class Data(
    @SerializedName("chatHistory") @Expose var chatHistory: List<SupportChatListModel>? = null
)
