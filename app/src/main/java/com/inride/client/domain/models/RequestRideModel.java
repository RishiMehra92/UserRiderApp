package com.inride.client.domain.models;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.math.BigInteger;

public class RequestRideModel {

@SerializedName("flag")
@Expose
private Integer flag;


@SerializedName("error")
@Expose
private String error;


@SerializedName("log")
@Expose
private String log;
@SerializedName("message")
@Expose
private String message;
@SerializedName("order_id")
@Expose
private Integer orderId;
@SerializedName("session_id")
@Expose
private BigInteger sessionId;
@SerializedName("latitude")
@Expose
private Double latitude;
@SerializedName("longitude")
@Expose
private Double longitude;
@SerializedName("drop_location_address")
@Expose
private String dropLocationAddress;
@SerializedName("start_time")
@Expose
private String startTime;
@SerializedName("reverse_bid")
@Expose
private Integer reverseBid;
@SerializedName("reverse_bid_time_interval")
@Expose
private Integer reverseBidTimeInterval;

@SerializedName("gps_lock_status")
@Expose
private Integer gpsLockStatus;
@SerializedName("tip_amount")
@Expose
private Integer tipAmount;


    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public Integer getFlag() {
return flag;
}

public void setFlag(Integer flag) {
this.flag = flag;
}

public String getLog() {
return log;
}

public void setLog(String log) {
this.log = log;
}

public String getMessage() {
return message;
}

public void setMessage(String message) {
this.message = message;
}

public Integer getOrderId() {
return orderId;
}

public void setOrderId(Integer orderId) {
this.orderId = orderId;
}

public BigInteger getSessionId() {
return sessionId;
}

public void setSessionId(BigInteger sessionId) {
this.sessionId = sessionId;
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

public String getDropLocationAddress() {
return dropLocationAddress;
}

public void setDropLocationAddress(String dropLocationAddress) {
this.dropLocationAddress = dropLocationAddress;
}

public String getStartTime() {
return startTime;
}

public void setStartTime(String startTime) {
this.startTime = startTime;
}

public Integer getReverseBid() {
return reverseBid;
}

public void setReverseBid(Integer reverseBid) {
this.reverseBid = reverseBid;
}

public Integer getReverseBidTimeInterval() {
return reverseBidTimeInterval;
}

public void setReverseBidTimeInterval(Integer reverseBidTimeInterval) {
this.reverseBidTimeInterval = reverseBidTimeInterval;
}

public Integer getGpsLockStatus() {
return gpsLockStatus;
}

public void setGpsLockStatus(Integer gpsLockStatus) {
this.gpsLockStatus = gpsLockStatus;
}

public Integer getTipAmount() {
return tipAmount;
}

public void setTipAmount(Integer tipAmount) {
this.tipAmount = tipAmount;
}

}