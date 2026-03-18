
package com.inride.client.presentation.ridehistory.RideSummaryModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class SupportData {

    @SerializedName("2")
    @Expose
    private List<_2> _2;
    @SerializedName("4")
    @Expose
    private List<_4> _4;

    public List<_2> get2() {
        return _2;
    }

    public void set2(List<_2> _2) {
        this._2 = _2;
    }

    public List<_4> get4() {
        return _4;
    }

    public void set4(List<_4> _4) {
        this._4 = _4;
    }

}
