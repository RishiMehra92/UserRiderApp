
package com.inride.android.Wallet.Transaction.Tmodel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Transaction {

    @SerializedName("txn_id")
    @Expose
    private Integer txnId;
    @SerializedName("txn_type")
    @Expose
    private Integer txnType;
    @SerializedName("amount")
    @Expose
    private Double amount;
    @SerializedName("txn_date")
    @Expose
    private String txnDate;
    @SerializedName("txn_time")
    @Expose
    private String txnTime;
    @SerializedName("logged_on")
    @Expose
    private String loggedOn;
    @SerializedName("wallet_txn")
    @Expose
    private Integer walletTxn;
    @SerializedName("paytm")
    @Expose
    private Integer paytm;
    @SerializedName("mobikwik")
    @Expose
    private Integer mobikwik;
    @SerializedName("freecharge")
    @Expose
    private Integer freecharge;
    @SerializedName("reference_id")
    @Expose
    private Integer referenceId;
    @SerializedName("event")
    @Expose
    private Integer event;
    @SerializedName("reason")
    @Expose
    private String reason;
    @SerializedName("txn_text")
    @Expose
    private String txnText;

    public Integer getTxnId() {
        return txnId;
    }

    public void setTxnId(Integer txnId) {
        this.txnId = txnId;
    }

    public Integer getTxnType() {
        return txnType;
    }

    public void setTxnType(Integer txnType) {
        this.txnType = txnType;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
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

    public String getLoggedOn() {
        return loggedOn;
    }

    public void setLoggedOn(String loggedOn) {
        this.loggedOn = loggedOn;
    }

    public Integer getWalletTxn() {
        return walletTxn;
    }

    public void setWalletTxn(Integer walletTxn) {
        this.walletTxn = walletTxn;
    }

    public Integer getPaytm() {
        return paytm;
    }

    public void setPaytm(Integer paytm) {
        this.paytm = paytm;
    }

    public Integer getMobikwik() {
        return mobikwik;
    }

    public void setMobikwik(Integer mobikwik) {
        this.mobikwik = mobikwik;
    }

    public Integer getFreecharge() {
        return freecharge;
    }

    public void setFreecharge(Integer freecharge) {
        this.freecharge = freecharge;
    }

    public Integer getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(Integer referenceId) {
        this.referenceId = referenceId;
    }

    public Integer getEvent() {
        return event;
    }

    public void setEvent(Integer event) {
        this.event = event;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getTxnText() {
        return txnText;
    }

    public void setTxnText(String txnText) {
        this.txnText = txnText;
    }

}
