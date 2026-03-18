package com.inride.client.presentation.wallet.payoutlist;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class PayloutListResponse {

@SerializedName("flag")
@Expose
public Integer flag;
@SerializedName("message")
@Expose
public String message;
@SerializedName("data")
@Expose
public Data data;

public Integer getFlag() {
return flag;
}

public void setFlag(Integer flag) {
this.flag = flag;
}

public String getMessage() {
return message;
}

public void setMessage(String message) {
this.message = message;
}

public Data getData() {
return data;
}

public void setData(Data data) {
this.data = data;
}

    public class Data {

        @SerializedName("data")
        @Expose
        public List<Datum> data;

        public List<Datum> getData() {
            return data;
        }

        public void setData(List<Datum> data) {
            this.data = data;
        }

    }

    public class Datum {

        @SerializedName("payout_id")
        @Expose
        private Integer payoutId;
        @SerializedName("user_id")
        @Expose
        private Integer userId;
        @SerializedName("amount")
        @Expose
        private double amount;
        @SerializedName("payout_for")
        @Expose
        private Integer payoutFor;
        @SerializedName("payout_status")
        @Expose
        private Integer payoutStatus;
        @SerializedName("admin_comment")
        @Expose
        private String adminComment = "";
        @SerializedName("created_at")
        @Expose
        private String createdAt;
        @SerializedName("updated_at")
        @Expose
        private Object updatedAt;
        @SerializedName("updated_by_admin")
        @Expose
        private Object updatedByAdmin;
        @SerializedName("payout_logs")
        @Expose
        private Object payoutLogs;
        @SerializedName("stcpaynumber")
        @Expose
        private String stcpaynumber;
        @SerializedName("payout_status_text")
        @Expose
        private String payout_status_text;

        public String getPayout_status_text() {
            return payout_status_text;
        }

        public void setPayout_status_text(String payout_status_text) {
            this.payout_status_text = payout_status_text;
        }

        public Integer getPayoutId() {
            return payoutId;
        }

        public void setPayoutId(Integer payoutId) {
            this.payoutId = payoutId;
        }

        public Integer getUserId() {
            return userId;
        }

        public void setUserId(Integer userId) {
            this.userId = userId;
        }

        public double getAmount() {
            return amount;
        }

        public void setAmount(double amount) {
            this.amount = amount;
        }

        public Integer getPayoutFor() {
            return payoutFor;
        }

        public void setPayoutFor(Integer payoutFor) {
            this.payoutFor = payoutFor;
        }

        public Integer getPayoutStatus() {
            return payoutStatus;
        }

        public void setPayoutStatus(Integer payoutStatus) {
            this.payoutStatus = payoutStatus;
        }

        public String getAdminComment() {
            return adminComment;
        }

        public void setAdminComment(String adminComment) {
            this.adminComment = adminComment;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }

        public Object getUpdatedAt() {
            return updatedAt;
        }

        public void setUpdatedAt(Object updatedAt) {
            this.updatedAt = updatedAt;
        }

        public Object getUpdatedByAdmin() {
            return updatedByAdmin;
        }

        public void setUpdatedByAdmin(Object updatedByAdmin) {
            this.updatedByAdmin = updatedByAdmin;
        }

        public Object getPayoutLogs() {
            return payoutLogs;
        }

        public void setPayoutLogs(Object payoutLogs) {
            this.payoutLogs = payoutLogs;
        }

        public String getStcpaynumber() {
            return stcpaynumber;
        }

        public void setStcpaynumber(String stcpaynumber) {
            this.stcpaynumber = stcpaynumber;
        }

    }


}