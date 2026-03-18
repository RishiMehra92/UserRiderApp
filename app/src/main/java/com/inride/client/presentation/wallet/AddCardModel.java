
package com.inride.client.presentation.wallet;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class AddCardModel {

    @SerializedName("flag")
    @Expose
    private Integer flag;
    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("html_link")
    @Expose
    private String htmlLink;
    @SerializedName("card_id")
    @Expose
    private Integer cardId;
    @SerializedName("auth_order_id")
    @Expose
    private Integer authOrderId;

    public Integer getFlag() {
        return flag;
    }

    public void setFlag(Integer flag) {
        this.flag = flag;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getHtmlLink() {
        return htmlLink;
    }

    public void setHtmlLink(String htmlLink) {
        this.htmlLink = htmlLink;
    }

    public Integer getCardId() {
        return cardId;
    }

    public void setCardId(Integer cardId) {
        this.cardId = cardId;
    }

    public Integer getAuthOrderId() {
        return authOrderId;
    }

    public void setAuthOrderId(Integer authOrderId) {
        this.authOrderId = authOrderId;
    }

}
