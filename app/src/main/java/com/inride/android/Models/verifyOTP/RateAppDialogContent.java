
package com.inride.android.Models.verifyOTP;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class RateAppDialogContent {

    @SerializedName("title")
    @Expose
    private String title;
    @SerializedName("text")
    @Expose
    private String text;
    @SerializedName("confirm_button_text")
    @Expose
    private String confirmButtonText;
    @SerializedName("cancel_button_text")
    @Expose
    private String cancelButtonText;
    @SerializedName("url")
    @Expose
    private String url;
    @SerializedName("never_button_text")
    @Expose
    private String neverButtonText;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getConfirmButtonText() {
        return confirmButtonText;
    }

    public void setConfirmButtonText(String confirmButtonText) {
        this.confirmButtonText = confirmButtonText;
    }

    public String getCancelButtonText() {
        return cancelButtonText;
    }

    public void setCancelButtonText(String cancelButtonText) {
        this.cancelButtonText = cancelButtonText;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getNeverButtonText() {
        return neverButtonText;
    }

    public void setNeverButtonText(String neverButtonText) {
        this.neverButtonText = neverButtonText;
    }

}
