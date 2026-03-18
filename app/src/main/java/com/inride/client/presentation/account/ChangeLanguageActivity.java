package com.inride.client.presentation.account;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

import com.airbnb.lottie.LottieAnimationView;
import com.inride.client.core.util.HomeUtil;
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse;
import com.inride.client.R;
import com.inride.client.core.util.MyApplication;
import com.inride.client.core.base.BaseActivity;
import com.inride.client.presentation.activity.SessionExpiredActivity;
import com.inride.client.presentation.adapters.LanguagesAdapter;
import com.inride.client.core.common.Preferences;
import com.inride.client.presentation.auth.splash.SplashScreenActivityNew;
import com.inride.client.core.receiver.MyReceiver;
import com.inride.client.data.remote.response.changelangugage.ChangeLanguageModel;
import com.inride.client.data.remote.response.changelangugage.LocaleSet;
import com.inride.client.core.network.retrofit.ApiClient;
import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.core.network.retrofit.ApiResponseFlags;
import com.inride.client.core.network.retrofit.Constants;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChangeLanguageActivity extends BaseActivity {

    RelativeLayout rr_backView;
    RecyclerView rvLanguages;
    LanguagesAdapter adapter;
    Context mContext = this;
    LottieAnimationView pdLoading;
    TextView tvToolbarTitle;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }

    @Override
    protected void onResume() {
        super.onResume();
        callFetchActiveLanguage();
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_language);
        mReciever = new MyReceiver(this);
        broadcastIntent();
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.change_language));
        pdLoading =  findViewById(R.id.pdLoading);
        rr_backView =  findViewById(R.id.rr_backView);
        rr_backView.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();

            }
        });

        rvLanguages = (RecyclerView) findViewById(R.id.rvLanguages);
        rvLanguages.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));


    }

    public void callChangeLanguage(String selectLanguage) {
        if(MyApplication.getInstance().isOnline()){
            pdLoading.setVisibility(View.VISIBLE);
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                HashMap<String, String> params = new HashMap<>();
                params.put("client_id", "EEBUOvQq7RRJBxJm");
                params.put("updated_locale",selectLanguage);
                params.put("access_token", Preferences.get(mContext,Preferences.ACCESS_TOKEN));
                params.put(Constants.KEY_APP_VERSION, String.valueOf(MyApplication.getInstance().appVersion()));
                params.put(Constants.KEY_DEVICE_TYPE,String.valueOf(0));
                params.put(Constants.KEY_LOGIN_TYPE, String.valueOf(0));
                params.put(Constants.KEY_OPERATOR_TOKEN, MyApplication.getInstance().getString(R.string.operator_token));
                params.put(Constants.KEY_CUSTOMER_PACKAGE_NAME, MyApplication.getInstance().getPackageName());
                Call<VerifyOTPResponse> resultCall = apiInterface.callSignUpApi(params);
                resultCall.enqueue(new Callback<VerifyOTPResponse>() {
                    @Override
                    public void onResponse(Call<VerifyOTPResponse> call, Response<VerifyOTPResponse> response) {

                        pdLoading.setVisibility(View.GONE);

                        if (response.body().getFlag() == 200) {

                            if (selectLanguage.equals("ar")){
                                Preferences.save(mContext, Preferences.KEY_LANGUAGE, "ar");
                                ChangeLang();
                                Intent intent = new Intent(mContext, SplashScreenActivityNew.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                                startActivity(intent);

                            }
                            else if (selectLanguage.equals("en")){
                                Preferences.save(mContext, Preferences.KEY_LANGUAGE, "en");
                                ChangeLang();
                                Intent intent = new Intent(mContext, SplashScreenActivityNew.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                                startActivity(intent);
                            }

                        }  else if(response.body().getFlag()== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                response.body().getFlag()==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                            com.inride.client.core.util.Utils.logoutUser(mContext, ChangeLanguageActivity.this);

                        }
                        else if(response.body().getFlag()==ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                            somethingWentWrongDialog();
                        }

                    }
                    @Override
                    public void onFailure(Call<VerifyOTPResponse> call, Throwable t) {
                        pdLoading.setVisibility(View.GONE);
                        Toast.makeText(mContext,  getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        } else
        {
            pdLoading.setVisibility(View.GONE);
        }
    }


    public void callFetchActiveLanguage( ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                pdLoading.setVisibility(View.VISIBLE);
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

                HashMap<String, String> params = new HashMap<>();
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
                params.put("access_token", Preferences.get(mContext,Preferences.ACCESS_TOKEN));
                new HomeUtil().putDefaultParams(params);
                Log.i("fetch_active_locales-params", "" + new JSONObject(params));

                Call<ChangeLanguageModel> resultCall = apiInterface.getLanguageList(params);
                resultCall.enqueue(new Callback<ChangeLanguageModel>() {
                    @Override
                    public void onResponse(Call<ChangeLanguageModel> call, Response<ChangeLanguageModel> response) {
                        pdLoading.setVisibility(View.GONE);
                        try{
                            if(response.body().getFlag() == 143){

                                if(response.body().getLocaleSet().size()>0){
                                    adapter = new LanguagesAdapter(mContext, (ArrayList<LocaleSet>) response.body().getLocaleSet());
                                    rvLanguages.setAdapter(adapter);
                                }else{
                                    Toast.makeText(mContext,   getString(R.string.no_data_available), Toast.LENGTH_SHORT).show();
                                }
                            }else  if(response.body().getFlag()== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    response.body().getFlag()==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                                com.inride.client.core.util.Utils.logoutUser(mContext, ChangeLanguageActivity.this);
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                    @Override
                    public void onFailure(Call<ChangeLanguageModel> call, Throwable t) {
                        pdLoading.setVisibility(View.GONE);
                        t.printStackTrace();
                        Toast.makeText(mContext,   getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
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

}
