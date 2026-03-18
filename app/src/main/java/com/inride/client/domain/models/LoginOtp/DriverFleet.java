
package com.inride.client.domain.models.LoginOtp;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class DriverFleet {

    @SerializedName("fleet_name")
    @Expose
    private String fleet_name;

    @SerializedName("fleet_name_ar")
    @Expose
    private String fleet_name_ar;

    @SerializedName("commercial_reg_no")
    @Expose
    private String commercial_reg_no;

    @SerializedName("contact_person_name")
    @Expose
    private String contact_person_name;

    @SerializedName("company_rating")
    @Expose
    private String company_rating;

    @SerializedName("contact_number")
    @Expose
    private String contact_number;

    public String getFleet_name() {
        return fleet_name;
    }

    public void setFleet_name(String fleet_name) {
        this.fleet_name = fleet_name;
    }

    public String getFleet_name_ar() {
        return fleet_name_ar;
    }

    public void setFleet_name_ar(String fleet_name_ar) {
        this.fleet_name_ar = fleet_name_ar;
    }

    public String getCommercial_reg_no() {
        return commercial_reg_no;
    }

    public void setCommercial_reg_no(String commercial_reg_no) {
        this.commercial_reg_no = commercial_reg_no;
    }

    public String getContact_person_name() {
        return contact_person_name;
    }

    public void setContact_person_name(String contact_person_name) {
        this.contact_person_name = contact_person_name;
    }

    public String getCompany_rating() {
        return company_rating;
    }

    public void setCompany_rating(String company_rating) {
        this.company_rating = company_rating;
    }

    public String getContact_number() {
        return contact_number;
    }

    public void setContact_number(String contact_number) {
        this.contact_number = contact_number;
    }
}
