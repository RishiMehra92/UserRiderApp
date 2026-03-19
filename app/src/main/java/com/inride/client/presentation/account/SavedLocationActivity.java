package com.inride.client.presentation.account;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.facebook.shimmer.Shimmer;
import com.facebook.shimmer.ShimmerFrameLayout;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

import com.google.gson.Gson;
import com.inride.client.core.util.HomeUtil;
import com.inride.client.domain.models.fetchaddress.FetchAddress;
import com.inride.client.domain.models.fetchaddress.SavedAddress;
import com.inride.client.R;
import com.inride.client.core.util.MyApplication;
import com.inride.client.core.base.BaseActivity;
import com.inride.client.presentation.activity.SessionExpiredActivity;
import com.inride.client.presentation.adapters.ComposeAdapterHelper;
import com.inride.client.core.common.Preferences;
import com.inride.client.core.receiver.MyReceiver;
import com.inride.client.core.network.retrofit.ApiClient;
import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.core.network.retrofit.ApiResponseFlags;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SavedLocationActivity extends BaseActivity {
    RelativeLayout rr_backView;
    Context mContext= this;
    RecyclerView recyclerSavedPlace;
    TextView tvToolbarTitle;
    ShimmerFrameLayout shimmer_view_container;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location_list);
        mReciever = new MyReceiver(this);
        broadcastIntent();
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        shimmer_view_container =   findViewById(R.id.shimmer_view_container);

        shimmer_view_container.setShimmer(new Shimmer.AlphaHighlightBuilder().setDuration(2000L).build());


        tvToolbarTitle.setText(mContext.getString(R.string.add_location));
        init();
        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });



    }
    private void init(){
        recyclerSavedPlace =   findViewById(R.id.recyclerSavedPlace);
        recyclerSavedPlace.setLayoutManager(new LinearLayoutManager(this));
        rr_backView = (RelativeLayout) findViewById(R.id.rr_backView);

    }

    public void callFetchAddress( ) {

        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                HashMap<String, String> params = new HashMap<>();
                if(!Preferences.get(mContext,Preferences.KEY_LATITUDE).equals("")){
                    String   currentLatitude =  Preferences.get(mContext,Preferences.KEY_LATITUDE) ;
                    String   currentLongitude=  Preferences.get(mContext,Preferences.KEY_LONGITUDE) ;
                    params.put("latitude", currentLatitude);
                    params.put("longitude", currentLongitude);
                }


                params.put("client_id", "EEBUOvQq7RRJBxJm");
                params.put("access_token", Preferences.get(mContext,Preferences.ACCESS_TOKEN));

                new HomeUtil().putDefaultParams(params);
                Log.i("FindADriver-Prams", "" + new JSONObject(params));

                Call<FetchAddress> resultCall = apiInterface.fetchUserAddressNew(params);
                resultCall.enqueue(new Callback<FetchAddress>() {
                    @Override
                    public void onResponse(Call<FetchAddress> call, Response<FetchAddress> response) {
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                shimmer_view_container.stopShimmer();
                                shimmer_view_container.setVisibility(View.GONE);
                            }
                        },1000);
                        Gson gson = new Gson();
                        String successResponse = gson.toJson(response.body());
                        try{
                            if(response.body().getFlag() == 200){

                                new Handler().postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        if(response.body().getData().getSavedAddress().size()>0){
                                            recyclerSavedPlace.setVisibility(View.VISIBLE);
                                            ComposeAdapterHelper.setupSavedLocationListAdapter(recyclerSavedPlace, mContext, (ArrayList<SavedAddress>) response.body().getData().getSavedAddress(), new Runnable() {
                                                @Override
                                                public void run() {
                                                    callFetchAddress();
                                                }
                                            });

                                        }else{
                                            recyclerSavedPlace.setVisibility(View.GONE);
                                        }
                                    }
                                },1000);


                            }else if(response.body().getFlag()==101 || response.body().getFlag()==401){
                                logoutUser();
                            }
                            else if(response.body().getFlag()== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                                somethingWentWrongDialog();
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                    @Override
                    public void onFailure(Call<FetchAddress> call, Throwable t) {
                        shimmer_view_container.stopShimmer();
                        shimmer_view_container.setVisibility(View.GONE);
                        t.printStackTrace();
                        somethingWentWrongDialog();
                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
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



    @Override
    protected void onResume() {
        super.onResume();
        callFetchAddress();
    }

}