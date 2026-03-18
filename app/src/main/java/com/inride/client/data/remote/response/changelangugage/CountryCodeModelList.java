package com.inride.client.data.remote.response.changelangugage;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class CountryCodeModelList {

@SerializedName("locale")
@Expose
private String locale;
@SerializedName("name")
@Expose
private String name;

public String getLocale() {
return locale;
}

public void setLocale(String locale) {
this.locale = locale;
}

public String getName() {
return name;
}

public void setName(String name) {
this.name = name;
}

}
