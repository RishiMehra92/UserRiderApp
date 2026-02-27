package com.inride;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.os.StrictMode;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;
import com.inride.client.Models.TicketResponse;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.Wallet.Transaction.Tmodel.RequestTransactionHistoryModel;
import com.inride.client.activity.BaseActivity;
import com.inride.client.activity.SessionExpiredActivity;
import com.inride.client.adapters.TicketListAdapter;
import com.inride.client.common.Preferences;
import com.inride.client.receiver.MyReceiver;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TicketListActivity extends BaseActivity {


    RecyclerView rvTickets;
    TextView noTicketFound;
    RelativeLayout rr_backView;
    LottieAnimationView pd_loading;
    ApiInterface apiInterface;
    TicketListAdapter ticketListAdapter;
    TextView tvToolbarTitle;
    Context mContext = this;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket_list);
        mReciever = new MyReceiver(this);
        broadcastIntent();
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        StrictMode.setThreadPolicy(policy);
        pd_loading = findViewById(R.id.pdLoading);
        rr_backView = findViewById(R.id.rr_backView);
        noTicketFound = findViewById(R.id.noTicketFound);
        rvTickets = findViewById(R.id.rvTickets);
        rvTickets.setLayoutManager(new LinearLayoutManager(this));
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.support_inbox));
        // apiFunction();

        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });


        apiFunction();

    }




    public void apiFunction(){
        pd_loading.setVisibility(View.VISIBLE);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        String access_token =    Preferences.get(mContext, Preferences.ACCESS_TOKEN);
        RequestTransactionHistoryModel requestTransactionHistoryModel = new RequestTransactionHistoryModel();
        requestTransactionHistoryModel.setAccessToken(access_token);
        requestTransactionHistoryModel.setAppVersion(String.valueOf(MyApplication.getInstance().appVersion()));
        requestTransactionHistoryModel.setClientId("EEBUOvQq7RRJBxJm");
        requestTransactionHistoryModel.setOperatorToken("249469694e7e17f335cf23e203dd64ba");
        requestTransactionHistoryModel.setLoginType("0");
        requestTransactionHistoryModel.setDeviceType("1");
        requestTransactionHistoryModel.setPage(1);
        requestTransactionHistoryModel.setLocale(Preferences.get(mContext, Preferences.KEY_LANGUAGE));
        requestTransactionHistoryModel.setParPageLimit(10);
        requestTransactionHistoryModel.setLatitude(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE)));
        requestTransactionHistoryModel.setLongitude(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE)));


        Call<TicketResponse> call=apiInterface.getTicket(requestTransactionHistoryModel);
        call.enqueue(new Callback<TicketResponse>() {
            @Override
            public void onResponse(Call<TicketResponse> call, Response<TicketResponse> response) {
                if (response.isSuccessful()){
                    if(response.body().getFlag()==200){
                        pd_loading.setVisibility(View.GONE);
                        Log.d("ticketResponse",response.body().getData().toString());
                        ticketListAdapter = new TicketListAdapter(response.body().getData(), TicketListActivity.this);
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
                    Toast.makeText(TicketListActivity.this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TicketResponse> call, Throwable t) {
                pd_loading.setVisibility(View.GONE);
                Log.d("On Failure",t.getMessage());
                somethingWentWrongDialog();
            }
        });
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

                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        apiFunction();
    }
}