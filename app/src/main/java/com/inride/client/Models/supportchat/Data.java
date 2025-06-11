package com.inride.client.Models.supportchat;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.inride.client.Models.chatscreen.SupportChatListModel;

import java.util.List;

public class Data {

@SerializedName("chatHistory")
@Expose
private List<SupportChatListModel> chatHistory;

public List<SupportChatListModel> getChatHistory() {
return chatHistory;
}

public void setChatHistory(List<SupportChatListModel> chatHistory) {
this.chatHistory = chatHistory;
}

}