package com.inride.client.socketcode;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;


import com.google.gson.Gson;
import com.inride.client.common.Preferences;
import com.inride.client.retrofit.Constants;

import org.greenrobot.eventbus.EventBus;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.logging.Level;
import java.util.logging.Logger;

import io.socket.client.Ack;
import io.socket.client.IO;
import io.socket.client.Socket;
import io.socket.emitter.Emitter;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;

public class SocketRequestManager {
    private Socket mSocket;

    private Listesner_Welcome listesner_welcome;
    private EmitSuccessCallback_SendSupportMessage sendSupportMessageSocket;
    private EmitSuccessCallback_ReceiveSupportMessage receiveSupportMessageSocket;


    public interface Listesner_Welcome {
        void onEmitListesner_Welcome(JSONObject object) throws JSONException;
    }

    public void setListesner_Welcome(Listesner_Welcome emitSuccessCallback20) {
        this.listesner_welcome = emitSuccessCallback20;
    }


    public Emitter.Listener onConnected = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            Log.w("SocketManager", "onConnected");
        }

    };
    public Emitter.Listener onPing = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            Log.w("SocketManager", "onPing");
        }
    };
    public Emitter.Listener onConnecting = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            Log.w("SocketManager", "onConnecting");
        }
    };
    public Emitter.Listener onDisconnect = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            Log.w("SocketManager", "onDisconnect");
        }
    };
    public Emitter.Listener onConnectError = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            /*try{
                Log.w("SocketManager", "onConnectError: " + new JSONObject(args[0].toString()));
            }catch (Exception e){
                e.printStackTrace();
            }*/
        }
    };

    public Emitter.Listener onSocketWelcome = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            try {
                Log.w("Socket onSocketWelcome", "onSocketWelcome: " + args.toString());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };


    public Emitter.Listener onSocketNotification = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            try {
                Log.w("Socket onSocketNotification", "onSocketNotification: " + new JSONObject(args[0].toString()));
                CustomerRequestSocket customerRequestSocket = new CustomerRequestSocket();
                customerRequestSocket.setMessage(String.valueOf(new JSONObject(args[0].toString())));
                EventBus.getDefault().post(customerRequestSocket);

                CustomerArrivedSocket customerArrivedSocket = new CustomerArrivedSocket();
                customerArrivedSocket.setMessage(String.valueOf(new JSONObject(args[0].toString())));
                EventBus.getDefault().post(customerArrivedSocket);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };


    public Emitter.Listener onSocketSupportReply = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            try {
                Log.w("Socket onSocketNotification", "onSocketSupportReply: " + new JSONObject(args[0].toString()));

                 JSONObject mJsonObj  = new JSONObject(args[0].toString());
                 CustomerSupportArrivedSocket customerSupportArrivedSocket = new CustomerSupportArrivedSocket();
                 JSONObject mData = mJsonObj.getJSONObject("data");

                Gson gson= new Gson();
                Data obj = gson.fromJson(mData.toString(),Data.class);
                customerSupportArrivedSocket.setData(obj);

                EventBus.getDefault().post(customerSupportArrivedSocket);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };



    public Socket connectSocket(Context mContext) {

        Log.w("SocketManager", "connectSocket  ${SocketConstant.SERVER_URL_REQUEST}");
        if (mSocket != null && mSocket.connected())  return mSocket;
        try {
            Log.w("SocketManager", "NOOconnectSocket");
            HttpLoggingInterceptor httpLoggingInterceptor = new HttpLoggingInterceptor();
            httpLoggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
            Log.w("SocketManager okhttp3", httpLoggingInterceptor.toString());

            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .addInterceptor(httpLoggingInterceptor)
                    .build();

            IO.Options options = new IO.Options();

            Logger.getLogger(getClass().getName()).setLevel(Level.ALL);

            options.callFactory = okHttpClient;
            options.webSocketFactory = okHttpClient;
            options.reconnection = true;
            options.query = "user_id="+ Preferences.get(mContext,Preferences.KEY_USER_ID)+"&user_type=0&access_token="+Preferences.get(mContext,Preferences.ACCESS_TOKEN);

            mSocket = IO.socket(
                    SocketConstant.SERVER_URL_REQUEST,
                    //getSocketURL(), // new api
                    options
            );

            mSocket.on("onConnected", onConnected);
            mSocket.on(Socket.EVENT_PING, onPing);
            mSocket.on(Socket.EVENT_CONNECTING, onConnecting);
            mSocket.on(Socket.EVENT_DISCONNECT, onDisconnect);
            mSocket.on(Socket.EVENT_CONNECT_ERROR, onConnectError);
            mSocket.on(Socket.EVENT_CONNECT_TIMEOUT, onConnectError);
            mSocket.on("welcome", onSocketWelcome);
            mSocket.on("notification", onSocketNotification);
            mSocket.on("newEngagementChatMessage", onSocketSupportReply);

            mSocket.connect();

        } catch (Exception e) {
            e.printStackTrace();

        }
        Log.i("asdasdas", "connectSocket: mSocket" + mSocket.id());
        return mSocket;
    }

    public boolean isSocketConnected() {
        if (mSocket != null) {
            if (mSocket.connected()) {
                Log.i("adsdsa", "connectSocket: mSocket" + mSocket.id());
                return true;
            }
        }
        return false;
    }

    public void disconnectSocket() {
        if (mSocket != null) {
            if (mSocket.connected()) {
                mSocket.disconnect();
            }
        }
    }

    public  void emitSocketEvent_NetworkInfo(final String emitEvent, JSONObject jsonObject) {
        mSocket.emit(emitEvent, jsonObject, new Ack() {
            @Override
            public void call(final Object... args) {

                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    public void run() {
                        try {
                            Log.w("SocketManager", "emitSocketEvent " + emitEvent + ": " +
                                    new JSONObject(args[0].toString()));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
            }
        });
    }

    public  void emitSocketEvent_SendSupportMessage(final String emitEvent, JSONObject jsonObject,
                                             final int ordinal) {
        mSocket.emit(emitEvent, jsonObject, new Ack() {
            @Override
            public void call(final Object... args) {

                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    public void run() {
                        try {
                            Log.w("SocketManager", "emitSocketEvent " + emitEvent + ": " +
                                    new JSONObject(args[0].toString()));
                            JSONObject object = new JSONObject(args[0].toString());

                            sendSupportMessageSocket.onEmitSuccessCallback_SendSupportMessage(object);

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
            }
        });
    }

    public void setEmitSuccessCallback_SendSupportMessage(EmitSuccessCallback_SendSupportMessage emitSuccessCallback20) {
        this.sendSupportMessageSocket = emitSuccessCallback20;
    }

    public interface EmitSuccessCallback_SendSupportMessage {
        void onEmitSuccessCallback_SendSupportMessage(JSONObject object) throws JSONException;
    }



    public  void emitSocketEvent_ReceiveSupportMessage(final String emitEvent, JSONObject jsonObject) {
        mSocket.emit(emitEvent, jsonObject, new Ack() {
            @Override
            public void call(final Object... args) {

                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    public void run() {
                        try {
                            Log.w("SocketManager", "emitSocketEvent_ReceiveSupportMessage " + emitEvent + ": " +
                                    new JSONArray(args[0].toString()));
                            JSONArray object = new JSONArray(args[0].toString());
                            receiveSupportMessageSocket.onEmitSuccessCallback_ReceiveSupportMessage(object);

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
            }
        });
    }

    public void setEmitSuccessCallback_ReceiveSupportMessage(EmitSuccessCallback_ReceiveSupportMessage emitSuccessCallback20) {
        this.receiveSupportMessageSocket = emitSuccessCallback20;
    }

    public interface EmitSuccessCallback_ReceiveSupportMessage {
        void onEmitSuccessCallback_ReceiveSupportMessage(JSONArray object) throws JSONException;
    }



}
