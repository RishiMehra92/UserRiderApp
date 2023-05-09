package com.inride.android.Wallet;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.inride.android.Hyper.activity.CustomUIActivity;
import com.inride.android.R;
import com.inride.android.activity.BaseActivity;
import com.inride.android.common.Preferences;
import com.inride.android.retrofit.ApiClient;
import com.inride.android.retrofit.ApiInterface;

import java.util.Calendar;

public class RechargeWalletActivity extends BaseActivity {

    RelativeLayout rr_backView;
    Context mContext = this;
    private ApiInterface apiInterface;
    ProgressBar pdLoading;
    TextView tvToolbarTitle,buttonRecharge,txt_currency;
    EditText et_AmountAdd;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    @Override
    protected void onResume() {
        super.onResume();
        //HomeActivity.checkForAccessTokenChange(this);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.recharge_wallet_layout);

        broadcastIntent();
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.recharge));
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        rr_backView =  findViewById(R.id.rr_backView);
        buttonRecharge =  findViewById(R.id.buttonRecharge);
        et_AmountAdd =  findViewById(R.id.et_AmountAdd);
        txt_currency =  findViewById(R.id.txt_currency);
        et_AmountAdd.requestFocus();
        txt_currency.setText(Preferences.get(mContext,Preferences.CURRENCY));
        pdLoading = (ProgressBar) findViewById(R.id.pdLoading);
        rr_backView.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                finish();
            }
        });

        init();
    }

    private void init(){
        buttonRecharge.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent in = new Intent(mContext, CustomUIActivity.class);
                startActivity(in);
            }
        });
    }
    public void performBackPressed() {
        finish();
        overridePendingTransition(R.anim.left_in, R.anim.left_out);
    }

    @Override
    public void onBackPressed() {
        performBackPressed();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }



}
