
package com.inride.client.domain.models.LoginOtp;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Menu {

    @SerializedName("id")
    @Expose
    private String id;
    @SerializedName("tag")
    @Expose
    private String tag;
    @SerializedName("name")
    @Expose
    private String name;
    @SerializedName("min_appversion")
    @Expose
    private Integer minAppversion;
    @SerializedName("max_appversion")
    @Expose
    private Integer maxAppversion;
    @SerializedName("show_in_account")
    @Expose
    private Integer showInAccount;
    @SerializedName("is_new")
    @Expose
    private Integer isNew;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getMinAppversion() {
        return minAppversion;
    }

    public void setMinAppversion(Integer minAppversion) {
        this.minAppversion = minAppversion;
    }

    public Integer getMaxAppversion() {
        return maxAppversion;
    }

    public void setMaxAppversion(Integer maxAppversion) {
        this.maxAppversion = maxAppversion;
    }

    public Integer getShowInAccount() {
        return showInAccount;
    }

    public void setShowInAccount(Integer showInAccount) {
        this.showInAccount = showInAccount;
    }

    public Integer getIsNew() {
        return isNew;
    }

    public void setIsNew(Integer isNew) {
        this.isNew = isNew;
    }

}