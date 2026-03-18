
package com.inride.client.presentation.wallet.AmountModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class AmountListModel {

    @SerializedName("flag")
    @Expose
    private Integer flag;
    @SerializedName("currency")
    @Expose
    private String currency;
    @SerializedName("amount_list")
    @Expose
    private List<AmountListWallet> amountList = null;

    public Integer getFlag() {
        return flag;
    }

    public void setFlag(Integer flag) {
        this.flag = flag;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public List<AmountListWallet> getAmountList() {
        return amountList;
    }

    public void setAmountList(List<AmountListWallet> amountList) {
        this.amountList = amountList;
    }

}
