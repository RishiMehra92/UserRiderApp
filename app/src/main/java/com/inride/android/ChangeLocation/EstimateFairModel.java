
package com.inride.android.ChangeLocation;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class EstimateFairModel {

    @SerializedName("flag")
    @Expose
    private Integer flag;
    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("newFare")
    @Expose
    private Double newFare;
    @SerializedName("oldFare")
    @Expose
    private Double oldFare;
    @SerializedName("pool_fare_id")
    @Expose
    private Integer poolFareId;
    @SerializedName("old_pool_fare_id")
    @Expose
    private Integer oldPoolFareId;

    public Integer getFlag() {
        return flag;
    }

    public void setFlag(Integer flag) {
        this.flag = flag;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Double getNewFare() {
        return newFare;
    }

    public void setNewFare(Double newFare) {
        this.newFare = newFare;
    }

    public Double getOldFare() {
        return oldFare;
    }

    public void setOldFare(Double oldFare) {
        this.oldFare = oldFare;
    }

    public Integer getPoolFareId() {
        return poolFareId;
    }

    public void setPoolFareId(Integer poolFareId) {
        this.poolFareId = poolFareId;
    }

    public Integer getOldPoolFareId() {
        return oldPoolFareId;
    }

    public void setOldPoolFareId(Integer oldPoolFareId) {
        this.oldPoolFareId = oldPoolFareId;
    }

}
