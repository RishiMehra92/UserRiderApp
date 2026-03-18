
package com.inride.client.domain.models.LoginOtp;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class OperationalHoursData {

    @SerializedName("is_operation_available")
    @Expose
    private Integer isOperationAvailable;
    @SerializedName("start_operation_time")
    @Expose
    private String startOperationTime;
    @SerializedName("end_operation_time")
    @Expose
    private String endOperationTime;
    @SerializedName("day_id")
    @Expose
    private Object dayId;

    public Integer getIsOperationAvailable() {
        return isOperationAvailable;
    }

    public void setIsOperationAvailable(Integer isOperationAvailable) {
        this.isOperationAvailable = isOperationAvailable;
    }

    public String getStartOperationTime() {
        return startOperationTime;
    }

    public void setStartOperationTime(String startOperationTime) {
        this.startOperationTime = startOperationTime;
    }

    public String getEndOperationTime() {
        return endOperationTime;
    }

    public void setEndOperationTime(String endOperationTime) {
        this.endOperationTime = endOperationTime;
    }

    public Object getDayId() {
        return dayId;
    }

    public void setDayId(Object dayId) {
        this.dayId = dayId;
    }

}
