package com.inride.client.presentation.activity;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.media.audiofx.AcousticEchoCanceler;
import android.media.audiofx.AudioEffect;
import android.media.audiofx.BassBoost;
import android.media.audiofx.NoiseSuppressor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.inride.client.core.base.BaseActivity;
import com.inride.client.domain.models.LoginOtp.LastEngagementInfo;
import com.inride.client.R;
import com.inride.client.core.util.MyApplication;
import com.inride.client.core.common.Preferences;
import com.inride.client.core.common.PushFlags;
import com.inride.client.presentation.incomingcall.ChatNotificationRequest;
import com.inride.client.presentation.incomingcall.IncomingConstants;
import com.inride.client.presentation.incomingcall.NotificationMessageRequest;
import com.inride.client.core.network.retrofit.ApiClient;
import com.inride.client.core.network.retrofit.ApiInterface;
import com.sip.app.EventManager;
import com.squareup.picasso.Picasso;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CallActivity extends BaseActivity implements View.OnClickListener {

    ImageView imgSpeaker , imgMute;
    ImageView imgEndCall;
    AudioManager mAudioMgr;
     public static BaseActivity activity;
    Context mContext;
    LastEngagementInfo lastEngagementInfo;
    TextView tvDriverName;
    CircleImageView imgDriverImage;
    TextView tvMute,tvSpeaker;

    LinearLayout llCallReceived;
    LinearLayout llIncomingCall;
    TextView tvIncomingCallStatus;
    RelativeLayout relRejectCall;

    RelativeLayout relAcceptCall;

    private AcousticEchoCanceler mEchoCanceler;
    private NoiseSuppressor mNoiseSuppressor;
    private int audioSessionId;
    String callerName = "";
    String callerID = "";
    String callStatus = "";



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_call_driver);
        mContext = this;
        tvDriverName   = findViewById(R.id.tvDriverName);
        tvSpeaker   = findViewById(R.id.tvSpeaker);
        tvMute   = findViewById(R.id.tvMute);
        imgDriverImage   = findViewById(R.id.imgDriverImage);
        imgSpeaker   = findViewById(R.id.imgSpeaker);
        imgMute      = findViewById(R.id.imgMute);
        imgEndCall   = findViewById(R.id.imgEndCall);
        llCallReceived   = findViewById(R.id.llCallReceived);
        llIncomingCall   = findViewById(R.id.llIncomingCall);
        tvIncomingCallStatus   = findViewById(R.id.tvIncomingCallStatus);
        relRejectCall   = findViewById(R.id.relRejectCall);
        relAcceptCall   = findViewById(R.id.relAcceptCall);

        LocalBroadcastManager.getInstance(this).registerReceiver(mMessageReceiver,new IntentFilter(EventManager.BROADCAST_EVENT));

        imgSpeaker.setOnClickListener(this);
        imgMute.setOnClickListener(this);
        imgEndCall.setOnClickListener(this);
        mAudioMgr = (AudioManager)getSystemService(Context.AUDIO_SERVICE);
        mAudioMgr.setMode(AudioManager.MODE_IN_COMMUNICATION);
        mAudioMgr.setSpeakerphoneOn(false);


        try {
            MediaPlayer silentPlayer = new MediaPlayer();
            silentPlayer.setAudioStreamType(AudioManager.STREAM_VOICE_CALL);
            silentPlayer.setVolume(0, 0); // Mute the sound
            silentPlayer.prepare();
            audioSessionId = silentPlayer.getAudioSessionId();
            BassBoost bassBoost = new BassBoost(0, audioSessionId);
            bassBoost.setEnabled(true);
        } catch (UnsupportedOperationException e) {
            Log.e("AudioEffect", "BassBoost not supported on this device", e);
        } catch (IllegalArgumentException e) {
            Log.e("AudioEffect", "Invalid parameters", e);
        } catch (RuntimeException e) {
            Log.e("AudioEffect", "Error initializing BassBoost", e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        if (AcousticEchoCanceler.isAvailable()) {
            mEchoCanceler = AcousticEchoCanceler.create(audioSessionId);
            if (mEchoCanceler != null) {
                mEchoCanceler.setEnabled(true);
            }
        }

        // Enable Noise Suppression (if supported by the device)
        if (NoiseSuppressor.isAvailable()) {
            mNoiseSuppressor = NoiseSuppressor.create(audioSessionId);
            if (mNoiseSuppressor != null) {
                mNoiseSuppressor.setEnabled(true);
            }
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, 2);
        }

        if(getIntent().hasExtra("callerName")){
            callStatus = getIntent().getStringExtra("callerName");
            if(callStatus.equalsIgnoreCase("Incoming")){
                initiateRingtone();
                playRigntone();
                tvIncomingCallStatus.setText("Incoming Call");
            }
        }
        callerName = getIntent().getStringExtra("callerName");
        callerID = getIntent().getStringExtra("callerID");
        String callerImage = getIntent().getStringExtra("callerImage");

        if(callerImage != null && !callerImage.equalsIgnoreCase("")){
            Picasso.get()
                    .load(callerImage)
                    .into(imgDriverImage);
        }
        tvDriverName.setText(callerName);


        relRejectCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                MyApplication.getInstance().eventManager.reject();
                finish();
            }
        });

        relAcceptCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                acceptCall();
                stopRingTone();
            }
        });


        try
        {
            JSONObject jsonObject   = new JSONObject("{}");
            if(callerID != null && !callerID.equalsIgnoreCase(""))
            {
                llCallReceived.setVisibility(View.VISIBLE);
                llIncomingCall.setVisibility(View.GONE);
                intiateCall();
             }
            else {
                llCallReceived.setVisibility(View.GONE);
                llIncomingCall.setVisibility(View.VISIBLE);
                acknowledgeReadyToReceiveCall();
                tvIncomingCallStatus.setText("Connecting..");
            }
        }catch (Exception e){
            e.printStackTrace();
            Toast.makeText(this , "Unable to place the call",Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        activity = this;
    }

    public void acceptCall(){
        try {
            MyApplication.getInstance().eventManager.accept();
            llIncomingCall.setVisibility(View.GONE);
            llCallReceived.setVisibility(View.VISIBLE);
        }catch (Exception e){
            e.printStackTrace();
            Toast.makeText(this , "Unable to place the call",Toast.LENGTH_SHORT).show();
        }
    }


    private BroadcastReceiver mMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    int event = intent.getIntExtra(EventManager.BROADCAST_VALUE,-1);
                    if(event == EventManager.REG_FAILED)
                    {
                        tvIncomingCallStatus.setText("Failed");
                        Toast.makeText(CallActivity.this , "Unable to connect to the server",Toast.LENGTH_SHORT).show();
                        finish();
                    }
                    else if(event == EventManager.REGISTERED)
                    {
                        /* now inform the server to send push to receiver */
                        informServerToSendPushtoCallee();
                        tvIncomingCallStatus.setText("Registered");
                    }
                    else if(event == PushFlags.START_OUTGOING.getOrdinal())
                    {
                        //eventManager.call(otheruseruri);
                    }
                    else if(event == EventManager.INCOMINGCALL)
                    {
                        initiateRingtone();
                        playRigntone();
                        tvIncomingCallStatus.setText("Incoming Call");
                    }
                    else if(event == EventManager.RINGING)
                    {
                        tvIncomingCallStatus.setText("Ringing");
                    }
                    else if(event == EventManager.CALL_PICKEDUP)
                    {
                        stopRingTone();
                        startTimer();
                        tvIncomingCallStatus.setText("Connected");
                    }
                    else if(event == EventManager.REMOTE_HANGUP)
                    {
                        stopRingTone();
                        tvIncomingCallStatus.setText("Disconnected");
                        finish();
                    }
                }
            });
        }
    };


    @Override
    public void onClick(View view) {
        int id = view.getId();
        if(id == R.id.imgSpeaker) {
            Log.e("AndroidRuntime","Speaker :: "+mAudioMgr.isSpeakerphoneOn());
            if(mAudioMgr.isSpeakerphoneOn()){
                disableSpeakerphone();
                imgSpeaker.setImageDrawable(mContext.getDrawable(R.drawable.speaker_mic));
            }else{
                enableSpeakerphone();
                imgSpeaker.setImageDrawable(mContext.getDrawable(R.drawable.speaker));
            }
        }
        else if(id == R.id.imgMute) {
            Log.e("AndroidRuntime","Microphone :: "+mAudioMgr.isSpeakerphoneOn());
            if(mAudioMgr.isMicrophoneMute()){
                unmuteMicrophone();
                imgMute.setImageDrawable(mContext.getDrawable(R.drawable.mute));
                tvMute.setText("Mute");
            }else{
                muteMicrophone();
                imgMute.setImageDrawable(mContext.getDrawable(R.drawable.unmute));
                tvMute.setText("Unmute");
            }
        }
        else if(id == R.id.imgEndCall) {
            endCall();
        }

    }

    @Override
    protected void onDestroy() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(mMessageReceiver);
        activity = null;
        // Release the AcousticEchoCanceler and NoiseSuppressor if they were initialized
        if (mEchoCanceler != null) {
            mEchoCanceler.release();
        }
        if (mNoiseSuppressor != null) {
            mNoiseSuppressor.release();
        }

        super.onDestroy();
    }

    /* this is assumed api call , here its expected to send required data for the call */
    JSONObject getBookingDataAPI() throws Exception
    {
        String userid = Preferences.get(context,Preferences.KEY_USER_ID);
        String domain = Preferences.get(context,Preferences.KEY_SIP_SERVER);
        String otherUserDomain = "sip:"+callerID+"@"+Preferences.get(context,Preferences.KEY_SIP_SERVER);
        String otherUserName = callerName;


        String sampleResponse   = "{\"myid\":'"+userid+"',\"mypassword\":'"+userid+"',\"domain\":'"+domain+"',\"otheruseruri\":'"+otherUserDomain+"',\"otherusername\":'"+otherUserName+"'}";;

        /* using a sample string from api , you can use anything if you want */
        //String sampleResponse   = "{\"myid\":\"2176\",\"mypassword\":\"Passksa2176\",\"domain\":\"5.189.143.211:9001\",\"otheruseruri\":\"sip:1234@5.189.143.211:9001\",\"otherusername\":\"Caller 1234\"}";;
        /* ending assumption */
        JSONObject jsonObject   = new JSONObject(sampleResponse);
        return jsonObject;
    }

    void informServerToSendPushtoCallee() {

    }

    void acknowledgeReadyToReceiveCall() {

    }

    public void intiateCall() {

        if (MyApplication.getInstance().isOnline()) {
            ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
            String access_token =    Preferences.get(context, Preferences.ACCESS_TOKEN);

            ChatNotificationRequest chatNotificationRequest = new ChatNotificationRequest();
            chatNotificationRequest.setAccess_token(access_token);
            chatNotificationRequest.setNotification_flag(1323);
            chatNotificationRequest.setUser_id(Integer.parseInt(callerID));
            chatNotificationRequest.setSender_name(Preferences.get(mContext,Preferences.USER_NAME));
            chatNotificationRequest.setSender_image(Preferences.get(mContext,Preferences.USER_IMAGE));

            NotificationMessageRequest notificationMessageRequest = new NotificationMessageRequest();
            notificationMessageRequest.setMyid(callerID);
            notificationMessageRequest.setMypassword(callerID);
            notificationMessageRequest.setDomain(Preferences.get(context,Preferences.KEY_SIP_SERVER));
            String otherUserDomain = "sip:"+callerID+"@"+Preferences.get(context,Preferences.KEY_SIP_SERVER);

            notificationMessageRequest.setOtheruseruri(otherUserDomain);
            notificationMessageRequest.setOtherusername(Preferences.get(mContext,Preferences.USER_NAME));

            chatNotificationRequest.setNotification_title("Calling");

            Gson gson = new Gson();
            String json = gson.toJson(notificationMessageRequest);

            chatNotificationRequest.setNotification_message(json);
            chatNotificationRequest.setUser_type(0);


            Call<JsonObject> resultCall = apiInterface.sendChatNotification(chatNotificationRequest);
            resultCall.enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if(MyApplication.getInstance().eventManager != null){
                                MyApplication.getInstance().eventManager.call(otherUserDomain);
                                playOutgoingSound(mContext);
                                initiateRingtone();
                            }
                        }
                    },1000);
                }

                @Override
                public void onFailure(Call<JsonObject> call, Throwable t) {
                    t.printStackTrace();
                    if (!isDialodShow()){
                        somethingWentWrongDialog();
                    }
                }
            });
        }

    }

    public void enableSpeakerphone() {
        if (mAudioMgr != null) {
            mAudioMgr.setMode(AudioManager.MODE_IN_COMMUNICATION); // Set the mode to communication
            mAudioMgr.setSpeakerphoneOn(true); // Enable speakerphone
        }
    }

    public void disableSpeakerphone() {
        if (mAudioMgr != null) {
            mAudioMgr.setSpeakerphoneOn(false); // Disable speakerphone
            mAudioMgr.setMode(AudioManager.MODE_NORMAL); // Return to normal mode
        }
    }

    public void muteMicrophone() {
        if (mAudioMgr != null) {
            mAudioMgr.setMicrophoneMute(true);
        }
    }

    // Unmute the microphone
    public void unmuteMicrophone() {
        if (mAudioMgr != null) {
            mAudioMgr.setMicrophoneMute(false);
        }
    }

    Ringtone r;
    public void playRigntone(){
        mAudioMgr.setStreamVolume (AudioManager.STREAM_MUSIC,mAudioMgr.getStreamMaxVolume(AudioManager.STREAM_MUSIC),0);
        if (mAudioMgr != null) {
            // Set audio stream to speaker
            mAudioMgr.setMode(AudioManager.MODE_NORMAL);
            mAudioMgr.setSpeakerphoneOn(true);
        }

        Uri ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE); // Use default ringtone
        r = RingtoneManager.getRingtone(getApplicationContext(), ringtoneUri);

        // Optional: Set audio stream to the ringtone stream for better call notification sound
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            r.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build());
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            r.setLooping(true);
        }
        r.play();

    }

    public void stopRingTone(){
        cancelRintoneTimer();
        if(r != null && r.isPlaying()){
            r.stop();
        }
    }

    CountDownTimer countDownTimer;

    public void initiateRingtone() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        countDownTimer = new CountDownTimer(30000, 1000) {
            public void onTick(long millisUntilFinished) {
                Log.e("RiningtoneTimer===","===");
            }

            public void onFinish() {
                endCall();
                stopRingTone();
                stopTimer();
                stopOutgoingSound();
             }
        }.start();
    }

    public void cancelRintoneTimer(){
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
    }

    public void endCall(){
        try
        {
            if(MyApplication.getInstance().eventManager != null){
                MyApplication.getInstance().eventManager.hangup();
            }
        }catch (Exception e){
            Toast.makeText(activity, "Something went wrong!", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private static long startTime = 0;
    private static Handler handler = new Handler();
    private static Runnable runnable;

    public void startTimer() {
        startTime = System.currentTimeMillis();
        runnable = new Runnable() {
            @Override
            public void run() {
                long elapsedTime = System.currentTimeMillis() - startTime;
                int seconds = (int) (elapsedTime / 1000);
                int minutes = seconds / 60;
                seconds = seconds % 60;
                Log.d("CallTimer", String.format("Time elapsed: %02d:%02d", minutes, seconds));
                tvIncomingCallStatus.setText(String.format("%02d:%02d", minutes, seconds));
                handler.postDelayed(this, 1000);
            }
        };

        handler.postDelayed(runnable, 1000);
    }

    public void stopTimer() {
        handler.removeCallbacks(runnable);
        Log.d("CallTimer", "Timer stopped");
    }

    private MediaPlayer mediaPlayer;

    public void playOutgoingSound(Context context) {
        mediaPlayer = MediaPlayer.create(context, R.raw.outgoing_call); // Replace with your file

        if (mediaPlayer != null) {
            AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);

            if (audioManager != null) {
                audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION);
                audioManager.setSpeakerphoneOn(false);
            }
            mediaPlayer.setLooping(true); // Loop the ringback tone
            mediaPlayer.start();
        }
    }

    public void stopOutgoingSound() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }


}