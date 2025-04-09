package com.inride.client.Models.settingModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class CityHourlyRate {

@SerializedName("region_id")
@Expose
private Integer regionId;
@SerializedName("hourly_rate")
@Expose
private List<HourlyRate> hourlyRate;

    private boolean isSelected = false;
    private boolean busy = false;
    private Integer nearestDriverEta;


    public Integer getNearestDriverEta() {
        return nearestDriverEta;
    }

    public void setNearestDriverEta(Integer nearestDriverEta) {
        this.nearestDriverEta = nearestDriverEta;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

    public boolean isBusy() {
        return busy;
    }

    public void setBusy(boolean busy) {
        this.busy = busy;
    }


public Integer getRegionId() {
return regionId;
}

public void setRegionId(Integer regionId) {
this.regionId = regionId;
}

public List<HourlyRate> getHourlyRate() {
return hourlyRate;
}

public void setHourlyRate(List<HourlyRate> hourlyRate) {
this.hourlyRate = hourlyRate;
}

}