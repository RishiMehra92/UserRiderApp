package com.inride.android.Models.verifyOTP;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class LastRide<Discount> {

@SerializedName("engagement_id")
@Expose
private Integer engagementId;
@SerializedName("session_id")
@Expose
private Integer sessionId;
@SerializedName("pickup_address")
@Expose
private String pickupAddress;
@SerializedName("drop_address")
@Expose
private String dropAddress;
@SerializedName("wait_time")
@Expose
private Integer waitTime;
@SerializedName("pickup_time")
@Expose
private String pickupTime;
@SerializedName("drop_time")
@Expose
private String dropTime;
@SerializedName("ride_end_time")
@Expose
private String rideEndTime;
@SerializedName("fare")
@Expose
private Double fare;
@SerializedName("paid_using_wallet")
@Expose
private Integer paidUsingWallet;
@SerializedName("paid_using_paytm")
@Expose
private Integer paidUsingPaytm;
@SerializedName("to_pay")
@Expose
private Integer toPay;
@SerializedName("convenience_charge")
@Expose
private Integer convenienceCharge=0;
@SerializedName("waiting_charges_applicable")
@Expose
private Integer waitingChargesApplicable;
@SerializedName("vehicle_type")
@Expose
private Integer vehicleType;
@SerializedName("manually_edited")
@Expose
private Integer manuallyEdited;
@SerializedName("ride_time")
@Expose
private Integer rideTime;
@SerializedName("sub_region_id")
@Expose
private Integer subRegionId;

    @SerializedName("meter_fare_applicable")
    @Expose
    private Integer meterFareApplicable = 0;


@SerializedName("ride_type")
@Expose
private Integer rideType;
@SerializedName("paid_using_mobikwik")
@Expose
private Integer paidUsingMobikwik;
@SerializedName("pool_fare_id")
@Expose
private Integer poolFareId;
@SerializedName("paid_using_freecharge")
@Expose
private Integer paidUsingFreecharge;
@SerializedName("paid_using_stripe")
@Expose
private Integer paidUsingStripe;
@SerializedName("distance")
@Expose
private Double distance;
@SerializedName("paid_using_razorpay")
@Expose
private Integer paidUsingRazorpay;
@SerializedName("payment_mode_razorpay")
@Expose
private Integer paymentModeRazorpay;
@SerializedName("preferred_payment_mode")
@Expose
private Integer preferredPaymentMode;
@SerializedName("city")
@Expose
private Integer city;
@SerializedName("operator_id")
@Expose
private Integer operatorId;
@SerializedName("tip_amount")
@Expose
private Integer tipAmount;
@SerializedName("toll_charge")
@Expose
private Integer tollCharge = 0;
@SerializedName("luggage_count")
@Expose
private Integer luggageCount;
@SerializedName("customer_fare_per_baggage")
@Expose
private Integer customerFarePerBaggage;
@SerializedName("net_customer_tax")
@Expose
private Double netCustomerTax = 0.0;
@SerializedName("customer_tax_percentage")
@Expose
private Integer customerTaxPercentage;
@SerializedName("partner_name")
@Expose
private String partnerName;
@SerializedName("is_invoiced")
@Expose
private Integer isInvoiced;
@SerializedName("scheduled_ride_pickup_id")
@Expose
private Object scheduledRidePickupId;
@SerializedName("is_corporate_ride")
@Expose
private Boolean isCorporateRide;
@SerializedName("partner_user_id")
@Expose
private Integer partnerUserId;
@SerializedName("rate_app")
@Expose
private Integer rateApp;
@SerializedName("rate_app_dialog_content")
@Expose
private RateAppDialogContent__1 rateAppDialogContent;
@SerializedName("delayed_invoice_time_interval")
@Expose
private String delayedInvoiceTimeInterval;
@SerializedName("driver_info")
@Expose
private DriverInfo driverInfo;
@SerializedName("banner")
@Expose
private String banner;
@SerializedName("coupon")
@Expose
private String coupon;
@SerializedName("promotion")
@Expose
private String promotion;
@SerializedName("base_fare")
@Expose
private Integer baseFare;
@SerializedName("fare_factor")
@Expose
private Integer fareFactor;
@SerializedName("icon_set")
@Expose
private String iconSet;
@SerializedName("invoice_icon")
@Expose
private String invoiceIcon;
@SerializedName("is_pooled")
@Expose
private Integer isPooled;
@SerializedName("luggage_charges")
@Expose
private Integer luggageCharges;
@SerializedName("driver_name")
@Expose
private String driverName;
@SerializedName("driver_car_no")
@Expose
private String driverCarNo;
@SerializedName("total_luggage_charges")
@Expose
private Integer totalLuggageCharges=0;
@SerializedName("discount")
@Expose
private List<Discount> discount;
@SerializedName("currency")
@Expose
private String currency;
@SerializedName("emergency_no")
@Expose
private String emergencyNo;
@SerializedName("distance_unit")
@Expose
private String distanceUnit;
@SerializedName("show_payment_option_cities")
@Expose
private List<Integer> showPaymentOptionCities;
@SerializedName("driver_upi")
@Expose
private String driverUpi;
@SerializedName("show_tip_option")
@Expose
private Integer showTipOption;
@SerializedName("total_rides_as_user")
@Expose
private Integer totalRidesAsUser;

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

public Integer getWaitTime() {
return waitTime;
}

public void setWaitTime(Integer waitTime) {
this.waitTime = waitTime;
}

public String getPickupTime() {
return pickupTime;
}

public void setPickupTime(String pickupTime) {
this.pickupTime = pickupTime;
}

public String getDropTime() {
return dropTime;
}

public void setDropTime(String dropTime) {
this.dropTime = dropTime;
}

public String getRideEndTime() {
return rideEndTime;
}

public void setRideEndTime(String rideEndTime) {
this.rideEndTime = rideEndTime;
}

public Double getFare() {
return fare;
}

public void setFare(Double fare) {
this.fare = fare;
}

public Integer getPaidUsingWallet() {
return paidUsingWallet;
}

public void setPaidUsingWallet(Integer paidUsingWallet) {
this.paidUsingWallet = paidUsingWallet;
}

public Integer getPaidUsingPaytm() {
return paidUsingPaytm;
}

public void setPaidUsingPaytm(Integer paidUsingPaytm) {
this.paidUsingPaytm = paidUsingPaytm;
}

public Integer getToPay() {
return toPay;
}

public void setToPay(Integer toPay) {
this.toPay = toPay;
}

public Integer getConvenienceCharge() {
return convenienceCharge;
}

public void setConvenienceCharge(Integer convenienceCharge) {
this.convenienceCharge = convenienceCharge;
}

public Integer getWaitingChargesApplicable() {
return waitingChargesApplicable;
}

public void setWaitingChargesApplicable(Integer waitingChargesApplicable) {
this.waitingChargesApplicable = waitingChargesApplicable;
}

public Integer getVehicleType() {
return vehicleType;
}

public void setVehicleType(Integer vehicleType) {
this.vehicleType = vehicleType;
}

public Integer getManuallyEdited() {
return manuallyEdited;
}

public void setManuallyEdited(Integer manuallyEdited) {
this.manuallyEdited = manuallyEdited;
}

public Integer getRideTime() {
return rideTime;
}

public void setRideTime(Integer rideTime) {
this.rideTime = rideTime;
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

public Integer getPaidUsingMobikwik() {
return paidUsingMobikwik;
}

public void setPaidUsingMobikwik(Integer paidUsingMobikwik) {
this.paidUsingMobikwik = paidUsingMobikwik;
}

public Integer getPoolFareId() {
return poolFareId;
}

public void setPoolFareId(Integer poolFareId) {
this.poolFareId = poolFareId;
}

public Integer getPaidUsingFreecharge() {
return paidUsingFreecharge;
}

public void setPaidUsingFreecharge(Integer paidUsingFreecharge) {
this.paidUsingFreecharge = paidUsingFreecharge;
}

public Integer getPaidUsingStripe() {
return paidUsingStripe;
}

public void setPaidUsingStripe(Integer paidUsingStripe) {
this.paidUsingStripe = paidUsingStripe;
}

public Double getDistance() {
return distance;
}

public void setDistance(Double distance) {
this.distance = distance;
}

public Integer getPaidUsingRazorpay() {
return paidUsingRazorpay;
}

public void setPaidUsingRazorpay(Integer paidUsingRazorpay) {
this.paidUsingRazorpay = paidUsingRazorpay;
}

public Integer getPaymentModeRazorpay() {
return paymentModeRazorpay;
}

public void setPaymentModeRazorpay(Integer paymentModeRazorpay) {
this.paymentModeRazorpay = paymentModeRazorpay;
}

public Integer getPreferredPaymentMode() {
return preferredPaymentMode;
}

public void setPreferredPaymentMode(Integer preferredPaymentMode) {
this.preferredPaymentMode = preferredPaymentMode;
}

public Integer getCity() {
return city;
}

public void setCity(Integer city) {
this.city = city;
}

public Integer getOperatorId() {
return operatorId;
}

public void setOperatorId(Integer operatorId) {
this.operatorId = operatorId;
}

public Integer getTipAmount() {
return tipAmount;
}

public void setTipAmount(Integer tipAmount) {
this.tipAmount = tipAmount;
}

public Integer getTollCharge() {
return tollCharge;
}

public void setTollCharge(Integer tollCharge) {
this.tollCharge = tollCharge;
}

public Integer getLuggageCount() {
return luggageCount;
}

public void setLuggageCount(Integer luggageCount) {
this.luggageCount = luggageCount;
}

public Integer getCustomerFarePerBaggage() {
return customerFarePerBaggage;
}

public void setCustomerFarePerBaggage(Integer customerFarePerBaggage) {
this.customerFarePerBaggage = customerFarePerBaggage;
}

public Double getNetCustomerTax() {
return netCustomerTax;
}

public void setNetCustomerTax(Double netCustomerTax) {
this.netCustomerTax = netCustomerTax;
}

public Integer getCustomerTaxPercentage() {
return customerTaxPercentage;
}

public void setCustomerTaxPercentage(Integer customerTaxPercentage) {
this.customerTaxPercentage = customerTaxPercentage;
}

public String getPartnerName() {
return partnerName;
}

public void setPartnerName(String partnerName) {
this.partnerName = partnerName;
}

public Integer getIsInvoiced() {
return isInvoiced;
}

public void setIsInvoiced(Integer isInvoiced) {
this.isInvoiced = isInvoiced;
}

public Object getScheduledRidePickupId() {
return scheduledRidePickupId;
}

public void setScheduledRidePickupId(Object scheduledRidePickupId) {
this.scheduledRidePickupId = scheduledRidePickupId;
}

public Boolean getIsCorporateRide() {
return isCorporateRide;
}

public void setIsCorporateRide(Boolean isCorporateRide) {
this.isCorporateRide = isCorporateRide;
}

public Integer getPartnerUserId() {
return partnerUserId;
}

public void setPartnerUserId(Integer partnerUserId) {
this.partnerUserId = partnerUserId;
}

public Integer getRateApp() {
return rateApp;
}

public void setRateApp(Integer rateApp) {
this.rateApp = rateApp;
}

public RateAppDialogContent__1 getRateAppDialogContent() {
return rateAppDialogContent;
}

public void setRateAppDialogContent(RateAppDialogContent__1 rateAppDialogContent) {
this.rateAppDialogContent = rateAppDialogContent;
}

public String getDelayedInvoiceTimeInterval() {
return delayedInvoiceTimeInterval;
}

public void setDelayedInvoiceTimeInterval(String delayedInvoiceTimeInterval) {
this.delayedInvoiceTimeInterval = delayedInvoiceTimeInterval;
}

public DriverInfo getDriverInfo() {
return driverInfo;
}

public void setDriverInfo(DriverInfo driverInfo) {
this.driverInfo = driverInfo;
}

public String getBanner() {
return banner;
}

public void setBanner(String banner) {
this.banner = banner;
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

public Integer getBaseFare() {
return baseFare;
}

public void setBaseFare(Integer baseFare) {
this.baseFare = baseFare;
}

public Integer getFareFactor() {
return fareFactor;
}

public void setFareFactor(Integer fareFactor) {
this.fareFactor = fareFactor;
}

public String getIconSet() {
return iconSet;
}

public void setIconSet(String iconSet) {
this.iconSet = iconSet;
}

public String getInvoiceIcon() {
return invoiceIcon;
}

public void setInvoiceIcon(String invoiceIcon) {
this.invoiceIcon = invoiceIcon;
}

public Integer getIsPooled() {
return isPooled;
}

public void setIsPooled(Integer isPooled) {
this.isPooled = isPooled;
}

public Integer getLuggageCharges() {
return luggageCharges;
}

public void setLuggageCharges(Integer luggageCharges) {
this.luggageCharges = luggageCharges;
}

public String getDriverName() {
return driverName;
}

public void setDriverName(String driverName) {
this.driverName = driverName;
}

public String getDriverCarNo() {
return driverCarNo;
}

public void setDriverCarNo(String driverCarNo) {
this.driverCarNo = driverCarNo;
}

public Integer getTotalLuggageCharges() {
return totalLuggageCharges;
}

public void setTotalLuggageCharges(Integer totalLuggageCharges) {
this.totalLuggageCharges = totalLuggageCharges;
}

public List<Discount> getDiscount() {
return discount;
}

public void setDiscount(List<Discount> discount) {
this.discount = discount;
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

public String getDistanceUnit() {
return distanceUnit;
}

public void setDistanceUnit(String distanceUnit) {
this.distanceUnit = distanceUnit;
}

public List<Integer> getShowPaymentOptionCities() {
return showPaymentOptionCities;
}

public void setShowPaymentOptionCities(List<Integer> showPaymentOptionCities) {
this.showPaymentOptionCities = showPaymentOptionCities;
}

public String getDriverUpi() {
return driverUpi;
}

public void setDriverUpi(String driverUpi) {
this.driverUpi = driverUpi;
}

public Integer getShowTipOption() {
return showTipOption;
}

public void setShowTipOption(Integer showTipOption) {
this.showTipOption = showTipOption;
}

public Integer getTotalRidesAsUser() {
return totalRidesAsUser;
}

public void setTotalRidesAsUser(Integer totalRidesAsUser) {
this.totalRidesAsUser = totalRidesAsUser;
}

    public Integer getMeterFareApplicable() {
        return meterFareApplicable;
    }

    public void setMeterFareApplicable(Integer meterFareApplicable) {
        this.meterFareApplicable = meterFareApplicable;
    }
}