//package com.inride.client.presentation.activity;
//
//import android.content.Context;
//import android.content.Intent;
//import android.os.Bundle;
//import android.util.Log;
//import android.view.View;
//import android.widget.ImageView;
//import android.widget.LinearLayout;
//import android.widget.ProgressBar;
//import android.widget.RatingBar;
//import android.widget.RelativeLayout;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.fragment.app.FragmentManager;
//import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.google.android.gms.maps.GoogleMap;
//
//import com.google.gson.Gson;
//import com.google.gson.GsonBuilder;
//import com.google.gson.JsonObject;
//import com.google.gson.reflect.TypeToken;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//
//import com.google.maps.android.PolyUtil;
//import com.inride.client.core.util.HomeUtil;
//import com.inride.client.domain.models.FeedCommonResponse;
//import com.inride.client.domain.models.LoginOtp.LastRide;
//import com.inride.client.R;
//import com.inride.client.core.util.MyApplication;
//import com.inride.client.presentation.adapters.RatingReasonAdapter;
//import com.inride.client.core.common.Preferences;
//import com.inride.client.core.database.LocationModel;
//import com.inride.client.core.fcm.GCMIntentService;
//import com.inride.client.presentation.dialog.DialogPopup;
//import com.inride.client.presentation.home.HomeActivityNew;
//import com.inride.client.data.remote.request.RequestRideReasoneModel;
//import com.inride.client.data.remote.response.reasonModel.MoreReason;
//import com.inride.client.data.remote.response.reasonModel.ReasonListModel;
//import com.inride.client.core.network.retrofit.ApiClient;
//import com.inride.client.core.network.retrofit.ApiInterface;
//import com.inride.client.core.network.retrofit.ApiResponseFlags;
//import com.squareup.picasso.Picasso;
//
//import org.json.JSONException;
//import org.json.JSONObject;
//
//import retrofit2.Call;
//import retrofit2.Callback;
//import retrofit2.Response;
//
//
//public class RatingScreenActivity extends BaseActivity {
//
//    TextView textViewRSCashPaidValue;
//    TextView textViewRSCashToBEPaid;
//    View view_line;
//    LinearLayout llRideEndTotalFareToBEPaid;
//    TextView textViewRSCashPaidValueToBEPaid;
//    //SquareRatingView ratingBarRSFeedback;
//    RatingBar ratingBarRSFeedback;
//
//    RecyclerView gridViewRSFeedbackReasons;
//    LinearLayout linearLayoutRideSummary,llFeedbackMain;
//    Context mContext = this;
//
//    RatingReasonAdapter ratingReasonAdapter;
//    RelativeLayout rr_ratingview;
//    LastRide lastRide;
//    ArrayList<MoreReason> mReasonModelList;
//    String feedbackReason = "";
//    String feedbackMoreReason = "";
//    String feedbackMoreReasonItem = "";
//    String feedbackMoreReasonIds = "";
//    String engagementId = "";
//    String driverID = "";
//    String driverName = "";
//    String driverImage = "";
//    TextView btnDone,btnLoading;
//    ProgressBar pdLoading_view;
//    private GoogleMap mMap;
//    int totalSlidinghgt = 0;
//    ImageView imgDriver;
//    TextView tvDriverName;
//    LinearLayout llWalletAmt;
//    View view_line2;
//    TextView tvWalletAmt,tvPaidWallet;
//
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_rating);
//
//        llWalletAmt=findViewById(R.id.llWalletAmt);
//        view_line2=findViewById(R.id.view_line2);
//        tvWalletAmt=findViewById(R.id.tvWalletAmt);
//        tvPaidWallet=findViewById(R.id.tvPaidWallet);
//
//        tvDriverName=findViewById(R.id.tvDriverName);
//        imgDriver=findViewById(R.id.imgDriver);
//        linearLayoutRideSummary=findViewById(R.id.linearLayoutRideSummary);
//        llFeedbackMain=findViewById(R.id.llFeedbackMain);
//
//        textViewRSCashToBEPaid=findViewById(R.id.textViewRSCashToBEPaid);
//        textViewRSCashPaidValue=findViewById(R.id.textViewRSCashPaidValue);
//        textViewRSCashPaidValueToBEPaid=findViewById(R.id.textViewRSCashPaidValueToBEPaid);
//        ratingBarRSFeedback=findViewById(R.id.ratingBarRSFeedback);
//        gridViewRSFeedbackReasons=findViewById(R.id.gridViewRSFeedbackReasons);
//
//        btnDone=findViewById(R.id.btnDone);
//        pdLoading_view=findViewById(R.id.pdLoading_view);
//        btnLoading=findViewById(R.id.btnLoading);
//        view_line=findViewById(R.id.view_line);
//        llRideEndTotalFareToBEPaid=findViewById(R.id.llRideEndTotalFareToBEPaid);
//
//
//        //  rr_ratingview.setRotation(180);
//        LinearLayoutManager mLayoutManager = new LinearLayoutManager(getApplicationContext());
//        gridViewRSFeedbackReasons.setLayoutManager(mLayoutManager);
//
//        ratingBarRSFeedback.setOnRatingBarChangeListener(new RatingBar.OnRatingBarChangeListener() {
//            @Override
//            public void onRatingChanged(RatingBar ratingBar, float v, boolean b) {
//                if(v > 6){
//                    llFeedbackMain.setVisibility(View.GONE);
//                    btnLoading.setVisibility(View.GONE);
//                    btnDone.setVisibility(View.VISIBLE);
//                }else{
//                    llFeedbackMain.setVisibility(View.VISIBLE);
//                    if(v>0){
//                        btnLoading.setVisibility(View.GONE);
//                        btnDone.setVisibility(View.VISIBLE);
//                    }else{
//                        btnLoading.setVisibility(View.VISIBLE);
//                        btnDone.setVisibility(View.GONE);
//                    }
//                }
//            }
//        });
//        btnDone.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                try {
//                    Float mFloat = Float.valueOf(ratingBarRSFeedback.getRating());
//                    int rating = mFloat.intValue();
//                    Log.e("rating screen =",   rating+"" );
//                    getSelectedMoreReasons();
//                    if (0 == rating) {
//                        DialogPopup.alertPopup(RatingScreenActivity.this, "", getString(R.string.we_take_your_feedback_seriously));
//                    } else {
//                        submitFeedbackToDriverAsync(rating);
//                    }
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//            }
//        });
//
//
//        if(!Preferences.get(mContext,Preferences.LAST_RIDE_DATA).equals("")){
//            Gson gson = new GsonBuilder().create();
//            lastRide  = gson.fromJson(Preferences.get(mContext, Preferences.LAST_RIDE_DATA), new TypeToken<LastRide>() {
//            }.getType());
//
//            engagementId = lastRide.getEngagementId()+"";
//            if(lastRide.getDriverInfo().getId() != null){
//                driverID = lastRide.getDriverInfo().getId()+"";
//            }
//            driverName = lastRide.getDriverInfo().getName()+"";
//            driverImage = lastRide.getDriverInfo().getUserImage()+"";
//            tvDriverName.setText(driverName+"?");
//            if(driverImage != null && !driverImage.equals("")){
//                Picasso.get()
//                        .load(driverImage)
//                        .error(R.drawable.ic_profile)
//                        .placeholder(R.drawable.ic_profile)
//                        .into(imgDriver);
//            }
//
//            double finalFare = 0;
//            double luggageCharges = 0;
//            int meterFareApplicable = 0;
//            double fare = 0;
//            double convenienceCharge = 0;
//            double luggageChargesNew = 0;
//            double sumAdditionalCharges = 0;
//            double discount = 0;
//            double tollCharge = 0;
//            double netCustomerTax = 0;
//
//            if(lastRide.getMeterFareApplicable() != null){
//                meterFareApplicable = lastRide.getMeterFareApplicable();
//            }
//
//            fare = lastRide.getFare();
//            luggageCharges = lastRide.getTotalLuggageCharges();
//            convenienceCharge = lastRide.getConvenienceCharge();
//            luggageChargesNew = lastRide.getLuggageCharges();
//            tollCharge = lastRide.getTollCharge();
//            netCustomerTax = lastRide.getNetCustomerTax();
//
//
//
//            try{
//                for(int i=0; i<lastRide.getDiscount().size(); i++){
//                    if(lastRide.getDiscount().get(i).getValue() > 0) {
//                        discount = discount + lastRide.getDiscount().get(i).getValue();
//                    }
//                }
//            } catch(Exception e){
//                e.printStackTrace();
//            }
//
//            double amountToPay = lastRide.getToPay();
//            textViewRSCashPaidValue.setText(lastRide.getCurrency()+""+String.format("%.2f", fare));
//            tvPaidWallet.setText(lastRide.getCurrency()+""+String.format("%.2f", fare));
//
//
//            if(lastRide.getPaymentPreference() == 1){
//                view_line.setVisibility(View.GONE);
//                llRideEndTotalFareToBEPaid.setVisibility(View.GONE);
//                tvWalletAmt.setText(mContext.getString(R.string.cash_payment));
//
//            }else{
//                tvWalletAmt.setText(mContext.getString(R.string.wallet_payment));
//
//                if (amountToPay==fare){
//                    view_line.setVisibility(View.GONE);
//                    llRideEndTotalFareToBEPaid.setVisibility(View.GONE);
//                }else{
//                    if(amountToPay == 0.0){
//                        view_line.setVisibility(View.GONE);
//                        llRideEndTotalFareToBEPaid.setVisibility(View.GONE);
//                    }else{
//                        view_line.setVisibility(View.VISIBLE);
//                        llRideEndTotalFareToBEPaid.setVisibility(View.VISIBLE);
//                        textViewRSCashPaidValueToBEPaid.setText(lastRide.getCurrency()+""+String.format("%.2f", amountToPay));
//                    }
//                }
//            }
//        }
//        callGetReasonApi();
//    }
//
//
//
//    public void getSelectedMoreReasons(){
//
//        if(mReasonModelList != null && mReasonModelList.size()>0){
//            for (int i=0;i<mReasonModelList.size();i++){
//                if(mReasonModelList.get(i).getIteam() != null && mReasonModelList.get(i).getIteam().size()>0){
//                    for (int j=0;j<mReasonModelList.get(i).getIteam().size();j++){
//                        if(mReasonModelList.get(i).getIteam().get(j).isChecked()){
//                            feedbackMoreReasonItem = feedbackMoreReasonItem+","+mReasonModelList.get(i).getIteam().get(j).getReasonText();
//                            feedbackMoreReasonIds = feedbackMoreReasonIds+","+mReasonModelList.get(i).getIteam().get(j).getRegionId();
//                        }
//                    }
//                }
//            }
//        }
//
//        Log.e("feedbackMoreReasonItem==",feedbackMoreReasonItem);
//        Log.e("feedbackMoreReasonIds==",feedbackMoreReasonIds);
//    }
//
//    private void callGetReasonApi() {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                RequestRideReasoneModel requestRideReasoneModel = new RequestRideReasoneModel();
//                requestRideReasoneModel.setAccess_token(Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                requestRideReasoneModel.setLocale(Preferences.get(mContext, Preferences.KEY_LANGUAGE));
//                requestRideReasoneModel.setDevice_type("0");
//                requestRideReasoneModel.setLogin_type("0");
//
//                Call<ReasonListModel> resultCall = apiInterface.getRideReason(requestRideReasoneModel);
//                resultCall.enqueue(new Callback<ReasonListModel>() {
//                    @Override
//                    public void onResponse(Call<ReasonListModel> call, Response<ReasonListModel> response) {
//                        try {
//                            Gson gson = new Gson();
//                            String successResponse = gson.toJson(response.body());
//
//
//                            if (response.body().getFlag() == 143) {
//                                mReasonModelList = (ArrayList<MoreReason>) response.body().getData().getMoreReasons();
//                                ratingReasonAdapter = new RatingReasonAdapter(mContext,mReasonModelList);
//                                gridViewRSFeedbackReasons.setAdapter(ratingReasonAdapter);
//                            }
//                            else if(response.body().getFlag()== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
//
//                                somethingWentWrongDialog();
//                            }else  if(response.body().getFlag()== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                    response.body().getFlag()==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
//
//                                com.inride.client.core.util.Utils.logoutUser(mContext, RatingScreenActivity.this);
//                            }else{
//                                Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
//                            }
//                        } catch (Exception e) {
//                            e.printStackTrace();somethingWentWrongDialog();
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<ReasonListModel> call, Throwable t) {
//                        t.printStackTrace();
//                        Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
//                    }
//                });
//            } catch (Exception e) {
//                Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
//                e.printStackTrace();
//            }
//        }
//    }
//
//    public void logoutUser() {
//        try {
//            Preferences.clearPreference(mContext);
//            runOnUiThread(new Runnable() {
//
//                @Override
//                public void run() {
//
//                    Intent intent = new Intent(mContext, SessionExpiredActivity.class);
//                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
//                    mContext.startActivity(intent);
//                    finish();
//                    overridePendingTransition(
//                            R.anim.left_in,
//                            R.anim.left_out);
//
//                   /* AlertDialog.Builder builder = new AlertDialog.Builder(mContext, AlertDialog.THEME_DEVICE_DEFAULT_LIGHT);
//                    builder.setMessage(mContext.getResources().getString(R.string.your_login_session_expired)).setTitle(mContext.getResources().getString(R.string.alert));
//                    builder.setCancelable(false);
//                    builder.setPositiveButton(getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
//                        @Override
//                        public void onClick(DialogInterface dialog, int which) {
//                            try {
//                                dialog.dismiss();
//                                Intent intent = new Intent(mContext, SplashScreenActivity.class);
//                                intent.putExtra("no_anim", "yes");
//                                mContext.startActivity(intent);
//                                finishAffinity();
//                                overridePendingTransition(
//                                        R.anim.left_in,
//                                        R.anim.left_out);
//                            } catch (Exception e) {
//                                Log.i("excption logout",
//                                        e.toString());
//                            }
//                        }
//                    });
//
//                    AlertDialog alertDialog = builder.create();
//                    alertDialog.show();*/
//                }
//            });
//
//            //TODO commented branch.io
////            Branch.getInstance(cont).logout();
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//    }
//
//    public FragmentManager mFragmentManager(){
//        return  getSupportFragmentManager();
//    }
//
//
//
//    public void submitFeedbackToDriverAsync(final int givenRating) {
//        try {
//            if (MyApplication.getInstance().isOnline()) {
//                btnDone.setText("");
//                pdLoading_view.setVisibility(View.VISIBLE);
//                //btnLoading.setText(getString(R.string.loading));
//                //btnLoading.setVisibility(View.VISIBLE);
//                HashMap<String, String> params = new HashMap<>();
//                params.put("access_token", Preferences.get(mContext,Preferences.ACCESS_TOKEN));
//                params.put("given_rating", String.valueOf(givenRating));
//                params.put("engagement_id", engagementId);
//                params.put("driver_id", driverID);
//                if(givenRating == 5){
//                    params.put("feedback", "");
//                    params.put("feedback_reasons", "");
//                    params.put("feedback_reason_ids", "");
//                }else{
//                    params.put("feedback", feedbackReason);
//                    params.put("feedback_reasons", feedbackMoreReasonItem);
//                    params.put("feedback_reason_ids", feedbackMoreReasonIds);
//                }
//
//
//                new HomeUtil().putDefaultParams(params);
//
//                Log.i("Okhttp-params", "=" + new JSONObject(params));
//
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                Call<FeedCommonResponse> resultCall = apiInterface.rateTheDriver(params);
//                resultCall.enqueue(new Callback<FeedCommonResponse>() {
//                    @Override
//                    public void onResponse(Call<FeedCommonResponse> call, Response<FeedCommonResponse> response) {
//                        // btnDone.setVisibility(View.VISIBLE);
//                        //btnLoading.setVisibility(View.GONE);
//                        try {
//                            if (response.body().getFlag() == 143) {
//                                Preferences.save(mContext,Preferences.LAST_RIDE_DATA,"");
//                                /*Intent i2 = new Intent(mContext, ForegroundLocationService.class);
//                                stopService(i2);*/
//                                LocationModel locationModel = new LocationModel(mContext);
//                                if(locationModel.getLatLngArray().size()>0){
//                                    String encodeddValue = PolyUtil.encode(locationModel.getLatLngArray());
//                                    Log.e("encodeddValue",encodeddValue);
//                                    callApiPolyLineUpdate(encodeddValue);
//                                }
//                                GCMIntentService.clearNotifications(mContext);
//                                Intent intent = new Intent(mContext, HomeActivityNew.class);
//                                intent.putExtra("isFromRatingScreen",true);
//                                startActivity(intent);
//                                finish();
//
//                            } else  if(response.body().getFlag()== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                    response.body().getFlag()==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
//
//                                com.inride.client.core.util.Utils.logoutUser(mContext, RatingScreenActivity.this);
//                            }
//                            else if(response.body().getFlag()== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
//                                somethingWentWrongDialog();
//                                btnDone.setText(getString(R.string.done));
//                                pdLoading_view.setVisibility(View.GONE);
//                            }else{
//                                btnDone.setText(getString(R.string.done));
//                                pdLoading_view.setVisibility(View.GONE);
//                                Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
//                            }
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                            somethingWentWrongDialog();
//                            btnDone.setText(getString(R.string.done));
//                            pdLoading_view.setVisibility(View.GONE);
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<FeedCommonResponse> call, Throwable t) {
//                        btnDone.setVisibility(View.VISIBLE);
//                        btnLoading.setVisibility(View.GONE);
//                        pdLoading_view.setVisibility(View.GONE);
//                        t.printStackTrace();
//                        Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
//                    }
//                });
//            } else {
//                Toast.makeText(mContext, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show();
//                btnDone.setText(getString(R.string.done));
//                pdLoading_view.setVisibility(View.GONE);
//            }
//        } catch (Exception e) {
//            btnDone.setVisibility(View.VISIBLE);
//            btnLoading.setVisibility(View.GONE);
//            btnDone.setText(getString(R.string.done));
//            pdLoading_view.setVisibility(View.GONE);
//            e.printStackTrace();
//        }
//
//    }
//
//
//    private void callApiPolyLineUpdate(String encoded_path) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("engagement_id", lastRide.getEngagementId() + "");
//                params.put("action_type", "CLIENT");
//                params.put("encoded_path", encoded_path);
//                params.put("polygon_type", "DROP");
//
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("UpdatePolyline-Prams", "" + new JSONObject(params));
//
//                Call<JsonObject> resultCall = apiInterface.updatePolyLine(params);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//
//                        JSONObject jObj = null;
//                        try {
//                            jObj = new JSONObject(response.body().toString());
//
//                            if(jObj.getInt("flag")== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                    jObj.getInt("flag")==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
//
//                                com.inride.client.core.util.Utils.logoutUser(mContext, RatingScreenActivity.this);
//                            }else {
//                                LocationModel locationModel = new LocationModel(mContext);
//                                locationModel.deleteLocationData();
//                            }
//                        } catch (JSONException e) {
//                            throw new RuntimeException(e);
//                        }
//
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        t.printStackTrace();
//                        Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
//
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//
//
//
//    @Override
//    public void onBackPressed() {
//        Intent startMain = new Intent(Intent.ACTION_MAIN);
//        startMain.addCategory(Intent.CATEGORY_HOME);
//        startMain.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//        startActivity(startMain);
//        finishAffinity();
//    }
//}