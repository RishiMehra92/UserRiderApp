package com.inride.client.domain.models.LoginOtp;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class DefaultCity {

@SerializedName("google_place_id")
@Expose
private String googlePlaceId;
@SerializedName("latitude")
@Expose
private String latitude;
@SerializedName("longitude")
@Expose
private String longitude;
@SerializedName("name")
@Expose
private String name;
@SerializedName("description")
@Expose
private String description;
@SerializedName("ANDROID_icon")
@Expose
private String ANDROID_icon;


    public String getANDROID_icon() {
        return ANDROID_icon;
    }

    public void setANDROID_icon(String ANDROID_icon) {
        this.ANDROID_icon = ANDROID_icon;
    }

    public String getGooglePlaceId() {
return googlePlaceId;
}

public void setGooglePlaceId(String googlePlaceId) {
this.googlePlaceId = googlePlaceId;
}

public String getLatitude() {
return latitude;
}

public void setLatitude(String latitude) {
this.latitude = latitude;
}

public String getLongitude() {
return longitude;
}

public void setLongitude(String longitude) {
this.longitude = longitude;
}

public String getName() {
return name;
}

public void setName(String name) {
this.name = name;
}

public String getDescription() {
return description;
}

public void setDescription(String description) {
this.description = description;
}

}