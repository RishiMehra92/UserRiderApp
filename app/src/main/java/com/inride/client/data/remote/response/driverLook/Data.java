package com.inride.client.data.remote.response.driverLook;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Data {

@SerializedName("drivers")
@Expose
private List<Driver> drivers;
@SerializedName("active_regions")
@Expose
private List<ActiveRegion> activeRegions;

public List<Driver> getDrivers() {
return drivers;
}

public void setDrivers(List<Driver> drivers) {
this.drivers = drivers;
}

public List<ActiveRegion> getActiveRegions() {
return activeRegions;
}

public void setActiveRegions(List<ActiveRegion> activeRegions) {
this.activeRegions = activeRegions;
}

}