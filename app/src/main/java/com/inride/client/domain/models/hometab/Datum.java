package com.inride.client.domain.models.hometab;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Datum {

@SerializedName("type_name")
@Expose
private String typeName;
@SerializedName("type_id")
@Expose
private Integer typeId;
@SerializedName("list")
@Expose
private java.util.List<com.inride.client.domain.models.hometab.List> list;

public String getTypeName() {
return typeName;
}

public void setTypeName(String typeName) {
this.typeName = typeName;
}

public Integer getTypeId() {
return typeId;
}

public void setTypeId(Integer typeId) {
this.typeId = typeId;
}

    public java.util.List<List> getList() {
        return list;
    }

    public void setList(java.util.List<List> list) {
        this.list = list;
    }
}