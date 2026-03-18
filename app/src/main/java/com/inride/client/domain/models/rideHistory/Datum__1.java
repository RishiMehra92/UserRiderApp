package com.inride.client.domain.models.rideHistory;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Datum__1 {

@SerializedName("engagement_id")
@Expose
private Integer engagementId;
@SerializedName("user_id")
@Expose
private Integer userId;
@SerializedName("pickup_location_address")
@Expose
private String pickupLocationAddress;
@SerializedName("drop_location_address")
@Expose
private String dropLocationAddress;
@SerializedName("manually_edited")
@Expose
private Integer manuallyEdited;
@SerializedName("driver_id")
@Expose
private Integer driverId;
@SerializedName("ride_type")
@Expose
private Double rideType;
@SerializedName("distance_travelled")
@Expose
private Double distanceTravelled;
@SerializedName("status")
@Expose
private Integer status;
@SerializedName("ride_time")
@Expose
private Double rideTime;
@SerializedName("drop_time")
@Expose
private String dropTime;
@SerializedName("wait_time")
@Expose
private Integer waitTime;
@SerializedName("accept_time")
@Expose
private String acceptTime;
@SerializedName("driver_rating")
@Expose
private Integer driverRating;
@SerializedName("vehicle_type")
@Expose
private Integer vehicleType;
@SerializedName("discount")
@Expose
private Integer discount;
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


@SerializedName("request_received_on")
@Expose
private String requestReceivedOn;
@SerializedName("created_at")
@Expose
private String createdAt;
@SerializedName("customer_fare_factor")
@Expose
private Integer customerFareFactor;
@SerializedName("session_id")
@Expose
private Integer sessionId;
@SerializedName("cancellation_charges")
@Expose
private Integer cancellationCharges;
@SerializedName("currency")
@Expose
private String currency;
@SerializedName("distance_unit")
@Expose
private String distanceUnit;
@SerializedName("utc_offset")
@Expose
private String utcOffset;
@SerializedName("currency_symbol")
@Expose
private String currencySymbol;
@SerializedName("driver_name")
@Expose
private String driverName;
@SerializedName("driver_image")
@Expose
private String driverImage;
@SerializedName("amount")
@Expose
private Double amount;
@SerializedName("pickup_time")
@Expose
private String pickupTime;
@SerializedName("status_text")
@Expose
private String statusText;
@SerializedName("dateV2")
@Expose
private String dateV2;
@SerializedName("distance")
@Expose
private Object distance;
@SerializedName("history_icon")
@Expose
private String historyIcon;
@SerializedName("month")
@Expose
private String month;
    @SerializedName("invoice_url")
    @Expose
    private String invoice_url;

    public String getInvoice_url() {
        return invoice_url;
    }

    public void setInvoice_url(String invoice_url) {
        this.invoice_url = invoice_url;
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

public String getPickupLocationAddress() {
return pickupLocationAddress;
}

public void setPickupLocationAddress(String pickupLocationAddress) {
this.pickupLocationAddress = pickupLocationAddress;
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

    public String getDropLocationAddress() {
return dropLocationAddress;
}

public void setDropLocationAddress(String dropLocationAddress) {
this.dropLocationAddress = dropLocationAddress;
}

public Integer getManuallyEdited() {
return manuallyEdited;
}

public void setManuallyEdited(Integer manuallyEdited) {
this.manuallyEdited = manuallyEdited;
}

public Integer getDriverId() {
return driverId;
}

public void setDriverId(Integer driverId) {
this.driverId = driverId;
}

public Double getRideType() {
return rideType;
}

public void setRideType(Double rideType) {
this.rideType = rideType;
}

public Double getDistanceTravelled() {
return distanceTravelled;
}

public void setDistanceTravelled(Double distanceTravelled) {
this.distanceTravelled = distanceTravelled;
}

public Integer getStatus() {
return status;
}

public void setStatus(Integer status) {
this.status = status;
}

public Double getRideTime() {
return rideTime;
}

public void setRideTime(Double rideTime) {
this.rideTime = rideTime;
}

public String getDropTime() {
return dropTime;
}

public void setDropTime(String dropTime) {
this.dropTime = dropTime;
}

public Integer getWaitTime() {
return waitTime;
}

public void setWaitTime(Integer waitTime) {
this.waitTime = waitTime;
}

public String getAcceptTime() {
return acceptTime;
}

public void setAcceptTime(String acceptTime) {
this.acceptTime = acceptTime;
}

public Integer getDriverRating() {
return driverRating;
}

public void setDriverRating(Integer driverRating) {
this.driverRating = driverRating;
}

public Integer getVehicleType() {
return vehicleType;
}

public void setVehicleType(Integer vehicleType) {
this.vehicleType = vehicleType;
}

public Integer getDiscount() {
return discount;
}

public void setDiscount(Integer discount) {
this.discount = discount;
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

public String getRequestReceivedOn() {
return requestReceivedOn;
}

public void setRequestReceivedOn(String requestReceivedOn) {
this.requestReceivedOn = requestReceivedOn;
}

public String getCreatedAt() {
return createdAt;
}

public void setCreatedAt(String createdAt) {
this.createdAt = createdAt;
}

public Integer getCustomerFareFactor() {
return customerFareFactor;
}

public void setCustomerFareFactor(Integer customerFareFactor) {
this.customerFareFactor = customerFareFactor;
}

public Integer getSessionId() {
return sessionId;
}

public void setSessionId(Integer sessionId) {
this.sessionId = sessionId;
}

public Integer getCancellationCharges() {
return cancellationCharges;
}

public void setCancellationCharges(Integer cancellationCharges) {
this.cancellationCharges = cancellationCharges;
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

public String getCurrencySymbol() {
return currencySymbol;
}

public void setCurrencySymbol(String currencySymbol) {
this.currencySymbol = currencySymbol;
}

public String getDriverName() {
return driverName;
}

public void setDriverName(String driverName) {
this.driverName = driverName;
}

public String getDriverImage() {
return driverImage;
}

public void setDriverImage(String driverImage) {
this.driverImage = driverImage;
}

public Double getAmount() {
return amount;
}

public void setAmount(Double amount) {
this.amount = amount;
}

public String getPickupTime() {
return pickupTime;
}

public void setPickupTime(String pickupTime) {
this.pickupTime = pickupTime;
}

public String getStatusText() {
return statusText;
}

public void setStatusText(String statusText) {
this.statusText = statusText;
}

public String getDateV2() {
return dateV2;
}

public void setDateV2(String dateV2) {
this.dateV2 = dateV2;
}

public Object getDistance() {
return distance;
}

public void setDistance(Object distance) {
this.distance = distance;
}

public String getHistoryIcon() {
return historyIcon;
}

public void setHistoryIcon(String historyIcon) {
this.historyIcon = historyIcon;
}

public String getMonth() {
return month;
}

public void setMonth(String month) {
this.month = month;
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
}