
package com.inride.client.domain.models.verifyOTP;

import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.inride.client.domain.models.LoginOtp.DriverFleet;

public class LastEngagementInfo {

    @SerializedName("engagement_id")
    @Expose
    private Integer engagementId;
    @SerializedName("session_id")
    @Expose
    private Integer sessionId;
    @SerializedName("total_messages")
    @Expose
    private Integer total_messages;
    @SerializedName("user_id")
    @Expose
    private Integer userId;
    @SerializedName("driver_id")
    @Expose
    private Integer driverId;
    @SerializedName("status")
    @Expose
    private Integer status;
    @SerializedName("vehicle_type")
    @Expose
    private Integer vehicleType;

    @SerializedName("ride_accept_time")
    @Expose
    private String ride_accept_time;

    public String getRide_accept_time() {
        return ride_accept_time;
    }

    public void setRide_accept_time(String ride_accept_time) {
        this.ride_accept_time = ride_accept_time;
    }

    @SerializedName("sub_region_id")
    @Expose
    private Integer subRegionId;
    @SerializedName("ride_type")
    @Expose
    private Integer rideType;
    @SerializedName("city")
    @Expose
    private Integer city;
    @SerializedName("pickup_latitude")
    @Expose
    private Double pickupLatitude;
    @SerializedName("pickup_longitude")
    @Expose
    private Double pickupLongitude;
    @SerializedName("pickup_location_address")
    @Expose
    private String pickupLocationAddress;
    @SerializedName("drop_location_address")
    @Expose
    private String dropLocationAddress;
    @SerializedName("operator_id")
    @Expose
    private Integer operatorId;
    @SerializedName("accept_latitude")
    @Expose
    private Double acceptLatitude;
    @SerializedName("accept_longitude")
    @Expose
    private Double acceptLongitude;

    @SerializedName("ror_latitude")
    @Expose
    private Double ror_latitude;

    @SerializedName("ror_longitude")
    @Expose
    private Double ror_longitude;


    @SerializedName("tip_amount")
    @Expose
    private Integer tipAmount;
    @SerializedName("meter_fare_applicable")
    @Expose
    private Integer meterFareApplicable;
    @SerializedName("ride_start_time")
    @Expose
    private String rideStartTime;
    @SerializedName("pf_tip_amount")
    @Expose
    private Integer pfTipAmount;
    @SerializedName("addn_info")
    @Expose
    private String addnInfo;
    @SerializedName("city_id")
    @Expose
    private Integer cityId;
    @SerializedName("number_masking_enabled")
    @Expose
    private Integer numberMaskingEnabled;
    @SerializedName("vehicle_services_enabled")
    @Expose
    private Integer vehicleServicesEnabled;
    @SerializedName("chat_enabled")
    @Expose
    private Integer chatEnabled;
    @SerializedName("free_ride")
    @Expose
    private Integer freeRide;
    @SerializedName("fare_factor")
    @Expose
    private Integer fareFactor;
    @SerializedName("fare_details")
    @Expose
    private FareDetails fareDetails;

    @SerializedName("driver_fleet")
    @Expose
    private DriverFleet driverFleet;

    @SerializedName("coupon")
    @Expose
    private String coupon;
    @SerializedName("promotion")
    @Expose
    private String promotion;
    @SerializedName("eta")
    @Expose
    private Double eta;
    @SerializedName("icon_set")
    @Expose
    private String iconSet;
    @SerializedName("marker_icon")
    @Expose
    private String markerIcon;
    @SerializedName("order_id")
    @Expose
    private Integer orderId;
    @SerializedName("is_pooled")
    @Expose
    private Integer isPooled;
    @SerializedName("is_corporate_ride")
    @Expose
    private Boolean isCorporateRide;
    @SerializedName("card_id")
    @Expose
    private Object cardId;
    @SerializedName("gps_lock_status")
    @Expose
    private Integer gpsLockStatus;
    @SerializedName("fare_mandatory")
    @Expose
    private Integer fareMandatory;
    @SerializedName("tip_provided_before_ride_request")
    @Expose
    private Integer tipProvidedBeforeRideRequest;
    @SerializedName("multiple_destinations")
    @Expose
    private List<Object> multipleDestinations;
    @SerializedName("vehicle_name")
    @Expose
    private String vehicleName;
    @SerializedName("user_name")
    @Expose
    private String userName;
    @SerializedName("phone_no")
    @Expose
    private String phoneNo;
    @SerializedName("user_image")
    @Expose
    private String userImage;
    @SerializedName("driver_car_no")
    @Expose
    private String driverCarNo;
    @SerializedName("current_location_latitude")
    @Expose
    private Double currentLocationLatitude;
    @SerializedName("current_location_longitude")
    @Expose
    private Double currentLocationLongitude;
    @SerializedName("rating")
    @Expose
    private Double rating;
    @SerializedName("bearing")
    @Expose
    private Double bearing;
    @SerializedName("vehicle_make_id")
    @Expose
    private Object vehicleMakeId;
    @SerializedName("external_id")
    @Expose
    private Object externalId;
    @SerializedName("device_token")
    @Expose
    private String deviceToken;
    @SerializedName("customers_rated")
    @Expose
    private Integer customersRated;
    @SerializedName("experience")
    @Expose
    private Integer experience;
    @SerializedName("vehicle_year")
    @Expose
    private Object vehicleYear;
    @SerializedName("app_versioncode")
    @Expose
    private Integer appVersioncode;
    @SerializedName("device_type")
    @Expose
    private Integer deviceType;
    @SerializedName("driver_car_image")
    @Expose
    private String driverCarImage;
    @SerializedName("show_payment_option_cities")
    @Expose
    private List<Integer> showPaymentOptionCities;
    @SerializedName("cancel_ride_threshold_time")
    @Expose
    private String cancelRideThresholdTime;
    @SerializedName("cancellation_charge")
    @Expose
    private Double cancellationCharge;
    @SerializedName("op_drop_latitude")
    @Expose
    private Double opDropLatitude;
    @SerializedName("op_drop_longitude")
    @Expose
    private Double opDropLongitude;
    @SerializedName("preferred_payment_mode")
    @Expose
    private Integer preferredPaymentMode;
    @SerializedName("currency")
    @Expose
    private String currency;
    @SerializedName("emergency_no")
    @Expose
    private String emergencyNo;
    @SerializedName("reverse_bid")
    @Expose
    private Integer reverseBid;

    @SerializedName("final_settled_fare")
    @Expose
    private String final_settled_fare;


    @SerializedName("vehicle_brand")
    @Expose
    private String vehicle_brand;

    @SerializedName("vehicle_model")
    @Expose
    private String vehicle_model;

    @SerializedName("vehicle_color")
    @Expose
    private String vehicle_color;


    @SerializedName("payment_description")
    @Expose
    private String payment_description;

    @SerializedName("customer_ride_warning")
    @Expose
    private String customer_ride_warning;

    @SerializedName("encrypted")
    @Expose
    private String encrypted;

    @SerializedName("arrived_at")
    @Expose
    private String arrived_at;

    @SerializedName("slot_matched")
    @Expose
    private Integer slot_matched;

    @SerializedName("slot_hour")
    @Expose
    private Double slot_hour;

    public Double getSlot_hour() {
        return slot_hour;
    }

    public void setSlot_hour(Double slot_hour) {
        this.slot_hour = slot_hour;
    }

    public Integer getSlot_matched() {
        return slot_matched;
    }

    public void setSlot_matched(Integer slot_matched) {
        this.slot_matched = slot_matched;
    }

    public String getArrived_at() {
        return arrived_at;
    }

    public void setArrived_at(String arrived_at) {
        this.arrived_at = arrived_at;
    }

    public String getEncrypted() {
        return encrypted;
    }

    public void setEncrypted(String encrypted) {
        this.encrypted = encrypted;
    }

    public String getPayment_description() {
        return payment_description;
    }

    public void setPayment_description(String payment_description) {
        this.payment_description = payment_description;
    }

    public Integer getTotal_messages() {
        return total_messages;
    }

    public void setTotal_messages(Integer total_messages) {
        this.total_messages = total_messages;
    }

    public Boolean getCorporateRide() {
        return isCorporateRide;
    }

    public void setCorporateRide(Boolean corporateRide) {
        isCorporateRide = corporateRide;
    }

    public String getVehicle_brand() {
        return vehicle_brand;
    }

    public void setVehicle_brand(String vehicle_brand) {
        this.vehicle_brand = vehicle_brand;
    }

    public String getVehicle_model() {
        return vehicle_model;
    }

    public void setVehicle_model(String vehicle_model) {
        this.vehicle_model = vehicle_model;
    }

    public String getVehicle_color() {
        return vehicle_color;
    }

    public void setVehicle_color(String vehicle_color) {
        this.vehicle_color = vehicle_color;
    }

    public String getFinal_settled_fare() {
        return final_settled_fare;
    }

    public void setFinal_settled_fare(String final_settled_fare) {
        this.final_settled_fare = final_settled_fare;
    }


    public Integer getEngagementId() {
        return engagementId;
    }

    public void setEngagementId(Integer engagementId) {
        this.engagementId = engagementId;
    }

    public Integer getSessionId() {
        return sessionId;
    }

    public void setSessionId(Integer sessionId) {
        this.sessionId = sessionId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getDriverId() {
        return driverId;
    }

    public void setDriverId(Integer driverId) {
        this.driverId = driverId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(Integer vehicleType) {
        this.vehicleType = vehicleType;
    }

    public Integer getSubRegionId() {
        return subRegionId;
    }

    public void setSubRegionId(Integer subRegionId) {
        this.subRegionId = subRegionId;
    }

    public Integer getRideType() {
        return rideType;
    }

    public void setRideType(Integer rideType) {
        this.rideType = rideType;
    }

    public Integer getCity() {
        return city;
    }

    public void setCity(Integer city) {
        this.city = city;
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

    public Integer getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Integer operatorId) {
        this.operatorId = operatorId;
    }

    public Double getAcceptLatitude() {
        return acceptLatitude;
    }

    public void setAcceptLatitude(Double acceptLatitude) {
        this.acceptLatitude = acceptLatitude;
    }

    public Double getAcceptLongitude() {
        return acceptLongitude;
    }

    public void setAcceptLongitude(Double acceptLongitude) {
        this.acceptLongitude = acceptLongitude;
    }

    public DriverFleet getDriverFleet() {
        return driverFleet;
    }

    public void setDriverFleet(DriverFleet driverFleet) {
        this.driverFleet = driverFleet;
    }

    public Integer getTipAmount() {
        return tipAmount;
    }

    public void setTipAmount(Integer tipAmount) {
        this.tipAmount = tipAmount;
    }

    public Integer getMeterFareApplicable() {
        return meterFareApplicable;
    }

    public void setMeterFareApplicable(Integer meterFareApplicable) {
        this.meterFareApplicable = meterFareApplicable;
    }

    public String getRideStartTime() {
        return rideStartTime;
    }

    public void setRideStartTime(String rideStartTime) {
        this.rideStartTime = rideStartTime;
    }

    public Integer getPfTipAmount() {
        return pfTipAmount;
    }

    public void setPfTipAmount(Integer pfTipAmount) {
        this.pfTipAmount = pfTipAmount;
    }

    public String getAddnInfo() {
        return addnInfo;
    }

    public void setAddnInfo(String addnInfo) {
        this.addnInfo = addnInfo;
    }

    public Integer getCityId() {
        return cityId;
    }

    public void setCityId(Integer cityId) {
        this.cityId = cityId;
    }

    public Integer getNumberMaskingEnabled() {
        return numberMaskingEnabled;
    }

    public void setNumberMaskingEnabled(Integer numberMaskingEnabled) {
        this.numberMaskingEnabled = numberMaskingEnabled;
    }

    public Integer getVehicleServicesEnabled() {
        return vehicleServicesEnabled;
    }

    public void setVehicleServicesEnabled(Integer vehicleServicesEnabled) {
        this.vehicleServicesEnabled = vehicleServicesEnabled;
    }

    public Integer getChatEnabled() {
        return chatEnabled;
    }

    public void setChatEnabled(Integer chatEnabled) {
        this.chatEnabled = chatEnabled;
    }

    public Integer getFreeRide() {
        return freeRide;
    }

    public void setFreeRide(Integer freeRide) {
        this.freeRide = freeRide;
    }

    public Integer getFareFactor() {
        return fareFactor;
    }

    public void setFareFactor(Integer fareFactor) {
        this.fareFactor = fareFactor;
    }

    public FareDetails getFareDetails() {
        return fareDetails;
    }

    public void setFareDetails(FareDetails fareDetails) {
        this.fareDetails = fareDetails;
    }

    public String getCoupon() {
        return coupon;
    }

    public void setCoupon(String coupon) {
        this.coupon = coupon;
    }

    public String getPromotion() {
        return promotion;
    }

    public void setPromotion(String promotion) {
        this.promotion = promotion;
    }

    public Double getEta() {
        return eta;
    }

    public void setEta(Double eta) {
        this.eta = eta;
    }

    public String getIconSet() {
        return iconSet;
    }

    public void setIconSet(String iconSet) {
        this.iconSet = iconSet;
    }

    public String getMarkerIcon() {
        return markerIcon;
    }

    public void setMarkerIcon(String markerIcon) {
        this.markerIcon = markerIcon;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public Integer getIsPooled() {
        return isPooled;
    }

    public void setIsPooled(Integer isPooled) {
        this.isPooled = isPooled;
    }

    public Boolean getIsCorporateRide() {
        return isCorporateRide;
    }

    public void setIsCorporateRide(Boolean isCorporateRide) {
        this.isCorporateRide = isCorporateRide;
    }

    public Object getCardId() {
        return cardId;
    }

    public void setCardId(Object cardId) {
        this.cardId = cardId;
    }

    public Integer getGpsLockStatus() {
        return gpsLockStatus;
    }

    public void setGpsLockStatus(Integer gpsLockStatus) {
        this.gpsLockStatus = gpsLockStatus;
    }

    public Integer getFareMandatory() {
        return fareMandatory;
    }

    public void setFareMandatory(Integer fareMandatory) {
        this.fareMandatory = fareMandatory;
    }

    public Integer getTipProvidedBeforeRideRequest() {
        return tipProvidedBeforeRideRequest;
    }

    public void setTipProvidedBeforeRideRequest(Integer tipProvidedBeforeRideRequest) {
        this.tipProvidedBeforeRideRequest = tipProvidedBeforeRideRequest;
    }

    public List<Object> getMultipleDestinations() {
        return multipleDestinations;
    }

    public void setMultipleDestinations(List<Object> multipleDestinations) {
        this.multipleDestinations = multipleDestinations;
    }

    public String getVehicleName() {
        return vehicleName;
    }

    public void setVehicleName(String vehicleName) {
        this.vehicleName = vehicleName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public String getUserImage() {
        return userImage;
    }

    public void setUserImage(String userImage) {
        this.userImage = userImage;
    }

    public String getDriverCarNo() {
        return driverCarNo;
    }

    public void setDriverCarNo(String driverCarNo) {
        this.driverCarNo = driverCarNo;
    }

    public Double getCurrentLocationLatitude() {
        return currentLocationLatitude;
    }

    public void setCurrentLocationLatitude(Double currentLocationLatitude) {
        this.currentLocationLatitude = currentLocationLatitude;
    }

    public Double getCurrentLocationLongitude() {
        return currentLocationLongitude;
    }

    public void setCurrentLocationLongitude(Double currentLocationLongitude) {
        this.currentLocationLongitude = currentLocationLongitude;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public Double getBearing() {
        return bearing;
    }

    public void setBearing(Double bearing) {
        this.bearing = bearing;
    }

    public Object getVehicleMakeId() {
        return vehicleMakeId;
    }

    public void setVehicleMakeId(Object vehicleMakeId) {
        this.vehicleMakeId = vehicleMakeId;
    }

    public Object getExternalId() {
        return externalId;
    }

    public void setExternalId(Object externalId) {
        this.externalId = externalId;
    }

    public String getDeviceToken() {
        return deviceToken;
    }

    public void setDeviceToken(String deviceToken) {
        this.deviceToken = deviceToken;
    }

    public Integer getCustomersRated() {
        return customersRated;
    }

    public void setCustomersRated(Integer customersRated) {
        this.customersRated = customersRated;
    }

    public Integer getExperience() {
        return experience;
    }

    public void setExperience(Integer experience) {
        this.experience = experience;
    }

    public Object getVehicleYear() {
        return vehicleYear;
    }

    public void setVehicleYear(Object vehicleYear) {
        this.vehicleYear = vehicleYear;
    }

    public Integer getAppVersioncode() {
        return appVersioncode;
    }

    public void setAppVersioncode(Integer appVersioncode) {
        this.appVersioncode = appVersioncode;
    }

    public Integer getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(Integer deviceType) {
        this.deviceType = deviceType;
    }

    public String getDriverCarImage() {
        return driverCarImage;
    }

    public void setDriverCarImage(String driverCarImage) {
        this.driverCarImage = driverCarImage;
    }

    public List<Integer> getShowPaymentOptionCities() {
        return showPaymentOptionCities;
    }

    public void setShowPaymentOptionCities(List<Integer> showPaymentOptionCities) {
        this.showPaymentOptionCities = showPaymentOptionCities;
    }

    public String getCancelRideThresholdTime() {
        return cancelRideThresholdTime;
    }

    public void setCancelRideThresholdTime(String cancelRideThresholdTime) {
        this.cancelRideThresholdTime = cancelRideThresholdTime;
    }

    public Double getCancellationCharge() {
        return cancellationCharge;
    }

    public void setCancellationCharge(Double cancellationCharge) {
        this.cancellationCharge = cancellationCharge;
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

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getEmergencyNo() {
        return emergencyNo;
    }

    public void setEmergencyNo(String emergencyNo) {
        this.emergencyNo = emergencyNo;
    }

    public Integer getReverseBid() {
        return reverseBid;
    }

    public void setReverseBid(Integer reverseBid) {
        this.reverseBid = reverseBid;
    }

}
