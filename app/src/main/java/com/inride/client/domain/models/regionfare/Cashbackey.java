
package com.inride.client.domain.models.regionfare;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Cashbackey {

    @SerializedName("key")
    @Expose
    private String key;
    @SerializedName("values")
    @Expose
    private String values;

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getValues() {
        return values;
    }

    public void setValues(String values) {
        this.values = values;
    }

}
