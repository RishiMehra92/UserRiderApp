package com.inride.client.socketcode;

import java.util.List;

public class Data {
        private String sender_type;
        private int message_type;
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




