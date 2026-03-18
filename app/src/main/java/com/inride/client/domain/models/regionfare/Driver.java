package com.inride.client.domain.models.regionfare;

import com.google.android.gms.maps.model.Marker;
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
@SerializedName("history_icon")
@Expose
private String historyIcon;
@SerializedName("distance")
@Expose
private Double distance;

@SerializedName("region_id")
@Expose
private Integer region_id;

private boolean isDriverAvailable = true;

    public boolean isDriverAvailable() {
        return isDriverAvailable;
    }

    public void setDriverAvailable(boolean driverAvailable) {
        isDriverAvailable = driverAvailable;
    }

    public Integer getRegion_id() {
        return region_id;
    }

    public void setRegion_id(Integer region_id) {
        this.region_id = region_id;
    }

    private Marker marker;


    public Marker getMarker() {
        return marker;
    }

    public void setMarker(Marker marker) {
        this.marker = marker;
    }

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