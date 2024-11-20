package com.inride.client.socketcode;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.inride.client.Utils.MyApplication;
import com.inride.client.common.Preferences;

import org.greenrobot.eventbus.EventBus;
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

public class SocketManager {
    private Socket mSocket;

    private EmitSuccessCallback_SendMessage emitSuccessCallback_SendMessage;
    private EmitSuccessCallback_ChatList emitSuccessCallback_ChatList;
    private EmitSuccessCallback_ReceiveMessage emitSuccessCallback_ReceiveMessage;
    private EmitSuccessCallback_ListOfMessages emitSuccessCallback_ListOfMessages;

    public Emitter.Listener onConnected = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            Log.w("SocketManager5009", "onConnected");
        }
    };
    public Emitter.Listener onPing = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            Log.w("SocketManager5009", "onPing");
        }
    };
    public Emitter.Listener onConnecting = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            Log.w("SocketManager5009", "onConnecting");
        }
    };
    public Emitter.Listener onDisconnect = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            Log.w("SocketManager5009", "onDisconnect");
        }
    };
    public Emitter.Listener onConnectError = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            Log.w("SocketManager5009", "onConnectError: " + args.toString());
        }
    };
    public Emitter.Listener onGetDriverETA = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            try {
                if(Preferences.getBool(MyApplication.getInstance(), Preferences.KEY_IS_SOCKET)){
                    Log.w("SocketManager5009", "onGetDriverETA: " + new JSONObject(args[0].toString()));
                    CustomerArrivedSocket customerArrivedSocket = new CustomerArrivedSocket();
                    customerArrivedSocket.setMessage(String.valueOf(new JSONObject(args[0].toString())));
                    EventBus.getDefault().post(customerArrivedSocket);
                }else{
                    mSocket.off("get_driver_eta");
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };


    public Emitter.Listener onChatListListener = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            try {
                emitSuccessCallback_ReceiveMessage.onEmitSuccessCallback_ReceiveMessage(new JSONObject(args[0].toString()));
                Log.e("KamleshJi", "onChatListListener: " + new JSONObject(args[0].toString()));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };


    public Emitter.Listener onSocketWelcome = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            try {
                Log.w("SocketManager5009", "onSocketWelcome2: " + args.toString());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };


    public Socket connectSocket(Context mContext) {

        Log.w("SocketManager 5009", "connectSocket");
        if (mSocket != null && mSocket.connected())  return mSocket;
        try {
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
                    SocketConstant.SERVER_URL,
                    //getSocketURL(), // new api
                    options
            );

            mSocket.on("onConnected", onConnected);
            mSocket.on(Socket.EVENT_PING, onPing);
            mSocket.on(Socket.EVENT_CONNECTING, onConnecting);
            mSocket.on(Socket.EVENT_DISCONNECT, onDisconnect);
            mSocket.on(Socket.EVENT_CONNECT_ERROR, onConnectError);
            mSocket.on(Socket.EVENT_CONNECT_TIMEOUT, onConnectError);
            mSocket.on("get_driver_eta", onGetDriverETA);
            mSocket.on("welcome2", onSocketWelcome);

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


    public  void emitSocketEvent_UpdateLocation(final String emitEvent, JSONObject jsonObject,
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

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
            }
        });
    }


    public  void emitSocketEvent_SendMessage(final String emitEvent, JSONObject jsonObject,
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

                            emitSuccessCallback_SendMessage.onEmitSuccessCallback_SendMessage(object);

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
            }
        });
    }

    public void setEmitSuccessCallback_SendMessage(EmitSuccessCallback_SendMessage emitSuccessCallback20) {
        this.emitSuccessCallback_SendMessage = emitSuccessCallback20;
    }

    public interface EmitSuccessCallback_SendMessage {
        void onEmitSuccessCallback_SendMessage(JSONObject object) throws JSONException;
    }



    public  void emitSocketEvent_ChatList(final String emitEvent, JSONObject jsonObject,
                                          final int ordinal) {
        mSocket.emit(emitEvent, jsonObject, new Ack() {
            @Override
            public void call(final Object... args) {

                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    public void run() {
                        try {
                            Log.w("SocketManager", "emitSocketEvent_ChatList " + emitEvent + ": " +
                                    new JSONObject(args[0].toString()));
                            JSONObject object = new JSONObject(args[0].toString());

                            emitSuccessCallback_ChatList.onEmitSuccessCallback_ChatList(object);

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
            }
        });
    }


    public interface EmitSuccessCallback_ChatList {
        void onEmitSuccessCallback_ChatList(JSONObject object) throws JSONException;
    }


    public void setEmitSuccessCallback_ChatList(EmitSuccessCallback_ChatList emitSuccessCallback20) {
        this.emitSuccessCallback_ChatList = emitSuccessCallback20;
    }
    // List of messages
    public  void emitSocketEvent_ListOfMessages(final String emitEvent, JSONObject jsonObject,
                                                final int ordinal) {
        mSocket.emit(emitEvent, jsonObject, new Ack() {
            @Override
            public void call(final Object... args) {
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    public void run() {
                        try {
                            Log.w("SocketManager", "emitSocketEvent_ListOfMessages " + emitEvent + ": " +
                                    new JSONObject(args[0].toString()));
                            JSONObject object = new JSONObject(args[0].toString());
                            emitSuccessCallback_ListOfMessages.onEmitSuccessCallback_ListOfMessages(object);

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
            }
        });
    }

    public interface EmitSuccessCallback_ListOfMessages {
        void onEmitSuccessCallback_ListOfMessages(JSONObject object) throws JSONException;
    }

    public void setEmitSuccessCallback_ListOfMessages(EmitSuccessCallback_ListOfMessages emitSuccessCallback20) {
        this.emitSuccessCallback_ListOfMessages = emitSuccessCallback20;
    }

    public interface EmitSuccessCallback_ReceiveMessage {
        void onEmitSuccessCallback_ReceiveMessage(JSONObject object) throws JSONException;
    }

    public void setEmitSuccessCallback_ReceiveMessage(String engagementID, String  customerID,EmitSuccessCallback_ReceiveMessage emitSuccessCallback20) {
        mSocket.off("msg_receiver_listener_"+engagementID+"_"+customerID);
        mSocket.on("msg_receiver_listener_"+engagementID+"_"+customerID, onChatListListener);
        this.emitSuccessCallback_ReceiveMessage = emitSuccessCallback20;
    }

}
