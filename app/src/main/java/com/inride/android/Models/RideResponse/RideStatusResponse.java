
package com.inride.android.Models.RideResponse;

import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class RideStatusResponse {

    @SerializedName("flag")
    @Expose
    private Integer flag;
    @SerializedName("last_engagement_info")
    @Expose
    private List<LastEngagementInfo> lastEngagementInfo;
    @SerializedName("fugu_channel_name")
    @Expose
    private String fuguChannelName;
    @SerializedName("fugu_channel_id")
    @Expose
    private String fuguChannelId;
    @SerializedName("fugu_tags")
    @Expose
    private List<String> fuguTags;
    @SerializedName("locale_texts")
    @Expose
    private String localeTexts;


    @SerializedName("last_ride")
    @Expose
    private LastRide lastRide;
    @SerializedName("feedback_info")
    @Expose
    private List<FeedbackInfo> feedbackInfo;



    @SerializedName("error")
    @Expose
    private String error;

    @SerializedName("message")
    @Expose
    private String message;

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }


    public LastRide getLastRide() {
        return lastRide;
    }

    public void setLastRide(LastRide lastRide) {
        this.lastRide = lastRide;
    }

    public List<FeedbackInfo> getFeedbackInfo() {
        return feedbackInfo;
    }

    public void setFeedbackInfo(List<FeedbackInfo> feedbackInfo) {
        this.feedbackInfo = feedbackInfo;
    }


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

    public String getFuguChannelName() {
        return fuguChannelName;
    }

    public void setFuguChannelName(String fuguChannelName) {
        this.fuguChannelName = fuguChannelName;
    }

    public String getFuguChannelId() {
        return fuguChannelId;
    }

    public void setFuguChannelId(String fuguChannelId) {
        this.fuguChannelId = fuguChannelId;
    }

    public List<String> getFuguTags() {
        return fuguTags;
    }

    public void setFuguTags(List<String> fuguTags) {
        this.fuguTags = fuguTags;
    }

    public String getLocaleTexts() {
        return localeTexts;
    }

    public void setLocaleTexts(String localeTexts) {
        this.localeTexts = localeTexts;
    }

}
