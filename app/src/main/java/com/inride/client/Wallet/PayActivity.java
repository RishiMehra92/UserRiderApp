package com.inride.client.Wallet;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.airbnb.lottie.LottieAnimationView;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.inride.client.HomeUtil;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.activity.BaseActivity;
import com.inride.client.common.Preferences;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.retrofit.ApiResponseFlags;
import com.payment.paymentsdk.PaymentSdkActivity;
import com.payment.paymentsdk.PaymentSdkConfigBuilder;
import com.payment.paymentsdk.integrationmodels.PaymentSdkApms;
import com.payment.paymentsdk.integrationmodels.PaymentSdkBillingDetails;
import com.payment.paymentsdk.integrationmodels.PaymentSdkConfigurationDetails;
import com.payment.paymentsdk.integrationmodels.PaymentSdkError;
import com.payment.paymentsdk.integrationmodels.PaymentSdkLanguageCode;
import com.payment.paymentsdk.integrationmodels.PaymentSdkShippingDetails;
import com.payment.paymentsdk.integrationmodels.PaymentSdkTokenFormat;
import com.payment.paymentsdk.integrationmodels.PaymentSdkTokenise;
import com.payment.paymentsdk.integrationmodels.PaymentSdkTransactionDetails;
import com.payment.paymentsdk.sharedclasses.interfaces.CallbackPaymentInterface;

import org.jetbrains.annotations.NotNull;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PayActivity extends BaseActivity implements CallbackPaymentInterface {

    List<PaymentSdkApms> alternativePaymentMethods;
    PaymentSdkConfigurationDetails configData;
    Context mContext = this;
    double amount;
    int tnx_id;
    RelativeLayout rr_payment;
    TextView txt_payment,txt_done,txt_status;
    LottieAnimationView lottie_annimation;
    ProgressBar pdLoading;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.update_paymenr);

        rr_payment = findViewById(R.id.rr_payment);
        txt_payment = findViewById(R.id.txt_payment);
        lottie_annimation = findViewById(R.id.lottie_annimation);
        pdLoading = findViewById(R.id.pdLoading);
        txt_done = findViewById(R.id.txt_done);
        txt_status = findViewById(R.id.txt_status);
        Intent in = getIntent();
        boolean isCard = in.getBooleanExtra("isCard",true);
        tnx_id = in.getIntExtra("tnx_id",0);
        String  addAmount = in.getStringExtra("amount");
        String  userMobile = in.getStringExtra("mobile");

        startPayment(isCard,tnx_id,addAmount,userMobile);

        txt_done.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

    }
    private void startPayment(boolean isCard,int tnx_id,String addAmount,String userMobile) {
        // String profileId = "106042";
        String profileId = "107038";
        //  String serverKey = "SWJNH2H6K6-JHJZ6HJN6K-ZNWHTRBLHB";
        String serverKey = "S6JNH2H6NG-JHLMMDK6LR-TKTL2J6GDR";
        // String clientKey = "C7KM9B-VKV96H-69GH6Q-B6P669";
        String clientKey = "CBKM9B-VK2R6H-BNNDKG-V7QHHH";
        PaymentSdkLanguageCode locale = PaymentSdkLanguageCode.EN;
        String screenTitle = "INRIDE PAYMENTS";
        String cartId = ""+tnx_id;
        String cartDesc = "cart description";
        String currency = "SAR";
        String merchantCountryCode = "SA";
        String userEmail = Preferences.get(this, Preferences.USER_EMAIL);
        String userName =  Preferences.get(this, Preferences.USER_NAME);
        amount = Double.parseDouble(addAmount);
        PaymentSdkBillingDetails billingData = new PaymentSdkBillingDetails(
                "MADINAH",
                "SA",
                userEmail,
                userName,
                userMobile,
                "MADINAH",
                "MADINAH",
                "112314"
        );
        PaymentSdkShippingDetails shippingData = new PaymentSdkShippingDetails(
                "MADINAH",
                "SA",
                userEmail,
                userName,
                userMobile,
                "3510",
                "MADINAH",
                "112314"
        );

        if (!isCard){
            alternativePaymentMethods = new ArrayList<>();
            alternativePaymentMethods.add(0,PaymentSdkApms.STC_PAY);
            configData = new PaymentSdkConfigBuilder(profileId, serverKey, clientKey, amount, currency)
                    .setCartDescription(cartDesc)
                    .setLanguageCode(locale)
                    .setBillingData(billingData)
                    .setMerchantCountryCode(merchantCountryCode) // ISO alpha 2
                    .setCartId(cartId)
                    .setShippingData(shippingData)
                    . setTokenise(PaymentSdkTokenise.USER_OPTIONAL, new PaymentSdkTokenFormat.Hex32Format())
                    .setAlternativePaymentMethods(alternativePaymentMethods)
                    .setMerchantIcon(getResources().getDrawable(R.mipmap.ic_launcher_round))
                    .setScreenTitle(screenTitle)
                    .isDigitalProduct(true)
                    .hideCardScanner(true)
                    .showBillingInfo(false)
                    .showShippingInfo(false)
                    .build();
            PaymentSdkActivity.startAlternativePaymentMethods(this,
                    configData,
                    this);
        }else {

            PaymentSdkTokenise tokeniseType =PaymentSdkTokenise.USER_OPTIONAL; // tokenise if optional as per user approval
            configData = new PaymentSdkConfigBuilder(profileId, serverKey, clientKey, amount, currency)
                    .setCartDescription(cartDesc)
                    .setLanguageCode(locale)
                    .setBillingData(billingData)
                    .setMerchantCountryCode(merchantCountryCode) // ISO alpha 2
                    .setCartId(cartId)
                    .setShippingData(shippingData)
                    . setTokenise(PaymentSdkTokenise.USER_OPTIONAL, new PaymentSdkTokenFormat.Hex32Format())
                    .setMerchantIcon(getResources().getDrawable(R.mipmap.ic_launcher_round))
                    .showBillingInfo(false)
                    .showShippingInfo(false)
                    .isDigitalProduct(true)
                    .forceShippingInfo(true)
                    .setScreenTitle(screenTitle)
                    .hideCardScanner(true)
                    .build();

            PaymentSdkActivity.startPaymentWithSavedCards(
                    this,
                    configData,
                    true,this);
        }

       /*  PaymentSdkActivity.startCardPayment(
                this,
                 configData,
                this);*/

//        PaymentSdkActivity.startPaymentWithSavedCards(this,
//               configData,
//                true,
//               this);

    }

    @Override
    public void onError(@NotNull PaymentSdkError paymentSdkError) {
        Toast.makeText(this, "errror"+paymentSdkError, Toast.LENGTH_SHORT).show();
     //   finish();
        try {
            JSONObject json = new JSONObject();
            json.put("transactionReference", "NA");
            JSONObject paymentResult = new JSONObject();
            paymentResult.put("responseMessage", "Payment Cancel");
            json.put("paymentResult", paymentResult);
            Gson gson = new Gson();
            String failResponse = gson.toJson(json.toString());


            String price = String.valueOf(amount);
            String cartID = String.valueOf(tnx_id);
            callUpdateTransaction(price,cartID,failResponse,"FAIL","");

        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onPaymentCancel() {
        Toast.makeText(this, "onCancel", Toast.LENGTH_SHORT).show();
        try {
            JSONObject json = new JSONObject();
            json.put("transactionReference", "NA");
            JSONObject paymentResult = new JSONObject();
            paymentResult.put("responseMessage", "Payment Cancel");
            json.put("paymentResult", paymentResult);
            Gson gson = new Gson();
            String failResponse = gson.toJson(json.toString());


            String price = String.valueOf(amount);
            String cartID = String.valueOf(tnx_id);
            callUpdateTransaction(price,cartID,failResponse,"FAIL","");

        } catch (JSONException e) {
            throw new RuntimeException(e);
        }


    }

    @Override
    public void onPaymentFinish(@NotNull PaymentSdkTransactionDetails paymentSdkTransactionDetails) {
       // Toast.makeText(this, "success", Toast.LENGTH_SHORT).show();
        Gson gson = new Gson();
        String json = gson.toJson(paymentSdkTransactionDetails);
        Log.d("AmSSSan", "Did payment success?: $"+json);
        if (paymentSdkTransactionDetails.isSuccess()){
            String amount = paymentSdkTransactionDetails.getCartAmount();
            String txnId = paymentSdkTransactionDetails.getCartID();
            String token = paymentSdkTransactionDetails.getToken();
            if (token!=null){
                callUpdateTransaction(amount,txnId,json,"SUCCESS",token);
            }else{
                callUpdateTransaction(amount,txnId,json,"SUCCESS","");
            }

        }else{
            String amount = paymentSdkTransactionDetails.getCartAmount();
            String txnId = paymentSdkTransactionDetails.getCartID();
            String token = paymentSdkTransactionDetails.getToken();

            if (token!=null){
                callUpdateTransaction(amount,txnId,json,"FAIL",token);
            }else{
                callUpdateTransaction(amount,txnId,json,"FAIL","");

            }
        }
    }



    private void callUpdateTransaction(String amt,String txnId,String response,String Status,String token) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                pdLoading.setVisibility(View.VISIBLE);
               /* pdLoading.setVisibility(View.VISIBLE);
                buttonRecharge.setText("");
                buttonRecharge.setEnabled(false);
                buttonRecharge.setClickable(false);*/
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                HashMap<String, String> params = new HashMap<>();
                params.put("client_id", "EEBUOvQq7RRJBxJm");
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
                params.put("amount", amt + "");
                params.put("response_json", response + "");
                params.put("tnx_id", txnId + "");
                params.put("card_token", token);
                params.put("payment_status", Status + "");
                params.put("paymentFor",  "Testing");
                params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE) + "");
                params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE) + "");
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");

                new HomeUtil().putDefaultParams(params);
                Log.i("Payment-Prams", "" + new JSONObject(params));

                Call<JsonObject> resultCall = apiInterface.updatePayment(params);
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try {
                            pdLoading.setVisibility(View.GONE);
                            JSONObject jObj = new JSONObject(response.body().toString());
                            if(jObj.getInt("flag") == 200){
                                //dialogOffer.dismiss();
                                JSONObject mJSonObj = jObj.getJSONObject("data");
                                Gson gson = new Gson();
                                String json = gson.toJson(mJSonObj.toString());
                                if (Status.equalsIgnoreCase("SUCCESS")){
                                    int   tnx_id = mJSonObj.getInt("wallet_balance");
                                    rr_payment.setVisibility(View.VISIBLE);
                                    txt_done.setVisibility(View.VISIBLE);
                                    lottie_annimation.setAnimation(R.raw.payment_done);
                                    txt_status.setVisibility(View.VISIBLE);
                                    txt_status.setText(getString(R.string.transaction_successful));
                                    txt_payment.setText(getString(R.string.updated_wallet_balance)+" "+tnx_id  +" "+Preferences.get(mContext,Preferences.CURRENCY));

                                }else{
                                    rr_payment.setVisibility(View.VISIBLE);
                                    txt_done.setVisibility(View.VISIBLE);
                                    lottie_annimation.setAnimation(R.raw.fail_transaction);
                                    txt_status.setVisibility(View.VISIBLE);
                                    txt_status.setText(getString(R.string.transaction_failed));
                                    txt_payment.setText(getString(R.string.something_went_wrong));
                                }
                                Log.d("Response", "APi Response - "+json);
                            }

                            else if(jObj.getInt("flag")== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    jObj.getInt("flag")==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
                                com.inride.client.Utils.Utils.logoutUser(mContext, PayActivity.this);
                            }
                            else if(jObj.getInt("flag")== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
                                if (!isDialodShow()){
                                    pdLoading.setVisibility(View.GONE);
                                    rr_payment.setVisibility(View.VISIBLE);
                                    txt_done.setVisibility(View.VISIBLE);
                                    lottie_annimation.setAnimation(R.raw.fail_transaction);
                                    txt_status.setVisibility(View.VISIBLE);
                                    txt_status.setText(getString(R.string.transaction_failed));
                                    txt_payment.setText(getString(R.string.something_went_wrong));
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            pdLoading.setVisibility(View.GONE);
                            rr_payment.setVisibility(View.VISIBLE);
                            txt_done.setVisibility(View.VISIBLE);
                            lottie_annimation.setAnimation(R.raw.fail_transaction);
                            txt_status.setVisibility(View.VISIBLE);
                            txt_status.setText(getString(R.string.transaction_failed));
                            txt_payment.setText(getString(R.string.something_went_wrong));
                        }
                    }
                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        t.printStackTrace();
                        pdLoading.setVisibility(View.GONE);
                        rr_payment.setVisibility(View.VISIBLE);
                        txt_done.setVisibility(View.VISIBLE);
                        lottie_annimation.setAnimation(R.raw.fail_transaction);
                        txt_status.setVisibility(View.VISIBLE);
                        txt_status.setText(getString(R.string.transaction_failed));
                        txt_payment.setText(getString(R.string.something_went_wrong));
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                pdLoading.setVisibility(View.GONE);
                rr_payment.setVisibility(View.VISIBLE);
                txt_done.setVisibility(View.VISIBLE);
                lottie_annimation.setAnimation(R.raw.fail_transaction);
                txt_status.setVisibility(View.VISIBLE);
                txt_status.setText(getString(R.string.transaction_failed));
                txt_payment.setText(getString(R.string.something_went_wrong));
            }
        }
    }



}

