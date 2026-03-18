package com.inride.client.domain.models.settingModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class HourlyRate {

@SerializedName("id")
@Expose
private Integer id;
@SerializedName("hours")
@Expose
private Double hours;
@SerializedName("display_value")
@Expose
private String displayValue;
@SerializedName("fare")
@Expose
private Integer fare;
@SerializedName("max_distance")
@Expose
private Integer maxDistance;
@SerializedName("region_id")
@Expose
private Integer regionId;
@SerializedName("vehicle_type_id")
@Expose
private Integer vehicleTypeId;
@SerializedName("city_id")
@Expose
private Integer cityId;
@SerializedName("created_at")
@Expose
private String createdAt;
@SerializedName("updated_at")
@Expose
private String updatedAt;
@SerializedName("is_active")
@Expose
private Integer isActive;



    public Integer getId() {
return id;
}

public void setId(Integer id) {
this.id = id;
}

public Double getHours() {
return hours;
}

public void setHours(Double hours) {
this.hours = hours;
}

public String getDisplayValue() {
return displayValue;
}

public void setDisplayValue(String displayValue) {
this.displayValue = displayValue;
}

public Integer getFare() {
return fare;
}

public void setFare(Integer fare) {
this.fare = fare;
}

public Integer getMaxDistance() {
return maxDistance;
}

public void setMaxDistance(Integer maxDistance) {
this.maxDistance = maxDistance;
}

public Integer getRegionId() {
return regionId;
}

public void setRegionId(Integer regionId) {
this.regionId = regionId;
}

public Integer getVehicleTypeId() {
return vehicleTypeId;
}

public void setVehicleTypeId(Integer vehicleTypeId) {
this.vehicleTypeId = vehicleTypeId;
}

public Integer getCityId() {
return cityId;
}

public void setCityId(Integer cityId) {
this.cityId = cityId;
}

public String getCreatedAt() {
return createdAt;
}

public void setCreatedAt(String createdAt) {
this.createdAt = createdAt;
}

public String getUpdatedAt() {
return updatedAt;
}

public void setUpdatedAt(String updatedAt) {
this.updatedAt = updatedAt;
}

public Integer getIsActive() {
return isActive;
}

public void setIsActive(Integer isActive) {
this.isActive = isActive;
}

}