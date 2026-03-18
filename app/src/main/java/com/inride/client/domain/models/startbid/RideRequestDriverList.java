package com.inride.client.domain.models.startbid;

public class RideRequestDriverList {

    String driverName = "";
    String driverImage = "";
    String pickupDistance = "";
    String model = "";
    String pickupTime = "";
    String provider_name = "";
    int year = 0;
    int total_ride_taken = 0;
    String brand = "";
     int driverActualTimer = 0;
     int driverTimer = 0;
     long driverID = 0;
     double driverFare = 0;
     double rating = 0;
    boolean isAcceptclick = false;

    boolean isSamePrice = false;

    public int getTotal_ride_taken() {
        return total_ride_taken;
    }

    public void setTotal_ride_taken(int total_ride_taken) {
        this.total_ride_taken = total_ride_taken;
    }

    public String getProvider_name() {
        return provider_name;
    }

    public void setProvider_name(String provider_name) {
        this.provider_name = provider_name;
    }

    public boolean isSamePrice() {
        return isSamePrice;
    }

    public void setSamePrice(boolean samePrice) {
        isSamePrice = samePrice;
    }

    public boolean isAcceptclick() {
        return isAcceptclick;
    }

    public void setAcceptclick(boolean acceptclick) {
        isAcceptclick = acceptclick;
    }

    public int getDriverActualTimer() {
        return driverActualTimer;
    }

    public void setDriverActualTimer(int driverActualTimer) {
        this.driverActualTimer = driverActualTimer;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public long getDriverID() {
        return driverID;
    }

    public void setDriverID(long driverID) {
        this.driverID = driverID;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public String getDriverImage() {
        return driverImage;
    }

    public void setDriverImage(String driverImage) {
        this.driverImage = driverImage;
    }

    public String getPickupDistance() {
        return pickupDistance;
    }

    public void setPickupDistance(String pickupDistance) {
        this.pickupDistance = pickupDistance;
    }

    public String getPickupTime() {
        return pickupTime;
    }

    public void setPickupTime(String pickupTime) {
        this.pickupTime = pickupTime;
    }

    public int getDriverTimer() {
        return driverTimer;
    }

    public void setDriverTimer(int driverTimer) {
        this.driverTimer = driverTimer;
    }

    public double getDriverFare() {
        return driverFare;
    }

    public void setDriverFare(double driverFare) {
        this.driverFare = driverFare;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }
}
