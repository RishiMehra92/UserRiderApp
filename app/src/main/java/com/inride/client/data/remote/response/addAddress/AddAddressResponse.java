package com.inride.client.data.remote.response.addAddress;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

import com.inride.client.domain.models.Address;

public class AddAddressResponse {

@SerializedName("id")
@Expose
private Integer id;
@SerializedName("addresses")
@Expose
private List<Address> addresses = null;
@SerializedName("flag")
@Expose
private Integer flag;
@SerializedName("message")
@Expose
private String message;

public Integer getId() {
return id;
}

public void setId(Integer id) {
this.id = id;
}

public List<Address> getAddresses() {
return addresses;
}

public void setAddresses(List<Address> addresses) {
this.addresses = addresses;
}

public Integer getFlag() {
return flag;
}

public void setFlag(Integer flag) {
this.flag = flag;
}

public String getMessage() {
return message;
}

public void setMessage(String message) {
this.message = message;
}

}