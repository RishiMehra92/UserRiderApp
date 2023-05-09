package com.inride.android.Wallet.Transaction.Tmodel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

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

    public List<Datum__1> getData() {
        return data;
    }

    public void setData(List<Datum__1> data) {
        this.data = data;
    }

}