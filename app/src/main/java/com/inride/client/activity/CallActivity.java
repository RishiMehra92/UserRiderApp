package com.inride.client.activity;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.media.AudioManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.inride.client.Models.LoginOtp.LastEngagementInfo;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.common.Preferences;
import com.inride.client.common.PushFlags;
import com.inride.client.incomingcall.ChatNotificationRequest;
import com.inride.client.incomingcall.IncomingConstants;
import com.inride.client.incomingcall.NotificationMessageRequest;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.sip.app.EventManager;
import com.squareup.picasso.Picasso;

import org.json.JSONObject;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CallActivity extends BaseActivity implements View.OnClickListener {

    ImageView imgSpeaker , imgMute;
    ImageView imgEndCall;
    TextView callstatus;
    int microphoneImages[]  = new int[]{R.drawable.unmute,R.drawable.mute};
    int speakerColors[]     = new int[]{Color.parseColor("#aaaaaa"),Color.parseColor("#000000")};
    String myId , myPassword , domain ,otheruseruri , otherusername;
    EventManager eventManager;
    AudioManager mAudioMgr;
    boolean isIncoming = false;
    public static BaseActivity activity;
    Context mContext;
    LastEngagementInfo lastEngagementInfo;
    String driverName = "Inride";
    String driverID = "";
    String driverImage = "";
    TextView tvDriverName;
    CircleImageView imgDriverImage;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_call_driver);
        mContext = this;
        tvDriverName   = findViewById(R.id.tvDriverName);
        imgDriverImage   = findViewById(R.id.imgDriverImage);
        callstatus   = findViewById(R.id.tvTimer);
        imgSpeaker   = findViewById(R.id.imgSpeaker);
        imgMute      = findViewById(R.id.imgMute);
        imgEndCall   = findViewById(R.id.imgEndCall);

        imgSpeaker.setOnClickListener(this);
        imgMute.setOnClickListener(this);
        imgEndCall.setOnClickListener(this);
        mAudioMgr           = (AudioManager)getSystemService(Context.AUDIO_SERVICE);

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, 2);
        }

        if(!Preferences.get(mContext,Preferences.LAST_ENGAGEMENT_DATA).equals("")) {
            Gson gson = new GsonBuilder().create();
            lastEngagementInfo = gson.fromJson(Preferences.get(mContext, Preferences.LAST_ENGAGEMENT_DATA), new TypeToken<LastEngagementInfo>() {
            }.getType());
            driverID = lastEngagementInfo.getDriverId()+"";
            driverName = lastEngagementInfo.getUserName();
            driverImage = lastEngagementInfo.getUserImage();
            tvDriverName.setText(driverName);

            if(driverImage != null && !driverImage.equalsIgnoreCase("")){
                Picasso.get()
                        .load(driverImage)
                        .into(imgDriverImage);
            }
        }

        intiateCall();

        LocalBroadcastManager.getInstance(this).registerReceiver(mMessageReceiver,new IntentFilter(EventManager.BROADCAST_EVENT));
        try
        {
            JSONObject jsonObject   = new JSONObject("{}");
            String loginData        = getIntent().getStringExtra(IncomingConstants.MY_SIP_LOGIN);
            if(loginData != null)
            {
                acknowledgeReadyToReceiveCall();
                callstatus.setText("Connecting");
                jsonObject          = new JSONObject(loginData);
                isIncoming          = true;
            }
            else
                jsonObject          = getBookingDataAPI();
            myId                    = jsonObject.getString("myid");
            myPassword              = jsonObject.getString("mypassword");
            domain                  = jsonObject.getString("domain");
            otheruseruri            = jsonObject.getString("otheruseruri");
            otherusername           = jsonObject.getString("otherusername");
            eventManager            = new EventManager(this , myId , myPassword , domain);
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


    private BroadcastReceiver mMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    int event = intent.getIntExtra(EventManager.BROADCAST_VALUE,-1);
                    if(event == EventManager.REG_FAILED)
                    {
                        callstatus.setText("Failed");
                        Toast.makeText(CallActivity.this , "Unable to connect to the server",Toast.LENGTH_SHORT).show();
                        finish();
                    }
                    else if(event == EventManager.REGISTERED && !isIncoming)
                    {
                        /* now inform the server to send push to receiver */
                        informServerToSendPushtoCallee();
                        callstatus.setText("Connecting");
                    }
                    else if(event == PushFlags.START_OUTGOING.getOrdinal())
                    {
                        eventManager.call(otheruseruri);
                    }
                    else if(event == EventManager.REGISTERED && isIncoming)
                    {
                        callstatus.setText("Connecting...");
                    }
                    else if(event == EventManager.INCOMINGCALL)
                    {
                        callstatus.setText(otherusername);
                        eventManager.accept();
                    }
                    else if(event == EventManager.RINGING)
                    {
                        callstatus.setText("Ringing");
                    }
                    else if(event == EventManager.CALL_PICKEDUP)
                    {
                        callstatus.setText("Connected");
                    }
                    else if(event == EventManager.REMOTE_HANGUP)
                    {
                        callstatus.setText("Disconnected");
                        finish();
                    }
                }
            });

        }
    };


    @Override
    public void onClick(View view) {
        int id = view.getId();
        if(id == R.id.imgSpeaker)
        {
            Log.e("AndroidRuntime","Speaker :: "+mAudioMgr.isSpeakerphoneOn());
            if(mAudioMgr.isSpeakerphoneOn()){
                mAudioMgr.setSpeakerphoneOn(false);
                mAudioMgr.setMode(AudioManager.MODE_IN_COMMUNICATION);
                imgSpeaker.setImageDrawable(mContext.getDrawable(R.drawable.speaker));
            }else{
                mAudioMgr.setSpeakerphoneOn(true);
                mAudioMgr.setMode(AudioManager.MODE_IN_COMMUNICATION);
                imgSpeaker.setImageDrawable(mContext.getDrawable(R.drawable.speaker_mic));
            }
        }
        else if(id == R.id.imgMute)
        {
            Log.e("AndroidRuntime","Microphone :: "+mAudioMgr.isSpeakerphoneOn());
            if(mAudioMgr.isMicrophoneMute()){
                mAudioMgr.setMicrophoneMute(false);
                mAudioMgr.setMode(AudioManager.MODE_IN_COMMUNICATION);
                imgMute.setImageDrawable(mContext.getDrawable(R.drawable.unmute));
            }else{
                mAudioMgr.setMicrophoneMute(true);
                mAudioMgr.setMode(AudioManager.MODE_IN_COMMUNICATION);
                imgMute.setImageDrawable(mContext.getDrawable(R.drawable.mute));
            }
        }
        else if(id == R.id.imgEndCall)
        {
            try
            {
                if(eventManager != null){
                    eventManager.hangup();
                }
                finish();
            }catch (Exception e){
                e.printStackTrace();
            }
        }

    }

    @Override
    protected void onDestroy() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(mMessageReceiver);
        activity = null;
        super.onDestroy();
    }

    /* this is assumed api call , here its expected to send required data for the call */
    JSONObject getBookingDataAPI() throws Exception
    {
        /* using a sample string from api , you can use anything if you want */
        String sampleResponse   = "{\"myid\":\"2176\",\"mypassword\":\"Passksa2176\",\"domain\":\"5.189.143.211:9001\",\"otheruseruri\":\"sip:1234@5.189.143.211:9001\",\"otherusername\":\"Caller 1234\"}";;
        /* ending assumption */
        JSONObject jsonObject   = new JSONObject(sampleResponse);
        return jsonObject;
    }

    void informServerToSendPushtoCallee()
    {

    }

    void acknowledgeReadyToReceiveCall()
    {
        /* Acknowledge that call ui is loaded and registered , now intiate the call eventmanager.call() from the other ( by sending push to it or listening on socket from other end )  */
    }

    public void intiateCall() {

        if (MyApplication.getInstance().isOnline()) {
            ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
            String access_token =    Preferences.get(context, Preferences.ACCESS_TOKEN);

            ChatNotificationRequest chatNotificationRequest = new ChatNotificationRequest();
            chatNotificationRequest.setAccess_token(access_token);
            chatNotificationRequest.setNotification_flag(1323);
            chatNotificationRequest.setUser_id(Integer.parseInt(driverID));
            chatNotificationRequest.setSender_name(Preferences.get(mContext,Preferences.USER_NAME));
            chatNotificationRequest.setSender_image(Preferences.get(mContext,Preferences.USER_IMAGE));

            NotificationMessageRequest notificationMessageRequest = new NotificationMessageRequest();
            notificationMessageRequest.setMyid(Preferences.get(context,Preferences.KEY_USER_ID));
            notificationMessageRequest.setMypassword(Preferences.get(context,Preferences.KEY_USER_ID));
            notificationMessageRequest.setDomain(Preferences.get(context,Preferences.KEY_SIP_SERVER));
            String otherUserUri = driverID+"@"+Preferences.get(context,Preferences.KEY_SIP_SERVER);
            notificationMessageRequest.setOtheruseruri(otherUserUri);
            notificationMessageRequest.setOtherusername(driverName);

            chatNotificationRequest.setNotification_title("Calling");

            Gson gson = new Gson();
            String json = gson.toJson(notificationMessageRequest);

            chatNotificationRequest.setNotification_message(json);
            chatNotificationRequest.setUser_type(0);


            Call<JsonObject> resultCall = apiInterface.sendChatNotification(chatNotificationRequest);
            resultCall.enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {


                }

                @Override
                public void onFailure(Call<JsonObject> call, Throwable t) {
                    if (!isDialodShow()){
                        somethingWentWrongDialog();
                    }
                }
            });
        }

    }



}