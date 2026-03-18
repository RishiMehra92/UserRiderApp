package com.inride.client.data.remote.response.finddriver;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

import com.inride.client.domain.models.LoginOtp.OperationalHoursData;

public class FindADriverResponse {

@SerializedName("flag")
@Expose
private Integer flag;
@SerializedName("drivers")
@Expose
private List<Driver> drivers = null;
@SerializedName("fare_factor")
@Expose
private Integer fareFactor;
@SerializedName("driver_fare_factor")
@Expose
private Integer driverFareFactor;
@SerializedName("priority_tip_category")
@Expose
private Integer priorityTipCategory;
@SerializedName("promotions")
@Expose
private List<Promotion> promotions = null;
@SerializedName("coupons")
@Expose
private List<Object> coupons = null;

@SerializedName("autos_promotions")
@Expose
private List<AutosPromotion> autosPromotions = null;

@SerializedName("fare_structure")
@Expose
private List<FareStructure> fareStructure = null;
@SerializedName("regions")
@Expose
private List<Region> regions = null;
@SerializedName("fresh_available")
@Expose
private Integer freshAvailable;
@SerializedName("city_id")
@Expose
private Integer cityId;



@SerializedName("topup_card_enabled")
@Expose
private Integer topupCardEnabled;

@SerializedName("currency")
@Expose
private String currency;
@SerializedName("distance_unit")
@Expose
private String distanceUnit;

@SerializedName("operational_hours_data")
@Expose
private OperationalHoursData operationalHoursData;
@SerializedName("show_region_specific_fare")
@Expose
private Integer showRegionSpecificFare;

@SerializedName("bottom_request_ui_enabled")
@Expose
private Integer bottomRequestUiEnabled;
@SerializedName("bottom_request_ui_enabled_v2")
@Expose
private Integer bottomRequestUiEnabledV2;
@SerializedName("total_rides_as_user")
@Expose
private Integer totalRidesAsUser;
@SerializedName("request_levels")
@Expose
private List<RequestLevel> requestLevels = null;

@SerializedName("customer_subscription_enabled")
@Expose
private String customerSubscriptionEnabled;

public Integer getFlag() {
return flag;
}

public void setFlag(Integer flag) {
this.flag = flag;
}

public List<Driver> getDrivers() {
return drivers;
}

public void setDrivers(List<Driver> drivers) {
this.drivers = drivers;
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

public List<Promotion> getPromotions() {
return promotions;
}

public void setPromotions(List<Promotion> promotions) {
this.promotions = promotions;
}

public List<Object> getCoupons() {
return coupons;
}

public void setCoupons(List<Object> coupons) {
this.coupons = coupons;
}

public List<AutosPromotion> getAutosPromotions() {
return autosPromotions;
}

public void setAutosPromotions(List<AutosPromotion> autosPromotions) {
this.autosPromotions = autosPromotions;
}


public List<FareStructure> getFareStructure() {
return fareStructure;
}

public void setFareStructure(List<FareStructure> fareStructure) {
this.fareStructure = fareStructure;
}

public List<Region> getRegions() {
return regions;
}

public void setRegions(List<Region> regions) {
this.regions = regions;
}

public Integer getFreshAvailable() {
return freshAvailable;
}

public void setFreshAvailable(Integer freshAvailable) {
this.freshAvailable = freshAvailable;
}


public Integer getCityId() {
return cityId;
}

public void setCityId(Integer cityId) {
this.cityId = cityId;
}


public Integer getTopupCardEnabled() {
return topupCardEnabled;
}

public void setTopupCardEnabled(Integer topupCardEnabled) {
this.topupCardEnabled = topupCardEnabled;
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


public OperationalHoursData getOperationalHoursData() {
return operationalHoursData;
}

public void setOperationalHoursData(OperationalHoursData operationalHoursData) {
this.operationalHoursData = operationalHoursData;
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

public Integer getTotalRidesAsUser() {
return totalRidesAsUser;
}

public void setTotalRidesAsUser(Integer totalRidesAsUser) {
this.totalRidesAsUser = totalRidesAsUser;
}

public List<RequestLevel> getRequestLevels() {
return requestLevels;
}

public void setRequestLevels(List<RequestLevel> requestLevels) {
this.requestLevels = requestLevels;
}

public String getCustomerSubscriptionEnabled() {
return customerSubscriptionEnabled;
}

public void setCustomerSubscriptionEnabled(String customerSubscriptionEnabled) {
this.customerSubscriptionEnabled = customerSubscriptionEnabled;
}

}