package com.inride.client.data.remote.response.finddriver;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Images {

@SerializedName("tab_normal")
@Expose
private String tabNormal;
@SerializedName("tab_highlighted")
@Expose
private String tabHighlighted;
@SerializedName("ride_now_normal")
@Expose
private String rideNowNormal;
@SerializedName("ride_now_highlighted")
@Expose
private String rideNowHighlighted;
@SerializedName("driver_icon")
@Expose
private String driverIcon;
@SerializedName("invoice_icon")
@Expose
private String invoiceIcon;
@SerializedName("marker_icon")
@Expose
private String markerIcon;
@SerializedName("history_icon")
@Expose
private String historyIcon;

public String getTabNormal() {
return tabNormal;
}

public void setTabNormal(String tabNormal) {
this.tabNormal = tabNormal;
}

public String getTabHighlighted() {
return tabHighlighted;
}

public void setTabHighlighted(String tabHighlighted) {
this.tabHighlighted = tabHighlighted;
}

public String getRideNowNormal() {
return rideNowNormal;
}

public void setRideNowNormal(String rideNowNormal) {
this.rideNowNormal = rideNowNormal;
}

public String getRideNowHighlighted() {
return rideNowHighlighted;
}

public void setRideNowHighlighted(String rideNowHighlighted) {
this.rideNowHighlighted = rideNowHighlighted;
}

public String getDriverIcon() {
return driverIcon;
}

public void setDriverIcon(String driverIcon) {
this.driverIcon = driverIcon;
}

public String getInvoiceIcon() {
return invoiceIcon;
}

public void setInvoiceIcon(String invoiceIcon) {
this.invoiceIcon = invoiceIcon;
}

public String getMarkerIcon() {
return markerIcon;
}

public void setMarkerIcon(String markerIcon) {
this.markerIcon = markerIcon;
}

public String getHistoryIcon() {
return historyIcon;
}

public void setHistoryIcon(String historyIcon) {
this.historyIcon = historyIcon;
}

}