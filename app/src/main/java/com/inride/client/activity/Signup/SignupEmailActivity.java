package com.inride.client.activity.Signup;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.gson.Gson;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

import com.inride.client.HomeUtil;
import com.inride.client.LocaleHelper;
import com.inride.client.Models.verifyOTP.Datum;
import com.inride.client.Models.verifyOTP.MORE_OFFER;
import com.inride.client.Models.verifyOTP.MapPriority;
import com.inride.client.Models.verifyOTP.PromoSetting;
import com.inride.client.Models.verifyOTP.ReverseApiPriority;
import com.inride.client.Models.verifyOTP.SESSION_TEXT;
import com.inride.client.Models.verifyOTP.VerifyOTPResponse;
import com.inride.client.R;
import com.inride.client.Utils.EncryptionUtils;
import com.inride.client.Utils.MyApplication;
import com.inride.client.Utils.Utils;
import com.inride.client.activity.BaseActivity;
 import com.inride.client.presentation.home.HomeActivity;
import com.inride.client.activity.SplashScreenActivity;
import com.inride.client.common.Preferences;
import com.inride.client.mydialog.DialogPopup;
import com.inride.client.presentation.auth.login.ChooseLoginActivityNew;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.retrofit.ApiResponseFlags;
import com.inride.client.retrofit.Constants;
import com.sip.app.EventManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SignupEmailActivity extends BaseActivity {
    TextInputEditText etEmail;
    RelativeLayout rr_backView;
    Context mContext = this;
    TextView tvToolbarTitle;
    TextView btnContinue;
    RelativeLayout relEmail;
    ImageView imgCross;
    TextView tvWeSent,tvReferrealError;
    String fullname = "";
    LottieAnimationView pdLoading;
    public static final String AUTOS_CLIENT_ID = "EEBUOvQq7RRJBxJm";
    private ApiInterface apiInterface;
    String gender = "";
    String name = "";
    TextInputEditText etReferralCode;
    RelativeLayout relReferral;
    ImageView imgCrossReferral;

    String phoneNumber = "";
    String countryCode = "";
    FirebaseAnalytics analytics;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.layout_signup_email);
        fullname = getIntent().getStringExtra("fullname");
        name = getIntent().getStringExtra("fullname");
        gender = getIntent().getStringExtra("gender");
        phoneNumber = getIntent().getStringExtra("phoneNumber");
        countryCode = getIntent().getStringExtra("countryCode");
        init();
        analytics  = FirebaseAnalytics.getInstance(this);
        final String[] token = {""};
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(new OnCompleteListener<String>() {
            @Override
            public void onComplete(@NonNull Task<String> task) {
                try{
                    if (task.isComplete()) {
                        token[0] = task.getResult();
                        Log.e("AppConstants", "onComplete: new Token got: " + token[0]);
                        Preferences.save(mContext, Preferences.KEY_DEVICE_TOKEN, token[0]);
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
        });

    }

    private void init(){
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        relReferral =   findViewById(R.id.relReferral);
        pdLoading =   findViewById(R.id.pdLoading);
        tvReferrealError =   findViewById(R.id.tvReferrealError);
        tvWeSent =   findViewById(R.id.tvWeSent);
        etReferralCode = findViewById(R.id.etReferralCode);
        imgCross =   findViewById(R.id.imgCross);
        imgCrossReferral =   findViewById(R.id.imgCrossReferral);
        relEmail =   findViewById(R.id.relEmail);
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.enter_your_email));
        etEmail = findViewById(R.id.etEmail);
        etEmail.requestFocus();
        btnContinue =  findViewById(R.id.btnContinue);
        rr_backView = findViewById(R.id.rr_backView);
        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        imgCross.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                etEmail.setText("");
                tvWeSent.setVisibility(View.GONE);
                relEmail.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color) );
            }
        });

        imgCrossReferral.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                etReferralCode.setText("");
                tvReferrealError.setVisibility(View.GONE);
                relReferral.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color) );
            }
        });

        etReferralCode.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {

                if(s.toString().equals("")){
                    imgCrossReferral.setVisibility(View.GONE);
                }else{
                    tvReferrealError.setVisibility(View.GONE);
                    imgCrossReferral.setVisibility(View.VISIBLE);
                    relReferral.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color) );
                }
            }
        });

        etEmail.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if(s.toString().equals("")){
                    imgCross.setVisibility(View.GONE);
                }else{
                    tvWeSent.setVisibility(View.GONE);
                    imgCross.setVisibility(View.VISIBLE);
                    relEmail.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color) );
                }
            }
        });

        etEmail.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    imgCross.setVisibility(View.VISIBLE);
                    // code to execute when EditText loses focus
                    relEmail.setBackgroundDrawable(ContextCompat.getDrawable(SignupEmailActivity.this, R.drawable.bg_edittext_border_color) );
                    relReferral.setBackgroundDrawable(ContextCompat.getDrawable(SignupEmailActivity.this, R.drawable.bg_menu_item_color_f7_r) );
                }else {
                    imgCross.setVisibility(View.GONE);
                    relEmail.setBackgroundDrawable(ContextCompat.getDrawable(SignupEmailActivity.this, R.drawable.bg_menu_item_color_f7_r) );
                }
            }
        });

        relReferral.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    imgCrossReferral.setVisibility(View.VISIBLE);
                    // code to execute when EditText loses focus
                    relReferral.setBackgroundDrawable(ContextCompat.getDrawable(SignupEmailActivity.this, R.drawable.bg_edittext_border_color) );
                    relEmail.setBackgroundDrawable(ContextCompat.getDrawable(SignupEmailActivity.this, R.drawable.bg_menu_item_color_f7_r) );
                }else {
                    imgCrossReferral.setVisibility(View.GONE);
                    relReferral.setBackgroundDrawable(ContextCompat.getDrawable(SignupEmailActivity.this, R.drawable.bg_menu_item_color_f7_r) );

                }
            }
        });

        btnContinue.setOnClickListener(v -> {
            try {
                String mailID = etEmail.getText().toString().trim();
                boolean isMail = isValidEmail(mailID);
                if( TextUtils.isEmpty(mailID)){
                    relEmail.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color_red) );
                    tvWeSent.setVisibility(View.VISIBLE);
                }else if (!isMail){
                    tvWeSent.setVisibility(View.VISIBLE);
                    tvWeSent.setText(R.string.please_enter_valid_email_id);
                    relEmail.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color_red) );
                }else{

                    callApisignUp( name, etEmail.getText().toString().trim(), etReferralCode.getText().toString().trim());


                }

                Utils.hideSoftKeyboard(SignupEmailActivity.this, etEmail);

            } catch (Exception e) {
                e.printStackTrace();
            }
        });

    }


    public static boolean isValidEmail(CharSequence target) {
        return (!TextUtils.isEmpty(target) && Patterns.EMAIL_ADDRESS.matcher(target).matches());
    }
    public String getDeviceToken() {
        //  String deviceToken = Prefs.with(this).getString(Constants.SP_DEVICE_TOKEN, "not_found");
        String deviceToken = "not_found";
        if (deviceToken.equalsIgnoreCase("not_found")) {
//            deviceToken = FirebaseInstanceId.getInstance().getToken();
            deviceToken = FirebaseMessaging.getInstance().getToken().getResult();
            if (deviceToken == null) {
                deviceToken = "not_found";
            }
        }
        return deviceToken;
    }
    private void callApisignUp(final String updatedName, final String updatedEmail,
                               final String referralCode) {
        if(MyApplication.getInstance().isOnline()){

            pdLoading.setVisibility(View.VISIBLE);
            btnContinue.setVisibility(View.GONE);

            try {
                // DialogPopup.showLoadingDialog(loginMobileActivity, getString(R.string.loading));
                HashMap<String, String> params = new HashMap<>();

                params.put("client_id", AUTOS_CLIENT_ID);
                params.put("is_access_token_new", "1");
                params.put("signup_onboarding", "1");
                if(!TextUtils.isEmpty(updatedName)) {
                    params.put("user_name", updatedName);
                }
                if(!TextUtils.isEmpty(updatedEmail)) {
                    params.put("user_email", updatedEmail);
                }
                if(!TextUtils.isEmpty(referralCode)) {
                    params.put("referral_by", "");
                }
                params.put("gender", gender);
                if(!Preferences.get(mContext,Preferences.ACCESS_TOKEN).equals("")){
                    params.put("access_token", Preferences.get(mContext,Preferences.ACCESS_TOKEN));
                }else{
                    params.put("phone_no", phoneNumber);

                }

                params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE));
                params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE));
                params.put("country_code", countryCode);
                params.put("integrated", "1");
                //new
                params.put ("date_of_birth", "1993-12-07T00:00:00.000Z");
                params.put ("referral_code", referralCode);
                params.put ("country", "");
                params.put("device_name", MyApplication.getInstance().deviceName());
                params.put("device_token", Preferences.get(mContext,Preferences.KEY_DEVICE_TOKEN));
                params.put("unique_device_id", "322384d17b8fadd1");
                params.put("os_version", MyApplication.getInstance().osVersion());

                new HomeUtil().putDefaultParams(params);
                Log.i("Shubham", "check_profile_signup : SplashNewActivity params = " + params.toString());


                Log.i("SplashNewActivity", "generateLoginOtp param=" + new JSONObject(params));
                Call<VerifyOTPResponse> resultCall = apiInterface.callSignUpApi(params);
                resultCall.enqueue(new Callback<VerifyOTPResponse>() {
                    @Override
                    public void onResponse(Call<VerifyOTPResponse> call, Response<VerifyOTPResponse> response) {
                        pdLoading.setVisibility(View.GONE);
                        btnContinue.setVisibility(View.VISIBLE);
                        Gson gson = new Gson();
                        String successResponse = gson.toJson(response.body());
                        Log.i("successResponse", ""+successResponse);
                        try {
                            if (ApiResponseFlags.SUCCESS_FLAG.getOrdinal() == response.body().getFlag()) {

                                if(Preferences.get(mContext,Preferences.ENCRYPTION_URLS).contains("update_user_profile")){
                                    String decryptedData = EncryptionUtils.decrypt(response.body().getEncryptedData());
                                    Datum mDataResponse = gson.fromJson(decryptedData, Datum.class);
                                    response.body().setData(mDataResponse);
                                }


                                if(response.body().getData().getSession_timer()!= null){
                                    Preferences.save(mContext, Preferences.SESSION_TIMER,""+response.body().getData().getSession_timer());
                                }

                                if (response.body().getData().getMapPriority()!=null){
                                    ArrayList<MapPriority> mapPriorities = new ArrayList<>();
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


                                String google_key = response.body().getData().getGoogleKey();
                                Preferences.save(mContext, Preferences.KEY_GOOGLE_MAP_KEY,google_key);

                                int is_houry_ride_enabled = response.body().getData().getIs_houry_ride_enabled();
                                Preferences.saveInt(mContext, Preferences.KEY_IS_HOURLY_RIDE, is_houry_ride_enabled);

                                int is_wallet_enabled = response.body().getData().getIs_wallet_enabled();
                                Preferences.saveInt(mContext, Preferences.KEY_IS_WALLET_ENABLE, is_wallet_enabled);

                                String pay_tab = response.body().getData().getPay_tab();
                                Preferences.save(mContext, Preferences.KEY_PAY_TAB, pay_tab);

                                Preferences.save(mContext, Preferences.KEY_PAYOUT_NOTE, response.body().getData().getPayout_note());
                                Preferences.save(mContext, Preferences.KEY_PAYOUT_ERROR, response.body().getData().getPayout_error_message());
                                Preferences.saveInt(mContext, Preferences.KEY_PAYOUT_MIN_AMT, response.body().getData().getMin_payout_amount());
                                Preferences.save(mContext, Preferences.KEY_PAYOUT_ERROR_LOW_WALLET, response.body().getData().getPayout_error_message_low_wallet());




                                String update_customer_ride_location_timer = response.body().getData().getUpdate_customer_ride_location_timer();
                                Preferences.save(mContext, Preferences.KEY_CUSTOMER_LOCATION_TIMER,update_customer_ride_location_timer);
                                Preferences.save(mContext, Preferences.KEY_SIP_SERVER,response.body().getData().getSip_server());
                                Preferences.saveInt(mContext, Preferences.IS_NEW_PROMO, response.body().getData().getIs_new_promo());

                                String blackListString = "";
                                for (String s : response.body().getData().getBlackListAPI())
                                {
                                    blackListString += s + ",";
                                }

                                String Langguage  = Preferences.get(mContext,Preferences.KEY_LANGUAGE); // your language

                                Utils.hideKeyboard(SignupEmailActivity.this);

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
                                Preferences.save(mContext, Preferences.KEY_INVITE_MESSAGE, response.body().getData().getInvite_message());

                                Preferences.saveBool(mContext, Preferences.KEY_IS_SOCKET, response.body().getData().getIs_socket());
                                //Preferences.saveInt(mContext, Preferences.KEY_GENDER,response.body().getAutos().getGender());
                                Preferences.save(mContext, Preferences.USER_IMAGE, userImage);
                                Preferences.save(mContext, Preferences.USER_NAME, usreName);
                                Preferences.save(mContext, Preferences.USER_EMAIL, usreEmail);
                                Preferences.save(mContext, Preferences.ACCESS_TOKEN, accessToken);
                                Preferences.save(mContext, Preferences.USER_PHONE, userPhone);
                                Preferences.save(mContext, Preferences.EmailVerify, emailVerify);
                                // Preferences.save(mContext, Preferences.CusetomerSupportNumber,supportNumber);
                                Preferences.save(mContext, Preferences.USER_IMAGE, userImage);
                                Preferences.save(mContext, Preferences.KEY_USER_ID,response.body().getData().getUserId());
                                Gson dsds = new Gson();
                                String json = dsds.toJson(response.body());
                                Preferences.save(mContext, Preferences.LOGIN_RESPONSE, json);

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

                                if (response.body().getData().getIs_new_user()!=null &&  response.body().getData().getIs_new_user()) {
                                    Intent intent = new Intent(mContext, SignupNameActivity.class);
                                    mContext.startActivity(intent);
                                    finish();
                                } else {

                                    Bundle bundle =  new Bundle();
                                    bundle.putString("screen","SignupEmail Screen");
                                    bundle.putString("event","Final Signup Click");
                                    analytics.logEvent("Customer_registration_step_final",bundle);


                                    String referralCode = "";
                                    String referralTitle = "";
                                    String referralDescription = "";
                                    Gson getData = new Gson();
                                    String dataResponse = getData.toJson(response.body().getData());
                                    JSONObject jObj = new JSONObject(dataResponse);
                                    if (jObj.has("referral_code_used")){
                                        String referralcode = response.body().getData().getReferral_code_used();
                                        if (jObj.has("referral")) {
                                            referralCode = response.body().getData().getReferral_code_used();
                                            referralTitle =response.body().getData().getReferral().getTitle();
                                            referralDescription =response.body().getData().getReferral().getDescription();
                                        }
                                        if (referralcode!= ""){
                                            Intent intent = new Intent(mContext, HomeActivity.class);
                                            intent.putExtra("isFromSignup",true);
                                            intent.putExtra("referralCode",referralCode);
                                            intent.putExtra("referralTitle",referralTitle);
                                            intent.putExtra("referralDescription",referralDescription);
                                            startActivity(intent);
                                            finishAffinity();
                                        }else{
                                            Intent intent = new Intent(mContext, HomeActivity.class);
                                            startActivity(intent);
                                            finishAffinity();
                                        }

                                    }else{
                                        Intent intent = new Intent(mContext, HomeActivity.class);
                                        startActivity(intent);
                                        finishAffinity();
                                    }

                                }
                            }
                            else if (ApiResponseFlags.ACTION_FAILED_EMAIL.getOrdinal() == response.body().getFlag()){
                                relEmail.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color_red) );
                                tvWeSent.setVisibility(View.VISIBLE);
                                tvWeSent.setText(response.body().getMessage());
                            } else if (ApiResponseFlags.REFERREL_INVALID.getOrdinal() == response.body().getFlag()){
                                relReferral.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color_red) );
                                tvReferrealError.setVisibility(View.VISIBLE);
                                tvReferrealError.setText(response.body().getMessage());
                            }
                            else if(response.body().getFlag()==ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                                somethingWentWrongDialog();
                            }

                        } catch (Exception exception) {
                            exception.printStackTrace();
                            DialogPopup.dismissLoadingDialog();
                        }

                    }
                    @Override
                    public void onFailure(Call<VerifyOTPResponse> call, Throwable t) {
                        t.printStackTrace();
                        pdLoading.setVisibility(View.GONE);
                        btnContinue.setVisibility(View.VISIBLE);
                        somethingWentWrongDialog();
                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        } else
        {
            pdLoading.setVisibility(View.GONE);
            btnContinue.setVisibility(View.VISIBLE);
        }
    }

    private void callApiLoginAccessToken() {
        if (MyApplication.getInstance().isOnline()) {
            try {
                Utils.hideKeyboard(this);
                // DialogPopup.showLoadingDialog(activity, getString(R.string.loading));
                HashMap<String, String> params = new HashMap<>();
                String lat = Preferences.get(this, Preferences.KEY_LATITUDE);
                String longt = Preferences.get(this, Preferences.KEY_LONGITUDE);
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
                params.put("device_name", MyApplication.getInstance().deviceName());
                params.put("os_version", MyApplication.getInstance().osVersion());
                params.put("country", MyApplication.getInstance().country());
                params.put("latitude", "" + lat);
                params.put("longitude", "" + longt);
                // params.put("client_id", Config.getAutosClientId());
                params.put("login_type", "0");
                //   params.put("reg_wallet_type", String.valueOf(linkedWallet));

                new HomeUtil().putDefaultParams(params);
                Log.i("OTPparams", "" + new JSONObject(params));
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

                Call<VerifyOTPResponse> resultCall = apiInterface.loginUsingAccessToken(params);
                resultCall.enqueue(new Callback<VerifyOTPResponse>() {
                    @Override
                    public void onResponse(Call<VerifyOTPResponse> call, Response<VerifyOTPResponse> response) {
                        if (ApiResponseFlags.SUCCESS_FLAG.getOrdinal() == response.body().getFlag()) {

                            String emailVerify = String.valueOf(response.body().getData().getEmailVerificationStatus());
                            String userImage = "";
                            if(response.body().getData().getUserImage() != null){
                                userImage = response.body().getData().getUserImage();
                            }
                            String usreName = response.body().getData().getUserName();
                            String usreEmail = response.body().getData().getUserEmail();

                            String accessToken = response.body().getData().getAccessToken();

                            String userPhone = response.body().getData().getPhoneNo();

                            //Preferences.save(mContext, Constants.Map_Key, google_key);
                            //Preferences.save(mContext, Constants.cityID, String.valueOf(cityID));
                            Preferences.save(mContext, Constants.Is_login, "1");
                            Preferences.save(mContext, Preferences.KEY_INVITE_MESSAGE, response.body().getData().getInvite_message());

                            Preferences.saveBool(mContext, Preferences.KEY_IS_SOCKET, response.body().getData().getIs_socket());
                            //Preferences.saveInt(mContext, Preferences.KEY_GENDER,response.body().getAutos().getGender());
                            Preferences.save(mContext, Preferences.USER_IMAGE,userImage);
                            Preferences.save(mContext, Preferences.USER_NAME,usreName);
                            Preferences.save(mContext, Preferences.USER_EMAIL,usreEmail);
                            Preferences.save(mContext, Preferences.ACCESS_TOKEN,accessToken);
                            Preferences.save(mContext, Preferences.USER_PHONE,userPhone);
                            Preferences.save(mContext, Preferences.EmailVerify,emailVerify);
                            // Preferences.save(mContext, Preferences.CusetomerSupportNumber,supportNumber);
                            Preferences.save(mContext, Preferences.USER_IMAGE,userImage);
                            Preferences.save(mContext, Preferences.KEY_USER_ID,response.body().getData().getUserId());
                            Preferences.save(mContext, Preferences.KEY_SIP_SERVER,response.body().getData().getSip_server());
                            Preferences.saveInt(mContext, Preferences.IS_NEW_PROMO, response.body().getData().getIs_new_promo());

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

                            String userid = Preferences.get(mContext,Preferences.KEY_USER_ID);
                            String domain = Preferences.get(mContext,Preferences.KEY_SIP_SERVER);
                            MyApplication.getInstance().setmActivity(SignupEmailActivity.this);

                            LocalBroadcastManager.getInstance(mContext).registerReceiver(MyApplication.getInstance().mMessageReceiver,new IntentFilter(EventManager.BROADCAST_EVENT));
                            try {
                                MyApplication.eventManager    = new EventManager(mContext , userid , userid , domain);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                            ChangeLang();


                            Gson gson = new Gson();
                            String json = gson.toJson(response.body());
                            Preferences.save(mContext, Preferences.LOGIN_RESPONSE,json);

                            if (response.body().getData().getIs_new_user() != null && response.body().getData().getIs_new_user()) {

                                Utils.hideKeyboard(SignupEmailActivity.this);
                                Intent intent = new Intent(mContext, SignupNameActivity.class);
                                mContext.startActivity(intent);
                                finish();
                            }
                            else {
                                Intent intent = new Intent(mContext, HomeActivity.class);
                                startActivity(intent);
                                finishAffinity();
                            }
                        }
                        else if(response.body().getFlag()==ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                            somethingWentWrongDialog();
                        }
                        else {
                            Intent intent = new Intent(mContext, ChooseLoginActivityNew.class);
                            intent.putExtra("no_anim", "yes");
                            mContext.startActivity(intent);
                            finish();
                        }
                    }

                    @Override
                    public void onFailure(Call<VerifyOTPResponse> call, Throwable t) {
                        t.printStackTrace();
                        Intent intent = new Intent(mContext, ChooseLoginActivityNew.class);
                        intent.putExtra("no_anim", "yes");
                        mContext.startActivity(intent);
                        finish();
                        Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                Intent intent = new Intent(mContext, ChooseLoginActivityNew.class);
                intent.putExtra("no_anim", "yes");
                mContext.startActivity(intent);
                finish();
                e.printStackTrace();
            }
        }
    }




}