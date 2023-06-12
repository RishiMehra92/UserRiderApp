package com.inride.android.Models.regionfare;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class RegionFareModel {

@SerializedName("flag")
@Expose
private Integer flag;
@SerializedName("drivers")
@Expose
private List<Driver> drivers;
@SerializedName("currency")
@Expose
private String currency;

@SerializedName("message")
@Expose
private String message;
@SerializedName("distance_unit")
@Expose
private String distanceUnit;
@SerializedName("regions")
@Expose
private List<Region> regions;
@SerializedName("dropLocationInfo")
@Expose
private DropLocationInfo dropLocationInfo;

public Integer getFlag() {
return flag;
}

public void setFlag(Integer flag) {
this.flag = flag;
}

public List<Driver> getDrivers() {
return drivers;
}

public void setDrivers(List<Driver> drivers) {
this.drivers = drivers;
}

public String getCurrency() {
return currency;
}

public void setCurrency(String currency) {
this.currency = currency;
}

public String getDistanceUnit() {
return distanceUnit;
}

public void setDistanceUnit(String distanceUnit) {
this.distanceUnit = distanceUnit;
}

public List<Region> getRegions() {
return regions;
}

public void setRegions(List<Region> regions) {
this.regions = regions;
}

public DropLocationInfo getDropLocationInfo() {
return dropLocationInfo;
}

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setDropLocationInfo(DropLocationInfo dropLocationInfo) {
this.dropLocationInfo = dropLocationInfo;
}

}