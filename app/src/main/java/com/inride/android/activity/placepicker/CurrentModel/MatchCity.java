
package com.inride.android.activity.placepicker.CurrentModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class MatchCity {

    @SerializedName("city_id")
    @Expose
    private Integer cityId;
    @SerializedName("city_name")
    @Expose
    private String cityName;
    @SerializedName("currency")
    @Expose
    private String currency;
    @SerializedName("latitude")
    @Expose
    private Double latitude;
    @SerializedName("longitude")
    @Expose
    private Double longitude;
    @SerializedName("max_distance_threshold")
    @Expose
    private Integer maxDistanceThreshold;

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

    public Integer getMaxDistanceThreshold() {
        return maxDistanceThreshold;
    }

    public void setMaxDistanceThreshold(Integer maxDistanceThreshold) {
        this.maxDistanceThreshold = maxDistanceThreshold;
    }

}
