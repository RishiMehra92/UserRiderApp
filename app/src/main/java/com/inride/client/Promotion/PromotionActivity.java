package com.inride.client.Promotion;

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

import com.airbnb.lottie.LottieAnimationView;

import org.json.JSONObject;

import java.util.HashMap;

import com.inride.client.Account.EnterPromocodeActivity;
import com.inride.client.HomeUtil;
import com.inride.client.Promotion.Pmodel.PromotionModel;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.activity.BaseActivity;
import com.inride.client.adapters.PromotionListAdapter;
import com.inride.client.common.Preferences;
import com.inride.client.presentation.promotion.PromotionDetailActivityNew;
import com.inride.client.receiver.MyReceiver;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.retrofit.ApiResponseFlags;
import com.inride.client.retrofit.Constants;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Created by ankit on 6/8/16.
 */
public class PromotionActivity extends BaseActivity {
    private RelativeLayout rr_backView;
    LinearLayout llGetFreeRide,llEnterPromoCode;
    RecyclerView recyclerPromotion;
    LottieAnimationView pdLoading;
    private ApiInterface apiInterface;
    LinearLayout llPromotionList,llNoPromotion;
    TextView tvToolbarTitle;
    Context mContext =this;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }

    @Override
    protected void onResume() {
        super.onResume();
        getCouponsAndPromotions();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_promotion);
        mReciever = new MyReceiver(this);
        broadcastIntent();
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.promotions));

        llNoPromotion =  findViewById(R.id.llNoPromotion);
        llPromotionList =  findViewById(R.id.llPromotionList);
        recyclerPromotion =  findViewById(R.id.recyclerPromotion);
        recyclerPromotion.setLayoutManager(new LinearLayoutManager(mContext,LinearLayoutManager.VERTICAL,false));
        rr_backView = (RelativeLayout) findViewById(R.id.rr_backView);
        llGetFreeRide = (LinearLayout) findViewById(R.id.llGetFreeRide);
        llEnterPromoCode = (LinearLayout) findViewById(R.id.llEnterPromoCode);
        pdLoading =   findViewById(R.id.pdLoading);
        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performBackPressed();
            }
        });

        llGetFreeRide.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(mContext, PromotionDetailActivityNew.class);
                i.putExtra("title",getString(R.string.referral_rewards));
                startActivity(i);
            }
        });
        llEnterPromoCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(mContext, EnterPromocodeActivity.class);
                startActivity(i);
            }
        });
        apiInterface = ApiClient.getClient().create(ApiInterface.class);

    }
    public void performBackPressed(){
        finish();
        overridePendingTransition(R.anim.left_in, R.anim.left_out);

    }

    private void getCouponsAndPromotions() {
        if (MyApplication.getInstance().isOnline()) {
            try {
                pdLoading.setVisibility(View.VISIBLE);
                String access_token =    Preferences.get(this, Preferences.ACCESS_TOKEN);
                String lat =  Preferences.get(this, Preferences.KEY_LATITUDE);
                String longt =   Preferences.get(this, Preferences.KEY_LONGITUDE);
                HashMap<String, String> params = new HashMap<>();
                params.put(Constants.KEY_ACCESS_TOKEN, access_token);
                params.put("latitude",lat);
                params.put("longitude",longt);

                new HomeUtil().putDefaultParams(params);
                Log.d("Params::::",new JSONObject(params)+"");

                Call<PromotionModel> resultCall = apiInterface.getCouponsAndPromotions(params);
                resultCall.enqueue(new Callback<PromotionModel>() {
                    @Override
                    public void onResponse(Call<PromotionModel> call, Response<PromotionModel> response) {
                        pdLoading.setVisibility(View.GONE);
                        if(response.body().getFlag() != null) {

                            if (response.body().getFlag() == 140) {
                                if (response.body().getPromotions() != null && response.body().getPromotions().size() > 0) {
                                    llNoPromotion.setVisibility(View.GONE);
                                    llPromotionList.setVisibility(View.VISIBLE);
                                    PromotionListAdapter promotionListAdapter = new PromotionListAdapter(response.body().getPromotions(), mContext);
                                    recyclerPromotion.setAdapter(promotionListAdapter);
                                } else {
                                    llPromotionList.setVisibility(View.GONE);
                                    llNoPromotion.setVisibility(View.VISIBLE);
                                }

                            } else if (response.body().getFlag() == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    response.body().getFlag() == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()) {

                                com.inride.client.Utils.Utils.logoutUser(mContext, PromotionActivity.this);

                            } else if (response.body().getFlag() == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {

                                somethingWentWrongDialog();
                            } else {
                                llPromotionList.setVisibility(View.GONE);
                                llNoPromotion.setVisibility(View.VISIBLE);
                                Toast.makeText(mContext, getString(R.string.no_data_available), Toast.LENGTH_SHORT).show();
                            }
                        }else{
                            llPromotionList.setVisibility(View.GONE);
                            llNoPromotion.setVisibility(View.VISIBLE);
                            Toast.makeText(mContext, getString(R.string.no_data_available), Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override
                    public void onFailure(Call<PromotionModel> call, Throwable t) {
                        pdLoading.setVisibility(View.GONE);
                        llNoPromotion.setVisibility(View.VISIBLE);
                        llPromotionList.setVisibility(View.GONE);
                        somethingWentWrongDialog();
                    }
                });
            }
            catch (Exception e) {
                llPromotionList.setVisibility(View.GONE);
                pdLoading.setVisibility(View.GONE);
                somethingWentWrongDialog();
            }
        }
    }





}
