package com.inride.client.domain.models.verifyOTP;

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

    @SerializedName("popup_colur_code")
    @Expose
    private String popup_colur_code;

    @SerializedName("promo_title_ar")
    @Expose
    private String promo_title_ar;

    @SerializedName("promo_desc_ar")
    @Expose
    private String promo_desc_ar;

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

    public String getPopup_colur_code() {
        return popup_colur_code;
    }

    public void setPopup_colur_code(String popup_colur_code) {
        this.popup_colur_code = popup_colur_code;
    }

    public String getPromo_title_ar() {
        return promo_title_ar;
    }

    public void setPromo_title_ar(String promo_title_ar) {
        this.promo_title_ar = promo_title_ar;
    }

    public String getPromo_desc_ar() {
        return promo_desc_ar;
    }

    public void setPromo_desc_ar(String promo_desc_ar) {
        this.promo_desc_ar = promo_desc_ar;
    }
}
