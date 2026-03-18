
package com.inride.client.domain.models.LoginOtp;

import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Status {

    @SerializedName("flag")
    @Expose
    private Integer flag;
    @SerializedName("last_engagement_info")
    @Expose
    private List<LastEngagementInfo> lastEngagementInfo;
    public Integer getFlag() {
        return flag;
    }

    public void setFlag(Integer flag) {
        this.flag = flag;
    }

    public List<LastEngagementInfo> getLastEngagementInfo() {
        return lastEngagementInfo;
    }

    public void setLastEngagementInfo(List<LastEngagementInfo> lastEngagementInfo) {
        this.lastEngagementInfo = lastEngagementInfo;
    }



}
