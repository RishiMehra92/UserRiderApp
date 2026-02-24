package com.inride.client.Account;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Activity;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.inride.client.activity.SessionExpiredActivity;
import com.inride.client.presentation.account.editaccount.EditAccountActivityNew;
import com.inride.client.presentation.auth.verifyemail.VerifyEmailActivityNew;
import com.makeramen.roundedimageview.RoundedImageView;
import com.squareup.picasso.Picasso;

import org.json.JSONObject;

import java.util.HashMap;

import com.inride.client.HomeUtil;
import com.inride.client.Models.LogouResponse;
import com.inride.client.Models.fetchaddress.FetchAddress;
import com.inride.client.Models.hometab.List;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.Utils.Utils;
import com.inride.client.activity.AddSavedPlaceActivity;
import com.inride.client.activity.BaseActivity;
import com.inride.client.activity.SplashScreenActivity;
import com.inride.client.adapters.AddedPlaceAdapter;
import com.inride.client.common.Preferences;
import com.inride.client.receiver.MyReceiver;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.retrofit.ApiResponseFlags;
import com.inride.client.retrofit.Constants;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AccountActivity extends BaseActivity {
    RoundedImageView roundedImageView;
    TextView txt_TextUserName;
    TextView et_TextEmail;
    TextView buttonVerify;
    RelativeLayout rr_logout,rr_delete;
    RelativeLayout rr_email_view,rr_proEdit;
    RelativeLayout rr_backView;
    private ApiInterface apiInterface;
    ProgressBar pdLoading;
    TextView imgEdit;
    ImageView imgVerified;
    Context mContext= this;
    TextView txt_TextUserMobile;
    RelativeLayout tvViewAll;
    LinearLayout llAddFavoriteLocation,llChangeLangugae;
    RecyclerView recyclerSavedPlace;
    TextView tvToolbarTitle;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_account);
        mReciever = new MyReceiver(this);
        broadcastIntent();
        apiInterface = ApiClient.getClient().create(ApiInterface.class);

        init();
        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

    }
    private void init(){
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.title_my_profile));
        llChangeLangugae =   findViewById(R.id.llChangeLangugae);
        recyclerSavedPlace =   findViewById(R.id.recyclerSavedPlace);
        recyclerSavedPlace.setLayoutManager(new LinearLayoutManager(this));
        tvViewAll =   findViewById(R.id.tvViewAll);
        llAddFavoriteLocation =   findViewById(R.id.llAddFavoriteLocation);
        roundedImageView =  (RoundedImageView)findViewById(R.id.nav_imageProfile);
        txt_TextUserMobile =  (TextView)findViewById(R.id.txt_TextUserMobile);
        txt_TextUserName =  (TextView)findViewById(R.id.txt_TextUserName);
        imgVerified =  (ImageView) findViewById(R.id.imgVerified);
        et_TextEmail =  (TextView)findViewById(R.id.et_TextEmail);
        buttonVerify =  (TextView)findViewById(R.id.buttonVerify);
        rr_logout =  (RelativeLayout) findViewById(R.id.rr_logout);
        rr_delete =  (RelativeLayout) findViewById(R.id.rr_delete);
        pdLoading = (ProgressBar) findViewById(R.id.pdLoading);
        imgEdit =  findViewById(R.id.imgEdit);
        imgEdit.setVisibility(View.VISIBLE);
        rr_email_view = (RelativeLayout) findViewById(R.id.rr_email_view);
        rr_backView = (RelativeLayout) findViewById(R.id.rr_backView);
        rr_proEdit = (RelativeLayout) findViewById(R.id.rr_proEdit);

        llChangeLangugae.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(mContext, ChangeLanguageActivity.class);
                startActivity(i);
            }
        });

        buttonVerify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(AccountActivity.this, VerifyEmailActivityNew.class));
                overridePendingTransition(R.anim.right_in, R.anim.right_out);
            }
        });

        txt_TextUserMobile.setText(Preferences.get(mContext,Preferences.USER_PHONE));
        llAddFavoriteLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(mContext, AddSavedPlaceActivity.class);
                startActivity(i);

            }
        });

        tvViewAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(mContext,SavedLocationActivity.class);
                startActivity(i);

            }
        });

        setProfileData();
        onClickView();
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
                   /* AlertDialog.Builder builder = new AlertDialog.Builder(mContext,AlertDialog.THEME_DEVICE_DEFAULT_LIGHT);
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



    private void onClickView(){
        rr_logout.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                dialoLogout();
            }
        });

        rr_delete.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                dialogDeleteAccount();
            }
        });

        imgEdit.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                startActivity(new Intent(AccountActivity.this, EditAccountActivityNew.class));
                overridePendingTransition(R.anim.right_in, R.anim.right_out);
            }
        }); rr_proEdit.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                startActivity(new Intent(AccountActivity.this, EditAccountActivityNew.class));
                overridePendingTransition(R.anim.right_in, R.anim.right_out);
            }
        });

        rr_email_view.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                startActivity(new Intent(AccountActivity.this, VerifyEmailActivityNew.class));
                overridePendingTransition(R.anim.right_in, R.anim.right_out);
            }
        });

    }
    public void setProfileData() {
        if(!Preferences.get(this,Preferences.EmailVerify).equals("")){
            int as = Integer.parseInt(Preferences.get(this,Preferences.EmailVerify));
            if (as==1){
                buttonVerify.setVisibility(View.GONE);
                imgVerified.setVisibility(View.VISIBLE);
            }
            else{
                buttonVerify.setVisibility(View.VISIBLE);
                imgVerified.setVisibility(View.GONE);
            }
            String userName =    Preferences.get(AccountActivity.this, Preferences.USER_NAME);

            String userEmail =    Preferences.get(AccountActivity.this, Preferences.USER_EMAIL);
            if(!TextUtils.isEmpty(userEmail)) {
                et_TextEmail.setText(userEmail);
            }
            if(!TextUtils.isEmpty(userName)) {
                txt_TextUserName.setVisibility(View.VISIBLE);
                txt_TextUserName.setText(userName);
            } else{
                txt_TextUserName.setVisibility(View.GONE);
            }

        }else{
            buttonVerify.setVisibility(View.VISIBLE);
            imgVerified.setVisibility(View.GONE);
        }

    }
    private void dialoLogout() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_user_logout);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        TextView btnBack = dialog.findViewById(R.id.btnBack);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        TextView brnCancel = dialog.findViewById(R.id.brnCancel);

        brnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                logoutAsync(AccountActivity.this);
            }
        });

        dialog.show();
    }

    private void logoutAsync(final Activity activity) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                String access_token =    Preferences.get(AccountActivity.this, Preferences.ACCESS_TOKEN);
                pdLoading.setVisibility(View.VISIBLE);
                Utils.hideKeyboard(AccountActivity.this);
                HashMap<String, String> params = new HashMap<>();
                params.put("client_id", "EEBUOvQq7RRJBxJm");
                params.put("access_token", access_token);
                params.put("is_access_token_new", "1");
                params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE));
                params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE));

                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
                new HomeUtil().putDefaultParams(params);
                Log.i("OTPparams", "" + new JSONObject(params));
                Call<LogouResponse> resultCall = apiInterface.logoutUser(params);
                resultCall.enqueue(new Callback<LogouResponse>() {
                    @Override
                    public void onResponse(Call<LogouResponse> call, Response<LogouResponse> response) {
                        pdLoading.setVisibility(View.GONE);

                        Gson gson = new Gson();
                        String successResponse = gson.toJson(response.body());
                        Log.i("OTPparams", "" + new JSONObject(params));
                        if (ApiResponseFlags.AUTH_LOGOUT_FAILURE.getOrdinal() == response.body().getFlag()) {
                            Toast.makeText(activity, "error", Toast.LENGTH_SHORT).show();

                            Preferences.clearPreference(AccountActivity.this);
                            Intent in = new Intent(AccountActivity.this, SplashScreenActivity.class);
                            startActivity(in);
                            finishAffinity();

                        }
                        else if(response.body().getFlag()== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                response.body().getFlag()==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                            com.inride.client.Utils.Utils.logoutUser(mContext, AccountActivity.this);

                        }
                        else if (ApiResponseFlags.AUTH_LOGOUT_SUCCESSFUL.getOrdinal() == response.body().getFlag()) {
                            Preferences.clearPreference(AccountActivity.this);
                            Intent in = new Intent(AccountActivity.this, SplashScreenActivity.class);
                            startActivity(in);
                            finishAffinity();
                        }
                        else if(response.body().getFlag()==ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                            somethingWentWrongDialog();
                        }

                    }
                    @Override
                    public void onFailure(Call<LogouResponse> call, Throwable t) {
                        // pdLoading.setVisibility(View.GONE);
                        somethingWentWrongDialog();
                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    private void dialogDeleteAccount() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_user_account_delete);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        TextView btnBack = dialog.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();

            }
        });

        TextView brnCancel = dialog.findViewById(R.id.brnCancel);

        brnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                DeleteUserAccount();
            }
        });

        dialog.show();

    }
    public void DeleteUserAccount() {
        if(MyApplication.getInstance().isOnline()) {

            pdLoading.setVisibility(View.VISIBLE);
            String access_token =    Preferences.get(AccountActivity.this, Preferences.ACCESS_TOKEN);

            HashMap<String, String> params = new HashMap<>();
            params.put("access_token", access_token);
            params.put("client_id", "EEBUOvQq7RRJBxJm");
            params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
            params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE));
            params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE));


            new HomeUtil().putDefaultParams(params);
            Call<LogouResponse> resultCall = apiInterface.DeleteAccount(params);
            resultCall.enqueue(new Callback<LogouResponse>() {
                @Override
                public void onResponse(Call<LogouResponse> call, Response<LogouResponse> response) {
                    try {
                        pdLoading.setVisibility(View.GONE);
                        Gson gson = new Gson();
                        String successResponse = gson.toJson(response.body());
                        Log.i("OTPparams", "" +successResponse);

                        if (ApiResponseFlags.ACTION_FAILED.getOrdinal() == response.body().getFlag()) {
                            Toast.makeText(AccountActivity.this, "Error", Toast.LENGTH_SHORT).show();
                        } else if (ApiResponseFlags.SUCCESS_FLAG.getOrdinal() == response.body().getFlag()) {
                            Preferences.clearPreference(AccountActivity.this);
                            Intent in = new Intent(AccountActivity.this, SplashScreenActivity.class);
                            startActivity(in);
                            finishAffinity();
                        } else {
                            Toast.makeText(AccountActivity.this,  AccountActivity.this.getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception exception) {
                        exception.printStackTrace();
                        Toast.makeText(AccountActivity.this,  AccountActivity.this.getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                    }
                }

                @Override
                public void onFailure(Call<LogouResponse> call, Throwable t) {
                    // pdLoading.setVisibility(View.GONE);
                    Toast.makeText(AccountActivity.this,  AccountActivity.this.getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                }
            });
        }


    }

    @Override
    protected void onResume() {
        super.onResume();
        reloadProfileAPI(this);
        //callFetchAddress();
        setLocalList();
    }

    public void setLocalList(){

        java.util.List<List> mSavedLocalList =  Utils.getSavedAddres(this);

        if(mSavedLocalList.size()>0){
            if(mSavedLocalList.size()>2){
                tvViewAll.setVisibility(View.VISIBLE);
            }else{
                tvViewAll.setVisibility(View.GONE);
            }
            llAddFavoriteLocation.setVisibility(View.GONE);
            recyclerSavedPlace.setVisibility(View.VISIBLE);

            AddedPlaceAdapter savedPlaceAdapter = new AddedPlaceAdapter(mContext, mSavedLocalList);
            recyclerSavedPlace.setAdapter(savedPlaceAdapter);

        }else{
            tvViewAll.setVisibility(View.GONE);
            llAddFavoriteLocation.setVisibility(View.VISIBLE);
            recyclerSavedPlace.setVisibility(View.GONE);

        }
    }

    public void callFetchAddress( ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

                HashMap<String, String> params = new HashMap<>();
                params.put("client_id", "EEBUOvQq7RRJBxJm");
                params.put("access_token", Preferences.get(mContext,Preferences.ACCESS_TOKEN));

                new HomeUtil().putDefaultParams(params);
                Log.i("FindADriver-Prams", "" + new JSONObject(params));

                Call<FetchAddress> resultCall = apiInterface.fetchUserAddressNew(params);
                resultCall.enqueue(new Callback<FetchAddress>() {
                    @Override
                    public void onResponse(Call<FetchAddress> call, Response<FetchAddress> response) {
                        try{
                             if(response.body().getFlag()==401||response.body().getFlag()==101){
                                logoutUser();
                            }else if(response.body().getFlag()==ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                                 somethingWentWrongDialog();
                             }else{
                                if(response.body().getFlag() == 200){

                                    if(response.body().getData().getSavedAddress().size()>0){
                                        if(response.body().getData().getSavedAddress().size()>2){
                                            tvViewAll.setVisibility(View.VISIBLE);
                                        }else{
                                            tvViewAll.setVisibility(View.GONE);
                                        }
                                        llAddFavoriteLocation.setVisibility(View.GONE);
                                        recyclerSavedPlace.setVisibility(View.VISIBLE);

                                        //AddedPlaceAdapter savedPlaceAdapter = new AddedPlaceAdapter(mContext, (ArrayList<SavedAddress>) response.body().getData().getSavedAddress());
                                        //recyclerSavedPlace.setAdapter(savedPlaceAdapter);

                                    }else{
                                        tvViewAll.setVisibility(View.GONE);
                                        llAddFavoriteLocation.setVisibility(View.VISIBLE);
                                        recyclerSavedPlace.setVisibility(View.GONE);

                                    }
                                }else if(response.body().getFlag()==401){
                                    logoutUser();
                                }
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                    @Override
                    public void onFailure(Call<FetchAddress> call, Throwable t) {
                        somethingWentWrongDialog();
                        t.printStackTrace();
                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    public void reloadProfileAPI(final Activity activity) {

        if (MyApplication.getInstance().isOnline()) {
            String access_token =    Preferences.get(AccountActivity.this, Preferences.ACCESS_TOKEN);
            HashMap<String, String> params = new HashMap<>();
            params.put(Constants.KEY_CLIENT_ID, "EEBUOvQq7RRJBxJm");
            params.put(Constants.KEY_ACCESS_TOKEN, access_token);
            params.put("is_access_token_new", "1");
            new HomeUtil().putDefaultParams(params);
            Call<ProfileModel> resultCall = apiInterface.reloadMyProfile(params);
            resultCall.enqueue(new Callback<ProfileModel>() {
                @Override
                public void onResponse(Call<ProfileModel> call, Response<ProfileModel> response) {
                    try {
                        Gson gson = new Gson();
                        String successResponse = gson.toJson(response.body());
                        JSONObject jObj = new JSONObject(successResponse);
                        int flag = jObj.getInt("flag");
                        if (ApiResponseFlags.PROFILE_INFORMATION.getOrdinal() == flag) {

                            String userName = jObj.getString("user_name");
                            String email = jObj.getString("user_email");
                            String phoneNo = jObj.getString("phone_no");
                            int emailVerificationStatus = jObj.getInt("email_verification_status");
                            String userImage = jObj.optString("user_image");

                            if(!"".equalsIgnoreCase(userImage)) {
                                Picasso.get()
                                        .load(userImage)
                                        .error(R.drawable.ic_driver)
                                        .placeholder(R.drawable.ic_driver)
                                        .into(roundedImageView);
                            }
                            else {
                                roundedImageView.setImageDrawable(ContextCompat.getDrawable(mContext,R.drawable.ic_driver));
                            }
                            Preferences.save(mContext, Preferences.USER_IMAGE,userImage);
                            Preferences.save(mContext, Preferences.USER_NAME,userName);
                            Preferences.save(mContext, Preferences.USER_EMAIL,email);
                            Preferences.save(mContext, Preferences.USER_PHONE,phoneNo);
                            Preferences.save(mContext, Preferences.EmailVerify, String.valueOf(emailVerificationStatus));

                            setProfileData();
                            //  String userImage = jObj.optString("user_image", Data.userData.userImage);
                            //  String countryCode = jObj.optString(Constants.KEY_COUNTRY_CODE, Data.userData.getCountryCode());
                            //  if(!countryCode.contains("+")){
                            //     countryCode = "+"+countryCode;
                            //  }

                        }
                        else if(response.body().getFlag()== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                response.body().getFlag()==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                            com.inride.client.Utils.Utils.logoutUser(mContext, AccountActivity.this);

                        }
                        else if(response.body().getFlag()==ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
                            if (!isDialodShow()){
                                somethingWentWrongDialog();
                            }
                        }

                    } catch (Exception exception) {
                        exception.printStackTrace();
                        if (!isDialodShow()){
                            somethingWentWrongDialog();
                        }
                    }

                }

                @Override
                public void onFailure(Call<ProfileModel> call, Throwable t) {
                    if (!isDialodShow()){
                        somethingWentWrongDialog();
                    }
                }
            });
        }

    }


}