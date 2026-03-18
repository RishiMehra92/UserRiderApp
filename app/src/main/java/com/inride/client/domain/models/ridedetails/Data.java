package com.inride.client.domain.models.ridedetails;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Data {

    @SerializedName("pickup_location_address")
    @Expose
    private String pickupAddress;
    @SerializedName("drop_location_address")
    @Expose
    private String dropAddress;
    @SerializedName("ride_type")
    @Expose
    private Integer rideType;
    @SerializedName("manually_edited")
    @Expose
    private Integer manuallyEdited;
    @SerializedName("vehicle_type")
    @Expose
    private Integer vehicleType;
    @SerializedName("driver_id")
    @Expose
    private Integer driverId;
    @SerializedName("distance")
    @Expose
    private Integer distance;
    @SerializedName("wait_time")
    @Expose
    private Integer waitTime;
    @SerializedName("is_cancelled_ride")
    @Expose
    private Integer isCancelledRide;
    @SerializedName("ride_time")
    @Expose
    private Integer rideTime;
    @SerializedName("amount")
    @Expose
    private Integer amount;
    @SerializedName("autos_status")
    @Expose
    private Integer autosStatus;
    @SerializedName("created_at")
    @Expose
    private String createdAt;
    @SerializedName("product_type")
    @Expose
    private Integer productType;
    @SerializedName("autos_status_color")
    @Expose
    private String autosStatusColor;
    @SerializedName("autos_status_text")
    @Expose
    private String autosStatusText;
    @SerializedName("customer_fare_factor")
    @Expose
    private Integer customerFareFactor;
    @SerializedName("cancellation_charges")
    @Expose
    private Integer cancellationCharges;
    @SerializedName("date")
    @Expose
    private String date;

    @SerializedName("driver_image")
    @Expose
    private String driver_image;

    @SerializedName("driver_name")
    @Expose
    private String driver_name;
    @SerializedName("is_rated_before")
    @Expose
    private Integer isRatedBefore;
    @SerializedName("engagement_id")
    @Expose
    private Integer engagementId;
    @SerializedName("user_id")
    @Expose
    private Integer userId;
    @SerializedName("currency")
    @Expose
    private String currency;
    @SerializedName("distance_unit")
    @Expose
    private String distanceUnit;
    @SerializedName("utc_offset")
    @Expose
    private String utcOffset;
    @SerializedName("pickup_latitude")
    @Expose
    private Double pickupLatitude;
    @SerializedName("pickup_longitude")
    @Expose
    private Double pickupLongitude;
    @SerializedName("drop_latitude")
    @Expose
    private Double dropLatitude;
    @SerializedName("drop_longitude")
    @Expose
    private Double dropLongitude;

    @SerializedName("request_latitude")
    @Expose
    private Double request_latitude;
    @SerializedName("request_longitude")
    @Expose
    private Double request_longitude;


    @SerializedName("op_drop_latitude")
    @Expose
    private Double op_drop_latitude;
    @SerializedName("op_drop_longitude")
    @Expose
    private Double op_drop_longitude;


    @SerializedName("driver_rating")
    @Expose
    private Integer driverRating;
    @SerializedName("currency_symbol")
    @Expose
    private String currencySymbol;
    @SerializedName("request_received_on")
    @Expose
    private String requestReceivedOn;
    @SerializedName("dateV2")
    @Expose
    private String dateV2;
    @SerializedName("history_icon")
    @Expose
    private String historyIcon;

    @SerializedName("last_message_on")
    @Expose
    private String last_message_on;

    @SerializedName("message")
    @Expose
    private String message;

    @SerializedName("ticket_status")
    @Expose
    private Integer ticket_status;


    @SerializedName("drop_time")
    @Expose
    private String drop_time;

    @SerializedName("pickup_time")
    @Expose
    private String pickup_time;


    @SerializedName("invoice_url")
    @Expose
    private String invoice_url;


    @SerializedName("paymentList")
    @Expose
    private List<Payment> paymentList;


    public List<Payment> getPaymentList() {
        return paymentList;
    }

    public void setPaymentList(List<Payment> paymentList) {
        this.paymentList = paymentList;
    }


    public String getInvoice_url() {
        return invoice_url;
    }

    public void setInvoice_url(String invoice_url) {
        this.invoice_url = invoice_url;
    }

    public String getPickupAddress() {
        return pickupAddress;
    }

    public void setPickupAddress(String pickupAddress) {
        this.pickupAddress = pickupAddress;
    }

    public String getDropAddress() {
        return dropAddress;
    }

    public void setDropAddress(String dropAddress) {
        this.dropAddress = dropAddress;
    }

    public Integer getRideType() {
        return rideType;
    }

    public void setRideType(Integer rideType) {
        this.rideType = rideType;
    }

    public Integer getManuallyEdited() {
        return manuallyEdited;
    }

    public void setManuallyEdited(Integer manuallyEdited) {
        this.manuallyEdited = manuallyEdited;
    }

    public Integer getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(Integer vehicleType) {
        this.vehicleType = vehicleType;
    }

    public Integer getDriverId() {
        return driverId;
    }

    public void setDriverId(Integer driverId) {
        this.driverId = driverId;
    }

    public Integer getDistance() {
        return distance;
    }

    public void setDistance(Integer distance) {
        this.distance = distance;
    }

    public Integer getWaitTime() {
        return waitTime;
    }

    public void setWaitTime(Integer waitTime) {
        this.waitTime = waitTime;
    }

    public Integer getIsCancelledRide() {
        return isCancelledRide;
    }

    public void setIsCancelledRide(Integer isCancelledRide) {
        this.isCancelledRide = isCancelledRide;
    }

    public Integer getRideTime() {
        return rideTime;
    }

    public void setRideTime(Integer rideTime) {
        this.rideTime = rideTime;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public Integer getAutosStatus() {
        return autosStatus;
    }

    public void setAutosStatus(Integer autosStatus) {
        this.autosStatus = autosStatus;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public Integer getProductType() {
        return productType;
    }

    public void setProductType(Integer productType) {
        this.productType = productType;
    }

    public String getAutosStatusColor() {
        return autosStatusColor;
    }

    public void setAutosStatusColor(String autosStatusColor) {
        this.autosStatusColor = autosStatusColor;
    }

    public String getAutosStatusText() {
        return autosStatusText;
    }

    public void setAutosStatusText(String autosStatusText) {
        this.autosStatusText = autosStatusText;
    }

    public Integer getCustomerFareFactor() {
        return customerFareFactor;
    }

    public void setCustomerFareFactor(Integer customerFareFactor) {
        this.customerFareFactor = customerFareFactor;
    }

    public Integer getCancellationCharges() {
        return cancellationCharges;
    }

    public void setCancellationCharges(Integer cancellationCharges) {
        this.cancellationCharges = cancellationCharges;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public Integer getIsRatedBefore() {
        return isRatedBefore;
    }

    public void setIsRatedBefore(Integer isRatedBefore) {
        this.isRatedBefore = isRatedBefore;
    }

    public Integer getEngagementId() {
        return engagementId;
    }

    public void setEngagementId(Integer engagementId) {
        this.engagementId = engagementId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getDistanceUnit() {
        return distanceUnit;
    }

    public void setDistanceUnit(String distanceUnit) {
        this.distanceUnit = distanceUnit;
    }

    public String getUtcOffset() {
        return utcOffset;
    }

    public void setUtcOffset(String utcOffset) {
        this.utcOffset = utcOffset;
    }

    public Double getPickupLatitude() {
        return pickupLatitude;
    }

    public void setPickupLatitude(Double pickupLatitude) {
        this.pickupLatitude = pickupLatitude;
    }

    public Double getPickupLongitude() {
        return pickupLongitude;
    }

    public void setPickupLongitude(Double pickupLongitude) {
        this.pickupLongitude = pickupLongitude;
    }

    public Double getDropLatitude() {
        return dropLatitude;
    }

    public void setDropLatitude(Double dropLatitude) {
        this.dropLatitude = dropLatitude;
    }

    public Double getDropLongitude() {
        return dropLongitude;
    }

    public void setDropLongitude(Double dropLongitude) {
        this.dropLongitude = dropLongitude;
    }

    public Integer getDriverRating() {
        return driverRating;
    }

    public void setDriverRating(Integer driverRating) {
        this.driverRating = driverRating;
    }

    public String getCurrencySymbol() {
        return currencySymbol;
    }

    public void setCurrencySymbol(String currencySymbol) {
        this.currencySymbol = currencySymbol;
    }

    public String getRequestReceivedOn() {
        return requestReceivedOn;
    }

    public void setRequestReceivedOn(String requestReceivedOn) {
        this.requestReceivedOn = requestReceivedOn;
    }

    public String getDateV2() {
        return dateV2;
    }

    public void setDateV2(String dateV2) {
        this.dateV2 = dateV2;
    }

    public String getHistoryIcon() {
        return historyIcon;
    }

    public void setHistoryIcon(String historyIcon) {
        this.historyIcon = historyIcon;
    }


    public String getDriver_image() {
        return driver_image;
    }

    public void setDriver_image(String driver_image) {
        this.driver_image = driver_image;
    }

    public String getDriver_name() {
        return driver_name;
    }

    public void setDriver_name(String driver_name) {
        this.driver_name = driver_name;
    }

    public String getDrop_time() {
        return drop_time;
    }

    public void setDrop_time(String drop_time) {
        this.drop_time = drop_time;
    }

    public String getPickup_time() {
        return pickup_time;
    }

    public void setPickup_time(String pickup_time) {
        this.pickup_time = pickup_time;
    }


    public Double getRequest_latitude() {
        return request_latitude;
    }

    public void setRequest_latitude(Double request_latitude) {
        this.request_latitude = request_latitude;
    }

    public Double getRequest_longitude() {
        return request_longitude;
    }

    public void setRequest_longitude(Double request_longitude) {
        this.request_longitude = request_longitude;
    }

    public Double getOp_drop_latitude() {
        return op_drop_latitude;
    }

    public void setOp_drop_latitude(Double op_drop_latitude) {
        this.op_drop_latitude = op_drop_latitude;
    }

    public Double getOp_drop_longitude() {
        return op_drop_longitude;
    }

    public void setOp_drop_longitude(Double op_drop_longitude) {
        this.op_drop_longitude = op_drop_longitude;
    }

    public String getLast_message_on() {
        return last_message_on;
    }

    public void setLast_message_on(String last_message_on) {
        this.last_message_on = last_message_on;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getTicket_status() {
        return ticket_status;
    }

    public void setTicket_status(Integer ticket_status) {
        this.ticket_status = ticket_status;
    }
}