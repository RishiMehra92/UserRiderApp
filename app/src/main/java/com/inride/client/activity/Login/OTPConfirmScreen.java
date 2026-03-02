package com.inride.client.activity.Login;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.gson.Gson;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

import com.inride.client.HomeUtil;
import com.inride.client.LocaleHelper;
import com.inride.client.Models.EngagementStatus;
import com.inride.client.Models.LoginResponse;
import com.inride.client.Models.verifyOTP.Datum;
import com.inride.client.Models.verifyOTP.LastEngagementInfo;
import com.inride.client.Models.verifyOTP.LastRide;
import com.inride.client.Models.verifyOTP.MORE_OFFER;
import com.inride.client.Models.verifyOTP.MapPriority;
import com.inride.client.Models.verifyOTP.PromoSetting;
import com.inride.client.Models.verifyOTP.ReverseApiPriority;
import com.inride.client.Models.verifyOTP.SESSION_TEXT;
import com.inride.client.Models.verifyOTP.VerifyOTPResponse;
import com.inride.client.R;
import com.inride.client.Utils.EncryptionUtils;
import com.inride.client.Utils.MyApplication;
import com.inride.client.Utils.UniqueIMEIID;
import com.inride.client.Utils.Utils;
import com.inride.client.activity.ArrvingDriverActivity;
import com.inride.client.activity.BaseActivity;
import com.inride.client.presentation.home.HomeActivity;
import com.inride.client.activity.RatingScreenActivity;
import com.inride.client.activity.Signup.SignupNameActivity;
import com.inride.client.activity.SplashScreenActivity;
import com.inride.client.common.Preferences;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.retrofit.ApiResponseFlags;
import com.inride.client.retrofit.Constants;
import com.inride.client.socketcode.WebSocketManager;
import com.sip.app.EventManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OTPConfirmScreen extends BaseActivity {
    private PinEditTextLayout pinEditTextLayout;
    private LinearLayout llEditText;
    private ProgressDialog missedCallDialog;
    LottieAnimationView pdLoading;
    private String signupBy = "", email = "", password = "", countryCode = "",phoneOnly = "",mobNumber = "";
    RelativeLayout   rlOTPTimer;
    private ApiInterface apiInterface;
    RelativeLayout rr_backView;
    private Handler handler = new Handler();
    private TextView tvResendCode, tvCallMe;
    TextView textViewOtpNumber, tvOtpPhoneNumber;
    TextView textViewCounter;
    Context mContext =  this;
    TextView tvError,tvEditPhoneNumber;
    TextView tvToolbarTitle;

    FirebaseAnalytics analytics;
    @Override
    protected void onNewIntent(Intent intent) {
        retrieveOTPFromSMS(intent);
        super.onNewIntent(intent);
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otpconfirm_screen);
        MyApplication.getInstance().setmActivity(this);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        analytics  = FirebaseAnalytics.getInstance(this);

        email = getIntent().getStringExtra("email");
        phoneOnly = getIntent().getStringExtra("phoneOnly");
        mobNumber = getIntent().getStringExtra("mobNumber");
        if (getIntent().hasExtra(Constants.KEY_COUNTRY_CODE)) {
            countryCode = getIntent().getStringExtra(Constants.KEY_COUNTRY_CODE);
        }

        init();
        clickView();

        try {
            Uri data = getIntent().getData();
            String host = "app";
            Gson gson = new Gson();

            if (data != null && data.getHost().equalsIgnoreCase(host)) {
                String otp = data.getQueryParameter("otp");
                textViewOtpNumber.setText(countryCode+"  "+mobNumber);
                //  tvOtpPhoneNumber.setText(email);
                if (otp != null && !"".equalsIgnoreCase(otp)) {
                    pinEditTextLayout.setOTPDirectly(otp);
                }
            } else {
                textViewOtpNumber.setText(countryCode+"  "+mobNumber);
                //tvOtpPhoneNumber.setText(email);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        final String[] token = {""};
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(new OnCompleteListener<String>() {
            @Override
            public void onComplete(@NonNull Task<String> task) {
                if (task.isComplete()) {
                    try{
                        token[0] = task.getResult();
                        Log.e("AppConstants", "onComplete: new Token got: " + token[0]);
                        Preferences.save(mContext, Preferences.KEY_DEVICE_TOKEN, token[0]);
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                }
            }
        });

        textViewCounter.setText("0:60");
        startOTPTimer();

    }

    private void init(){
        tvError = (TextView) findViewById(R.id.tvError);
        tvEditPhoneNumber = (TextView) findViewById(R.id.tvEditPhoneNumber);
        textViewCounter = (TextView) findViewById(R.id.textViewCounter);
        rr_backView = (RelativeLayout) findViewById(R.id.rr_backView);
        rlOTPTimer = (RelativeLayout) findViewById(R.id.rlOTPTimer);
        pdLoading =  findViewById(R.id.pdLoading);
        llEditText = (LinearLayout) findViewById(R.id.llEditText);
        tvResendCode = (TextView) findViewById(R.id.tvResendCode);
        tvCallMe = (TextView) findViewById(R.id.tvCallMe);
        textViewOtpNumber = (TextView) findViewById(R.id.textViewOtpNumber);
        tvOtpPhoneNumber = (TextView) findViewById(R.id.tvOtpPhoneNumber);
        tvToolbarTitle =  findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.enter_code));

        startTimerForRetry();

    }

    private void clickView(){
        pinEditTextLayout = new PinEditTextLayout(llEditText, new PinEditTextLayout.Callback() {
            @Override
            public void onOTPComplete(String otp, EditText editText) {

                verifyClick(otp, editText);
            }
        });

        tvEditPhoneNumber.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });


        tvResendCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    if (missedCallDialog != null) {
                        missedCallDialog.dismiss();
                    }
                    apiGenerateLoginOtp(OTPConfirmScreen.this, email,countryCode);
                    startTimerForRetry();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });


    }
    private void apiGenerateLoginOtp(OTPConfirmScreen loginMobileActivity, String phoneNumber, String countryCodeSelected) {
        if(MyApplication.getInstance().isOnline()){

            try {
                // DialogPopup.showLoadingDialog(loginMobileActivity, getString(R.string.loading));
                HashMap<String, String> params = new HashMap<>();
                pdLoading.setVisibility(View.VISIBLE);
                String lat =  Preferences.get(this, Preferences.KEY_LATITUDE);
                String longt =   Preferences.get(this, Preferences.KEY_LONGITUDE);

                params.put("phone_no", phoneNumber);
                params.put(Constants.KEY_COUNTRY_CODE, countryCodeSelected);
                params.put("device_name", MyApplication.getInstance().deviceName());
                params.put("os_version", MyApplication.getInstance().osVersion());
                params.put("country", MyApplication.getInstance().country());
                params.put("latitude", "" +lat);
                params.put("longitude", "" +longt);
                params.put("login_type", "0");
                new HomeUtil().putDefaultParams(params);


                Log.i("SplashNewActivity", "generateLoginOtp param=" + new JSONObject(params));
                Call<LoginResponse> resultCall = apiInterface.generateLoginOtp(params);
                resultCall.enqueue(new Callback<LoginResponse>() {
                    @Override
                    public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                        pdLoading.setVisibility(View.GONE);
                        if (ApiResponseFlags.ACTION_COMPLETE.getOrdinal() == response.body().getFlag()) {
                            startOTPTimer();
                        }else{
                            Toast.makeText(loginMobileActivity,
                                    R.string.something_went_wrong, Toast.LENGTH_SHORT).show();

                        }

                    }
                    @Override
                    public void onFailure(Call<LoginResponse> call, Throwable t) {
                        t.printStackTrace();
                        pdLoading.setVisibility(View.GONE);
                        Toast.makeText(loginMobileActivity,  loginMobileActivity.getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    private Runnable runnableRetryBlock;
    private int secondsLeftForRetry = 30;

    private void startTimerForRetry() {
        if (runnableRetryBlock == null) {
            runnableRetryBlock = new Runnable() {
                @Override
                public void run() {
                    if (secondsLeftForRetry > 0) {
                        tvResendCode.setText(getString(R.string.resend_code_in, (secondsLeftForRetry > 9 ? "" : "0") + secondsLeftForRetry));
                        tvCallMe.setText(getString(R.string.call_me_in, (secondsLeftForRetry > 9 ? "0:" : "0:0") + secondsLeftForRetry));
                        tvResendCode.setEnabled(false);
                        tvCallMe.setEnabled(false);
                        secondsLeftForRetry--;
                        handler.postDelayed(runnableRetryBlock, 1000);
                    } else {
                        tvResendCode.setText(R.string.send);
                        tvCallMe.setText(R.string.call_me);
                        tvResendCode.setEnabled(true);
                        tvCallMe.setEnabled(true);
                        handler.removeCallbacks(runnableRetryBlock);
                    }
                }
            };
        }
        secondsLeftForRetry = 30;
        handler.post(runnableRetryBlock);
    }


    private void verifyClick(String otpCode, EditText editTextOTP) {
        if (otpCode.length() > 0) {
            if (missedCallDialog != null) {
                missedCallDialog.dismiss();
            }
            //Utils.hideKeyboard(this);
            apiLoginUsingOtp(OTPConfirmScreen.this, otpCode, email);

        } else {
            editTextOTP.requestFocus();
            editTextOTP.setError(getString(R.string.otp_cant_be_empty));
        }
    }

    private void retrieveOTPFromSMS(Intent intent) {
        try {
            String otp = "";
            if (intent.hasExtra("message")) {
                String message = intent.getStringExtra("message");
                otp = Utils.retrieveOTPFromSMS(message);
            } else if (intent.hasExtra(Constants.KEY_OTP)) {
                otp = intent.getStringExtra(Constants.KEY_OTP);
            }

            setOTPToEditText(otp);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setOTPToEditText(String otp) {
        if (Utils.checkIfOnlyDigits(otp)) {
            if (!"".equalsIgnoreCase(otp)) {
                pinEditTextLayout.setOTPDirectly(otp);
            }
        }
    }
    private void apiLoginUsingOtp(final Activity activity, String otp, final String phoneNumber) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                pdLoading.setVisibility(View.VISIBLE);

                // DialogPopup.showLoadingDialog(activity, getString(R.string.loading));
                HashMap<String, String> params = new HashMap<>();
                String lat =  Preferences.get(this, Preferences.KEY_LATITUDE);
                String longt =   Preferences.get(this, Preferences.KEY_LONGITUDE);
                params.put("phone_no", phoneNumber);
                params.put(Constants.KEY_COUNTRY_CODE, countryCode);
                params.put("device_token", Preferences.get(this,Preferences.KEY_DEVICE_TOKEN));
                params.put("device_name", MyApplication.getInstance().deviceName());
                params.put("os_version", MyApplication.getInstance().osVersion());
                params.put("country", MyApplication.getInstance().country());
                params.put("unique_device_id", UniqueIMEIID.getUniqueIMEIId(mContext));
                params.put("latitude", "" + lat);
                params.put("longitude", "" + longt);
                params.put("client_id", "EEBUOvQq7RRJBxJm");
                params.put("login_otp", otp);
                params.put("login_type", "0");
                //   params.put("reg_wallet_type", String.valueOf(linkedWallet));

                new HomeUtil().putDefaultParams(params);
                Log.i("OTPparams", "" + new JSONObject(params));

                Call<VerifyOTPResponse> resultCall = apiInterface.verifyOtp(params);
                resultCall.enqueue(new Callback<VerifyOTPResponse>() {
                    @Override
                    public void onResponse(Call<VerifyOTPResponse> call, Response<VerifyOTPResponse> response) {

                        if(response.body() != null && response.body().getFlag() != null){
                            if (ApiResponseFlags.SUCCESS_FLAG.getOrdinal() == response.body().getFlag()) {
                                Gson gson = new Gson();
                                String successResponse = gson.toJson(response.body());
                                Log.i("ResponseLogin - ", successResponse);
                                Utils.hideKeyboard(OTPConfirmScreen.this);

                                //aman language
                                if(Preferences.get(mContext,Preferences.ENCRYPTION_URLS).contains("verify_otp")){
                                    String decryptedData = EncryptionUtils.decrypt(response.body().getEncryptedData());
                                    Datum mDataResponse = gson.fromJson(decryptedData, Datum.class);
                                    response.body().setData(mDataResponse);
                                }else if(response.body().getData() == null){
                                    String decryptedData = EncryptionUtils.decrypt(response.body().getEncryptedData());
                                    Datum mDataResponse = gson.fromJson(decryptedData, Datum.class);
                                    response.body().setData(mDataResponse);
                                }


                                if(response.body().getData().getSession_timer()!= null){
                                    Preferences.save(mContext, Preferences.SESSION_TIMER,""+response.body().getData().getSession_timer());
                                }

                                int is_houry_ride_enabled = response.body().getData().getIs_houry_ride_enabled();
                                Preferences.saveInt(mContext, Preferences.KEY_IS_HOURLY_RIDE, is_houry_ride_enabled);


                                int is_wallet_enabled = response.body().getData().getIs_wallet_enabled();
                                Preferences.saveInt(mContext, Preferences.KEY_IS_WALLET_ENABLE, is_wallet_enabled);

                                if(is_wallet_enabled == 0){
                                    Preferences.save(mContext,Preferences.KEY_PAYMENT_PREFERENCE,"1");
                                }

                                String pay_tab = response.body().getData().getPay_tab();
                                Preferences.save(mContext, Preferences.KEY_PAY_TAB, pay_tab);

                                String google_key = response.body().getData().getGoogleKey();
                                Preferences.save(mContext, Preferences.KEY_GOOGLE_MAP_KEY,google_key);

                                Preferences.save(mContext, Preferences.KEY_PAYOUT_NOTE, response.body().getData().getPayout_note());
                                Preferences.save(mContext, Preferences.KEY_PAYOUT_ERROR, response.body().getData().getPayout_error_message());
                                Preferences.saveInt(mContext, Preferences.KEY_PAYOUT_MIN_AMT, response.body().getData().getMin_payout_amount());
                                Preferences.save(mContext, Preferences.KEY_PAYOUT_ERROR_LOW_WALLET, response.body().getData().getPayout_error_message_low_wallet());


                                String update_customer_ride_location_timer = response.body().getData().getUpdate_customer_ride_location_timer();
                                Preferences.save(mContext, Preferences.KEY_CUSTOMER_LOCATION_TIMER,update_customer_ride_location_timer);
                                Preferences.save(mContext, Preferences.KEY_SIP_SERVER,response.body().getData().getSip_server());
                                Preferences.save(mContext, Preferences.KEY_USER_ID, response.body().getData().getUserId());
                                Preferences.saveInt(mContext, Preferences.IS_NEW_PROMO, response.body().getData().getIs_new_promo());

                                String userid = Preferences.get(mContext,Preferences.KEY_USER_ID);
                                String domain = Preferences.get(mContext,Preferences.KEY_SIP_SERVER);
                                MyApplication.getInstance().setmActivity(OTPConfirmScreen.this);

                                LocalBroadcastManager.getInstance(mContext).registerReceiver(MyApplication.getInstance().mMessageReceiver,new IntentFilter(EventManager.BROADCAST_EVENT));
                                try {
                                    MyApplication.eventManager    = new EventManager(mContext , userid , userid , domain);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }

                                String blackListString = "";
                                for (String s : response.body().getData().getBlackListAPI())
                                {
                                    blackListString += s + ",";
                                }

                                if(response.body().getData().getLocale() != null && !response.body().getData().getLocale().equals("")){
                                    Preferences.save(mContext, Preferences.KEY_LANGUAGE, response.body().getData().getLocale());
                                }else{
                                    String current_deviceLanguage  = "";
                                    if(Preferences.get(mContext, Preferences.KEY_LANGUAGE).equals("")){
                                        current_deviceLanguage = LocaleHelper.getLanguage(MyApplication.getInstance());
                                    }else{
                                        current_deviceLanguage = Preferences.get(mContext, Preferences.KEY_LANGUAGE);
                                    }
                                    Preferences.save(mContext, Preferences.KEY_LANGUAGE, current_deviceLanguage);
                                }

                                ChangeLang();

                                Preferences.save(mContext, Preferences.KEY_BLACKLIST_API,blackListString);

                                if (response.body().getData().getMapPriority()!=null){
                                    ArrayList<MapPriority>mapPriorities = new ArrayList<>();
                                    mapPriorities = (ArrayList<MapPriority>) response.body().getData().getMapPriority();
                                    Gson gsonMap = new Gson();
                                    String mapPrioritiesJson = gsonMap.toJson(mapPriorities);
                                    Log.i("mapPrioritiesJson-", mapPrioritiesJson);
                                    Preferences.save(mContext, Preferences.KEY_MAP_SEQUANCE, mapPrioritiesJson);
                                }else {
                                    Preferences.save(mContext, Preferences.KEY_MAP_SEQUANCE, "");
                                }

                                if (response.body().getData().getAPP_TEXT() != null) {
                                    SESSION_TEXT session_text = response.body().getData().getAPP_TEXT().getSession_text();
                                    String mSessionText = gson.toJson(session_text);
                                    Log.i("mSessionText-", mSessionText);
                                    Preferences.save(mContext, Preferences.KEY_SESSION_TEXT, mSessionText);

                                    MORE_OFFER more_offer = response.body().getData().getAPP_TEXT().getMore_offer();
                                    String mMoreOffer = gson.toJson(more_offer);
                                    Log.i("mMoreOffer-", mMoreOffer);
                                    Preferences.save(mContext, Preferences.KEY_MORE_OFFER, mMoreOffer);


                                } else {
                                    Preferences.save(mContext, Preferences.KEY_MORE_OFFER, "");
                                }

                                if (response.body().getData().getPromo_code_setting() != null) {
                                    PromoSetting promoSetting = response.body().getData().getPromo_code_setting();
                                    String mPromoSetting = gson.toJson(promoSetting);
                                    Log.i("mPromoSetting-", mPromoSetting);
                                    Preferences.save(mContext, Preferences.KEY_PROMO_SETTING, mPromoSetting);
                                } else {
                                    Preferences.save(mContext, Preferences.KEY_PROMO_SETTING, "");
                                }

                                if (response.body().getData().getReverseApiPriority()!=null){
                                    ArrayList<ReverseApiPriority>reversePriorities = new ArrayList<>();
                                    reversePriorities = (ArrayList<ReverseApiPriority>) response.body().getData().getReverseApiPriority();
                                    Gson gsonMap = new Gson();
                                    String reverse = gsonMap.toJson(reversePriorities);
                                    Log.i("reversePrioritiesJson-", reverse);
                                    Preferences.save(mContext, Preferences.KEY_Reverse_SEQUANCE, reverse);
                                }else {
                                    Preferences.save(mContext, Preferences.KEY_Reverse_SEQUANCE, "");
                                }

                                if (response.body().getData().getSearchPriority() != null) {
                                    ArrayList<ReverseApiPriority> searchPriority = new ArrayList<>();
                                    searchPriority = (ArrayList<ReverseApiPriority>) response.body().getData().getSearchPriority();
                                    Gson gsonMap = new Gson();
                                    String searchPrority = gsonMap.toJson(searchPriority);
                                    Log.i("searchPriority-", searchPrority);
                                    Preferences.save(mContext, Preferences.KEY_SEARCH_SEQUANCE, searchPrority);
                                } else {
                                    Preferences.save(mContext, Preferences.KEY_SEARCH_SEQUANCE, "");
                                }

                                if (response.body().getData().getIs_new_user() != null && response.body().getData().getIs_new_user()) {
                                    Intent intent = new Intent(mContext, SignupNameActivity.class);
                                    intent.putExtra("phoneNumber",response.body().getData().getPhoneNo());
                                    intent.putExtra("countryCode",response.body().getData().getCountryCode()+"");
                                    mContext.startActivity(intent);
                                    finish();

                                    //Aman Click event testing
                                    Bundle bundle =  new Bundle();
                                    bundle.putString("screen","Registration Screen");
                                    bundle.putString("event","Registration Click");
                                    analytics.logEvent("Customer_registration_step1",bundle);

                                }else{
                                    String emailVerify = String.valueOf(response.body().getData().getEmailVerificationStatus());
                                    String userImage = "";
                                    if (response.body().getData().getUserImage() != null) {
                                        userImage = response.body().getData().getUserImage();
                                    }
                                    String usreName = response.body().getData().getUserName();
                                    String usreEmail = response.body().getData().getUserEmail();

                                    String accessToken = response.body().getData().getAccessToken();

                                    String userPhone = response.body().getData().getPhoneNo();

                                    //Preferences.save(mContext, Constants.Map_Key, google_key);
                                    //Preferences.save(mContext, Constants.cityID, String.valueOf(cityID));
                                    Preferences.save(mContext, Constants.Is_login, "1");
                                    Preferences.saveBool(mContext, Preferences.KEY_IS_SOCKET, response.body().getData().getIs_socket());
                                    Preferences.save(mContext, Preferences.KEY_INVITE_MESSAGE, response.body().getData().getInvite_message());
                                    //Preferences.saveInt(mContext, Preferences.KEY_GENDER,response.body().getAutos().getGender());
                                    Preferences.save(mContext, Preferences.USER_IMAGE, userImage);
                                    Preferences.save(mContext, Preferences.USER_NAME, usreName);
                                    Preferences.save(mContext, Preferences.USER_EMAIL, usreEmail);
                                    Preferences.save(mContext, Preferences.ACCESS_TOKEN, accessToken);
                                    Preferences.save(mContext, Preferences.USER_PHONE, userPhone);
                                    Preferences.save(mContext, Preferences.EmailVerify, emailVerify);
                                    // Preferences.save(mContext, Preferences.CusetomerSupportNumber,supportNumber);
                                    Preferences.save(OTPConfirmScreen.this, Preferences.USER_IMAGE, userImage);
                                    Preferences.save(mContext, Preferences.KEY_USER_ID,response.body().getData().getUserId());

                                    Gson gzson = new Gson();
                                    String json = gzson.toJson(response.body());
                                    Preferences.save(OTPConfirmScreen.this, Preferences.LOGIN_RESPONSE, json);

                                    if(response.body().getData().getPopupData()!= null){
                                        Preferences.save(mContext, Preferences.POPUP_URL,response.body().getData().getPopupData().getPopupUrl());
                                        if(response.body().getData().getPopupData().getGotoUrl()!= null){
                                            Preferences.save(mContext, Preferences.GOTO_URL,response.body().getData().getPopupData().getGotoUrl());
                                        }else{
                                            Preferences.save(mContext, Preferences.GOTO_URL,"");
                                        }
                                    }else{
                                        Preferences.save(mContext, Preferences.GOTO_URL,"");
                                        Preferences.save(mContext, Preferences.POPUP_URL,"");
                                    }

                                    Preferences.save(mContext,Preferences.LAST_RIDE_DATA,"");
                                    if(response.body().getData().getUserCurrentStatus()!= null &&
                                            response.body().getData().getUserCurrentStatus().getFlag() == 132){
                                        LastEngagementInfo lastEngagementInfo = response.body().getData().getUserCurrentStatus().getLastEngagementInfo().get(0);
                                        String mLastEngagmentData = gson.toJson(lastEngagementInfo);

                                        if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.getStatus() ||
                                                EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.getStatus() ||
                                                EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.getStatus() ||
                                                EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.getStatus()) {
                                            Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,mLastEngagmentData);
                                            Intent i  = new Intent(mContext, ArrvingDriverActivity.class);
                                            startActivity(i);
                                            finishAffinity();
                                        }else{

                                            Bundle bundle =  new Bundle();
                                            bundle.putString("driverId",response.body().getData().getUserId().toString());
                                            bundle.putString("screen","Login Screen");
                                            bundle.putString("event","Login Click");
                                            bundle.putString("status","Successful Login");
                                            analytics.logEvent("Customer_login",bundle);

                                            Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
                                            new Handler().postDelayed(() -> {
                                                Intent intent = new Intent(mContext, HomeActivity.class);
                                                startActivity(intent);
                                                finishAffinity();
                                                overridePendingTransition(R.anim.left_in, R.anim.left_out);
                                            },1000);
                                        }
                                    }else if(response.body().getData().getUserCurrentStatus()!= null &&
                                            response.body().getData().getUserCurrentStatus().getFlag() == 134){

                                        Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
                                        LastRide lastRide = response.body().getData().getUserCurrentStatus().getLastRide();
                                        String mLastRideData = gson.toJson(lastRide);
                                        Preferences.save(mContext,Preferences.LAST_RIDE_DATA,mLastRideData);

                                        Intent intent = new Intent(mContext, RatingScreenActivity.class);
                                        startActivity(intent);
                                        finishAffinity();

                                    }else{
                                        Bundle bundle =  new Bundle();
                                        bundle.putString("driverId",response.body().getData().getUserId().toString());

                                        bundle.putString("screen","Login Screen");
                                        bundle.putString("event","Login Click");
                                        bundle.putString("status","Successful Login");
                                        analytics.logEvent("Customer_login",bundle);

                                        Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
                                        new Handler().postDelayed(() -> {
                                            Intent intent = new Intent(mContext, HomeActivity.class);
                                            startActivity(intent);
                                            finishAffinity();
                                            overridePendingTransition(R.anim.left_in, R.anim.left_out);
                                        },1000);
                                    }
                                }


                            }
                            else if (ApiResponseFlags.DELETE_ACCOUNT.getOrdinal() == response.body().getFlag()){
                                tvError.setText(response.body().getMessage());
                                tvError.setVisibility(View.VISIBLE);
                                pinEditTextLayout.setError();
                                pdLoading.setVisibility(View.GONE);
                            }
                            else if(response.body().getFlag()==ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                                tvError.setText(response.body().getMessage());
                                tvError.setVisibility(View.VISIBLE);
                                pinEditTextLayout.setError();
                                pdLoading.setVisibility(View.GONE);
                            }
                            else {
                                tvError.setText(response.body().getMessage());
                                tvError.setVisibility(View.VISIBLE);
                                pinEditTextLayout.setError();
                                pdLoading.setVisibility(View.GONE);
                            }
                        }else{
                            pdLoading.setVisibility(View.GONE);
                            somethingWentWrongDialog();
                        }

                    }
                    @Override
                    public void onFailure(Call<VerifyOTPResponse> call, Throwable t) {
                        t.printStackTrace();
                        pdLoading.setVisibility(View.GONE);
                        somethingWentWrongDialog();

                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
                pdLoading.setVisibility(View.GONE);
                somethingWentWrongDialog();
            }
        }
    }

    private void startOTPTimer() {
        //TODO bhavin commented to remove OTP auto fill dialog
//        try {
//            long timerDuration = 60000;
//            if (getIntent().getIntExtra("show_timer", 0) == 1) {
//                setRlOTPTimerVisibility(View.VISIBLE);
//                CustomCountDownTimer customCountDownTimer = new CustomCountDownTimer(timerDuration, 5);
//                customCountDownTimer.start();
//                Utils.hideKeyboard(this);
//            } else {
//                throw new Exception();
//            }
//        } catch (Exception e) {
        setRlOTPTimerVisibility(View.GONE);
//        }
    }
    private void setRlOTPTimerVisibility(int visibility) {
        if (visibility == View.GONE) {
            pinEditTextLayout.tapOnEditText();
            rlOTPTimer.setVisibility(View.GONE);
        } else {
            rlOTPTimer.setVisibility(View.VISIBLE);
        }
    }

    public void setErrorRemove() {
        tvError.setVisibility(View.GONE);
    }
}