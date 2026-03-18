package com.inride.client.domain.models.settingModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class SettingResponse {

@SerializedName("flag")
@Expose
private Integer flag;
@SerializedName("message")
@Expose
private String message;
@SerializedName("data")
@Expose
private Data data;

@SerializedName("encryptData")
@Expose
private String encryptData;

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

    public String getEncryptData() {
        return encryptData;
    }

    public void setEncryptData(String encryptData) {
        this.encryptData = encryptData;
    }
}