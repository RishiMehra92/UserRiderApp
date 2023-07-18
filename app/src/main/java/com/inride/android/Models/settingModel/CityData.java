package com.inride.android.Models.settingModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class CityData {

    @SerializedName("city_id")
    @Expose
    private Integer cityId;
    @SerializedName("city_name")
    @Expose
    private String cityName;
    @SerializedName("currency")
    @Expose
    private String currency;
    @SerializedName("currency_symbol")
    @Expose
    private String currencySymbol;

    @SerializedName("customer_support_number")
    @Expose
    private String customer_support_number;

    @SerializedName("whatApp_chat_number")
    @Expose
    private String whatApp_chat_number;

    @SerializedName("social_links")
    @Expose
    private String social_links;


    public Integer getCityId() {
        return cityId;
    }

    public void setCityId(Integer cityId) {
        this.cityId = cityId;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getCurrencySymbol() {
        return currencySymbol;
    }

    public void setCurrencySymbol(String currencySymbol) {
        this.currencySymbol = currencySymbol;
    }

    public String getCustomer_support_number() {
        return customer_support_number;
    }

    public void setCustomer_support_number(String customer_support_number) {
        this.customer_support_number = customer_support_number;
    }

    public String getWhatApp_chat_number() {
        return whatApp_chat_number;
    }

    public void setWhatApp_chat_number(String whatApp_chat_number) {
        this.whatApp_chat_number = whatApp_chat_number;
    }

    public String getSocial_links() {
        return social_links;
    }

    public void setSocial_links(String social_links) {
        this.social_links = social_links;
    }
}
