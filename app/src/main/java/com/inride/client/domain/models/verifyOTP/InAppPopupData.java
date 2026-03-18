package com.inride.client.domain.models.verifyOTP;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class InAppPopupData {

    @SerializedName("popup_type")
    @Expose
    private String popupType;

    @SerializedName("popup_colur_code")
    @Expose
    private String popupColorCode;

    @SerializedName("title")
    @Expose
    private String title;

    @SerializedName("popup_description_en")
    @Expose
    private String popupDescriptionEn;

    @SerializedName("popup_description_ar")
    @Expose
    private String popupDescriptionAr;

    @SerializedName("popup_data")
    @Expose
    private String popupData; // JSON string of story items array

    public String getPopupType() {
        return popupType;
    }

    public void setPopupType(String popupType) {
        this.popupType = popupType;
    }

    public String getPopupColorCode() {
        return popupColorCode;
    }

    public void setPopupColorCode(String popupColorCode) {
        this.popupColorCode = popupColorCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPopupDescriptionEn() {
        return popupDescriptionEn;
    }

    public void setPopupDescriptionEn(String popupDescriptionEn) {
        this.popupDescriptionEn = popupDescriptionEn;
    }

    public String getPopupDescriptionAr() {
        return popupDescriptionAr;
    }

    public void setPopupDescriptionAr(String popupDescriptionAr) {
        this.popupDescriptionAr = popupDescriptionAr;
    }

    public String getPopupData() {
        return popupData;
    }

    public void setPopupData(String popupData) {
        this.popupData = popupData;
    }
}
