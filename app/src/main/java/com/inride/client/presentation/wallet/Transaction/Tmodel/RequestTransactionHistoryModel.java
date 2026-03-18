package com.inride.client.presentation.wallet.Transaction.Tmodel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

/**
 * Created by Ankit on 4/29/16.
 */
public class RequestTransactionHistoryModel {

    @SerializedName("access_token")
    @Expose
    private String accessToken;
    @SerializedName("customer_package_name")
    @Expose
    private String customerPackageName;
    @SerializedName("operator_token")
    @Expose
    private String operatorToken;
    @SerializedName("app_version")
    @Expose
    private String appVersion;
    @SerializedName("login_type")
    @Expose
    private String loginType;
    @SerializedName("device_type")
    @Expose
    private String deviceType;
    @SerializedName("page")
    @Expose
    private Integer page;
    @SerializedName("par_page_limit")
    @Expose
    private Integer parPageLimit;

    @SerializedName("ride_id")
    @Expose
    private String ride_id;
    @SerializedName("locale")
    @Expose
    private String locale;
    @SerializedName("client_id")
    @Expose
    private String clientId;

    @SerializedName("latitude")
    @Expose
    private Double latitude;

    @SerializedName("longitude")
    @Expose
    private Double longitude;

    @SerializedName("category")
    @Expose
    private String category;

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getCustomerPackageName() {
        return customerPackageName;
    }

    public void setCustomerPackageName(String customerPackageName) {
        this.customerPackageName = customerPackageName;
    }

    public String getOperatorToken() {
        return operatorToken;
    }

    public void setOperatorToken(String operatorToken) {
        this.operatorToken = operatorToken;
    }

    public String getAppVersion() {
        return appVersion;
    }

    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }

    public String getLoginType() {
        return loginType;
    }

    public void setLoginType(String loginType) {
        this.loginType = loginType;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getParPageLimit() {
        return parPageLimit;
    }

    public void setParPageLimit(Integer parPageLimit) {
        this.parPageLimit = parPageLimit;
    }

    public String getLocale() {
        return locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }


    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }


    public String getRide_id() {
        return ride_id;
    }

    public void setRide_id(String ride_id) {
        this.ride_id = ride_id;
    }
}
