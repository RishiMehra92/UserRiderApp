package com.inride.client.presentation.activity;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Bundle;

import androidx.compose.ui.platform.ComposeView;

import com.inride.client.R;
import com.inride.client.core.base.BaseActivity;
import com.inride.client.core.common.Preferences;
import com.inride.client.core.receiver.MyReceiver;

public class SendEmailActivity extends BaseActivity {
    Context mContext = this;
    private BroadcastReceiver mReciever = null;
    String supportEmail;

    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        supportEmail = Preferences.get(mContext, Preferences.Support_Email);

        ComposeView composeView = new ComposeView(this);
        SendEmailScreenHelper.setupSendEmailScreen(
            composeView,
            getString(R.string.email_support),
            () -> {
                finish();
                return kotlin.Unit.INSTANCE;
            },
            message -> {
                String userName = Preferences.get(mContext, Preferences.USER_NAME);
                String userID = Preferences.get(mContext, Preferences.KEY_USER_ID);

                Intent intent = new Intent(Intent.ACTION_SENDTO);
                intent.setData(Uri.parse("mailto:"));
                intent.putExtra(Intent.EXTRA_EMAIL, new String[]{supportEmail});
                intent.putExtra(Intent.EXTRA_SUBJECT, userName + " / UserID :" + userID);
                intent.putExtra(Intent.EXTRA_TEXT, message);
                if (intent.resolveActivity(getPackageManager()) != null) {
                    startActivity(intent);
                }
                return kotlin.Unit.INSTANCE;
            }
        );

        setContentView(composeView);
        mReciever = new MyReceiver(this);
    }
}
