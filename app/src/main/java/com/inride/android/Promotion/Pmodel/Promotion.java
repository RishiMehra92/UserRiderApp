
package com.inride.android.Promotion.Pmodel;

import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Promotion {

    @SerializedName("promo_id")
    @Expose
    private Integer promoId;
    @SerializedName("title")
    @Expose
    private String title;
    @SerializedName("promo_type")
    @Expose
    private Integer promoType;
    @SerializedName("multiple_locations_allowed")
    @Expose
    private Integer multipleLocationsAllowed;
    @SerializedName("benefit_type")
    @Expose
    private Integer benefitType;
    @SerializedName("cashback_percentage")
    @Expose
    private Integer cashbackPercentage;
    @SerializedName("pickup_latitude")
    @Expose
    private Integer pickupLatitude;
    @SerializedName("pickup_longitude")
    @Expose
    private Integer pickupLongitude;
    @SerializedName("pickup_radius")
    @Expose
    private Integer pickupRadius;
    @SerializedName("drop_latitude")
    @Expose
    private Integer dropLatitude;
    @SerializedName("is_active")
    @Expose
    private Integer isActive;
    @SerializedName("promo_provider")
    @Expose
    private Integer promoProvider;
    @SerializedName("discount_maximum")
    @Expose
    private Integer discountMaximum;
    @SerializedName("city")
    @Expose
    private Integer city;
    @SerializedName("start_time")
    @Expose
    private String startTime;
    @SerializedName("end_time")
    @Expose
    private String endTime;
    @SerializedName("start_from")
    @Expose
    private String startFrom;
    @SerializedName("end_on")
    @Expose
    private String endOn;
    @SerializedName("drop_longitude")
    @Expose
    private Integer dropLongitude;
    @SerializedName("drop_radius")
    @Expose
    private Integer dropRadius;
    @SerializedName("locations_coordinates")
    @Expose
    private String locationsCoordinates;
    @SerializedName("max_allowed")
    @Expose
    private Integer maxAllowed;
    @SerializedName("terms_n_conds")
    @Expose
    private String termsNConds;
    @SerializedName("per_user_limit")
    @Expose
    private Integer perUserLimit;
    @SerializedName("is_selected")
    @Expose
    private Integer isSelected;
    @SerializedName("allowed_vehicles")
    @Expose
    private List<Integer> allowedVehicles = null;
    @SerializedName("per_day_limit")
    @Expose
    private Integer perDayLimit;
    @SerializedName("operator_id")
    @Expose
    private Integer operatorId;
    @SerializedName("is_pass")
    @Expose
    private Object isPass;
    @SerializedName("amount")
    @Expose
    private Object amount;
    @SerializedName("validity")
    @Expose
    private Object validity;
    @SerializedName("is_first_registration")
    @Expose
    private Integer isFirstRegistration;
    @SerializedName("is_category")
    @Expose
    private Integer isCategory;
    @SerializedName("category_id")
    @Expose
    private Integer categoryId;
    @SerializedName("promo_image")
    @Expose
    private String promoImage;
    @SerializedName("bg_color")
    @Expose
    private String bgColor;
    @SerializedName("font_color")
    @Expose
    private String fontColor;
    @SerializedName("sub_desc")
    @Expose
    private String subDesc;
    @SerializedName("user_used_promo")
    @Expose
    private String userUsedPromo;
    @SerializedName("ride_area")
    @Expose
    private String rideArea;
    @SerializedName("num_txns")
    @Expose
    private Integer numTxns;
    @SerializedName("toRides")
    @Expose
    private Object toRides;
    @SerializedName("fromRides")
    @Expose
    private Object fromRides;
    @SerializedName("remove_coupons")
    @Expose
    private Integer removeCoupons;
    @SerializedName("todays_txns")
    @Expose
    private Integer todaysTxns;
    @SerializedName("validity_text")
    @Expose
    private String validityText;
    @SerializedName("promo_text")
    @Expose
    private String promoText;


    @SerializedName("cashbackeyList")
    @Expose
    private List<Cashbackey> cashbackeyList;

    public List<Cashbackey> getCashbackeyList() {
        return cashbackeyList;
    }

    public void setCashbackeyList(List<Cashbackey> cashbackeyList) {
        this.cashbackeyList = cashbackeyList;
    }

    public Integer getPromoId() {
        return promoId;
    }

    public void setPromoId(Integer promoId) {
        this.promoId = promoId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getPromoType() {
        return promoType;
    }

    public void setPromoType(Integer promoType) {
        this.promoType = promoType;
    }

    public Integer getMultipleLocationsAllowed() {
        return multipleLocationsAllowed;
    }

    public void setMultipleLocationsAllowed(Integer multipleLocationsAllowed) {
        this.multipleLocationsAllowed = multipleLocationsAllowed;
    }

    public Integer getBenefitType() {
        return benefitType;
    }

    public void setBenefitType(Integer benefitType) {
        this.benefitType = benefitType;
    }

    public Integer getCashbackPercentage() {
        return cashbackPercentage;
    }

    public void setCashbackPercentage(Integer cashbackPercentage) {
        this.cashbackPercentage = cashbackPercentage;
    }

    public Integer getPickupLatitude() {
        return pickupLatitude;
    }

    public void setPickupLatitude(Integer pickupLatitude) {
        this.pickupLatitude = pickupLatitude;
    }

    public Integer getPickupLongitude() {
        return pickupLongitude;
    }

    public void setPickupLongitude(Integer pickupLongitude) {
        this.pickupLongitude = pickupLongitude;
    }

    public Integer getPickupRadius() {
        return pickupRadius;
    }

    public void setPickupRadius(Integer pickupRadius) {
        this.pickupRadius = pickupRadius;
    }

    public Integer getDropLatitude() {
        return dropLatitude;
    }

    public void setDropLatitude(Integer dropLatitude) {
        this.dropLatitude = dropLatitude;
    }

    public Integer getIsActive() {
        return isActive;
    }

    public void setIsActive(Integer isActive) {
        this.isActive = isActive;
    }

    public Integer getPromoProvider() {
        return promoProvider;
    }

    public void setPromoProvider(Integer promoProvider) {
        this.promoProvider = promoProvider;
    }

    public Integer getDiscountMaximum() {
        return discountMaximum;
    }

    public void setDiscountMaximum(Integer discountMaximum) {
        this.discountMaximum = discountMaximum;
    }

    public Integer getCity() {
        return city;
    }

    public void setCity(Integer city) {
        this.city = city;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getStartFrom() {
        return startFrom;
    }

    public void setStartFrom(String startFrom) {
        this.startFrom = startFrom;
    }

    public String getEndOn() {
        return endOn;
    }

    public void setEndOn(String endOn) {
        this.endOn = endOn;
    }

    public Integer getDropLongitude() {
        return dropLongitude;
    }

    public void setDropLongitude(Integer dropLongitude) {
        this.dropLongitude = dropLongitude;
    }

    public Integer getDropRadius() {
        return dropRadius;
    }

    public void setDropRadius(Integer dropRadius) {
        this.dropRadius = dropRadius;
    }

    public String getLocationsCoordinates() {
        return locationsCoordinates;
    }

    public void setLocationsCoordinates(String locationsCoordinates) {
        this.locationsCoordinates = locationsCoordinates;
    }

    public Integer getMaxAllowed() {
        return maxAllowed;
    }

    public void setMaxAllowed(Integer maxAllowed) {
        this.maxAllowed = maxAllowed;
    }

    public String getTermsNConds() {
        return termsNConds;
    }

    public void setTermsNConds(String termsNConds) {
        this.termsNConds = termsNConds;
    }

    public Integer getPerUserLimit() {
        return perUserLimit;
    }

    public void setPerUserLimit(Integer perUserLimit) {
        this.perUserLimit = perUserLimit;
    }

    public Integer getIsSelected() {
        return isSelected;
    }

    public void setIsSelected(Integer isSelected) {
        this.isSelected = isSelected;
    }

    public List<Integer> getAllowedVehicles() {
        return allowedVehicles;
    }

    public void setAllowedVehicles(List<Integer> allowedVehicles) {
        this.allowedVehicles = allowedVehicles;
    }

    public Integer getPerDayLimit() {
        return perDayLimit;
    }

    public void setPerDayLimit(Integer perDayLimit) {
        this.perDayLimit = perDayLimit;
    }

    public Integer getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Integer operatorId) {
        this.operatorId = operatorId;
    }

    public Object getIsPass() {
        return isPass;
    }

    public void setIsPass(Object isPass) {
        this.isPass = isPass;
    }

    public Object getAmount() {
        return amount;
    }

    public void setAmount(Object amount) {
        this.amount = amount;
    }

    public Object getValidity() {
        return validity;
    }

    public void setValidity(Object validity) {
        this.validity = validity;
    }

    public Integer getIsFirstRegistration() {
        return isFirstRegistration;
    }

    public void setIsFirstRegistration(Integer isFirstRegistration) {
        this.isFirstRegistration = isFirstRegistration;
    }

    public Integer getIsCategory() {
        return isCategory;
    }

    public void setIsCategory(Integer isCategory) {
        this.isCategory = isCategory;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getPromoImage() {
        return promoImage;
    }

    public void setPromoImage(String promoImage) {
        this.promoImage = promoImage;
    }

    public String getBgColor() {
        return bgColor;
    }

    public void setBgColor(String bgColor) {
        this.bgColor = bgColor;
    }

    public String getFontColor() {
        return fontColor;
    }

    public void setFontColor(String fontColor) {
        this.fontColor = fontColor;
    }

    public String getSubDesc() {
        return subDesc;
    }

    public void setSubDesc(String subDesc) {
        this.subDesc = subDesc;
    }

    public String getUserUsedPromo() {
        return userUsedPromo;
    }

    public void setUserUsedPromo(String userUsedPromo) {
        this.userUsedPromo = userUsedPromo;
    }

    public String getRideArea() {
        return rideArea;
    }

    public void setRideArea(String rideArea) {
        this.rideArea = rideArea;
    }

    public Integer getNumTxns() {
        return numTxns;
    }

    public void setNumTxns(Integer numTxns) {
        this.numTxns = numTxns;
    }

    public Object getToRides() {
        return toRides;
    }

    public void setToRides(Object toRides) {
        this.toRides = toRides;
    }

    public Object getFromRides() {
        return fromRides;
    }

    public void setFromRides(Object fromRides) {
        this.fromRides = fromRides;
    }

    public Integer getRemoveCoupons() {
        return removeCoupons;
    }

    public void setRemoveCoupons(Integer removeCoupons) {
        this.removeCoupons = removeCoupons;
    }

    public Integer getTodaysTxns() {
        return todaysTxns;
    }

    public void setTodaysTxns(Integer todaysTxns) {
        this.todaysTxns = todaysTxns;
    }

    public String getValidityText() {
        return validityText;
    }

    public void setValidityText(String validityText) {
        this.validityText = validityText;
    }

    public String getPromoText() {
        return promoText;
    }

    public void setPromoText(String promoText) {
        this.promoText = promoText;
    }

}
