package com.inride.client.domain.models.fetchaddress;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class RecentUsed {

@SerializedName("engagement_id")
@Expose
private Integer engagementId;
@SerializedName("lat")
@Expose
private Double lat;
@SerializedName("lng")
@Expose
private Double lng;
@SerializedName("freq")
@Expose
private Integer freq;
@SerializedName("addr")
@Expose
private String addr;
@SerializedName("last_used_on")
@Expose
private String lastUsedOn;

public Integer getEngagementId() {
return engagementId;
}

public void setEngagementId(Integer engagementId) {
this.engagementId = engagementId;
}

public Double getLat() {
return lat;
}

public void setLat(Double lat) {
this.lat = lat;
}

public Double getLng() {
return lng;
}

public void setLng(Double lng) {
this.lng = lng;
}

public Integer getFreq() {
return freq;
}

public void setFreq(Integer freq) {
this.freq = freq;
}

public String getAddr() {
return addr;
}

public void setAddr(String addr) {
this.addr = addr;
}

public String getLastUsedOn() {
return lastUsedOn;
}

public void setLastUsedOn(String lastUsedOn) {
this.lastUsedOn = lastUsedOn;
}

}