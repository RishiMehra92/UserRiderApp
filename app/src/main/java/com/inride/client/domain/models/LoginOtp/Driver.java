
package com.inride.client.domain.models.LoginOtp;

import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Driver {

    @SerializedName("driver_id")
    @Expose
    private Integer driverId;
    @SerializedName("user_name")
    @Expose
    private String userName;
    @SerializedName("latitude")
    @Expose
    private Double latitude;
    @SerializedName("longitude")
    @Expose
    private Double longitude;
    @SerializedName("vehicle_type")
    @Expose
    private Integer vehicleType;
    @SerializedName("bearing")
    @Expose
    private Double bearing;
    @SerializedName("operator_id")
    @Expose
    private Integer operatorId;
    @SerializedName("city_id")
    @Expose
    private Integer cityId;
    @SerializedName("battery_percentage")
    @Expose
    private Integer batteryPercentage;
    @SerializedName("distance")
    @Expose
    private Double distance;
    @SerializedName("region_ids")
    @Expose
    private List<Object> regionIds = null;

    public Integer getDriverId() {
        return driverId;
    }

    public void setDriverId(Integer driverId) {
        this.driverId = driverId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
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

    public Integer getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(Integer vehicleType) {
        this.vehicleType = vehicleType;
    }

    public Double getBearing() {
        return bearing;
    }

    public void setBearing(Double bearing) {
        this.bearing = bearing;
    }

    public Integer getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Integer operatorId) {
        this.operatorId = operatorId;
    }

    public Integer getCityId() {
        return cityId;
    }

    public void setCityId(Integer cityId) {
        this.cityId = cityId;
    }

    public Integer getBatteryPercentage() {
        return batteryPercentage;
    }

    public void setBatteryPercentage(Integer batteryPercentage) {
        this.batteryPercentage = batteryPercentage;
    }

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }

    public List<Object> getRegionIds() {
        return regionIds;
    }

    public void setRegionIds(List<Object> regionIds) {
        this.regionIds = regionIds;
    }

}
