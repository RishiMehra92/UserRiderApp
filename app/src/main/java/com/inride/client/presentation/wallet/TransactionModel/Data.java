
package com.inride.client.presentation.wallet.TransactionModel;

import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Data {

    @SerializedName("tnx_list")
    @Expose
    private List<Tnx> tnxList;

    public List<Tnx> getTnxList() {
        return tnxList;
    }

    public void setTnxList(List<Tnx> tnxList) {
        this.tnxList = tnxList;
    }

}
