package com.inride.android.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.google.android.flexbox.JustifyContent;
import com.inride.android.Hyper.common.Constants;
import com.inride.android.Models.chatscreen.ChatListModel;
import com.inride.android.R;
import com.inride.android.Utils.MyApplication;
import com.inride.android.adapters.ChatAdapter;
import com.inride.android.adapters.ShortMessageAdapter;
import com.inride.android.common.Preferences;
import com.inride.android.common.Utils;
import com.inride.android.socketcode.SocketConstant;
import com.inride.android.socketcode.SocketManager;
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

public class ChatActivity extends BaseActivity implements SocketManager.EmitSuccessCallback_SendMessage {
    ArrayList<String> message;
    RelativeLayout rr_back;
    RecyclerView recyclerview_shortMessage,recyclerChatList;
    ShortMessageAdapter shortMessageAdapter;
    ChatAdapter chatAdapter;
    String engagementId = "";
    String customerID = "";
    String customerName = "";
    String reciverIDName = "";
    TextView txt_userName,txt_userDetail,txt_chatInstruction;
    EditText etMessage;
    ImageView imgSend;
    RelativeLayout rr_sendMsg;
    Context mContext = this;
    List<ChatListModel> mMessageList = new ArrayList<>();
    String threadId = "";
    String userImage;
    String vehicle_detail;
    CircleImageView profile_image ;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        engagementId = getIntent().getStringExtra("engagementId");
        customerID = getIntent().getStringExtra("customerID");
        customerName = getIntent().getStringExtra("customerName");
        reciverIDName = getIntent().getStringExtra("DriverID");
        userImage = getIntent().getStringExtra("userImage");
        vehicle_detail = getIntent().getStringExtra("vehicle_detail");

        profile_image = findViewById(R.id.profile_image);


        HashMap<String, String> params = new HashMap<String, String>();
        params.put("user_id", Preferences.get(mContext,Preferences.KEY_USER_ID));
        params.put("thread", engagementId);
        MyApplication.REF_SMART_APPLICATION.getSocketManager().emitSocketEvent_ListOfMessages(
                SocketConstant.CHANNEL_NAME_LIST_MESSAGE, new JSONObject(params), 11);


        MyApplication.REF_SMART_APPLICATION.getSocketManager().setEmitSuccessCallback_ReceiveMessage(engagementId, customerID, object -> runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try{
                    JSONObject jsonObject1 = object.getJSONObject("msg");
                    ChatListModel chatListModel = new ChatListModel();
                    chatListModel.setMessage(jsonObject1.getString("message"));
                    chatListModel.setReceiverId(jsonObject1.getInt("receiver_id"));
                    chatListModel.setSenderId(jsonObject1.getInt("sender_id"));
                    chatListModel.setCreatedAt(jsonObject1.getString("created_at"));
                    chatListModel.setChatMessageId(jsonObject1.getInt("chat_message_id"));

                    boolean isMsgInserted = true;
                    if(mMessageList != null && mMessageList.size()>0){
                        for (int i=0;i<mMessageList.size();i++){
                            if(mMessageList.get(i).getChatMessageId() == jsonObject1.getInt("chat_message_id")){
                                isMsgInserted = false;
                                break;
                            }
                        }
                    }

                    if(isMsgInserted){
                        mMessageList.add(0,chatListModel);
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                recyclerChatList.smoothScrollToPosition(0);
                            }
                        },500);
                    }

                    chatAdapter.notifyDataSetChanged();

                    // recyclerChatList.smoothScrollToPosition(chatAdapter.getItemCount() - 1);
                }catch (Exception e){
                    e.printStackTrace();
                }

            }
        }));

        init();
        txt_userDetail.setText(vehicle_detail);
        etMessage.requestFocus();
        Picasso.get()
                .load(userImage)
                .error(R.drawable.ic_profile)
                .placeholder(R.drawable.ic_profile)
                .into(profile_image);



        message = new ArrayList<>();
        message.add("\uD83D\uDC4B");
        message.add("I'm here");
        message.add("i'm on my way");
        message.add("Where are you?");

        // FlexboxLayoutManager layoutManager = new FlexboxLayoutManager(getApplicationContext());
        //  layoutManager.setFlexDirection(FlexDirection.ROW);
        //  layoutManager.setJustifyContent(JustifyContent.FLEX_START);
        recyclerview_shortMessage.setHasFixedSize(true);
        recyclerview_shortMessage.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        shortMessageAdapter = new ShortMessageAdapter(message,this);
        recyclerview_shortMessage.setAdapter(shortMessageAdapter);

        Utils.showKeyboard(this, etMessage);
    }

    private void init(){
        txt_userName = findViewById(R.id.txt_userName);
        txt_userDetail = findViewById(R.id.txt_userDetail);

        etMessage = findViewById(R.id.etMessage);
        imgSend = findViewById(R.id.imgSend);
        rr_sendMsg = findViewById(R.id.rr_sendMsg);
        recyclerview_shortMessage = findViewById(R.id.recyclerview_shortMessage);

        txt_chatInstruction = findViewById(R.id.txt_chatInstruction);
        txt_chatInstruction.setText(getString(R.string.start_ur_convo)+customerName);
        recyclerChatList = findViewById(R.id.recyclerChatList);
        recyclerChatList.setHasFixedSize(true);

        LinearLayoutManager manager = new LinearLayoutManager(getApplicationContext());
        manager.setReverseLayout(true);
        recyclerChatList.smoothScrollToPosition(0);
        recyclerChatList.setLayoutManager(manager);
        chatAdapter = new ChatAdapter(mContext,customerName,mMessageList);
        recyclerChatList.setAdapter(chatAdapter);
        rr_back = findViewById(R.id.rr_back);
        txt_userName.setText(customerName);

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
                    params.put("receiver_id",  reciverIDName);
                    params.put("message", "" + etMessage.getText().toString().trim());
                    params.put("engagement_id", engagementId);
                    params.put("attachment", "");
                    params.put("attachment_type", "");
                    params.put("thumbnail", "");
                    Log.i("Akter--", "SendMessage param=" + new JSONObject(params)+"");

                    MyApplication.REF_SMART_APPLICATION.getSocketManager().emitSocketEvent_SendMessage(
                            SocketConstant.CHANNEL_NAME_SEND_MESSAGE, new JSONObject(params), 11);
                    etMessage.setText("");

                }
            }
        });
        String lang =   Preferences.get(this, Preferences.KEY_LANGUAGE);

        if (lang.equals("ar")){
            imgSend.setRotation(180);
        }


        MyApplication.REF_SMART_APPLICATION.getSocketManager()
                .setEmitSuccessCallback_SendMessage(new SocketManager.EmitSuccessCallback_SendMessage() {
                    @Override
                    public void onEmitSuccessCallback_SendMessage(JSONObject object) throws JSONException {
                        Log.w("setEmitSuccessCallback_SendMessage",  object.toString());
                        try{
                            JSONObject jsonObject1 = object.getJSONObject("send_message");
                            ChatListModel chatListModel = new ChatListModel();
                            chatListModel.setMessage(jsonObject1.getString("message"));
                            chatListModel.setReceiverId(jsonObject1.getInt("receiver_id"));
                            chatListModel.setSenderId(jsonObject1.getInt("sender_id"));
                            chatListModel.setCreatedAt(jsonObject1.getString("created_at"));
                            chatListModel.setChatMessageId(jsonObject1.getInt("chat_message_id"));
                            mMessageList.add(0,chatListModel);
                            chatAdapter.notifyDataSetChanged();
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    recyclerChatList.smoothScrollToPosition(0);
                                }
                            },500);
                            // recyclerChatList.smoothScrollToPosition(chatAdapter.getItemCount() - 1);
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                });


        MyApplication.REF_SMART_APPLICATION.getSocketManager()
                .setEmitSuccessCallback_ListOfMessages(new SocketManager.EmitSuccessCallback_ListOfMessages() {
                    @Override
                    public void onEmitSuccessCallback_ListOfMessages(JSONObject object) throws JSONException {
                        Log.w("setEmitSuccessCallback_ListOfMessages",  object.toString());
                        try{
                            JSONArray jsonArray = object.getJSONArray("thread");
                            if(jsonArray != null && jsonArray.length() > 0){
                                for (int i=0;i<jsonArray.length();i++){
                                    JSONObject jsonObject1 = jsonArray.getJSONObject(i);
                                    ChatListModel chatListModel = new ChatListModel();
                                    chatListModel.setMessage(jsonObject1.getString("message"));
                                    chatListModel.setReceiverId(jsonObject1.getInt("receiver_id"));
                                    chatListModel.setSenderId(jsonObject1.getInt("sender_id"));
                                    chatListModel.setCreatedAt(jsonObject1.getString("created_at"));
                                    chatListModel.setChatMessageId(jsonObject1.getInt("chat_message_id"));
                                    HashMap<String, String> params = new HashMap<String, String>();
                                    params.put("user_id", Preferences.get(mContext,Preferences.KEY_USER_ID));
                                    mMessageList.add(chatListModel);
                                }
                                chatAdapter.notifyDataSetChanged();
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
        //MyApplication.REF_SMART_APPLICATION.getSocketManager().connectSocket(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        //MyApplication.REF_SMART_APPLICATION.getSocketManager().disconnectSocket();
    }

    public void sendDirectMessage(String directMsg){
        HashMap<String, String> params = new HashMap<String, String>();
        params.put("sender_id", Preferences.get(mContext,Preferences.KEY_USER_ID));
        params.put("receiver_id", reciverIDName);
        params.put("message", "" + directMsg);
        params.put("engagement_id", engagementId);
        params.put("attachment", "");
        params.put("attachment_type", "");
        params.put("thumbnail", "");
        Log.i("Akter--", "SendMessage param=" + new JSONObject(params)+"");

        MyApplication.REF_SMART_APPLICATION.getSocketManager().emitSocketEvent_SendMessage(
                SocketConstant.CHANNEL_NAME_SEND_MESSAGE, new JSONObject(params), 11);

    }

    @Override
    public void onEmitSuccessCallback_SendMessage(JSONObject object) throws JSONException {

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
    public void onEvent(Map data) {

        android.util.Log.e("DheerajJi", "" + data);
        if (data != null) {
            String message = String.valueOf(data.get("message"));
            try {
                JSONObject jsonObject1 = new JSONObject(message);
                try{
                    ChatListModel chatListModel = new ChatListModel();
                    chatListModel.setMessage(jsonObject1.getString("message"));
                    chatListModel.setReceiverId(Integer.parseInt(Preferences.get(mContext,Preferences.KEY_USER_ID)));
                    chatListModel.setSenderId(jsonObject1.getInt("senderId"));
                    chatListModel.setCreatedAt(jsonObject1.getString("created_at"));
                    chatListModel.setChatMessageId(jsonObject1.getInt("chat_message_id"));

                    boolean isMsgInserted = true;
                    if(mMessageList != null && mMessageList.size()>0){
                        for (int i=0;i<mMessageList.size();i++){
                            if(mMessageList.get(i).getChatMessageId() == jsonObject1.getInt("chat_message_id")){
                                isMsgInserted = false;
                                break;
                            }
                        }
                    }

                    if(isMsgInserted){
                        mMessageList.add(0,chatListModel);
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                recyclerChatList.smoothScrollToPosition(0);
                            }
                        },500);
                    }

                    chatAdapter.notifyDataSetChanged();
                }catch (Exception e){
                    e.printStackTrace();
                }

            }catch (Exception e){
                e.printStackTrace();
            }
        }
    }
}