package com.inride.client.presentation.account;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import java.util.HashMap;

import kotlin.Pair;
import com.inride.client.core.util.HomeUtil;
import com.inride.client.domain.models.PromocodeResponse;
import com.inride.client.R;
import com.inride.client.core.util.Utils;
import com.inride.client.core.base.BaseActivity;
import com.inride.client.core.common.Preferences;
import com.inride.client.core.receiver.MyReceiver;
import com.inride.client.core.network.retrofit.ApiClient;
import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.core.network.retrofit.ApiResponseFlags;
import com.inride.client.core.network.retrofit.Constants;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EnterPromocodeActivity extends BaseActivity {
    String CurrentMail="";
    private ApiInterface apiInterface;
    Context mContext = this;
    private BroadcastReceiver mReciever = null;
    private com.inride.client.presentation.composables.ScreenBridge.PromocodeScreenState screenState;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mReciever = new MyReceiver(this);
        broadcastIntent();

        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        String userEmail =  Preferences.get(this, Preferences.USER_EMAIL);

        Pair<android.view.View, com.inride.client.presentation.composables.ScreenBridge.PromocodeScreenState> screenResult =
            com.inride.client.presentation.composables.ScreenBridge.createPromocodeScreen(this,
                new com.inride.client.presentation.composables.ScreenBridge.PromocodeCallback() {
                    @Override
                    public void onApply(String promocode) {
                        if (promocode.isEmpty()) {
                            screenState.setResultMessage(getString(R.string.please_enter_code));
                            screenState.setResultIsError(true);
                        } else {
                            callEnterPromoCode(promocode);
                        }
                    }
                    @Override
                    public void onBack() {
                        Utils.hideKeyboard(EnterPromocodeActivity.this);
                        onBackPressed();
                    }
                });
        setContentView(screenResult.getFirst());
        screenState = screenResult.getSecond();
    }

    public void callEnterPromoCode(String promocode){
        HashMap hashMap=new HashMap();
        hashMap.put(Constants.KEY_ACCESS_TOKEN, Preferences.get(mContext,Preferences.ACCESS_TOKEN));
        hashMap.put("code", promocode);
        new HomeUtil().putDefaultParams(hashMap);

        Call<PromocodeResponse> call=apiInterface.enterCode(hashMap);
        call.enqueue(new Callback<PromocodeResponse>() {
            @Override
            public void onResponse(Call<PromocodeResponse> call, Response<PromocodeResponse> response) {

                int flag = response.body().getFlag();
                if(flag== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                        flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                    com.inride.client.core.util.Utils.logoutUser(mContext, EnterPromocodeActivity.this);
                }else{
                    Log.d("promoresponse",response.message());

                    if (response.body().getMessage().equals("referrals.code_unvalid")){
                        screenState.setResultMessage("Invalid Promo code");
                        screenState.setResultIsError(true);

                    }else{
                        screenState.setResultMessage(response.body().getMessage());
                        screenState.setResultIsError(false);
                    }
                    Utils.hideKeyboard(EnterPromocodeActivity.this);
                }


            }

            @Override
            public void onFailure(Call<PromocodeResponse> call, Throwable t) {
                Log.d("promoresponse",t.getMessage());
                Toast.makeText(EnterPromocodeActivity.this, getString(R.string.some_error_occured), Toast.LENGTH_SHORT).show();
            }
        });
    }

}