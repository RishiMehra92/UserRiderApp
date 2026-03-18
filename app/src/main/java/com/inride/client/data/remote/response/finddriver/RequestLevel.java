package com.inride.client.data.remote.response.finddriver;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class RequestLevel {

@SerializedName("level")
@Expose
private Integer level;
@SerializedName("enabled")
@Expose
private Integer enabled;
@SerializedName("tip_enabled")
@Expose
private Integer tipEnabled;

public Integer getLevel() {
return level;
}

public void setLevel(Integer level) {
this.level = level;
}

public Integer getEnabled() {
return enabled;
}

public void setEnabled(Integer enabled) {
this.enabled = enabled;
}

public Integer getTipEnabled() {
return tipEnabled;
}

public void setTipEnabled(Integer tipEnabled) {
this.tipEnabled = tipEnabled;
}

}