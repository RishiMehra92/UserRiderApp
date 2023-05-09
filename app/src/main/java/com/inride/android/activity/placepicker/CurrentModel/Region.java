
package com.inride.android.activity.placepicker.CurrentModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Region {

    @SerializedName("region_name")
    @Expose
    private String regionName;
    @SerializedName("vehicle_type")
    @Expose
    private Integer vehicleType;
    @SerializedName("region_id")
    @Expose
    private Integer regionId;

    public String getRegionName() {
        return regionName;
    }

    public void setRegionName(String regionName) {
        this.regionName = regionName;
    }

    public Integer getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(Integer vehicleType) {
        this.vehicleType = vehicleType;
    }

    public Integer getRegionId() {
        return regionId;
    }

    public void setRegionId(Integer regionId) {
        this.regionId = regionId;
    }

}
