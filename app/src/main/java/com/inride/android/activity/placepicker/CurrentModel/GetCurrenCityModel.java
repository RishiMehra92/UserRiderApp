
package com.inride.android.activity.placepicker.CurrentModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class GetCurrenCityModel {

    @SerializedName("active_city")
    @Expose
    private List<ActiveCity> activeCity = null;
    @SerializedName("match_city")
    @Expose
    private MatchCity matchCity;
    @SerializedName("flag")
    @Expose
    private Integer flag;
    @SerializedName("msg")
    @Expose
    private String msg;
    @SerializedName("eta")
    @Expose
    private Eta eta;
    @SerializedName("to_address_name")
    @Expose
    private String toAddressName;
    @SerializedName("to_place_id")
    @Expose
    private String toPlaceId;
    @SerializedName("from_address_name")
    @Expose
    private String fromAddressName;
    @SerializedName("from_place_id")
    @Expose
    private String fromPlaceId;

    @SerializedName("description")
    @Expose
    private String description;

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<ActiveCity> getActiveCity() {
        return activeCity;
    }

    public void setActiveCity(List<ActiveCity> activeCity) {
        this.activeCity = activeCity;
    }

    public MatchCity getMatchCity() {
        return matchCity;
    }

    public void setMatchCity(MatchCity matchCity) {
        this.matchCity = matchCity;
    }

    public Integer getFlag() {
        return flag;
    }

    public void setFlag(Integer flag) {
        this.flag = flag;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Eta getEta() {
        return eta;
    }

    public void setEta(Eta eta) {
        this.eta = eta;
    }

    public String getToAddressName() {
        return toAddressName;
    }

    public void setToAddressName(String toAddressName) {
        this.toAddressName = toAddressName;
    }

    public String getToPlaceId() {
        return toPlaceId;
    }

    public void setToPlaceId(String toPlaceId) {
        this.toPlaceId = toPlaceId;
    }

    public String getFromAddressName() {
        return fromAddressName;
    }

    public void setFromAddressName(String fromAddressName) {
        this.fromAddressName = fromAddressName;
    }

    public String getFromPlaceId() {
        return fromPlaceId;
    }

    public void setFromPlaceId(String fromPlaceId) {
        this.fromPlaceId = fromPlaceId;
    }

}
