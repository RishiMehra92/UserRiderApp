package com.inride.client.data.remote.response.finddriver;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class OfferTexts {

@SerializedName("text1")
@Expose
private String text1;
@SerializedName("text2")
@Expose
private String text2;

public String getText1() {
return text1;
}

public void setText1(String text1) {
this.text1 = text1;
}

public String getText2() {
return text2;
}

public void setText2(String text2) {
this.text2 = text2;
}

}