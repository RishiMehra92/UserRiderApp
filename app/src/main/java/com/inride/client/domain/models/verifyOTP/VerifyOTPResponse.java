package com.inride.client.domain.models.verifyOTP;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class VerifyOTPResponse {

@SerializedName("flag")
@Expose
private Integer flag;
@SerializedName("message")
@Expose
private String message;

@SerializedName("encryptData")
@Expose
private String encryptedData;

@SerializedName("data")
@Expose
private Datum data;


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

public Datum getData() {
return data;
}

public void setData(Datum data) {
this.data = data;
}


    public String getEncryptedData() {
        return encryptedData;
    }

    public void setEncryptedData(String encryptedData) {
        this.encryptedData = encryptedData;
    }
}