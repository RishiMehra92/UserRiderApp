package com.inride.android.Wallet;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.facebook.shimmer.Shimmer;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.inride.android.R;
import com.inride.android.Utils.MyApplication;
import com.inride.android.Wallet.Transaction.Tmodel.Datum;
import com.inride.android.Wallet.Transaction.Tmodel.RequestTransactionHistoryModel;
import com.inride.android.Wallet.Transaction.Tmodel.TransactionModel;
import com.inride.android.Wallet.Transaction.WalletTransactionsAdapter;
import com.inride.android.activity.BaseActivity;
import com.inride.android.activity.SessionExpiredActivity;
import com.inride.android.activity.SplashScreenActivity;
import com.inride.android.common.Preferences;
import com.inride.android.receiver.MyReceiver;
import com.inride.android.retrofit.ApiClient;
import com.inride.android.retrofit.ApiInterface;
import com.inride.android.retrofit.ApiResponseFlags;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WalletTransactionActivity extends BaseActivity {

    RelativeLayout relative;
    RelativeLayout rr_backView;
    //Transactions List vars
    RecyclerView recyclerViewWalletTransactions;
    WalletTransactionsAdapter walletTransactionsAdapter;
    LinearLayout linearLayoutNoItems;
    public double jugnooBalance = 0;
    public int   pageSize = 1;
    int totalRides = 0;
    ShimmerFrameLayout shimmer_view_container;

    ArrayList<com.inride.android.Wallet.Transaction.Tmodel.Datum> transactionModelList = new ArrayList<>();

    Context mContext = this;
    private ApiInterface apiInterface;
     TextView tvToolbarTitle;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    @Override
    protected void onResume() {
        super.onResume();
        //HomeActivity.checkForAccessTokenChange(this);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.fragment_wallet_transactions);
        mReciever = new MyReceiver(this);
        broadcastIntent();
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.wallet_transactions));
        relative = (RelativeLayout)  findViewById(R.id.relative);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        rr_backView =  findViewById(R.id.rr_backView);
        shimmer_view_container = findViewById(R.id.shimmer_view_container);
        shimmer_view_container.setShimmer(new Shimmer.AlphaHighlightBuilder().setDuration(2000L).build());

        recyclerViewWalletTransactions = (RecyclerView) findViewById(R.id.recyclerViewWalletTransactions);
        recyclerViewWalletTransactions.setLayoutManager(new LinearLayoutManager(this));


        linearLayoutNoItems = (LinearLayout)  findViewById(R.id.linearLayoutNoItems);
        linearLayoutNoItems.setVisibility(View.GONE);

        rr_backView.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                finish();
            }
        });



        jugnooBalance = 0;

        if(transactionModelList == null){
            transactionModelList = new ArrayList<>();
        }
        transactionModelList.clear();
        totalRides = 0;

        walletTransactionsAdapter = new WalletTransactionsAdapter(mContext, transactionModelList,
                 new WalletTransactionsAdapter.Callback() {
            @Override
            public void onShowMoreClick() {
                pageSize = pageSize + 1;
                getTransactionInfoAsync(WalletTransactionActivity.this,false);
            }
        },totalRides);
        recyclerViewWalletTransactions.setAdapter(walletTransactionsAdapter);

        getTransactionInfoAsync(WalletTransactionActivity.this,true);
    }


    public void performBackPressed() {
        finish();
        overridePendingTransition(R.anim.left_in, R.anim.left_out);
    }

    @Override
    public void onBackPressed() {
        performBackPressed();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }


    public void updateListData() {
        if(pageSize == 1 && transactionModelList.size() == 0){
            linearLayoutNoItems.setVisibility(View.VISIBLE);
        } else{
            linearLayoutNoItems.setVisibility(View.GONE);
        }
     }

    public void getTransactionInfoAsync(final Activity activity,Boolean isRefresh) {
        if(MyApplication.getInstance().isOnline()) {

            String access_token =    Preferences.get(mContext, Preferences.ACCESS_TOKEN);
            RequestTransactionHistoryModel requestTransactionHistoryModel = new RequestTransactionHistoryModel();
            requestTransactionHistoryModel.setAccessToken(access_token);
            requestTransactionHistoryModel.setAppVersion(String.valueOf(MyApplication.getInstance().appVersion()));
            requestTransactionHistoryModel.setClientId("EEBUOvQq7RRJBxJm");
            requestTransactionHistoryModel.setOperatorToken("249469694e7e17f335cf23e203dd64ba");
            requestTransactionHistoryModel.setLoginType("1");
            requestTransactionHistoryModel.setDeviceType("1");
            requestTransactionHistoryModel.setPage(pageSize);
            requestTransactionHistoryModel.setParPageLimit(10);
            requestTransactionHistoryModel.setLatitude(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE)));
            requestTransactionHistoryModel.setLongitude(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE)));


            Call<TransactionModel> resultCall = apiInterface.getTransactionHistory(requestTransactionHistoryModel);
            resultCall.enqueue(new Callback<TransactionModel>() {
                @Override
                public void onResponse(Call<TransactionModel> call, Response<TransactionModel> response) {
                    shimmer_view_container.stopShimmer();
                    shimmer_view_container.setVisibility(View.GONE);
                        try{
                            if (ApiResponseFlags.SUCCESS_FLAG.getOrdinal() == response.body().getFlag()) {
                                try{
                                    if(response.code()==401){
                                        logoutUser();
                                    }else{
                                        try{
                                            transactionModelList = (ArrayList<com.inride.android.Wallet.Transaction.Tmodel.Datum>) response.body().getData();
                                            totalRides = response.body().getData().size();
                                            walletTransactionsAdapter.notifyList(totalRides,transactionModelList);
                                            updateListData();
                                        }catch (Exception e){
                                            e.printStackTrace();
                                            updateListData();
                                        }
                                    }
                                }catch (Exception e){
                                    e.printStackTrace();
                                }
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                }

                @Override
                public void onFailure(Call<TransactionModel> call, Throwable t) {
                    t.printStackTrace();
                    shimmer_view_container.stopShimmer();
                    shimmer_view_container.setVisibility(View.GONE);
                    Toast.makeText(mContext,  getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    public  void logoutUser() {
        try {
            Preferences.clearPreference(mContext);

            runOnUiThread(new Runnable() {

                @Override
                public void run() {
                    Intent intent = new Intent(mContext, SessionExpiredActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    mContext.startActivity(intent);
                    finish();
                    overridePendingTransition(
                            R.anim.left_in,
                            R.anim.left_out);

                  /*  AlertDialog.Builder builder = new AlertDialog.Builder(mContext,AlertDialog.THEME_DEVICE_DEFAULT_LIGHT);
                    builder.setMessage(mContext.getResources().getString(R.string.your_login_session_expired)).setTitle(mContext.getResources().getString(R.string.alert));
                    builder.setCancelable(false);
                    builder.setPositiveButton(getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            try {
                                dialog.dismiss();
                                Intent intent = new Intent(mContext, SplashScreenActivity.class);
                                intent.putExtra("no_anim", "yes");
                                mContext.startActivity(intent);
                                finish();
                                overridePendingTransition(
                                        R.anim.left_in,
                                        R.anim.left_out);
                            } catch (Exception e) {
                                Log.i("excption logout",
                                        e.toString());
                            }
                        }
                    });

                    AlertDialog alertDialog = builder.create();
                    alertDialog.show();*/
                }
            });

            //TODO commented branch.io
//            Branch.getInstance(cont).logout();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }





}
