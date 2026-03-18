package com.inride.client.domain.models.verifyOTP;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class ForceUpdate {
    @SerializedName("title")
    @Expose
    private String title;

    @SerializedName("text")
    @Expose
    private String text;

    @SerializedName("is_force")
    @Expose
    private Integer is_force;

    @SerializedName("cur_version")
    @Expose
    private Integer cur_version;

    @SerializedName("link")
    @Expose
    private String link;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Integer getIs_force() {
        return is_force;
    }

    public void setIs_force(Integer is_force) {
        this.is_force = is_force;
    }

    public Integer getCur_version() {
        return cur_version;
    }

    public void setCur_version(Integer cur_version) {
        this.cur_version = cur_version;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }
}
