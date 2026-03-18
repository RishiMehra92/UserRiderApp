package com.inride.client.domain.models.fetchaddress;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Data {

    @SerializedName("recent")
    @Expose
    private List<Recent> recent;
    @SerializedName("savedAddress")
    @Expose
    private List<SavedAddress> savedAddress;

    public List<Recent> getRecent() {
        return recent;
    }

    public void setRecent(List<Recent> recent) {
        this.recent = recent;
    }

    public List<SavedAddress> getSavedAddress() {
        return savedAddress;
    }

    public void setSavedAddress(List<SavedAddress> savedAddress) {
        this.savedAddress = savedAddress;
    }

}