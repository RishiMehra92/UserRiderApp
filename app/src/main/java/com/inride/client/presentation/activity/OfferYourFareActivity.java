//package com.inride.client.presentation.activity;
//
//import androidx.core.content.ContextCompat;
//
//import android.annotation.SuppressLint;
//import android.content.BroadcastReceiver;
//import android.content.Context;
//import android.content.Intent;
//import android.content.IntentFilter;
//import android.net.ConnectivityManager;
//import android.os.Bundle;
//import android.os.Handler;
//import android.text.Editable;
//import android.text.SpannableString;
//import android.text.SpannableStringBuilder;
//import android.text.TextWatcher;
//import android.text.style.ForegroundColorSpan;
//import android.util.Log;
//import android.view.View;
//import android.view.Window;
//import android.view.WindowManager;
//import android.view.inputmethod.InputMethodManager;
//import android.widget.EditText;
//import android.widget.ImageView;
//import android.widget.LinearLayout;
//import android.widget.ProgressBar;
//import android.widget.SeekBar;
//import android.widget.TextView;
//import android.widget.Toast;
//import com.google.gson.Gson;
//import com.google.gson.GsonBuilder;
//import com.google.gson.JsonObject;
//import com.google.gson.reflect.TypeToken;
//import com.inride.client.core.util.HomeUtil;
//import com.inride.client.domain.models.EngagementStatus;
//import com.inride.client.domain.models.RideResponse.LastEngagementInfo;
//import com.inride.client.domain.models.RideResponse.LastRide;
//import com.inride.client.domain.models.RideResponse.RideStatusResponse;
//import com.inride.client.domain.models.isInRide.IsInRideModel;
//import com.inride.client.domain.models.regionfare.Region;
//import com.inride.client.domain.models.settingModel.BiddingText;
//import com.inride.client.domain.models.verifyOTP.SESSION_TEXT;
//import com.inride.client.R;
//import com.inride.client.core.util.EncryptionUtils;
//import com.inride.client.core.util.MyApplication;
//import com.inride.client.core.util.Utils;
// import com.inride.client.core.common.Preferences;
//import com.inride.client.core.interfaces.Internetchange;
//import com.inride.client.presentation.auth.login.ChooseLoginActivityNew;
//import com.inride.client.presentation.home.HomeActivityNew;
//import com.inride.client.presentation.rating.RatingScreenActivityNew;
//import com.inride.client.presentation.startbid.StartBidActivityNew;
//import com.inride.client.presentation.wallet.AddDifferenceWalletActivityNew;
//import com.inride.client.core.receiver.MyInternetReceiver;
//import com.inride.client.core.network.retrofit.ApiClient;
//import com.inride.client.core.network.retrofit.ApiInterface;
//import com.inride.client.core.network.retrofit.ApiResponseFlags;
//import com.squareup.picasso.Picasso;
//
//import org.json.JSONObject;
//
//import java.util.HashMap;
//import java.util.Timer;
//import java.util.TimerTask;
//
//import retrofit2.Call;
//import retrofit2.Callback;
//import retrofit2.Response;
//
//public class OfferYourFareActivity extends BaseActivity implements Internetchange {
//    Context mContext = this;
//
//    double sourceLatitude = 0.0;
//    double destinationLatitude = 0.0;
//    double sourceLongitude = 0.0;
//    double destinationLongitude = 0.0;
//    String mCurrency = "";
//    String selectedRegionData = "";
//    Region regionObj;
//    private BroadcastReceiver mReciever = null;
//    ProgressBar pdLoading_view;
//    int length;
//    public void broadcastIntent() {
//        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
//    }
//    ImageView image_banner;
//    TextView txtfare;
//
//
//
//    @SuppressLint("InvalidWakeLockTag")
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_offer_your_fare);
//        mReciever = new MyInternetReceiver(this);
//        broadcastIntent();
//
//
//        Window window = getWindow();
//        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
//        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
//        window.setStatusBarColor(ContextCompat.getColor(mContext,R.color.white));
//        window.setNavigationBarColor(ContextCompat.getColor(mContext,R.color.white));
//
//        sourceLatitude = getIntent().getDoubleExtra("latitude",0.0);
//        sourceLongitude = getIntent().getDoubleExtra("longitude",0.0);
//        destinationLatitude = getIntent().getDoubleExtra("op_drop_latitude",0.0);
//        destinationLongitude = getIntent().getDoubleExtra("op_drop_longitude",0.0);
//        mCurrency = getIntent().getStringExtra("currency");
//        selectedRegionData = getIntent().getStringExtra("selectedRegionData");
//        Gson gson = new GsonBuilder().create();
//        regionObj = gson.fromJson(selectedRegionData, new TypeToken<Region>() {
//        }.getType());
//
//        showBottomSheetDialog2(regionObj, mCurrency);
//
//        txtfare = findViewById(R.id.txtfare);
//        image_banner = findViewById(R.id.image_banner);
//        pdLoading_view = findViewById(R.id.pdLoading_view);
//
//
//
//        String getBanner_image = regionObj.getBanner_image();
//        if(getBanner_image != null && !getBanner_image .isEmpty()){
//            Picasso.get()
//                    .load(getBanner_image)
//                    .error(R.color.grey_light_text)
//                    .placeholder(R.color.grey_light_text)
//                    .into(image_banner);
//        }else {
//            Picasso.get()
//                    .load(R.drawable.offer_your_fare)
//                    .error(R.color.grey_light_text)
//                    .placeholder(R.color.grey_light_text)
//                    .into(image_banner);
//        }
//
//        if(!Preferences.get(mContext,Preferences.KEY_SESSION_TEXT).equals("")) {
//            Gson gsonsession = new GsonBuilder().create();
//            SESSION_TEXT session_text = gsonsession.fromJson(Preferences.get(mContext, Preferences.KEY_SESSION_TEXT), new TypeToken<SESSION_TEXT>() {
//            }.getType());
//            txtfare.setText(session_text.getOFFER_YOUR_FARE());
//        }
//
//    }
//
//    public void showKeyboard(final EditText ettext){
//        ettext.requestFocus();
//        ettext.postDelayed(new Runnable(){
//                               @Override public void run(){
//                                   InputMethodManager keyboard=(InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
//                                   keyboard.showSoftInput(ettext,0);
//                               }
//                           }
//                ,200);
//    }
//    public void showBottomSheetDialog2(Region mRegionObj, String currency) {
//        EditText etOfferPrice=findViewById(R.id.etOfferPrice_viewNew);
//        //showKeyboard(etOfferPrice);
//
//        SeekBar priceSeekBar= findViewById(R.id.priceSeekBar);
//
//        LinearLayout buttonConfirmRequest= findViewById(R.id.buttonConfirmRequest_v_new);
//        TextView tvLoading= findViewById(R.id.tvLoading_new);
//        TextView tvCurrency= findViewById(R.id.tvCurrency_new);
//        ImageView imgRiyal= findViewById(R.id.imgRiyal);
//        TextView lblRecemeded= findViewById(R.id.lblRecemeded_new);
//        TextView lblOfferReason= findViewById(R.id.lblOfferReason_new);
//        ImageView imgCollepseOfferSheet= findViewById(R.id.imgCollepseOfferSheet_new);
//        LinearLayout llOfferPrice= findViewById(R.id.llOfferPrice_new);
//        ImageView imgMinus= findViewById(R.id.imgMinus);
//        ImageView imgPlus= findViewById(R.id.imgPlus);
//        Gson gson = new GsonBuilder().create();
//        BiddingText biddingText  = gson.fromJson(Preferences.get(mContext, Preferences.BID_MESAGE), new TypeToken<BiddingText>() {
//        }.getType());
//
//        if (biddingText != null && biddingText.getRecommendedFare() != null && biddingText.getRecommendedFare().getTitle() != null) {
//            lblRecemeded.setText(biddingText.getRecommendedFare().getTitle());
//            lblOfferReason.setText(biddingText.getRecommendedFare().getDesc());
//        }
//
//
//        if(currency.equalsIgnoreCase("SAR")){
//            imgRiyal.setVisibility(View.VISIBLE);
//            tvCurrency.setVisibility(View.GONE);
//        }else{
//            imgRiyal.setVisibility(View.GONE);
//            tvCurrency.setVisibility(View.VISIBLE);
//        }
//
//        int fare = (int)Math.round(mRegionObj.getFare() != null ? mRegionObj.getFare() : 0);
//        int minFare = (int)Math.round(mRegionObj.getMinFare() != null ? mRegionObj.getMinFare() : 0);
//        etOfferPrice.setText(fare+"");
//        etOfferPrice.setHint(minFare+"");
//        etOfferPrice.setSelection(etOfferPrice.getText().length());
//
//
//        priceSeekBar.setMin(mRegionObj.getMinFare().intValue()-1);
//        priceSeekBar.setMax(mRegionObj.getMaxFare()+1);
//        priceSeekBar.setProgress(fare);
//
//        imgMinus.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                int currentProgress = priceSeekBar.getProgress() - 1;
//                priceSeekBar.setProgress(currentProgress);
//            }
//        });
//
//        imgPlus.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                int currentProgress = priceSeekBar.getProgress() + 1;
//                priceSeekBar.setProgress(currentProgress);
//            }
//        });
//
//        priceSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
//            @Override
//            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
//
//                Log.e("mprogress====", progress+"");
//                etOfferPrice.setText("" + progress);
//
//                if(mRegionObj.getMinFare() <= progress) {
//                    if (mRegionObj.getMaxFare() < progress) {
//                        Log.e("1", "1");
//
//                        lblRecemeded.setText(biddingText.getMaxFareError().getTitle());
//                        lblOfferReason.setText(biddingText.getMaxFareError().getDesc());
//                        lblRecemeded.setTextColor(getResources().getColor(R.color.red_new));
//                        buttonConfirmRequest.setVisibility(View.VISIBLE);
//                        tvLoading.setVisibility(View.GONE);
//                        pdLoading_view.setVisibility(View.GONE);
//                    }else{
//                        if (biddingText != null && biddingText.getRecommendedFare() != null && biddingText.getRecommendedFare().getTitle() != null) {
//                            lblRecemeded.setText(biddingText.getRecommendedFare().getTitle());
//                            lblOfferReason.setText(biddingText.getRecommendedFare().getDesc());
//                            lblRecemeded.setTextColor(getResources().getColor(R.color.enter_code));
//                        }
//                    }
//                }else{
//
//                    lblRecemeded.setText(biddingText.getMinFareError().getTitle()+" "+mCurrency+""+mRegionObj.getFare());
//                    lblRecemeded.setTextColor(getResources().getColor(R.color.red_new));
//
//                    SpannableStringBuilder builder = new SpannableStringBuilder();
//
//                    String greyColor = biddingText.getMinFareError().getDesc();
//                    SpannableString redSpannable= new SpannableString(greyColor);
//                    redSpannable.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.enter_code)), 0, greyColor.length(), 0);
//                    builder.append(redSpannable);
//
//                    String pinkNew = " "+mCurrency+""+mRegionObj.getMinFare();
//                    SpannableString whiteSpannable= new SpannableString(pinkNew);
//                    whiteSpannable.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.dark_blue)), 0, pinkNew.length(), 0);
//                    builder.append(whiteSpannable);
//
//                    lblOfferReason.setText(builder, TextView.BufferType.SPANNABLE);
//                }
//            }
//
//            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
//            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
//        });
//
//
//
//          length = etOfferPrice.getText().length();
//          etOfferPrice.addTextChangedListener(new TextWatcher() {
//
//            @Override
//            public void afterTextChanged(Editable s) {}
//
//            @Override
//            public void beforeTextChanged(CharSequence s, int start,
//                                          int count, int after) {
//                length = etOfferPrice.getText().length();
//            }
//
//            @Override
//            public void onTextChanged(CharSequence s, int start,
//                                      int before, int count) {
//                if(s.length() == 0)
//                    etOfferPrice.setSelection(0);
//
//            }
//        });
//        imgCollepseOfferSheet.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                com.inride.client.core.util.Utils.hideSoftKeyboard(OfferYourFareActivity.this,etOfferPrice);
//                finish();
//            }
//        });
//        llOfferPrice.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                com.inride.client.core.util.Utils.showSoftKeyboard(OfferYourFareActivity.this,etOfferPrice);
//                etOfferPrice.requestFocus();
//            }
//        });
//        buttonConfirmRequest.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if(!etOfferPrice.getText().toString().equals("")){
//                    Utils.hideKeyboard(OfferYourFareActivity.this);
//                    double enteredFare = Double.parseDouble(etOfferPrice.getText().toString());
//                    float walletBala = Preferences.getDouble(mContext,Preferences.WALLET_BALANCE);
//
//                    buttonConfirmRequest.setVisibility(View.GONE);
//                    tvLoading.setVisibility(View.VISIBLE);
//                    pdLoading_view.setVisibility(View.VISIBLE);
//                    if(mRegionObj.getMinFare() <= enteredFare){
//                        if(mRegionObj.getMaxFare() < enteredFare){
//                            Log.e("1","1");
//                            // com.inride.android.Utils.Utils.hideSoftKeyboard(HomeActivity.this,etOfferPrice);
//                            lblRecemeded.setText(biddingText.getMaxFareError().getTitle());
//                            lblOfferReason.setText(biddingText.getMaxFareError().getDesc());
//                            lblRecemeded.setTextColor(getResources().getColor(R.color.red_new));
//
//                            buttonConfirmRequest.setVisibility(View.VISIBLE);
//                            tvLoading.setVisibility(View.GONE);
//                            pdLoading_view.setVisibility(View.GONE);
//
//                        }else{
//                            Log.e("1","1");
//                            com.inride.client.core.util.Utils.hideSoftKeyboard(OfferYourFareActivity.this,etOfferPrice);
//
//                            if(Preferences.get(mContext,Preferences.KEY_PAYMENT_PREFERENCE).equalsIgnoreCase("2")){
//                                if(walletBala >= enteredFare){
//                                    etOfferPrice.clearFocus();
//                                    //call aman
//                                    if(mRegionObj != null){
//
//                                        int cancelTime = 0;
//                                        int cancelAmount = 0;
//                                        if(mRegionObj.getCancel_threshold_time() != null){
//                                            cancelTime = mRegionObj.getCancel_threshold_time();
//                                        }
//                                        if(mRegionObj.getCancellation_charges() != null){
//                                            cancelAmount = mRegionObj.getCancellation_charges();
//                                        }
//                                        if (cancelTime==0){
//                                            Preferences.save(mContext,Preferences.CANCELATION_TIME, "0");
//                                            Preferences.save(mContext,Preferences.CANCELATION_AMOUNT, "0");
//                                        }else{
//                                            Preferences.save(mContext,Preferences.CANCELATION_TIME, ""+cancelTime);
//                                            Preferences.save(mContext,Preferences.CANCELATION_AMOUNT, ""+cancelAmount);
//                                        }
//                                    }
//
//                                    callApiStartBid(mRegionObj,enteredFare,buttonConfirmRequest,tvLoading);
//                                    //openFareErrorAndRequest(mRegionObj,currency);
//                                    if(biddingText.getRecommendedFare() != null){
//                                        lblRecemeded.setText(biddingText.getRecommendedFare().getTitle());
//                                        lblOfferReason.setText(biddingText.getRecommendedFare().getDesc());
//
//                                        lblRecemeded.setTextColor(getResources().getColor(R.color.enter_code));
//                                        lblOfferReason.setTextColor(getResources().getColor(R.color.enter_code));
//                                    }
//                                 }else{
//
//                                    buttonConfirmRequest.setVisibility(View.VISIBLE);
//                                    tvLoading.setVisibility(View.GONE);
//                                    pdLoading_view.setVisibility(View.GONE);
//
//                                    double amountToBeAdd = enteredFare - walletBala;
//                                    int mAmt = (int) Math.ceil(amountToBeAdd);
//                                    Intent in = new Intent(mContext, AddDifferenceWalletActivityNew.class);
//
//                                    in.putExtra("rideDistance",regionObj.getRideDistance()+"");
//                                    in.putExtra("sourceLatitude",sourceLatitude+"");
//                                    in.putExtra("sourceLongitude",sourceLongitude+"");
//                                    in.putExtra("destinationLatitude",destinationLatitude+"");
//                                    in.putExtra("destinationLongitude",destinationLongitude+"");
//                                    in.putExtra("regionId",regionObj.getRegionId()+"");
//                                    in.putExtra("vehicleTax",regionObj.getVehicleTax()+"");
//                                    in.putExtra("customerBaseFare",regionObj.getFare()+"");
//                                    in.putExtra("fare",enteredFare+"");
//                                    in.putExtra("biddingStructure",regionObj.getBidding_structure()+"");
//                                    in.putExtra("nearestDriverEta",mAmt+"");
//                                    in.putExtra("maxFare",regionObj.getMaxFare()+"");
//                                    in.putExtra("minFare",regionObj.getMinFare()+"");
//                                    in.putExtra("mCurrency",mCurrency+"");
//                                    in.putExtra("fareInterval",regionObj.getFareInterval()+"");
//                                    in.putExtra("appliedPromo",0);
//
//                                    in.putExtra("amountAdd",mAmt+"");
//
//                                    startActivity(in);
//                                }
//                            }else{
//                                etOfferPrice.clearFocus();
//
//                                //call aman
//                                if(mRegionObj != null){
//
//                                    int cancelTime = 0;
//                                    int cancelAmount = 0;
//                                    if(mRegionObj.getCancel_threshold_time() != null){
//                                        cancelTime = mRegionObj.getCancel_threshold_time();
//                                    }
//                                    if(mRegionObj.getCancellation_charges() != null){
//                                        cancelAmount = mRegionObj.getCancellation_charges();
//                                    }
//                                    if (cancelTime==0){
//                                        Preferences.save(mContext,Preferences.CANCELATION_TIME, "0");
//                                        Preferences.save(mContext,Preferences.CANCELATION_AMOUNT, "0");
//                                    }else{
//                                        Preferences.save(mContext,Preferences.CANCELATION_TIME, ""+cancelTime);
//                                        Preferences.save(mContext,Preferences.CANCELATION_AMOUNT, ""+cancelAmount);
//                                    }
//                                }
//
//                                callApiStartBid(mRegionObj,enteredFare,buttonConfirmRequest,tvLoading);
//                                //openFareErrorAndRequest(mRegionObj,currency);
//                                if(biddingText.getRecommendedFare() != null){
//                                    lblRecemeded.setText(biddingText.getRecommendedFare().getTitle());
//                                    lblOfferReason.setText(biddingText.getRecommendedFare().getDesc());
//
//                                    lblRecemeded.setTextColor(getResources().getColor(R.color.enter_code));
//                                    lblOfferReason.setTextColor(getResources().getColor(R.color.enter_code));
//                                }
//                            }
//
//
//
//                        }
//
//                    }
//                    else{
//
//                        lblRecemeded.setText(biddingText.getMinFareError().getTitle()+" "+mCurrency+""+mRegionObj.getFare());
//                        lblRecemeded.setTextColor(getResources().getColor(R.color.red_new));
//
//                        SpannableStringBuilder builder = new SpannableStringBuilder();
//
//                        String greyColor = biddingText.getMinFareError().getDesc();
//                        SpannableString redSpannable= new SpannableString(greyColor);
//                        redSpannable.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.enter_code)), 0, greyColor.length(), 0);
//                        builder.append(redSpannable);
//
//                        String pinkNew = " "+mCurrency+""+mRegionObj.getMinFare();
//                        SpannableString whiteSpannable= new SpannableString(pinkNew);
//                        whiteSpannable.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.dark_blue)), 0, pinkNew.length(), 0);
//                        builder.append(whiteSpannable);
//
//                        lblOfferReason.setText(builder, TextView.BufferType.SPANNABLE);
//
//                        buttonConfirmRequest.setVisibility(View.VISIBLE);
//                        tvLoading.setVisibility(View.GONE);
//                        pdLoading_view.setVisibility(View.GONE);
//
//                        Log.e("12","12");
//                        //openFareErrorAndRequest(mRegionObj,currency);
//                    }
//                }
//            }
//        });
//    }
//
//    private void callApiStartBid(Region mRegionObj,Double enteredAmount,LinearLayout buttonConfirmRequest,TextView tvLoading) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("drop_location_address", Preferences.get(mContext,Preferences.KEY_DESTINATION_NAME) + "");
//                params.put("ride_distance", mRegionObj.getRideDistance()+"");
//                params.put("latitude", sourceLatitude + "");
//                params.put("op_drop_latitude", destinationLatitude + "");
//                params.put("pickup_location_address", Preferences.get(mContext,Preferences.KEY_SOURCE_NAME) + "");
//                params.put("promo_to_apply", "-1");
//                params.put("ride_time", "20");
//                params.put("op_drop_longitude", destinationLongitude + "");
//                params.put("longitude", sourceLongitude + "");
//                params.put("region_id", mRegionObj.getRegionId() + "");
//                params.put("customer_vat", mRegionObj.getVehicleTax() + "");
//                params.put("fare", enteredAmount + "");
//                params.put("customer_base_fare", regionObj.getFare()+"");
//                params.put("current_latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE) + "");
//                params.put("current_longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE) + "");
//                params.put("payment_preference", Preferences.get(mContext,Preferences.KEY_PAYMENT_PREFERENCE) + "");
//
//                if(mRegionObj.getBidding_structure() != null && !mRegionObj.getBidding_structure().equals("")){
//                    params.put("bidding_structure", mRegionObj.getBidding_structure()+"");
//                }
//
//                if(Preferences.get(mContext,Preferences.KEY_SOURCE_NAME_SHORT).equalsIgnoreCase("")){
//                    params.put("short_picup_address", Preferences.get(mContext,Preferences.KEY_SOURCE_NAME) + "");
//                }else{
//                    params.put("short_picup_address", Preferences.get(mContext,Preferences.KEY_SOURCE_NAME_SHORT) + "");
//                }
//
//                if(Preferences.get(mContext,Preferences.KEY_DESTINATION_NAME_SHORT).equalsIgnoreCase("")){
//                    params.put("short_drop_address", Preferences.get(mContext,Preferences.KEY_DESTINATION_NAME) + "");
//                }else{
//                    params.put("short_drop_address", Preferences.get(mContext,Preferences.KEY_DESTINATION_NAME_SHORT) + "");
//                }
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-Prams", "" + new JSONObject(params));
//
//                Call<JsonObject> resultCall = apiInterface.startBid(params);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//
//
//                        try {
//                            JSONObject jObj = new JSONObject(response.body().toString());
//                            if(jObj.getInt("flag") == 200){
//                                //dialogOffer.dismiss();
//                                JSONObject mJSonObj = jObj.getJSONObject("data");
//                                int   sessionId = mJSonObj.getInt("session_id");
//
//                                Intent i = new Intent(mContext, StartBidActivityNew.class);
//                                i.putExtra("isFromFindDriver", true);
//                                i.putExtra("sessionId", sessionId);
//                                i.putExtra("drop_location_address", Preferences.get(mContext,Preferences.KEY_DESTINATION_NAME) + "");
//                                i.putExtra("ride_distance", mRegionObj.getRideDistance()+"");
//                                i.putExtra("latitude", sourceLatitude);
//                                i.putExtra("op_drop_latitude", destinationLatitude);
//                                i.putExtra("pickup_location_address", Preferences.get(mContext,Preferences.KEY_SOURCE_NAME) + "");
//                                i.putExtra("promo_to_apply", "-1");
//                                i.putExtra("ride_time", mRegionObj.getRideTime()+"");
//                                i.putExtra("driver_eta_time", mRegionObj.getNearestDriverEta()+"");
//                                i.putExtra("op_drop_longitude", destinationLongitude);
//                                i.putExtra("longitude", sourceLongitude );
//                                i.putExtra("maxFare", ((double) mRegionObj.getMaxFare()) );
//                                i.putExtra("minFare", ((double) mRegionObj.getMinFare()) );
//                                i.putExtra("enteredAmount", enteredAmount );
//                                i.putExtra("fare_interval", mRegionObj.getFareInterval() );
//                                i.putExtra("mainFare", regionObj.getFare()+"" );
//                                i.putExtra("currency", mCurrency);
//                                i.putExtra("region_id", mRegionObj.getRegionId());
//                                if(mRegionObj.getBidding_structure() != null && !mRegionObj.getBidding_structure().equals("")){
//                                    i.putExtra("bidding_structure", mRegionObj.getBidding_structure());
//                                }
//
//                                startActivity(i);
//                                finish();
//                                // bottomSheetDialog.dismiss();
//
//                            }else if (jObj.getInt("flag") == 426) {
//                                buttonConfirmRequest.setVisibility(View.VISIBLE);
//                                tvLoading.setVisibility(View.GONE);
//                                pdLoading_view.setVisibility(View.GONE);
//                                Intent in = new Intent();
//                                in.putExtra("msg",jObj.getString("message")+"");
//                                setResult(1001,in);
//                                finish();
//                                //lowWalletDialog(jObj.getString("message"));
//                            }
//                            else if(jObj.getInt("flag")== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                    jObj.getInt("flag")==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
//
//                                com.inride.client.core.util.Utils.logoutUser(mContext, OfferYourFareActivity.this);
//                            }
//                            else if(jObj.getInt("flag")== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
//                                buttonConfirmRequest.setVisibility(View.VISIBLE);
//                                tvLoading.setVisibility(View.GONE);
//                                pdLoading_view.setVisibility(View.GONE);
//                                if (!isDialodShow()){
//                                    somethingWentWrongDialog();
//                                }
//
//                            }
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        buttonConfirmRequest.setVisibility(View.VISIBLE);
//                        tvLoading.setVisibility(View.GONE);
//                        pdLoading_view.setVisibility(View.GONE);
//                        t.printStackTrace();
//                        if (!isDialodShow()){
//                            somethingWentWrongDialog();
//                        }
//
//                    }
//                });
//            } catch (Exception e) {
//                buttonConfirmRequest.setVisibility(View.VISIBLE);
//                tvLoading.setVisibility(View.GONE);
//                pdLoading_view.setVisibility(View.GONE);
//                e.printStackTrace();
//                if (!isDialodShow()){
//                    somethingWentWrongDialog();
//                }
//
//            }
//        }
//    }
//
//    @Override
//    public void onInternetStateChange(Boolean status) {
//        if (status){
//
//        }else{
//
//        }
//    }
//
//    @Override
//    public void onStart() {
//        super.onStart();
//        String blackListApi = Preferences.get(mContext,Preferences.KEY_BLACKLIST_API);
//        if(blackListApi.contains("isIn_ride")){
//            checkDriveStatusTimerStart();
//        }
//    }
//
//    @Override
//    public void onStop() {
//        super.onStop();
//        cancelDriveStatusETATime();
//    }
//
//
//    Timer checkDriveStatusTimer;
//    TimerTask checkDriveStatusTimerTaskETA;
//    public void checkDriveStatusTimerStart() {
//        String timer = Preferences.get(mContext, Preferences.KEY_CUSTOMER_LOCATION_TIMER);
//        int initialTimer = Integer.valueOf(timer);
//        try {
//            checkDriveStatusTimer = new Timer();
//            checkDriveStatusTimerTaskETA = new TimerTask() {
//                @Override
//                public void run() {
//                    try {
//                        callCheckStatus();
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
//                }
//            };
//            checkDriveStatusTimer.scheduleAtFixedRate(checkDriveStatusTimerTaskETA, initialTimer, initialTimer);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    public void cancelDriveStatusETATime() {
//        try {
//            if (checkDriveStatusTimerTaskETA != null) {
//                checkDriveStatusTimerTaskETA.cancel();
//                checkDriveStatusTimerTaskETA = null;
//            }
//            if (checkDriveStatusTimer != null) {
//                checkDriveStatusTimer.cancel();
//                checkDriveStatusTimer.purge();
//                checkDriveStatusTimer = null;
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    private void callCheckStatus()  {
//        Log.w("callCheckStatusAPI", "callCheckStatus");
//
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("latitude", Preferences.get(mContext, Preferences.KEY_LATITUDE) + "");
//                params.put("longitude", Preferences.get(mContext, Preferences.KEY_LONGITUDE) + "");
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-Prams", "" + new JSONObject(params));
//
//                Call<IsInRideModel> resultCall = apiInterface.isInRide(params);
//                resultCall.enqueue(new Callback<IsInRideModel>() {
//                    @Override
//                    public void onResponse(Call<IsInRideModel> call, Response<IsInRideModel> response) {
//                        try {
//                            if (response.body().getFlag() == 200) {
//                                if(response.body().getData().getIsInRide()){
//                                    callApiLoginAccessToken();
//                                }
//                            } else if (response.body().getFlag() == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                    response.body().getFlag() == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()) {
//
//                                com.inride.client.core.util.Utils.logoutUser(mContext, OfferYourFareActivity.this);
//                            } else if (response.body().getFlag() == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
//                                if (!isDialodShow()) {
//                                    somethingWentWrongDialog();
//                                }
//                            }
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<IsInRideModel> call, Throwable t) {
//                        t.printStackTrace();
//                        if (!isDialodShow()){
//                            somethingWentWrongDialog();
//                        }
//
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    private void callApiLoginAccessToken() {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                // DialogPopup.showLoadingDialog(activity, getString(R.string.loading));
//                HashMap<String, String> params = new HashMap<>();
//                String lat =  Preferences.get(this, Preferences.KEY_LATITUDE);
//                String longt =   Preferences.get(this, Preferences.KEY_LONGITUDE);
//                params.put("access_token", Preferences.get(mContext,Preferences.ACCESS_TOKEN));
//                params.put("device_name", MyApplication.getInstance().deviceName());
//                params.put("os_version", MyApplication.getInstance().osVersion());
//                params.put("country", MyApplication.getInstance().country());
//                params.put("latitude", "" + lat);
//                params.put("longitude", "" + longt);
//                // params.put("client_id", Config.getAutosClientId());
//                params.put("login_type", "0");
//                //   params.put("reg_wallet_type", String.valueOf(linkedWallet));
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("OTPparams", "" + new JSONObject(params));
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                Call<RideStatusResponse> resultCall = apiInterface.getUserCurrentStatus(params);
//                resultCall.enqueue(new Callback<RideStatusResponse>() {
//                    @Override
//                    public void onResponse(Call<RideStatusResponse> call, Response<RideStatusResponse> response) {
//                        if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == response.body().getFlag()) {
//
//                            Gson gson = new Gson();
//                            String successResponse = gson.toJson(response.body());
//                            Preferences.save(mContext,Preferences.LAST_RIDE_DATA,"");
//                            if(response.body().getLastEngagementInfo()!= null &&
//                                    (response.body().getFlag() == 132 || response.body().getFlag() == 105) ){
//                                LastEngagementInfo lastEngagementInfo = response.body().getLastEngagementInfo().get(0);
//                                String mLastEngagmentData = gson.toJson(lastEngagementInfo);
//
//                                if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.getStatus() ||
//                                        EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.getStatus() ||
//                                        EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.getStatus() ||
//                                        EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.getStatus()) {
//
//                                    Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,mLastEngagmentData);
//                                    Intent i  = new Intent(mContext,ArrvingDriverActivity.class);
//                                    i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                                    startActivity(i);
//                                }else{
//
//                                    Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
//                                    new Handler().postDelayed(() -> {
//                                        Intent intent = new Intent(mContext, HomeActivityNew.class);
//                                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                                        startActivity(intent);
//
//                                    },1000);
//                                }
//                            }
//                            else if(response.body()!= null &&
//                                    response.body().getFlag() == 134){
//
//
//                                Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
//                                LastRide lastRide = response.body().getLastRide();
//                                String mLastRideData = gson.toJson(lastRide);
//                                Preferences.save(mContext,Preferences.LAST_RIDE_DATA,mLastRideData);
//
//                                ArrvingDriverActivity.cancelETATime();
//                                Intent intent = new Intent(mContext, RatingScreenActivityNew.class);
//                                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                                startActivity(intent);
//
//                            }
//                            else{
//
//                                Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
//                                new Handler().postDelayed(() -> {
//                                    Intent intent = new Intent(mContext, HomeActivityNew.class);
//                                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                                    startActivity(intent);
//                                },1000);
//                            }
//
//                        }
//                        else if(response.body()!= null &&
//                                response.body().getFlag() == 134){
//
//                            Gson gson = new Gson();
//                            Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
//                            LastRide lastRide = response.body().getLastRide();
//                            String mLastRideData = gson.toJson(lastRide);
//                            Preferences.save(mContext,Preferences.LAST_RIDE_DATA,mLastRideData);
//                            ArrvingDriverActivity.cancelETATime();
//                            Intent intent = new Intent(mContext, RatingScreenActivityNew.class);
//                            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                            startActivity(intent);
//
//                        }
//                        else if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == (response.body() != null ? response.body().getFlag() : null)){
//                            Gson gson = new Gson();
//                            if(Preferences.get(mContext,Preferences.ENCRYPTION_URLS).contains("get_current_user_status")){
//                                String decryptedData = EncryptionUtils.decrypt(response.body().getEncryptData());
//                                RideStatusResponse mDataResponse = gson.fromJson(decryptedData, RideStatusResponse.class);
//                                Log.e("EVI===",decryptedData+"");
//                                decryptedDataGetCurrentUserStatus(mDataResponse);
//                                //response.body().setData(mDataResponse);
//                            }
//                        }
//                        else if(response.body().getFlag()==101 || response.body().getFlag()==401){
//
//                            Toast.makeText(mContext, response.body().getError(), Toast.LENGTH_SHORT).show();
//                            Intent intent = new Intent(mContext, ChooseLoginActivityNew.class);
//                            intent.putExtra("no_anim", "yes");
//                            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                            mContext.startActivity(intent);
//                        }
//                    }
//                    @Override
//                    public void onFailure(Call<RideStatusResponse> call, Throwable t) {
//                        t.printStackTrace();
//                        //	Toast.makeText(mContext,  getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
//                    }
//                });
//            }
//            catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    @Override
//    protected void onResume() {
//        super.onResume();
//        getWalletBalance();
//        callApiLoginAccessToken();
//    }
//
//    public void decryptedDataGetCurrentUserStatus(RideStatusResponse mDataResponse){
//        if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == mDataResponse.getFlag()) {
//
//            Gson gson = new Gson();
//            Preferences.save(mContext,Preferences.LAST_RIDE_DATA,"");
//            if(mDataResponse.getLastEngagementInfo()!= null &&
//                    (mDataResponse.getFlag() == 132 || mDataResponse.getFlag() == 105) ){
//                LastEngagementInfo lastEngagementInfo = mDataResponse.getLastEngagementInfo().get(0);
//                String mLastEngagmentData = gson.toJson(lastEngagementInfo);
//
//                if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.getStatus() ||
//                        EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.getStatus() ||
//                        EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.getStatus() ||
//                        EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.getStatus()) {
//
//                    Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,mLastEngagmentData);
//                    Intent i  = new Intent(mContext,ArrvingDriverActivity.class);
//                    i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                    startActivity(i);
//                }else{
//
//                    Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
//                    new Handler().postDelayed(() -> {
//                        Intent intent = new Intent(mContext, HomeActivityNew.class);
//                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                        startActivity(intent);
//
//                    },1000);
//                }
//            }
//            else if(mDataResponse!= null &&
//                    mDataResponse.getFlag() == 134){
//
//
//                Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
//                LastRide lastRide = mDataResponse.getLastRide();
//                String mLastRideData = gson.toJson(lastRide);
//                Preferences.save(mContext,Preferences.LAST_RIDE_DATA,mLastRideData);
//
//                ArrvingDriverActivity.cancelETATime();
//                Intent intent = new Intent(mContext, RatingScreenActivityNew.class);
//                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                startActivity(intent);
//
//            }
//            else{
//
//                Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
//                new Handler().postDelayed(() -> {
//                    Intent intent = new Intent(mContext, HomeActivityNew.class);
//                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                    startActivity(intent);
//                },1000);
//            }
//
//        }
//        else if(mDataResponse!= null &&
//                mDataResponse.getFlag() == 134){
//
//            Gson gson = new Gson();
//            Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
//            LastRide lastRide = mDataResponse.getLastRide();
//            String mLastRideData = gson.toJson(lastRide);
//            Preferences.save(mContext,Preferences.LAST_RIDE_DATA,mLastRideData);
//            ArrvingDriverActivity.cancelETATime();
//            Intent intent = new Intent(mContext, RatingScreenActivityNew.class);
//            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//            startActivity(intent);
//
//        }
//        else if(mDataResponse.getFlag()==101 || mDataResponse.getFlag()==401){
//
//            Toast.makeText(mContext, mDataResponse.getError(), Toast.LENGTH_SHORT).show();
//            Intent intent = new Intent(mContext,ChooseLoginActivityNew.class);
//            intent.putExtra("no_anim", "yes");
//            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//            mContext.startActivity(intent);
//        }
//    }
//
//
//    public void getWalletBalance(){
//        if(MyApplication.getInstance().isOnline()) {
//            ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//            String access_token =    Preferences.get(mContext, Preferences.ACCESS_TOKEN);
//            HashMap<String, String> params = new HashMap<>();
//            params.put("access_token", access_token);
//            params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE));
//            params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE));
//            new HomeUtil().putDefaultParams(params);
//            Call<JsonObject> resultCall = apiInterface.fetchWalletBalance(params);
//            resultCall.enqueue(new Callback<JsonObject>() {
//                @Override
//                public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                    try {
//                        JSONObject jObj = new JSONObject(response.body().toString());
//                        if (jObj != null) {
//                            int flag = jObj.optInt("flag", ApiResponseFlags.SUCCESS_FLAG.getOrdinal());
//
//                            if(flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal()){
//                                JSONObject jObjData = jObj.getJSONObject("data");
//                                double walletBalance = jObjData.getDouble("wallet_balace");
//                                float walletBalanceFloat = (float) walletBalance;
//                                Preferences.saveFloat(mContext,Preferences.WALLET_BALANCE,walletBalanceFloat);
//                            }
//                        }
//
//                    } catch (Exception exception) {
//                        exception.printStackTrace();
//                    }
//                }
//
//                @Override
//                public void onFailure(Call<JsonObject> call, Throwable t) {
//                }
//            });
//        }
//    }
//
//
//
//}