package com.inride.client.data.remote.response.reasonModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class ReasonListModel {

@SerializedName("flag")
@Expose
private Integer flag;
@SerializedName("data")
@Expose
private Data data;

public Integer getFlag() {
return flag;
}

public void setFlag(Integer flag) {
this.flag = flag;
}

public Data getData() {
return data;
}

public void setData(Data data) {
this.data = data;
}

}