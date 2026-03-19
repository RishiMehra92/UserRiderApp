package com.inride.client.presentation.ticket;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.media.MediaPlayer;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.inride.client.R;
import com.inride.client.core.base.BaseActivity;
import com.inride.client.core.receiver.MyReceiver;

import java.io.IOException;

public class TicketDetailsActivity extends BaseActivity {



    RelativeLayout rr_backView;
    TextView tvToolbarTitle;
    Context mContext = this;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }


    TextView btnPlay;
    Boolean isPLAYING = false;
    String descriptionData = "";
    ProgressBar pdLoadingAudio;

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

        btnPlay =   findViewById(R.id.btnPlay);
        pdLoadingAudio =   findViewById(R.id.pdLoadingAudio);

        btnPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(descriptionData != null && !descriptionData.equals("") && descriptionData.contains("https://")){
                    startPlaying();
                }else{
                    Toast.makeText(mContext, "Unable to play!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        tvToolbarTitle.setText(mContext.getString(R.string.issue_box));
        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });


       int statusData=getIntent().getIntExtra("status",0);
       String subjectData=getIntent().getStringExtra("subject");
       descriptionData=getIntent().getStringExtra("description");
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


        if(descriptionData.contains("https://")){
            btnPlay.setVisibility(View.VISIBLE);
            description.setText(mContext.getString(R.string.voice_ticket));
        }else{
            btnPlay.setVisibility(View.GONE);
            description.setText(descriptionData);
        }

    }



    MediaPlayer mp ;
    public void startPlaying() {

        if (!isPLAYING) {
            isPLAYING = true;
            pdLoadingAudio.setVisibility(View.VISIBLE);
            btnPlay.setVisibility(View.GONE);
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    mp = new MediaPlayer();
                    mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                        @Override
                        public void onCompletion(MediaPlayer mediaPlayer) {
                            isPLAYING = false;
                            btnPlay.setText(mContext.getString(R.string.play));
                        }
                    });
                    try {
                        mp.setDataSource(descriptionData);
                        mp.prepare();
                        mp.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                            @Override
                            public void onPrepared(MediaPlayer mediaPlayer) {
                                pdLoadingAudio.setVisibility(View.GONE);
                                btnPlay.setVisibility(View.VISIBLE);
                                btnPlay.setText(mContext.getString(R.string.stop));
                                mp.start();
                            }
                        });

                    } catch (IOException e) {
                        Log.e("Log", "prepare() failed");
                    }
                }
            });


        } else {
            btnPlay.setText(mContext.getString(R.string.play));
            isPLAYING = false;
            stopPlaying();
        }
    }

    private void stopPlaying() {
        if(mp != null){
            mp.release();
            mp = null;
        }

    }
}