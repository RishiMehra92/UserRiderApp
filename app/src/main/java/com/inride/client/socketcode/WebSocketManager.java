package com.inride.client.socketcode;

import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;

import com.inride.client.Utils.MyApplication;
import com.inride.client.common.Preferences;

import org.greenrobot.eventbus.EventBus;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.logging.Level;
import java.util.logging.Logger;

import io.socket.client.Ack;
import io.socket.client.IO;
import io.socket.client.Socket;
import io.socket.emitter.Emitter;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;

public class WebSocketManager {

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


    private WebSocketClient mWebSocketClient;
    URI uri;
    public WebSocketClient connectSocket(Context mContext) {
           String url = Preferences.get(mContext,Preferences.WEBSOCKET_URL)+"?user_id="+Preferences.get(mContext,Preferences.KEY_USER_ID)+"&access_token="+Preferences.get(mContext,Preferences.ACCESS_TOKEN);
           Log.e("connectWebSocket",url);
            try {
                uri = new URI(url);
            } catch (URISyntaxException e) {
                e.printStackTrace();
            }

            mWebSocketClient = new WebSocketClient(uri) {
                @Override
                public void onOpen(ServerHandshake serverHandshake) {
                    Log.i("Websocket", "Opened");
                    //mWebSocketClient.send("Hello from " + Build.MANUFACTURER + " " + Build.MODEL);
                }

                @Override
                public void onMessage(String s) {
                    final String message = s;
                    Log.e("mWebSocketClient",message);
                }

                @Override
                public void onClose(int i, String s, boolean b) {
                    Log.i("mWebSocketClient", "Closed " + s);
                }

                @Override
                public void onError(Exception e) {
                    Log.i("mWebSocketClient", "Error " + e.getMessage());
                }
            };
            mWebSocketClient.connect();

        return mWebSocketClient;
    }

}
