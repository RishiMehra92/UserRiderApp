package com.inride.client.data.remote.response.finddriver;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Region {

@SerializedName("region_id")
@Expose
private Integer regionId;
@SerializedName("operator_id")
@Expose
private Integer operatorId;
@SerializedName("region_name")
@Expose
private String regionName;
@SerializedName("vehicle_type")
@Expose
private Integer vehicleType;
@SerializedName("icon_set")
@Expose
private String iconSet;
@SerializedName("ride_type")
@Expose
private Integer rideType;
@SerializedName("images")
@Expose
private Images images;
@SerializedName("max_people")
@Expose
private Integer maxPeople;
@SerializedName("vehicle_properties")
@Expose
private Object vehicleProperties;
@SerializedName("destination_mandatory")
@Expose
private Integer destinationMandatory;
@SerializedName("deepindex")
@Expose
private Integer deepindex;
@SerializedName("offer_texts")
@Expose
private OfferTexts offerTexts;
@SerializedName("customer_fare_factor")
@Expose
private Integer customerFareFactor;
@SerializedName("driver_fare_factor")
@Expose
private Integer driverFareFactor;
@SerializedName("priority_tip_category")
@Expose
private Integer priorityTipCategory;
@SerializedName("show_fare_estimate")
@Expose
private Integer showFareEstimate;
@SerializedName("reverse_bidding_enabled")
@Expose
private Integer reverseBiddingEnabled;
@SerializedName("applicable_gender")
@Expose
private Integer applicableGender;
@SerializedName("packages")
@Expose
private List<Object> packages = null;
@SerializedName("fare_mandatory")
@Expose
private Integer fareMandatory;
@SerializedName("vehicle_services")
@Expose
private List<Object> vehicleServices = null;
@SerializedName("instructions")
@Expose
private List<Object> instructions = null;
@SerializedName("stations")
@Expose
private List<Object> stations = null;
@SerializedName("restricted_payment_modes")
@Expose
private List<Integer> restrictedPaymentModes = null;
@SerializedName("customer_notes_enabled")
@Expose
private Integer customerNotesEnabled;
@SerializedName("restricted_corporates")
@Expose
private List<Object> restrictedCorporates = null;
@SerializedName("disclaimer_text")
@Expose
private String disclaimerText;
@SerializedName("multiple_destinations_enabled")
@Expose
private Integer multipleDestinationsEnabled;
@SerializedName("vehicle_tax")
@Expose
private Integer vehicleTax;
@SerializedName("fareRange")
@Expose
private Integer fareRange;
@SerializedName("promo_range_fare")
@Expose
private Integer promoRangeFare;
@SerializedName("obj")
@Expose
private String obj;

@SerializedName("newFare")
@Expose
private String newFare;

@SerializedName("newFareTaxt")
@Expose
private String newFareTaxt;
@SerializedName("eta")
@Expose
private String eta;

    @SerializedName("region_fare")
    @Expose
    private RegionFare regionFare;

@SerializedName("distance")
@Expose
private String distance;

public boolean isSelected = false;
    private Boolean isBusy = false;

    public RegionFare getRegionFare() {
        return regionFare;
    }

    public void setRegionFare(RegionFare regionFare) {
        this.regionFare = regionFare;
    }

    public String getNewFare() {
        return newFare;
    }

    public void setNewFare(String newFare) {
        this.newFare = newFare;
    }

    public String getNewFareTaxt() {
        return newFareTaxt;
    }

    public void setNewFareTaxt(String newFareTaxt) {
        this.newFareTaxt = newFareTaxt;
    }

    public String getEta() {
        return eta;
    }

    public void setEta(String eta) {
        this.eta = eta;
    }

    public String getDistance() {
        return distance;
    }

    public void setDistance(String distance) {
        this.distance = distance;
    }

    public Boolean getBusy() {
        return isBusy;
    }

    public void setBusy(Boolean busy) {
        isBusy = busy;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

    public Integer getRegionId() {
return regionId;
}

public void setRegionId(Integer regionId) {
this.regionId = regionId;
}

public Integer getOperatorId() {
return operatorId;
}

public void setOperatorId(Integer operatorId) {
this.operatorId = operatorId;
}

public String getRegionName() {
return regionName;
}

public void setRegionName(String regionName) {
this.regionName = regionName;
}

public Integer getVehicleType() {
return vehicleType;
}

public void setVehicleType(Integer vehicleType) {
this.vehicleType = vehicleType;
}

public String getIconSet() {
return iconSet;
}

public void setIconSet(String iconSet) {
this.iconSet = iconSet;
}

public Integer getRideType() {
return rideType;
}

public void setRideType(Integer rideType) {
this.rideType = rideType;
}

public Images getImages() {
return images;
}

public void setImages(Images images) {
this.images = images;
}

public Integer getMaxPeople() {
return maxPeople;
}

public void setMaxPeople(Integer maxPeople) {
this.maxPeople = maxPeople;
}

public Object getVehicleProperties() {
return vehicleProperties;
}

public void setVehicleProperties(Object vehicleProperties) {
this.vehicleProperties = vehicleProperties;
}

public Integer getDestinationMandatory() {
return destinationMandatory;
}

public void setDestinationMandatory(Integer destinationMandatory) {
this.destinationMandatory = destinationMandatory;
}

public Integer getDeepindex() {
return deepindex;
}

public void setDeepindex(Integer deepindex) {
this.deepindex = deepindex;
}

public OfferTexts getOfferTexts() {
return offerTexts;
}

public void setOfferTexts(OfferTexts offerTexts) {
this.offerTexts = offerTexts;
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

public Integer getPriorityTipCategory() {
return priorityTipCategory;
}

public void setPriorityTipCategory(Integer priorityTipCategory) {
this.priorityTipCategory = priorityTipCategory;
}

public Integer getShowFareEstimate() {
return showFareEstimate;
}

public void setShowFareEstimate(Integer showFareEstimate) {
this.showFareEstimate = showFareEstimate;
}

public Integer getReverseBiddingEnabled() {
return reverseBiddingEnabled;
}

public void setReverseBiddingEnabled(Integer reverseBiddingEnabled) {
this.reverseBiddingEnabled = reverseBiddingEnabled;
}

public Integer getApplicableGender() {
return applicableGender;
}

public void setApplicableGender(Integer applicableGender) {
this.applicableGender = applicableGender;
}

public List<Object> getPackages() {
return packages;
}

public void setPackages(List<Object> packages) {
this.packages = packages;
}

public Integer getFareMandatory() {
return fareMandatory;
}

public void setFareMandatory(Integer fareMandatory) {
this.fareMandatory = fareMandatory;
}

public List<Object> getVehicleServices() {
return vehicleServices;
}

public void setVehicleServices(List<Object> vehicleServices) {
this.vehicleServices = vehicleServices;
}

public List<Object> getInstructions() {
return instructions;
}

public void setInstructions(List<Object> instructions) {
this.instructions = instructions;
}

public List<Object> getStations() {
return stations;
}

public void setStations(List<Object> stations) {
this.stations = stations;
}

public List<Integer> getRestrictedPaymentModes() {
return restrictedPaymentModes;
}

public void setRestrictedPaymentModes(List<Integer> restrictedPaymentModes) {
this.restrictedPaymentModes = restrictedPaymentModes;
}

public Integer getCustomerNotesEnabled() {
return customerNotesEnabled;
}

public void setCustomerNotesEnabled(Integer customerNotesEnabled) {
this.customerNotesEnabled = customerNotesEnabled;
}

public List<Object> getRestrictedCorporates() {
return restrictedCorporates;
}

public void setRestrictedCorporates(List<Object> restrictedCorporates) {
this.restrictedCorporates = restrictedCorporates;
}

public String getDisclaimerText() {
return disclaimerText;
}

public void setDisclaimerText(String disclaimerText) {
this.disclaimerText = disclaimerText;
}

public Integer getMultipleDestinationsEnabled() {
return multipleDestinationsEnabled;
}

public void setMultipleDestinationsEnabled(Integer multipleDestinationsEnabled) {
this.multipleDestinationsEnabled = multipleDestinationsEnabled;
}

public Integer getVehicleTax() {
return vehicleTax;
}

public void setVehicleTax(Integer vehicleTax) {
this.vehicleTax = vehicleTax;
}

public Integer getFareRange() {
return fareRange;
}

public void setFareRange(Integer fareRange) {
this.fareRange = fareRange;
}

public Integer getPromoRangeFare() {
return promoRangeFare;
}

public void setPromoRangeFare(Integer promoRangeFare) {
this.promoRangeFare = promoRangeFare;
}

public String getObj() {
return obj;
}

public void setObj(String obj) {
this.obj = obj;
}

}