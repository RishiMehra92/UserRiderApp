package com.inride.client.domain.models.verifyOTP;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class PopupData {

@SerializedName("popup_url")
@Expose
private String popupUrl;
@SerializedName("goto_url")
@Expose
private String gotoUrl;

public String getPopupUrl() {
return popupUrl;
}

public void setPopupUrl(String popupUrl) {
this.popupUrl = popupUrl;
}

public String getGotoUrl() {
return gotoUrl;
}

public void setGotoUrl(String gotoUrl) {
this.gotoUrl = gotoUrl;
}

}