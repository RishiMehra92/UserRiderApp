package com.inride.client.data.remote.request;

/**
 * Created by Shubham on 20/01/23.
 */
public class RequestRideReasoneModel {

    @com.google.gson.annotations.SerializedName("access_token")
    private String access_token;
    @com.google.gson.annotations.SerializedName("login_type")
    private String login_type;
    @com.google.gson.annotations.SerializedName("device_type")
    private String device_type;
    @com.google.gson.annotations.SerializedName("locale")
    private String locale;

    public String getAccess_token() {
        return access_token;
    }

    public void setAccess_token(String access_token) {
        this.access_token = access_token;
    }

    public String getLogin_type() {
        return login_type;
    }

    public void setLogin_type(String login_type) {
        this.login_type = login_type;
    }

    public String getDevice_type() {
        return device_type;
    }

    public void setDevice_type(String device_type) {
        this.device_type = device_type;
    }

    public String getLocale() {
        return locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }
}
