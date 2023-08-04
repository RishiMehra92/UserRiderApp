package com.inride.android.Wallet;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.facebook.shimmer.Shimmer;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.gson.Gson;

import java.util.ArrayList;

import com.google.gson.JsonObject;
import com.inride.android.R;
import com.inride.android.RideHistory.Detail.ScheduleRideDetailsActivity;
import com.inride.android.Utils.MyApplication;
import com.inride.android.Wallet.Transaction.Tmodel.RequestTransactionHistoryModel;
import com.inride.android.Wallet.Transaction.Tmodel.TransactionModel;
import com.inride.android.Wallet.Transaction.WalletTransactionsAdapter;
import com.inride.android.activity.BaseActivity;
import com.inride.android.activity.SessionExpiredActivity;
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
    public int   page = 1;
    int totalRides = 0;
    ShimmerFrameLayout shimmer_view_container;

    ArrayList<com.inride.android.Wallet.Transaction.Tmodel.Datum> transactionModelList = new ArrayList<>();

    Context mContext = this;
    private ApiInterface apiInterface;
     TextView tvToolbarTitle;
    int pastVisiblesItems, visibleItemCount, totalItemCount;
    int pageSize = 10;
    private BroadcastReceiver mReciever = null;
    LinearLayoutManager mLayoutManager;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    private boolean loading = true;
    RelativeLayout rr_progress;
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
        rr_progress =  findViewById(R.id.rr_progress);
        shimmer_view_container = findViewById(R.id.shimmer_view_container);
        shimmer_view_container.setShimmer(new Shimmer.AlphaHighlightBuilder().setDuration(2000L).build());
        mLayoutManager = new LinearLayoutManager(this);
        recyclerViewWalletTransactions = (RecyclerView) findViewById(R.id.recyclerViewWalletTransactions);
        recyclerViewWalletTransactions.setLayoutManager(mLayoutManager);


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


        recyclerViewWalletTransactions.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                if (dy > 0) { //check for scroll down
                    visibleItemCount = mLayoutManager.getChildCount();
                    totalItemCount = mLayoutManager.getItemCount();
                    pastVisiblesItems = mLayoutManager.findFirstVisibleItemPosition();

                    if (loading) {
                        if ((visibleItemCount + pastVisiblesItems) >= totalItemCount) {
                            loading = false;
                            Log.v("...", "Last Item Wow !");
                            // Do pagination.. i.e. fetch new data
                         //  pageSize = pageSize+10;
                            page = page + 1;
                            rr_progress.setVisibility(View.VISIBLE);
                            getTransactionInfoAsync(WalletTransactionActivity.this,true);

                        }
                    }
                }
            }
        });



        walletTransactionsAdapter = new WalletTransactionsAdapter(mContext, transactionModelList,
                 new WalletTransactionsAdapter.Callback() {
            @Override
            public void onShowMoreClick() {
                page = page + 1;
                getTransactionInfoAsync(WalletTransactionActivity.this,false);
            }
        },totalRides);
        recyclerViewWalletTransactions.setAdapter(walletTransactionsAdapter);
        rr_progress.setVisibility(View.VISIBLE);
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
        if(page == 1 && transactionModelList.size() == 0){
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
            requestTransactionHistoryModel.setLoginType("0");
            requestTransactionHistoryModel.setDeviceType("1");
            requestTransactionHistoryModel.setPage(page);
            requestTransactionHistoryModel.setLocale(Preferences.get(activity, Preferences.KEY_LANGUAGE));
            requestTransactionHistoryModel.setParPageLimit(pageSize);
            requestTransactionHistoryModel.setLatitude(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE)));
            requestTransactionHistoryModel.setLongitude(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE)));
            Gson gson = new Gson();
            String successResponsse = gson.toJson(requestTransactionHistoryModel);


            Call<TransactionModel> resultCall = apiInterface.getTransactionHistory(requestTransactionHistoryModel);
            resultCall.enqueue(new Callback<TransactionModel>() {
                @Override
                public void onResponse(Call<TransactionModel> call, Response<TransactionModel> response) {
                    shimmer_view_container.stopShimmer();
                    shimmer_view_container.setVisibility(View.GONE);
                    Gson gson = new Gson();
                    String successResponse = gson.toJson(response.body());
                    rr_progress.setVisibility(View.GONE);
                     try{
                            if (ApiResponseFlags.SUCCESS_FLAG.getOrdinal() == response.body().getFlag()) {
                                try{


                                    if(response.code()==401){
                                        logoutUser();
                                        loading =false;
                                    }else{
                                        try{
                                            if ( response.body().getData().size()>0){
                                                loading =true;
                                                transactionModelList = (ArrayList<com.inride.android.Wallet.Transaction.Tmodel.Datum>) response.body().getData();
                                                totalRides = response.body().getData().size();
                                                walletTransactionsAdapter.notifyList(totalRides,transactionModelList);
                                                updateListData();
                                            }else{
                                                loading =false;
                                                updateListData();
                                            }


                                        }catch (Exception e){
                                            e.printStackTrace();
                                            updateListData();
                                        }
                                    }
                                }catch (Exception e){
                                    e.printStackTrace();
                                }
                            }

                            else if(response.body().getFlag()== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    response.body().getFlag()==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                                com.inride.android.Utils.Utils.logoutUser(mContext, WalletTransactionActivity.this);
                            }
                            else if(response.body().getFlag()== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                                somethingWentWrongDialog();
                            }

                        }catch (Exception e){
                            e.printStackTrace();
                        }
                }

                @Override
                public void onFailure(Call<TransactionModel> call, Throwable t) {
                    t.printStackTrace();
                    loading =false;
                    shimmer_view_container.stopShimmer();
                    shimmer_view_container.setVisibility(View.GONE);
                    somethingWentWrongDialog();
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
