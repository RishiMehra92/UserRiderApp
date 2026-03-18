
package com.inride.client.presentation.wallet.Transaction.Tmodel;

import java.util.List;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Datum__1 {

    @SerializedName("key")
    @Expose
    private Integer key;
    @SerializedName("txn_date")
    @Expose
    private String txnDate;
    @SerializedName("txn_time")
    @Expose
    private String txnTime;
    @SerializedName("currency")
    @Expose
    private String currency;
    @SerializedName("totalAmount")
    @Expose
    private Integer totalAmount;
    @SerializedName("data")
    @Expose
    private List<Datum__2> data;
    @SerializedName("tnx_type")
    @Expose
    private String tnxType;

    public Integer getKey() {
        return key;
    }

    public void setKey(Integer key) {
        this.key = key;
    }

    public String getTxnDate() {
        return txnDate;
    }

    public void setTxnDate(String txnDate) {
        this.txnDate = txnDate;
    }

    public String getTxnTime() {
        return txnTime;
    }

    public void setTxnTime(String txnTime) {
        this.txnTime = txnTime;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Integer getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Integer totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<Datum__2> getData2() {
        return data;
    }

    public void setData(List<Datum__2> data) {
        this.data = data;
    }

    public String getTnxType() {
        return tnxType;
    }

    public void setTnxType(String tnxType) {
        this.tnxType = tnxType;
    }

}
