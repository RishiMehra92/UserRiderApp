package com.inride.client.data.remote.response.reasonModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Data {

@SerializedName("reasons")
@Expose
private List<Reason> reasons = null;
@SerializedName("more_reasons")
@Expose
private List<MoreReason> moreReasons = null;

public List<Reason> getReasons() {
return reasons;
}

public void setReasons(List<Reason> reasons) {
this.reasons = reasons;
}

public List<MoreReason> getMoreReasons() {
return moreReasons;
}

public void setMoreReasons(List<MoreReason> moreReasons) {
this.moreReasons = moreReasons;
}

}