
package com.inride.client.domain.models.LoginOtp;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class PopupData {

    @SerializedName("show_popup")
    @Expose
    private Boolean showPopup;
    @SerializedName("popup_url")
    @Expose
    private String popupUrl;
    @SerializedName("popup_title")
    @Expose
    private String popupTitle;
    @SerializedName("description")
    @Expose
    private String description;
    @SerializedName("goto_url")
    @Expose
    private String gotoUrl;
    @SerializedName("start_date")
    @Expose
    private String startDate;
    @SerializedName("end_date")
    @Expose
    private String endDate;
    @SerializedName("button_text")
    @Expose
    private String buttonText;

    public Boolean getShowPopup() {
        return showPopup;
    }

    public void setShowPopup(Boolean showPopup) {
        this.showPopup = showPopup;
    }

    public String getPopupUrl() {
        return popupUrl;
    }

    public void setPopupUrl(String popupUrl) {
        this.popupUrl = popupUrl;
    }

    public String getPopupTitle() {
        return popupTitle;
    }

    public void setPopupTitle(String popupTitle) {
        this.popupTitle = popupTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGotoUrl() {
        return gotoUrl;
    }

    public void setGotoUrl(String gotoUrl) {
        this.gotoUrl = gotoUrl;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getButtonText() {
        return buttonText;
    }

    public void setButtonText(String buttonText) {
        this.buttonText = buttonText;
    }

}