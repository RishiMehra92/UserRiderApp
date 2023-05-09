package com.inride.android.activity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.inride.android.R;
import com.inride.android.Utils.MyApplication;


public class NoInternetActivity extends BaseActivity {

    Context mContext = this;
    TextView btnTryAgain;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_no_internet);

        btnTryAgain = findViewById(R.id.btnTryAgain);

        btnTryAgain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(MyApplication.getInstance().isOnline()){
                    Intent i = new Intent(NoInternetActivity.this, SplashScreenActivity.class);
                    startActivity(i);
                }
            }
        });
    }


}