package com.inride.client.Wallet;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.inride.client.R;
import com.inride.client.activity.BaseActivity;
import com.payment.paymentsdk.PaymentSdkActivity;
import com.payment.paymentsdk.PaymentSdkConfigBuilder;
import com.payment.paymentsdk.integrationmodels.PaymentSdkBillingDetails;
import com.payment.paymentsdk.integrationmodels.PaymentSdkConfigurationDetails;
import com.payment.paymentsdk.integrationmodels.PaymentSdkError;
import com.payment.paymentsdk.integrationmodels.PaymentSdkLanguageCode;
import com.payment.paymentsdk.integrationmodels.PaymentSdkShippingDetails;
import com.payment.paymentsdk.integrationmodels.PaymentSdkTransactionDetails;
import com.payment.paymentsdk.sharedclasses.interfaces.CallbackPaymentInterface;

import org.jetbrains.annotations.NotNull;

public class PayActivity extends AppCompatActivity implements CallbackPaymentInterface {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        startPayment();
    }
    private void startPayment() {
        String profileId = "106042";
        String serverKey = "SWJNH2H6K6-JHJZ6HJN6K-ZNWHTRBLHB";
        String clientKey = "C7KM9B-VKV96H-69GH6Q-B6P669";
        PaymentSdkLanguageCode locale = PaymentSdkLanguageCode.EN;
        String screenTitle = "Test SDK";
        String cartId = "123456";
        String cartDesc = "cart description";
        String currency = "SAR";
        String merchantCountryCode = "SA";
        double amount = 20.0;
        PaymentSdkBillingDetails billingData = new PaymentSdkBillingDetails(
                "City",
                "Country Code ISO2",
                "email1@domain.com",
                "name name",
                "+9176928989923",
                "121321",
                "address street",
                "480882"
        );
        PaymentSdkShippingDetails shippingData = new PaymentSdkShippingDetails(
                "City",
                "Country Code ISO2",
                "test@test.com",
                "name1 last1",
                "+917690898922",
                "3510",
                "street2",
                "480661"
        );
        PaymentSdkConfigurationDetails configData = new PaymentSdkConfigBuilder(profileId, serverKey, clientKey, amount, currency)
                .setCartDescription(cartDesc)
                .setLanguageCode(locale)
                .setBillingData(billingData)
                .setMerchantCountryCode(merchantCountryCode) // ISO alpha 2
                .setShippingData(shippingData)
                .setCartId(cartId)
                .showBillingInfo(true)
                .showShippingInfo(true)
                .forceShippingInfo(true)
                .setScreenTitle(screenTitle)
                .build();
        PaymentSdkActivity.startCardPayment(
                this,
                configData,
                this);
    }

    @Override
    public void onError(@NotNull PaymentSdkError paymentSdkError) {
        Toast.makeText(this, "errror"+paymentSdkError, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onPaymentCancel() {
        Toast.makeText(this, "onCancel", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onPaymentFinish(@NotNull PaymentSdkTransactionDetails paymentSdkTransactionDetails) {
        Toast.makeText(this, "success", Toast.LENGTH_SHORT).show();
        Log.d("AmSSSan", "Did payment success?: $"+paymentSdkTransactionDetails.isSuccess());

    }
}