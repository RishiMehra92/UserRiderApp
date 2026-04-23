package com.inride.client.data.remote.response.driverLook;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class ActiveRegion {

@SerializedName("region_id")
@Expose
private Integer regionId;
@SerializedName("nearestDriverEta")
@Expose
private Integer nearestDriverEta;
@SerializedName("nearestDriverDistance")
@Expose
private String nearestDriverDistance;

public Integer getRegionId() {
return regionId;
}

public void setRegionId(Integer regionId) {
this.regionId = regionId;
}

public Integer getNearestDriverEta() {
return nearestDriverEta;
}

public void setNearestDriverEta(Integer nearestDriverEta) {
this.nearestDriverEta = nearestDriverEta;
}

public String getNearestDriverDistance() {
return nearestDriverDistance;
}

public void setNearestDriverDistance(String nearestDriverDistance) {
this.nearestDriverDistance = nearestDriverDistance;
}

}