package com.inride.client.Models.verifyOTP;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class PromoSetting {

    @SerializedName("promo_id")
    @Expose
    private int promo_id;
    @SerializedName("promo_code")
    @Expose
    private String promo_code;

    @SerializedName("promo_title")
    @Expose
    private String promo_title;

    @SerializedName("promo_desc")
    @Expose
    private String promo_desc;

    @SerializedName("promo_icon")
    @Expose
    private String promo_icon;

    public int getPromo_id() {
        return promo_id;
    }

    public void setPromo_id(int promo_id) {
        this.promo_id = promo_id;
    }

    public String getPromo_code() {
        return promo_code;
    }

    public void setPromo_code(String promo_code) {
        this.promo_code = promo_code;
    }

    public String getPromo_title() {
        return promo_title;
    }

    public void setPromo_title(String promo_title) {
        this.promo_title = promo_title;
    }

    public String getPromo_desc() {
        return promo_desc;
    }

    public void setPromo_desc(String promo_desc) {
        this.promo_desc = promo_desc;
    }

    public String getPromo_icon() {
        return promo_icon;
    }

    public void setPromo_icon(String promo_icon) {
        this.promo_icon = promo_icon;
    }
}
