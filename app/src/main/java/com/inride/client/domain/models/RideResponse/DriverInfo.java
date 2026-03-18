
package com.inride.client.domain.models.RideResponse;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class DriverInfo {

    @SerializedName("id")
    @Expose
    private Integer id;
    @SerializedName("name")
    @Expose
    private String name;
    @SerializedName("user_image")
    @Expose
    private String userImage;
    @SerializedName("phone_no")
    @Expose
    private String phoneNo;
    @SerializedName("driver_car_no")
    @Expose
    private String driverCarNo;
    @SerializedName("rating")
    @Expose
    private Double rating;
    @SerializedName("driver_car_image")
    @Expose
    private String driverCarImage;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUserImage() {
        return userImage;
    }

    public void setUserImage(String userImage) {
        this.userImage = userImage;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public String getDriverCarNo() {
        return driverCarNo;
    }

    public void setDriverCarNo(String driverCarNo) {
        this.driverCarNo = driverCarNo;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public String getDriverCarImage() {
        return driverCarImage;
    }

    public void setDriverCarImage(String driverCarImage) {
        this.driverCarImage = driverCarImage;
    }

}
