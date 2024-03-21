package com.inride.client.Wallet.Fund;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.Wallet.AddCardModel;
import com.inride.client.Wallet.AmountModel.AmountListModel;
import com.inride.client.Wallet.AmountModel.AmountListWallet;
import com.inride.client.Wallet.WebViewAddCArdActivity;
import com.inride.client.activity.BaseActivity;
import com.inride.client.common.Preferences;
import com.inride.client.receiver.MyReceiver;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.retrofit.ApiResponseFlags;
import com.inride.client.retrofit.Constants;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddFundsActivity extends BaseActivity {

    RelativeLayout rr_backView;
    LinearLayout llAdd_fundNext,llAdd_STCNext;
    TextView txtWalletBalance,txtCurrency;
    AmountListModel amountValueList ;
    String amountOne= "";
    String amountTwo= "";
    String amountThree= "";
    String amountFour= "";
    String currency= "";
    Context mContext = this;
    EditText et_AmountAdd;
    RecyclerView recyclerViewImage;
    int amount = 0;
    List<AmountListWallet> amountListWalletList = new ArrayList<>();
    ImageCardListAdapter adapter;
    TextView tvNext;
    int minRecharge = 0;

    private ApiInterface apiInterface;
    ProgressBar pdLoading;
    TextView tvToolbarTitle;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_funds);
        mReciever = new MyReceiver(this);
        broadcastIntent();
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.addbalance));
        rr_backView = findViewById(R.id.rr_backView);
        et_AmountAdd = findViewById(R.id.et_AmountAdd);
        llAdd_STCNext = findViewById(R.id.llAdd_STCNext);
        llAdd_fundNext = findViewById(R.id.llAdd_fundNext);
        txtCurrency = findViewById(R.id.txt_currency);
        tvNext = findViewById(R.id.tvNext);
        pdLoading = (ProgressBar) findViewById(R.id.pdLoading);
        recyclerViewImage = findViewById(R.id.recyclerViewImage);
        recyclerViewImage.setHasFixedSize(true);
        recyclerViewImage.setLayoutManager(new LinearLayoutManager(AddFundsActivity.this));
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        minRecharge =   Preferences.getInt(mContext, Preferences.MIN_RECHARGE);



        rr_backView.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                performBackPressed();
            }
        });

        txtCurrency.setText(Preferences.get(mContext,Preferences.CURRENCY));

        llAdd_fundNext.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                if (amount>0){
                    addCards(amount,"PAYUSING_CARD");
                }else{
                    Toast.makeText(mContext, "Please select amount", Toast.LENGTH_SHORT).show();
                }
            }
        });

        llAdd_STCNext.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                if (amount>0){
                    addCards(amount,"STC_PAY");
                }else{
                    Toast.makeText(mContext, "Please select amount", Toast.LENGTH_SHORT).show();
                }
            }
        });

        et_AmountAdd.addTextChangedListener(new TextWatcher() {

            @Override
            public void afterTextChanged(Editable s) {
            }


            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                if(s.length() != 0){

                    llAdd_fundNext.setBackgroundResource(R.drawable.capsule_white_next_green_select);
                    llAdd_fundNext.setEnabled(true);
                    llAdd_fundNext.setClickable(true);

                    llAdd_STCNext.setBackgroundResource(R.drawable.capsule_white_next_green_select);
                    llAdd_STCNext.setEnabled(true);
                    llAdd_STCNext.setClickable(true);

                    amount = Integer.parseInt(s.toString());

                    if(amountListWalletList != null && amountListWalletList.size()>0){
                        for (int i=0;i<amountListWalletList.size();i++){
                            amountListWalletList.get(i).setSelected(false);
                        }
                        if(adapter != null){
                            adapter.notifyDataSetChanged();
                        }
                    }

                    tvNext.setText(mContext.getString(R.string.add)+" "+amount);
                }else{
                    boolean isNextVisible = false;
                    if(amountListWalletList != null && amountListWalletList.size()>0){
                        for (int i=0;i<amountListWalletList.size();i++){
                            if(amountListWalletList.get(i).isSelected()){
                                isNextVisible = true;
                                break;
                            }
                        }
                    }

                    if(!isNextVisible){
                        llAdd_fundNext.setBackgroundResource(R.drawable.capsule_white_next_green);
                        llAdd_fundNext.setEnabled(false);
                        llAdd_fundNext.setClickable(false);

                        llAdd_STCNext.setBackgroundResource(R.drawable.capsule_white_next_green);
                        llAdd_STCNext.setEnabled(false);
                        llAdd_STCNext.setClickable(false);
                        amount = 0;
                        tvNext.setText(mContext.getString(R.string.add));
                    }
                }
            }
        });

        getAmountList();
    }


    public void performBackPressed() {
        finish();
        overridePendingTransition(R.anim.left_in, R.anim.left_out);
    }

    public void checkNextButton(int amt) {
        llAdd_fundNext.setBackgroundResource(R.drawable.capsule_white_next_green_select);
        llAdd_fundNext.setEnabled(true);
        llAdd_fundNext.setClickable(true);

        llAdd_STCNext.setBackgroundResource(R.drawable.capsule_white_next_green_select);
        llAdd_STCNext.setEnabled(true);
        llAdd_STCNext.setClickable(true);

        et_AmountAdd.setText("");
        hideKeyboard(mContext);
        amount = amt;
        tvNext.setText(mContext.getString(R.string.add)+" "+amt);
    }

    public void hideKeyboard(Context ctx) {
        InputMethodManager inputManager = (InputMethodManager) ctx
                .getSystemService(Context.INPUT_METHOD_SERVICE);

        // check if no view has focus:
        View v = ((Activity) ctx).getCurrentFocus();
        if (v == null)
            return;

        inputManager.hideSoftInputFromWindow(v.getWindowToken(), 0);
    }


    @Override
    public void onBackPressed() {
        performBackPressed();
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    public void getAmountList(){
        if(MyApplication.getInstance().isOnline()) {
           // pdLoading.setVisibility(View.VISIBLE);

            String cityID =    Preferences.get(mContext, Constants.cityID);
            String access_token =    Preferences.get(mContext, Preferences.ACCESS_TOKEN);
            HashMap<String, String> params = new HashMap<>();
            params.put(Constants.KEY_ACCESS_TOKEN, access_token);
            params.put("city_id", cityID);
            params.put("login_type", "0");
            params.put("locale", Preferences.get(mContext, Preferences.KEY_LANGUAGE));


            Call<AmountListModel> resultCall = apiInterface.getAmountList(params);
            resultCall.enqueue(new Callback<AmountListModel>() {
                @Override
                public void onResponse(Call<AmountListModel> call, Response<AmountListModel> response) {
                    try {
                        pdLoading.setVisibility(View.GONE);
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
                                amountValueList = response.body();
                                amountOne= response.body().getAmountList().get(0).getAmount().toString();
                                amountTwo= response.body().getAmountList().get(1).getAmount().toString();
                                amountThree= response.body().getAmountList().get(2).getAmount().toString();
                                amountFour= response.body().getAmountList().get(3).getAmount().toString();
                                currency =response.body().getCurrency();
                                amountListWalletList = response.body().getAmountList();
                                adapter = new ImageCardListAdapter(response.body().getAmountList(),AddFundsActivity.this);
                                recyclerViewImage.setAdapter(adapter);

                            } else if(flag== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                                com.inride.client.Utils.Utils.logoutUser(mContext, AddFundsActivity.this);
                            }

                        }

                    } catch (Exception exception) {
                        exception.printStackTrace();
                        Toast.makeText(mContext,   getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                    }
                }

                @Override
                public void onFailure(Call<AmountListModel> call, Throwable t) {
                    pdLoading.setVisibility(View.GONE);
                    Toast.makeText(mContext,  getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                }
            });
        }


    }

    public void addCards(int amt,String payUsing){
        if(MyApplication.getInstance().isOnline()) {
            pdLoading.setVisibility(View.VISIBLE);

            String access_token =    Preferences.get(mContext, Preferences.ACCESS_TOKEN);
            CardItemForPay cardItem = new CardItemForPay();
            cardItem.setAccess_token(access_token);
            cardItem.setAmount(amt);
            cardItem.setBrand("NOMADA");
            cardItem.setCurrency(currency);
            cardItem.setLogin_type("0");
            cardItem.setTnxfor(payUsing);
            cardItem.setClient_id("EEBUOvQq7RRJBxJm");
            cardItem.setClient_secret("gJJi0mlw2iVU5Syu58ImglbNYm0tJKyB");

            Call<AddCardModel> resultCall = apiInterface.payCards(cardItem);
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
                            if (ApiResponseFlags.ACTION_FAILED.getOrdinal() == flag) {
                                String error = jObj.getString("error");
                                Toast.makeText(mContext, ""+error, Toast.LENGTH_SHORT).show();
                                //  updateMenuBar = true;
                            } else if (ApiResponseFlags.ACTION_COMPLETE.getOrdinal() == flag) {
                                Intent in = new Intent(AddFundsActivity.this,WebViewAddCArdActivity.class);
                                in.putExtra("URL",response.body().getHtmlLink());
                                if(payUsing.equals("STC_PAY")){
                                    in.putExtra("title",getString(R.string.pay_with_stc));
                                }else{
                                    in.putExtra("title",getString(R.string.pay_with_card));
                                }
                                startActivity(in);
                            }else if(flag== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                                com.inride.client.Utils.Utils.logoutUser(mContext, AddFundsActivity.this);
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

}

