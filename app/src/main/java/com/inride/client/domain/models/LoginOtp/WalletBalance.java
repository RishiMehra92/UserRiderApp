
package com.inride.client.domain.models.LoginOtp;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class WalletBalance {

    @SerializedName("viaLogin")
    @Expose
    private Integer viaLogin;
    @SerializedName("operator_token")
    @Expose
    private String operatorToken;
    @SerializedName("jugnoo_balance")
    @Expose
    private Double jugnooBalance;

    public Integer getViaLogin() {
        return viaLogin;
    }

    public void setViaLogin(Integer viaLogin) {
        this.viaLogin = viaLogin;
    }

    public String getOperatorToken() {
        return operatorToken;
    }

    public void setOperatorToken(String operatorToken) {
        this.operatorToken = operatorToken;
    }

    public Double getJugnooBalance() {
        return jugnooBalance;
    }

    public void setJugnooBalance(Double jugnooBalance) {
        this.jugnooBalance = jugnooBalance;
    }

}
