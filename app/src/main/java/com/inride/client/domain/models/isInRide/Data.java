package com.inride.client.domain.models.isInRide;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Data {

@SerializedName("isInRide")
@Expose
private Boolean isInRide;
@SerializedName("engagement_id")
@Expose
private Integer engagementId;

public Boolean getIsInRide() {
return isInRide;
}

public void setIsInRide(Boolean isInRide) {
this.isInRide = isInRide;
}

public Integer getEngagementId() {
return engagementId;
}

public void setEngagementId(Integer engagementId) {
this.engagementId = engagementId;
}

}