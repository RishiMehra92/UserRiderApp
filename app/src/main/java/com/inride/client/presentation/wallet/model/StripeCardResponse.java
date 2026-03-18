package com.inride.client.presentation.wallet.model;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;

import com.inride.client.domain.models.FeedCommonResponse;
/**
 * Created by Parminder Saini on 24/05/18.
 */
public class StripeCardResponse extends FeedCommonResponse {

    @SerializedName("card_data")
    private ArrayList<StripeCardData> stripeCardData;

    @SerializedName("authentication_url")
    private String authenticationUrl;


    @SerializedName("add_card_html")
    private String cyberSourceHtml;

    public String getCyberSourceHtml() {
        return cyberSourceHtml;
    }

    public void setCyberSourceHtml(String cyberSourceHtml) {
        this.cyberSourceHtml = cyberSourceHtml;
    }

    @SerializedName("redirectUrl")
    private String redirectUrl;
    @SerializedName("PaReq")
    private String PaReq;
    @SerializedName("connector")
    private String connector;
    @SerializedName("MD")
    private String MD;
    @SerializedName("TermUrl")
    private String TermUrl;
    @SerializedName("html_link")
    private String addCardHTML;
    @SerializedName("card_id")
    private int cardId;
    @SerializedName("auth_order_id")
    private int authOrderId;

    public int getAuthOrderId() {
        return authOrderId;
    }

    public String getAuthenticationUrl() {
        return authenticationUrl;
    }

    public String getRedirectUrl() {
        return redirectUrl;
    }

    public String getPaReq() {
        return PaReq;
    }

    public String getConnector() {
        return connector;
    }

    public String getMD() {
        return MD;
    }

    public String getTermUrl() {
        return TermUrl;
    }

    public ArrayList<StripeCardData> getStripeCardData() {
        return stripeCardData;
    }

    public String getAddCardHTML() {
        return addCardHTML;
    }

    public void setAddCardHTML(String addCardHTML) {
        this.addCardHTML = addCardHTML;
    }

    public int getCardId() {
        return cardId;
    }

    public void setCardId(int cardId) {
        this.cardId = cardId;
    }
}
