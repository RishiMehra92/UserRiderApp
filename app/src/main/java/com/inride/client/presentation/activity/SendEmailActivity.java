package com.inride.client.presentation.activity;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.inride.client.R;
import com.inride.client.core.base.BaseActivity;
import com.inride.client.core.common.Preferences;
import com.inride.client.core.receiver.MyReceiver;

public class SendEmailActivity extends BaseActivity {
    RelativeLayout rr_backView;
    TextView tvToolbarTitle;
    Context mContext = this;
    EditText editTextMessage;
    TextView  textViewRSOtherError;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    TextView  buttonSubmit;
    String supportEmail;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.send_mail);
        mReciever = new MyReceiver(this);
        rr_backView = findViewById(R.id.rr_backView);
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(R.string.email_support);
        editTextMessage = findViewById(R.id.editTextMessage);
        textViewRSOtherError = findViewById(R.id.textViewRSOtherError);
        textViewRSOtherError.setVisibility(View.GONE);
        buttonSubmit = findViewById(R.id.buttonSubmit);
        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        supportEmail =  Preferences.get(mContext, Preferences.Support_Email);
        editTextMessage.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() > 0) {
                    textViewRSOtherError.setVisibility(View.GONE);
                }
            }
        });

        buttonSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String feedbackText = editTextMessage.getText().toString().trim();
                if (feedbackText.length() <= 0) {
                    textViewRSOtherError.setVisibility(View.VISIBLE);
                    textViewRSOtherError.setText(mContext.getResources().getString(R.string.star_please_fill_required_information));
                } else if (feedbackText.length() > 1000) {
                    textViewRSOtherError.setVisibility(View.VISIBLE);
                    textViewRSOtherError.setText(String.format(mContext.getResources()
                            .getString(R.string.support_feedback_lengthy_error_format), "1000"));
                } else {
                    textViewRSOtherError.setVisibility(View.GONE);


                    String userName =    Preferences.get(mContext, Preferences.USER_NAME);
                    String userID =    Preferences.get(mContext, Preferences.KEY_USER_ID);


                    Intent intent = new Intent(Intent.ACTION_SENDTO);
                    intent.setData(Uri.parse("mailto:")); // only email apps should handle this
                    intent.putExtra(Intent.EXTRA_EMAIL, new String[]{supportEmail});
                    intent.putExtra(Intent.EXTRA_SUBJECT, userName+" / UserID :"+userID);
                    intent.putExtra(Intent.EXTRA_TEXT,feedbackText);
                    if (intent.resolveActivity(getPackageManager()) != null) {
                        startActivity(intent);
                    }
                    editTextMessage.setText("");
                    //finish();
                }

            }
        });


    }


}