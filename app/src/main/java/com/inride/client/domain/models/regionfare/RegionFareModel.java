package com.inride.client.domain.models.regionfare;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class RegionFareModel {

    @SerializedName("flag")
    @Expose
    private Integer flag;
    @SerializedName("drivers")
    @Expose
    private List<Driver> drivers;
    @SerializedName("currency")
    @Expose
    private String currency;

    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("distance_unit")
    @Expose
    private String distanceUnit;

    @SerializedName("working_thirldparty_map")
    @Expose
    private String working_thirldparty_map;

    public String getWorking_thirldparty_map() {
        return working_thirldparty_map;
    }

    public void setWorking_thirldparty_map(String working_thirldparty_map) {
        this.working_thirldparty_map = working_thirldparty_map;
    }

    @SerializedName("regions")
    @Expose
    private List<Region> regions;
    @SerializedName("dropLocationInfo")
    @Expose
    private DropLocationInfo dropLocationInfo;

    @SerializedName("customerrideTime")
    @Expose
    private int customerrideTime;

    @SerializedName("customerRideDistance")
    @Expose
    private double customerRideDistance;


    @SerializedName("cashback")
    @Expose
    private Cashback cashback;

    public Cashback getCashback() {
        return cashback;
    }

    public void setCashback(Cashback cashback) {
        this.cashback = cashback;
    }

    public int getCustomerrideTime() {
        return customerrideTime;
    }

    public void setCustomerrideTime(int customerrideTime) {
        this.customerrideTime = customerrideTime;
    }

    public double getCustomerRideDistance() {
        return customerRideDistance;
    }

    public void setCustomerRideDistance(double customerRideDistance) {
        this.customerRideDistance = customerRideDistance;
    }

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

    public List<Region> getRegions() {
        return regions;
    }

    public void setRegions(List<Region> regions) {
        this.regions = regions;
    }

    public DropLocationInfo getDropLocationInfo() {
        return dropLocationInfo;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setDropLocationInfo(DropLocationInfo dropLocationInfo) {
        this.dropLocationInfo = dropLocationInfo;
    }

}