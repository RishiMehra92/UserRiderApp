package com.inride.client.domain.models.settingModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class SideMenu {

@SerializedName("id")
@Expose
private Integer id;
@SerializedName("tag")
@Expose
private String tag;
@SerializedName("name")
@Expose
private String name;
@SerializedName("min_appversion")
@Expose
private Integer minAppversion;

public boolean isNotificationShow = false;


    public boolean isNotificationShow() {
        return isNotificationShow;
    }

    public void setNotificationShow(boolean notificationShow) {
        isNotificationShow = notificationShow;
    }

    public Integer getId() {
return id;
}

public void setId(Integer id) {
this.id = id;
}

public String getTag() {
return tag;
}

public void setTag(String tag) {
this.tag = tag;
}

public String getName() {
return name;
}

public void setName(String name) {
this.name = name;
}

public Integer getMinAppversion() {
return minAppversion;
}

public void setMinAppversion(Integer minAppversion) {
this.minAppversion = minAppversion;
}

}

          