package com.inride.client.presentation.wallet.Fund;

public class CardItemForPay {
    String access_token;
    int amount;
    String currency;
    String brand;
    String login_type;
    String tnxfor;
    String client_id = "EEBUOvQq7RRJBxJm";
    String client_secret = "gJJi0mlw2iVU5Syu58ImglbNYm0tJKyB";

    public String getClient_id() {
        return client_id;
    }

    public void setClient_id(String client_id) {
        this.client_id = client_id;
    }

    public String getClient_secret() {
        return client_secret;
    }

    public void setClient_secret(String client_secret) {
        this.client_secret = client_secret;
    }

    public String getAccess_token() {
        return access_token;
    }

    public void setAccess_token(String access_token) {
        this.access_token = access_token;
    }


    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getLogin_type() {
        return login_type;
    }

    public void setLogin_type(String login_type) {
        this.login_type = login_type;
    }

    public String getTnxfor() {
        return tnxfor;
    }

    public void setTnxfor(String tnxfor) {
        this.tnxfor = tnxfor;
    }
}
