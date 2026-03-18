package com.inride.client.data.remote.response.finddriver;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Driver {

@SerializedName("driver_id")
@Expose
private Integer driverId;
@SerializedName("user_name")
@Expose
private String userName;
@SerializedName("phone_no")
@Expose
private String phoneNo;
@SerializedName("latitude")
@Expose
private Double latitude;
@SerializedName("car_no")
@Expose
private String carNo;
@SerializedName("status")
@Expose
private Integer status;
@SerializedName("app_versioncode")
@Expose
private Integer appVersioncode;
@SerializedName("audit_status")
@Expose
private String auditStatus;
@SerializedName("longitude")
@Expose
private Double longitude;
@SerializedName("rating")
@Expose
private Double rating;
@SerializedName("vehicle_type")
@Expose
private Integer vehicleType;
@SerializedName("bearing")
@Expose
private Double bearing;
@SerializedName("captive_driver_enabled")
@Expose
private Integer captiveDriverEnabled;
@SerializedName("operator_id")
@Expose
private Integer operatorId;
@SerializedName("pooled_customers")
@Expose
private Integer pooledCustomers;
@SerializedName("city_id")
@Expose
private Integer cityId;
@SerializedName("device_type")
@Expose
private Integer deviceType;
@SerializedName("device_token")
@Expose
private String deviceToken;
@SerializedName("external_id")
@Expose
private Object externalId;
@SerializedName("fleet_id")
@Expose
private Object fleetId;
@SerializedName("battery_percentage")
@Expose
private Integer batteryPercentage;
@SerializedName("is_charging")
@Expose
private Integer isCharging;
@SerializedName("driver_image")
@Expose
private String driverImage;
@SerializedName("vehicle_brand")
@Expose
private Object vehicleBrand;
@SerializedName("vehicle_name")
@Expose
private Object vehicleName;
@SerializedName("vehicle_year")
@Expose
private Object vehicleYear;
@SerializedName("customers_rated")
@Expose
private Integer customersRated;
@SerializedName("vehicle_no")
@Expose
private String vehicleNo;
@SerializedName("experience")
@Expose
private Integer experience;
@SerializedName("vehicle_make_id")
@Expose
private Object vehicleMakeId;
@SerializedName("distance")
@Expose
private Double distance;
@SerializedName("is_tracker")
@Expose
private Integer isTracker;
@SerializedName("user_id")
@Expose
private Integer userId;
@SerializedName("vehicle_set")
@Expose
private List<Integer> vehicleSet = null;
@SerializedName("region_ids")
@Expose
private List<Integer> regionIds = null;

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

public String getPhoneNo() {
return phoneNo;
}

public void setPhoneNo(String phoneNo) {
this.phoneNo = phoneNo;
}

public Double getLatitude() {
return latitude;
}

public void setLatitude(Double latitude) {
this.latitude = latitude;
}

public String getCarNo() {
return carNo;
}

public void setCarNo(String carNo) {
this.carNo = carNo;
}

public Integer getStatus() {
return status;
}

public void setStatus(Integer status) {
this.status = status;
}

public Integer getAppVersioncode() {
return appVersioncode;
}

public void setAppVersioncode(Integer appVersioncode) {
this.appVersioncode = appVersioncode;
}

public String getAuditStatus() {
return auditStatus;
}

public void setAuditStatus(String auditStatus) {
this.auditStatus = auditStatus;
}

public Double getLongitude() {
return longitude;
}

public void setLongitude(Double longitude) {
this.longitude = longitude;
}

public Double getRating() {
return rating;
}

public void setRating(Double rating) {
this.rating = rating;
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

public Integer getCaptiveDriverEnabled() {
return captiveDriverEnabled;
}

public void setCaptiveDriverEnabled(Integer captiveDriverEnabled) {
this.captiveDriverEnabled = captiveDriverEnabled;
}

public Integer getOperatorId() {
return operatorId;
}

public void setOperatorId(Integer operatorId) {
this.operatorId = operatorId;
}

public Integer getPooledCustomers() {
return pooledCustomers;
}

public void setPooledCustomers(Integer pooledCustomers) {
this.pooledCustomers = pooledCustomers;
}

public Integer getCityId() {
return cityId;
}

public void setCityId(Integer cityId) {
this.cityId = cityId;
}

public Integer getDeviceType() {
return deviceType;
}

public void setDeviceType(Integer deviceType) {
this.deviceType = deviceType;
}

public String getDeviceToken() {
return deviceToken;
}

public void setDeviceToken(String deviceToken) {
this.deviceToken = deviceToken;
}

public Object getExternalId() {
return externalId;
}

public void setExternalId(Object externalId) {
this.externalId = externalId;
}

public Object getFleetId() {
return fleetId;
}

public void setFleetId(Object fleetId) {
this.fleetId = fleetId;
}

public Integer getBatteryPercentage() {
return batteryPercentage;
}

public void setBatteryPercentage(Integer batteryPercentage) {
this.batteryPercentage = batteryPercentage;
}

public Integer getIsCharging() {
return isCharging;
}

public void setIsCharging(Integer isCharging) {
this.isCharging = isCharging;
}

public String getDriverImage() {
return driverImage;
}

public void setDriverImage(String driverImage) {
this.driverImage = driverImage;
}

public Object getVehicleBrand() {
return vehicleBrand;
}

public void setVehicleBrand(Object vehicleBrand) {
this.vehicleBrand = vehicleBrand;
}

public Object getVehicleName() {
return vehicleName;
}

public void setVehicleName(Object vehicleName) {
this.vehicleName = vehicleName;
}

public Object getVehicleYear() {
return vehicleYear;
}

public void setVehicleYear(Object vehicleYear) {
this.vehicleYear = vehicleYear;
}

public Integer getCustomersRated() {
return customersRated;
}

public void setCustomersRated(Integer customersRated) {
this.customersRated = customersRated;
}

public String getVehicleNo() {
return vehicleNo;
}

public void setVehicleNo(String vehicleNo) {
this.vehicleNo = vehicleNo;
}

public Integer getExperience() {
return experience;
}

public void setExperience(Integer experience) {
this.experience = experience;
}

public Object getVehicleMakeId() {
return vehicleMakeId;
}

public void setVehicleMakeId(Object vehicleMakeId) {
this.vehicleMakeId = vehicleMakeId;
}

public Double getDistance() {
return distance;
}

public void setDistance(Double distance) {
this.distance = distance;
}

public Integer getIsTracker() {
return isTracker;
}

public void setIsTracker(Integer isTracker) {
this.isTracker = isTracker;
}

public Integer getUserId() {
return userId;
}

public void setUserId(Integer userId) {
this.userId = userId;
}

public List<Integer> getVehicleSet() {
return vehicleSet;
}

public void setVehicleSet(List<Integer> vehicleSet) {
this.vehicleSet = vehicleSet;
}

public List<Integer> getRegionIds() {
return regionIds;
}

public void setRegionIds(List<Integer> regionIds) {
this.regionIds = regionIds;
}

}