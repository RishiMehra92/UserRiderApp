package com.inride.client.domain.models;

import com.google.gson.annotations.SerializedName;

public class TicketModelClass {
    @SerializedName("reg_as")
    public String reg_as;
    @SerializedName("access_token")
    public String access_Token;

    @SerializedName("operator_token")
    public String operator_token;
    public String login_type = "0";
    public String device_type = "1";

    public TicketModelClass(String reg_as, String access_Token,String operator_token) {
        this.reg_as = reg_as;
        this.access_Token = access_Token;
        this.operator_token = operator_token;
        this.login_type = "0";
        this.device_type = "1";
    }



    public String getReg_as() {
        return reg_as;
    }

    public void setReg_as(String reg_as) {
        this.reg_as = reg_as;
    }

    public String getAccess_Token() {
        return access_Token;
    }

    public void setAccess_Token(String access_Token) {
        this.access_Token = access_Token;
    }
}
