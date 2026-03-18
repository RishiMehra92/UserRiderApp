
package com.inride.client.domain.models.settingModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class RegionImage {

    @SerializedName("region_id")
    @Expose
    private Integer regionId;
    @SerializedName("images")
    @Expose
    private Images images;

    public Integer getRegionId() {
        return regionId;
    }

    public void setRegionId(Integer regionId) {
        this.regionId = regionId;
    }

    public Images getImages() {
        return images;
    }

    public void setImages(Images images) {
        this.images = images;
    }

}
