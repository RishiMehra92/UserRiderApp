
package com.inride.client.presentation.ridehistory.RideSummaryModel;

import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;


public class Item__1 {

    @SerializedName("support_id")
    @Expose
    private Integer supportId;
    @SerializedName("category")
    @Expose
    private Integer category;
    @SerializedName("business_user")
    @Expose
    private Integer businessUser;
    @SerializedName("text")
    @Expose
    private String text;
    @SerializedName("level")
    @Expose
    private Integer level;
    @SerializedName("parent_id")
    @Expose
    private Integer parentId;
    @SerializedName("view_type")
    @Expose
    private Integer viewType;
    @SerializedName("action_type")
    @Expose
    private Integer actionType;
    @SerializedName("display_order")
    @Expose
    private Integer displayOrder;
    @SerializedName("is_active")
    @Expose
    private String isActive;
    @SerializedName("updated_at")
    @Expose
    private String updatedAt;
    @SerializedName("created_at")
    @Expose
    private String createdAt;
    @SerializedName("items")
    @Expose
    private List<Item__2> items;

    public Integer getSupportId() {
        return supportId;
    }

    public void setSupportId(Integer supportId) {
        this.supportId = supportId;
    }

    public Integer getCategory() {
        return category;
    }

    public void setCategory(Integer category) {
        this.category = category;
    }

    public Integer getBusinessUser() {
        return businessUser;
    }

    public void setBusinessUser(Integer businessUser) {
        this.businessUser = businessUser;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public Integer getViewType() {
        return viewType;
    }

    public void setViewType(Integer viewType) {
        this.viewType = viewType;
    }

    public Integer getActionType() {
        return actionType;
    }

    public void setActionType(Integer actionType) {
        this.actionType = actionType;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public String getIsActive() {
        return isActive;
    }

    public void setIsActive(String isActive) {
        this.isActive = isActive;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public List<Item__2> getItems() {
        return items;
    }

    public void setItems(List<Item__2> items) {
        this.items = items;
    }

}
