
package com.inride.client.presentation.wallet.Transaction.Tmodel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Datum__2 {

    @SerializedName("txn_id")
    @Expose
    private Integer txnId;
    @SerializedName("txn_type")
    @Expose
    private Integer txnType;
    @SerializedName("amount")
    @Expose
    private Integer amount;
    @SerializedName("client_id")
    @Expose
    private String clientId;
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
    @SerializedName("currency")
    @Expose
    private String currency;
    @SerializedName("utc_offset")
    @Expose
    private String utcOffset;
    @SerializedName("city_id")
    @Expose
    private Integer cityId;
    @SerializedName("last_wallet_balance")
    @Expose
    private Integer lastWalletBalance;
    @SerializedName("after_tnx")
    @Expose
    private Integer afterTnx;
    @SerializedName("month")
    @Expose
    private String month;
    @SerializedName("other_reason")
    @Expose
    private String otherReason;
    @SerializedName("invoice_number")
    @Expose
    private String invoiceNumber;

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

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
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

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getUtcOffset() {
        return utcOffset;
    }

    public void setUtcOffset(String utcOffset) {
        this.utcOffset = utcOffset;
    }

    public Integer getCityId() {
        return cityId;
    }

    public void setCityId(Integer cityId) {
        this.cityId = cityId;
    }

    public Integer getLastWalletBalance() {
        return lastWalletBalance;
    }

    public void setLastWalletBalance(Integer lastWalletBalance) {
        this.lastWalletBalance = lastWalletBalance;
    }

    public Integer getAfterTnx() {
        return afterTnx;
    }

    public void setAfterTnx(Integer afterTnx) {
        this.afterTnx = afterTnx;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public String getOtherReason() {
        return otherReason;
    }

    public void setOtherReason(String otherReason) {
        this.otherReason = otherReason;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

}
