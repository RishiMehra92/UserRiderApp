package com.inride.client.domain.models.fetchaddress;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class SavedAddress {

    @SerializedName("addr")
    @Expose
    private String addr;
    @SerializedName("type")
    @Expose
    private String type;
    @SerializedName("instr")
    @Expose
    private String instr;
    @SerializedName("lat")
    @Expose
    private Double lat;
    @SerializedName("lng")
    @Expose
    private Double lng;
    @SerializedName("google_place_id")
    @Expose
    private String googlePlaceId;
    @SerializedName("freq")
    @Expose
    private Integer freq;
    @SerializedName("id")
    @Expose
    private Integer id;
    @SerializedName("is_confirmed")
    @Expose
    private Integer isConfirmed;

    public String getAddr() {
        return addr;
    }

    public void setAddr(String addr) {
        this.addr = addr;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getInstr() {
        return instr;
    }

    public void setInstr(String instr) {
        this.instr = instr;
    }

    public Double getLat() {
        return lat;
    }

    public void setLat(Double lat) {
        this.lat = lat;
    }

    public Double getLng() {
        return lng;
    }

    public void setLng(Double lng) {
        this.lng = lng;
    }

    public String getGooglePlaceId() {
        return googlePlaceId;
    }

    public void setGooglePlaceId(String googlePlaceId) {
        this.googlePlaceId = googlePlaceId;
    }

    public Integer getFreq() {
        return freq;
    }

    public void setFreq(Integer freq) {
        this.freq = freq;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getIsConfirmed() {
        return isConfirmed;
    }

    public void setIsConfirmed(Integer isConfirmed) {
        this.isConfirmed = isConfirmed;
    }

}