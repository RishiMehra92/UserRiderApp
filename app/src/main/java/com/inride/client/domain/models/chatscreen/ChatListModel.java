package com.inride.client.domain.models.chatscreen;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class ChatListModel {

@SerializedName("chat_message_id")
@Expose
private Integer chatMessageId;
@SerializedName("thread")
@Expose
private Integer thread;
@SerializedName("receiver_id")
@Expose
private Integer receiverId;
@SerializedName("sender_id")
@Expose
private Integer senderId;
@SerializedName("message")
@Expose
private String message;
@SerializedName("engagement_id")
@Expose
private Integer engagementId;
@SerializedName("attachment")
@Expose
private Object attachment;
@SerializedName("attachment_type")
@Expose
private Object attachmentType;
@SerializedName("status")
@Expose
private Integer status;
@SerializedName("is_sender_read")
@Expose
private Integer isSenderRead;
@SerializedName("created_at")
@Expose
private String createdAt;
@SerializedName("updated_at")
@Expose
private String updatedAt;
@SerializedName("thumbnail")
@Expose
private Object thumbnail;

public Integer getChatMessageId() {
return chatMessageId;
}

public void setChatMessageId(Integer chatMessageId) {
this.chatMessageId = chatMessageId;
}

public Integer getThread() {
return thread;
}

public void setThread(Integer thread) {
this.thread = thread;
}

public Integer getReceiverId() {
return receiverId;
}

public void setReceiverId(Integer receiverId) {
this.receiverId = receiverId;
}

public Integer getSenderId() {
return senderId;
}

public void setSenderId(Integer senderId) {
this.senderId = senderId;
}

public String getMessage() {
return message;
}

public void setMessage(String message) {
this.message = message;
}

public Integer getEngagementId() {
return engagementId;
}

public void setEngagementId(Integer engagementId) {
this.engagementId = engagementId;
}

public Object getAttachment() {
return attachment;
}

public void setAttachment(Object attachment) {
this.attachment = attachment;
}

public Object getAttachmentType() {
return attachmentType;
}

public void setAttachmentType(Object attachmentType) {
this.attachmentType = attachmentType;
}

public Integer getStatus() {
return status;
}

public void setStatus(Integer status) {
this.status = status;
}

public Integer getIsSenderRead() {
return isSenderRead;
}

public void setIsSenderRead(Integer isSenderRead) {
this.isSenderRead = isSenderRead;
}

public String getCreatedAt() {
return createdAt;
}

public void setCreatedAt(String createdAt) {
this.createdAt = createdAt;
}

public String getUpdatedAt() {
return updatedAt;
}

public void setUpdatedAt(String updatedAt) {
this.updatedAt = updatedAt;
}

public Object getThumbnail() {
return thumbnail;
}

public void setThumbnail(Object thumbnail) {
this.thumbnail = thumbnail;
}

}