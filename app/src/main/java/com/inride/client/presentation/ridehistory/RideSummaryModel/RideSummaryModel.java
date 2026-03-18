
package com.inride.client.presentation.ridehistory.RideSummaryModel;

import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;


public class RideSummaryModel {

    @SerializedName("engagement_id")
    @Expose
    private Integer engagementId;
    @SerializedName("user_id")
    @Expose
    private Integer userId;
    @SerializedName("driver_id")
    @Expose
    private Integer driverId;
    @SerializedName("customer_cancellation_charges")
    @Expose
    private Integer customerCancellationCharges;
    @SerializedName("distance")
    @Expose
    private Double distance;
    @SerializedName("pickup_address")
    @Expose
    private String pickupAddress;
    @SerializedName("drop_address")
    @Expose
    private String dropAddress;
    @SerializedName("pickup_time")
    @Expose
    private String pickupTime;
    @SerializedName("drop_time")
    @Expose
    private String dropTime;
    @SerializedName("cancellation_charges")
    @Expose
    private Integer cancellationCharges;
    @SerializedName("ride_date")
    @Expose
    private String rideDate;
    @SerializedName("vehicle_type")
    @Expose
    private Integer vehicleType;
    @SerializedName("fare")
    @Expose
    private Double fare;
    @SerializedName("discount_value")
    @Expose
    private Integer discountValue;
    @SerializedName("paid_using_wallet")
    @Expose
    private Double paidUsingWallet;
    @SerializedName("paid_using_paytm")
    @Expose
    private Integer paidUsingPaytm;
    @SerializedName("preferred_payment_mode")
    @Expose
    private Integer preferredPaymentMode;
    @SerializedName("to_pay")
    @Expose
    private Integer toPay;
    @SerializedName("wait_time")
    @Expose
    private Integer waitTime;
    @SerializedName("ride_time")
    @Expose
    private Integer rideTime;
    @SerializedName("ride_type")
    @Expose
    private Integer rideType;
    @SerializedName("accept_time")
    @Expose
    private String acceptTime;
    @SerializedName("engagement_date")
    @Expose
    private String engagementDate;
    @SerializedName("status")
    @Expose
    private Integer status;
    @SerializedName("paid_using_mobikwik")
    @Expose
    private Integer paidUsingMobikwik;
    @SerializedName("paid_using_stripe")
    @Expose
    private Integer paidUsingStripe;
    @SerializedName("waiting_charges_applicable")
    @Expose
    private Integer waitingChargesApplicable;
    @SerializedName("convenience_charge")
    @Expose
    private Integer convenienceCharge;
    @SerializedName("sub_region_id")
    @Expose
    private Integer subRegionId;
    @SerializedName("pool_fare_id")
    @Expose
    private Integer poolFareId;
    @SerializedName("paid_using_freecharge")
    @Expose
    private Integer paidUsingFreecharge;
    @SerializedName("customer_fare_id")
    @Expose
    private Integer customerFareId;
    @SerializedName("driver_fare_id")
    @Expose
    private Integer driverFareId;
    @SerializedName("paid_using_razorpay")
    @Expose
    private Integer paidUsingRazorpay;
    @SerializedName("payment_mode_razorpay")
    @Expose
    private Integer paymentModeRazorpay;
    @SerializedName("city")
    @Expose
    private Integer city;
    @SerializedName("ride_end_time")
    @Expose
    private String rideEndTime;
    @SerializedName("manually_edited")
    @Expose
    private Integer manuallyEdited;
    @SerializedName("fare_discount")
    @Expose
    private Integer fareDiscount;
    @SerializedName("currency")
    @Expose
    private String currency;
    @SerializedName("distance_unit")
    @Expose
    private String distanceUnit;
    @SerializedName("operator_id")
    @Expose
    private Integer operatorId;
    @SerializedName("utc_offset")
    @Expose
    private String utcOffset;
    @SerializedName("toll_charge")
    @Expose
    private Integer tollCharge;
    @SerializedName("tip_amount")
    @Expose
    private Integer tipAmount;
    @SerializedName("luggage_count")
    @Expose
    private Integer luggageCount;
    @SerializedName("customer_fare_per_baggage")
    @Expose
    private Integer customerFarePerBaggage;
    @SerializedName("net_customer_tax")
    @Expose
    private Double netCustomerTax;
    @SerializedName("customer_tax_percentage")
    @Expose
    private Integer customerTaxPercentage;
    @SerializedName("partner_name")
    @Expose
    private String partnerName;
    @SerializedName("partner_type")
    @Expose
    private Object partnerType;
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
    @SerializedName("currency_symbol")
    @Expose
    private String currencySymbol;
    @SerializedName("is_invoiced")
    @Expose
    private Integer isInvoiced;
    @SerializedName("scheduled_ride_pickup_id")
    @Expose
    private Object scheduledRidePickupId;
    @SerializedName("addn_info")
    @Expose
    private String addnInfo;
    @SerializedName("nts_driver_details")
    @Expose
    private Object ntsDriverDetails;
    @SerializedName("nts_enabled")
    @Expose
    private Integer ntsEnabled;
    @SerializedName("driver_rating")
    @Expose
    private Integer driverRating;
    @SerializedName("skip_rating_by_customer")
    @Expose
    private Integer skipRatingByCustomer;
    @SerializedName("meter_fare_applicable")
    @Expose
    private Integer meterFareApplicable;
    @SerializedName("pool_ride_time")
    @Expose
    private Integer poolRideTime;
    @SerializedName("debt_added")
    @Expose
    private Integer debtAdded;
    @SerializedName("pf_tip_amount")
    @Expose
    private Integer pfTipAmount;
    @SerializedName("customer_cancel_request")
    @Expose
    private Object customerCancelRequest;
    @SerializedName("driver_cancel_request")
    @Expose
    private Object driverCancelRequest;
    @SerializedName("request_made_on")
    @Expose
    private String requestMadeOn;

    @SerializedName("ride_end_time_utc")
    @Expose
    private String rideEndTimeUtc;
    @SerializedName("luggage_charges")
    @Expose
    private Integer luggageCharges;
    @SerializedName("total_luggage_charges")
    @Expose
    private Integer totalLuggageCharges;
    @SerializedName("is_pooled")
    @Expose
    private Integer isPooled;
    @SerializedName("trip_total")
    @Expose
    private Integer tripTotal;
    @SerializedName("driver_name")
    @Expose
    private String driverName;
    @SerializedName("driver_car_no")
    @Expose
    private String driverCarNo;
    @SerializedName("driver_image")
    @Expose
    private String driverImage;
    @SerializedName("phone_no")
    @Expose
    private String phoneNo;
    @SerializedName("icon_set")
    @Expose
    private String iconSet;
    @SerializedName("invoice_icon")
    @Expose
    private String invoiceIcon;
    @SerializedName("driver_upi")
    @Expose
    private String driverUpi;
    @SerializedName("base_fare")
    @Expose
    private Integer baseFare;
    @SerializedName("fare_factor")
    @Expose
    private Integer fareFactor;
    @SerializedName("jugnoo_balance")
    @Expose
    private Double jugnooBalance;
    @SerializedName("last_4")
    @Expose
    private String last4;
    @SerializedName("support_data")
    @Expose
    private SupportData supportData;
    @SerializedName("rate_app")
    @Expose
    private Integer rateApp;
    @SerializedName("flag")
    @Expose
    private Integer flag;
    @SerializedName("total_rides_as_user")
    @Expose
    private Integer totalRidesAsUser;
    @SerializedName("ride_end_good_feedback_view_type")
    @Expose
    private String rideEndGoodFeedbackViewType;
    @SerializedName("show_tip_option")
    @Expose
    private Integer showTipOption;
    @SerializedName("fugu_channel_name")
    @Expose
    private String fuguChannelName;
    @SerializedName("fugu_channel_id")
    @Expose
    private String fuguChannelId;
    @SerializedName("fugu_tags")
    @Expose
    private List<String> fuguTags;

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

    public Integer getDriverId() {
        return driverId;
    }

    public void setDriverId(Integer driverId) {
        this.driverId = driverId;
    }

    public Integer getCustomerCancellationCharges() {
        return customerCancellationCharges;
    }

    public void setCustomerCancellationCharges(Integer customerCancellationCharges) {
        this.customerCancellationCharges = customerCancellationCharges;
    }

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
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

    public Integer getCancellationCharges() {
        return cancellationCharges;
    }

    public void setCancellationCharges(Integer cancellationCharges) {
        this.cancellationCharges = cancellationCharges;
    }

    public String getRideDate() {
        return rideDate;
    }

    public void setRideDate(String rideDate) {
        this.rideDate = rideDate;
    }

    public Integer getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(Integer vehicleType) {
        this.vehicleType = vehicleType;
    }

    public Double getFare() {
        return fare;
    }

    public void setFare(Double fare) {
        this.fare = fare;
    }

    public Integer getDiscountValue() {
        return discountValue;
    }

    public void setDiscountValue(Integer discountValue) {
        this.discountValue = discountValue;
    }

    public Double getPaidUsingWallet() {
        return paidUsingWallet;
    }

    public void setPaidUsingWallet(Double paidUsingWallet) {
        this.paidUsingWallet = paidUsingWallet;
    }

    public Integer getPaidUsingPaytm() {
        return paidUsingPaytm;
    }

    public void setPaidUsingPaytm(Integer paidUsingPaytm) {
        this.paidUsingPaytm = paidUsingPaytm;
    }

    public Integer getPreferredPaymentMode() {
        return preferredPaymentMode;
    }

    public void setPreferredPaymentMode(Integer preferredPaymentMode) {
        this.preferredPaymentMode = preferredPaymentMode;
    }

    public Integer getToPay() {
        return toPay;
    }

    public void setToPay(Integer toPay) {
        this.toPay = toPay;
    }

    public Integer getWaitTime() {
        return waitTime;
    }

    public void setWaitTime(Integer waitTime) {
        this.waitTime = waitTime;
    }

    public Integer getRideTime() {
        return rideTime;
    }

    public void setRideTime(Integer rideTime) {
        this.rideTime = rideTime;
    }

    public Integer getRideType() {
        return rideType;
    }

    public void setRideType(Integer rideType) {
        this.rideType = rideType;
    }

    public String getAcceptTime() {
        return acceptTime;
    }

    public void setAcceptTime(String acceptTime) {
        this.acceptTime = acceptTime;
    }

    public String getEngagementDate() {
        return engagementDate;
    }

    public void setEngagementDate(String engagementDate) {
        this.engagementDate = engagementDate;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getPaidUsingMobikwik() {
        return paidUsingMobikwik;
    }

    public void setPaidUsingMobikwik(Integer paidUsingMobikwik) {
        this.paidUsingMobikwik = paidUsingMobikwik;
    }

    public Integer getPaidUsingStripe() {
        return paidUsingStripe;
    }

    public void setPaidUsingStripe(Integer paidUsingStripe) {
        this.paidUsingStripe = paidUsingStripe;
    }

    public Integer getWaitingChargesApplicable() {
        return waitingChargesApplicable;
    }

    public void setWaitingChargesApplicable(Integer waitingChargesApplicable) {
        this.waitingChargesApplicable = waitingChargesApplicable;
    }

    public Integer getConvenienceCharge() {
        return convenienceCharge;
    }

    public void setConvenienceCharge(Integer convenienceCharge) {
        this.convenienceCharge = convenienceCharge;
    }

    public Integer getSubRegionId() {
        return subRegionId;
    }

    public void setSubRegionId(Integer subRegionId) {
        this.subRegionId = subRegionId;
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

    public Integer getCustomerFareId() {
        return customerFareId;
    }

    public void setCustomerFareId(Integer customerFareId) {
        this.customerFareId = customerFareId;
    }

    public Integer getDriverFareId() {
        return driverFareId;
    }

    public void setDriverFareId(Integer driverFareId) {
        this.driverFareId = driverFareId;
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

    public Integer getCity() {
        return city;
    }

    public void setCity(Integer city) {
        this.city = city;
    }

    public String getRideEndTime() {
        return rideEndTime;
    }

    public void setRideEndTime(String rideEndTime) {
        this.rideEndTime = rideEndTime;
    }

    public Integer getManuallyEdited() {
        return manuallyEdited;
    }

    public void setManuallyEdited(Integer manuallyEdited) {
        this.manuallyEdited = manuallyEdited;
    }

    public Integer getFareDiscount() {
        return fareDiscount;
    }

    public void setFareDiscount(Integer fareDiscount) {
        this.fareDiscount = fareDiscount;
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

    public Integer getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Integer operatorId) {
        this.operatorId = operatorId;
    }

    public String getUtcOffset() {
        return utcOffset;
    }

    public void setUtcOffset(String utcOffset) {
        this.utcOffset = utcOffset;
    }

    public Integer getTollCharge() {
        return tollCharge;
    }

    public void setTollCharge(Integer tollCharge) {
        this.tollCharge = tollCharge;
    }

    public Integer getTipAmount() {
        return tipAmount;
    }

    public void setTipAmount(Integer tipAmount) {
        this.tipAmount = tipAmount;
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

    public Object getPartnerType() {
        return partnerType;
    }

    public void setPartnerType(Object partnerType) {
        this.partnerType = partnerType;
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

    public String getCurrencySymbol() {
        return currencySymbol;
    }

    public void setCurrencySymbol(String currencySymbol) {
        this.currencySymbol = currencySymbol;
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

    public String getAddnInfo() {
        return addnInfo;
    }

    public void setAddnInfo(String addnInfo) {
        this.addnInfo = addnInfo;
    }

    public Object getNtsDriverDetails() {
        return ntsDriverDetails;
    }

    public void setNtsDriverDetails(Object ntsDriverDetails) {
        this.ntsDriverDetails = ntsDriverDetails;
    }

    public Integer getNtsEnabled() {
        return ntsEnabled;
    }

    public void setNtsEnabled(Integer ntsEnabled) {
        this.ntsEnabled = ntsEnabled;
    }

    public Integer getDriverRating() {
        return driverRating;
    }

    public void setDriverRating(Integer driverRating) {
        this.driverRating = driverRating;
    }

    public Integer getSkipRatingByCustomer() {
        return skipRatingByCustomer;
    }

    public void setSkipRatingByCustomer(Integer skipRatingByCustomer) {
        this.skipRatingByCustomer = skipRatingByCustomer;
    }

    public Integer getMeterFareApplicable() {
        return meterFareApplicable;
    }

    public void setMeterFareApplicable(Integer meterFareApplicable) {
        this.meterFareApplicable = meterFareApplicable;
    }

    public Integer getPoolRideTime() {
        return poolRideTime;
    }

    public void setPoolRideTime(Integer poolRideTime) {
        this.poolRideTime = poolRideTime;
    }

    public Integer getDebtAdded() {
        return debtAdded;
    }

    public void setDebtAdded(Integer debtAdded) {
        this.debtAdded = debtAdded;
    }

    public Integer getPfTipAmount() {
        return pfTipAmount;
    }

    public void setPfTipAmount(Integer pfTipAmount) {
        this.pfTipAmount = pfTipAmount;
    }

    public Object getCustomerCancelRequest() {
        return customerCancelRequest;
    }

    public void setCustomerCancelRequest(Object customerCancelRequest) {
        this.customerCancelRequest = customerCancelRequest;
    }

    public Object getDriverCancelRequest() {
        return driverCancelRequest;
    }

    public void setDriverCancelRequest(Object driverCancelRequest) {
        this.driverCancelRequest = driverCancelRequest;
    }

    public String getRequestMadeOn() {
        return requestMadeOn;
    }

    public void setRequestMadeOn(String requestMadeOn) {
        this.requestMadeOn = requestMadeOn;
    }



    public String getRideEndTimeUtc() {
        return rideEndTimeUtc;
    }

    public void setRideEndTimeUtc(String rideEndTimeUtc) {
        this.rideEndTimeUtc = rideEndTimeUtc;
    }

    public Integer getLuggageCharges() {
        return luggageCharges;
    }

    public void setLuggageCharges(Integer luggageCharges) {
        this.luggageCharges = luggageCharges;
    }

    public Integer getTotalLuggageCharges() {
        return totalLuggageCharges;
    }

    public void setTotalLuggageCharges(Integer totalLuggageCharges) {
        this.totalLuggageCharges = totalLuggageCharges;
    }

    public Integer getIsPooled() {
        return isPooled;
    }

    public void setIsPooled(Integer isPooled) {
        this.isPooled = isPooled;
    }

    public Integer getTripTotal() {
        return tripTotal;
    }

    public void setTripTotal(Integer tripTotal) {
        this.tripTotal = tripTotal;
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

    public String getDriverImage() {
        return driverImage;
    }

    public void setDriverImage(String driverImage) {
        this.driverImage = driverImage;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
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

    public String getDriverUpi() {
        return driverUpi;
    }

    public void setDriverUpi(String driverUpi) {
        this.driverUpi = driverUpi;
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

    public Double getJugnooBalance() {
        return jugnooBalance;
    }

    public void setJugnooBalance(Double jugnooBalance) {
        this.jugnooBalance = jugnooBalance;
    }

    public String getLast4() {
        return last4;
    }

    public void setLast4(String last4) {
        this.last4 = last4;
    }

    public SupportData getSupportData() {
        return supportData;
    }

    public void setSupportData(SupportData supportData) {
        this.supportData = supportData;
    }

    public Integer getRateApp() {
        return rateApp;
    }

    public void setRateApp(Integer rateApp) {
        this.rateApp = rateApp;
    }

    public Integer getFlag() {
        return flag;
    }

    public void setFlag(Integer flag) {
        this.flag = flag;
    }

    public Integer getTotalRidesAsUser() {
        return totalRidesAsUser;
    }

    public void setTotalRidesAsUser(Integer totalRidesAsUser) {
        this.totalRidesAsUser = totalRidesAsUser;
    }

    public String getRideEndGoodFeedbackViewType() {
        return rideEndGoodFeedbackViewType;
    }

    public void setRideEndGoodFeedbackViewType(String rideEndGoodFeedbackViewType) {
        this.rideEndGoodFeedbackViewType = rideEndGoodFeedbackViewType;
    }

    public Integer getShowTipOption() {
        return showTipOption;
    }

    public void setShowTipOption(Integer showTipOption) {
        this.showTipOption = showTipOption;
    }

    public String getFuguChannelName() {
        return fuguChannelName;
    }

    public void setFuguChannelName(String fuguChannelName) {
        this.fuguChannelName = fuguChannelName;
    }

    public String getFuguChannelId() {
        return fuguChannelId;
    }

    public void setFuguChannelId(String fuguChannelId) {
        this.fuguChannelId = fuguChannelId;
    }

    public List<String> getFuguTags() {
        return fuguTags;
    }

    public void setFuguTags(List<String> fuguTags) {
        this.fuguTags = fuguTags;
    }

}
