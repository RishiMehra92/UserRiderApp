package com.inride.client.data.remote.response.driverLook;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Driver {

@SerializedName("driver_id")
@Expose
private Integer driverId;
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
@SerializedName("region_id")
@Expose
private Integer regionId;
@SerializedName("city_id")
@Expose
private Integer cityId;
@SerializedName("driver_fare_factore")
@Expose
private Integer driverFareFactore;
@SerializedName("engagement_id")
@Expose
private Object engagementId;
@SerializedName("history_icon")
@Expose
private String historyIcon;
@SerializedName("distance")
@Expose
private Double distance;

public Integer getDriverId() {
return driverId;
}

public void setDriverId(Integer driverId) {
this.driverId = driverId;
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

public Integer getRegionId() {
return regionId;
}

public void setRegionId(Integer regionId) {
this.regionId = regionId;
}

public Integer getCityId() {
return cityId;
}

public void setCityId(Integer cityId) {
this.cityId = cityId;
}

public Integer getDriverFareFactore() {
return driverFareFactore;
}

public void setDriverFareFactore(Integer driverFareFactore) {
this.driverFareFactore = driverFareFactore;
}

public Object getEngagementId() {
return engagementId;
}

public void setEngagementId(Object engagementId) {
this.engagementId = engagementId;
}

public String getHistoryIcon() {
return historyIcon;
}

public void setHistoryIcon(String historyIcon) {
this.historyIcon = historyIcon;
}

public Double getDistance() {
return distance;
}

public void setDistance(Double distance) {
this.distance = distance;
}

}