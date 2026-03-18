package com.inride.client.data.remote.response.reasonModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Reason {

@SerializedName("region_id")
@Expose
private Integer regionId;
@SerializedName("reason_text")
@Expose
private String reasonText;
@SerializedName("icon")
@Expose
private String icon;

private boolean checked = false;


    public boolean isChecked() {
        return checked;
    }

    public void setChecked(boolean checked) {
        this.checked = checked;
    }

    public Integer getRegionId() {
return regionId;
}

public void setRegionId(Integer regionId) {
this.regionId = regionId;
}

public String getReasonText() {
return reasonText;
}

public void setReasonText(String reasonText) {
this.reasonText = reasonText;
}

public String getIcon() {
return icon;
}

public void setIcon(String icon) {
this.icon = icon;
}

}