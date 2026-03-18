
package com.inride.client.domain.models.RideResponse;

import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class LastRide {

    @SerializedName("engagement_id")
    @Expose
    private Double engagementId;
    @SerializedName("session_id")
    @Expose
    private Double sessionId;
    @SerializedName("pickup_address")
    @Expose
    private String pickupAddress;
    @SerializedName("drop_address")
    @Expose
    private String dropAddress;
    @SerializedName("wait_time")
    @Expose
    private Double waitTime;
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
    private Double paidUsingWallet;
    @SerializedName("paid_using_paytm")
    @Expose
    private Double paidUsingPaytm;
    @SerializedName("to_pay")
    @Expose
    private Double toPay;
    @SerializedName("convenience_charge")
    @Expose
    private Double convenienceCharge;
    @SerializedName("waiting_charges_applicable")
    @Expose
    private Double waitingChargesApplicable;
    @SerializedName("vehicle_type")
    @Expose
    private Double vehicleType;
    @SerializedName("manually_edited")
    @Expose
    private Double manuallyEdited;
    @SerializedName("ride_time")
    @Expose
    private Double rideTime;
    @SerializedName("sub_region_id")
    @Expose
    private Double subRegionId;
    @SerializedName("ride_type")
    @Expose
    private Double rideType;
    @SerializedName("paid_using_mobikwik")
    @Expose
    private Double paidUsingMobikwik;
    @SerializedName("pool_fare_id")
    @Expose
    private Double poolFareId;
    @SerializedName("paid_using_freecharge")
    @Expose
    private Double paidUsingFreecharge;
    @SerializedName("paid_using_stripe")
    @Expose
    private Double paidUsingStripe;
    @SerializedName("distance")
    @Expose
    private Double distance;
    @SerializedName("paid_using_razorpay")
    @Expose
    private Double paidUsingRazorpay;
    @SerializedName("payment_mode_razorpay")
    @Expose
    private Double paymentModeRazorpay;
    @SerializedName("preferred_payment_mode")
    @Expose
    private Double preferredPaymentMode;
    @SerializedName("city")
    @Expose
    private Double city;
    @SerializedName("operator_id")
    @Expose
    private Double operatorId;
    @SerializedName("tip_amount")
    @Expose
    private Double tipAmount;
    @SerializedName("toll_charge")
    @Expose
    private Double tollCharge;
    @SerializedName("luggage_count")
    @Expose
    private Double luggageCount;
    @SerializedName("customer_fare_per_baggage")
    @Expose
    private Double customerFarePerBaggage;
    @SerializedName("net_customer_tax")
    @Expose
    private Double netCustomerTax;
    @SerializedName("customer_tax_percentage")
    @Expose
    private Double customerTaxPercentage;
    @SerializedName("partner_name")
    @Expose
    private String partnerName;
    @SerializedName("is_invoiced")
    @Expose
    private Double isInvoiced;
    @SerializedName("scheduled_ride_pickup_id")
    @Expose
    private Object scheduledRidePickupId;
    @SerializedName("is_corporate_ride")
    @Expose
    private Boolean isCorporateRide;
    @SerializedName("partner_user_id")
    @Expose
    private Double partnerUserId;
    @SerializedName("rate_app")
    @Expose
    private Double rateApp;
    @SerializedName("rate_app_dialog_content")
    @Expose
    private RateAppDialogContent rateAppDialogContent;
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
    private Double baseFare;
    @SerializedName("fare_factor")
    @Expose
    private Double fareFactor;
    @SerializedName("icon_set")
    @Expose
    private String iconSet;
    @SerializedName("invoice_icon")
    @Expose
    private String invoiceIcon;
    @SerializedName("is_pooled")
    @Expose
    private Double isPooled;
    @SerializedName("luggage_charges")
    @Expose
    private Double luggageCharges;
    @SerializedName("driver_name")
    @Expose
    private String driverName;
    @SerializedName("driver_car_no")
    @Expose
    private String driverCarNo;
    @SerializedName("total_luggage_charges")
    @Expose
    private Double totalLuggageCharges;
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
    private List<Double> showPaymentOptionCities;
    @SerializedName("driver_upi")
    @Expose
    private String driverUpi;
    @SerializedName("show_tip_option")
    @Expose
    private Double showTipOption;

    public Double getEngagementId() {
        return engagementId;
    }

    public void setEngagementId(Double engagementId) {
        this.engagementId = engagementId;
    }

    public Double getSessionId() {
        return sessionId;
    }

    public void setSessionId(Double sessionId) {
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

    public Double getWaitTime() {
        return waitTime;
    }

    public void setWaitTime(Double waitTime) {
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

    public Double getPaidUsingWallet() {
        return paidUsingWallet;
    }

    public void setPaidUsingWallet(Double paidUsingWallet) {
        this.paidUsingWallet = paidUsingWallet;
    }

    public Double getPaidUsingPaytm() {
        return paidUsingPaytm;
    }

    public void setPaidUsingPaytm(Double paidUsingPaytm) {
        this.paidUsingPaytm = paidUsingPaytm;
    }

    public Double getToPay() {
        return toPay;
    }

    public void setToPay(Double toPay) {
        this.toPay = toPay;
    }

    public Double getConvenienceCharge() {
        return convenienceCharge;
    }

    public void setConvenienceCharge(Double convenienceCharge) {
        this.convenienceCharge = convenienceCharge;
    }

    public Double getWaitingChargesApplicable() {
        return waitingChargesApplicable;
    }

    public void setWaitingChargesApplicable(Double waitingChargesApplicable) {
        this.waitingChargesApplicable = waitingChargesApplicable;
    }

    public Double getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(Double vehicleType) {
        this.vehicleType = vehicleType;
    }

    public Double getManuallyEdited() {
        return manuallyEdited;
    }

    public void setManuallyEdited(Double manuallyEdited) {
        this.manuallyEdited = manuallyEdited;
    }

    public Double getRideTime() {
        return rideTime;
    }

    public void setRideTime(Double rideTime) {
        this.rideTime = rideTime;
    }

    public Double getSubRegionId() {
        return subRegionId;
    }

    public void setSubRegionId(Double subRegionId) {
        this.subRegionId = subRegionId;
    }

    public Double getRideType() {
        return rideType;
    }

    public void setRideType(Double rideType) {
        this.rideType = rideType;
    }

    public Double getPaidUsingMobikwik() {
        return paidUsingMobikwik;
    }

    public void setPaidUsingMobikwik(Double paidUsingMobikwik) {
        this.paidUsingMobikwik = paidUsingMobikwik;
    }

    public Double getPoolFareId() {
        return poolFareId;
    }

    public void setPoolFareId(Double poolFareId) {
        this.poolFareId = poolFareId;
    }

    public Double getPaidUsingFreecharge() {
        return paidUsingFreecharge;
    }

    public void setPaidUsingFreecharge(Double paidUsingFreecharge) {
        this.paidUsingFreecharge = paidUsingFreecharge;
    }

    public Double getPaidUsingStripe() {
        return paidUsingStripe;
    }

    public void setPaidUsingStripe(Double paidUsingStripe) {
        this.paidUsingStripe = paidUsingStripe;
    }

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }

    public Double getPaidUsingRazorpay() {
        return paidUsingRazorpay;
    }

    public void setPaidUsingRazorpay(Double paidUsingRazorpay) {
        this.paidUsingRazorpay = paidUsingRazorpay;
    }

    public Double getPaymentModeRazorpay() {
        return paymentModeRazorpay;
    }

    public void setPaymentModeRazorpay(Double paymentModeRazorpay) {
        this.paymentModeRazorpay = paymentModeRazorpay;
    }

    public Double getPreferredPaymentMode() {
        return preferredPaymentMode;
    }

    public void setPreferredPaymentMode(Double preferredPaymentMode) {
        this.preferredPaymentMode = preferredPaymentMode;
    }

    public Double getCity() {
        return city;
    }

    public void setCity(Double city) {
        this.city = city;
    }

    public Double getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Double operatorId) {
        this.operatorId = operatorId;
    }

    public Double getTipAmount() {
        return tipAmount;
    }

    public void setTipAmount(Double tipAmount) {
        this.tipAmount = tipAmount;
    }

    public Double getTollCharge() {
        return tollCharge;
    }

    public void setTollCharge(Double tollCharge) {
        this.tollCharge = tollCharge;
    }

    public Double getLuggageCount() {
        return luggageCount;
    }

    public void setLuggageCount(Double luggageCount) {
        this.luggageCount = luggageCount;
    }

    public Double getCustomerFarePerBaggage() {
        return customerFarePerBaggage;
    }

    public void setCustomerFarePerBaggage(Double customerFarePerBaggage) {
        this.customerFarePerBaggage = customerFarePerBaggage;
    }

    public Double getNetCustomerTax() {
        return netCustomerTax;
    }

    public void setNetCustomerTax(Double netCustomerTax) {
        this.netCustomerTax = netCustomerTax;
    }

    public Double getCustomerTaxPercentage() {
        return customerTaxPercentage;
    }

    public void setCustomerTaxPercentage(Double customerTaxPercentage) {
        this.customerTaxPercentage = customerTaxPercentage;
    }

    public String getPartnerName() {
        return partnerName;
    }

    public void setPartnerName(String partnerName) {
        this.partnerName = partnerName;
    }

    public Double getIsInvoiced() {
        return isInvoiced;
    }

    public void setIsInvoiced(Double isInvoiced) {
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

    public Double getPartnerUserId() {
        return partnerUserId;
    }

    public void setPartnerUserId(Double partnerUserId) {
        this.partnerUserId = partnerUserId;
    }

    public Double getRateApp() {
        return rateApp;
    }

    public void setRateApp(Double rateApp) {
        this.rateApp = rateApp;
    }

    public RateAppDialogContent getRateAppDialogContent() {
        return rateAppDialogContent;
    }

    public void setRateAppDialogContent(RateAppDialogContent rateAppDialogContent) {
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

    public Double getBaseFare() {
        return baseFare;
    }

    public void setBaseFare(Double baseFare) {
        this.baseFare = baseFare;
    }

    public Double getFareFactor() {
        return fareFactor;
    }

    public void setFareFactor(Double fareFactor) {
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

    public Double getIsPooled() {
        return isPooled;
    }

    public void setIsPooled(Double isPooled) {
        this.isPooled = isPooled;
    }

    public Double getLuggageCharges() {
        return luggageCharges;
    }

    public void setLuggageCharges(Double luggageCharges) {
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

    public Double getTotalLuggageCharges() {
        return totalLuggageCharges;
    }

    public void setTotalLuggageCharges(Double totalLuggageCharges) {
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

    public List<Double> getShowPaymentOptionCities() {
        return showPaymentOptionCities;
    }

    public void setShowPaymentOptionCities(List<Double> showPaymentOptionCities) {
        this.showPaymentOptionCities = showPaymentOptionCities;
    }

    public String getDriverUpi() {
        return driverUpi;
    }

    public void setDriverUpi(String driverUpi) {
        this.driverUpi = driverUpi;
    }

    public Double getShowTipOption() {
        return showTipOption;
    }

    public void setShowTipOption(Double showTipOption) {
        this.showTipOption = showTipOption;
    }

}
