package com.inride.client.data.remote.response.finddriver;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class RegionFare {

@SerializedName("fare")
@Expose
private Integer fare;
@SerializedName("min_fare")
@Expose
private Double minFare;
@SerializedName("max_fare")
@Expose
private Double maxFare;
@SerializedName("original_fare")
@Expose
private Integer originalFare;
@SerializedName("min_original_fare")
@Expose
private Double minOriginalFare;
@SerializedName("max_original_fare")
@Expose
private Double maxOriginalFare;
@SerializedName("ride_distance")
@Expose
private Double rideDistance;
@SerializedName("min_ride_time")
@Expose
private Double minRideTime;
@SerializedName("max_ride_time")
@Expose
private Double maxRideTime;
@SerializedName("convenience_charge")
@Expose
private Double convenienceCharge;
@SerializedName("flat_charges")
@Expose
private Object flatCharges;
@SerializedName("currency")
@Expose
private String currency;
@SerializedName("currency_symbol")
@Expose
private String currencySymbol;
@SerializedName("fare_float")
@Expose
private Integer fareFloat;
@SerializedName("toll_charge")
@Expose
private Integer tollCharge;
@SerializedName("striked_fare_text")
@Expose
private String strikedFareText;
@SerializedName("fare_text")
@Expose
private String fareText;
@SerializedName("distance_unit")
@Expose
private String distanceUnit;
@SerializedName("customer_fare_factor")
@Expose
private Integer customerFareFactor;
@SerializedName("driver_fare_factor")
@Expose
private Integer driverFareFactor;
@SerializedName("discount")
@Expose
private Integer discount;
@SerializedName("nts_enabled")
@Expose
private Integer ntsEnabled;
@SerializedName("pool_fare_id")
@Expose
private Integer poolFareId;

public Integer getFare() {
return fare;
}

public void setFare(Integer fare) {
this.fare = fare;
}

public Double getMinFare() {
return minFare;
}

public void setMinFare(Double minFare) {
this.minFare = minFare;
}

public Double getMaxFare() {
return maxFare;
}

public void setMaxFare(Double maxFare) {
this.maxFare = maxFare;
}

public Integer getOriginalFare() {
return originalFare;
}

public void setOriginalFare(Integer originalFare) {
this.originalFare = originalFare;
}

public Double getMinOriginalFare() {
return minOriginalFare;
}

public void setMinOriginalFare(Double minOriginalFare) {
this.minOriginalFare = minOriginalFare;
}

public Double getMaxOriginalFare() {
return maxOriginalFare;
}

public void setMaxOriginalFare(Double maxOriginalFare) {
this.maxOriginalFare = maxOriginalFare;
}

public Double getRideDistance() {
return rideDistance;
}

public void setRideDistance(Double rideDistance) {
this.rideDistance = rideDistance;
}

public Double getMinRideTime() {
return minRideTime;
}

public void setMinRideTime(Double minRideTime) {
this.minRideTime = minRideTime;
}

public Double getMaxRideTime() {
return maxRideTime;
}

public void setMaxRideTime(Double maxRideTime) {
this.maxRideTime = maxRideTime;
}

public Double getConvenienceCharge() {
return convenienceCharge;
}

public void setConvenienceCharge(Double convenienceCharge) {
this.convenienceCharge = convenienceCharge;
}

public Object getFlatCharges() {
return flatCharges;
}

public void setFlatCharges(Object flatCharges) {
this.flatCharges = flatCharges;
}

public String getCurrency() {
return currency;
}

public void setCurrency(String currency) {
this.currency = currency;
}

public String getCurrencySymbol() {
return currencySymbol;
}

public void setCurrencySymbol(String currencySymbol) {
this.currencySymbol = currencySymbol;
}

public Integer getFareFloat() {
return fareFloat;
}

public void setFareFloat(Integer fareFloat) {
this.fareFloat = fareFloat;
}

public Integer getTollCharge() {
return tollCharge;
}

public void setTollCharge(Integer tollCharge) {
this.tollCharge = tollCharge;
}

public String getStrikedFareText() {
return strikedFareText;
}

public void setStrikedFareText(String strikedFareText) {
this.strikedFareText = strikedFareText;
}

public String getFareText() {
return fareText;
}

public void setFareText(String fareText) {
this.fareText = fareText;
}

public String getDistanceUnit() {
return distanceUnit;
}

public void setDistanceUnit(String distanceUnit) {
this.distanceUnit = distanceUnit;
}

public Integer getCustomerFareFactor() {
return customerFareFactor;
}

public void setCustomerFareFactor(Integer customerFareFactor) {
this.customerFareFactor = customerFareFactor;
}

public Integer getDriverFareFactor() {
return driverFareFactor;
}

public void setDriverFareFactor(Integer driverFareFactor) {
this.driverFareFactor = driverFareFactor;
}

public Integer getDiscount() {
return discount;
}

public void setDiscount(Integer discount) {
this.discount = discount;
}

public Integer getNtsEnabled() {
return ntsEnabled;
}

public void setNtsEnabled(Integer ntsEnabled) {
this.ntsEnabled = ntsEnabled;
}

public Integer getPoolFareId() {
return poolFareId;
}

public void setPoolFareId(Integer poolFareId) {
this.poolFareId = poolFareId;
}

}