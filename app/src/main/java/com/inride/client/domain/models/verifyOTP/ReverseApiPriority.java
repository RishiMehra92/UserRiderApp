
package com.inride.client.domain.models.verifyOTP;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class ReverseApiPriority {

    @SerializedName("priorityOrder")
    @Expose
    private Integer priorityOrder;
    @SerializedName("mapName")
    @Expose
    private String mapName;
    @SerializedName("info")
    @Expose
    private Info__1 info;

    public Integer getPriorityOrder() {
        return priorityOrder;
    }

    public void setPriorityOrder(Integer priorityOrder) {
        this.priorityOrder = priorityOrder;
    }

    public String getMapName() {
        return mapName;
    }

    public void setMapName(String mapName) {
        this.mapName = mapName;
    }

    public Info__1 getInfo() {
        return info;
    }

    public void setInfo(Info__1 info) {
        this.info = info;
    }

}
