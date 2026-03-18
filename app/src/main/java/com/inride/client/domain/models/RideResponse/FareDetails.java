
package com.inride.client.domain.models.RideResponse;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class FareDetails {

    @SerializedName("id")
    @Expose
    private Integer id;
    @SerializedName("fare_fixed")
    @Expose
    private Integer fareFixed;
    @SerializedName("fare_per_km")
    @Expose
    private Double farePerKm;
    @SerializedName("fare_threshold_distance")
    @Expose
    private Integer fareThresholdDistance;
    @SerializedName("fare_per_km_threshold_distance")
    @Expose
    private Integer farePerKmThresholdDistance;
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
    private Integer fareThresholdTime;
    @SerializedName("night_fare_applicable")
    @Expose
    private Integer nightFareApplicable;
    @SerializedName("fare_per_waiting_min")
    @Expose
    private Double farePerWaitingMin;
    @SerializedName("fare_threshold_waiting_time")
    @Expose
    private Integer fareThresholdWaitingTime;
    @SerializedName("type")
    @Expose
    private Integer type;
    @SerializedName("accept_subsidy_threshold_distance")
    @Expose
    private Integer acceptSubsidyThresholdDistance;
    @SerializedName("accept_subsidy_before_threshold")
    @Expose
    private Integer acceptSubsidyBeforeThreshold;
    @SerializedName("accept_subsidy_after_threshold")
    @Expose
    private Integer acceptSubsidyAfterThreshold;
    @SerializedName("fare_minimum")
    @Expose
    private Double fareMinimum;
    @SerializedName("accept_subsidy_threshold_time")
    @Expose
    private Integer acceptSubsidyThresholdTime;
    @SerializedName("accept_subsidy_per_min")
    @Expose
    private Integer acceptSubsidyPerMin;
    @SerializedName("cancellation_charges")
    @Expose
    private Double cancellationCharges;
    @SerializedName("cancel_threshold_distance")
    @Expose
    private Integer cancelThresholdDistance;
    @SerializedName("cancel_threshold_time")
    @Expose
    private Integer cancelThresholdTime;
    @SerializedName("fare_per_baggage")
    @Expose
    private Integer farePerBaggage;
    @SerializedName("tax_percentage")
    @Expose
    private Integer taxPercentage;
    @SerializedName("fixed_tax_value")
    @Expose
    private Integer fixedTaxValue;
    @SerializedName("fare_per_xmin")
    @Expose
    private Integer farePerXmin;
    @SerializedName("no_of_xmin")
    @Expose
    private Integer noOfXmin;
    @SerializedName("cancellation_charges_after_driver_arrival")
    @Expose
    private Integer cancellationChargesAfterDriverArrival;
    @SerializedName("driver_wait_time_after_arrival")
    @Expose
    private Integer driverWaitTimeAfterArrival;
    @SerializedName("scheduled_ride_fare")
    @Expose
    private Integer scheduledRideFare;
    @SerializedName("cancellation_subsidy_after_driver_arrival")
    @Expose
    private Object cancellationSubsidyAfterDriverArrival;
    @SerializedName("display_base_fare")
    @Expose
    private String displayBaseFare;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getFareFixed() {
        return fareFixed;
    }

    public void setFareFixed(Integer fareFixed) {
        this.fareFixed = fareFixed;
    }

    public Double getFarePerKm() {
        return farePerKm;
    }

    public void setFarePerKm(Double farePerKm) {
        this.farePerKm = farePerKm;
    }

    public Integer getFareThresholdDistance() {
        return fareThresholdDistance;
    }

    public void setFareThresholdDistance(Integer fareThresholdDistance) {
        this.fareThresholdDistance = fareThresholdDistance;
    }

    public Integer getFarePerKmThresholdDistance() {
        return farePerKmThresholdDistance;
    }

    public void setFarePerKmThresholdDistance(Integer farePerKmThresholdDistance) {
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

    public Integer getFareThresholdTime() {
        return fareThresholdTime;
    }

    public void setFareThresholdTime(Integer fareThresholdTime) {
        this.fareThresholdTime = fareThresholdTime;
    }

    public Integer getNightFareApplicable() {
        return nightFareApplicable;
    }

    public void setNightFareApplicable(Integer nightFareApplicable) {
        this.nightFareApplicable = nightFareApplicable;
    }

    public Double getFarePerWaitingMin() {
        return farePerWaitingMin;
    }

    public void setFarePerWaitingMin(Double farePerWaitingMin) {
        this.farePerWaitingMin = farePerWaitingMin;
    }

    public Integer getFareThresholdWaitingTime() {
        return fareThresholdWaitingTime;
    }

    public void setFareThresholdWaitingTime(Integer fareThresholdWaitingTime) {
        this.fareThresholdWaitingTime = fareThresholdWaitingTime;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getAcceptSubsidyThresholdDistance() {
        return acceptSubsidyThresholdDistance;
    }

    public void setAcceptSubsidyThresholdDistance(Integer acceptSubsidyThresholdDistance) {
        this.acceptSubsidyThresholdDistance = acceptSubsidyThresholdDistance;
    }

    public Integer getAcceptSubsidyBeforeThreshold() {
        return acceptSubsidyBeforeThreshold;
    }

    public void setAcceptSubsidyBeforeThreshold(Integer acceptSubsidyBeforeThreshold) {
        this.acceptSubsidyBeforeThreshold = acceptSubsidyBeforeThreshold;
    }

    public Integer getAcceptSubsidyAfterThreshold() {
        return acceptSubsidyAfterThreshold;
    }

    public void setAcceptSubsidyAfterThreshold(Integer acceptSubsidyAfterThreshold) {
        this.acceptSubsidyAfterThreshold = acceptSubsidyAfterThreshold;
    }

    public Double getFareMinimum() {
        return fareMinimum;
    }

    public void setFareMinimum(Double fareMinimum) {
        this.fareMinimum = fareMinimum;
    }

    public Integer getAcceptSubsidyThresholdTime() {
        return acceptSubsidyThresholdTime;
    }

    public void setAcceptSubsidyThresholdTime(Integer acceptSubsidyThresholdTime) {
        this.acceptSubsidyThresholdTime = acceptSubsidyThresholdTime;
    }

    public Integer getAcceptSubsidyPerMin() {
        return acceptSubsidyPerMin;
    }

    public void setAcceptSubsidyPerMin(Integer acceptSubsidyPerMin) {
        this.acceptSubsidyPerMin = acceptSubsidyPerMin;
    }

    public Double getCancellationCharges() {
        return cancellationCharges;
    }

    public void setCancellationCharges(Double cancellationCharges) {
        this.cancellationCharges = cancellationCharges;
    }

    public Integer getCancelThresholdDistance() {
        return cancelThresholdDistance;
    }

    public void setCancelThresholdDistance(Integer cancelThresholdDistance) {
        this.cancelThresholdDistance = cancelThresholdDistance;
    }

    public Integer getCancelThresholdTime() {
        return cancelThresholdTime;
    }

    public void setCancelThresholdTime(Integer cancelThresholdTime) {
        this.cancelThresholdTime = cancelThresholdTime;
    }

    public Integer getFarePerBaggage() {
        return farePerBaggage;
    }

    public void setFarePerBaggage(Integer farePerBaggage) {
        this.farePerBaggage = farePerBaggage;
    }

    public Integer getTaxPercentage() {
        return taxPercentage;
    }

    public void setTaxPercentage(Integer taxPercentage) {
        this.taxPercentage = taxPercentage;
    }

    public Integer getFixedTaxValue() {
        return fixedTaxValue;
    }

    public void setFixedTaxValue(Integer fixedTaxValue) {
        this.fixedTaxValue = fixedTaxValue;
    }

    public Integer getFarePerXmin() {
        return farePerXmin;
    }

    public void setFarePerXmin(Integer farePerXmin) {
        this.farePerXmin = farePerXmin;
    }

    public Integer getNoOfXmin() {
        return noOfXmin;
    }

    public void setNoOfXmin(Integer noOfXmin) {
        this.noOfXmin = noOfXmin;
    }

    public Integer getCancellationChargesAfterDriverArrival() {
        return cancellationChargesAfterDriverArrival;
    }

    public void setCancellationChargesAfterDriverArrival(Integer cancellationChargesAfterDriverArrival) {
        this.cancellationChargesAfterDriverArrival = cancellationChargesAfterDriverArrival;
    }

    public Integer getDriverWaitTimeAfterArrival() {
        return driverWaitTimeAfterArrival;
    }

    public void setDriverWaitTimeAfterArrival(Integer driverWaitTimeAfterArrival) {
        this.driverWaitTimeAfterArrival = driverWaitTimeAfterArrival;
    }

    public Integer getScheduledRideFare() {
        return scheduledRideFare;
    }

    public void setScheduledRideFare(Integer scheduledRideFare) {
        this.scheduledRideFare = scheduledRideFare;
    }

    public Object getCancellationSubsidyAfterDriverArrival() {
        return cancellationSubsidyAfterDriverArrival;
    }

    public void setCancellationSubsidyAfterDriverArrival(Object cancellationSubsidyAfterDriverArrival) {
        this.cancellationSubsidyAfterDriverArrival = cancellationSubsidyAfterDriverArrival;
    }

    public String getDisplayBaseFare() {
        return displayBaseFare;
    }

    public void setDisplayBaseFare(String displayBaseFare) {
        this.displayBaseFare = displayBaseFare;
    }

}
