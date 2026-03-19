package com.inride.client.presentation.ticket;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.StrictMode;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.airbnb.lottie.LottieAnimationView;

import java.util.ArrayList;
import java.util.HashMap;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.inride.client.R;
import com.inride.client.core.util.HomeUtil;
import com.inride.client.domain.models.rideHistory.Datum;
import com.inride.client.domain.models.rideHistory.RideHistoryModel;
import com.inride.client.presentation.activity.SendEmailActivity;
import com.inride.client.presentation.ridehistory.RideDetail.RideDetailActivity;
 import com.inride.client.presentation.ridehistory.RideTransactionsAdapter;
import com.inride.client.core.util.MyApplication;
import com.inride.client.presentation.wallet.Transaction.Tmodel.RequestTransactionHistoryModel;
import com.inride.client.core.base.BaseActivity;
import com.inride.client.presentation.activity.SessionExpiredActivity;
import com.inride.client.presentation.adapters.TicketListAdapter;
import com.inride.client.core.common.Preferences;
import com.inride.client.core.util.Utils;
import com.inride.client.presentation.ridehistory.RideTransactionsActivityNew;
import com.inride.client.core.receiver.MyReceiver;
import com.inride.client.core.network.retrofit.ApiClient;
import com.inride.client.core.network.retrofit.ApiInterface;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TicketActivity extends BaseActivity {


    RecyclerView rvTickets;
    TextView noTicketFound;
    RelativeLayout rr_backView,relative;
    LottieAnimationView pd_loading;
    ApiInterface apiInterface;
    TicketListAdapter ticketListAdapter;
    HashMap hashMap = new HashMap();
    TextView tvToolbarTitle;
    Context mContext = this;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    ArrayList<com.inride.client.domain.models.rideHistory.Datum> rideHistoryList = new ArrayList<>();
    private RideTransactionsAdapter rideTransactionsAdapter;
    RecyclerView recyclerViewRideTransactions;
    LinearLayoutManager mLayoutManager;
    int totalRides = 0;
    TextView text_selectOlderRide;
    ShimmerFrameLayout shimmer_view_container;
    LinearLayout ll_contactUs;
    LinearLayout ll_email_us;
    LinearLayout ll_chatwitus;
    TextView textViewDetailsValue;
    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket);
        mReciever = new MyReceiver(this);
        broadcastIntent();
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        StrictMode.setThreadPolicy(policy);
        pd_loading = findViewById(R.id.pd_loading);
        rr_backView = findViewById(R.id.rr_backView);
        relative = findViewById(R.id.relative);
        noTicketFound = findViewById(R.id.noTicketFound);
        ll_contactUs = findViewById(R.id.ll_contactUs);
        ll_chatwitus = findViewById(R.id.ll_chatwitus);
        ll_email_us = findViewById(R.id.ll_email_us);
        rvTickets = findViewById(R.id.rvTickets);
        rvTickets.setLayoutManager(new LinearLayoutManager(this));
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        recyclerViewRideTransactions =   findViewById(R.id.recyclerViewRideTransactions);
        shimmer_view_container =   findViewById(R.id.shimmer_view_container);
        text_selectOlderRide =   findViewById(R.id.text_selectOlderRide);
        textViewDetailsValue =   findViewById(R.id.textViewDetailsValue);

        if(!Preferences.get(mContext,Preferences.LAST_MESSAGE).equalsIgnoreCase("")){
            textViewDetailsValue.setText(mContext.getString(R.string.txt_new_message));
        }

        tvToolbarTitle.setText(mContext.getString(R.string.issue_box));
        // apiFunction();

        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        text_selectOlderRide.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mContext.startActivity(new Intent(mContext, RideTransactionsActivityNew.class));

            }
        });

        ll_contactUs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String supportNumber =  Preferences.get(mContext, Preferences.CusetomerSupportNumber);
                if (!supportNumber.equals("")){
                    Utils.openCallIntent((TicketActivity)mContext,supportNumber);
                }
            }
        });
        ll_chatwitus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String supportChat =  Preferences.get(mContext, Preferences.Support_Chat);
                if (!supportChat.equals("")){
                    String url = "https://api.whatsapp.com/send?phone="+supportChat;
                    Intent i = new Intent(Intent.ACTION_VIEW);
                    i.setData(Uri.parse(url));
                    startActivity(i);
                }
            }
        });ll_email_us.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String supportEmail =  Preferences.get(mContext, Preferences.Support_Email);
                if (!supportEmail.equals("")){
                    startActivity(new Intent(mContext, SendEmailActivity.class));
                }
            }
        });

        relative.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mContext.startActivity(new Intent(mContext, TicketListActivityNew.class));
            }
        });


        rideHistoryList = new ArrayList<>();
        totalRides = 0;
        mLayoutManager = new LinearLayoutManager(mContext);
        recyclerViewRideTransactions.setLayoutManager(mLayoutManager);
        rideTransactionsAdapter = new RideTransactionsAdapter(rideHistoryList, this,
                new RideTransactionsAdapter.Callback() {
                    @Override
                    public void onClick(int position, com.inride.client.domain.models.rideHistory.Datum__1 rideInfo) {
                        try {
                            Intent in = new Intent(mContext, RideDetailActivity.class);
                            in.putExtra("E_id",rideInfo.getEngagementId());
                            in.putExtra("status",""+rideInfo.getStatus());
                            startActivity(in);

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onShowMoreClick() {
                    }
                }, totalRides,0);
        recyclerViewRideTransactions.setAdapter(rideTransactionsAdapter);
        getRecentRidesAPI(this, true);

    }


    private void getRecentRidesAPI(final Activity activity, final boolean refresh) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                String access_token =    Preferences.get(mContext, Preferences.ACCESS_TOKEN);
                HashMap<String,String> params = new HashMap<>();

                RequestTransactionHistoryModel requestTransactionHistoryModel = new RequestTransactionHistoryModel();
                requestTransactionHistoryModel.setAccessToken(access_token);
                requestTransactionHistoryModel.setAppVersion(String.valueOf(MyApplication.getInstance().appVersion()));
                requestTransactionHistoryModel.setClientId("EEBUOvQq7RRJBxJm");
                requestTransactionHistoryModel.setOperatorToken("249469694e7e17f335cf23e203dd64ba");
                requestTransactionHistoryModel.setLoginType("1");
                requestTransactionHistoryModel.setDeviceType("1");
                requestTransactionHistoryModel.setPage(1);
                requestTransactionHistoryModel.setLocale(Preferences.get(activity, Preferences.KEY_LANGUAGE));
                requestTransactionHistoryModel.setParPageLimit(3);
                requestTransactionHistoryModel.setLatitude(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE)));
                requestTransactionHistoryModel.setLongitude(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE)));

                new HomeUtil().putDefaultParams(params);
                Call<RideHistoryModel> resultCall = apiInterface.getRecentRides(requestTransactionHistoryModel);
                resultCall.enqueue(new Callback<RideHistoryModel>() {
                    @Override
                    public void onResponse(Call<RideHistoryModel> call, Response<RideHistoryModel> upcomingRideResponse) {

                        if(upcomingRideResponse.code()==401){
                            logoutUser();
                        } else if(upcomingRideResponse.code()==101){
                            logoutUser();
                        }else{
                            if (upcomingRideResponse.body().getData().size()>0){
                                shimmer_view_container.setVisibility(View.GONE);
                                recyclerViewRideTransactions.setVisibility(View.VISIBLE);
                                rideHistoryList = (ArrayList<Datum>) upcomingRideResponse.body().getData();
                                totalRides = upcomingRideResponse.body().getData().size();
                                rideTransactionsAdapter.notifyList(totalRides,rideHistoryList);
                                // updateListData();


                            }
                            else{
                            }
                        }
                    }
                    @Override
                    public void onFailure(Call<RideHistoryModel> call, Throwable t) {
                        Toast.makeText(mContext,  getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

   /* public void apiFunction(){
        pd_loading.setVisibility(View.VISIBLE);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        final TicketModelClass ticketModelClass=new TicketModelClass("0",Preferences.get(this,Preferences.ACCESS_TOKEN),
                "249469694e7e17f335cf23e203dd64ba");
        Call<TicketResponse> call=apiInterface.getTicket(ticketModelClass);
        call.enqueue(new Callback<TicketResponse>() {
            @Override
            public void onResponse(Call<TicketResponse> call, Response<TicketResponse> response) {
                if (response.isSuccessful()){
                    if(response.body().getFlag()==200){
                        pd_loading.setVisibility(View.GONE);
                        Log.d("ticketResponse",response.body().getData().toString());
                        ticketListAdapter = new TicketListAdapter(response.body().getData(), TicketActivity.this);
                        rvTickets.setAdapter(ticketListAdapter);
                    }else if(response.body().getFlag() == 401){
                        logoutUser();
                    }else if(response.body().getFlag() == 101){
                        logoutUser();
                    }else if(response.body().getFlag() == 408){
                     somethingWentWrongDialog();
                    }
                }else  if (response.code() == 401){
                    logoutUser();
                }else  if (response.code() == 101){
                    logoutUser();
                }else  if (response.code() == 408){
                    somethingWentWrongDialog();
                }
                else {
                    Toast.makeText(TicketActivity.this, "Something Went Wrong", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TicketResponse> call, Throwable t) {
                pd_loading.setVisibility(View.GONE);
                Log.d("On Failure",t.getMessage());
                somethingWentWrongDialog();
            }
        });
    }*/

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
                    /*AlertDialog.Builder builder = new AlertDialog.Builder(mContext,AlertDialog.THEME_DEVICE_DEFAULT_LIGHT);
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