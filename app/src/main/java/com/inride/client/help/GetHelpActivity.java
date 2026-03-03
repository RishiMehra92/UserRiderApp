package com.inride.client.help;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.inride.client.R;
 import com.inride.client.activity.BaseActivity;
import com.inride.client.common.Preferences;
import com.inride.client.presentation.rideissuesupport.RideSuccessIssueSupportActivityNew;
import com.inride.client.receiver.MyReceiver;

public class GetHelpActivity extends BaseActivity {
    TextView txt_heading;
    RelativeLayout rr_back;

    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }

    Context mContext = this;
    RelativeLayout rr_next;
    ImageView imgText,imgVoice;
    View viewVoice,viewText;

    LinearLayout ll_raise_text,ll_raise_voice;
    String mType = "";

    int minRecharge = 0;

    String IssueHeading ="";
    String subHeading ="";
    String phone ="";
    String engagementID ="";
    String rideCancel ="";
    String supportID ="";
    String date ="";


    @Override
    protected void onResume() {
        super.onResume();
        mReciever = new MyReceiver(this);
        broadcastIntent();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_get_help);


        Intent in = getIntent();

          IssueHeading = in.getStringExtra("Issue");
          subHeading = in.getStringExtra("description");
          phone = in.getStringExtra("phone");
          engagementID = in.getStringExtra("engagementID");
          rideCancel = in.getStringExtra("rideCancel");
          supportID = in.getStringExtra("supportID");
          date = in.getStringExtra("date");


        txt_heading = findViewById(R.id.tvToolbarTitle);
        rr_back = findViewById(R.id.rr_backView);

        ll_raise_text =   findViewById(R.id.ll_raise_text);
        ll_raise_voice =   findViewById(R.id.ll_raise_voice);
        rr_next = findViewById(R.id.rr_next);
        imgVoice = findViewById(R.id.imgVoice);
        viewText = findViewById(R.id.viewText);
        viewVoice = findViewById(R.id.viewVoice);
        imgText = findViewById(R.id.imgText);

        txt_heading.setText(mContext.getString(R.string.get_help_with_ride));



        rr_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });


        ll_raise_text.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                viewVoice.setBackgroundColor(mContext.getResources().getColor(R.color.grey_light));
                viewText.setBackgroundColor(mContext.getResources().getColor(R.color.grey_light));
                mType = "TEXT";
                imgText.setImageResource(R.drawable.ic_selected_radio);
                imgVoice.setImageResource(R.drawable.ic_radio_button);
                rr_next.setBackgroundResource(R.drawable.button_capsule);
                rr_next.setClickable(true);
                rr_next.setEnabled(true);

            }
        });

        ll_raise_voice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                viewVoice.setBackgroundColor(mContext.getResources().getColor(R.color.grey_light));
                viewText.setBackgroundColor(mContext.getResources().getColor(R.color.grey_light));
                mType = "VOICE";
                imgText.setImageResource(R.drawable.ic_radio_button);
                imgVoice.setImageResource(R.drawable.ic_selected_radio);
                rr_next.setBackgroundResource(R.drawable.button_capsule);
                rr_next.setClickable(true);
                rr_next.setEnabled(true);
            }
        });

        // et_AmountAdd.requestFocus();
        rr_next.setClickable(false);
        rr_next.setEnabled(false);

       // minRecharge =   Preferences.getInt(mContext, Preferences.MIN_RECHARGE);



        rr_next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(mType.equals("")){
                    viewText.setBackgroundColor(mContext.getResources().getColor(R.color.red));
                    viewVoice.setBackgroundColor(mContext.getResources().getColor(R.color.red));
                }else{
                    viewText.setBackgroundColor(mContext.getResources().getColor(R.color.grey_light));
                    viewVoice.setBackgroundColor(mContext.getResources().getColor(R.color.grey_light));
                    if(mType.equals("VOICE")){

                        Intent in = new Intent(GetHelpActivity.this,ReportIssueVoiceActivity.class);
                        in.putExtra("engagementID",engagementID);
                        in.putExtra("supportID",supportID);
                        in.putExtra("Issue",IssueHeading);
                        in.putExtra("date", date);
                        startActivity(in);
                        overridePendingTransition(R.anim.right_in, R.anim.right_out);

                    }else{

                        Intent in = new Intent(GetHelpActivity.this, RideSuccessIssueSupportActivityNew.class);
                        in.putExtra("Issue",IssueHeading);
                        in.putExtra("description",subHeading);
                        in.putExtra("phone", phone);
                        in.putExtra("engagementID",engagementID);
                        in.putExtra("rideCancel",rideCancel);
                        in.putExtra("supportID",supportID);
                        in.putExtra("date", date);
                        startActivity(in);
                        overridePendingTransition(R.anim.right_in, R.anim.right_out);


                    }
                }

                // openScheduleDialog();
            }
        });


    }



}