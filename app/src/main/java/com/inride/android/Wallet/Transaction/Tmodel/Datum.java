
package com.inride.android.Wallet.Transaction.Tmodel;

import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Datum {

    @SerializedName("key")
    @Expose
    private String key;
    @SerializedName("data")
    @Expose
    private List<Datum__2> data;

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public List<Datum__2> getData() {
        return data;
    }

    public void setData(List<Datum__2> data) {
        this.data = data;
    }

}
