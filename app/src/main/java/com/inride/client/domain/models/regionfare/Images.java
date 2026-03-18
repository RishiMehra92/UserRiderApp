package com.inride.client.domain.models.regionfare;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Images {

@SerializedName("history_icon")
@Expose
private String historyIcon;

public String getHistoryIcon() {
return historyIcon;
}

public void setHistoryIcon(String historyIcon) {
this.historyIcon = historyIcon;
}

}