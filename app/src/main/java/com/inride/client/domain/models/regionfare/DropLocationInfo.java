package com.inride.client.domain.models.regionfare;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class DropLocationInfo {

@SerializedName("eta")
@Expose
private Integer eta;
@SerializedName("distance")
@Expose
private String distance;

public Integer getEta() {
return eta;
}

public void setEta(Integer eta) {
this.eta = eta;
}

public String getDistance() {
return distance;
}

public void setDistance(String distance) {
this.distance = distance;
}

}