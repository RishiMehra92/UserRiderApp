package com.inride.android;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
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

import com.airbnb.lottie.LottieAnimationView;

import java.util.HashMap;

import com.inride.android.Models.TicketModelClass;
import com.inride.android.Models.TicketResponse;
import com.inride.android.activity.BaseActivity;
import com.inride.android.activity.SessionExpiredActivity;
import com.inride.android.activity.SplashScreenActivity;
import com.inride.android.adapters.TicketListAdapter;
import com.inride.android.common.Preferences;
import com.inride.android.receiver.MyReceiver;
import com.inride.android.retrofit.ApiClient;
import com.inride.android.retrofit.ApiInterface;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TicketActivity extends BaseActivity {


    RecyclerView rvTickets;
    TextView noTicketFound;
    RelativeLayout rr_backView;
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


    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket);
        mReciever = new MyReceiver(this);
        broadcastIntent();
        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();

        StrictMode.setThreadPolicy(policy);
        pd_loading = findViewById(R.id.pd_loading);
        rr_backView = findViewById(R.id.rr_backView);
        noTicketFound = findViewById(R.id.noTicketFound);
        rvTickets = findViewById(R.id.rvTickets);
        rvTickets.setLayoutManager(new LinearLayoutManager(this));
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);

        tvToolbarTitle.setText(mContext.getString(R.string.issue_box));
       // apiFunction();

        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });


    }

    public void apiFunction(){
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
                    }
                }else  if (response.code() == 401){
                    logoutUser();
                }
                else {
                    Toast.makeText(TicketActivity.this, "Something Went Wrong", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TicketResponse> call, Throwable t) {
                pd_loading.setVisibility(View.GONE);
                Log.d("On Failure",t.getMessage());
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