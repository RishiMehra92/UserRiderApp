
package com.inride.client.domain.models.RideResponse;

import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.inride.client.domain.models.verifyOTP.MapPriority;
import com.inride.client.domain.models.verifyOTP.ReverseApiPriority;

public class RideStatusResponse {


    @SerializedName("flag")
    @Expose
    private Integer flag;

    @SerializedName("encryptData")
    @Expose
    private String encryptData;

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


    @SerializedName("mapPriority")
    @Expose
    private List<MapPriority> mapPriority;


    @SerializedName("reverseApiPriority")
    @Expose
    private List<ReverseApiPriority> reverseApiPriority;

    @SerializedName("searchPriority")
    @Expose
    private List<ReverseApiPriority> searchPriority;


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

    public List<MapPriority> getMapPriority() {
        return mapPriority;
    }

    public void setMapPriority(List<MapPriority> mapPriority) {
        this.mapPriority = mapPriority;
    }

    public List<ReverseApiPriority> getReverseApiPriority() {
        return reverseApiPriority;
    }

    public void setReverseApiPriority(List<ReverseApiPriority> reverseApiPriority) {
        this.reverseApiPriority = reverseApiPriority;
    }

    public List<ReverseApiPriority> getSearchPriority() {
        return searchPriority;
    }

    public void setSearchPriority(List<ReverseApiPriority> searchPriority) {
        this.searchPriority = searchPriority;
    }

    public String getEncryptData() {
        return encryptData;
    }

    public void setEncryptData(String encryptData) {
        this.encryptData = encryptData;
    }
}
