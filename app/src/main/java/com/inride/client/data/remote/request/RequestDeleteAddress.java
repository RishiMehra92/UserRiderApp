package com.inride.client.data.remote.request;

/**
 * Created by Shubham on 20/01/23.
 */
public class RequestDeleteAddress {

    @com.google.gson.annotations.SerializedName("access_token")
    private String access_token;
    @com.google.gson.annotations.SerializedName("address_id")
    private String address_id;
    @com.google.gson.annotations.SerializedName("operator_token")
    private String operator_token;
    @com.google.gson.annotations.SerializedName("client_id")
    private String client_id;
    @com.google.gson.annotations.SerializedName("locale")
    private String locale;

    @com.google.gson.annotations.SerializedName("app_version")
    private String app_version;
    @com.google.gson.annotations.SerializedName("login_type")
    private String login_type;
    @com.google.gson.annotations.SerializedName("latitude")
    private String latitude;
    @com.google.gson.annotations.SerializedName("device_type")
    private String device_type;
    @com.google.gson.annotations.SerializedName("longitude")
    private String longitude;

    public String getApp_version() {
        return app_version;
    }

    public void setApp_version(String app_version) {
        this.app_version = app_version;
    }

    public String getLogin_type() {
        return login_type;
    }

    public void setLogin_type(String login_type) {
        this.login_type = login_type;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getDevice_type() {
        return device_type;
    }

    public void setDevice_type(String device_type) {
        this.device_type = device_type;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getLocale() {
        return locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }

    public String getAccess_token() {
        return access_token;
    }

    public void setAccess_token(String access_token) {
        this.access_token = access_token;
    }

    public String getAddress_id() {
        return address_id;
    }

    public void setAddress_id(String address_id) {
        this.address_id = address_id;
    }

    public String getOperator_token() {
        return operator_token;
    }

    public void setOperator_token(String operator_token) {
        this.operator_token = operator_token;
    }

    public String getClient_id() {
        return client_id;
    }

    public void setClient_id(String client_id) {
        this.client_id = client_id;
    }
}
