
package com.inride.client.presentation.wallet.Transaction.Tmodel;

import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Datum {

    @SerializedName("key")
    @Expose
    private String key;
    @SerializedName("data")
    @Expose
    private List<Datum__1> data;

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public List<Datum__1> getData1() {
        return data;
    }

    public void setData(List<Datum__1> data) {
        this.data = data;
    }

}
