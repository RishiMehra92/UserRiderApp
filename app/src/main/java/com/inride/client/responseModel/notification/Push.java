
package com.inride.client.responseModel.notification;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Push {

    @SerializedName("key")
    @Expose
    private String key;
    @SerializedName("data")
    @Expose
    private List<Datum> data;

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public List<Datum> getData() {
        return data;
    }

    public void setData(List<Datum> data) {
        this.data = data;
    }

}
