package com.inride.client.socketcode;

import java.util.List;

public class Data {
        private String sender_type;
        private int message_type;
        private String message;
        private String created_at;
        private String engagement_id;

        public String getSenderType() {
            return sender_type;
        }

    public String getCreated_at() {
        return created_at;
    }


    public String getSender_type() {
        return sender_type;
    }

    public void setSender_type(String sender_type) {
        this.sender_type = sender_type;
    }

    public int getMessage_type() {
        return message_type;
    }

    public void setMessage_type(int message_type) {
        this.message_type = message_type;
    }

    public String getEngagement_id() {
        return engagement_id;
    }

    public void setEngagement_id(String engagement_id) {
        this.engagement_id = engagement_id;
    }

    public void setCreated_at(String created_at) {
        this.created_at = created_at;
    }

    public void setSenderType(String senderType) {
            this.sender_type = senderType;
        }

        public int getMessageType() {
            return message_type;
        }

        public void setMessageType(int messageType) {
            this.message_type = messageType;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }


}




