package com.inride.client.presentation.wallet.AmountModel;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class AmountListWallet {

@SerializedName("amount")
@Expose
private Integer amount;
@SerializedName("image")
@Expose
private String image;
    private boolean isSelected = false;

public Integer getAmount() {
return amount;
}

public void setAmount(Integer amount) {
this.amount = amount;
}

public String getImage() {
return image;
}

public void setImage(String image) {
this.image = image;
}

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

}