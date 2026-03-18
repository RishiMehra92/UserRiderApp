package com.inride.client.domain.models;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class OutStandingAmount {

    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("timer")
    @Expose
    private String timer;
    @SerializedName("amount")
    @Expose
    private String amount;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTimer() {
        return timer;
    }

    public void setTimer(String timer) {
        this.timer = timer;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

}