package com.inride.client.Wallet.Transaction;

import android.Manifest;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.inride.client.HomeUtil;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.Utils.Utils;
import com.inride.client.Wallet.PayoutHistory.PayoutHistoryActivity;
import com.inride.client.Wallet.PayoutHistory.PayoutHistoryAdapter;
import com.inride.client.Wallet.TransactionModel.Tnx;
import com.inride.client.Wallet.TransactionModel.TranModel;
import com.inride.client.Wallet.payoutlist.PayloutListResponse;
import com.inride.client.activity.BaseActivity;
import com.inride.client.activity.Login.LoginMobileActivity;
import com.inride.client.adapters.DriverListAdapter;
import com.inride.client.common.Preferences;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.retrofit.ApiResponseFlags;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TransferHistoryActivity extends BaseActivity {

    RelativeLayout rr_backView;
    Context mContext = this;
    TextView tvToolbarTitle;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    private RecyclerView recyclerView;
    RelativeLayout relSearching;


    @Override
    protected void onResume() {
        super.onResume();
        //HomeActivity.checkForAccessTokenChange(this);
    }

    //tab select
    LinearLayout ll_recentRide,ll_scheduleRide;
    boolean isRecentRideClick ;
    TextView textViewRecentAddresses,textViewSavedPlaces;

    TransactionHistoryAdapter payoutHistoryAdapter;
    LinearLayout textViewNoItems;
    private ArrayList<Tnx> transactionInfoList =  new ArrayList<>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.transfer_history_layout);
        broadcastIntent();
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(R.string.transfer_history);
        rr_backView =  findViewById(R.id.rr_backView);
        relSearching =  findViewById(R.id.relSearching);
        textViewNoItems =  findViewById(R.id.textViewNoItems);

        ll_recentRide = (LinearLayout) findViewById(R.id.ll_recentRide);
        ll_scheduleRide = (LinearLayout) findViewById(R.id.ll_scheduleRide);
        textViewRecentAddresses =  findViewById(R.id.textViewRecentAddresses);
        textViewSavedPlaces =  findViewById(R.id.textViewSavedPlaces);

        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });


        recyclerView = findViewById(R.id.recycler_view_transferHistory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        // recyclerView.setAdapter(adapter);



        String type = "1";
        if (type.equals("2")){
            isRecentRideClick =false;
            ll_scheduleRide.setBackgroundResource(R.drawable.button_tab_bg);
            ll_recentRide.setBackground(null);
            textViewRecentAddresses.setTextColor(mContext.getColor(R.color.mylocationcolor));
            textViewSavedPlaces.setTextColor(mContext.getColor(R.color.pink_new));
        }
        else{
            ll_recentRide.setBackgroundResource(R.drawable.button_tab_bg);
            ll_scheduleRide.setBackground(null);
            textViewSavedPlaces.setTextColor(mContext.getColor(R.color.mylocationcolor));
            textViewRecentAddresses.setTextColor(mContext.getColor(R.color.pink_new));
            isRecentRideClick = true;
        }



        ll_recentRide.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isRecentRideClick){
                    isRecentRideClick = true;
                    ll_recentRide.setBackgroundResource(R.drawable.button_tab_bg);
                    ll_scheduleRide.setBackground(null);
                    textViewSavedPlaces.setTextColor(mContext.getColor(R.color.mylocationcolor));
                    textViewRecentAddresses.setTextColor(mContext.getColor(R.color.pink_new));

                    getTransferHistory("1");

                   /* if (CurrentIncentive.size()>0){
                        rvOldIncentive.setVisibility(View.GONE);
                        rvIncentive.setVisibility(View.VISIBLE);
                        noTicketFound.setVisibility(View.GONE);
                    } else {
                        noTicketFound.setVisibility(View.VISIBLE);
                        rvIncentive.setVisibility(View.GONE);
                        rvOldIncentive.setVisibility(View.GONE);
                    }*/


                }

            }
        });



        ll_scheduleRide.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isRecentRideClick){
                    isRecentRideClick =false;
                    ll_scheduleRide.setBackgroundResource(R.drawable.button_tab_bg);
                    ll_recentRide.setBackground(null);
                    textViewRecentAddresses.setTextColor(mContext.getColor(R.color.mylocationcolor));
                    textViewSavedPlaces.setTextColor(mContext.getColor(R.color.pink_new));



                    getTransferHistory("1");


                   /* if (OldIncentive.size()>0){
                        rvIncentive.setVisibility(View.GONE);
                        rvOldIncentive.setVisibility(View.VISIBLE);
                        PreviousIncentiveListAdapter OldIncAdapter = new PreviousIncentiveListAdapter(OldIncentive, CampaignActivity.this);
                        rvOldIncentive.setAdapter(OldIncAdapter);
                        rvOldIncentive.setNestedScrollingEnabled(false);
                        noTicketFound.setVisibility(View.GONE);
                    } else {
                        noTicketFound.setVisibility(View.VISIBLE);
                        rvOldIncentive.setVisibility(View.GONE);
                        rvIncentive.setVisibility(View.GONE);
                    }*/


                }

            }
        });



        getTransferHistory("1");


    }

    public void getTransferHistory(String type) {
        try {
            if (MyApplication.getInstance().isOnline()) {
                if (type.equals("1")){

                    relSearching.setVisibility(View.VISIBLE);
                }


                HashMap<String, String> params = new HashMap<String, String>();
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
                params.put("client_id", "EEBUOvQq7RRJBxJm");
                if (isRecentRideClick){
                    params.put("tnx_type", "2");
                }else{
                    params.put("tnx_type", "1");
                }


                params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE) + "");
                params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE) + "");
                new HomeUtil().putDefaultParams(params);
                Log.i("callDriverProfile-Prams", "" + new JSONObject(params));
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                Call<TranModel> resultCall = apiInterface.getTransactionlist(params);
                resultCall.enqueue(new Callback<TranModel>() {
                    @Override
                    public void onResponse(Call<TranModel> call, Response<TranModel> response) {
                        try {
                            relSearching.setVisibility(View.GONE);
                            if (200 == response.body().getFlag()) {
                                try{
                                    Gson gson = new Gson();
                                    String jsonString  = gson.toJson(response.body());
                                    Log.d("TransactionResponse",""+jsonString);

                                    if (response.body().getData()!=null){
                                        if (response.body().getData().getTnxList()!=null){
                                            transactionInfoList.clear();
                                            for (int i = 0; i < response.body().getData().getTnxList().size(); i++) {
                                                if (isRecentRideClick){
                                                    if (response.body().getData().getTnxList().get(i).getTnxType()==2){
                                                        transactionInfoList.add(response.body().getData().getTnxList().get(i));
                                                        if (transactionInfoList.size()>0){
                                                            textViewNoItems.setVisibility(View.GONE);
                                                            recyclerView.setVisibility(View.VISIBLE);
                                                            payoutHistoryAdapter = new TransactionHistoryAdapter(mContext,transactionInfoList,isRecentRideClick);
                                                            recyclerView.setAdapter(payoutHistoryAdapter);
                                                        }else {
                                                            textViewNoItems.setVisibility(View.VISIBLE);
                                                            recyclerView.setVisibility(View.GONE);
                                                        }
                                                    }
                                                }else{
                                                    if (response.body().getData().getTnxList().get(i).getTnxType()==1){
                                                        transactionInfoList.add(response.body().getData().getTnxList().get(i));
                                                        if (transactionInfoList.size()>0){
                                                            textViewNoItems.setVisibility(View.GONE);
                                                            recyclerView.setVisibility(View.VISIBLE);
                                                            payoutHistoryAdapter = new TransactionHistoryAdapter(mContext,transactionInfoList,isRecentRideClick);
                                                            recyclerView.setAdapter(payoutHistoryAdapter);
                                                        }else {
                                                            textViewNoItems.setVisibility(View.VISIBLE);
                                                            recyclerView.setVisibility(View.GONE);
                                                        }
                                                    }

                                                }

                                            }


                                            if (transactionInfoList.size()>0){

                                            }else {
                                                textViewNoItems.setVisibility(View.VISIBLE);
                                                recyclerView.setVisibility(View.GONE);
                                            }



                                        }else {
                                            textViewNoItems.setVisibility(View.VISIBLE);
                                            recyclerView.setVisibility(View.GONE);
                                        }
                                    }else {
                                        textViewNoItems.setVisibility(View.VISIBLE);
                                        recyclerView.setVisibility(View.GONE);
                                    }
                                }catch (Exception e){
                                    e.printStackTrace();
                                    textViewNoItems.setVisibility(View.VISIBLE);
                                    recyclerView.setVisibility(View.GONE);
                                }
                            }
                            else if (ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() == response.body().getFlag() ||
                                    ApiResponseFlags.SESSION_EXPIRED101.getOrdinal() == response.body().getFlag()) {
                                Utils.logoutUser(mContext, TransferHistoryActivity.this);

                                textViewNoItems.setVisibility(View.VISIBLE);
                                recyclerView.setVisibility(View.GONE);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            textViewNoItems.setVisibility(View.VISIBLE);
                            recyclerView.setVisibility(View.GONE);
                        }
                    }
                    @Override
                    public void onFailure(Call<TranModel> call, Throwable t) {
                        t.printStackTrace();
                        relSearching.setVisibility(View.GONE);
                        textViewNoItems.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                        Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            relSearching.setVisibility(View.GONE);
        }
    }







    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

}
