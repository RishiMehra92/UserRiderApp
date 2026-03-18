
package com.inride.client.domain.models.verifyOTP;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class ActiveBid {

    @SerializedName("request_id")
    @Expose
    private Integer requestId;
    @SerializedName("driver_id")
    @Expose
    private Integer driverId;
    @SerializedName("customer_id")
    @Expose
    private Integer customerId;
    @SerializedName("session_id")
    @Expose
    private Integer sessionId;
    @SerializedName("created_on")
    @Expose
    private String createdOn;
    @SerializedName("notification_log")
    @Expose
    private String notificationLog;
    @SerializedName("session_started")
    @Expose
    private Integer sessionStarted;

    public Integer getRequestId() {
        return requestId;
    }

    public void setRequestId(Integer requestId) {
        this.requestId = requestId;
    }

    public Integer getDriverId() {
        return driverId;
    }

    public void setDriverId(Integer driverId) {
        this.driverId = driverId;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public Integer getSessionId() {
        return sessionId;
    }

    public void setSessionId(Integer sessionId) {
        this.sessionId = sessionId;
    }

    public String getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(String createdOn) {
        this.createdOn = createdOn;
    }

    public String getNotificationLog() {
        return notificationLog;
    }

    public void setNotificationLog(String notificationLog) {
        this.notificationLog = notificationLog;
    }

    public Integer getSessionStarted() {
        return sessionStarted;
    }

    public void setSessionStarted(Integer sessionStarted) {
        this.sessionStarted = sessionStarted;
    }

}
