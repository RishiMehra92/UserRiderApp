package com.inride.client.domain.models.regionfare;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;

public class Region implements Serializable {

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
    private int promo_applied = 0;

    @SerializedName("after_promo_fare")
    @Expose
    private Double after_promo_fare;


    @SerializedName("houry_fare_text")
    @Expose
    private String houry_fare_text;

    @SerializedName("max_houry_error_message")
    @Expose
    private String max_houry_error_message;

    @SerializedName("houry_fare_desc")
    @Expose
    private String houry_fare_desc;


    @SerializedName("image_detail_banner")
    @Expose
    private String image_detail_banner;

    @SerializedName("image_detail_banner_hourly")
    @Expose
    private String image_detail_banner_hourly;

    @SerializedName("image_houry")
    @Expose
    private String image_houry;

    @SerializedName("popup_heading_top")
    @Expose
    private String popup_heading_top;

    @SerializedName("popup_heading_top_houry")
    @Expose
    private String popup_heading_top_houry;

    @SerializedName("popup_heading_buttom")
    @Expose
    private String popup_heading_buttom;

    @SerializedName("popup_heading_buttom_houry")
    @Expose
    private String popup_heading_buttom_houry;

    @SerializedName("region_desc")
    @Expose
    private String region_desc;

    @SerializedName("region_detail")
    @Expose
    private List<RegionDetail> region_detail;

    @SerializedName("slot_matched")
    @Expose
    private Integer slot_matched;

     private Integer selected_slot_matched;
     private String slot_hour;
    private String slot_fare;

    // Transient display fields for Compose UI (not serialized)
    private transient String hourlyFareText;
    private transient String hourlyTimeDisplay;
    private transient String hourlyDescText;

    public Integer getSelected_slot_matched() {
        return selected_slot_matched;
    }

    public void setSelected_slot_matched(Integer selected_slot_matched) {
        this.selected_slot_matched = selected_slot_matched;
    }

    public String getRegion_desc() {
        return region_desc;
    }

    public void setRegion_desc(String region_desc) {
        this.region_desc = region_desc;
    }

    public String getImage_detail_banner() {
        return image_detail_banner;
    }

    public void setImage_detail_banner(String image_detail_banner) {
        this.image_detail_banner = image_detail_banner;
    }

    public String getImage_detail_banner_hourly() {
        return image_detail_banner_hourly;
    }

    public void setImage_detail_banner_hourly(String image_detail_banner_hourly) {
        this.image_detail_banner_hourly = image_detail_banner_hourly;
    }

    public String getImage_houry() {
        return image_houry;
    }

    public void setImage_houry(String image_houry) {
        this.image_houry = image_houry;
    }

    public String getPopup_heading_top() {
        return popup_heading_top;
    }

    public void setPopup_heading_top(String popup_heading_top) {
        this.popup_heading_top = popup_heading_top;
    }

    public String getPopup_heading_top_houry() {
        return popup_heading_top_houry;
    }

    public void setPopup_heading_top_houry(String popup_heading_top_houry) {
        this.popup_heading_top_houry = popup_heading_top_houry;
    }

    public String getPopup_heading_buttom() {
        return popup_heading_buttom;
    }

    public void setPopup_heading_buttom(String popup_heading_buttom) {
        this.popup_heading_buttom = popup_heading_buttom;
    }

    public String getPopup_heading_buttom_houry() {
        return popup_heading_buttom_houry;
    }

    public void setPopup_heading_buttom_houry(String popup_heading_buttom_houry) {
        this.popup_heading_buttom_houry = popup_heading_buttom_houry;
    }

    public List<RegionDetail> getRegion_detail() {
        return region_detail;
    }

    public void setRegion_detail(List<RegionDetail> region_detail) {
        this.region_detail = region_detail;
    }

    public String getSlot_fare() {
        return slot_fare;
    }

    public void setSlot_fare(String slot_fare) {
        this.slot_fare = slot_fare;
    }

    public String getSlot_hour() {
        return slot_hour;
    }

    public void setSlot_hour(String slot_hour) {
        this.slot_hour = slot_hour;
    }

    public String getHourlyFareText() {
        return hourlyFareText;
    }

    public void setHourlyFareText(String hourlyFareText) {
        this.hourlyFareText = hourlyFareText;
    }

    public String getHourlyTimeDisplay() {
        return hourlyTimeDisplay;
    }

    public void setHourlyTimeDisplay(String hourlyTimeDisplay) {
        this.hourlyTimeDisplay = hourlyTimeDisplay;
    }

    public String getHourlyDescText() {
        return hourlyDescText;
    }

    public void setHourlyDescText(String hourlyDescText) {
        this.hourlyDescText = hourlyDescText;
    }

    public String getMax_houry_error_message() {
        return max_houry_error_message;
    }

    public void setMax_houry_error_message(String max_houry_error_message) {
        this.max_houry_error_message = max_houry_error_message;
    }

    public String getHoury_fare_text() {
        return houry_fare_text;
    }

    public void setHoury_fare_text(String houry_fare_text) {
        this.houry_fare_text = houry_fare_text;
    }


    public String getHoury_fare_desc() {
        return houry_fare_desc;
    }

    public void setHoury_fare_desc(String houry_fare_desc) {
        this.houry_fare_desc = houry_fare_desc;
    }

    public Integer getSlot_matched() {
        return slot_matched;
    }

    public void setSlot_matched(Integer slot_matched) {
        this.slot_matched = slot_matched;
    }

    public boolean isBusy() {
        return busy;
    }

    public int getPromo_applied() {
        return promo_applied;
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
    private boolean isHourly = false;

    private int hourlyPos = 0;
    private int isIncreaseDec = -1;

    public int getIsIncreaseDec() {
        return isIncreaseDec;
    }

    public void setIsIncreaseDec(int isIncreaseDec) {
        this.isIncreaseDec = isIncreaseDec;
    }

    public int getHourlyPos() {
        return hourlyPos;
    }

    public void setHourlyPos(int hourlyPos) {
        this.hourlyPos = hourlyPos;
    }

    public boolean isHourly() {
        return isHourly;
    }

    public void setHourly(boolean hourly) {
        isHourly = hourly;
    }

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