package com.inride.android.Wallet;

public class TestCardSaveModel {
    String last4;
    String brand;
    String select;

    public TestCardSaveModel(String last4, String brand, String select) {
        this.last4 = last4;
        this.brand = brand;
        this.select = select;
    }

    public String getLast4() {
        return last4;
    }

    public void setLast4(String last4) {
        this.last4 = last4;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getSelect() {
        return select;
    }

    public void setSelect(String select) {
        this.select = select;
    }
}
