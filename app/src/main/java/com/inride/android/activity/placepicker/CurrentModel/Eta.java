
package com.inride.android.activity.placepicker.CurrentModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Eta {

    @SerializedName("ride_distance")
    @Expose
    private Double rideDistance;
    @SerializedName("ride_time")
    @Expose
    private Integer rideTime;
    @SerializedName("fare")
    @Expose
    private Integer fare;

    public Double getRideDistance() {
        return rideDistance;
    }

    public void setRideDistance(Double rideDistance) {
        this.rideDistance = rideDistance;
    }

    public Integer getRideTime() {
        return rideTime;
    }

    public void setRideTime(Integer rideTime) {
        this.rideTime = rideTime;
    }

    public Integer getFare() {
        return fare;
    }

    public void setFare(Integer fare) {
        this.fare = fare;
    }

}
