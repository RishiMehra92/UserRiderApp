package com.inride.client.Models;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

/**
 * Created by Ankit on 4/29/16.
 */
public class RequestETAModel {



    @SerializedName("engagement_id")
    @Expose
    private String engagementId;

    @SerializedName("driver_id")
    @Expose
    private String driver_id;

    @SerializedName("is_ror")
    @Expose
    private String isRoR = "0";


    private String locale;

    public String getLocale() {
        return locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }

    public String getEngagementId() {
        return engagementId;
    }

    public void setEngagementId(String engagementId) {
        this.engagementId = engagementId;
    }

    public String getDriver_id() {
        return driver_id;
    }

    public void setDriver_id(String driver_id) {
        this.driver_id = driver_id;
    }

    public String getIsRoR() {
        return isRoR;
    }

    public void setIsRoR(String isRoR) {
        this.isRoR = isRoR;
    }
}
