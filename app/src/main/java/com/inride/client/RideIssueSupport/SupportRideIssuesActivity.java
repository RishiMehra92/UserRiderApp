package com.inride.client.RideIssueSupport;

import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.inride.client.HomeUtil;
import com.inride.client.Models.ridedetails.Data;
import com.inride.client.Models.ridedetails.Payment;
import com.inride.client.Models.ridedetails.RideHistoryDetails;
import com.inride.client.RideHistory.RideDetail.PaymentTypeAdapter;
import com.inride.client.RideHistory.RideDetail.RideDetailActivity;
import com.inride.client.Wallet.Transaction.Tmodel.RequestTransactionHistoryModel;
import com.inride.client.activity.SupportChatActivity;
import com.inride.client.help.GetHelpActivity;
import com.inride.client.responseModel.rideissue.RideIssueListModel;
import com.inride.client.retrofit.ApiResponseFlags;
import com.inride.client.retrofit.Constants;
import com.inride.client.socketcode.SocketManager;
import com.inride.client.socketcode.SocketRequestManager;
import com.makeramen.roundedimageview.RoundedImageView;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.activity.BaseActivity;
import com.inride.client.common.Preferences;
import com.inride.client.receiver.MyReceiver;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.squareup.picasso.Picasso;

import org.json.JSONException;
import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SupportRideIssuesActivity extends BaseActivity  {

    LottieAnimationView pdLoading;
    private ApiInterface apiInterface;
    String engagementID,status;

    TextView textViewDriverName;
    TextView textViewDriverCarNumber;
    TextView textViewTripTotalValue;
    RoundedImageView imageViewDriver;
    TextView textViewDate;
    TextView textViewStart;
    TextView textViewStartValue;
    TextView textViewEnd;
    TextView textViewEndValue;
    RecyclerView recyclerViewSupportFaq;
    String isRideCancel = "0";
    TextView tvToolbarTitle;
    Data rideDetailModel;

    private SupportFAQItemsAdapter supportFAQItemsAdapter;
    private SupportRideCancelFaqItemsAdapter supportRideCancelFaqItemsAdapter;
    ImageView imageViewBack;
    LinearLayout linearLayoutRideShortInfo;
    CardView cvRoot;
    Context mContext = this;
    int ticket_status = 0;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.fragment_support_ride_issues);
        mReciever = new MyReceiver(this);
        broadcastIntent();
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.get_help));

        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        pdLoading = (LottieAnimationView)  findViewById(R.id.pdLoading);

        linearLayoutRideShortInfo = (LinearLayout)  findViewById(R.id.linearLayoutRideShortInfo);
    //    cvRoot = (CardView)  findViewById(R.id.cvRoot);

        textViewDriverName = (TextView)  findViewById(R.id.textViewDriverName);
        textViewDriverCarNumber = (TextView)  findViewById(R.id.textViewDriverCarNumber);
        textViewTripTotalValue = (TextView)  findViewById(R.id.textViewTripTotalValue);
        imageViewDriver = (RoundedImageView)  findViewById(R.id.imageViewDriver);
        textViewDate = (TextView)  findViewById(R.id.textViewDate);
        textViewStart = (TextView)  findViewById(R.id.textViewStart);
        textViewStartValue = (TextView)  findViewById(R.id.textViewStartValue);
        textViewEnd = (TextView)  findViewById(R.id.textViewEnd);
        textViewEndValue = (TextView)  findViewById(R.id.textViewEndValue);
        recyclerViewSupportFaq = (RecyclerView)  findViewById(R.id.recyclerViewSupportFaq);
        imageViewBack = (ImageView)  findViewById(R.id.imageViewBack);

        imageViewBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        Intent in = getIntent();
        engagementID =  in.getStringExtra("E_id") ;
        status =  in.getStringExtra("status") ;
        ticket_status =  in.getIntExtra("ticket_status",0) ;
        getRideSummaryAPI();

        Preferences.get(SupportRideIssuesActivity.this, Preferences.RIDE_DETAIL_RESPONSE);

        Gson gson = new GsonBuilder().create();
        rideDetailModel = gson.fromJson(Preferences.get(mContext, Preferences.RIDE_DETAIL_RESPONSE), new TypeToken<com.inride.client.Models.ridedetails.Data>() {
        }.getType());

        textViewDriverName.setText(rideDetailModel.getDriver_name());
        textViewDriverCarNumber.setText(rideDetailModel.getDriverId()+"");
        textViewStartValue.setText(rideDetailModel.getPickupAddress());
        textViewEndValue.setText(rideDetailModel.getDropAddress());
        textViewStart.setText(getString(R.string.start)+" "+(rideDetailModel.getPickup_time() != null ? rideDetailModel.getPickup_time() : "-") );
        textViewEnd.setText(getString(R.string.end)+" "+(rideDetailModel.getDrop_time() != null ? rideDetailModel.getPickup_time() : "-") );
        textViewDate.setText("Date : "+rideDetailModel.getDateV2());
        textViewTripTotalValue.setText(rideDetailModel.getCurrency()+""+rideDetailModel.getAmount());

        recyclerViewSupportFaq.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewSupportFaq.setItemAnimator(new DefaultItemAnimator());
        recyclerViewSupportFaq.setHasFixedSize(false);
    }



    public void getRideSummaryAPI() {
        if (MyApplication.getInstance().isOnline()) {
            String access_token =    Preferences.get(this, Preferences.ACCESS_TOKEN);
            pdLoading.setVisibility(View.VISIBLE);



            RequestTransactionHistoryModel requestTransactionHistoryModel = new RequestTransactionHistoryModel();
            requestTransactionHistoryModel.setAccessToken(access_token);
            requestTransactionHistoryModel.setAppVersion(String.valueOf(MyApplication.getInstance().appVersion()));
            requestTransactionHistoryModel.setClientId("EEBUOvQq7RRJBxJm");
            requestTransactionHistoryModel.setOperatorToken("249469694e7e17f335cf23e203dd64ba");
            requestTransactionHistoryModel.setLoginType("1");
            requestTransactionHistoryModel.setLocale(Preferences.get(mContext, Preferences.KEY_LANGUAGE));
            requestTransactionHistoryModel.setDeviceType("1");
            if (status.equalsIgnoreCase("3")){
                requestTransactionHistoryModel.setCategory("2");
            }else{
                requestTransactionHistoryModel.setCategory("3");
            }


            requestTransactionHistoryModel.setLatitude(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE)));
            requestTransactionHistoryModel.setLongitude(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE)));
            Gson gson = new Gson();
            String successResponse = gson.toJson(requestTransactionHistoryModel);

            Call<RideIssueListModel> resultCall = apiInterface.getRideSummary(requestTransactionHistoryModel);
            resultCall.enqueue(new  Callback<RideIssueListModel>() {
                @Override
                public void onResponse(Call<RideIssueListModel> call, Response<RideIssueListModel> response) {
                    pdLoading.setVisibility(View.GONE);
                    try {
                        //  JSONObject jObj = new JSONObject(successResponse);
                        int flag =  response.body().getFlag();
                        Gson gson = new Gson();
                        String successResponse = gson.toJson(response.body());
                        if (flag==200){
                         //   linearLayoutRideShortInfo.setVisibility(View.VISIBLE);
                      //      cvRoot.setVisibility(View.VISIBLE);

                            supportFAQItemsAdapter = new SupportFAQItemsAdapter((ArrayList<com.inride.client.responseModel.rideissue.Datum>) response.body().getData(),
                                    SupportRideIssuesActivity.this, R.layout.list_item_support_faq,
                                    new SupportFAQItemsAdapter.Callback() {
                                        @Override
                                        public void onClick(int position, com.inride.client.responseModel.rideissue.Datum item) {


                                            if(item.getSupportId() == 6){
                                                Intent in = new Intent(SupportRideIssuesActivity.this, RideSuccessIssueSupportActivity.class);
                                                in.putExtra("Issue",item.getText());
                                                in.putExtra("description",item.getItems().getText());
                                                in.putExtra("phone", Preferences.get(mContext,Preferences.USER_PHONE));
                                                in.putExtra("engagementID",engagementID+"");
                                                in.putExtra("rideCancel",isRideCancel);
                                                in.putExtra("supportID",String.valueOf(item.getItems().getSupportId()));
                                                in.putExtra("date", String.valueOf(rideDetailModel.getDate()));
                                                startActivity(in);
                                                overridePendingTransition(R.anim.right_in, R.anim.right_out);
                                            }else{
                                                Intent in = new Intent(SupportRideIssuesActivity.this, SupportChatActivity.class);
                                                in.putExtra("Issue",item.getText());
                                                in.putExtra("support_id",item.getSupportId());
                                                in.putExtra("engagementID",engagementID+"");
                                                in.putExtra("ticket_status",ticket_status);
                                                in.putExtra("date", String.valueOf(rideDetailModel.getDate()));
                                                startActivity(in);

                                            }
                                            /*View container = null;
                                            Intent in = new Intent(SupportRideIssuesActivity.this, GetHelpActivity.class);
                                            in.putExtra("Issue",item.getText());
                                            in.putExtra("description",item.getItems().getText());
                                            in.putExtra("phone",Preferences.get(mContext,Preferences.USER_PHONE));
                                            in.putExtra("engagementID",engagementID);
                                            in.putExtra("rideCancel",isRideCancel);
                                            in.putExtra("supportID", String.valueOf(item.getItems().getSupportId()));
                                            in.putExtra("date", String.valueOf(rideDetailModel.getDate()));
                                            startActivity(in);*/




                                        }
                                    });

                            recyclerViewSupportFaq.setAdapter(supportFAQItemsAdapter);

                        }
                        else  if(flag== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                            com.inride.client.Utils.Utils.logoutUser(mContext, SupportRideIssuesActivity.this);
                        }
                        else if(flag== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                            somethingWentWrongDialog();
                        }
                        else {
                            Toast.makeText(SupportRideIssuesActivity.this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();                        }

                    } catch (Exception exception) {
                        exception.printStackTrace();
                    }

                }
                @Override
                public void onFailure(Call<RideIssueListModel> call, Throwable t) {
                    pdLoading.setVisibility(View.GONE);
                    somethingWentWrongDialog();
                }
            });

        }
    }


    @Override
    protected void onResume() {
        super.onResume();
         MyApplication.REF_SMART_APPLICATION.getSocketRequestManager().connectSocket(this);
        getRideDetails();
    }

    public void getRideDetails() {
        if (MyApplication.getInstance().isOnline()) {
            String access_token =    Preferences.get(this, Preferences.ACCESS_TOKEN);
            HashMap<String, String> params = new HashMap<>();
            params.put(Constants.KEY_ACCESS_TOKEN, access_token);
            params.put("ride_id", String.valueOf(engagementID));
            params.put("product_type", String.valueOf(1));
            params.put("show_ride_menu", "1");

            RequestTransactionHistoryModel requestTransactionHistoryModel = new RequestTransactionHistoryModel();
            requestTransactionHistoryModel.setAccessToken(access_token);
            requestTransactionHistoryModel.setAppVersion(String.valueOf(MyApplication.getInstance().appVersion()));
            requestTransactionHistoryModel.setClientId("EEBUOvQq7RRJBxJm");
            requestTransactionHistoryModel.setOperatorToken("249469694e7e17f335cf23e203dd64ba");
            requestTransactionHistoryModel.setLoginType("1");
            requestTransactionHistoryModel.setDeviceType("1");
            requestTransactionHistoryModel.setLocale(Preferences.get(mContext, Preferences.KEY_LANGUAGE));
            requestTransactionHistoryModel.setParPageLimit(10);
            requestTransactionHistoryModel.setLatitude(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE)));
            requestTransactionHistoryModel.setLongitude(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE)));
            requestTransactionHistoryModel.setParPageLimit(10);
            requestTransactionHistoryModel.setLocale(Preferences.get(mContext, Preferences.KEY_LANGUAGE));
            requestTransactionHistoryModel.setRide_id(engagementID);


            new HomeUtil().putDefaultParams(params);

            Log.e("ride_summary_params", new JSONObject(params)+"");
            Call<RideHistoryDetails> resultCall = apiInterface.getRideDetails(requestTransactionHistoryModel);
            resultCall.enqueue(new  Callback<RideHistoryDetails>() {
                @Override
                public void onResponse(Call<RideHistoryDetails> call, Response<RideHistoryDetails> response) {
                    try {
                        if (response.code() == 200) {
                            if (response.body().getData().getLast_message_on() != null) {
                                ticket_status = response.body().getData().getTicket_status();
                            }
                        }
                    }catch (Exception exception) {
                        exception.printStackTrace();
                    }
                }
                @Override
                public void onFailure(Call<RideHistoryDetails> call, Throwable t) {
                    t.printStackTrace();
                  }
            });

        }
    }





}