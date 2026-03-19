package com.inride.client.presentation.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.core.app.NotificationManagerCompat;

import com.inride.client.R;
import com.inride.client.core.base.BaseActivity;
import com.inride.client.core.common.Preferences;
import com.inride.client.presentation.auth.login.LoginMobileActivityNew;
import com.inride.client.core.network.retrofit.Constants;

import java.lang.ref.PhantomReference;

public class SessionExpiredActivity extends BaseActivity {
    TextView txt_heading;
    RelativeLayout rr_continue;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_session_expired);
        /*ActionBar actionBar = getSupportActionBar();
        actionBar.hide();*/
        txt_heading = findViewById(R.id.txt_heading);
        rr_continue = findViewById(R.id.rr_continue);

        txt_heading.setText("Session expired");
        NotificationManagerCompat.from(context).cancelAll();
        rr_continue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Constants.BASE_URL = Preferences.get(context,Preferences.REMOTE_BASE_URL);
                Intent intent = new Intent(SessionExpiredActivity.this, LoginMobileActivityNew.class);
                intent.putExtra("no_anim", "yes");
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                overridePendingTransition(
                        R.anim.left_in,
                        R.anim.left_out);
            }
        });

    }
}