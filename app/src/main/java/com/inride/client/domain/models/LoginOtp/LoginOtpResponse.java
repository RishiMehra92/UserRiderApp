
package com.inride.client.domain.models.LoginOtp;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;


public class LoginOtpResponse {

    @SerializedName("flag")
    @Expose
    private Integer flag;

    @SerializedName("error")
    @Expose
    private String error;

    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("user_data")
    @Expose
    private UserData userData;
    @SerializedName("autos")
    @Expose
    private Autos autos;
    @SerializedName("nts_timer")
    @Expose
    private Integer ntsTimer;
    @SerializedName("is_gender_enabled")
    @Expose
    private Integer isGenderEnabled;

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

    public UserData getUserData() {
        return userData;
    }

    public void setUserData(UserData userData) {
        this.userData = userData;
    }

    public Autos getAutos() {
        return autos;
    }

    public void setAutos(Autos autos) {
        this.autos = autos;
    }

    public Integer getNtsTimer() {
        return ntsTimer;
    }

    public void setNtsTimer(Integer ntsTimer) {
        this.ntsTimer = ntsTimer;
    }

    public Integer getIsGenderEnabled() {
        return isGenderEnabled;
    }

    public void setIsGenderEnabled(Integer isGenderEnabled) {
        this.isGenderEnabled = isGenderEnabled;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
