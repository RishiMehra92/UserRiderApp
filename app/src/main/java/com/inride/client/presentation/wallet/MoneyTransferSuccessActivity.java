package com.inride.client.presentation.wallet;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.inride.client.R;
import com.inride.client.core.base.BaseActivity;
import com.inride.client.presentation.home.HomeActivityNew;

public class MoneyTransferSuccessActivity extends BaseActivity {

    TextView btnHome,btn_newRequest;
    Context mContext = this;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    String fromScreen = "";
    TextView txtMEssage;
    @Override
    protected void onResume() {
        super.onResume();
        //HomeActivity.checkForAccessTokenChange(this);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.money_success_layout);
        broadcastIntent();
        txtMEssage = findViewById(R.id.txtMEssage);
        btnHome = findViewById(R.id.btnHome);
        btn_newRequest = findViewById(R.id.btn_newRequest);
        fromScreen = getIntent().getStringExtra("From");


        if (fromScreen.equalsIgnoreCase(mContext.getString(R.string.send_credits))){
            txtMEssage.setText("Your credit successfully transferred to Inride Customer");

        }else if (fromScreen.equalsIgnoreCase(mContext.getString(R.string.request_credits))){
            txtMEssage.setText("Your credit successfully requested credit from Inride Customer");
        }



        btnHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent in = new Intent(mContext, HomeActivityNew.class);
                startActivity(in);
                finishAffinity();
            }
        });

        btn_newRequest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent in = new Intent(mContext, SendCreditActivity.class);
                in.putExtra("From",fromScreen);
                startActivity(in);
                finish();
            }
        });


    }
}
