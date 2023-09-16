package com.inride.client;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.inride.client.activity.BaseActivity;
import com.inride.client.receiver.MyReceiver;

public class TicketDetailsActivity extends BaseActivity {



    RelativeLayout rr_backView;

    TextView tvToolbarTitle;
    Context mContext = this;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    TextView txt_status,subject,description,txt_agentReply;
    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket_list_details);
        mReciever = new MyReceiver(this);
        broadcastIntent();
        rr_backView = findViewById(R.id.rr_backView);
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        txt_status =   findViewById(R.id.txt_status);
        subject =   findViewById(R.id.subject);
        description =   findViewById(R.id.description);
        txt_agentReply =   findViewById(R.id.txt_agentReply);

        tvToolbarTitle.setText(mContext.getString(R.string.issue_box));
        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });


       int statusData=getIntent().getIntExtra("status",0);
       String subjectData=getIntent().getStringExtra("subject");
       String descriptionData=getIntent().getStringExtra("description");
       String CommnetData=getIntent().getStringExtra("Comment");

        subject.setText(subjectData);
        description.setText(descriptionData);
        if (CommnetData != null && !CommnetData.isEmpty() && !CommnetData.equals("null")){
            txt_agentReply.setText(CommnetData);
        }else{
            txt_agentReply.setText("No answer");
        }


        if(statusData == 2){
            txt_status.setText(getString(R.string.status_pending));
            txt_status.setTextColor( getColor(R.color.theme_red_color));
        }else if(statusData == 3){
            txt_status.setText(getString(R.string.status_pending));
            txt_status.setTextColor( getColor(R.color.theme_red_color));
        }else if(statusData == 4){
            txt_status.setText( getString(R.string.status_closed));
            txt_status.setTextColor( getColor(R.color.green));
        }else if(statusData == 5){
            txt_status.setText( getString(R.string.status_closed));
            txt_status.setTextColor( getColor(R.color.green));
        }





    }
}