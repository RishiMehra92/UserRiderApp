
package com.inride.android.ChangeLocation;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class LocChangeModel {

    @SerializedName("flag")
    @Expose
    private Integer flag;
    @SerializedName("message")
    @Expose
    private String message;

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

}
