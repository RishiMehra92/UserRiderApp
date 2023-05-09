
package com.inride.android.Promotion.Pmodel;

import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class PromotionModel {

    @SerializedName("flag")
    @Expose
    private Integer flag;
    @SerializedName("coupons")
    @Expose
    private List<Object> coupons = null;
    @SerializedName("promotions")
    @Expose
    private List<Promotion> promotions = null;
    @SerializedName("common_promotions")
    @Expose
    private List<Object> commonPromotions = null;
    @SerializedName("common_coupons")
    @Expose
    private List<Object> commonCoupons = null;
    @SerializedName("autos_promotions")
    @Expose
    private List<AutosPromotion> autosPromotions = null;
    @SerializedName("autos_coupons")
    @Expose
    private List<Object> autosCoupons = null;
    @SerializedName("fresh_promotions")
    @Expose
    private List<Object> freshPromotions = null;
    @SerializedName("fresh_coupons")
    @Expose
    private List<Object> freshCoupons = null;
    @SerializedName("meals_promotions")
    @Expose
    private List<Object> mealsPromotions = null;
    @SerializedName("meals_coupons")
    @Expose
    private List<Object> mealsCoupons = null;
    @SerializedName("delivery_promotions")
    @Expose
    private List<Object> deliveryPromotions = null;
    @SerializedName("delivery_coupons")
    @Expose
    private List<Object> deliveryCoupons = null;
    @SerializedName("grocery_promotions")
    @Expose
    private List<Object> groceryPromotions = null;
    @SerializedName("grocery_coupons")
    @Expose
    private List<Object> groceryCoupons = null;
    @SerializedName("menus_promotions")
    @Expose
    private List<Object> menusPromotions = null;
    @SerializedName("menus_coupons")
    @Expose
    private List<Object> menusCoupons = null;
    @SerializedName("pay_promotions")
    @Expose
    private List<Object> payPromotions = null;
    @SerializedName("pay_coupons")
    @Expose
    private List<Object> payCoupons = null;
    @SerializedName("pros_promotions")
    @Expose
    private List<Object> prosPromotions = null;
    @SerializedName("pros_coupons")
    @Expose
    private List<Object> prosCoupons = null;
    @SerializedName("fatafat_promotions")
    @Expose
    private List<Object> fatafatPromotions = null;
    @SerializedName("fatafat_coupons")
    @Expose
    private List<Object> fatafatCoupons = null;
    @SerializedName("head")
    @Expose
    private String head;
    @SerializedName("invite_message")
    @Expose
    private String inviteMessage;
    @SerializedName("getFreeRides")
    @Expose
    private GetFreeRides getFreeRides;

    public Integer getFlag() {
        return flag;
    }

    public void setFlag(Integer flag) {
        this.flag = flag;
    }

    public List<Object> getCoupons() {
        return coupons;
    }

    public void setCoupons(List<Object> coupons) {
        this.coupons = coupons;
    }

    public List<Promotion> getPromotions() {
        return promotions;
    }

    public void setPromotions(List<Promotion> promotions) {
        this.promotions = promotions;
    }

    public List<Object> getCommonPromotions() {
        return commonPromotions;
    }

    public void setCommonPromotions(List<Object> commonPromotions) {
        this.commonPromotions = commonPromotions;
    }

    public List<Object> getCommonCoupons() {
        return commonCoupons;
    }

    public void setCommonCoupons(List<Object> commonCoupons) {
        this.commonCoupons = commonCoupons;
    }

    public List<AutosPromotion> getAutosPromotions() {
        return autosPromotions;
    }

    public void setAutosPromotions(List<AutosPromotion> autosPromotions) {
        this.autosPromotions = autosPromotions;
    }

    public List<Object> getAutosCoupons() {
        return autosCoupons;
    }

    public void setAutosCoupons(List<Object> autosCoupons) {
        this.autosCoupons = autosCoupons;
    }

    public List<Object> getFreshPromotions() {
        return freshPromotions;
    }

    public void setFreshPromotions(List<Object> freshPromotions) {
        this.freshPromotions = freshPromotions;
    }

    public List<Object> getFreshCoupons() {
        return freshCoupons;
    }

    public void setFreshCoupons(List<Object> freshCoupons) {
        this.freshCoupons = freshCoupons;
    }

    public List<Object> getMealsPromotions() {
        return mealsPromotions;
    }

    public void setMealsPromotions(List<Object> mealsPromotions) {
        this.mealsPromotions = mealsPromotions;
    }

    public List<Object> getMealsCoupons() {
        return mealsCoupons;
    }

    public void setMealsCoupons(List<Object> mealsCoupons) {
        this.mealsCoupons = mealsCoupons;
    }

    public List<Object> getDeliveryPromotions() {
        return deliveryPromotions;
    }

    public void setDeliveryPromotions(List<Object> deliveryPromotions) {
        this.deliveryPromotions = deliveryPromotions;
    }

    public List<Object> getDeliveryCoupons() {
        return deliveryCoupons;
    }

    public void setDeliveryCoupons(List<Object> deliveryCoupons) {
        this.deliveryCoupons = deliveryCoupons;
    }

    public List<Object> getGroceryPromotions() {
        return groceryPromotions;
    }

    public void setGroceryPromotions(List<Object> groceryPromotions) {
        this.groceryPromotions = groceryPromotions;
    }

    public List<Object> getGroceryCoupons() {
        return groceryCoupons;
    }

    public void setGroceryCoupons(List<Object> groceryCoupons) {
        this.groceryCoupons = groceryCoupons;
    }

    public List<Object> getMenusPromotions() {
        return menusPromotions;
    }

    public void setMenusPromotions(List<Object> menusPromotions) {
        this.menusPromotions = menusPromotions;
    }

    public List<Object> getMenusCoupons() {
        return menusCoupons;
    }

    public void setMenusCoupons(List<Object> menusCoupons) {
        this.menusCoupons = menusCoupons;
    }

    public List<Object> getPayPromotions() {
        return payPromotions;
    }

    public void setPayPromotions(List<Object> payPromotions) {
        this.payPromotions = payPromotions;
    }

    public List<Object> getPayCoupons() {
        return payCoupons;
    }

    public void setPayCoupons(List<Object> payCoupons) {
        this.payCoupons = payCoupons;
    }

    public List<Object> getProsPromotions() {
        return prosPromotions;
    }

    public void setProsPromotions(List<Object> prosPromotions) {
        this.prosPromotions = prosPromotions;
    }

    public List<Object> getProsCoupons() {
        return prosCoupons;
    }

    public void setProsCoupons(List<Object> prosCoupons) {
        this.prosCoupons = prosCoupons;
    }

    public List<Object> getFatafatPromotions() {
        return fatafatPromotions;
    }

    public void setFatafatPromotions(List<Object> fatafatPromotions) {
        this.fatafatPromotions = fatafatPromotions;
    }

    public List<Object> getFatafatCoupons() {
        return fatafatCoupons;
    }

    public void setFatafatCoupons(List<Object> fatafatCoupons) {
        this.fatafatCoupons = fatafatCoupons;
    }

    public String getHead() {
        return head;
    }

    public void setHead(String head) {
        this.head = head;
    }

    public String getInviteMessage() {
        return inviteMessage;
    }

    public void setInviteMessage(String inviteMessage) {
        this.inviteMessage = inviteMessage;
    }

    public GetFreeRides getGetFreeRides() {
        return getFreeRides;
    }

    public void setGetFreeRides(GetFreeRides getFreeRides) {
        this.getFreeRides = getFreeRides;
    }

}
