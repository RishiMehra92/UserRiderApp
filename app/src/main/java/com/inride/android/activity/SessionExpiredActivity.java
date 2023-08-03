package com.inride.android.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationManagerCompat;

import com.inride.android.R;
import com.inride.android.activity.Login.LoginMobileActivity;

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
                Intent intent = new Intent(SessionExpiredActivity.this, LoginMobileActivity.class);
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