
package com.inride.client.domain.models;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class LoginResponse {

    @SerializedName("flag")
    @Expose
    private Integer flag;
    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("otp_length")
    @Expose
    private Integer otpLength;
    @SerializedName("knowlarity_missed_call_number")
    @Expose
    private String knowlarityMissedCallNumber;
    @SerializedName("otp_via_call_enabled")
    @Expose
    private Integer otpViaCallEnabled;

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

    public Integer getOtpLength() {
        return otpLength;
    }

    public void setOtpLength(Integer otpLength) {
        this.otpLength = otpLength;
    }

    public String getKnowlarityMissedCallNumber() {
        return knowlarityMissedCallNumber;
    }

    public void setKnowlarityMissedCallNumber(String knowlarityMissedCallNumber) {
        this.knowlarityMissedCallNumber = knowlarityMissedCallNumber;
    }

    public Integer getOtpViaCallEnabled() {
        return otpViaCallEnabled;
    }

    public void setOtpViaCallEnabled(Integer otpViaCallEnabled) {
        this.otpViaCallEnabled = otpViaCallEnabled;
    }

}
