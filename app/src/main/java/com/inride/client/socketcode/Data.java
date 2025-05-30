package com.inride.client.socketcode;

import java.util.List;

public class Data {
        private String sender_type;
        private int messageType;
        private String message;
        private String created_at;

        public String getSenderType() {
            return sender_type;
        }

    public String getCreated_at() {
        return created_at;
    }

    public void setCreated_at(String created_at) {
        this.created_at = created_at;
    }

    public void setSenderType(String senderType) {
            this.sender_type = senderType;
        }

        public int getMessageType() {
            return messageType;
        }

        public void setMessageType(int messageType) {
            this.messageType = messageType;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }


}




