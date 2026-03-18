package com.inride.client.domain.models.hometab;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class List {

@SerializedName("address_name")
@Expose
private String addressName;
@SerializedName("latitude")
@Expose
private Double latitude = 0.0;
@SerializedName("longitude")
@Expose
private Double longitude;
@SerializedName("address_des")
@Expose
private String addressDes;
@SerializedName("bg_color")
@Expose
private int bg_color;

private  String distanceBetween;
private  float distanceBetweenInFlaot;


    public float getDistanceBetweenInFlaot() {
        return distanceBetweenInFlaot;
    }

    public void setDistanceBetweenInFlaot(float distanceBetweenInFlaot) {
        this.distanceBetweenInFlaot = distanceBetweenInFlaot;
    }

    public String getDistanceBetween() {
        return distanceBetween;
    }

    public void setDistanceBetween(String distanceBetween) {
        this.distanceBetween = distanceBetween;
    }

    public int getBg_color() {
        return bg_color;
    }

    public void setBg_color(int bg_color) {
        this.bg_color = bg_color;
    }

    private int addressID;


private boolean isFavorite = false;

    public boolean getFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }

    public String getAddressName() {
return addressName;
}

public void setAddressName(String addressName) {
this.addressName = addressName;
}

public Double getLatitude() {
return latitude;
}

public void setLatitude(Double latitude) {
this.latitude = latitude;
}

public Double getLongitude() {
return longitude;
}

public void setLongitude(Double longitude) {
this.longitude = longitude;
}

public String getAddressDes() {
return addressDes;
}

public void setAddressDes(String addressDes) {
this.addressDes = addressDes;
}

    public int getAddressID() {
        return addressID;
    }

    public void setAddressID(int addressID) {
        this.addressID = addressID;
    }
}