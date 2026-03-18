
package com.inride.client.domain.models.verifyOTP;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class MapPriority {

    @SerializedName("priorityOrder")
    @Expose
    private Integer priorityOrder;
    @SerializedName("mapName")
    @Expose
    private String mapName;
    @SerializedName("info")
    @Expose
    private Info info;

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

    public Info getInfo() {
        return info;
    }

    public void setInfo(Info info) {
        this.info = info;
    }

}
