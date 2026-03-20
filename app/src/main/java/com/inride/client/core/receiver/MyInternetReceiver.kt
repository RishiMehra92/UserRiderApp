package com.inride.client.core.receiver;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.google.android.material.snackbar.Snackbar;
import com.inride.client.R;
import com.inride.client.core.util.MyApplication;
import com.inride.client.core.interfaces.Internetchange;

public class MyInternetReceiver extends BroadcastReceiver {
    Activity mActivity;
    Boolean isInternetClose = false;
    Internetchange internetState;
    public MyInternetReceiver(Activity myActivity){
        this.mActivity = myActivity;

    }
    public MyInternetReceiver() {
        // No args constructor

    }
    @Override
    public void onReceive(final Context context, final Intent intent) {

        if(mActivity != null){
            internetState= (Internetchange) mActivity;

            boolean status = MyApplication.getInstance().isOnline();

            Log.e("SHUBHAMJAINNN--",status+"");
            if(status){
                if (isInternetClose) {
                    // MAnage for ignoring display snackbar every time
                    final Handler handler = new Handler();
                    handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            snackbar("Back Online",status,mActivity);
                            internetState.onInternetStateChange(status);
                        }
                    }, 3000);

                }

            }else {
                isInternetClose = true;
                internetState.onInternetStateChange(status);
                snackbar(context.getString(R.string.no_internet),status,mActivity);
            }
        }
    }

    private void snackbar(String msg,Boolean aBoolean,Activity context){
        final Snackbar snackbar;
        if (aBoolean){
            snackbar = Snackbar.make(context.getWindow().getDecorView().getRootView(), "", Snackbar.LENGTH_LONG);
        }else{
            snackbar = Snackbar.make(context.getWindow().getDecorView().getRootView(), "", Snackbar.LENGTH_INDEFINITE);
        }

        View customSnackView = context.getLayoutInflater().inflate(R.layout.custom_snackbar, null);
        snackbar.getView().setBackgroundColor(Color.TRANSPARENT);
        Snackbar.SnackbarLayout snackbarLayout = (Snackbar.SnackbarLayout) snackbar.getView();
        snackbarLayout.setPadding(0, 0, 0, 50);
        RelativeLayout ee_noInternetView = customSnackView.findViewById(R.id.ee_noInternetView);
        TextView txt_retry = customSnackView.findViewById(R.id.txt_retry);

        if (aBoolean){
            txt_retry.setVisibility(View.GONE);
            ee_noInternetView.setBackgroundResource(R.drawable.curce_black);
        }else{
            txt_retry.setVisibility(View.GONE);
            ee_noInternetView.setBackgroundResource(R.drawable.curce_nointernet_red);
        }
        TextView txt_status_msg = customSnackView.findViewById(R.id.txt_status_msg);
        txt_status_msg.setText(msg);
        snackbarLayout.addView(customSnackView, 0);

        txt_retry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });
        snackbar.addCallback(new Snackbar.Callback() {
            @Override
            public void onDismissed(Snackbar snackbar, int event) {
                if (event == Snackbar.Callback.DISMISS_EVENT_TIMEOUT) {

                }
            }
            @Override
            public void onShown(Snackbar snackbar) {

            }
        });
        snackbar.show();
    }


}