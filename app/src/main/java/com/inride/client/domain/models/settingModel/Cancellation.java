package com.inride.client.domain.models.settingModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Cancellation {

@SerializedName("message")
@Expose
private String message;
@SerializedName("reasons")
@Expose
private List<String> reasons;
@SerializedName("addn_reason")
@Expose
private String addnReason;

public String getMessage() {
return message;
}

public void setMessage(String message) {
this.message = message;
}

public List<String> getReasons() {
return reasons;
}

public void setReasons(List<String> reasons) {
this.reasons = reasons;
}

public String getAddnReason() {
return addnReason;
}

public void setAddnReason(String addnReason) {
this.addnReason = addnReason;
}

}