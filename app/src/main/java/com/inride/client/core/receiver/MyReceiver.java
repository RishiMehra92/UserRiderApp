package com.inride.client.core.receiver;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.view.animation.TranslateAnimation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;

import com.inride.client.R;
import com.inride.client.core.util.MyApplication;

public class MyReceiver extends BroadcastReceiver {
    Activity mActivity;
    Boolean isInternetClose = false;
    RelativeLayout relInternet,relMaster;
    LinearLayout llMaster;
    TextView tvInternetMessagr;
    ImageView menuImgViewForNoInternet,menuImgView;
    ImageView btnBackWhenNoInternet,btnBack;
    TextView tvInternetMessageWhereTo;
    RelativeLayout relInternetWhereTo;
    RelativeLayout relativeFindDriver;
    ConstraintLayout llPlacePickerMain;

    public MyReceiver(Activity myActivity){
        this.mActivity = myActivity;
    }

    public MyReceiver() {
        // No args constructor
    }


    @Override
    public void onReceive(final Context context, final Intent intent) {

        if(mActivity != null){
            llPlacePickerMain = mActivity.findViewById(R.id.llPlacePickerMain);
            relInternet = mActivity.findViewById(R.id.relInternet);
            // relMaster — removed, XML layout deleted (Compose migration)
            llMaster = mActivity.findViewById(R.id.llMaster);
            tvInternetMessagr = mActivity.findViewById(R.id.tvInternetMessagr);
            menuImgViewForNoInternet = mActivity.findViewById(R.id.menuImgViewForNoInternet);
            relativeFindDriver = mActivity.findViewById(R.id.relativeFindDriver);
            menuImgView = mActivity.findViewById(R.id.menuImgView);
            btnBackWhenNoInternet = mActivity.findViewById(R.id.btnBackWhenNoInternet);
            btnBack = mActivity.findViewById(R.id.btnBack);
            relInternetWhereTo = mActivity.findViewById(R.id.relInternetWhereTo);
            tvInternetMessageWhereTo = mActivity.findViewById(R.id.tvInternetMessageWhereTo);
         }
        boolean status = MyApplication.getInstance().isOnline();

        Log.e("SHUBHAMJAINNN--",status+"");

         if(status){
             // MAnage for ignoring display snackbar every time
             if(isInternetClose){
                 relInternet.setBackgroundColor(context.getColor(R.color.green_bar));
                 if(relInternetWhereTo != null){
                     relInternetWhereTo.setBackgroundColor(context.getColor(R.color.green_bar));
                 }
                 if(relMaster != null){
                     relMaster.setBackgroundColor(context.getColor(R.color.green_bar));
                 }
                 if(llMaster != null){
                     llMaster.setBackgroundColor(context.getColor(R.color.green_bar));
                 }
                 if(btnBackWhenNoInternet != null){
                     btnBackWhenNoInternet.setVisibility(View.VISIBLE);
                 }
                 if(btnBack != null){
                     btnBack.setVisibility(View.GONE);
                 }
                 relInternet.setVisibility(View.VISIBLE);
                 if(relInternetWhereTo != null){
                     relInternetWhereTo.setVisibility(View.VISIBLE);
                 }
                 if(tvInternetMessageWhereTo != null){
                     tvInternetMessageWhereTo.setText("Back Online");
                 }
                 tvInternetMessagr.setText("Back Online");

                 final Handler handler = new Handler();
                 handler.postDelayed(new Runnable() {
                     @Override
                     public void run() {
                         relInternet.setVisibility(View.GONE);
                         if(relInternetWhereTo != null){
                             relInternetWhereTo.setVisibility(View.GONE);
                         }
                         if(relativeFindDriver != null && relativeFindDriver.getVisibility() == View.VISIBLE){
                             menuImgView.setVisibility(View.GONE);
                             menuImgViewForNoInternet.setVisibility(View.GONE);
                          }else if(llPlacePickerMain != null && llPlacePickerMain.getVisibility() == View.VISIBLE){
                             menuImgView.setVisibility(View.GONE);
                             menuImgViewForNoInternet.setVisibility(View.GONE);
                          }else{
                             if(menuImgViewForNoInternet != null && menuImgView != null){
                                 menuImgView.setVisibility(View.VISIBLE);
                                 menuImgViewForNoInternet.setVisibility(View.GONE);
                             }
                         }

                         if(relMaster != null){
                             relMaster.setBackgroundColor(Color.WHITE);
                         }
                         if(llMaster != null){
                             llMaster.setBackgroundColor(Color.WHITE);
                         }

                         if(btnBackWhenNoInternet != null){
                             btnBackWhenNoInternet.setVisibility(View.GONE);
                         }
                         if(btnBack != null){
                             btnBack.setVisibility(View.VISIBLE);
                         }

                     }
                 }, 3000);

             }
         }else{
             isInternetClose = true;

             if(relInternetWhereTo != null){
                 relInternetWhereTo.setVisibility(View.VISIBLE);
                 relInternetWhereTo.setBackgroundColor(context.getColor(R.color.red));
                 relInternetWhereTo.setVisibility(View.VISIBLE);
             }

             if(tvInternetMessageWhereTo != null){
                 tvInternetMessageWhereTo.setText("No connection");
             }

             if(relInternet != null){
                 relInternet.setVisibility(View.VISIBLE);
                 relInternet.setBackgroundColor(context.getColor(R.color.red));
                 relInternet.setVisibility(View.VISIBLE);
             }

             if(tvInternetMessagr != null) {
                 tvInternetMessagr.setText("No connection");
             }

             if(relativeFindDriver != null && relativeFindDriver.getVisibility() == View.VISIBLE){
                 menuImgView.setVisibility(View.GONE);
                 menuImgViewForNoInternet.setVisibility(View.GONE);
              }else if(llPlacePickerMain != null && llPlacePickerMain.getVisibility() == View.VISIBLE){
                 menuImgView.setVisibility(View.GONE);
                 menuImgViewForNoInternet.setVisibility(View.GONE);
              }else{
                 if(menuImgViewForNoInternet != null && menuImgView != null){
                     menuImgView.setVisibility(View.GONE);
                     menuImgViewForNoInternet.setVisibility(View.VISIBLE);
                 }
             }

            if(relMaster != null){
                relMaster.setBackgroundColor(context.getColor(R.color.red));
            }
            if(llMaster != null){
                llMaster.setBackgroundColor(context.getColor(R.color.red));
            }

             if(btnBackWhenNoInternet != null){
                 btnBackWhenNoInternet.setVisibility(View.VISIBLE);
             }
             if(btnBack != null){
                 btnBack.setVisibility(View.GONE);
             }
         }

    }

    public static void slideToBottom(View view){
        TranslateAnimation animate = new TranslateAnimation(0,0,0,view.getHeight());
        animate.setDuration(4000);
        animate.setFillAfter(true);
        view.startAnimation(animate);
        view.setVisibility(View.GONE);
    }

    public static void slideToTop(View view){
        TranslateAnimation animate = new TranslateAnimation(0,0,view.getHeight(),0);
        animate.setDuration(2000);
        animate.setFillAfter(true);
        view.startAnimation(animate);
        view.setVisibility(View.VISIBLE);

    }
}