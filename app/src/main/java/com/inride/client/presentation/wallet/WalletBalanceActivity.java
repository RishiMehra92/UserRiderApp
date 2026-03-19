package com.inride.client.presentation.wallet;

import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.SwitchCompat;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import com.inride.client.core.util.HomeUtil;
import com.inride.client.presentation.hyper.activity.BasePaymentActivity;
import com.inride.client.presentation.hyper.receiver.CheckoutBroadcastReceiver;
import com.inride.client.presentation.hyper.task.PaymentStatusRequestListener;
import com.inride.client.R;
 import com.inride.client.core.util.MyApplication;
 import com.inride.client.presentation.wallet.PayoutHistory.PayoutHistoryActivity;
import com.inride.client.presentation.wallet.RequestPayout.RequestPayoutActivity;
import com.inride.client.presentation.wallet.TransferHistoryActivityNew;
import com.inride.client.presentation.wallet.SendCreditActivityNew;
import com.inride.client.presentation.wallet.RechargeWalletActivityNew;
import com.inride.client.presentation.wallet.model.StripeCardResponse;
import com.inride.client.core.common.Preferences;
import com.inride.client.presentation.wallet.WalletTransactionActivityNew;
import com.inride.client.core.receiver.MyReceiver;
import com.inride.client.core.network.retrofit.ApiClient;
import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.core.network.retrofit.ApiResponseFlags;
import com.oppwa.mobile.connect.checkout.dialog.CheckoutActivity;
import com.oppwa.mobile.connect.checkout.meta.CheckoutSettings;

import kotlinx.serialization.json.Json;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class WalletBalanceActivity extends BasePaymentActivity implements PaymentStatusRequestListener {
    ConstraintLayout slidingLayoutAssigning;
    RelativeLayout rr_backView;
    LinearLayout ll_recharge,llAddFund,buttonAddLocationFev,ll_NoCardview,llAddCard,ll_cash,ll_addCard;
    LinearLayout ll_sendCredits,ll_RequestCredit,ll_withdrawalRequest;
    RecyclerView recyclerView;
    TextView txtWalletBalance,txtCurrency,tvAddMore;
    Context mContext = this;
    private ApiInterface apiInterface;
    ProgressBar pdLoading;
    TextView tvToolbarTitle;
    TextView txt_ViewTransaction;
    private BroadcastReceiver mReciever = null;
    Dialog dialogOffer;
    Boolean isFromWhereTo = false;
    RadioButton radioCash;
    LinearLayout  ll_withdrawalHistory,ll_TransferHistory;
    SwitchCompat swtWallet;
    ImageView imgCardPay;
    TextView tvWalletAmt;
    ImageView imageViewSep2;
    ImageView imageViewSep;
    LinearLayout ll_wallet;
    String paymentPreference  = "1";
    ArrayList<TestCardSaveModel> testCards= new ArrayList<>();
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    @Override
    protected void onResume() {
        super.onResume();
        slidingLayoutAssigning.setVisibility(View.GONE);
        // HomeActivity.checkForAccessTokenChange(this);
        getBalance(true);
        // getCardList();

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_wallet_balance);
        mReciever = new MyReceiver(this);
        broadcastIntent();
        paymentPreference = Preferences.get(mContext,Preferences.KEY_PAYMENT_PREFERENCE);

        swtWallet =   findViewById(R.id.swtWallet);
        tvWalletAmt =   findViewById(R.id.tvWalletAmt);

        imageViewSep =   findViewById(R.id.imageViewSep);
        imageViewSep2 =   findViewById(R.id.imageViewSep2);
        ll_wallet =   findViewById(R.id.ll_wallet);
        imgCardPay =   findViewById(R.id.imgCardPay);


        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        slidingLayoutAssigning =   findViewById(R.id.slidingLayoutAssigning);
        txt_ViewTransaction =   findViewById(R.id.txt_ViewTransaction);
        tvToolbarTitle.setVisibility(View.VISIBLE);
        tvToolbarTitle.setText(mContext.getString(R.string.payments));

        ll_withdrawalRequest = findViewById(R.id.ll_withdrawalRequest);
        ll_withdrawalHistory = findViewById(R.id.ll_withdrawalHistory);
        ll_TransferHistory = findViewById(R.id.ll_TransferHistory);
        radioCash = findViewById(R.id.radioCash);
        ll_cash = findViewById(R.id.ll_cash);
        rr_backView = findViewById(R.id.rr_backView);
        llAddFund = findViewById(R.id.llAddFund);
        recyclerView = findViewById(R.id.cardRecycler);
        buttonAddLocationFev = findViewById(R.id.buttonAddLocationFev);
        ll_sendCredits = findViewById(R.id.ll_sendCredits);
        ll_RequestCredit = findViewById(R.id.ll_RequestCredit);
        ll_NoCardview = findViewById(R.id.ll_NoCardview);
        txtWalletBalance = findViewById(R.id.txtWalletBalance);
        llAddCard = findViewById(R.id.llAddCard);
        ll_addCard = findViewById(R.id.ll_addCard);
        txtCurrency = findViewById(R.id.txtCurrency);
        tvAddMore = findViewById(R.id.tvAddMore);
        ll_recharge = findViewById(R.id.ll_recharge);
        pdLoading = (ProgressBar) findViewById(R.id.pdLoading);
        ll_withdrawalRequest =   findViewById(R.id.ll_withdrawalRequest);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);

        isFromWhereTo = getIntent().getBooleanExtra("isFromWhereTo",false);

        if(Preferences.getInt(mContext,Preferences.KEY_IS_WALLET_ENABLE) == 0){
            ll_recharge.setVisibility(View.GONE);
            ll_wallet.setVisibility(View.GONE);
            imageViewSep2.setVisibility(View.GONE);
            imageViewSep.setVisibility(View.GONE);
            imgCardPay.setImageResource(R.drawable.ic_selected_radio);
            paymentPreference = "1";
            Preferences.save(mContext,Preferences.KEY_PAYMENT_PREFERENCE,paymentPreference);
        }




        swtWallet.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                if(swtWallet.isChecked()){
                    paymentPreference = "2";
                    imgCardPay.setImageResource(R.drawable.ic_radio_button);
                    Preferences.save(mContext,Preferences.KEY_PAYMENT_PREFERENCE,paymentPreference);
                    updatePaymentPreference();
                }
                else{
                    paymentPreference = "1";
                    imgCardPay.setImageResource(R.drawable.ic_selected_radio);
                    Preferences.save(mContext,Preferences.KEY_PAYMENT_PREFERENCE,paymentPreference);
                    updatePaymentPreference();
                }

                if(isFromWhereTo){
                    Intent gfgResultAnalyze = new Intent();
                    gfgResultAnalyze.putExtra("paymentPreference", paymentPreference);
                    setResult(1011,gfgResultAnalyze);
                    finish();
                }
            }
        });


        if(paymentPreference.equals("1")){
            imgCardPay.setImageResource(R.drawable.ic_selected_radio);
            swtWallet.setChecked(false);
        }else{
            imgCardPay.setImageResource(R.drawable.ic_radio_button);
            swtWallet.setChecked(true);
        }


        rr_backView.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                performBackPressed();
            }
        });

        tvAddMore.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                addCards();
            }
        }); ll_addCard.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                Intent in = new Intent(WalletBalanceActivity.this,AddCardsActivity.class);
                startActivity(in);
            }
        }); ll_TransferHistory.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                Intent in = new Intent(WalletBalanceActivity.this, TransferHistoryActivityNew.class);
                startActivity(in);
            }
        });

        ll_cash.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isFromWhereTo){
                    paymentPreference = "1";
                    imgCardPay.setImageResource(R.drawable.ic_selected_radio);
                    Preferences.save(mContext,Preferences.KEY_PAYMENT_PREFERENCE,paymentPreference);
                    updatePaymentPreference();
                    swtWallet.setChecked(false);

                    Intent gfgResultAnalyze = new Intent();
                    gfgResultAnalyze.putExtra("paymentPreference", paymentPreference);
                    setResult(1011,gfgResultAnalyze);
                    finish();
                }else{
                    paymentPreference = "1";
                    imgCardPay.setImageResource(R.drawable.ic_selected_radio);
                    Preferences.save(mContext,Preferences.KEY_PAYMENT_PREFERENCE,paymentPreference);
                    updatePaymentPreference();
                    swtWallet.setChecked(false);
                }
            }
        });

        txt_ViewTransaction.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                Intent in = new Intent(WalletBalanceActivity.this, WalletTransactionActivityNew.class);
                startActivity(in);
            }
        });
        ll_recharge.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
               /* Intent in = new Intent(WalletBalanceActivity.this, PayActivity.class);
                startActivity(in);
*/
               /*  Intent in = new Intent(WalletBalanceActivity.this, AddFundsActivity.class);
               startActivity(in);*/

               Intent in = new Intent(WalletBalanceActivity.this, RechargeWalletActivityNew.class);
                startActivity(in);

                //navigateToHyperPay("123456789");
                // slidingLayoutAssigning.setVisibility(View.VISIBLE);
               // ShowAddCards();
               // openCardDialog();

            }
        });
        llAddCard.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                addCards();
            }
        });

        getBalance(true);
        //getCardList();
        txtCurrency.setText(Preferences.get(mContext,Preferences.CURRENCY));


        ll_sendCredits.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent in = new Intent(WalletBalanceActivity.this, SendCreditActivityNew.class);
                in.putExtra("From",mContext.getString(R.string.send_credits));
                startActivity(in);
            }
        }); ll_RequestCredit.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent in = new Intent(WalletBalanceActivity.this, SendCreditActivityNew.class);
                in.putExtra("From",mContext.getString(R.string.request_credits));

                startActivity(in);
            }
        });  ll_withdrawalRequest.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
             Intent in = new Intent(WalletBalanceActivity.this, RequestPayoutActivity.class);
                in.putExtra("walletBalance",txtWalletBalance.getText().toString());
                startActivity(in);
            }
        });


        ll_withdrawalHistory.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent in = new Intent(WalletBalanceActivity.this, PayoutHistoryActivity.class);
                startActivity(in);
            }
        });



    }

    private void ShowAddCards(){
        testCards.clear();
        testCards.add(new TestCardSaveModel("4200000000000000","VISA","1"));
        testCards.add(new TestCardSaveModel("5200000000000000","MASTER","0"));
        testCards.add(new TestCardSaveModel("4560000000000000","MADA","0"));

        SaveCardListAdapter adapter = new SaveCardListAdapter(testCards,WalletBalanceActivity.this);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(WalletBalanceActivity.this));
        recyclerView.setAdapter(adapter);
    }
    private void navigateToHyperPay(String orderId) {

        startActivity(new Intent(this, RechargeWalletActivityNew.class));

        // requestCheckoutId(getString(R.string.checkout_ui_callback_scheme),orderId,"100","INR");
    }

    @Override
    public void onCheckoutIdReceived(String checkoutId) {
        super.onCheckoutIdReceived(checkoutId);
        if (checkoutId != null) {
            openCheckoutUI(checkoutId);
        }
    }

    private void openCheckoutUI(String checkoutId) {
        CheckoutSettings checkoutSettings = createCheckoutSettings(checkoutId, getString(R.string.checkout_ui_callback_scheme));
        /* Set componentName if you want to receive callbacks from the checkout */
        ComponentName componentName = new ComponentName(
                getPackageName(), CheckoutBroadcastReceiver.class.getName());
        /* Set up the Intent and start the checkout activity. */
        Intent intent = checkoutSettings.createCheckoutActivityIntent(this, componentName);
        startActivityForResult(intent, CheckoutActivity.REQUEST_CODE_CHECKOUT);
    }


    public void updatePaymentPreference(){
        if(MyApplication.getInstance().isOnline()) {
            //  pdLoading.setVisibility(View.VISIBLE);
            String access_token =    Preferences.get(mContext, Preferences.ACCESS_TOKEN);

            HashMap<String, String> params = new HashMap<>();
            params.put("access_token", access_token);
            params.put("payment_preference", Preferences.get(mContext,Preferences.KEY_PAYMENT_PREFERENCE));
            new HomeUtil().putDefaultParams(params);
             Call<JsonObject> resultCall = apiInterface.updatePaymentPreference(params);
            resultCall.enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {

                }

                @Override
                public void onFailure(Call<JsonObject> call, Throwable t) {

                }
            });
        }


    }



    public void getCardList(){
        if(MyApplication.getInstance().isOnline()) {
            //  pdLoading.setVisibility(View.VISIBLE);

            String access_token =    Preferences.get(mContext, Preferences.ACCESS_TOKEN);

            HashMap<String, String> params = new HashMap<>();
            params.put("access_token", access_token);
            new HomeUtil().putDefaultParams(params);
            Log.i("ScheduledRide","deleteUpcomingRide : params :"+params);
            Call<CardList> resultCall = apiInterface.getCardList(params);
            resultCall.enqueue(new Callback<CardList>() {
                @Override
                public void onResponse(Call<CardList> call, Response<CardList> response) {
                    try {
                        // pdLoading.setVisibility(View.GONE);
                        Gson gson = new Gson();
                        String successResponse = gson.toJson(response.body());
                        Log.i("OTPparams", "" +successResponse);
                        JSONObject jObj = new JSONObject(successResponse);
                        if (jObj != null) {
                            int flag = jObj.optInt("flag", ApiResponseFlags.ACTION_COMPLETE.getOrdinal());

                            if (ApiResponseFlags.ACTION_FAILED.getOrdinal() == flag) {
                                String error = jObj.getString("error");
                                Toast.makeText(mContext, ""+error, Toast.LENGTH_SHORT).show();

                                //  updateMenuBar = true;
                            } else if (ApiResponseFlags.ACTION_COMPLETE.getOrdinal() == flag) {
                                if (response.body().getData().size()!=0){

                                    ll_NoCardview.setVisibility(View.GONE);
                                    recyclerView.setVisibility(View.VISIBLE);
                                    List<Datum> arrayListCard= new ArrayList<>();
                                    arrayListCard = response.body().getData();
                                  /*  SaveCardListAdapter adapter = new SaveCardListAdapter(arrayListCard,WalletBalanceActivity.this);
                                    recyclerView.setHasFixedSize(true);
                                    recyclerView.setLayoutManager(new LinearLayoutManager(WalletBalanceActivity.this));
                                    recyclerView.setAdapter(adapter);*/
                                }else{
                                    ll_NoCardview.setVisibility(View.VISIBLE);
                                    recyclerView.setVisibility(View.GONE);
                                }

                            }
                            else if(flag== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                                com.inride.client.core.util.Utils.logoutUser(mContext, WalletBalanceActivity.this);
                            }
                            else if(flag== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                                somethingWentWrongDialog();
                            }
                        }

                    } catch (Exception exception) {
                        exception.printStackTrace();
                        somethingWentWrongDialog();
                    }
                }

                @Override
                public void onFailure(Call<CardList> call, Throwable t) {
                    //  pdLoading.setVisibility(View.GONE);
                    somethingWentWrongDialog();
                }
            });
        }


    }

    public void getBalance(final boolean showDialog){
        if(MyApplication.getInstance().isOnline()) {
            pdLoading.setVisibility(View.VISIBLE);

            String access_token =    Preferences.get(mContext, Preferences.ACCESS_TOKEN);

            HashMap<String, String> params = new HashMap<>();
            params.put("access_token", access_token);
            params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE));
            params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE));
            new HomeUtil().putDefaultParams(params);
            Log.i("ScheduledRide","deleteUpcomingRide : params :"+params);
            Call<JsonObject> resultCall = apiInterface.fetchWalletBalance(params);
            resultCall.enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                    try {
                        pdLoading.setVisibility(View.GONE);
                       /* Gson gson = new Gson();
                        String successResponse = gson.toJson(response.body());*/
                        JSONObject jObj = new JSONObject(response.body().toString());
                        if (jObj != null) {
                            int flag = jObj.optInt("flag", ApiResponseFlags.SUCCESS_FLAG.getOrdinal());

                            if(flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal()){
                                JSONObject jObjData = jObj.getJSONObject("data");
                                double walletBalance = jObjData.getDouble("wallet_balace");
                                float walletBalanceFloat = (float) walletBalance;
                                Preferences.saveFloat(mContext,Preferences.WALLET_BALANCE,walletBalanceFloat);
                                txtWalletBalance.setText(String.valueOf(walletBalance));
                                tvWalletAmt.setText(walletBalance+" "+Preferences.get(mContext,Preferences.CURRENCY));
                                txtCurrency.setText(Preferences.get(mContext,Preferences.CURRENCY));
                            }
                            else if(flag== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                                com.inride.client.core.util.Utils.logoutUser(mContext, WalletBalanceActivity.this);
                            }
                            else if(response.code()== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                                somethingWentWrongDialog();
                            }
                        }

                    } catch (Exception exception) {
                        exception.printStackTrace();
                        somethingWentWrongDialog();
                    }
                }

                @Override
                public void onFailure(Call<JsonObject> call, Throwable t) {
                    pdLoading.setVisibility(View.GONE);
                    somethingWentWrongDialog();
                }
            });
        }
    }

    public void somethingWentWrongDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_user_account_delete);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        TextView btnBack = dialog.findViewById(R.id.btnBack);
        TextView lblCancelRequest = dialog.findViewById(R.id.lblCancelRequest);
        TextView tvCancelRequestMessage = dialog.findViewById(R.id.tvCancelRequestMessage);
        btnBack.setText("Close");
        lblCancelRequest.setText(R.string.something_went_wrong);
        tvCancelRequestMessage.setText(R.string.please_check_your_internet_connection_and_try_again);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();

            }
        });

        TextView brnCancel = dialog.findViewById(R.id.brnCancel);
        brnCancel.setVisibility(View.GONE);

        brnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        dialog.show();
    }


    public void addCards(){
        if(MyApplication.getInstance().isOnline()) {
            pdLoading.setVisibility(View.VISIBLE);
            String access_token =    Preferences.get(mContext, Preferences.ACCESS_TOKEN);
            CardItem cardItem = new CardItem();
            cardItem.setAccess_token(access_token);
            cardItem.setBrand("NOMADA");
            cardItem.setCurrency("SAR");

            Call<AddCardModel> resultCall = apiInterface.addCards(cardItem);
            resultCall.enqueue(new Callback<AddCardModel>() {
                @Override
                public void onResponse(Call<AddCardModel> call, Response<AddCardModel> response) {
                    try {
                        pdLoading.setVisibility(View.GONE);
                        Gson gson = new Gson();
                        String successResponse = gson.toJson(response.body());
                        Log.i("OTPparams", "" +successResponse);
                        JSONObject jObj = new JSONObject(successResponse);
                        if (jObj != null) {
                            int flag = jObj.optInt("flag", ApiResponseFlags.ACTION_COMPLETE.getOrdinal());

                            if(flag == ApiResponseFlags.ACTION_COMPLETE.getOrdinal()){
                                Intent in = new Intent(WalletBalanceActivity.this,WebViewAddCArdActivity.class);
                                in.putExtra("URL",response.body().getHtmlLink());
                                in.putExtra("title",getString(R.string.add_card));
                                startActivity(in);

                            } else if(flag== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                                com.inride.client.core.util.Utils.logoutUser(mContext, WalletBalanceActivity.this);
                            } else if (ApiResponseFlags.ACTION_FAILED.getOrdinal() == flag) {
                                String error = jObj.getString("error");
                                Toast.makeText(mContext, ""+error, Toast.LENGTH_SHORT).show();
                                //  updateMenuBar = true;
                            }
                        }

                    } catch (Exception exception) {
                        exception.printStackTrace();
                        Toast.makeText(mContext,   getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                    }
                }

                @Override
                public void onFailure(Call<AddCardModel> call, Throwable t) {
                    pdLoading.setVisibility(View.GONE);
                    Toast.makeText(mContext,  getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                }
            });
        }


    }


    public void performBackPressed() {
        finish();
        overridePendingTransition(R.anim.left_in, R.anim.left_out);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        performBackPressed();
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
    }


    public void deleteCards(Datum datum){
        if(MyApplication.getInstance().isOnline()) {
            pdLoading.setVisibility(View.VISIBLE);
            String access_token =    Preferences.get(mContext, Preferences.ACCESS_TOKEN);
            pdLoading.setVisibility(View.VISIBLE);
            CardItemDelete cardItem = new CardItemDelete();
            cardItem.setAccess_token(access_token);
            cardItem.setCard_id(datum.getCardId());
            cardItem.setClient_id("EEBUOvQq7RRJBxJm");
            cardItem.setClient_secret("gJJi0mlw2iVU5Syu58ImglbNYm0tJKyB");
            Call<StripeCardResponse> resultCall = apiInterface.deleteCardHyperpayNew(cardItem);
            resultCall.enqueue(new Callback<StripeCardResponse>() {
                @Override
                public void onResponse(Call<StripeCardResponse> call, Response<StripeCardResponse> response) {
                    try {
                        pdLoading.setVisibility(View.GONE);
                        Gson gson = new Gson();
                        String successResponse = gson.toJson(response.body());
                        Log.i("OTPparams", "" +successResponse);
                        JSONObject jObj = new JSONObject(successResponse);
                        if (jObj != null) {
                            int flag = jObj.optInt("flag", ApiResponseFlags.ACTION_COMPLETE.getOrdinal());

                            if (ApiResponseFlags.ACTION_FAILED.getOrdinal() == flag) {
                                String error = jObj.getString("message");
                                Toast.makeText(mContext, ""+error, Toast.LENGTH_SHORT).show();
                                //  updateMenuBar = true;
                            }
                            else if(flag== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                                com.inride.client.core.util.Utils.logoutUser(mContext, WalletBalanceActivity.this);
                            }
                            else if (ApiResponseFlags.ACTION_COMPLETE.getOrdinal() == flag) {
                                getCardList();
                            } else if (flag == 302) {
                                String error = jObj.getString("message");
                                Toast.makeText(mContext, ""+error, Toast.LENGTH_SHORT).show();
                                //  updateMenuBar = true;
                            }
                        }

                    } catch (Exception exception) {
                        exception.printStackTrace();
                        Toast.makeText(mContext,   getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                    }
                }

                @Override
                public void onFailure(Call<StripeCardResponse> call, Throwable t) {
                    pdLoading.setVisibility(View.GONE);
                    Toast.makeText(mContext,  getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                }
            });
        }


    }


    public void openCardDialog(){
        //dialogOffer = new Dialog(mContext, R.style.Theme_Dialog_close);
        dialogOffer = new Dialog(mContext, R.style.Theme_Dialog) {
            @Override
            public boolean onTouchEvent(MotionEvent event) {
                // Tap anywhere to close dialog.
                Rect dialogBounds = new Rect();
                getWindow().getDecorView().getHitRect(dialogBounds);
                if (!dialogBounds.contains((int) event.getX(),
                        (int) event.getY())) {
                    // You have clicked the grey area
                  /*  InputMethodManager inputMethodManager = (InputMethodManager) mContext
                            .getSystemService(mContext.INPUT_METHOD_SERVICE);
                    inputMethodManager.hideSoftInputFromWindow(dialogOffer
                            .getCurrentFocus().getWindowToken(), 0);*/
                    dialogOffer.dismiss();
                    // stop activity closing
                } else {
                   /* InputMethodManager inputMethodManager = (InputMethodManager) mContext
                            .getSystemService(mContext.INPUT_METHOD_SERVICE);
                    inputMethodManager.hideSoftInputFromWindow(dialogOffer
                            .getCurrentFocus().getWindowToken(), 0);*/
                    dialogOffer.dismiss();
                }
                return true;
            }
        };
        WindowManager.LayoutParams params = getWindow().getAttributes();
        params.width = WindowManager.LayoutParams.MATCH_PARENT;
        params.height = WindowManager.LayoutParams.MATCH_PARENT;
        params.gravity = Gravity.CENTER;
        getWindow().setAttributes(params);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE );
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH, WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH);
        dialogOffer.setCancelable(true);
        dialogOffer.setCanceledOnTouchOutside(true);
        dialogOffer.setContentView(R.layout.add_card_dialog_layout);
        TextView buttonConfirmRequest=dialogOffer.findViewById(R.id.buttonConfirmRequest);
        buttonConfirmRequest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });
        dialogOffer.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialogOffer.show();
    }


}
