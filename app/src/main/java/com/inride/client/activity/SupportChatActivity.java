package com.inride.client.activity;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaRecorder;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.provider.Settings;
import android.telephony.PhoneNumberFormattingTextWatcher;
import android.text.Editable;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.canhub.cropper.CropImageContract;
import com.canhub.cropper.CropImageContractOptions;
import com.canhub.cropper.CropImageOptions;
import com.canhub.cropper.CropImageView;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.inride.client.Account.ImageUtil;
import com.inride.client.BuildConfig;
import com.inride.client.HomeUtil;
import com.inride.client.Models.SettleUserDebt;
import com.inride.client.Models.chatscreen.ChatListModel;
import com.inride.client.Models.chatscreen.SupportChatListModel;
import com.inride.client.Models.supportchat.SupportHistoryModel;
import com.inride.client.R;
import com.inride.client.RideIssueSupport.RideSuccessIssueSupportActivity;
import com.inride.client.Utils.MyApplication;
import com.inride.client.adapters.ChatAdapter;
import com.inride.client.adapters.ShortMessageAdapter;
import com.inride.client.adapters.SupportChatAdapter;
import com.inride.client.adapters.SupportMessageAdapter;
import com.inride.client.common.Preferences;
import com.inride.client.common.Utils;
import com.inride.client.help.ReportIssueVoiceActivity;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.retrofit.ApiResponseFlags;
import com.inride.client.socketcode.CustomerArrivedSocket;
import com.inride.client.socketcode.CustomerSupportArrivedSocket;
import com.inride.client.socketcode.SocketConstant;
import com.inride.client.socketcode.SocketManager;
import com.inride.client.socketcode.SocketRequestManager;
import com.payment.paymentsdk.sharedclasses.sealed.a;
import com.squareup.picasso.Picasso;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import de.hdodenhof.circleimageview.CircleImageView;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SupportChatActivity extends BaseActivity implements SocketRequestManager.EmitSuccessCallback_ReceiveSupportMessage {
    RelativeLayout rr_back;
    RecyclerView recyclerChatList;
    SupportChatAdapter supportChatAdapter;
    String engagementID = "";
    String customerID = "";
    String reciverIDName = "";
    EditText etMessage;
    RelativeLayout relBottomFixMessage;
    ImageView imgSend;
     Context mContext = this;
    List<SupportChatListModel> mMessageList = new ArrayList<>();
    String threadId = "";
    String userImage;
    CircleImageView profile_image ;
    private static final int REQUEST_ID_PERMISSIONS = 1010;

    String IssueHeading ="";
    String date ="";
    int support_id = 0;
    int ticket_status = -1;
    RelativeLayout rr_editview;
    private ApiInterface apiInterface;
    TextView tvTitle;
    ImageView imgAttachement;
    private static final String[] permissionsArray = {Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE};
    File mPhotoFile = null;
    Uri photoTakenUri;
    ImageView imgProfilee;
    MediaRecorder mRecorder;
    String outPath;

    TextView tvTimer;
    ImageView imgDelete;
    ImageView imgRecording;
    LinearLayout llRecordingDot;
    LinearLayout llRecroding;
    ImageView imgRedDot;

    private Handler timerHandler = new Handler();
    private Runnable timerRunnable;
    private long startTime = 0;

    int left;
    int top;
    int right;
    int bottom;
    private boolean isRecording = false;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_support);

        apiInterface = ApiClient.getClient().create(ApiInterface.class);

        Intent in = getIntent();

        IssueHeading = in.getStringExtra("Issue");
        date = in.getStringExtra("date");
        support_id = in.getIntExtra("support_id",0);
        ticket_status = in.getIntExtra("ticket_status",-1);
        engagementID = getIntent().getStringExtra("engagementID");

        profile_image = findViewById(R.id.profile_image);
        tvTitle = findViewById(R.id.tvTitle);
        imgAttachement = findViewById(R.id.imgAttachement);
        imgProfilee = findViewById(R.id.imgProfilee);

        tvTitle.setText(mContext.getString(R.string.team_inride)+" #"+engagementID);
        HashMap<String, String> params = new HashMap<String, String>();
        params.put("engagement_id", engagementID);
        Log.i("Akter--", "ReceiveMessage param=" + new JSONObject(params)+"");

//        MyApplication.REF_SMART_APPLICATION.getSocketRequestManager().emitSocketEvent_ReceiveSupportMessage(
//                SocketConstant.CHANNEL_GET_SUPPORT_LIST, new JSONObject(params));

        init();
        etMessage.requestFocus();

        imgAttachement.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int currentapiVersion = Build.VERSION.SDK_INT;
                // if current version is M or greater than M
                if(currentapiVersion >= Build.VERSION_CODES.TIRAMISU){
                    String[] permissionsArray = {Manifest.permission.CAMERA,
                            Manifest.permission.READ_MEDIA_IMAGES,
                            Manifest.permission.READ_MEDIA_VIDEO};

                    if (com.inride.client.Utils.Utils.hasPermissions(mContext, permissionsArray)) {
                        callCropCamera();
                    } else {
                        Toast.makeText(mContext, getResources().getString(R.string.grant_permission), Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent();
                        intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                        Uri uri = Uri.fromParts("package", getPackageName(), null);
                        intent.setData(uri);
                        startActivity(intent);
                    }
                }else{
                    if (com.inride.client.Utils.Utils.hasPermissions(mContext, permissionsArray)) {
                        callCropCamera();
                    } else {
                        Toast.makeText(mContext, getResources().getString(R.string.grant_permission), Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent();
                        intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                        Uri uri = Uri.fromParts("package", getPackageName(), null);
                        intent.setData(uri);
                        startActivity(intent);
                    }
                }
            }
        });

        // FlexboxLayoutManager layoutManager = new FlexboxLayoutManager(getApplicationContext());
        //  layoutManager.setFlexDirection(FlexDirection.ROW);
        //  layoutManager.setJustifyContent(JustifyContent.FLEX_START);

        Utils.showKeyboard(this, etMessage);
    }

    private void init(){

        rr_editview = findViewById(R.id.rr_editview);
        etMessage = findViewById(R.id.etMessage);
        imgSend = findViewById(R.id.imgSend);
        imgRecording = findViewById(R.id.imgRecording);
        llRecroding = findViewById(R.id.llRecroding);
        imgRedDot = findViewById(R.id.imgRedDot);
        relBottomFixMessage = findViewById(R.id.relBottomFixMessage);
        relBottomFixMessage.setVisibility(View.GONE);
         recyclerChatList = findViewById(R.id.recyclerChatList);

        tvTimer = findViewById(R.id.tvTimer);
        imgDelete = findViewById(R.id.imgDelete);
        llRecordingDot = findViewById(R.id.llRecordingDot);

         left   = imgRecording.getPaddingLeft();
         top    = imgRecording.getPaddingTop();
         right  = imgRecording.getPaddingRight();
         bottom = imgRecording.getPaddingBottom();

        recyclerChatList.setHasFixedSize(true);
        blink(imgRedDot);

        imgDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                llRecroding.setVisibility(View.GONE);
                etMessage.setVisibility(View.VISIBLE);
                imgSend.setVisibility(View.GONE);
                imgRecording.setVisibility(View.VISIBLE);
                stopRecording();
            }
        });

        LinearLayoutManager manager = new LinearLayoutManager(getApplicationContext());
        manager.setReverseLayout(true);
        recyclerChatList.smoothScrollToPosition(0);
        recyclerChatList.setLayoutManager(manager);
        rr_back = findViewById(R.id.rr_back);

        if(ticket_status == 1){
            rr_editview.setVisibility(View.GONE);
        }else{
            rr_editview.setVisibility(View.VISIBLE);
        }

        // Initial Message
        Log.e("ticket_status-Support",ticket_status+"");
        if(ticket_status == -1){
            supportChatAdapter = new SupportChatAdapter(mContext,mMessageList);
            recyclerChatList.setAdapter(supportChatAdapter);

            HashMap<String, String> params = new HashMap<String, String>();
            params.put("sender_id", Preferences.get(mContext,Preferences.KEY_USER_ID));
            params.put("receiver_id",  "1");
            params.put("message", "" + IssueHeading);
            params.put("engagement_id", engagementID);

            params.put("sender_type", "2");
            params.put("receiver_type", "1");
            params.put("message_type", "1");
            params.put("option_id", support_id+"");
            params.put("locale", Preferences.get(mContext,Preferences.KEY_LANGUAGE));

            Log.i("Akter--", "InitialMessage param=" + new JSONObject(params)+"");

            MyApplication.REF_SMART_APPLICATION.getSocketRequestManager().emitSocketEvent_SendSupportMessage(
                    SocketConstant.CHANNEL_CHAT_ON_ENGAGEMENT, new JSONObject(params), 11);

            SupportChatListModel supportChatListModel = new SupportChatListModel();
            supportChatListModel.setMessage(IssueHeading);
            supportChatListModel.setSenderId(Integer.parseInt(Preferences.get(mContext,Preferences.KEY_USER_ID)));
            //supportChatListModel.setCreatedAt();
            supportChatListModel.setMessageType(1);
            supportChatListModel.setSenderType(2);
            mMessageList.add(0,supportChatListModel);

            supportChatAdapter.addAll(mMessageList);
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    recyclerChatList.smoothScrollToPosition(0);
                }
            },500);

            submitFeedback();
        }


        rr_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
               Intent i = new Intent(mContext,HomeActivity.class);
               startActivity(i);
            }
        });

        imgSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(llRecroding.getVisibility() == View.VISIBLE){
                    if(outPath != null){
                        File filetoSend = new File(outPath);
                        sendAudioToS3(filetoSend,"Audio");

                        llRecroding.setVisibility(View.GONE);
                        etMessage.setVisibility(View.VISIBLE);
                        imgSend.setVisibility(View.GONE);
                        imgRecording.setVisibility(View.VISIBLE);

                    }else{
                        Toast.makeText(mContext, "Something went wrong Please record again", Toast.LENGTH_SHORT).show();
                    }
                }else{
                    if(!etMessage.getText().toString().trim().equals("")){

                        HashMap<String, String> params = new HashMap<String, String>();
                        params.put("message", "" + etMessage.getText().toString().trim());
                        params.put("engagement_id", engagementID);

                        params.put("sender_id", Preferences.get(mContext,Preferences.KEY_USER_ID));
                        params.put("receiver_id",  "1");
                        params.put("sender_type", "2");
                        params.put("receiver_type", "1");
                        params.put("message_type", "1");




                        params.put("locale", Preferences.get(mContext,Preferences.KEY_LANGUAGE));

                        Log.i("Akter--", "SendMessage param=" + new JSONObject(params)+"");

                        MyApplication.REF_SMART_APPLICATION.getSocketRequestManager().emitSocketEvent_SendSupportMessage(
                                SocketConstant.CHANNEL_CHAT_ON_ENGAGEMENT, new JSONObject(params), 11);

                        SupportChatListModel supportChatListModel = new SupportChatListModel();

                        supportChatListModel.setMessage(etMessage.getText().toString().trim());
                        supportChatListModel.setSenderId(Integer.parseInt(Preferences.get(mContext,Preferences.KEY_USER_ID)));
                        //supportChatListModel.setCreatedAt();
                        supportChatListModel.setMessageType(1);
                        supportChatListModel.setSenderType(2);
                        mMessageList.add(0,supportChatListModel);
                        supportChatAdapter.addAll(mMessageList);
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                recyclerChatList.smoothScrollToPosition(0);
                            }
                        },500);

                        etMessage.setText("");

                    }
                }
            }
        });
        String lang =   Preferences.get(this, Preferences.KEY_LANGUAGE);


        etMessage.addTextChangedListener(new PhoneNumberFormattingTextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                Log.e("test", "test");
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // nothing to do here =D


                if (s.length() > 0) {
                    imgRecording.setVisibility(View.GONE);
                    imgSend.setVisibility(View.VISIBLE);
                } else {
                    imgRecording.setVisibility(View.VISIBLE);
                    imgSend.setVisibility(View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        imgRecording.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        if (!checkStoragePermission()) {
                            requestStoragePermission();
                        }else{
                            imgRecording.setPadding(0, 0, 0, 0); // shrink look
                            llRecordingDot.setVisibility(View.VISIBLE);
                            imgDelete.setVisibility(View.GONE);
                            llRecroding.setVisibility(View.VISIBLE);
                            etMessage.setVisibility(View.GONE);
                            imgRecording.setImageResource(R.drawable.red_mic);
                            startRecording();
                            animateButton(imgRecording, 0.96f); // Increase size

                            startTime = System.currentTimeMillis();
                            timerRunnable = new Runnable() {
                                @Override
                                public void run() {
                                    long millis = System.currentTimeMillis() - startTime;
                                    int seconds = (int) (millis / 1000);
                                    int minutes = seconds / 60;
                                    seconds = seconds % 60;
                                    tvTimer.setText(String.format("%02d:%02d", minutes, seconds));

                                    timerHandler.postDelayed(this, 1000);
                                }
                            };
                            timerHandler.postDelayed(timerRunnable, 0);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (!checkStoragePermission()) {
                            requestStoragePermission();
                        }else{
                            imgRecording.setPadding(left, top, right, bottom);
                            llRecordingDot.setVisibility(View.GONE);
                            imgDelete.setVisibility(View.VISIBLE);
                            imgRecording.setImageResource(R.drawable.mic_blue);
                            imgRecording.setVisibility(View.GONE);
                            imgSend.setVisibility(View.VISIBLE);
                            stopRecording();
                            animateButton(imgRecording, 1.0f); // Reset size
                            timerHandler.removeCallbacks(timerRunnable);
                        }

                        return true;
                }
                return false;
            }
        });


        getChatHistory();


        MyApplication.REF_SMART_APPLICATION.getSocketRequestManager()
                .setEmitSuccessCallback_SendSupportMessage(new SocketRequestManager.EmitSuccessCallback_SendSupportMessage() {
                    @Override
                    public void onEmitSuccessCallback_SendSupportMessage(JSONObject object) throws JSONException {
                        Log.w("setEmitSuccessCallback_SendMessage",  object.toString());

                        /*try{
                            JSONObject jsonObject1 = object.getJSONObject("send_message");
                            ChatListModel chatListModel = new ChatListModel();
                            chatListModel.setMessage(jsonObject1.getString("message"));
                            chatListModel.setReceiverId(jsonObject1.getInt("receiver_id"));
                            chatListModel.setSenderId(jsonObject1.getInt("sender_id"));
                            chatListModel.setCreatedAt(jsonObject1.getString("created_at"));
                            chatListModel.setChatMessageId(jsonObject1.getInt("chat_message_id"));
                            mMessageList.add(0,chatListModel);
                            supportChatAdapter.notifyDataSetChanged();
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    recyclerChatList.smoothScrollToPosition(0);
                                }
                            },500);
                            // recyclerChatList.smoothScrollToPosition(chatAdapter.getItemCount() - 1);
                        }catch (Exception e){
                            e.printStackTrace();
                        }*/
                    }

                });



        MyApplication.REF_SMART_APPLICATION.getSocketRequestManager()
                .setEmitSuccessCallback_ReceiveSupportMessage(new SocketRequestManager.EmitSuccessCallback_ReceiveSupportMessage() {
                    @Override
                    public void onEmitSuccessCallback_ReceiveSupportMessage(JSONArray jsonArray) throws JSONException {
                         Log.w("setEmitSuccessCallback_ListOfMessages",  jsonArray.toString()+"");
                        try{
                            if(jsonArray != null && jsonArray.length() > 0){
                                for (int i=0;i<jsonArray.length();i++){
                                    JSONObject jsonObject1 = jsonArray.getJSONObject(i);
                                    SupportChatListModel supportChatListModel = new SupportChatListModel();

                                    supportChatListModel.setMessage(jsonObject1.getString("message"));
                                    supportChatListModel.setSenderId(jsonObject1.getInt("sender_id"));
                                    supportChatListModel.setCreatedAt(jsonObject1.getString("created_at"));
                                    supportChatListModel.setMessageType(jsonObject1.getInt("message_type"));
                                    supportChatListModel.setSenderType(jsonObject1.getInt("sender_type"));
                                    supportChatListModel.setId(jsonObject1.getInt("id"));



                                    HashMap<String, String> params = new HashMap<String, String>();
                                    params.put("user_id", Preferences.get(mContext,Preferences.KEY_USER_ID));
                                    mMessageList.add(supportChatListModel);

                                    Log.w("setEmitSuccessCallback_mMessageList",  mMessageList.size()+"");

                                }
                                supportChatAdapter.notifyDataSetChanged();
                                new Handler().postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        recyclerChatList.smoothScrollToPosition(0);
                                    }
                                },500);
                                // recyclerChatList.smoothScrollToPosition(chatAdapter.getItemCount() - 1);
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }


                });


    }


    private boolean checkStoragePermission() {
        int currentapiVersion = Build.VERSION.SDK_INT;
        // if current version is M or greater than M
        if (currentapiVersion >= Build.VERSION_CODES.TIRAMISU) {
            return (ActivityCompat.checkSelfPermission(mContext,
                            android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED);
        } else {
            return (ActivityCompat.checkSelfPermission(mContext,
                            Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED);
        }

    }

    private void requestStoragePermission() {
        int currentapiVersion = Build.VERSION.SDK_INT;
        // if current version is M or greater than M
        if (currentapiVersion >= Build.VERSION_CODES.TIRAMISU) {

            String[] array = {
                    Manifest.permission.RECORD_AUDIO
            };

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                requestPermissions(array, REQUEST_ID_PERMISSIONS);
            }
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},
                        REQUEST_ID_PERMISSIONS);
            }
        }

    }


    @Override
    protected void onResume() {
        super.onResume();
        MyApplication.REF_SMART_APPLICATION.getSocketRequestManager().connectSocket(this);
    }


    @Override
    protected void onStart() {
        try {
            super.onStart();
            if (!EventBus.getDefault().isRegistered(this)) {
                EventBus.getDefault().register(this);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onDestroy() {
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
        super.onDestroy();
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(CustomerSupportArrivedSocket customerSupportArrivedSocket) {
        Log.e("Priyanshu",customerSupportArrivedSocket.toString());

        if(engagementID.equalsIgnoreCase(customerSupportArrivedSocket.getData().getEngagement_id())){
            if(customerSupportArrivedSocket.getData().getSenderType().equalsIgnoreCase("3")){
                ticket_status = 0;
            }
            SupportChatListModel supportChatListModel = new SupportChatListModel();
            supportChatListModel.setMessage(customerSupportArrivedSocket.getData().getMessage());
            supportChatListModel.setSenderId(1);
            supportChatListModel.setCreatedAt(customerSupportArrivedSocket.getData().getCreated_at());
            supportChatListModel.setMessageType(customerSupportArrivedSocket.getData().getMessageType());
            supportChatListModel.setSenderType(1);
            mMessageList.add(0,supportChatListModel);
            supportChatAdapter.addAll(mMessageList);
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    recyclerChatList.smoothScrollToPosition(0);
                }
            },500);
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(Map data) {

        Log.e("Kamleshji", "" + data);
        if (data != null) {
            String message = String.valueOf(data.get("message"));
            try {
                JSONObject jsonObject1 = new JSONObject(message);
                try{
                    if(jsonObject1.getString("engagement_id").equalsIgnoreCase(engagementID)){
                        SupportChatListModel supportChatListModel = new SupportChatListModel();
                        supportChatListModel.setMessage(jsonObject1.getString("message"));
                        supportChatListModel.setSenderId(jsonObject1.getInt("sender_id"));
                        supportChatListModel.setSenderType(jsonObject1.getInt("sender_type"));
                        supportChatListModel.setMessageType(jsonObject1.getInt("message_type"));
                        supportChatListModel.setCreatedAt(jsonObject1.getString("created_at"));

                        boolean isMsgInserted = true;
                        if(isMsgInserted){
                            mMessageList.add(0,supportChatListModel);
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    recyclerChatList.smoothScrollToPosition(0);
                                }
                            },500);
                        }
                        supportChatAdapter.addAll(mMessageList);
                    }

                }catch (Exception e){
                    e.printStackTrace();
                }

            }catch (Exception e){
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onEmitSuccessCallback_ReceiveSupportMessage(JSONArray object) throws JSONException {

    }

    private void submitFeedback() {
        if (MyApplication.getInstance().isOnline()) {
            try {
                String access_token =    Preferences.get(mContext, Preferences.ACCESS_TOKEN);
                HashMap<String,String> params = new HashMap<>();
                params.put("access_token", access_token);
                params.put("support_feedback_text", IssueHeading);
                params.put("issue_title", IssueHeading);
                params.put("support_id", ""+support_id);
                params.put("engagement_id", ""+engagementID);
                params.put("ride_date", date);


                new HomeUtil().putDefaultParams(params);
                Log.i("ScheduledRide","getAllUpcomingRide : params : "+params);

                Call<SettleUserDebt> resultCall = apiInterface.generateSupportTicket(params);
                resultCall.enqueue(new Callback<SettleUserDebt>() {
                    @Override
                    public void onResponse(Call<SettleUserDebt> call, Response<SettleUserDebt> response) {
                        Log.i("ResponseGenerteTicket", "" + response.body());
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                getChatHistory();
                            }
                        },1000);

                    }
                    @Override
                    public void onFailure(Call<SettleUserDebt> call, Throwable t) {
                        somethingWentWrongDialog();
                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    private void getChatHistory() {
        String url = SocketConstant.SERVER_URL_REQUEST+"/v8/customer/rides/get-ride-chat";
        if (MyApplication.getInstance().isOnline()) {
            try {
                String access_token =    Preferences.get(mContext, Preferences.ACCESS_TOKEN);
                HashMap<String,String> params = new HashMap<>();
                params.put("access_token", access_token);
                params.put("engagement_id", ""+engagementID);
                params.put("page", ""+1);
                params.put("record_par_page", "20");

                new HomeUtil().putDefaultParams(params);
                Log.i("ScheduledRide","getAllUpcomingRide : params : "+params);

                Call<SupportHistoryModel> resultCall = apiInterface.getRideChat(url,params);
                resultCall.enqueue(new Callback<SupportHistoryModel>() {
                    @Override
                    public void onResponse(Call<SupportHistoryModel> call, Response<SupportHistoryModel> response) {
                        if(response.body() != null &&  response.body().getFlag() != null && response.body().getFlag() == 200){
                            mMessageList = response.body().getData().getChatHistory();
                            if(supportChatAdapter != null){
                                supportChatAdapter.addAll(mMessageList);
                               // supportChatAdapter.notifyDataSetChanged();
                            }else{
                                supportChatAdapter = new SupportChatAdapter(mContext,mMessageList);
                                recyclerChatList.setAdapter(supportChatAdapter);
                            }

                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    recyclerChatList.smoothScrollToPosition(0);
                                }
                            },500);
                        }
                    }
                    @Override
                    public void onFailure(Call<SupportHistoryModel> call, Throwable t) {
                        t.printStackTrace();
                        somethingWentWrongDialog();
                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void callCropCamera() {
        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setTitle(mContext.getString(R.string.lbl_set_profile_photo));

        // add a list
        String[] animals = {mContext.getString(R.string.lbl_take_camera_picture), mContext.getString(R.string.lbl_choose_from_gallery)};
        builder.setItems(animals, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                switch (which) {
                    case 0:
                        takePhoto();
                        break;
                    case 1:
                        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                        startForResultFromGallery.launch(intent);
                        break;
                }
            }
        });
        // create and show the alert dialog
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void takePhoto() {
        String uuid = UUID.randomUUID().toString();
        File outputDir = getCacheDir();
        try {
            mPhotoFile = File.createTempFile(uuid, ".jpg", outputDir);
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
        try {
            photoTakenUri = FileProvider.getUriForFile(Objects.requireNonNull(
                            getApplicationContext()),
                    BuildConfig.APPLICATION_ID + ".provider", mPhotoFile);
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return;
        }

        takeAPhoto.launch(photoTakenUri);
    }

    ActivityResultLauncher<Uri> takeAPhoto = registerForActivityResult(
            new ActivityResultContracts.TakePicture(), result ->
            {
                if (!result)
                    return;
                cropImageIntent(photoTakenUri);
            });

    private ActivityResultLauncher startForResultFromGallery = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
        @Override
        public void onActivityResult(ActivityResult result) {
            if (result.getResultCode() == Activity.RESULT_OK) {
                try {
                    if (result.getData() != null) {
                        Uri selectedImageUri = result.getData().getData();
                        cropImageIntent(selectedImageUri);
                    }
                } catch (Exception exception) {
                    Log.d("TAG", "" + exception.getLocalizedMessage());
                }
            }
        }
    });

    private void cropImageIntent(Uri selectedImageUri) {

        CropImageContractOptions options = new CropImageContractOptions(selectedImageUri, new CropImageOptions());
        cropImage.launch(options);
    }


    private final ActivityResultLauncher<CropImageContractOptions> cropImage =
            registerForActivityResult(new CropImageContract(), new ActivityResultCallback<CropImageView.CropResult>() {
                @Override
                public void onActivityResult(CropImageView.CropResult result) {
                    if (result.isSuccessful()) {
                        try {
                            Uri selectedImageUri = result.getUriContent();
                            Bitmap bitmap = BitmapFactory.decodeStream(getBaseContext().getContentResolver().openInputStream(selectedImageUri));
                            imgProfilee.setImageBitmap(bitmap);
                            saveImage(bitmap);
                        } catch (FileNotFoundException e) {
                            e.printStackTrace();
                        }
                    }
                }
            });


    public String saveImage(Bitmap myBitmap) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        myBitmap.compress(Bitmap.CompressFormat.JPEG, 30, bytes);
        //   File wallpaperDirectory = new File(
        //           Environment.getExternalStorageDirectory() + IMAGE_DIRECTORY);
        File wallpaperDirectory = new File(mContext.getExternalFilesDir(null).getAbsolutePath());

        if (!wallpaperDirectory.exists()) {
            wallpaperDirectory.mkdirs();
        }

        try {
            File f = new File(wallpaperDirectory, Calendar.getInstance()
                    .getTimeInMillis() + ".jpg");
            f.createNewFile();
            FileOutputStream fo = new FileOutputStream(f);
            fo.write(bytes.toByteArray());
            MediaScannerConnection.scanFile(mContext,
                    new String[]{f.getPath()},
                    new String[]{"image/jpeg"}, null);
            fo.close();

            sendAudioToS3(f,"Image");

            return f.getAbsolutePath();
        } catch (IOException e1) {
            e1.printStackTrace();
        }
        return "";
    }

    public void sendAudioToS3(File mFlie,String type) {
        try {
            //imgWaiting.setVisibility(View.VISIBLE);
            //txt_submit.setVisibility(View.GONE);

            RequestBody imgBody = RequestBody.create(MediaType.parse("audio/*"),mFlie);
            MultipartBody.Part part = MultipartBody.Part.createFormData("file", mFlie.getName(), imgBody);

            ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
            HashMap<String, RequestBody> params = new HashMap<String, RequestBody>();

            //new HomeUtil().putDefaultParams(params);
            Log.i("callDriverProfile-Prams", "" + new JSONObject(params));
            //  String url = "https://payout.in-ride.com/audio/upload_img_to_s3";
            String url = Preferences.get(mContext,Preferences.PAYOUT_BASE_URL)+"audio/upload_img_to_s3";
            Call<JsonObject> resultCall = apiInterface.uploadVoiceNote(url,params,part);
            resultCall.enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                    try{
                        JSONObject jObj = new JSONObject(response.body().toString());
                        if(jObj.getInt("status") == 143){
                            String url = jObj.getString("url");

                            ticket_status = 0;
                            SupportChatListModel supportChatListModel = new SupportChatListModel();
                            supportChatListModel.setMessage(url);
                            supportChatListModel.setSenderId(Integer.parseInt(Preferences.get(mContext,Preferences.KEY_USER_ID)));
                            supportChatListModel.setCreatedAt("now");
                            if(type.equalsIgnoreCase("Image")){
                                supportChatListModel.setMessageType(2);
                            }else if(type.equalsIgnoreCase("Audio")){
                                supportChatListModel.setMessageType(3);
                            }
                            supportChatListModel.setSenderType(2);
                            mMessageList.add(0,supportChatListModel);
                            supportChatAdapter.addAll(mMessageList);
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    recyclerChatList.smoothScrollToPosition(0);
                                }
                            },500);

                            HashMap<String, String> params = new HashMap<String, String>();
                            params.put("sender_id", Preferences.get(mContext,Preferences.KEY_USER_ID));
                            params.put("receiver_id",  "1");
                            params.put("message", "" + url);
                            params.put("engagement_id", engagementID);

                            params.put("sender_type", "2");
                            params.put("receiver_type", "1");
                            if(type.equalsIgnoreCase("Image")){
                                params.put("message_type", "2");
                            }else if(type.equalsIgnoreCase("Audio")){
                                params.put("message_type", "3");
                            }

                            JSONObject jsonObject = new JSONObject();
                            try{
                                jsonObject.put("length",tvTimer.getText().toString());
                                jsonObject.put("label", mContext.getString(R.string.voice_message_sent));
                            }catch (Exception e){
                                e.printStackTrace();
                            }

                            params.put("chat_details", jsonObject.toString());
                            params.put("locale", Preferences.get(mContext,Preferences.KEY_LANGUAGE));

                            Log.i("Akter--", "SendMessage Image=" + new JSONObject(params)+"");

                            MyApplication.REF_SMART_APPLICATION.getSocketRequestManager().emitSocketEvent_SendSupportMessage(
                                    SocketConstant.CHANNEL_CHAT_ON_ENGAGEMENT, new JSONObject(params), 11);

                        }else{
                            Toast.makeText(SupportChatActivity.this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                        }

                    }catch (Exception e){
                        Toast.makeText(SupportChatActivity.this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                        e.printStackTrace();
                    }

                }

                @Override
                public void onFailure(Call<JsonObject> call, Throwable t) {
                    t.printStackTrace();
                    Toast.makeText(SupportChatActivity.this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void startRecording() {
        mRecorder = new MediaRecorder();
        mRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        mRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);

        outPath = makeRingtoneFilename();
        mRecorder.setOutputFile(outPath);

        mRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);

        // Improve quality
        mRecorder.setAudioEncodingBitRate(128000);   // 128 kbps
        mRecorder.setAudioSamplingRate(44100);       // CD quality

        try {
            mRecorder.prepare();
            isRecording = true;
            mRecorder.start();
        } catch (IOException e) {
            Log.e("LOG_TAG", "prepare() failed", e);
        }
    }


    private void stopRecording() {
        if (mRecorder != null && isRecording) {
            try {
                mRecorder.stop();
            } catch (RuntimeException e) {
                e.printStackTrace(); // handle error gracefully
            } finally {
                mRecorder.release();
                mRecorder = null;
                isRecording = false;
            }
        }
    }

    private String makeRingtoneFilename() {
        String subDir;

        String externalRootDir = mContext.getCacheDir().getPath();
        subDir = "/media/audio/music";
        String parentDir = externalRootDir + subDir;

        // Create the parent directory
        File parentDirFile = new File(parentDir);
        parentDirFile.mkdirs();

        // If we can't write to that special path, try just writing
        // directly to the sdcard
        if (!parentDirFile.isDirectory()) {
            parentDir = externalRootDir;
        }
        return parentDir + "/" + System.currentTimeMillis() + "Record.mp4";
    }


    private void animateButton(View button, float scale) {
        button.animate()
                .scaleX(scale)
                .scaleY(scale)
                .setDuration(200)
                .start();
    }

    private void blink(final View txt){
        final Handler handler = new Handler();
        new Thread(new Runnable() {
            @Override
            public void run() {
                int timeToBlink = 500;    //in milissegunds
                try{Thread.sleep(timeToBlink);}catch (Exception e) {}
                handler.post(new Runnable() {
                    @Override
                    public void run() {

                        if(txt.getVisibility() == View.VISIBLE){
                            txt.setVisibility(View.INVISIBLE);
                        }else{
                            txt.setVisibility(View.VISIBLE);
                        }
                        blink(txt);
                    }
                });
            }
        }).start();
    }



}

