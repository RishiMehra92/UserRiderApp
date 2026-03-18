
package com.inride.client.domain.models.LoginOtp;

import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import com.inride.client.domain.models.OutStandingAmount;

public class Autos {

    @SerializedName("drivers")
    @Expose
    private List<Driver> drivers = null;
    @SerializedName("currency")
    @Expose
    private String currency;
    @SerializedName("show_region_specific_fare")
    @Expose
    private Integer showRegionSpecificFare;
    @SerializedName("bottom_request_ui_enabled")
    @Expose
    private Integer bottomRequestUiEnabled;
    @SerializedName("bottom_request_ui_enabled_v2")
    @Expose
    private Integer bottomRequestUiEnabledV2;
    @SerializedName("status")
    @Expose
    private Status status;
    @SerializedName("currency_symbol")
    @Expose
    private String currencySymbol;
    @SerializedName("total_rides_as_user")
    @Expose
    private Integer totalRidesAsUser;

    @SerializedName("cancellation")
    @Expose
    private Cancellation cancellation;


    @SerializedName("bad_rating_reasons")
    @Expose
    private List<String> badRatingReasons = null;
    @SerializedName("last_ride")
    @Expose
    private LastRide lastRide;

    @SerializedName("operational_hours_data")
    @Expose
    private OperationalHoursData operationalHoursData;
    @SerializedName("vehicle_model_min_year")
    @Expose
    private Integer vehicleModelMinYear;
    @SerializedName("google_key")
    @Expose
    private String googleKey;
    @SerializedName("current_user_status")
    @Expose
    private Integer currentUserStatus;
    @SerializedName("country_code")
    @Expose
    private Integer countryCode;
    @SerializedName("distance_unit")
    @Expose
    private String distanceUnit;
    @SerializedName("currency_precision")
    @Expose
    private Integer currencyPrecision;
    @SerializedName("gender")
    @Expose
    private Integer gender;
    @SerializedName("date_of_birth")
    @Expose
    private String dateOfBirth;
    @SerializedName("resend_email_invoice_enabled")
    @Expose
    private Integer resendEmailInvoiceEnabled;
    @SerializedName("customer_verification_status")
    @Expose
    private Integer customerVerificationStatus;
    @SerializedName("preferred_gender")
    @Expose
    private Integer preferredGender;
    @SerializedName("fugu_app_type")
    @Expose
    private Integer fuguAppType;
    @SerializedName("is_driver_preference_enabled")
    @Expose
    private Integer isDriverPreferenceEnabled;
    @SerializedName("refer_all_status_login")
    @Expose
    private Integer referAllStatusLogin;
    @SerializedName("confirm_screen_fare_estimate_enabled")
    @Expose
    private Integer confirmScreenFareEstimateEnabled;
    @SerializedName("show_in_account")
    @Expose
    private String showInAccount;
    @SerializedName("customer_location_update_interval")
    @Expose
    private String customerLocationUpdateInterval;
    @SerializedName("customer_fetch_inride_path_interval")
    @Expose
    private String customerFetchInridePathInterval;
    @SerializedName("customer_fetch_driver_location_interval")
    @Expose
    private String customerFetchDriverLocationInterval;
    @SerializedName("show_about")
    @Expose
    private Integer showAbout;
    @SerializedName("ride_feedback_rating_bar")
    @Expose
    private Integer rideFeedbackRatingBar;
    @SerializedName("show_promo")
    @Expose
    private Integer showPromo;
    @SerializedName("default_lang")
    @Expose
    private String defaultLang;
    @SerializedName("show_skip_onboarding")
    @Expose
    private Integer showSkipOnboarding;
    @SerializedName("customer_support_number")
    @Expose
    private String customerSupportNumber;
    @SerializedName("customer_support_email")
    @Expose
    private String customerSupportEmail;
    @SerializedName("customer_support_email_subject")
    @Expose
    private String customerSupportEmailSubject;
    @SerializedName("tip_enabled")
    @Expose
    private String tipEnabled;
    @SerializedName("customer_gender_filter")
    @Expose
    private String customerGenderFilter;
    @SerializedName("customer_dob_input")
    @Expose
    private String customerDobInput;
    @SerializedName("bid_request_ride_timeout")
    @Expose
    private Integer bidRequestRideTimeout;
    @SerializedName("bid_timeout")
    @Expose
    private Integer bidTimeout;
    @SerializedName("promotions")
    @Expose
    private List<Promotion> promotions = null;
    @SerializedName("fare_factor")
    @Expose
    private Integer fareFactor;
    @SerializedName("driver_fare_factor")
    @Expose
    private Integer driverFareFactor;
    @SerializedName("priority_tip_category")
    @Expose
    private Integer priorityTipCategory;
    @SerializedName("coupons")
    @Expose
    private List<Object> coupons = null;
    @SerializedName("ride_end_good_feedback_text")
    @Expose
    private String rideEndGoodFeedbackText;
    @SerializedName("ride_end_good_feedback_view_type")
    @Expose
    private String rideEndGoodFeedbackViewType;
    @SerializedName("campaigns")
    @Expose
    private Campaigns campaigns;
    @SerializedName("pool_destination_popup_text1")
    @Expose
    private String poolDestinationPopupText1;
    @SerializedName("pool_destination_popup_text2")
    @Expose
    private String poolDestinationPopupText2;
    @SerializedName("pool_destination_popup_text3")
    @Expose
    private String poolDestinationPopupText3;
    @SerializedName("show_pokemon_data")
    @Expose
    private String showPokemonData;
    @SerializedName("cancellation_charges_popup_text_line1")
    @Expose
    private String cancellationChargesPopupTextLine1;
    @SerializedName("cancellation_charges_popup_text_line2")
    @Expose
    private String cancellationChargesPopupTextLine2;
    @SerializedName("ride_summary_text")
    @Expose
    private String rideSummaryText;
    @SerializedName("base_fare_pool_text")
    @Expose
    private String baseFarePoolText;
    @SerializedName("use_recent_loc_at_request")
    @Expose
    private Integer useRecentLocAtRequest;
    @SerializedName("use_recent_loc_auto_snap_min_distance")
    @Expose
    private Integer useRecentLocAutoSnapMinDistance;
    @SerializedName("use_recent_loc_auto_snap_max_distance")
    @Expose
    private Integer useRecentLocAutoSnapMaxDistance;
    @SerializedName("schedule_ride_enabled")
    @Expose
    private Boolean scheduleRideEnabled;
    @SerializedName("customer_tip_values")
    @Expose
    private String customerTipValues;

    @SerializedName("popup_data")
    @Expose
    private PopupData popupData;

    @SerializedName("outStandingAmount")
    @Expose
    private OutStandingAmount outStandingAmount;

    @SerializedName("default_cities")
    @Expose
    private List<DefaultCity> defaultCities;

    public List<DefaultCity> getDefaultCities() {
        return defaultCities;
    }

    public void setDefaultCities(List<DefaultCity> defaultCities) {
        this.defaultCities = defaultCities;
    }

    public List<Driver> getDrivers() {
        return drivers;
    }

    public void setDrivers(List<Driver> drivers) {
        this.drivers = drivers;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Integer getShowRegionSpecificFare() {
        return showRegionSpecificFare;
    }

    public void setShowRegionSpecificFare(Integer showRegionSpecificFare) {
        this.showRegionSpecificFare = showRegionSpecificFare;
    }

    public Integer getBottomRequestUiEnabled() {
        return bottomRequestUiEnabled;
    }

    public void setBottomRequestUiEnabled(Integer bottomRequestUiEnabled) {
        this.bottomRequestUiEnabled = bottomRequestUiEnabled;
    }

    public Integer getBottomRequestUiEnabledV2() {
        return bottomRequestUiEnabledV2;
    }

    public void setBottomRequestUiEnabledV2(Integer bottomRequestUiEnabledV2) {
        this.bottomRequestUiEnabledV2 = bottomRequestUiEnabledV2;
    }

    public Cancellation getCancellation() {
        return cancellation;
    }

    public void setCancellation(Cancellation cancellation) {
        this.cancellation = cancellation;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getCurrencySymbol() {
        return currencySymbol;
    }

    public void setCurrencySymbol(String currencySymbol) {
        this.currencySymbol = currencySymbol;
    }

    public Integer getTotalRidesAsUser() {
        return totalRidesAsUser;
    }

    public void setTotalRidesAsUser(Integer totalRidesAsUser) {
        this.totalRidesAsUser = totalRidesAsUser;
    }

    public List<String> getBadRatingReasons() {
        return badRatingReasons;
    }

    public void setBadRatingReasons(List<String> badRatingReasons) {
        this.badRatingReasons = badRatingReasons;
    }

    public LastRide getLastRide() {
        return lastRide;
    }

    public void setLastRide(LastRide lastRide) {
        this.lastRide = lastRide;
    }

    public OperationalHoursData getOperationalHoursData() {
        return operationalHoursData;
    }

    public void setOperationalHoursData(OperationalHoursData operationalHoursData) {
        this.operationalHoursData = operationalHoursData;
    }

    public Integer getVehicleModelMinYear() {
        return vehicleModelMinYear;
    }

    public void setVehicleModelMinYear(Integer vehicleModelMinYear) {
        this.vehicleModelMinYear = vehicleModelMinYear;
    }

    public String getGoogleKey() {
        return googleKey;
    }

    public void setGoogleKey(String googleKey) {
        this.googleKey = googleKey;
    }

    public Integer getCurrentUserStatus() {
        return currentUserStatus;
    }

    public void setCurrentUserStatus(Integer currentUserStatus) {
        this.currentUserStatus = currentUserStatus;
    }

    public Integer getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(Integer countryCode) {
        this.countryCode = countryCode;
    }

    public String getDistanceUnit() {
        return distanceUnit;
    }

    public void setDistanceUnit(String distanceUnit) {
        this.distanceUnit = distanceUnit;
    }

    public Integer getCurrencyPrecision() {
        return currencyPrecision;
    }

    public void setCurrencyPrecision(Integer currencyPrecision) {
        this.currencyPrecision = currencyPrecision;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public Integer getResendEmailInvoiceEnabled() {
        return resendEmailInvoiceEnabled;
    }

    public void setResendEmailInvoiceEnabled(Integer resendEmailInvoiceEnabled) {
        this.resendEmailInvoiceEnabled = resendEmailInvoiceEnabled;
    }

    public Integer getCustomerVerificationStatus() {
        return customerVerificationStatus;
    }

    public void setCustomerVerificationStatus(Integer customerVerificationStatus) {
        this.customerVerificationStatus = customerVerificationStatus;
    }

    public Integer getPreferredGender() {
        return preferredGender;
    }

    public void setPreferredGender(Integer preferredGender) {
        this.preferredGender = preferredGender;
    }

    public Integer getFuguAppType() {
        return fuguAppType;
    }

    public void setFuguAppType(Integer fuguAppType) {
        this.fuguAppType = fuguAppType;
    }

    public Integer getIsDriverPreferenceEnabled() {
        return isDriverPreferenceEnabled;
    }

    public void setIsDriverPreferenceEnabled(Integer isDriverPreferenceEnabled) {
        this.isDriverPreferenceEnabled = isDriverPreferenceEnabled;
    }

    public Integer getReferAllStatusLogin() {
        return referAllStatusLogin;
    }

    public void setReferAllStatusLogin(Integer referAllStatusLogin) {
        this.referAllStatusLogin = referAllStatusLogin;
    }

    public Integer getConfirmScreenFareEstimateEnabled() {
        return confirmScreenFareEstimateEnabled;
    }

    public void setConfirmScreenFareEstimateEnabled(Integer confirmScreenFareEstimateEnabled) {
        this.confirmScreenFareEstimateEnabled = confirmScreenFareEstimateEnabled;
    }

    public String getShowInAccount() {
        return showInAccount;
    }

    public void setShowInAccount(String showInAccount) {
        this.showInAccount = showInAccount;
    }

    public String getCustomerLocationUpdateInterval() {
        return customerLocationUpdateInterval;
    }

    public void setCustomerLocationUpdateInterval(String customerLocationUpdateInterval) {
        this.customerLocationUpdateInterval = customerLocationUpdateInterval;
    }

    public String getCustomerFetchInridePathInterval() {
        return customerFetchInridePathInterval;
    }

    public void setCustomerFetchInridePathInterval(String customerFetchInridePathInterval) {
        this.customerFetchInridePathInterval = customerFetchInridePathInterval;
    }

    public String getCustomerFetchDriverLocationInterval() {
        return customerFetchDriverLocationInterval;
    }

    public void setCustomerFetchDriverLocationInterval(String customerFetchDriverLocationInterval) {
        this.customerFetchDriverLocationInterval = customerFetchDriverLocationInterval;
    }

    public Integer getShowAbout() {
        return showAbout;
    }

    public void setShowAbout(Integer showAbout) {
        this.showAbout = showAbout;
    }

    public Integer getRideFeedbackRatingBar() {
        return rideFeedbackRatingBar;
    }

    public void setRideFeedbackRatingBar(Integer rideFeedbackRatingBar) {
        this.rideFeedbackRatingBar = rideFeedbackRatingBar;
    }

    public Integer getShowPromo() {
        return showPromo;
    }

    public void setShowPromo(Integer showPromo) {
        this.showPromo = showPromo;
    }

    public String getDefaultLang() {
        return defaultLang;
    }

    public void setDefaultLang(String defaultLang) {
        this.defaultLang = defaultLang;
    }

    public Integer getShowSkipOnboarding() {
        return showSkipOnboarding;
    }

    public void setShowSkipOnboarding(Integer showSkipOnboarding) {
        this.showSkipOnboarding = showSkipOnboarding;
    }

    public String getCustomerSupportNumber() {
        return customerSupportNumber;
    }

    public void setCustomerSupportNumber(String customerSupportNumber) {
        this.customerSupportNumber = customerSupportNumber;
    }

    public String getCustomerSupportEmail() {
        return customerSupportEmail;
    }

    public void setCustomerSupportEmail(String customerSupportEmail) {
        this.customerSupportEmail = customerSupportEmail;
    }

    public String getCustomerSupportEmailSubject() {
        return customerSupportEmailSubject;
    }

    public void setCustomerSupportEmailSubject(String customerSupportEmailSubject) {
        this.customerSupportEmailSubject = customerSupportEmailSubject;
    }

    public String getTipEnabled() {
        return tipEnabled;
    }

    public void setTipEnabled(String tipEnabled) {
        this.tipEnabled = tipEnabled;
    }

    public String getCustomerGenderFilter() {
        return customerGenderFilter;
    }

    public void setCustomerGenderFilter(String customerGenderFilter) {
        this.customerGenderFilter = customerGenderFilter;
    }

    public String getCustomerDobInput() {
        return customerDobInput;
    }

    public void setCustomerDobInput(String customerDobInput) {
        this.customerDobInput = customerDobInput;
    }

    public Integer getBidRequestRideTimeout() {
        return bidRequestRideTimeout;
    }

    public void setBidRequestRideTimeout(Integer bidRequestRideTimeout) {
        this.bidRequestRideTimeout = bidRequestRideTimeout;
    }

    public Integer getBidTimeout() {
        return bidTimeout;
    }

    public void setBidTimeout(Integer bidTimeout) {
        this.bidTimeout = bidTimeout;
    }

    public List<Promotion> getPromotions() {
        return promotions;
    }

    public void setPromotions(List<Promotion> promotions) {
        this.promotions = promotions;
    }

    public Integer getFareFactor() {
        return fareFactor;
    }

    public void setFareFactor(Integer fareFactor) {
        this.fareFactor = fareFactor;
    }

    public Integer getDriverFareFactor() {
        return driverFareFactor;
    }

    public void setDriverFareFactor(Integer driverFareFactor) {
        this.driverFareFactor = driverFareFactor;
    }

    public Integer getPriorityTipCategory() {
        return priorityTipCategory;
    }

    public void setPriorityTipCategory(Integer priorityTipCategory) {
        this.priorityTipCategory = priorityTipCategory;
    }

    public List<Object> getCoupons() {
        return coupons;
    }

    public void setCoupons(List<Object> coupons) {
        this.coupons = coupons;
    }

    public String getRideEndGoodFeedbackText() {
        return rideEndGoodFeedbackText;
    }

    public void setRideEndGoodFeedbackText(String rideEndGoodFeedbackText) {
        this.rideEndGoodFeedbackText = rideEndGoodFeedbackText;
    }

    public String getRideEndGoodFeedbackViewType() {
        return rideEndGoodFeedbackViewType;
    }

    public void setRideEndGoodFeedbackViewType(String rideEndGoodFeedbackViewType) {
        this.rideEndGoodFeedbackViewType = rideEndGoodFeedbackViewType;
    }

    public Campaigns getCampaigns() {
        return campaigns;
    }

    public void setCampaigns(Campaigns campaigns) {
        this.campaigns = campaigns;
    }

    public String getPoolDestinationPopupText1() {
        return poolDestinationPopupText1;
    }

    public void setPoolDestinationPopupText1(String poolDestinationPopupText1) {
        this.poolDestinationPopupText1 = poolDestinationPopupText1;
    }

    public String getPoolDestinationPopupText2() {
        return poolDestinationPopupText2;
    }

    public void setPoolDestinationPopupText2(String poolDestinationPopupText2) {
        this.poolDestinationPopupText2 = poolDestinationPopupText2;
    }

    public String getPoolDestinationPopupText3() {
        return poolDestinationPopupText3;
    }

    public void setPoolDestinationPopupText3(String poolDestinationPopupText3) {
        this.poolDestinationPopupText3 = poolDestinationPopupText3;
    }

    public String getShowPokemonData() {
        return showPokemonData;
    }

    public void setShowPokemonData(String showPokemonData) {
        this.showPokemonData = showPokemonData;
    }

    public String getCancellationChargesPopupTextLine1() {
        return cancellationChargesPopupTextLine1;
    }

    public void setCancellationChargesPopupTextLine1(String cancellationChargesPopupTextLine1) {
        this.cancellationChargesPopupTextLine1 = cancellationChargesPopupTextLine1;
    }

    public String getCancellationChargesPopupTextLine2() {
        return cancellationChargesPopupTextLine2;
    }

    public void setCancellationChargesPopupTextLine2(String cancellationChargesPopupTextLine2) {
        this.cancellationChargesPopupTextLine2 = cancellationChargesPopupTextLine2;
    }

    public String getRideSummaryText() {
        return rideSummaryText;
    }

    public void setRideSummaryText(String rideSummaryText) {
        this.rideSummaryText = rideSummaryText;
    }

    public String getBaseFarePoolText() {
        return baseFarePoolText;
    }

    public void setBaseFarePoolText(String baseFarePoolText) {
        this.baseFarePoolText = baseFarePoolText;
    }

    public Integer getUseRecentLocAtRequest() {
        return useRecentLocAtRequest;
    }

    public void setUseRecentLocAtRequest(Integer useRecentLocAtRequest) {
        this.useRecentLocAtRequest = useRecentLocAtRequest;
    }

    public Integer getUseRecentLocAutoSnapMinDistance() {
        return useRecentLocAutoSnapMinDistance;
    }

    public void setUseRecentLocAutoSnapMinDistance(Integer useRecentLocAutoSnapMinDistance) {
        this.useRecentLocAutoSnapMinDistance = useRecentLocAutoSnapMinDistance;
    }

    public Integer getUseRecentLocAutoSnapMaxDistance() {
        return useRecentLocAutoSnapMaxDistance;
    }

    public void setUseRecentLocAutoSnapMaxDistance(Integer useRecentLocAutoSnapMaxDistance) {
        this.useRecentLocAutoSnapMaxDistance = useRecentLocAutoSnapMaxDistance;
    }

    public Boolean getScheduleRideEnabled() {
        return scheduleRideEnabled;
    }

    public void setScheduleRideEnabled(Boolean scheduleRideEnabled) {
        this.scheduleRideEnabled = scheduleRideEnabled;
    }

    public String getCustomerTipValues() {
        return customerTipValues;
    }

    public void setCustomerTipValues(String customerTipValues) {
        this.customerTipValues = customerTipValues;
    }

    public PopupData getPopupData() {
        return popupData;
    }

    public void setPopupData(PopupData popupData) {
        this.popupData = popupData;
    }

    public OutStandingAmount getOutStandingAmount() {
        return outStandingAmount;
    }

    public void setOutStandingAmount(OutStandingAmount outStandingAmount) {
        this.outStandingAmount = outStandingAmount;
    }
}
