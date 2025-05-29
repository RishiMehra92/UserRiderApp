package com.inride.client.activity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.inride.client.HomeUtil;
import com.inride.client.Models.SettleUserDebt;
import com.inride.client.Models.chatscreen.ChatListModel;
import com.inride.client.Models.chatscreen.SupportChatListModel;
import com.inride.client.R;
import com.inride.client.RideIssueSupport.RideSuccessIssueSupportActivity;
import com.inride.client.Utils.MyApplication;
import com.inride.client.adapters.ChatAdapter;
import com.inride.client.adapters.ShortMessageAdapter;
import com.inride.client.adapters.SupportChatAdapter;
import com.inride.client.adapters.SupportMessageAdapter;
import com.inride.client.common.Preferences;
import com.inride.client.common.Utils;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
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
    RelativeLayout rr_sendMsg;
    Context mContext = this;
    List<SupportChatListModel> mMessageList = new ArrayList<>();
    String threadId = "";
    String userImage;
     CircleImageView profile_image ;

    String IssueHeading ="";
     String date ="";
    int support_id = 0;
    int ticket_status = -1;
    RelativeLayout rr_editview;
    private ApiInterface apiInterface;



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

        HashMap<String, String> params = new HashMap<String, String>();
        params.put("engagement_id", engagementID);
        Log.i("Akter--", "ReceiveMessage param=" + new JSONObject(params)+"");

        MyApplication.REF_SMART_APPLICATION.getSocketRequestManager().emitSocketEvent_ReceiveSupportMessage(
                SocketConstant.CHANNEL_GET_SUPPORT_LIST, new JSONObject(params));

        init();
        etMessage.requestFocus();
        Picasso.get()
                .load(userImage)
                .error(R.drawable.ic_profile)
                .placeholder(R.drawable.ic_profile)
                .into(profile_image);


        // FlexboxLayoutManager layoutManager = new FlexboxLayoutManager(getApplicationContext());
        //  layoutManager.setFlexDirection(FlexDirection.ROW);
        //  layoutManager.setJustifyContent(JustifyContent.FLEX_START);

        Utils.showKeyboard(this, etMessage);
    }

    private void init(){

        rr_editview = findViewById(R.id.rr_editview);
        etMessage = findViewById(R.id.etMessage);
        imgSend = findViewById(R.id.imgSend);
        relBottomFixMessage = findViewById(R.id.relBottomFixMessage);
        relBottomFixMessage.setVisibility(View.GONE);
        rr_sendMsg = findViewById(R.id.rr_sendMsg);
        recyclerChatList = findViewById(R.id.recyclerChatList);
        recyclerChatList.setHasFixedSize(true);

        LinearLayoutManager manager = new LinearLayoutManager(getApplicationContext());
        manager.setReverseLayout(true);
        recyclerChatList.smoothScrollToPosition(0);
        recyclerChatList.setLayoutManager(manager);
        supportChatAdapter = new SupportChatAdapter(mContext,mMessageList);
        recyclerChatList.setAdapter(supportChatAdapter);
        rr_back = findViewById(R.id.rr_back);

        if(ticket_status == 1){
            rr_editview.setVisibility(View.GONE);
        }else{
            rr_editview.setVisibility(View.VISIBLE);
        }


        // Initial Message

        Log.e("ticket_status-Support",ticket_status+"");
        if(ticket_status == -1){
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
            supportChatAdapter.notifyDataSetChanged();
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
                onBackPressed();
            }
        });

        rr_sendMsg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!etMessage.getText().toString().trim().equals("")){

                    HashMap<String, String> params = new HashMap<String, String>();
                    params.put("sender_id", Preferences.get(mContext,Preferences.KEY_USER_ID));
                    params.put("receiver_id",  "1");
                    params.put("message", "" + etMessage.getText().toString().trim());
                    params.put("engagement_id", engagementID);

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
                    supportChatAdapter.notifyDataSetChanged();
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            recyclerChatList.smoothScrollToPosition(0);
                        }
                    },500);

                    etMessage.setText("");

                }
            }
        });
        String lang =   Preferences.get(this, Preferences.KEY_LANGUAGE);

        if (lang.equals("ar")){
            imgSend.setRotation(180);
        }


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
                        Log.w("setEmitSuccessCallback_ListOfMessages",  jsonArray.length()+"");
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

    @Override
    protected void onResume() {
        super.onResume();
        MyApplication.REF_SMART_APPLICATION.getSocketRequestManager().connectSocket(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        // MyApplication.REF_SMART_APPLICATION.getSocketManager().disconnectSocket();
        MyApplication.REF_SMART_APPLICATION.getSocketRequestManager().disconnectSocket();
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
        if(customerSupportArrivedSocket.getData().getSenderType().equalsIgnoreCase("3")){
            ticket_status = 0;
        }
        SupportChatListModel supportChatListModel = new SupportChatListModel();
        supportChatListModel.setMessage(customerSupportArrivedSocket.getData().getMessage());
        supportChatListModel.setSenderId(Integer.parseInt(Preferences.get(mContext,Preferences.KEY_USER_ID)));
        //supportChatListModel.setCreatedAt();
        //supportChatListModel.setMessageType(customerSupportArrivedSocket.getData().getMessageType());
        supportChatListModel.setSenderType(1);
        mMessageList.add(0,supportChatListModel);
        supportChatAdapter.notifyDataSetChanged();
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                recyclerChatList.smoothScrollToPosition(0);
            }
        },500);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(Map data) {

        Log.e("DheerajJi", "" + data);
        if (data != null) {
            String message = String.valueOf(data.get("message"));
            try {
                JSONObject jsonObject1 = new JSONObject(message);
                try{
                    SupportChatListModel supportChatListModel = new SupportChatListModel();
                    supportChatListModel.setMessage(jsonObject1.getString("message"));
                     supportChatListModel.setSenderId(jsonObject1.getInt("senderId"));
                    supportChatListModel.setCreatedAt(jsonObject1.getString("created_at"));

                    boolean isMsgInserted = true;
                    if(mMessageList != null && mMessageList.size()>0){
                        for (int i=0;i<mMessageList.size();i++){
                            if(mMessageList.get(i).getId() == jsonObject1.getInt("chat_message_id")){
                                isMsgInserted = false;
                                break;
                            }
                        }
                    }

                    if(isMsgInserted){
                        mMessageList.add(0,supportChatListModel);
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                recyclerChatList.smoothScrollToPosition(0);
                            }
                        },500);
                    }

                    supportChatAdapter.notifyDataSetChanged();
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

}

