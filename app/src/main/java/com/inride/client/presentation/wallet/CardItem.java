package com.inride.client.presentation.wallet;

public class CardItem {
    String access_token;
    int amount;
    String currency;
    String brand;
    String login_type;
    String tnxfor;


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
