
package com.inride.client.domain.models.verifyOTP;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class SESSION_TEXT {

    @SerializedName("OFFER_YOUR_FARE")
    @Expose
    private String OFFER_YOUR_FARE;

    @SerializedName("RECOMMENDED_FARE")
    @Expose
    private String RECOMMENDED_FARE;

    @SerializedName("FARE_INCREASE")
    @Expose
    private String FARE_INCREASE;

    public String getOFFER_YOUR_FARE() {
        return OFFER_YOUR_FARE;
    }

    public void setOFFER_YOUR_FARE(String OFFER_YOUR_FARE) {
        this.OFFER_YOUR_FARE = OFFER_YOUR_FARE;
    }

    public String getRECOMMENDED_FARE() {
        return RECOMMENDED_FARE;
    }

    public void setRECOMMENDED_FARE(String RECOMMENDED_FARE) {
        this.RECOMMENDED_FARE = RECOMMENDED_FARE;
    }

    public String getFARE_INCREASE() {
        return FARE_INCREASE;
    }

    public void setFARE_INCREASE(String FARE_INCREASE) {
        this.FARE_INCREASE = FARE_INCREASE;
    }
}
