package com.inride.client.domain.models.settingModel;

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
@SerializedName("IOS_icon")
@Expose
private String iOSIcon;
@SerializedName("ANDROID_icon")
@Expose
private String aNDROIDIcon;

public boolean isFavorite = false;

    public boolean getFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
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

public String getIOSIcon() {
return iOSIcon;
}

public void setIOSIcon(String iOSIcon) {
this.iOSIcon = iOSIcon;
}

public String getANDROIDIcon() {
return aNDROIDIcon;
}

public void setANDROIDIcon(String aNDROIDIcon) {
this.aNDROIDIcon = aNDROIDIcon;
}

}