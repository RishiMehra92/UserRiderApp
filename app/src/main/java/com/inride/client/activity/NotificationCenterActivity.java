package com.inride.client.activity;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.airbnb.lottie.LottieAnimationView;
import com.google.gson.Gson;
import com.inride.client.HomeUtil;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.adapters.NotificationHeadingAdapter;
import com.inride.client.common.Preferences;
import com.inride.client.receiver.MyReceiver;
import com.inride.client.responseModel.notification.NotificationModel;
import com.inride.client.responseModel.notification.Push;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.retrofit.ApiResponseFlags;
import com.inride.client.retrofit.Constants;

import java.util.ArrayList;
import java.util.HashMap;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NotificationCenterActivity extends BaseActivity {


    private RelativeLayout rr_backView;
    TextView tvToolbarTitle;
    RecyclerView recyclerViewNotification;
    Context mContext =this;
    LinearLayoutManager mLayoutManager;
    private ArrayList<Push> notificationList;
    private LinearLayout linearLayoutNoNotifications;
    private SwipeRefreshLayout swipeRefreshLayout;


    ProgressBar imgWaiting;
    int totalRides = 0;
    RelativeLayout rr_progress;
    private NotificationHeadingAdapter myNotificationAdapter;

    private boolean loading = true;
    int pastVisiblesItems, visibleItemCount, totalItemCount;
    int pageSize = 1;


    private BroadcastReceiver mReciever = null;

    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_center);
        mReciever = new MyReceiver(this);
        broadcastIntent();
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.notifications));
        rr_backView = findViewById(R.id.rr_backView);
        imgWaiting = findViewById(R.id.imgWaiting);

        mLayoutManager = new LinearLayoutManager(mContext);

        recyclerViewNotification = (RecyclerView) findViewById(R.id.my_request_recycler);
        recyclerViewNotification.setLayoutManager(mLayoutManager);
        recyclerViewNotification.setItemAnimator(new DefaultItemAnimator());
        recyclerViewNotification.setHasFixedSize(false);
        swipeRefreshLayout = (SwipeRefreshLayout) findViewById(R.id.swipe_refresh_layout);
        swipeRefreshLayout.setColorSchemeResources(R.color.black);

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                pageSize = 1;
                notificationList.clear();
                getNotificationInboxApi(true);
                imgWaiting.setVisibility(View.VISIBLE);
            }
        });

        linearLayoutNoNotifications = (LinearLayout) findViewById(R.id.linearLayoutNoNotifications);
        linearLayoutNoNotifications.setVisibility(View.GONE);
        notificationList = new ArrayList<>();
        totalRides = 0;
        rr_progress = (RelativeLayout) findViewById(R.id.rr_progress);

        myNotificationAdapter = new NotificationHeadingAdapter(mContext, notificationList,totalRides);
        recyclerViewNotification.setAdapter(myNotificationAdapter);

        getNotificationInboxApi(true);
        imgWaiting.setVisibility(View.VISIBLE);
        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                pageSize = 1;
                notificationList.clear();
                getNotificationInboxApi(true);
                imgWaiting.setVisibility(View.VISIBLE);
            }
        });


        recyclerViewNotification.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                if (dy > 0) { //check for scroll down
                    visibleItemCount = mLayoutManager.getChildCount();
                    totalItemCount = mLayoutManager.getItemCount();
                    pastVisiblesItems = mLayoutManager.findFirstVisibleItemPosition();

                    if (loading) {
                        if ((visibleItemCount + pastVisiblesItems) >= totalItemCount) {
                            loading = false;
                            Log.v("...", "Last Item Wow !");
                            // Do pagination.. i.e. fetch new data
                            pageSize = pageSize+1;
                            //page = page + 1;
                            rr_progress.setVisibility(View.VISIBLE);
                            getNotificationInboxApi(false);

                        }
                    }
                }
            }
        });


        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                performBackPressed();
            }
        });

    }
    public void performBackPressed(){
        finish();
        overridePendingTransition(R.anim.left_in, R.anim.left_out);
    }

    /*@Override
    public void onBackPressed() {

        performBackPressed();
    }*/

    @Override
    public void onBackPressed() {
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
        } else {
            super.onBackPressed();
        }
    }


    private void getNotificationInboxApi(final boolean refresh) {
        try {
            if (MyApplication.getInstance().isOnline()) {

                if(!swipeRefreshLayout.isRefreshing()) {
                    //	imgWaiting.setVisibility(View.VISIBLE);
                }
                HashMap<String, String> params = new HashMap<>();
                params.put(Constants.KEY_ACCESS_TOKEN, Preferences.get(mContext, Preferences.ACCESS_TOKEN));
                params.put("par_page_limit", "10");
                params.put("page", ""+pageSize);
                new HomeUtil().putDefaultParams(params);
                Log.i("ScheduledRide","getAllUpcomingRide : params : "+params);

                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                Call<NotificationModel> resultCall = apiInterface.notificationInbox(params);
                resultCall.enqueue(new Callback<NotificationModel>() {
                    @Override
                    public void onResponse(Call<NotificationModel> call, Response<NotificationModel> response) {
                        try {

                            Gson gson = new Gson();
                            String successResponse = gson.toJson(response.body());
                            Log.i("successResponse",""+successResponse);


                            imgWaiting.setVisibility(View.GONE);
                            swipeRefreshLayout.setRefreshing(false);
                            if (response.body().getFlag() == ApiResponseFlags.ACTION_RIDE.getOrdinal()) {
                                if(response.body().getPushes().size() > 0) {
                                    loading = true;
                                    totalRides = response.body().getPushes().size();
                                    rr_progress.setVisibility(View.GONE);
                                    notificationList = (ArrayList<Push>) response.body().getPushes();
                                    myNotificationAdapter.setList(notificationList,totalRides);
                                    updateListData();
                                    myNotificationAdapter.notifyDataSetChanged();

                                }
                                else{
                                    rr_progress.setVisibility(View.GONE);
                                    loading = false;
                                }

                                if (notificationList.size() == 0) {
                                    linearLayoutNoNotifications.setVisibility(View.VISIBLE);
                                    swipeRefreshLayout.setVisibility(View.GONE);
                                } else {
                                    linearLayoutNoNotifications.setVisibility(View.GONE);
                                    swipeRefreshLayout.setVisibility(View.VISIBLE);
                                }
                            }else if(response.body().getFlag()== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    response.body().getFlag()==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                                com.inride.client.Utils.Utils.logoutUser(mContext, NotificationCenterActivity.this);
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onFailure(Call<NotificationModel> call, Throwable t) {
                        t.printStackTrace();
                        loading = false;
                        Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
                        imgWaiting.setVisibility(View.GONE);
                    }
                });

            } else {
                Toast.makeText(mContext, getString(R.string.no_internet), Toast.LENGTH_SHORT).show();
                imgWaiting.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            imgWaiting.setVisibility(View.GONE);
        }
    }

    public void updateListData() {
        if(notificationList.size() == 0){
            swipeRefreshLayout.setVisibility(View.GONE);
            linearLayoutNoNotifications.setVisibility(View.VISIBLE);
        } else{
            linearLayoutNoNotifications.setVisibility(View.GONE);
            swipeRefreshLayout.setVisibility(View.VISIBLE);
        }
    }


}
