
package com.inride.android.NewSchedule;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Data {

    @SerializedName("pickup_id")
    @Expose
    private Integer pickupId;
    @SerializedName("latitude")
    @Expose
    private Double latitude;
    @SerializedName("longitude")
    @Expose
    private Double longitude;
    @SerializedName("op_drop_latitude")
    @Expose
    private Double opDropLatitude;
    @SerializedName("op_drop_longitude")
    @Expose
    private Double opDropLongitude;
    @SerializedName("preferred_payment_mode")
    @Expose
    private Integer preferredPaymentMode;
    @SerializedName("pickup_location_address")
    @Expose
    private String pickupLocationAddress;
    @SerializedName("drop_location_address")
    @Expose
    private String dropLocationAddress;
    @SerializedName("pickup_time")
    @Expose
    private String pickupTime;
    @SerializedName("status")
    @Expose
    private Integer status;
    @SerializedName("modifiable")
    @Expose
    private Integer modifiable;
    @SerializedName("vehicle_name")
    @Expose
    private String vehicleName;
    @SerializedName("ride_type")
    @Expose
    private Integer rideType;
    @SerializedName("scheduled_icon")
    @Expose
    private String scheduledIcon;

    public Integer getPickupId() {
        return pickupId;
    }

    public void setPickupId(Integer pickupId) {
        this.pickupId = pickupId;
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

    public Integer getPreferredPaymentMode() {
        return preferredPaymentMode;
    }

    public void setPreferredPaymentMode(Integer preferredPaymentMode) {
        this.preferredPaymentMode = preferredPaymentMode;
    }

    public String getPickupLocationAddress() {
        return pickupLocationAddress;
    }

    public void setPickupLocationAddress(String pickupLocationAddress) {
        this.pickupLocationAddress = pickupLocationAddress;
    }

    public String getDropLocationAddress() {
        return dropLocationAddress;
    }

    public void setDropLocationAddress(String dropLocationAddress) {
        this.dropLocationAddress = dropLocationAddress;
    }

    public String getPickupTime() {
        return pickupTime;
    }

    public void setPickupTime(String pickupTime) {
        this.pickupTime = pickupTime;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getModifiable() {
        return modifiable;
    }

    public void setModifiable(Integer modifiable) {
        this.modifiable = modifiable;
    }

    public String getVehicleName() {
        return vehicleName;
    }

    public void setVehicleName(String vehicleName) {
        this.vehicleName = vehicleName;
    }

    public Integer getRideType() {
        return rideType;
    }

    public void setRideType(Integer rideType) {
        this.rideType = rideType;
    }

    public String getScheduledIcon() {
        return scheduledIcon;
    }

    public void setScheduledIcon(String scheduledIcon) {
        this.scheduledIcon = scheduledIcon;
    }

}
