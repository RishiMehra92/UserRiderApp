
package com.inride.client.presentation.wallet.TransactionModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Tnx {

    @SerializedName("id")
    @Expose
    private Integer id;
    @SerializedName("receiver_id")
    @Expose
    private Integer receiverId;
    @SerializedName("auth_receiver_id")
    @Expose
    private Integer authReceiverId;
    @SerializedName("tnx_type")
    @Expose
    private Integer tnxType;
    @SerializedName("tnx_status")
    @Expose
    private Integer tnxStatus;
    @SerializedName("amount")
    @Expose
    private Integer amount;
    @SerializedName("city_id")
    @Expose
    private Integer cityId;
    @SerializedName("created_on")
    @Expose
    private String createdOn;
    @SerializedName("is_active")
    @Expose
    private Integer isActive;
    @SerializedName("sender_id")
    @Expose
    private Integer senderId;

    @SerializedName("payment_note")
    @Expose
    private String paymentNote;

    @SerializedName("sender_name")
    @Expose
    private String sender_name;

    @SerializedName("sender_no")
    @Expose
    private String sender_no;

    @SerializedName("receiver_name")
    @Expose
    private String receiver_name;

    @SerializedName("receiver_no")
    @Expose
    private String receiver_no;

    public String getSender_name() {
        return sender_name;
    }

    public void setSender_name(String sender_name) {
        this.sender_name = sender_name;
    }

    public String getSender_no() {
        return sender_no;
    }

    public void setSender_no(String sender_no) {
        this.sender_no = sender_no;
    }

    public String getReceiver_name() {
        return receiver_name;
    }

    public void setReceiver_name(String receiver_name) {
        this.receiver_name = receiver_name;
    }

    public String getReceiver_no() {
        return receiver_no;
    }

    public void setReceiver_no(String receiver_no) {
        this.receiver_no = receiver_no;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Integer receiverId) {
        this.receiverId = receiverId;
    }

    public Integer getAuthReceiverId() {
        return authReceiverId;
    }

    public void setAuthReceiverId(Integer authReceiverId) {
        this.authReceiverId = authReceiverId;
    }

    public Integer getTnxType() {
        return tnxType;
    }

    public void setTnxType(Integer tnxType) {
        this.tnxType = tnxType;
    }

    public Integer getTnxStatus() {
        return tnxStatus;
    }

    public void setTnxStatus(Integer tnxStatus) {
        this.tnxStatus = tnxStatus;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public Integer getCityId() {
        return cityId;
    }

    public void setCityId(Integer cityId) {
        this.cityId = cityId;
    }

    public String getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(String createdOn) {
        this.createdOn = createdOn;
    }

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
    }

    public Integer getSenderId() {
        return senderId;
    }

    public void setSenderId(Integer senderId) {
        this.senderId = senderId;
    }

    public String getPaymentNote() {
        return paymentNote;
    }

    public void setPaymentNote(String paymentNote) {
        this.paymentNote = paymentNote;
    }

}
