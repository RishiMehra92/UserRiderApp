
package com.inride.client.domain.models.verifyOTP;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class MORE_OFFER {

    @SerializedName("DINNOT")
    @Expose
    private String DINNOT;

    @SerializedName("WE_RECOMMENT")
    @Expose
    private String WE_RECOMMENT;

    @SerializedName("GETMORE_OFFER")
    @Expose
    private String GETMORE_OFFER;

    @SerializedName("CHANGE_FARE")
    @Expose
    private String CHANGE_FARE;

    @SerializedName("CANCEL_REQUEST")
    @Expose
    private String CANCEL_REQUEST;


    public String getDINNOT() {
        return DINNOT;
    }

    public void setDINNOT(String DINNOT) {
        this.DINNOT = DINNOT;
    }

    public String getWE_RECOMMENT() {
        return WE_RECOMMENT;
    }

    public void setWE_RECOMMENT(String WE_RECOMMENT) {
        this.WE_RECOMMENT = WE_RECOMMENT;
    }

    public String getGETMORE_OFFER() {
        return GETMORE_OFFER;
    }

    public void setGETMORE_OFFER(String GETMORE_OFFER) {
        this.GETMORE_OFFER = GETMORE_OFFER;
    }

    public String getCHANGE_FARE() {
        return CHANGE_FARE;
    }

    public void setCHANGE_FARE(String CHANGE_FARE) {
        this.CHANGE_FARE = CHANGE_FARE;
    }

    public String getCANCEL_REQUEST() {
        return CANCEL_REQUEST;
    }

    public void setCANCEL_REQUEST(String CANCEL_REQUEST) {
        this.CANCEL_REQUEST = CANCEL_REQUEST;
    }
}
