
package com.inride.client.domain.models.RideResponse;

import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class FeedbackInfo {

    @SerializedName("rating")
    @Expose
    private Integer rating;
    @SerializedName("desc")
    @Expose
    private String desc;
    @SerializedName("image_badges")
    @Expose
    private List<Object> imageBadges;
    @SerializedName("text_badges")
    @Expose
    private List<Object> textBadges;

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public List<Object> getImageBadges() {
        return imageBadges;
    }

    public void setImageBadges(List<Object> imageBadges) {
        this.imageBadges = imageBadges;
    }

    public List<Object> getTextBadges() {
        return textBadges;
    }

    public void setTextBadges(List<Object> textBadges) {
        this.textBadges = textBadges;
    }

}
