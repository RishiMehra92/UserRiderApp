package com.inride.client.data.remote.response.finddriver;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class FareStructure {

@SerializedName("fare_fixed")
@Expose
private Double fareFixed;
@SerializedName("fare_per_km")
@Expose
private Double farePerKm;
@SerializedName("fare_threshold_distance")
@Expose
private Double fareThresholdDistance;
@SerializedName("fare_per_km_threshold_distance")
@Expose
private Double farePerKmThresholdDistance;
@SerializedName("fare_per_km_after_threshold")
@Expose
private Double farePerKmAfterThreshold;
@SerializedName("fare_per_km_before_threshold")
@Expose
private Double farePerKmBeforeThreshold;
@SerializedName("fare_per_min")
@Expose
private Double farePerMin;
@SerializedName("fare_threshold_time")
@Expose
private Double fareThresholdTime;
@SerializedName("fare_per_waiting_min")
@Expose
private Double farePerWaitingMin;
@SerializedName("fare_threshold_waiting_time")
@Expose
private Double fareThresholdWaitingTime;
@SerializedName("start_time")
@Expose
private String startTime;
@SerializedName("end_time")
@Expose
private String endTime;
@SerializedName("vehicle_type")
@Expose
private Integer vehicleType;
@SerializedName("ride_type")
@Expose
private Double rideType;
@SerializedName("fare_minimum")
@Expose
private Double fareMinimum;
@SerializedName("operator_id")
@Expose
private Double operatorId;
@SerializedName("fare_per_baggage")
@Expose
private Double farePerBaggage;
@SerializedName("region_id")
@Expose
private Double regionId;
@SerializedName("fare_per_xmin")
@Expose
private Double farePerXmin;
@SerializedName("no_of_xmin")
@Expose
private Double noOfXmin;
@SerializedName("scheduled_ride_fare")
@Expose
private Double scheduledRideFare;
@SerializedName("display_base_fare")
@Expose
private String displayBaseFare;
@SerializedName("display_fare_text")
@Expose
private String displayFareText;

public Double getFareFixed() {
return fareFixed;
}

public void setFareFixed(Double fareFixed) {
this.fareFixed = fareFixed;
}

public Double getFarePerKm() {
return farePerKm;
}

public void setFarePerKm(Double farePerKm) {
this.farePerKm = farePerKm;
}

public Double getFareThresholdDistance() {
return fareThresholdDistance;
}

public void setFareThresholdDistance(Double fareThresholdDistance) {
this.fareThresholdDistance = fareThresholdDistance;
}

public Double getFarePerKmThresholdDistance() {
return farePerKmThresholdDistance;
}

public void setFarePerKmThresholdDistance(Double farePerKmThresholdDistance) {
this.farePerKmThresholdDistance = farePerKmThresholdDistance;
}

public Double getFarePerKmAfterThreshold() {
return farePerKmAfterThreshold;
}

public void setFarePerKmAfterThreshold(Double farePerKmAfterThreshold) {
this.farePerKmAfterThreshold = farePerKmAfterThreshold;
}

public Double getFarePerKmBeforeThreshold() {
return farePerKmBeforeThreshold;
}

public void setFarePerKmBeforeThreshold(Double farePerKmBeforeThreshold) {
this.farePerKmBeforeThreshold = farePerKmBeforeThreshold;
}

public Double getFarePerMin() {
return farePerMin;
}

public void setFarePerMin(Double farePerMin) {
this.farePerMin = farePerMin;
}

public Double getFareThresholdTime() {
return fareThresholdTime;
}

public void setFareThresholdTime(Double fareThresholdTime) {
this.fareThresholdTime = fareThresholdTime;
}

public Double getFarePerWaitingMin() {
return farePerWaitingMin;
}

public void setFarePerWaitingMin(Double farePerWaitingMin) {
this.farePerWaitingMin = farePerWaitingMin;
}

public Double getFareThresholdWaitingTime() {
return fareThresholdWaitingTime;
}

public void setFareThresholdWaitingTime(Double fareThresholdWaitingTime) {
this.fareThresholdWaitingTime = fareThresholdWaitingTime;
}

public String getStartTime() {
return startTime;
}

public void setStartTime(String startTime) {
this.startTime = startTime;
}

public String getEndTime() {
return endTime;
}

public void setEndTime(String endTime) {
this.endTime = endTime;
}

public Integer getVehicleType() {
return vehicleType;
}

public void setVehicleType(Integer vehicleType) {
this.vehicleType = vehicleType;
}

public Double getRideType() {
return rideType;
}

public void setRideType(Double rideType) {
this.rideType = rideType;
}

public Double getFareMinimum() {
return fareMinimum;
}

public void setFareMinimum(Double fareMinimum) {
this.fareMinimum = fareMinimum;
}

public Double getOperatorId() {
return operatorId;
}

public void setOperatorId(Double operatorId) {
this.operatorId = operatorId;
}

public Double getFarePerBaggage() {
return farePerBaggage;
}

public void setFarePerBaggage(Double farePerBaggage) {
this.farePerBaggage = farePerBaggage;
}

public Double getRegionId() {
return regionId;
}

public void setRegionId(Double regionId) {
this.regionId = regionId;
}

public Double getFarePerXmin() {
return farePerXmin;
}

public void setFarePerXmin(Double farePerXmin) {
this.farePerXmin = farePerXmin;
}

public Double getNoOfXmin() {
return noOfXmin;
}

public void setNoOfXmin(Double noOfXmin) {
this.noOfXmin = noOfXmin;
}

public Double getScheduledRideFare() {
return scheduledRideFare;
}

public void setScheduledRideFare(Double scheduledRideFare) {
this.scheduledRideFare = scheduledRideFare;
}

public String getDisplayBaseFare() {
return displayBaseFare;
}

public void setDisplayBaseFare(String displayBaseFare) {
this.displayBaseFare = displayBaseFare;
}

public String getDisplayFareText() {
return displayFareText;
}

public void setDisplayFareText(String displayFareText) {
this.displayFareText = displayFareText;
}

}