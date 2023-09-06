package com.inride.android.Promotion;

import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.multidex.BuildConfig;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.inride.android.retrofit.ApiResponseFlags;
import com.squareup.picasso.Picasso;

import org.json.JSONObject;

import java.util.HashMap;

import com.inride.android.HomeUtil;
import com.inride.android.Promotion.Pmodel.PromotionModel;
import com.inride.android.R;
import com.inride.android.Utils.MyApplication;
import com.inride.android.activity.BaseActivity;
import com.inride.android.common.Preferences;
import com.inride.android.receiver.MyReceiver;
import com.inride.android.retrofit.ApiClient;
import com.inride.android.retrofit.ApiInterface;
import com.inride.android.retrofit.Constants;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class PromotionDetailActivity extends BaseActivity {
    TextView tvCouponCode,tvTitle,tvDescription;
    ImageView imgCoupon;
    RelativeLayout rr_backView;
    ProgressBar pdLoading;
    private ApiInterface apiInterface;
    Context mContext = this;
    RelativeLayout relDynamicColor;
    ShimmerFrameLayout shimmerImage;
    TextView tvToolbarTitle;
    LinearLayout ll_copyCode;
    RelativeLayout tvInviteFriend;
    RelativeLayout llNoRegionFound;
    LinearLayout cons_mainTool;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    @Override
    protected void onResume() {
        super.onResume();

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_promotion_detail);
        mReciever = new MyReceiver(this);
        broadcastIntent();
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        cons_mainTool =   findViewById(R.id.cons_mainTool);
        tvToolbarTitle.setText(getIntent().getStringExtra("title"));
        rr_backView = (RelativeLayout) findViewById(R.id.rr_backView);
        tvCouponCode =  findViewById(R.id.tvCouponCode);
        tvInviteFriend =   findViewById(R.id.tvInviteFriend);
        tvTitle =   findViewById(R.id.tvTitle);
        tvDescription =   findViewById(R.id.tvDescription);
        pdLoading =   findViewById(R.id.pdLoading);
        imgCoupon =   findViewById(R.id.imgCoupon);
        relDynamicColor =   findViewById(R.id.relDynamicColor);
        shimmerImage =   findViewById(R.id.shimmerImage);
        ll_copyCode =   findViewById(R.id.ll_copyCode);
        llNoRegionFound = findViewById(R.id.llNoRegionFound);

        shimmerImage.startShimmer();
        rr_backView.setBackgroundResource(0);
        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performBackPressed();
            }
        });
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        tvInviteFriend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String coupen = tvCouponCode.getText().toString();

                if (coupen != null && !coupen.equals("") && !coupen.equals("null")) {
                    Intent sendIntent = new Intent();
                    sendIntent.setAction(Intent.ACTION_SEND);
                    sendIntent.putExtra(Intent.EXTRA_TEXT,
                            "Hey check out InRide app and use this coupon code to get discount  *"+coupen+"*  download at: https://play.google.com/store/apps/details?id=" + BuildConfig.APPLICATION_ID);
                    sendIntent.setType("text/plain");
                    startActivity(sendIntent);
                }else{
                    Intent sendIntent = new Intent();
                    sendIntent.setAction(Intent.ACTION_SEND);
                    sendIntent.putExtra(Intent.EXTRA_TEXT,
                            "Hey check out InRide app  at: https://play.google.com/store/apps/details?id=" + BuildConfig.APPLICATION_ID);
                    sendIntent.setType("text/plain");
                    startActivity(sendIntent);
                }

            }
        });
        ll_copyCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String coupen = tvCouponCode.getText().toString();

                if (coupen != null && !coupen.equals("") && !coupen.equals("null")) {

                    if (llNoRegionFound.getVisibility()!=View.VISIBLE){
                        llNoRegionFound.setVisibility(View.VISIBLE);
                        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                        ClipData clip = ClipData.newPlainText("label", tvCouponCode.getText().toString());
                        clipboard.setPrimaryClip(clip);
                        llNoRegionFound.postDelayed(new Runnable() {
                            public void run() {
                                llNoRegionFound.setVisibility(View.GONE);
                            }
                        }, 3000);

                    }


                }

            }
        });

        getCouponsAndPromotions();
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
                        if(response.body().getFlag() == 140){

                            if(response.body().getGetFreeRides() != null
                                    && !response.body().getGetFreeRides().getBgImage().equals("")){


                                shimmerImage.setVisibility(View.GONE);
                                imgCoupon.setVisibility(View.VISIBLE);

                                Picasso.get()
                                        .load(response.body().getGetFreeRides().getBgImage())
                                        .error(R.color.shimmer_placeholder)
                                        .placeholder(R.color.shimmer_placeholder)
                                        .into(imgCoupon);
                            }

                            if(response.body().getGetFreeRides() != null){
                                tvCouponCode.setText(response.body().getGetFreeRides().getReferralCode());
                                tvTitle.setText(response.body().getGetFreeRides().getTitle());
                                tvDescription.setText(response.body().getGetFreeRides().getDescription());
                                relDynamicColor.setBackgroundColor(Color.parseColor(response.body().getGetFreeRides().getBgColor()));
                                cons_mainTool.setBackgroundColor(Color.parseColor(response.body().getGetFreeRides().getBgColor()));
                                tvTitle.setTextColor(Color.parseColor(response.body().getGetFreeRides().getFontColor()));
                                tvDescription.setTextColor(Color.parseColor(response.body().getGetFreeRides().getFontColor()));

                                Window window = getWindow();
                                window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
                                window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                                window.setStatusBarColor(Color.parseColor(response.body().getGetFreeRides().getBgColor()));
                            }
                        }
                        else if(response.body().getFlag()== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                response.body().getFlag()==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                            com.inride.android.Utils.Utils.logoutUser(mContext, PromotionDetailActivity.this);

                        }
                        else if(response.body().getFlag()==ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                            somethingWentWrongDialog();
                        }

                        else{
                            Toast.makeText(mContext,   getString(R.string.no_data_available), Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override
                    public void onFailure(Call<PromotionModel> call, Throwable t) {
                        pdLoading.setVisibility(View.GONE);
                        somethingWentWrongDialog();
                    }
                });
            }
            catch (Exception e) {
                pdLoading.setVisibility(View.GONE);
                somethingWentWrongDialog();
                e.printStackTrace();
            }
        }
    }


    public void performBackPressed(){
        finish();
        overridePendingTransition(R.anim.left_in, R.anim.left_out);
    }


}
