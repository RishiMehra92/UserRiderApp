package com.inride.client.presentation.ridehistory;

import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.inride.client.R;
import com.inride.client.core.util.Utils;
import com.inride.client.core.base.BaseActivity;
import com.inride.client.core.receiver.MyReceiver;

public class RideTransactionsActivity extends BaseActivity {
    private final String TAG = RideTransactionsActivity.class.getSimpleName();
    RelativeLayout relative;
    public TextView textViewTitle;
    public ImageView imageMenu;
    public CardView CardView_Tab;
    RelativeLayout rr_backView;
    RelativeLayout relativeLayoutContainer;
    LinearLayout ll_recentRide,ll_scheduleRide;
    boolean isRecentRideClick ;
    TextView tvToolbarTitle;
    TextView tvToolbarTitle_Name;
    Context mContext = this;
    TextView textViewRecentAddresses,textViewSavedPlaces;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ride_transactions);
        mReciever = new MyReceiver(this);
        broadcastIntent();

        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.myride));
        tvToolbarTitle.setVisibility(View.VISIBLE);

        relative = (RelativeLayout) findViewById(R.id.relative);

        textViewTitle = (TextView) findViewById(R.id.textViewTitle);
        imageMenu = (ImageView) findViewById(R.id.imageMenu);
        CardView_Tab = (CardView) findViewById(R.id.CardView_Tab);
        // textViewTitle.setTypeface(Fonts.avenirNext(this));
        rr_backView =  findViewById(R.id.rr_backView);
        ll_recentRide = (LinearLayout) findViewById(R.id.ll_recentRide);
        ll_scheduleRide = (LinearLayout) findViewById(R.id.ll_scheduleRide);
        textViewRecentAddresses =  findViewById(R.id.textViewRecentAddresses);
        textViewSavedPlaces =  findViewById(R.id.textViewSavedPlaces);

        relativeLayoutContainer = (RelativeLayout) findViewById(R.id.relativeLayoutContainer);

        // textViewTitle.setText(MyApplication.getInstance().ACTIVITY_NAME_HISTORY);

        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performBackPressed();
            }
        });
        Intent in = getIntent();
        String type  = in.getStringExtra("type");
        if (type!=null && type.equals("2")){
            isRecentRideClick =false;
            ll_scheduleRide.setBackgroundResource(R.drawable.button_tab_bg);
            ll_recentRide.setBackground(null);

            textViewRecentAddresses.setTextColor(mContext.getColor(R.color.mylocationcolor));
            textViewSavedPlaces.setTextColor(mContext.getColor(R.color.dark_blue));

            getSupportFragmentManager().beginTransaction()
                    .replace(relativeLayoutContainer.getId(), new MyScheduleRideFragment(), MyScheduleRideFragment.class.getName())
                    .addToBackStack(MyScheduleRideFragment.class.getName())
                    .commit();
        }
        else{
            ll_recentRide.setBackgroundResource(R.drawable.button_tab_bg);
            ll_scheduleRide.setBackground(null);

            textViewSavedPlaces.setTextColor(mContext.getColor(R.color.mylocationcolor));
            textViewRecentAddresses.setTextColor(mContext.getColor(R.color.dark_blue));

            getSupportFragmentManager().beginTransaction()
                    .replace(relativeLayoutContainer.getId(), new RideTransactionsFragment(), RideTransactionsFragment.class.getName())
                    .addToBackStack(RideTransactionsFragment.class.getName())
                    .commit();
            isRecentRideClick = true;
        }

        ll_recentRide.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isRecentRideClick){
                    isRecentRideClick = true;
                    ll_recentRide.setBackgroundResource(R.drawable.button_tab_bg);
                    ll_scheduleRide.setBackground(null);

                    textViewSavedPlaces.setTextColor(mContext.getColor(R.color.mylocationcolor));
                    textViewRecentAddresses.setTextColor(mContext.getColor(R.color.dark_blue));

                    getSupportFragmentManager().beginTransaction()
                            .replace(relativeLayoutContainer.getId(), new RideTransactionsFragment(), RideTransactionsFragment.class.getName())
                            .addToBackStack(RideTransactionsFragment.class.getName())
                            .commit();
                }

            }
        });
        ll_scheduleRide.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isRecentRideClick){
                    isRecentRideClick =false;
                    ll_scheduleRide.setBackgroundResource(R.drawable.button_tab_bg);
                    ll_recentRide.setBackground(null);

                    textViewRecentAddresses.setTextColor(mContext.getColor(R.color.mylocationcolor));
                    textViewSavedPlaces.setTextColor(mContext.getColor(R.color.dark_blue));

                    getSupportFragmentManager().beginTransaction()
                            .replace(relativeLayoutContainer.getId(), new MyScheduleRideFragment(), MyScheduleRideFragment.class.getName())
                            .addToBackStack(MyScheduleRideFragment.class.getName())
                            .commit();
                }

            }
        });
    }
    public void performBackPressed(){
        if (CardView_Tab.getVisibility()==View.VISIBLE){
            finish();
        }
        else{
            if (getSupportFragmentManager().getBackStackEntryCount() > 1) {
                getSupportFragmentManager().popBackStack();
                Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.relativeLayoutContainer);
                if (getSupportFragmentManager().getBackStackEntryCount()==3){
                    imageMenu.setVisibility(View.VISIBLE);
                }
                else {
                    imageMenu.setVisibility(View.GONE);
                }

                if (getSupportFragmentManager().getBackStackEntryCount()==2){
                    CardView_Tab.setVisibility(View.VISIBLE);
                }

            } else {
                finish();
            }
        }

        Utils.hideSoftKeyboard(this, relativeLayoutContainer);
    }
    @Override
    public void onBackPressed() {
        performBackPressed();
    }

}