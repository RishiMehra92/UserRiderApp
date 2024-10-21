package com.inride.client.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.google.gson.JsonObject;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.common.Preferences;
import com.inride.client.incomingcall.ChatNotificationRequest;
import com.inride.client.incomingcall.IncomingConstants;
import com.inride.client.incomingcall.NotificationMessageRequest;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class CallTestActivity extends BaseActivity {


    String s = "";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_call_test);
        s = getIntent().getStringExtra(IncomingConstants.MY_SIP_LOGIN);


    }

    public void letsCall(View v){
       Intent openIntent = new Intent(context, CallActivity.class);
        openIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        openIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        openIntent.putExtra(IncomingConstants.MY_SIP_LOGIN, s);
        context.startActivity(openIntent);
    }






}
