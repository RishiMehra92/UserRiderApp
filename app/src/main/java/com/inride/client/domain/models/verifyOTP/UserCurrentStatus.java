
package com.inride.client.domain.models.verifyOTP;

import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class UserCurrentStatus {

    @SerializedName("flag")
    @Expose
    private Integer flag;
    @SerializedName("last_engagement_info")
    @Expose
    private List<LastEngagementInfo> lastEngagementInfo;
    @SerializedName("last_ride")
    @Expose
    private LastRide lastRide;

    @SerializedName("log")
    @Expose
    private String log;
    @SerializedName("session_id")
    @Expose
    private Integer sessionId;
    @SerializedName("latitude")
    @Expose
    private Double latitude;
    @SerializedName("longitude")
    @Expose
    private Double longitude;
    @SerializedName("pickup_location_address")
    @Expose
    private String pickupLocationAddress;
    @SerializedName("op_drop_latitude")
    @Expose
    private Double opDropLatitude;
    @SerializedName("op_drop_longitude")
    @Expose
    private Double opDropLongitude;
    @SerializedName("drop_location_address")
    @Expose
    private String dropLocationAddress;
    @SerializedName("preferred_payment_mode")
    @Expose
    private Integer preferredPaymentMode;
    @SerializedName("is_pooled")
    @Expose
    private Integer isPooled;
    @SerializedName("start_time")
    @Expose
    private String startTime;
    @SerializedName("currency")
    @Expose
    private String currency;
    @SerializedName("bids")
    @Expose
    private List<Object> bids;
    @SerializedName("emergency_no")
    @Expose
    private String emergencyNo;
    @SerializedName("operator_id")
    @Expose
    private Integer operatorId;
    @SerializedName("reverse_bid")
    @Expose
    private Integer reverseBid;
    @SerializedName("reverse_bid_time_interval")
    @Expose
    private Integer reverseBidTimeInterval;
    @SerializedName("rebooked_after_cancel")
    @Expose
    private Integer rebooked_after_cancel = 0;
    @SerializedName("ride_type")
    @Expose
    private Integer rideType;
    @SerializedName("gps_lock_status")
    @Expose
    private Integer gpsLockStatus;
    @SerializedName("tip_amount")
    @Expose
    private Integer tipAmount;
    @SerializedName("region_id")
    @Expose
    private Integer regionId;
    @SerializedName("final_settled_fare")
    @Expose
    private Double finalSettledFare;
    @SerializedName("encrypted")
    @Expose
    private Double encrypted;
    @SerializedName("currentTime")
    @Expose
    private String currentTime;
    @SerializedName("operator_accept_time")
    @Expose
    private String operatorAcceptTime;
    @SerializedName("session_started")
    @Expose
    private Integer sessionStarted;

    @SerializedName("fare_interval")
    @Expose
    private Double fare_interval;

    @SerializedName("max_fare")
    @Expose
    private Double max_fare;

    @SerializedName("min_fare")
    @Expose
    private Double min_fare;

    @SerializedName("customer_vat")
    @Expose
    private Integer customer_vat;



    @SerializedName("payment_description")
    @Expose
    private String payment_description;

    @SerializedName("customer_ride_warning")
    @Expose
    private String customer_ride_warning;


    @SerializedName("activeBids")
    @Expose
    private List<ActiveBid> activeBids;

    @SerializedName("slot_matched")
    @Expose
    private Integer slot_matched;

    @SerializedName("slot_hour")
    @Expose
    private Double slot_hour;

    public Integer getSlot_matched() {
        return slot_matched;
    }

    public void setSlot_matched(Integer slot_matched) {
        this.slot_matched = slot_matched;
    }

    public Double getSlot_hour() {
        return slot_hour;
    }

    public void setSlot_hour(Double slot_hour) {
        this.slot_hour = slot_hour;
    }

    public String getCustomer_ride_warning() {
        return customer_ride_warning;
    }

    public void setCustomer_ride_warning(String customer_ride_warning) {
        this.customer_ride_warning = customer_ride_warning;
    }

    public String getPayment_description() {
        return payment_description;
    }

    public void setPayment_description(String payment_description) {
        this.payment_description = payment_description;
    }

    public List<ActiveBid> getActiveBids() {
        return activeBids;
    }

    public void setActiveBids(List<ActiveBid> activeBids) {
        this.activeBids = activeBids;
    }

    public Integer getCustomer_vat() {
        return customer_vat;
    }

    public void setCustomer_vat(Integer customer_vat) {
        this.customer_vat = customer_vat;
    }

    public Double getFare_interval() {
        return fare_interval;
    }

    public void setFare_interval(Double fare_interval) {
        this.fare_interval = fare_interval;
    }

    public Double getMax_fare() {
        return max_fare;
    }

    public void setMax_fare(Double max_fare) {
        this.max_fare = max_fare;
    }

    public Double getMin_fare() {
        return min_fare;
    }

    public void setMin_fare(Double min_fare) {
        this.min_fare = min_fare;
    }



    public String getLog() {
        return log;
    }

    public void setLog(String log) {
        this.log = log;
    }

    public Integer getSessionId() {
        return sessionId;
    }

    public void setSessionId(Integer sessionId) {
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

    public String getPickupLocationAddress() {
        return pickupLocationAddress;
    }

    public void setPickupLocationAddress(String pickupLocationAddress) {
        this.pickupLocationAddress = pickupLocationAddress;
    }

    public Double getOpDropLatitude() {
        return opDropLatitude;
    }

    public void setOpDropLatitude(Double opDropLatitude) {
        this.opDropLatitude = opDropLatitude;
    }

    public Double getOpDropLongitude() {
        return opDropLongitude;
    }

    public void setOpDropLongitude(Double opDropLongitude) {
        this.opDropLongitude = opDropLongitude;
    }

    public Double getEncrypted() {
        return encrypted;
    }

    public void setEncrypted(Double encrypted) {
        this.encrypted = encrypted;
    }

    public String getDropLocationAddress() {
        return dropLocationAddress;
    }

    public void setDropLocationAddress(String dropLocationAddress) {
        this.dropLocationAddress = dropLocationAddress;
    }

    public Integer getPreferredPaymentMode() {
        return preferredPaymentMode;
    }

    public void setPreferredPaymentMode(Integer preferredPaymentMode) {
        this.preferredPaymentMode = preferredPaymentMode;
    }

    public Integer getIsPooled() {
        return isPooled;
    }

    public void setIsPooled(Integer isPooled) {
        this.isPooled = isPooled;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public List<Object> getBids() {
        return bids;
    }

    public void setBids(List<Object> bids) {
        this.bids = bids;
    }

    public String getEmergencyNo() {
        return emergencyNo;
    }

    public void setEmergencyNo(String emergencyNo) {
        this.emergencyNo = emergencyNo;
    }

    public Integer getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Integer operatorId) {
        this.operatorId = operatorId;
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

    public Integer getRideType() {
        return rideType;
    }

    public void setRideType(Integer rideType) {
        this.rideType = rideType;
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

    public Integer getRegionId() {
        return regionId;
    }

    public void setRegionId(Integer regionId) {
        this.regionId = regionId;
    }

    public Double getFinalSettledFare() {
        return finalSettledFare;
    }

    public void setFinalSettledFare(Double finalSettledFare) {
        this.finalSettledFare = finalSettledFare;
    }

    public String getCurrentTime() {
        return currentTime;
    }

    public void setCurrentTime(String currentTime) {
        this.currentTime = currentTime;
    }

    public String getOperatorAcceptTime() {
        return operatorAcceptTime;
    }

    public void setOperatorAcceptTime(String operatorAcceptTime) {
        this.operatorAcceptTime = operatorAcceptTime;
    }

    public Integer getSessionStarted() {
        return sessionStarted;
    }

    public void setSessionStarted(Integer sessionStarted) {
        this.sessionStarted = sessionStarted;
    }


    public LastRide getLastRide() {
        return lastRide;
    }

    public void setLastRide(LastRide lastRide) {
        this.lastRide = lastRide;
    }

    public Integer getFlag() {
        return flag;
    }

    public void setFlag(Integer flag) {
        this.flag = flag;
    }

    public List<LastEngagementInfo> getLastEngagementInfo() {
        return lastEngagementInfo;
    }

    public void setLastEngagementInfo(List<LastEngagementInfo> lastEngagementInfo) {
        this.lastEngagementInfo = lastEngagementInfo;
    }

    public Integer getRebooked_after_cancel() {
        return rebooked_after_cancel;
    }

    public void setRebooked_after_cancel(Integer rebooked_after_cancel) {
        this.rebooked_after_cancel = rebooked_after_cancel;
    }
}
