
package com.inride.client.responseModel.notification;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Datum {

    @SerializedName("notification_id")
    @Expose
    private Integer notificationId;
    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("timeTillDisplay")
    @Expose
    private String timeTillDisplay;
    @SerializedName("timePushArrived")
    @Expose
    private String timePushArrived;
    @SerializedName("image")
    @Expose
    private String image;
    @SerializedName("post_id")
    @Expose
    private Integer postId;
    @SerializedName("post_notification_id")
    @Expose
    private Integer postNotificationId;
    @SerializedName("title")
    @Expose
    private String title;
    @SerializedName("notification_image")
    @Expose
    private String notification_image;
    @SerializedName("deepindex")
    @Expose
    private Integer deepindex;
    @SerializedName("keyDate")
    @Expose
    private String keyDate;

    private boolean isExpanded;  // To track expanded state

    public boolean isExpanded() {
        return isExpanded;
    }

    public void setExpanded(boolean expanded) {
        isExpanded = expanded;
    }

    public Integer getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(Integer notificationId) {
        this.notificationId = notificationId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTimeTillDisplay() {
        return timeTillDisplay;
    }

    public void setTimeTillDisplay(String timeTillDisplay) {
        this.timeTillDisplay = timeTillDisplay;
    }

    public String getTimePushArrived() {
        return timePushArrived;
    }

    public void setTimePushArrived(String timePushArrived) {
        this.timePushArrived = timePushArrived;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public Integer getPostId() {
        return postId;
    }

    public void setPostId(Integer postId) {
        this.postId = postId;
    }

    public Integer getPostNotificationId() {
        return postNotificationId;
    }

    public void setPostNotificationId(Integer postNotificationId) {
        this.postNotificationId = postNotificationId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getDeepindex() {
        return deepindex;
    }

    public void setDeepindex(Integer deepindex) {
        this.deepindex = deepindex;
    }

    public String getKeyDate() {
        return keyDate;
    }

    public void setKeyDate(String keyDate) {
        this.keyDate = keyDate;
    }


    public String getNotification_image() {
        return notification_image;
    }

    public void setNotification_image(String notification_image) {
        this.notification_image = notification_image;
    }
}
