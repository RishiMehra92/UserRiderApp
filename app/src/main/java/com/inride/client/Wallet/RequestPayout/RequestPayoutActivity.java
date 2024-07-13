package com.inride.client.Wallet.RequestPayout;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.telephony.PhoneNumberFormattingTextWatcher;
import android.text.Editable;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.widget.AppCompatTextView;

import com.google.gson.JsonObject;
import com.inride.client.HomeUtil;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.activity.BaseActivity;
import com.inride.client.common.Preferences;
import com.inride.client.common.Utils;
import com.inride.client.interfacee.Internetchange;
import com.inride.client.receiver.MyReceiver;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.retrofit.ApiResponseFlags;

import org.json.JSONObject;

import java.util.HashMap;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RequestPayoutActivity extends BaseActivity implements Internetchange {
    RelativeLayout rr_backView;
    View toolbar_shedow;
    TextView tvToolbarTitle;
    Context mContext = this;

    EditText et_AmountAdd;
    RelativeLayout rr_next;
    // BottomSheetDialog  addCardsBottomSheet;

    //for payment
    ImageView iv_flag;
    AppCompatTextView tvError,tvErrorEnterAmount;
    ScrollView scrollviewPay;
    TextView txt_currency,ttx_nextButton;
    RelativeLayout rlPhone;
    ProgressBar pdLoading;
    String walletBalance = "";
    ImageView imgStcPay,imgWithdraw;
    LinearLayout ll_withdrawl_account,ll_stc_pay;
    String paymentWithdrawMethod = "";
    View viewAccount,viewStc;

    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    @Override
    protected void onResume() {
        super.onResume();
        mReciever = new MyReceiver(this);
        broadcastIntent();
    }
    int minRecharge = 0;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_payout);
//        ActionBar actionBar = getSupportActionBar();
//        actionBar.hide();
        walletBalance = getIntent().getStringExtra("walletBalance");
        rr_backView = findViewById(R.id.rr_backView);
        et_AmountAdd = findViewById(R.id.et_AmountAdd);

        double walletBalanceValue = Double.parseDouble(walletBalance);
        int wallletBalanceInt = (int) Math.ceil(walletBalanceValue);
        int minAmt = Preferences.getInt(mContext,Preferences.KEY_PAYOUT_MIN_AMT);
        int thresoldAmt = wallletBalanceInt - minAmt ;
        et_AmountAdd.setHint(thresoldAmt+"");


        et_AmountAdd.requestFocus();
        ll_withdrawl_account =   findViewById(R.id.ll_withdrawl_account);
        viewAccount =   findViewById(R.id.viewAccount);
        viewStc =   findViewById(R.id.viewStc);
        ll_stc_pay =   findViewById(R.id.ll_stc_pay);
        imgStcPay =   findViewById(R.id.imgStcPay);
        imgWithdraw =   findViewById(R.id.imgWithdraw);
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
       // toolbar_shedow = findViewById(R.id.toolbar_shedow);
        rr_next = findViewById(R.id.rr_next);
       // toolbar_shedow.setVisibility(View.VISIBLE);
        tvToolbarTitle.setText(mContext.getString(R.string.payout));


        scrollviewPay =   findViewById(R.id.scrollviewPay);
        txt_currency =  findViewById(R.id.txt_currency);
        tvErrorEnterAmount =  findViewById(R.id.tvErrorEnterAmount);
        ttx_nextButton =  findViewById(R.id.ttx_nextButton);

        pdLoading = (ProgressBar) findViewById(R.id.pdLoading);
        rlPhone=findViewById(R.id.rlPhone);
        iv_flag=findViewById(R.id.iv_flag);
        tvError=findViewById(R.id.tvError);

        txt_currency.setText(""+Preferences.get(mContext,Preferences.CURRENCY));
        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });


        ll_withdrawl_account.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                viewStc.setBackgroundColor(mContext.getResources().getColor(R.color.grey_light));
                viewAccount.setBackgroundColor(mContext.getResources().getColor(R.color.grey_light));
                paymentWithdrawMethod = "ACCOUNT";
                imgWithdraw.setImageResource(R.drawable.radio_button_check);
                imgStcPay.setImageResource(R.drawable.ic_radio_button);
            }
        });

        ll_stc_pay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                viewStc.setBackgroundColor(mContext.getResources().getColor(R.color.grey_light));
                viewAccount.setBackgroundColor(mContext.getResources().getColor(R.color.grey_light));
                paymentWithdrawMethod = "STCPAY";
                imgWithdraw.setImageResource(R.drawable.ic_radio_button);
                imgStcPay.setImageResource(R.drawable.radio_button_check);
            }
        });

        // et_AmountAdd.requestFocus();
        rr_next.setClickable(false);
        rr_next.setEnabled(false);

        minRecharge =   Preferences.getInt(mContext, Preferences.MIN_RECHARGE);

        et_AmountAdd.addTextChangedListener(new PhoneNumberFormattingTextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // nothing to do here =D
                if(s.length() >0){
                    int value = Integer.parseInt(s.toString());
                    double walletBalanceValue = Double.parseDouble(walletBalance);
                    int wallletBalanceInt = (int) Math.ceil(walletBalanceValue);
                    int minAmt = Preferences.getInt(mContext,Preferences.KEY_PAYOUT_MIN_AMT);
                    int thresoldAmt = wallletBalanceInt - minAmt ;
                    if (value > thresoldAmt) {
                        rr_next.setClickable(false);
                        rr_next.setEnabled(false);
                        rr_next.setBackgroundResource(R.drawable.btn_light_blue_pressed);
                        tvErrorEnterAmount.setVisibility(View.VISIBLE);
                        tvErrorEnterAmount.setText(Preferences.get(mContext,Preferences.KEY_PAYOUT_ERROR_LOW_WALLET));
                    }else{
                        rr_next.setClickable(true);
                        rr_next.setEnabled(true);
                        rr_next.setBackgroundResource(R.drawable.btn_blue_pressed);
                        tvErrorEnterAmount.setVisibility(View.INVISIBLE);
                    }
                }else{
                    rr_next.setClickable(false);
                    rr_next.setEnabled(false);
                    rr_next.setBackgroundResource(R.drawable.btn_light_blue_pressed);
                }
            }
            @Override
            public void afterTextChanged(Editable s) {
                String string = s.toString();
            }
        });



        rr_next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                    if(paymentWithdrawMethod.equals("")){
                        viewStc.setBackgroundColor(mContext.getResources().getColor(R.color.red));
                        viewAccount.setBackgroundColor(mContext.getResources().getColor(R.color.red));
                    }else{
                        viewStc.setBackgroundColor(mContext.getResources().getColor(R.color.grey_light));
                        viewAccount.setBackgroundColor(mContext.getResources().getColor(R.color.grey_light));
                        if(et_AmountAdd.getText().toString().equals("")||et_AmountAdd.getText().toString().equals("0")){
                            tvErrorEnterAmount.setVisibility(View.VISIBLE);
                            et_AmountAdd.requestFocus();
                            Utils.showKeyboard(RequestPayoutActivity.this, et_AmountAdd);
                            scrollviewPay.smoothScrollTo(et_AmountAdd.getScrollX(),et_AmountAdd.getScrollY());
                        }
                        else{
                            hideKeyboardFrom(view);
                            String amount = et_AmountAdd.getText().toString();
                           if(paymentWithdrawMethod.equals("STCPAY")){
                               BottomSheetSTCPayDialog bottomSheetSTCPayDialog = new BottomSheetSTCPayDialog(RequestPayoutActivity.this,mContext, amount);
                               bottomSheetSTCPayDialog.setCancelable(false);
                               bottomSheetSTCPayDialog.show(getSupportFragmentManager(), "ModalBottomSheet");
                           }else{
                               BottomSheetAccountDialog bottomSheetAccountDialog = new BottomSheetAccountDialog(RequestPayoutActivity.this,mContext, amount);
                               bottomSheetAccountDialog.setCancelable(false);
                               bottomSheetAccountDialog.show(getSupportFragmentManager(), "ModalBottomSheet");
                           }
                        }
                    }

                // openScheduleDialog();
            }
        });

    }
    private void callApiGetTransactionID(String amt,String mob) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                pdLoading.setVisibility(View.VISIBLE);
                ttx_nextButton.setText("");
                rr_next.setEnabled(false);
                rr_next.setClickable(false);
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

                HashMap<String, String> params = new HashMap<>();
                params.put("client_id", "EEBUOvQq7RRJBxJm");
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
                params.put("amount", amt + "");
                params.put("paymentFor",  "Testing");
                params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE) + "");
                params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE) + "");
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");

                new HomeUtil().putDefaultParams(params);
                Log.i("PayTab-Prams", "" + new JSONObject(params));

                Call<JsonObject> resultCall = apiInterface.getTransactionID(params);
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try {
                            JSONObject jObj = new JSONObject(response.body().toString());
                            if(jObj.getInt("flag") == 200){
                                //dialogOffer.dismiss();
                                JSONObject mJSonObj = jObj.getJSONObject("data");

                                if (mJSonObj.has("tnx_id")){
                                    int   tnx_id = mJSonObj.getInt("tnx_id");
                                   /* Intent in = new Intent(RequestPayoutActivity.this, PayActivity.class);
                                    in.putExtra("tnx_id",tnx_id);
                                    in.putExtra("amount",amt);
                                    in.putExtra("mobile",mob);
                                    startActivity(in);
                                    finish();*/
                                }
                            }

                            else if(jObj.getInt("flag")== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    jObj.getInt("flag")==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
                                pdLoading.setVisibility(View.GONE);
                                ttx_nextButton.setText(getString(R.string.pay));
                                rr_next.setEnabled(true);
                                rr_next.setClickable(true);
                                com.inride.client.Utils.Utils.logoutUser(mContext, RequestPayoutActivity.this);
                            }
                            else if(jObj.getInt("flag")== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
                                pdLoading.setVisibility(View.GONE);
                                ttx_nextButton.setText(getString(R.string.pay));
                                rr_next.setEnabled(true);
                                rr_next.setClickable(true);
                                if (!isDialodShow()){
                                    somethingWentWrongDialog();
                                }
                            }
                        } catch (Exception e) {
                            pdLoading.setVisibility(View.GONE);
                            ttx_nextButton.setText(getString(R.string.pay));
                            rr_next.setEnabled(true);
                            rr_next.setClickable(true);

                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        t.printStackTrace();
                        pdLoading.setVisibility(View.GONE);
                        ttx_nextButton.setText(getString(R.string.pay));
                        rr_next.setEnabled(true);
                        rr_next.setClickable(true);
                    }
                });
            } catch (Exception e) {
                pdLoading.setVisibility(View.GONE);
                ttx_nextButton.setText(getString(R.string.pay));
                rr_next.setEnabled(true);
                rr_next.setClickable(true);
                e.printStackTrace();
            }
        }
    }

    public  void hideKeyboardFrom(View view) {
        InputMethodManager imm = (InputMethodManager) mContext.getSystemService(Activity.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

   /* public void openScheduleDialog() {
        addCardsBottomSheet = new BottomSheetDialog(this,R.style.Theme_Dialog_new);
        addCardsBottomSheet.setContentView(R.layout.add_card_dialog_layout);
        addCardsBottomSheet.setCancelable(false);

        recyclerViewSAveCards = addCardsBottomSheet.findViewById(R.id.cardRecycler);
        RelativeLayout rr_card    = addCardsBottomSheet.findViewById(R.id.rr_card);
        ImageView imgCross    = addCardsBottomSheet.findViewById(R.id.imgCross);
        TextView buttonConfirmRequest    = addCardsBottomSheet.findViewById(R.id.buttonConfirmRequest);
        ShowAddCards();
        imgCross.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addCardsBottomSheet.dismiss();
            }
        }); rr_card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addCardsBottomSheet.dismiss();
                Intent in = new Intent(AddFundActivity.this,AddCardsActivity.class);
                startActivity(in);
            }
        }); buttonConfirmRequest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addCardsBottomSheet.dismiss();
            }
        });

        addCardsBottomSheet.show();
    }*/

    /*private void ShowAddCards(){
        testCards.clear();
        testCards.add(new TestCardSaveModel("4200000000000000","VISA","1"));
        testCards.add(new TestCardSaveModel("5200000000000000","MASTER","0"));
        testCards.add(new TestCardSaveModel("4560000000000000","MADA","0"));

        SaveCardListAdapter adapter = new SaveCardListAdapter(testCards,AddFundActivity.this);
        recyclerViewSAveCards.setHasFixedSize(true);
        recyclerViewSAveCards.setLayoutManager(new LinearLayoutManager(AddFundActivity.this));
        recyclerViewSAveCards.setAdapter(adapter);
    }*/
    @Override
    public void onInternetStateChange(Boolean status) {
        if (status){

        }
        else {

        }
    }
}