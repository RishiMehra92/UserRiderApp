package com.inride.client.Models.regionfare;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Region {

    @SerializedName("region_id")
    @Expose
    private Integer regionId;
    @SerializedName("region_name")
    @Expose
    private String regionName;
    @SerializedName("bidding_structure")
    @Expose
    private String bidding_structure;
    @SerializedName("vehicle_type")
    @Expose
    private Integer vehicleType;
    @SerializedName("images")
    @Expose
    private Images images;
    @SerializedName("max_people")
    @Expose
    private Integer maxPeople;
    @SerializedName("vehicle_tax")
    @Expose
    private Integer vehicleTax;
    @SerializedName("fareRange")
    @Expose
    private Integer fareRange;
    @SerializedName("promo_range_fare")
    @Expose
    private Integer promoRangeFare;
    @SerializedName("fare_interval")
    @Expose
    private Double fareInterval;
    @SerializedName("fare")
    @Expose
    private Integer fare=0;
    @SerializedName("max_fare")
    @Expose
    private Integer maxFare;
    @SerializedName("min_fare")
    @Expose
    private Double minFare;
    @SerializedName("rideDistance")
    @Expose
    private Double rideDistance;
    @SerializedName("rideTime")
    @Expose
    private Integer rideTime;

    @SerializedName("nearestDriverEta")
    @Expose
    private Integer nearestDriverEta;

    @SerializedName("cancellation_charges")
    @Expose
    private Integer cancellation_charges=0;

    @SerializedName("cancel_threshold_time")
    @Expose
    private Integer cancel_threshold_time = 0;

    @SerializedName("banner_image")
    @Expose
    private String banner_image;

    @SerializedName("promo_applied")
    @Expose
    private int promo_applied;

    @SerializedName("after_promo_fare")
    @Expose
    private Double after_promo_fare;

    public int getPromo_applied() {
        return promo_applied = 0;
    }

    public void setPromo_applied(int promo_applied) {
        this.promo_applied = promo_applied;
    }

    public Double getAfter_promo_fare() {
        return after_promo_fare;
    }

    public void setAfter_promo_fare(Double after_promo_fare) {
        this.after_promo_fare = after_promo_fare;
    }

    public String getBanner_image() {
        return banner_image;
    }

    public void setBanner_image(String banner_image) {
        this.banner_image = banner_image;
    }

    public Integer getCancellation_charges() {
        return cancellation_charges;
    }

    public void setCancellation_charges(Integer cancellation_charges) {
        this.cancellation_charges = cancellation_charges;
    }

    public Integer getCancel_threshold_time() {
        return cancel_threshold_time;
    }

    public void setCancel_threshold_time(Integer cancel_threshold_time) {
        this.cancel_threshold_time = cancel_threshold_time;
    }

    private boolean isSelected = false;
    private boolean busy = false;

    public boolean getBusy() {
        return busy;
    }

    public void setBusy(boolean busy) {
        this.busy = busy;
    }

    public Integer getNearestDriverEta() {
        return nearestDriverEta;
    }

    public void setNearestDriverEta(Integer nearestDriverEta) {
        this.nearestDriverEta = nearestDriverEta;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

    public Integer getRegionId() {
        return regionId;
    }

    public void setRegionId(Integer regionId) {
        this.regionId = regionId;
    }

    public String getRegionName() {
        return regionName;
    }

    public void setRegionName(String regionName) {
        this.regionName = regionName;
    }

    public Integer getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(Integer vehicleType) {
        this.vehicleType = vehicleType;
    }

    public Images getImages() {
        return images;
    }

    public void setImages(Images images) {
        this.images = images;
    }

    public Integer getMaxPeople() {
        return maxPeople;
    }

    public void setMaxPeople(Integer maxPeople) {
        this.maxPeople = maxPeople;
    }

    public Integer getVehicleTax() {
        return vehicleTax;
    }

    public void setVehicleTax(Integer vehicleTax) {
        this.vehicleTax = vehicleTax;
    }

    public Integer getFareRange() {
        return fareRange;
    }

    public void setFareRange(Integer fareRange) {
        this.fareRange = fareRange;
    }

    public Integer getPromoRangeFare() {
        return promoRangeFare;
    }

    public void setPromoRangeFare(Integer promoRangeFare) {
        this.promoRangeFare = promoRangeFare;
    }

    public Double getFareInterval() {
        return fareInterval;
    }

    public void setFareInterval(Double fareInterval) {
        this.fareInterval = fareInterval;
    }

    public Integer getFare() {
        return fare;
    }

    public void setFare(Integer fare) {
        this.fare = fare;
    }

    public Integer getMaxFare() {
        return maxFare;
    }

    public void setMaxFare(Integer maxFare) {
        this.maxFare = maxFare;
    }

    public Double getMinFare() {
        return minFare;
    }

    public void setMinFare(Double minFare) {
        this.minFare = minFare;
    }

    public Double getRideDistance() {
        return rideDistance;
    }

    public void setRideDistance(Double rideDistance) {
        this.rideDistance = rideDistance;
    }

    public Integer getRideTime() {
        return rideTime;
    }

    public void setRideTime(Integer rideTime) {
        this.rideTime = rideTime;
    }

    public String getBidding_structure() {
        return bidding_structure;
    }

    public void setBidding_structure(String bidding_structure) {
        this.bidding_structure = bidding_structure;
    }
}