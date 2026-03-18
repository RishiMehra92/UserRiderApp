package com.inride.client.domain.models.supportchat;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class ChatHistory {

@SerializedName("id")
@Expose
private Integer id;
@SerializedName("room_id")
@Expose
private Integer roomId;
@SerializedName("message")
@Expose
private String message;
@SerializedName("message_type")
@Expose
private Integer messageType;
@SerializedName("sender_id")
@Expose
private Integer senderId;
@SerializedName("sender_type")
@Expose
private Integer senderType;
@SerializedName("created_at")
@Expose
private String createdAt;
@SerializedName("is_read")
@Expose
private Integer isRead;
@SerializedName("is_read_by_user")
@Expose
private Integer isReadByUser;
@SerializedName("name")
@Expose
private Object name;

public Integer getId() {
return id;
}

public void setId(Integer id) {
this.id = id;
}

public Integer getRoomId() {
return roomId;
}

public void setRoomId(Integer roomId) {
this.roomId = roomId;
}

public String getMessage() {
return message;
}

public void setMessage(String message) {
this.message = message;
}

public Integer getMessageType() {
return messageType;
}

public void setMessageType(Integer messageType) {
this.messageType = messageType;
}

public Integer getSenderId() {
return senderId;
}

public void setSenderId(Integer senderId) {
this.senderId = senderId;
}

public Integer getSenderType() {
return senderType;
}

public void setSenderType(Integer senderType) {
this.senderType = senderType;
}

public String getCreatedAt() {
return createdAt;
}

public void setCreatedAt(String createdAt) {
this.createdAt = createdAt;
}

public Integer getIsRead() {
return isRead;
}

public void setIsRead(Integer isRead) {
this.isRead = isRead;
}

public Integer getIsReadByUser() {
return isReadByUser;
}

public void setIsReadByUser(Integer isReadByUser) {
this.isReadByUser = isReadByUser;
}

public Object getName() {
return name;
}

public void setName(Object name) {
this.name = name;
}

}