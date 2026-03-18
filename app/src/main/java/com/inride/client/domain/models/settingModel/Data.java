package com.inride.client.domain.models.settingModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Data {

    @SerializedName("side_menus")
    @Expose
    private List<SideMenu> sideMenus;
    @SerializedName("cancellation")
    @Expose
    private Cancellation cancellation;
    @SerializedName("mapKey")
    @Expose
    private String mapKey;

    @SerializedName("last_message")
    @Expose
    private String last_message;

    @SerializedName("un_read_message_count")
    @Expose
    private String un_read_message_count;

    @SerializedName("sharingUrl")
    @Expose
    private String sharingUrl;
    @SerializedName("cityData")
    @Expose
    private CityData cityData;

    @SerializedName("cancellation_alert")
    @Expose
    private Cancellation_alert cancellation_alert;
    @SerializedName("biddingText")
    @Expose
    private BiddingText biddingText;

    @SerializedName("regionImages")
    @Expose
    private List<RegionImage> regionImages;

    @SerializedName("city_hourly_rate_list")
    @Expose
    private List<CityHourlyRate> cityHourlyRateList;


    public List<CityHourlyRate> getCityHourlyRateList() {
        return cityHourlyRateList;
    }

    public void setCityHourlyRateList(List<CityHourlyRate> cityHourlyRateList) {
        this.cityHourlyRateList = cityHourlyRateList;
    }

    public String getSharingUrl() {
        return sharingUrl;
    }

    public void setSharingUrl(String sharingUrl) {
        this.sharingUrl = sharingUrl;
    }

    public Cancellation_alert getCancellation_alert() {
        return cancellation_alert;
    }

    public void setCancellation_alert(Cancellation_alert cancellation_alert) {
        this.cancellation_alert = cancellation_alert;
    }

    public List<RegionImage> getRegionImages() {
        return regionImages;
    }

    public void setRegionImages(List<RegionImage> regionImages) {
        this.regionImages = regionImages;
    }

    public List<SideMenu> getSideMenus() {
        return sideMenus;
    }

    public void setSideMenus(List<SideMenu> sideMenus) {
        this.sideMenus = sideMenus;
    }

    public Cancellation getCancellation() {
        return cancellation;
    }

    public void setCancellation(Cancellation cancellation) {
        this.cancellation = cancellation;
    }

    public String getMapKey() {
        return mapKey;
    }

    public void setMapKey(String mapKey) {
        this.mapKey = mapKey;
    }

    public CityData getCityData() {
        return cityData;
    }

    public void setCityData(CityData cityData) {
        this.cityData = cityData;
    }

    public BiddingText getBiddingText() {
        return biddingText;
    }

    public void setBiddingText(BiddingText biddingText) {
        this.biddingText = biddingText;
    }

    public String getLast_message() {
        return last_message;
    }

    public void setLast_message(String last_message) {
        this.last_message = last_message;
    }

    public String getUn_read_message_count() {
        return un_read_message_count;
    }

    public void setUn_read_message_count(String un_read_message_count) {
        this.un_read_message_count = un_read_message_count;
    }
}