//package com.inride.client.presentation.activity;
//
//import static com.inride.client.core.util.Utils.decodePoly;
//import static com.inride.client.core.util.Utils.extractLatLngFromSelfServer;
//import static com.inride.client.core.util.Utils.makeURL;
//import static com.inride.client.core.util.Utils.makeURLForSelf;
//import static com.inride.client.core.fcm.NotificationConstant.KEY_FLAG;
//import static com.inride.client.core.fcm.NotificationConstant.KEY_MESSAGE;
//
//import android.app.Dialog;
//import android.app.NotificationManager;
//import android.content.BroadcastReceiver;
//import android.content.Context;
//import android.content.Intent;
//import android.content.IntentFilter;
//import android.graphics.Bitmap;
//import android.graphics.Canvas;
//import android.graphics.Color;
//import android.graphics.Paint;
//import android.graphics.Rect;
//import android.graphics.Typeface;
//import android.graphics.drawable.Drawable;
//import android.media.MediaPlayer;
//import android.net.ConnectivityManager;
//import android.os.Bundle;
//import android.os.Handler;
//import android.os.Looper;
//import android.util.DisplayMetrics;
//import android.util.Log;
//import android.util.TypedValue;
//import android.view.Gravity;
//import android.view.View;
//import android.view.Window;
//import android.view.WindowManager;
//import android.widget.ImageView;
//import android.widget.LinearLayout;
//import android.widget.ProgressBar;
//import android.widget.RelativeLayout;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.annotation.NonNull;
//import androidx.constraintlayout.widget.ConstraintLayout;
//import androidx.coordinatorlayout.widget.CoordinatorLayout;
//import androidx.core.content.ContextCompat;
//import androidx.core.content.res.ResourcesCompat;
//import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.airbnb.lottie.LottieAnimationView;
//import com.arsy.maps_library.MapRipple;
//import com.google.android.gms.maps.CameraUpdateFactory;
//import com.google.android.gms.maps.GoogleMap;
//import com.google.android.gms.maps.OnMapReadyCallback;
//import com.google.android.gms.maps.SupportMapFragment;
//import com.google.android.gms.maps.model.BitmapDescriptorFactory;
//import com.google.android.gms.maps.model.LatLng;
//import com.google.android.gms.maps.model.LatLngBounds;
//import com.google.android.gms.maps.model.MapStyleOptions;
//import com.google.android.gms.maps.model.Marker;
//import com.google.android.gms.maps.model.MarkerOptions;
//import com.google.android.gms.maps.model.Polyline;
//import com.google.android.gms.maps.model.PolylineOptions;
//import com.google.android.material.bottomsheet.BottomSheetBehavior;
//import com.google.android.material.progressindicator.LinearProgressIndicator;
//import com.google.gson.Gson;
//import com.google.gson.GsonBuilder;
//import com.google.gson.JsonObject;
//import com.google.gson.reflect.TypeToken;
//import com.inride.client.core.util.HomeUtil;
//import com.inride.client.core.util.LocaleHelper;
//import com.inride.client.domain.models.EngagementStatus;
//import com.inride.client.domain.models.RideResponse.LastEngagementInfo;
//import com.inride.client.domain.models.RideResponse.LastRide;
//import com.inride.client.domain.models.RideResponse.RideStatusResponse;
//import com.inride.client.domain.models.isInRide.IsInRideModel;
//import com.inride.client.domain.models.startbid.RideRequestDriverList;
//import com.inride.client.domain.models.verifyOTP.ActiveBid;
//import com.inride.client.domain.models.verifyOTP.MORE_OFFER;
//import com.inride.client.domain.models.verifyOTP.MapPriority;
//import com.inride.client.domain.models.verifyOTP.UserCurrentStatus;
//import com.inride.client.R;
//import com.inride.client.core.util.ASSL;
//import com.inride.client.core.util.EncryptionUtils;
//import com.inride.client.core.util.MyApplication;
//import com.inride.client.core.util.Utils;
//import com.inride.client.presentation.adapters.DriverListAdapter;
//import com.inride.client.core.common.Preferences;
//import com.inride.client.core.fcm.GCMIntentService;
//import com.inride.client.core.interfaces.Internetchange;
//import com.inride.client.presentation.auth.login.ChooseLoginActivityNew;
//import com.inride.client.presentation.home.HomeActivityNew;
//import com.inride.client.presentation.rating.RatingScreenActivityNew;
//import com.inride.client.core.receiver.MyInternetReceiver;
//import com.inride.client.core.network.retrofit.ApiClient;
//import com.inride.client.core.network.retrofit.ApiInterface;
//import com.inride.client.core.network.retrofit.ApiResponseFlags;
//import com.inride.client.core.network.socket.CustomerRequestSocket;
//
//import org.greenrobot.eventbus.EventBus;
//import org.greenrobot.eventbus.Subscribe;
//import org.greenrobot.eventbus.ThreadMode;
//import org.json.JSONArray;
//import org.json.JSONException;
//import org.json.JSONObject;
//
//import java.lang.reflect.Type;
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.Timer;
//import java.util.TimerTask;
//
//import retrofit2.Call;
//import retrofit2.Callback;
//import retrofit2.Response;
//
//public class StartBidActivity extends BaseActivity implements OnMapReadyCallback  , Internetchange  {
//    Context mContext = this;
//    private GoogleMap mMap;
//    MapRipple mapRipple;
//    Boolean isBack = false;
//
//    PolylineOptions pathToDropLocationPolylineOptions;
//    Polyline pathToDropLocationPolyline;
//    LatLngBounds.Builder builder;
//
//    double sourceLatitude = 0.0;
//    double destinationLatitude = 0.0;
//    double sourceLongitude = 0.0;
//    double destinationLongitude = 0.0;
//    String destinationName = "";
//    String distanceValue = "";
//    String sourceName = "";
//    String currency = "";
//    ApiInterface apiInterface;
//    SupportMapFragment mapFragment;
//    public Double minFare,fare_interval,enteredAmount,maxFare;
//    TextView tvIncrease,tvDecrease,tvMinFare;
//    RelativeLayout relDecrease,relIncrease;
//    Integer region_id;
//    Integer customer_vat;
//    Integer sessionId = 0;
//    Integer session_started = 0;
//    TextView btnRaiseFare,btnCancelRequest,btnLoading;
//    ProgressBar pdLoading_view_cancel,pdLoading_view_RaisFare;
//    Boolean isFromFindDriver = false;
//    ArrayList<RideRequestDriverList> rideRequestDriverLists = new ArrayList<>();
//    Timer timerDriver;
//    TimerTask driverTimerTaskETA;
//    int isGetMoreDriverVisible = 0;
//    int isGetMoreDriverVisibleTimerCountDown = 0;
//    int initialTimer = 0;
//    Dialog getMoreOfferDialog;
//    UserCurrentStatus userCurrentStatus;
//    ArrayList<ActiveBid> activeBid = new ArrayList<>();
//    String promo_to_apply = "-1";
//    String promo_applied = "0";
//
//    String rideTime,driverEta;
//
//    LinearProgressIndicator progressindicator;
//    RelativeLayout llShowTost;
//    TextView tvTostTitle;
//    RelativeLayout relative,rr_dimmerImage;
//
//    private BroadcastReceiver mReciever = null;
//    public void broadcastIntent() {
//        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
//    }
//    RelativeLayout relativeLayoutConfirmRequest;
//
//
//    LinearLayout ll_onlineStatus;
//    CoordinatorLayout coord_Offline;
//    ConstraintLayout slidingLayoutSafty ;
//    BottomSheetBehavior bottomSheetBehaviorChangeStatus ;
//    TextView btn_ok;
//    TextView btnBack;
//    ProgressBar progressChangeStatus;
//    String mainFare = "";
//    String bidding_structure = "";
//    int slot_matched = -1;
//    String slot_hour;
//
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        DisplayMetrics displayMetrics = new DisplayMetrics();
//        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
//        setContentView(R.layout.activity_start_bid);
//        relativeLayoutConfirmRequest =  findViewById(R.id.relativeLayoutConfirmRequest);
//        mapFragment = (SupportMapFragment) getSupportFragmentManager()
//                .findFragmentById(R.id.googleMap);
//
//        //bottom sheet
//
//
//        mapFragment.getMapAsync(this);
//        timerDriver = new Timer();
//
//        mReciever = new MyInternetReceiver(this);
//        broadcastIntent();
//
//        new Handler().postDelayed(new Runnable() {
//            @Override
//            public void run() {
//                Utils.hideKeyboard(StartBidActivity.this);
//            }
//        },200);
//
//        btnCancelRequest = findViewById(R.id.btnCancelRequest);
//        btnRaiseFare = findViewById(R.id.btnRaiseFare);
//        pdLoading_view_RaisFare = findViewById(R.id.pdLoading_view_RaisFare);
//        pdLoading_view_cancel = findViewById(R.id.pdLoading_view_cancel);
//        btnLoading = findViewById(R.id.btnLoading);
//        relIncrease = findViewById(R.id.relIncrease);
//        relDecrease = findViewById(R.id.relDecrease);
//        tvMinFare = findViewById(R.id.tvMinFare);
//        tvIncrease = findViewById(R.id.tvIncrease);
//        tvDecrease = findViewById(R.id.tvDecrease);
//        tvTostTitle = findViewById(R.id.tvTostTitle);
//        llShowTost = (RelativeLayout) findViewById(R.id.llShowTost);
//        relative = (RelativeLayout) findViewById(R.id.relative);
//        rr_dimmerImage = (RelativeLayout) findViewById(R.id.rr_dimmerImage);
//
//
//        if(!Preferences.get(mContext,Preferences.LAST_SESSION_DATA).equals("")) {
//            Gson gson = new GsonBuilder().create();
//            userCurrentStatus = gson.fromJson(Preferences.get(mContext, Preferences.LAST_SESSION_DATA), new TypeToken<UserCurrentStatus>() {
//            }.getType());
//
//            sourceLatitude = userCurrentStatus.getLatitude();
//            activeBid = (ArrayList<ActiveBid>) userCurrentStatus.getActiveBids();
//            sourceLongitude = userCurrentStatus.getLongitude();
//            destinationLatitude = userCurrentStatus.getOpDropLatitude();
//            destinationLongitude = userCurrentStatus.getOpDropLongitude();
//            destinationName = userCurrentStatus.getDropLocationAddress();
//            sourceName = userCurrentStatus.getPickupLocationAddress();
//            session_started = userCurrentStatus.getSessionStarted();
//            distanceValue = "10";
//            sessionId = userCurrentStatus.getSessionId();
//            currency = userCurrentStatus.getCurrency();
//            enteredAmount = userCurrentStatus.getFinalSettledFare();
//            minFare = userCurrentStatus.getMin_fare();
//            maxFare = userCurrentStatus.getMax_fare();
//            fare_interval = userCurrentStatus.getFare_interval();
//            region_id = userCurrentStatus.getRegionId();
//            customer_vat = userCurrentStatus.getCustomer_vat();
//            mainFare = userCurrentStatus.getFinalSettledFare()+"";
//
//
//
//            String timer = Preferences.get(mContext, Preferences.SESSION_TIMER);
//            initialTimer = Integer.valueOf(timer);
//            if (session_started<initialTimer){
//                isGetMoreDriverVisibleTimerCountDown= initialTimer - session_started;
//            }
//
//
//            if(userCurrentStatus.getFlag() == 402){
//                if(userCurrentStatus != null && userCurrentStatus.getSlot_hour() != null && userCurrentStatus.getSlot_hour() != 0.0
//                        && userCurrentStatus.getSlot_hour() != null){
//                    slot_hour = String.valueOf(userCurrentStatus.getSlot_hour());
//                    slot_matched = userCurrentStatus.getSlot_matched();
//                 }
//                getMoreOfferDialog("1");
//            }else if (session_started>initialTimer){
//                if( userCurrentStatus != null && userCurrentStatus.getSlot_hour() != 0.0
//                        && userCurrentStatus.getSlot_hour() != null){
//                    slot_hour = String.valueOf(userCurrentStatus.getSlot_hour());
//                    slot_matched = userCurrentStatus.getSlot_matched();
//                 }
//                getMoreOfferDialog("2");
//            }
//            else  if(userCurrentStatus.getFlag() == 105){
//
//
//                if(getIntent().getBooleanExtra("fromStartBid",false)
//                        &&  getIntent().getStringExtra("messageJson") != null) {
//                    try{
//                        JSONObject jObj = new JSONObject(getIntent().getStringExtra("messageJson"));
//                        if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 301) {
//                            RideRequestDriverList rideRequestDriverList = new RideRequestDriverList();
//                            rideRequestDriverList.setDriverFare(jObj.getDouble("driver_fare"));
//                            rideRequestDriverList.setDriverImage(jObj.getString("driver_image"));
//                            rideRequestDriverList.setDriverName(jObj.getString("driver_name"));
//                            rideRequestDriverList.setPickupDistance(jObj.getString("farFrom_pickup_distance"));
//                            rideRequestDriverList.setPickupTime(jObj.getString("farFrom_pickup_time"));
//                            rideRequestDriverList.setDriverTimer(jObj.getInt("driverTimer"));
//                            rideRequestDriverList.setDriverActualTimer(jObj.getInt("driverTimer"));
//                            rideRequestDriverList.setModel(jObj.getString("model"));
//                            rideRequestDriverList.setBrand(jObj.getString("brand"));
//                            rideRequestDriverList.setRating(jObj.getDouble("rating"));
//                            rideRequestDriverList.setDriverID(jObj.getInt("driver_id"));
//                            rideRequestDriverList.setYear(jObj.getInt("year"));
//                            rideRequestDriverList.setProvider_name(jObj.getString("provider_name"));
//                            rideRequestDriverList.setTotal_ride_taken(jObj.getInt("total_ride_taken"));
//
//                            if (jObj.getDouble("driver_fare") == enteredAmount){
//                                rideRequestDriverList.setSamePrice(true);
//                            }
//
//                            rideRequestDriverLists.add(rideRequestDriverList);
//                        }
//                    }catch (Exception e){
//                        e.printStackTrace();
//                    }
//                }
//                else  if (activeBid!=null){
//
//
//                    if (activeBid.size()>0){
//
//                        for (int i = 0; i <activeBid.size() ; i++) {
//
//                            String notification_tag = activeBid.get(i).getNotificationLog();
//                            try{
//                                JSONObject jObj = new JSONObject(notification_tag);
//                                if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 301) {
//                                    RideRequestDriverList rideRequestDriverList = new RideRequestDriverList();
//                                    rideRequestDriverList.setDriverFare(jObj.getDouble("driver_fare"));
//                                    rideRequestDriverList.setDriverImage(jObj.getString("driver_image"));
//                                    rideRequestDriverList.setDriverName(jObj.getString("driver_name"));
//                                    rideRequestDriverList.setPickupDistance(jObj.getString("farFrom_pickup_distance"));
//                                    rideRequestDriverList.setPickupTime(jObj.getString("farFrom_pickup_time"));
//                                    rideRequestDriverList.setDriverTimer(activeBid.get(i).getSessionStarted());
//                                    rideRequestDriverList.setDriverActualTimer(jObj.getInt("driverTimer"));
//                                    rideRequestDriverList.setModel(jObj.getString("model"));
//                                    rideRequestDriverList.setBrand(jObj.getString("brand"));
//                                    rideRequestDriverList.setRating(jObj.getDouble("rating"));
//                                    rideRequestDriverList.setDriverID(jObj.getInt("driver_id"));
//                                    rideRequestDriverList.setProvider_name(jObj.getString("provider_name"));
//                                    rideRequestDriverList.setYear(jObj.getInt("year"));
//                                    rideRequestDriverList.setTotal_ride_taken(jObj.getInt("total_ride_taken"));
//                                    if (jObj.getDouble("driver_fare") == enteredAmount){
//                                        rideRequestDriverList.setSamePrice(true);
//                                    }
//                                    rideRequestDriverLists.add(rideRequestDriverList);
//                                }
//                            }catch (Exception e){
//                                e.printStackTrace();
//                            }
//
//                        }
//                    }
//
//                }
//                displayDriverDialog();
//            }
//        }
//        else{
//            sourceLatitude = getIntent().getDoubleExtra("latitude",0.0);
//            sourceLongitude = getIntent().getDoubleExtra("longitude",0.0);
//            destinationLatitude = getIntent().getDoubleExtra("op_drop_latitude",0.0);
//            destinationLongitude = getIntent().getDoubleExtra("op_drop_longitude",0.0);
//            destinationName = getIntent().getStringExtra("drop_location_address");
//            sourceName = getIntent().getStringExtra("pickup_location_address");
//            distanceValue = getIntent().getStringExtra("ride_distance");
//            currency = getIntent().getStringExtra("currency");
//            enteredAmount = getIntent().getDoubleExtra("enteredAmount",0);
//            minFare = getIntent().getDoubleExtra("minFare",0);
//            maxFare = getIntent().getDoubleExtra("maxFare",0);
//            fare_interval = getIntent().getDoubleExtra("fare_interval",0);
//            region_id = getIntent().getIntExtra("region_id",0);
//            customer_vat = getIntent().getIntExtra("customer_vat",0);
//            isFromFindDriver = getIntent().getBooleanExtra("isFromFindDriver",false);
//            rideTime = getIntent().getStringExtra("ride_time");
//            driverEta = getIntent().getStringExtra("driver_eta_time");
//            mainFare = getIntent().getStringExtra("mainFare");
//            promo_to_apply =  getIntent().getStringExtra("promo_to_apply");
//            slot_matched =  getIntent().getIntExtra("slot_matched",-1);
//            slot_hour =  getIntent().getStringExtra("slot_hour");
//            if(getIntent().getStringExtra("promo_applied") != null){
//                promo_applied =  getIntent().getStringExtra("promo_applied");
//            }
//
//            if(getIntent().getStringExtra("bidding_structure") != null && !getIntent().getStringExtra("bidding_structure").equals("")){
//                bidding_structure = getIntent().getStringExtra("bidding_structure");
//            }
//
//            Preferences.save(mContext,Preferences.DRIVER_ETA, rideTime);
//            Preferences.save(mContext,Preferences.RIDE_TIME, driverEta);
//            String timer = Preferences.get(mContext, Preferences.SESSION_TIMER);
//            initialTimer = Integer.valueOf(timer);
//            isGetMoreDriverVisibleTimerCountDown=  initialTimer;
//            if(isFromFindDriver){
//
//                sessionId = getIntent().getIntExtra("sessionId",0);
//                displayDriverDialog();
//            }
//        }
//
//        filterPolylineData();
//
//        tvMinFare.setText(currency+""+enteredAmount);
//        tvIncrease.setText("+"+fare_interval);
//        tvDecrease.setText("-"+fare_interval);
//
//
//        btnRaiseFare.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                callApiStartBid();
//            }
//        });
//
//        btnCancelRequest.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if(btnCancelRequest.getText().equals( getString(R.string.cancel_request))){
//
//                    btnCancelRequest.setText("");
//                    pdLoading_view_cancel.setVisibility(View.VISIBLE);
//                    callCancelRequest(1);
//
//                }
//            }
//        });
//        relIncrease.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//
//                double calculatedAmt  = enteredAmount + fare_interval;
//
//                if(calculatedAmt < maxFare){
//                    enteredAmount = calculatedAmt;
//                    Log.e("Out","ds");
//                    tvMinFare.setText(currency+""+enteredAmount);
//                }else{
//                    Log.e("Inn","ds");
//                    tvTostTitle.setText("Max fare for this ride is "+currency+""+maxFare);
//                    llShowTost.setVisibility(View.VISIBLE);
//                    llShowTost.postDelayed(new Runnable() {
//                        public void run() {
//                            llShowTost.setVisibility(View.GONE);
//                        }
//                    }, 2000);
//                }
//
//            }
//        });
//
//        relDecrease.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                double calculatedAmt = enteredAmount - fare_interval;
//                if(calculatedAmt < minFare){
//                    Log.e("Inn","ds");
//
//
//                    tvTostTitle.setText("Min fare for this ride is "+currency+""+minFare);
//
//                    llShowTost.setVisibility(View.VISIBLE);
//                    llShowTost.postDelayed(new Runnable() {
//                        public void run() {
//                            llShowTost.setVisibility(View.GONE);
//                        }
//                    }, 2000);
//
//                    //Toast.makeText(mContext, "Min fare for this ride is "+currency+""+minFare, Toast.LENGTH_SHORT).show();
//                }else{
//                    enteredAmount = calculatedAmt;
//                    Log.e("Out","ds");
//                    tvMinFare.setText(currency+""+enteredAmount);
//                }
//            }
//        });
//
//    }
//
//
//
//    @Override
//    public void onMapReady(GoogleMap googleMap) {
//        mMap = googleMap;
//        mMap.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style));
//        LatLng currentLocation = new LatLng(sourceLatitude, sourceLongitude);
//        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16));
//        String timeRide  =  Preferences.get(mContext,Preferences.DRIVER_ETA);
//        String driverETA  =  Preferences.get(mContext,Preferences.RIDE_TIME);
//
//        addCustomerMarker(addCustomerPointB(mMap,new LatLng(destinationLatitude,destinationLongitude),timeRide));
//
//        addCustomerMarker(addCustomerPointA(mMap,new LatLng(sourceLatitude,sourceLongitude),driverETA));
//
//    }
//
//
//
//    private void callApiStartBid() {
//        if (MyApplication.getInstance().isOnline()) {
//
//            btnLoading.setVisibility(View.VISIBLE);
//            pdLoading_view_RaisFare.setVisibility(View.VISIBLE);
//            btnRaiseFare.setVisibility(View.GONE);
//
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("drop_location_address", destinationName + "");
//                params.put("ride_distance", distanceValue);
//                params.put("latitude", sourceLatitude + "");
//                params.put("op_drop_latitude", destinationLatitude + "");
//                params.put("pickup_location_address", sourceName+"");
//                params.put("promo_to_apply", promo_to_apply);
//                params.put("promo_applied", promo_applied);
//                params.put("ride_time", "20");
//                params.put("op_drop_longitude", destinationLongitude + "");
//                params.put("longitude", sourceLongitude + "");
//                params.put("region_id", region_id + "");
//                params.put("customer_vat", customer_vat + "");
//                params.put("session_id", sessionId + "");
//                if(slot_hour != null && !slot_hour.equalsIgnoreCase("")){
//                    params.put("slot_matched", slot_matched + "");
//                    params.put("slot_hour", slot_hour + "");
//                }
//                params.put("fare", enteredAmount + "");
//                params.put("customer_base_fare", mainFare + "");
//                params.put("current_latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE) + "");
//                params.put("current_longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE) + "");
//                params.put("payment_preference", Preferences.get(mContext,Preferences.KEY_PAYMENT_PREFERENCE) + "");
//
//                if(bidding_structure != null && !bidding_structure.equals("")){
//                    params.put("bidding_structure", bidding_structure);
//                }
//
//                if(Preferences.get(mContext,Preferences.KEY_SOURCE_NAME_SHORT).equalsIgnoreCase("")){
//                    params.put("short_picup_address", Preferences.get(mContext,Preferences.KEY_SOURCE_NAME) + "");
//                }else{
//                    params.put("short_picup_address", Preferences.get(mContext,Preferences.KEY_SOURCE_NAME_SHORT) + "");
//                }
//
//                if(Preferences.get(mContext,Preferences.KEY_DESTINATION_NAME_SHORT).equalsIgnoreCase("")){
//                    params.put("short_drop_address", Preferences.get(mContext,Preferences.KEY_DESTINATION_NAME) + "");
//                }else{
//                    params.put("short_drop_address", Preferences.get(mContext,Preferences.KEY_DESTINATION_NAME_SHORT) + "");
//                }
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-Prams-callApiStartBid", "" + new JSONObject(params));
//
//                Call<JsonObject> resultCall = apiInterface.startBid(params);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//
//                        try {
//                            JSONObject jObj = new JSONObject(response.body().toString());
//                            if(jObj.getInt("flag") == 200){
//                                timerDriver = new Timer();
//                                isGetMoreDriverVisible = 0;
//                                isGetMoreDriverVisibleTimerCountDown=  initialTimer;
//
//                                displayDriverDialog();
//                                btnLoading.setVisibility(View.GONE);
//                                pdLoading_view_RaisFare.setVisibility(View.GONE);
//                                btnRaiseFare.setVisibility(View.VISIBLE);
//                            }else if (jObj.getInt("flag") == 426) {
//                                btnLoading.setVisibility(View.GONE);
//                                pdLoading_view_RaisFare.setVisibility(View.GONE);
//                                btnRaiseFare.setVisibility(View.VISIBLE);
//                                lowWalletDialog(jObj.getString("message"));
//                            }
//                            else if(jObj.getInt("flag")==ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                    jObj.getInt("flag")==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
//                                btnLoading.setVisibility(View.GONE);
//                                pdLoading_view_RaisFare.setVisibility(View.GONE);
//                                btnRaiseFare.setVisibility(View.VISIBLE);
//                                com.inride.client.core.util.Utils.logoutUser(mContext, StartBidActivity.this);
//                            }
//                            else  if(jObj.getInt("flag") == 603){
//                                logoutUser();
//                                btnLoading.setVisibility(View.GONE);
//                                pdLoading_view_RaisFare.setVisibility(View.GONE);
//                                btnRaiseFare.setVisibility(View.VISIBLE);
//                            }
//                            else if(jObj.getInt("flag")== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
//
//                                if (!isDialodShow()){
//                                    somethingWentWrongDialog();
//                                    btnLoading.setVisibility(View.GONE);
//                                    pdLoading_view_RaisFare.setVisibility(View.GONE);
//                                    btnRaiseFare.setVisibility(View.VISIBLE);
//                                }
//                            }
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        btnLoading.setVisibility(View.GONE);
//                        btnRaiseFare.setVisibility(View.VISIBLE);
//                        pdLoading_view_RaisFare.setVisibility(View.GONE);
//                        t.printStackTrace();
//                        if (!isDialodShow()){
//                            somethingWentWrongDialog();
//                        }
//                    }
//                });
//            } catch (Exception e) {
//                btnLoading.setVisibility(View.GONE);
//                btnRaiseFare.setVisibility(View.VISIBLE);
//                pdLoading_view_RaisFare.setVisibility(View.GONE);
//                e.printStackTrace();
//            }
//        }
//    }
//
//
//    @Override
//    protected void onPause() {
//        super.onPause();
//        MyApplication.REF_SMART_APPLICATION.getSocketRequestManager().disconnectSocket();
//    }
//
//    @Override
//    protected void onResume() {
//        super.onResume();
//        //  mReciever = new MyInternetReceiver(this);
//        //  broadcastIntent();
//        if (isDriverListShow){
//            progressindicator.animate().start();
//        }
//        MyApplication.REF_SMART_APPLICATION.getSocketRequestManager().connectSocket(this);
//        callApiLoginAccessToken(mContext);
//    }
//
//    DriverListAdapter driverListAdapter;
//    Dialog driverListDialog;
//    ProgressBar progressBar;
//    TextView progressBartxt_timer;
//    RelativeLayout rr_timerView;
//    boolean isDriverListShow = false;
//    LottieAnimationView loadingAnimation ;
//
//    public void displayDriverDialog(){
////aman change
//        relative.setVisibility(View.GONE);
//
//        driverListDialog = new Dialog(mContext, R.style.Theme_Dialog_new_one);
//        driverListDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
//        driverListDialog.setContentView(R.layout.dialog_driver_list);
//        Window window = driverListDialog.getWindow();
//        driverListDialog.setCancelable(false);
//        WindowManager.LayoutParams wlp = window.getAttributes();
//
//        wlp.gravity = Gravity.CENTER;
//        wlp.flags &= ~WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
//        window.setAttributes(wlp);
//
//        driverListDialog.getWindow().setLayout(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT);
//        RecyclerView recyclerDriverList =  driverListDialog.findViewById(R.id.recyclerDriverList);
//        TextView tvCancelRequestRide =  driverListDialog.findViewById(R.id.tvCancelRequestRide);
//        loadingAnimation =  driverListDialog.findViewById(R.id.loadingAnimation);
//        progressindicator =  driverListDialog.findViewById(R.id.progressindicator);
//        recyclerDriverList.setLayoutManager(new LinearLayoutManager(this));
//
//        isDriverListShow  =true;
//        driverListAdapter = new DriverListAdapter(mContext,rideRequestDriverLists);
//        recyclerDriverList.setAdapter(driverListAdapter);
//
//        tvCancelRequestRide.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//
//                btn_ok.setText(mContext.getString(R.string.yes));
//                bottomSheetBehaviorChangeStatus.setState(BottomSheetBehavior.STATE_EXPANDED);
//                if(bottomSheetBehaviorChangeStatus.getState() == BottomSheetBehavior.STATE_EXPANDED){
//                    coord_Offline.setBackgroundColor(ContextCompat.getColor(mContext, R.color.dim));
//                }
//                ll_onlineStatus.setVisibility(View.VISIBLE);
//
//
//
//            }
//        });
//
//        if(mapRipple != null)
//            setMapRipple();
//        driverListDialog.show();
//        // rr_dimmerImage.setVisibility(View.GONE);
//
//
//
//        progressBar = (ProgressBar) driverListDialog.findViewById(R.id.progressBar);
//        progressBartxt_timer = (TextView) driverListDialog.findViewById(R.id.progressBartxt_timer);
//        rr_timerView = (RelativeLayout) driverListDialog.findViewById(R.id.rr_timerView);
//        progressBar.setMax(initialTimer);
//        progressBar.setProgress(initialTimer);
//
//        if(userCurrentStatus != null && userCurrentStatus.getSlot_hour() != null
//        && userCurrentStatus.getSlot_hour() != 0.0){
//            slot_hour = String.valueOf(userCurrentStatus.getSlot_hour());
//            slot_matched = userCurrentStatus.getSlot_matched();
//         }
//
//        checkDriverList();
//
//
//        slidingLayoutSafty = driverListDialog.findViewById(R.id.slidingLayoutSafty);
//        coord_Offline = driverListDialog.findViewById(R.id.coord_Offline);
//        ll_onlineStatus = driverListDialog.findViewById(R.id.ll_onlineStatus);
//        bottomSheetBehaviorChangeStatus = BottomSheetBehavior.from(slidingLayoutSafty);
//        bottomSheetBehaviorChangeStatus.setDraggable(false);
//        bottomSheetBehaviorChangeStatus.setHideable(true);
//        bottomSheetBehaviorChangeStatus.setState(BottomSheetBehavior.STATE_HIDDEN);
//        btn_ok=  driverListDialog.findViewById(R.id.btn_okk);
//        btnBack=  driverListDialog.findViewById(R.id.btnBackStatus);
//        progressChangeStatus=  driverListDialog.findViewById(R.id.progressChangeStatus);
//
//        if(bottomSheetBehaviorChangeStatus.getState() == BottomSheetBehavior.STATE_EXPANDED){
//            //coord_Offline.setAlpha(1f);
//            coord_Offline.setBackgroundColor(ContextCompat.getColor(mContext, R.color.dim));
//        } else if (bottomSheetBehaviorChangeStatus.getState() == BottomSheetBehavior.STATE_HIDDEN) {
//            //coord_Offline.animate().alpha(0f);
//            coord_Offline.setBackground(null);
//        }
//        bottomSheetBehaviorChangeStatus.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
//            @Override
//            public void onStateChanged(@NonNull View bottomSheet, int newState) {
//
//            }
//
//            @Override
//            public void onSlide(@NonNull View bottomSheet, float slideOffset) {
//                if (slideOffset > 0.8) {
//                } else if (slideOffset > 0.7) {
//                    coord_Offline.setBackgroundColor(ContextCompat.getColor(mContext, R.color.dim));
//
//                } else if (slideOffset > 0.6) {
//                    coord_Offline.setBackgroundColor(ContextCompat.getColor(mContext, R.color.dim));
//                    // backgroundTransparent.setAlpha(0.7f);
//
//                } else if (slideOffset > 0.5) {
//                    // backgroundTransparent.setAlpha(0.5f);
//                    coord_Offline.setBackgroundColor(ContextCompat.getColor(mContext, R.color.dim));
//                } else if (slideOffset > 0.4) {
//                    //  backgroundTransparent.setAlpha(0.3f);
//                    coord_Offline.setBackgroundColor(ContextCompat.getColor(mContext, R.color.dim));
//                } else if (slideOffset > 0.2) {
//                    //  backgroundTransparent.setAlpha(0.2f);
//                    coord_Offline.setBackground(null);
//                } else if (slideOffset == 0.0) {
//                    coord_Offline.setBackground(null);
//
//                }
//            }
//        });
//
//
//        btn_ok.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                btnBack.setClickable(false);
//                btnBack.setEnabled(false);
//                btn_ok.setClickable(false);
//                btn_ok.setEnabled(false);
//                // changeStatusSheet.dismiss();
//                progressChangeStatus.setVisibility(View.VISIBLE);
//                btn_ok.setText("");
//                callCancelRequest(2);
//
//               /* if (bottomSheetBehaviorChangeStatus.getState() == BottomSheetBehavior.STATE_EXPANDED){
//                    bottomSheetBehaviorChangeStatus.setState(BottomSheetBehavior.STATE_HIDDEN);
//                   // progressChangeStatus.setVisibility(View.GONE);
//                }*/
//
//            }
//        });
//        btnBack.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                bottomSheetBehaviorChangeStatus.setState(BottomSheetBehavior.STATE_HIDDEN);
//                // coord_Offline.setBackground(null);
//            }
//        });
//
//
//    }
//
//    @Subscribe(threadMode = ThreadMode.MAIN)
//    public void onEvent(CustomerRequestSocket data) {
//        android.util.Log.e("DheerajJi-Socket",""+data.getMessage());
//
//        try {
//            JSONObject jObj = new JSONObject(data.getMessage());
//            if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 301) {
//                MediaPlayer mp = MediaPlayer.create(this, R.raw.clientnotification);
//                mp.start();
//              //  timerDriver.;
//                Boolean isAlreadyAvailable = false;
//                if(rideRequestDriverLists != null && rideRequestDriverLists.size() > 0){
//                    for (int i=0;i<rideRequestDriverLists.size();i++){
//                        if(rideRequestDriverLists.get(i).getDriverID() == jObj.getInt("driver_id")){
//                            isAlreadyAvailable = true;
//                            break;
//                        }
//                    }
//                }
//                if(!isAlreadyAvailable){
//                    RideRequestDriverList rideRequestDriverList = new RideRequestDriverList();
//                    rideRequestDriverList.setDriverFare(jObj.getDouble("driver_fare"));
//                    rideRequestDriverList.setDriverImage(jObj.getString("driver_image"));
//                    rideRequestDriverList.setDriverName(jObj.getString("driver_name"));
//                    rideRequestDriverList.setPickupDistance(jObj.getString("farFrom_pickup_distance"));
//                    rideRequestDriverList.setPickupTime(jObj.getString("farFrom_pickup_time"));
//                    rideRequestDriverList.setDriverTimer(jObj.getInt("driverTimer"));
//                    rideRequestDriverList.setDriverActualTimer(jObj.getInt("driverTimer"));
//                    rideRequestDriverList.setModel(jObj.getString("model"));
//                    rideRequestDriverList.setBrand(jObj.getString("brand"));
//                    rideRequestDriverList.setRating(jObj.getDouble("rating"));
//                    rideRequestDriverList.setDriverID(jObj.getInt("driver_id"));
//                    rideRequestDriverList.setProvider_name(jObj.getString("provider_name"));
//                    rideRequestDriverList.setYear(jObj.getInt("year"));
//                    rideRequestDriverList.setTotal_ride_taken(jObj.getInt("total_ride_taken"));
//
//                    if (jObj.getDouble("driver_fare") == enteredAmount || jObj.getDouble("driver_fare") < enteredAmount){
//                        rideRequestDriverList.setSamePrice(true);
//                    }
//
//                    rideRequestDriverLists.add(rideRequestDriverList);
//                }
//
//            }
//
//            if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 5) {
//
//                GCMIntentService.notificationForAcceptedRide(mContext,String.valueOf(jObj.getString("title")),jObj.getString("message"));
//
//
//                Gson gson = new Gson();
//                String mLastEngagmentData = data.getMessage();
//                LastEngagementInfo lastEngagementInfo = gson.fromJson(mLastEngagmentData, LastEngagementInfo.class);
//
//
//                if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.getStatus() ||
//                        EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.getStatus() ||
//                        EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.getStatus() ||
//                        EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.getStatus()) {
//                    cancelDriverETATime();
//                    Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,mLastEngagmentData);
//                    Intent i  = new Intent(mContext,ArrvingDriverActivity.class);
//                    i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                    startActivity(i);
//                }
//                //callApiLoginAccessToken(this);
//            }
//
//            if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 317) {
//                callApiLoginAccessToken(this);
//            }
//
//        }catch (Exception e){
//            e.printStackTrace();
//        }
//    }
//
//
//    @Subscribe(threadMode = ThreadMode.MAIN)
//    public void onEvent(Map  data) {
//        Log.e("DheerajJi-StartBid",""+data);
//        //GCMIntentService.clearNotifications(mContext);
//        if(data!= null){
//            String message = String.valueOf(data.get(KEY_MESSAGE));
//
//            try {
//                JSONObject jObj = new JSONObject(message);
//
//                if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 5) {
//                    //GCMIntentService.notificationForAcceptedRide(mContext,String.valueOf(jObj.getString("title")),String.valueOf(data.get("body")));
//                }
//
//                if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 301) {
//                    GCMIntentService.startRing(this,1);
//                    RideRequestDriverList rideRequestDriverList = new RideRequestDriverList();
//                    rideRequestDriverList.setDriverFare(jObj.getDouble("driver_fare"));
//                    rideRequestDriverList.setDriverImage(jObj.getString("driver_image"));
//                    rideRequestDriverList.setDriverName(jObj.getString("driver_name"));
//                    rideRequestDriverList.setPickupDistance(jObj.getString("farFrom_pickup_distance"));
//                    rideRequestDriverList.setPickupTime(jObj.getString("farFrom_pickup_time"));
//                    rideRequestDriverList.setDriverTimer(jObj.getInt("driverTimer"));
//                    rideRequestDriverList.setDriverActualTimer(jObj.getInt("driverTimer"));
//                    rideRequestDriverList.setModel(jObj.getString("model"));
//                    rideRequestDriverList.setBrand(jObj.getString("brand"));
//                    rideRequestDriverList.setRating(jObj.getDouble("rating"));
//                    rideRequestDriverList.setDriverID(jObj.getInt("driver_id"));
//                    rideRequestDriverList.setProvider_name(jObj.getString("provider_name"));
//                    rideRequestDriverList.setYear(jObj.getInt("year"));
//                    rideRequestDriverList.setTotal_ride_taken(jObj.getInt("total_ride_taken"));
//
//                    if (jObj.getDouble("driver_fare") == enteredAmount){
//                        rideRequestDriverList.setSamePrice(true);
//                    }
//
//                    rideRequestDriverLists.add(rideRequestDriverList);
//                }
//            }catch (Exception e){
//                e.printStackTrace();
//            }
//        }
//        // homeTabAdapter.notifyDataSetChanged();
//    }
//    //aman timer
//    public void checkDriverList(){
//
//        progressBartxt_timer.setText(""+isGetMoreDriverVisibleTimerCountDown);
//        driverTimerTaskETA =  new TimerTask() {
//            @Override
//            public void run() {
//                Log.e("TImerrrrr",isGetMoreDriverVisible+"");
//                if(rideRequestDriverLists != null && rideRequestDriverLists.size()==0){
//                    runOnUiThread(new Runnable() {
//                        @Override
//                        public void run() {
//                            //  loadingAnimation.setVisibility(View.VISIBLE);
//                            progressindicator.setVisibility(View.VISIBLE);
//                            rr_timerView .setVisibility(View.VISIBLE);
//
//                            isGetMoreDriverVisibleTimerCountDown = isGetMoreDriverVisibleTimerCountDown - 1;
//                            if(isGetMoreDriverVisibleTimerCountDown >= 1){
//                                if(driverListDialog != null){
//                                    //callCancelRequest(3);
//                                    progressBartxt_timer.setText("" + isGetMoreDriverVisibleTimerCountDown);
//                                    progressBar.setProgress(isGetMoreDriverVisibleTimerCountDown);
//                                }
//                            }
//                            else if (isGetMoreDriverVisibleTimerCountDown == 0) {
//                                progressBartxt_timer.setText("" + isGetMoreDriverVisibleTimerCountDown);
//                                progressBar.setProgress(isGetMoreDriverVisibleTimerCountDown);
//                                //    rr_dimmerImage.setVisibility(View.VISIBLE);
//                                rr_timerView.setVisibility(View.GONE);
//
//                                clearAllNotification();
//                                cancelDriverETATime();
//                                driverListDialog.dismiss();
//                                isDriverListShow = false;
//
//                                runOnUiThread(() -> getMoreOfferDialog("3") );
//                            }
//
//                        }
//                    });
//
//
//                }else{
//                    runOnUiThread(new Runnable() {
//                        @Override
//                        public void run() {
//                            // loadingAnimation.setVisibility(View.GONE);
//                            progressindicator.setVisibility(View.GONE);
//                            rr_timerView.setVisibility(View.GONE);
//                            progressBartxt_timer.setText(""+isGetMoreDriverVisibleTimerCountDown);
//                        }
//                    });
//                    if(rideRequestDriverLists != null && rideRequestDriverLists.size()>0){
//                        for (int i=0;i<rideRequestDriverLists.size();i++){
//                            int finalProgress = rideRequestDriverLists.get(i).getDriverTimer() - 1;
//                            rideRequestDriverLists.get(i).setDriverTimer(finalProgress);
//                            Log.e("rideRequestDriverLists",rideRequestDriverLists.get(i).getDriverTimer()+"");
//                            if(finalProgress < 0){
//                                clearNotification(rideRequestDriverLists.get(i).getDriverID());
//                                rideRequestDriverLists.remove(i);
//                                break;
//                            }
//                        }
//
//                        runOnUiThread(new Runnable() {
//                            @Override
//                            public void run() {
//                                driverListAdapter.addAll(rideRequestDriverLists);
//                            }
//                        });
//                    }
//                    isGetMoreDriverVisible = 0;
//                    isGetMoreDriverVisibleTimerCountDown =   isGetMoreDriverVisibleTimerCountDown;
//                }
//            }
//        };
//
//        timerDriver.scheduleAtFixedRate(driverTimerTaskETA, 1000, 1000);
//    }
//
//
//
//    public void clearNotification(long driverID){
//        NotificationManager notificationManager = (NotificationManager)getSystemService(Context.NOTIFICATION_SERVICE);
//        notificationManager.cancel((int) driverID);
//    }
//
//    public void clearAllNotification(){
//        NotificationManager nMgr = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
//        nMgr.cancelAll();
//    }
//
//    public void cancelDriverETATime() {
//        try {
//            if (driverTimerTaskETA != null) {
//                rr_timerView.setVisibility(View.GONE);
//                progressBartxt_timer.setText(""+isGetMoreDriverVisibleTimerCountDown);
//
//                driverTimerTaskETA.cancel();
//                driverTimerTaskETA = null;
//            }
//            if (timerDriver != null) {
//                timerDriver.cancel();
//                timerDriver.purge();
//                timerDriver = null;
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//
//    @Override
//    public void onStart() {
//        super.onStart();
//        if (!EventBus.getDefault().isRegistered(this)) {
//            EventBus.getDefault().register(this);
//        }
//        String blackListApi = Preferences.get(mContext,Preferences.KEY_BLACKLIST_API);
//        if(blackListApi.contains("isIn_ride")){
//            checkDriveStatusTimerStart();
//        }
//    }
//
//    @Override
//    public void onStop() {
//        super.onStop();
//        cancelDriveStatusETATime();
//    }
//
//    @Override
//    protected void onDestroy() {
//        super.onDestroy();
//        if (EventBus.getDefault().isRegistered(this)) {
//            EventBus.getDefault().unregister(this);
//        }
//        cancelDriverETATime();
//        if(driverListDialog != null && driverListDialog.isShowing()){
//            driverListDialog.dismiss();
//            isDriverListShow = false;
//        }
//        if(getMoreOfferDialog != null && getMoreOfferDialog.isShowing()){
//            getMoreOfferDialog.dismiss();
//        }
//    }
//
//
//
//    public void callCancelRequestMissed() {
//        clearAllNotification();
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                HashMap<String, String> params = new HashMap<>();
//                String lat =  Preferences.get(this, Preferences.KEY_LATITUDE);
//                String longt =   Preferences.get(this, Preferences.KEY_LONGITUDE);
//                params.put("access_token", Preferences.get(mContext,Preferences.ACCESS_TOKEN));
//                params.put("os_version", MyApplication.getInstance().osVersion());
//                params.put("latitude", "" + lat);
//                params.put("longitude", "" + longt);
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("login_type", "0");
//                params.put("is_missed", "true");
//                params.put("session_id", sessionId + "");
//                params.put("cancellation_reasons",  "changed the plan");
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("OTPparams", "" + new JSONObject(params));
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                Call<JsonObject> resultCall = apiInterface.cancleRequestBid(params);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                    }
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        t.printStackTrace();
//                    }
//                });
//            }
//            catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//
//    public void getMoreOfferDialog(String type){
//        Log.e("getMoreOfferDialog",type);
//        callCancelRequestMissed();
//        //   rr_dimmerImage.setVisibility(View.VISIBLE);
//        relative.setVisibility(View.GONE);
//        final Handler handler = new Handler(Looper.getMainLooper());
//        handler.postDelayed(new Runnable() {
//            @Override
//            public void run() {
//                if (mMap!=null && builder != null){
//                    mMap.setPadding(150, 290, 150, 920);
//                    Log.e("Google-Animater", "11");
//                    mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 150), 300, null);
//                }
//            }
//        }, 5000);
//
//        relative.setVisibility(View.GONE);
//        //  bottomSheetBehaviorChangeStatus.setState(BottomSheetBehavior.STATE_HIDDEN);
//        getMoreOfferDialog = new Dialog(mContext, R.style.Theme_DialogNew);
//        getMoreOfferDialog.setContentView(R.layout.more_offer_dialog);
//
//
//        Window window = getMoreOfferDialog.getWindow();
//        WindowManager.LayoutParams wlp = window.getAttributes();
//
//        wlp.gravity = Gravity.CENTER;
//        wlp.flags &= ~WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
//        window.setAttributes(wlp);
//        getMoreOfferDialog.getWindow().setLayout(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT);
//
//        TextView btnGetMoreOffer =  getMoreOfferDialog.findViewById(R.id.btnGetMoreOffer);
//        TextView btnChangeFare =  getMoreOfferDialog.findViewById(R.id.btnChangeFare);
//        TextView btnCancelRequestNew =  getMoreOfferDialog.findViewById(R.id.btnCancelRequestNew);
//
//        TextView tvDidntFind =  getMoreOfferDialog.findViewById(R.id.tvDidntFind);
//        TextView lblRecemeded =  getMoreOfferDialog.findViewById(R.id.lblRecemeded);
//        ProgressBar pdLoadingCancel =  getMoreOfferDialog.findViewById(R.id.pdLoadingCancel);
//
//        if(slot_hour != null && !slot_hour.equalsIgnoreCase("")){
//            btnChangeFare.setVisibility(View.GONE);
//        }else{
//            btnChangeFare.setVisibility(View.VISIBLE);
//        }
//
//
//        if(!Preferences.get(mContext,Preferences.KEY_MORE_OFFER).equals("")) {
//            Gson gsonsession = new GsonBuilder().create();
//            MORE_OFFER more_offer = gsonsession.fromJson(Preferences.get(mContext, Preferences.KEY_MORE_OFFER), new TypeToken<MORE_OFFER>() {
//            }.getType());
//            tvDidntFind.setText(more_offer.getDINNOT());
//            lblRecemeded.setText(more_offer.getWE_RECOMMENT());
//            btnGetMoreOffer.setText(more_offer.getGETMORE_OFFER());
//            btnChangeFare.setText(more_offer.getCHANGE_FARE());
//            btnCancelRequestNew.setText(more_offer.getCANCEL_REQUEST());
//        }
//
//
//
//        getMoreOfferDialog.setCancelable(false);
//        btnCancelRequestNew.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if (MyApplication.getInstance().isOnline()) {
//                    pdLoadingCancel.setVisibility(View.VISIBLE);
//                    btnCancelRequestNew.setVisibility(View.GONE);
//                    cancelDriverETATime();
//                    // getMoreOfferDialog.dismiss();
//                    //  getMoreOfferDialog.cancel();
//                    callCancelRequest(5);
//                    new Handler().postDelayed(new Runnable() {
//                        @Override
//                        public void run() {
//                            pdLoadingCancel.setVisibility(View.GONE);
//                            btnCancelRequestNew.setVisibility(View.VISIBLE);
//                        }
//                    },3000);
//                    // relative.setVisibility(View.VISIBLE);
//                    if (mMap!=null){
//                        mMap.setPadding(150, 290, 150, 600);
//                        Log.e("Google-Animater", "11");
//                        if(builder != null){
//                            mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 150), 300, null);
//                        }
//                    }
//                }else{
//                    Toast.makeText(mContext, "No Internet Connection", Toast.LENGTH_SHORT).show();
//
//                }
//            }
//        });
//        btnGetMoreOffer.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if (MyApplication.getInstance().isOnline()) {
//                    cancelDriverETATime();
//                    getMoreOfferDialog.dismiss();
//                    getMoreOfferDialog.cancel();
//                    callApiStartBid();
//                }else{
//                    Toast.makeText(mContext, "No Internet Connection", Toast.LENGTH_SHORT).show();
//                }
//
//            }
//        });
//
//        btnChangeFare.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if (MyApplication.getInstance().isOnline()) {
//                    cancelDriverETATime();
//                    getMoreOfferDialog.dismiss();
//                    getMoreOfferDialog.cancel();
//                    relative.setVisibility(View.VISIBLE);
//                    if (mMap != null && builder != null) {
//                        try {
//                            mMap.setPadding(150, 290, 150, 600);
//                            Log.e("Google-Animater", "11");
//                            mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 150), 300, null);
//                        } catch (Exception e) {
//                            Log.e("StartBidActivity", "animateCamera failed: " + e.getMessage());
//                        }
//                    }
//                }else{
//                    Toast.makeText(mContext, "No Internet Connection", Toast.LENGTH_SHORT).show();
//                }
//            }
//        });
//
//        if(getMoreOfferDialog != null)
//            getMoreOfferDialog.show();
//
//    }
//
//
//    public void callDeclinedApi(long driver_id,double fare_) {
//        clearNotification(driver_id);
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("drop_location_address", destinationName + "");
//                params.put("ride_distance", distanceValue);
//                params.put("latitude", sourceLatitude + "");
//                params.put("op_drop_latitude", destinationLatitude + "");
//                params.put("pickup_location_address", sourceName);
//                params.put("promo_to_apply", promo_to_apply);
//                params.put("promo_applied", promo_applied);
//                params.put("ride_time", "20");
//                params.put("op_drop_longitude", destinationLongitude + "");
//                params.put("longitude", sourceLongitude + "");
//                params.put("region_id", region_id + "");
//                params.put("customer_vat", customer_vat + "");
//                params.put("fare", enteredAmount + "");
//                params.put("customer_base_fare", mainFare + "");
//                params.put("last_fare", fare_+"");
//                params.put("driver_id", driver_id + "");
//                params.put("session_id", sessionId + "");
//                params.put("current_latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE) + "");
//                params.put("current_longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE) + "");
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-Prams", "" + new JSONObject(params));
//
//                Call<JsonObject> resultCall = apiInterface.decilneDriver(params);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//                            JSONObject jObj = new JSONObject(response.body().toString());
//                            int flag = jObj.getInt("flag");
//                            if(jObj.getInt("flag") == 200){
//                            }
//                            else if(flag==ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                    flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
//
//                                Utils.logoutUser(mContext, StartBidActivity.this);
//                            }
//                            else if(jObj.getInt("flag")== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
//
//                                if (!isDialodShow()){
//                                    somethingWentWrongDialog();
//                                }
//                            }
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        t.printStackTrace();
//                        if (!isDialodShow()){
//                            somethingWentWrongDialog();
//                        }
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    public void callAcceptRide(long driver_id,double fare_) {
//        clearAllNotification();
//        if(getMoreOfferDialog != null && getMoreOfferDialog.isShowing()){
//            getMoreOfferDialog.dismiss();
//            getMoreOfferDialog.cancel();
//        }
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("drop_location_address", destinationName + "");
//                params.put("ride_distance", distanceValue);
//                params.put("latitude", sourceLatitude + "");
//                params.put("op_drop_latitude", destinationLatitude + "");
//                params.put("pickup_location_address", sourceName);
//                params.put("promo_to_apply", promo_to_apply);
//                params.put("promo_applied", promo_applied);
//                params.put("ride_time", "20");
//                params.put("op_drop_longitude", destinationLongitude + "");
//                params.put("longitude", sourceLongitude + "");
//                params.put("region_id", region_id + "");
//                params.put("customer_vat", customer_vat + "");
//                params.put("fare", fare_ + "");
//                params.put("session_id", sessionId + "");
//                params.put("driver_id", driver_id + "");
//                params.put("current_latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE) + "");
//                params.put("current_longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE) + "");
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-Prams", "" + new JSONObject(params));
//
//                Call<JsonObject> resultCall = apiInterface.acceptDriver(params);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//                            JSONObject jObj = new JSONObject(response.body().toString());
//                            int flag = jObj.getInt("flag");
//                            if(jObj.getInt("flag") == 200){
//                                callApiLoginAccessToken(mContext);
//                            }
//                            if(flag==ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                    flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
//
//                                Utils.logoutUser(mContext, StartBidActivity.this);
//                            }
//                            else if(jObj.getInt("flag")== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
//
//                                if (!isDialodShow()){
//                                    somethingWentWrongDialog();
//                                }
//                            }
//
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        t.printStackTrace();
//                        if (!isDialodShow()){
//                            somethingWentWrongDialog();
//                        }
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    public void callCancelRequest(int tpye) {
//        clearAllNotification();
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                // DialogPopup.showLoadingDialog(activity, getString(R.string.loading));
//                HashMap<String, String> params = new HashMap<>();
//                String lat =  Preferences.get(this, Preferences.KEY_LATITUDE);
//                String longt =   Preferences.get(this, Preferences.KEY_LONGITUDE);
//                params.put("access_token", Preferences.get(mContext,Preferences.ACCESS_TOKEN));
//                params.put("os_version", MyApplication.getInstance().osVersion());
//                params.put("latitude", "" + lat);
//                params.put("longitude", "" + longt);
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("login_type", "0");
//                params.put("session_id", sessionId + "");
//                params.put("cancellation_reasons",  "changed the plan");
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("OTPparams", "" + new JSONObject(params));
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                Call<JsonObject> resultCall = apiInterface.cancleRequestBid(params);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        cancelDriverETATime();
//                        Preferences.save(mContext,Preferences.LAST_SESSION_DATA,"");
//                        finish();
//                        if (btnBack!=null){
//                            btnBack.setClickable(true);
//                            btnBack.setEnabled(true);
//                        }
//                        if (btn_ok!=null){
//                            btn_ok.setClickable(true);
//                            btn_ok.setEnabled(true);
//                        }
//
//                        if (bottomSheetBehaviorChangeStatus!=null) {
//                            if (bottomSheetBehaviorChangeStatus.getState() == BottomSheetBehavior.STATE_EXPANDED) {
//                                bottomSheetBehaviorChangeStatus.setState(BottomSheetBehavior.STATE_HIDDEN);
//                                progressChangeStatus.setVisibility(View.GONE);
//                            }
//                        }
//                        pdLoading_view_cancel.setVisibility(View.GONE);
//                        if(tpye == 1){
//                            //  btnCancelRequest.setText(getString(R.string.cancel_request));
//                            pdLoading_view_cancel.setVisibility(View.GONE);
//                        }else{
//                            if(driverListDialog != null && driverListDialog.isShowing()){
//                                driverListDialog.dismiss();
//                                isDriverListShow = false;
//                            }
//                            if(getMoreOfferDialog != null && getMoreOfferDialog.isShowing()){
//                                getMoreOfferDialog.dismiss();
//                            }
//                        }
//
//                        JSONObject jObj = null;
//
//                        try {
//                            if(response != null && response.body() != null){
//                                jObj = new JSONObject(response.body().toString());
//                                int flag = jObj.getInt("flag");
//
//                                if(flag==ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                        flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
//
//                                    Utils.logoutUser(mContext, StartBidActivity.this);
//                                }
//                                else if(jObj.getInt("flag")== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
//
//                                    if (!isDialodShow()){
//                                        somethingWentWrongDialog();
//                                    }
//                                }
//                            }
//                        } catch (JSONException e) {
//                            //throw new RuntimeException(e);
//                            e.printStackTrace();
//                        }
//                    }
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        t.printStackTrace();
//                        if (!isDialodShow()){
//                            somethingWentWrongDialog();
//                        }
//                    }
//                });
//            }
//            catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//
//    public void setMapRipple(){
//        if(mapRipple != null){
//            mapRipple.stopRippleMapAnimation();
//        }
//        LatLng currentLocation = new LatLng(sourceLatitude, sourceLongitude);
//        if (mMap!=null){
//            mapRipple = new MapRipple(mMap, currentLocation, mContext);
//
//        }
//        mapRipple.withNumberOfRipples(2);
//        mapRipple.withFillColor(getColor(R.color.light_blue));
//        mapRipple.withStrokeColor(getColor(R.color.light_blue));
//        mapRipple.withStrokewidth(1);      // 10dp
//        mapRipple.withDistance(500);      // 2000 metres radius
//        mapRipple.withRippleDuration(8000);    //12000ms
//        mapRipple.withTransparency(0.5f);
//        mapRipple.startRippleMapAnimation();
//    }
//
//    public static Bitmap getTextBitmap(final Context context, String text, final int fontSize) {
//// ic_centre_pin_big
//        float scale = Math.min(ASSL.Xscale(), ASSL.Yscale());
//        final TextView textView = new TextView(context);
//        String textToWrite = text==null?"--":text;
//        textView.setText(textToWrite);
//
//        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, (int)(2 * (float)fontSize));
//        Typeface typeface = ResourcesCompat.getFont(context, R.font.poppins_semibold);
//        textView.setTypeface(typeface);
//        final Rect boundsText = new Rect();
//        int width = (int)(50.0f * 0.85 * 2);
//        int height = (int)(83.0f * 0.85 * 2);
//
//        final Bitmap.Config conf = Bitmap.Config.ARGB_8888;
//        final Bitmap bmpText = Bitmap.createBitmap(width, height, conf);
//
//        final Paint paint = textView.getPaint();
//        paint.getTextBounds(textToWrite, 0, textView.length(), boundsText);
//        paint.setTextAlign(Paint.Align.CENTER);
//        paint.setColor(Color.WHITE);
//
//        final Canvas canvasText = new Canvas(bmpText);
//
//        Drawable shape = context.getResources().getDrawable(R.drawable.marker_pink);
//        shape.setBounds(0, 5, bmpText.getWidth(), bmpText.getHeight());
//        shape.draw(canvasText);
//        canvasText.drawText(textToWrite, canvasText.getWidth() / 2, (23f*2), paint);
//        return bmpText;
//    }
//
//    public void logoutUser() {
//        try {
//            Preferences.clearPreference(mContext);
//
//            runOnUiThread(new Runnable() {
//
//                @Override
//                public void run() {
//
//                    Intent intent = new Intent(mContext, SessionExpiredActivity.class);
//                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
//                    mContext.startActivity(intent);
//                    finish();
//                    overridePendingTransition(
//                            R.anim.left_in,
//                            R.anim.left_out);
//
//                   /* AlertDialog.Builder builder = new AlertDialog.Builder(mContext, AlertDialog.THEME_DEVICE_DEFAULT_LIGHT);
//                    builder.setMessage(mContext.getResources().getString(R.string.your_login_session_expired)).setTitle(mContext.getResources().getString(R.string.alert));
//                    builder.setCancelable(false);
//                    builder.setPositiveButton(getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
//                        @Override
//                        public void onClick(DialogInterface dialog, int which) {
//                            try {
//                                dialog.dismiss();
//                                Intent intent = new Intent(mContext, SplashScreenActivity.class);
//                                intent.putExtra("no_anim", "yes");
//                                mContext.startActivity(intent);
//                                finish();
//                                overridePendingTransition(
//                                        R.anim.left_in,
//                                        R.anim.left_out);
//                            } catch (Exception e) {
//                                Log.i("excption logout",
//                                        e.toString());
//                            }
//                        }
//                    });
//
//                    AlertDialog alertDialog = builder.create();
//                    alertDialog.show();*/
//                }
//            });
//
//            //TODO commented branch.io
////            Branch.getInstance(cont).logout();
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//    }
//
//
//    private void filterPolylineData(){
//        Gson gson = new Gson();
//        String mapSequenceData =  Preferences.get(mContext, Preferences.KEY_MAP_SEQUANCE);
//        if (!mapSequenceData.equalsIgnoreCase("")){
//            //  String jsonResponse = "[{\"priorityOrder\": 2,\"mapName\": \"OPENSTREET\",\"info\": {\"URL\": \"https://nominatim.openstreetmap.org/reverse?\",\"paramList\": [\"lat\",\"lon\"]}},{\"priorityOrder\": 1,\"mapName\": \"SELFSERVER\",\"info\": {\"URL\": \"http://maps.in-ride.com:8080/ors/v2/directions/driving-car?\",\"paramList\": [\"start\",\"end\"]}},{\"priorityOrder\": 3,\"mapName\": \"GOOGLE\",\"info\": {\"URL\": \"https://maps.googleapis.com/maps/api/geocode/json?\",\"paramList\": [\"latlng\",\"key\"]}}]";
//            Type mapPriorityListType = new TypeToken<ArrayList<MapPriority>>(){}.getType();
//            ArrayList<MapPriority> mapPolylineList = gson.fromJson(mapSequenceData, mapPriorityListType);
//            ArrayList<MapPriority> modify = gson.fromJson(mapSequenceData, mapPriorityListType);
//            for (int i = 0; i < mapPolylineList.size(); i++) {
//                int priorityOrder = mapPolylineList.get(i).getPriorityOrder();
//                modify.set(priorityOrder-1,mapPolylineList.get(i));
//            }
//            int linePosition = 0;
//
//            if (modify.size()>0){
//                String mapName = mapPolylineList.get(0).getMapName();
//                if(mapName.equalsIgnoreCase("GOOGLE")){
//                    //aman line
//                    String google_key =  Preferences.get(mContext, Preferences.KEY_GOOGLE_MAP_KEY);
//                    String urlTopass = makeURL(google_key,sourceLatitude,sourceLongitude,destinationLatitude, destinationLongitude);
//                    callGoogleDirection(urlTopass,linePosition,modify);
//                    Log.e("GoogleAPIURL","-"+urlTopass);
//                } else if (mapName.equalsIgnoreCase("OPENSTREET")) {
//                    callApiOpenStreetPolyline(linePosition,modify);
//                }else if (mapName.equalsIgnoreCase("SELFSERVER")) {
//                    //Self_URL
//                    String selfServerUrl = mapPolylineList.get(0).getInfo().getUrl();
//                    String urlTopass = makeURLForSelf(selfServerUrl,sourceLatitude,sourceLongitude,destinationLatitude,destinationLongitude);
//                    callSelfDirection(urlTopass,linePosition,modify);
//                    Log.e("SelfAPIURL","-"+urlTopass);
//                }
//            }
//
//        }
//    }
//    private void callPolylineAterFail(int linePosition,ArrayList<MapPriority> modify ){
//        int updatePosition = linePosition+1;
//        if (updatePosition >=  modify.size()) {
//            System.out.println("Position is greater than the list size.");
//        } else {
//            String mapName = modify.get(updatePosition).getMapName();
//            if (mapName.equalsIgnoreCase("GOOGLE")) {
//                String google_key =  Preferences.get(mContext, Preferences.KEY_GOOGLE_MAP_KEY);
//                String urlTopass = makeURL(google_key,sourceLatitude, sourceLongitude, destinationLatitude, destinationLongitude);
//                callGoogleDirection(urlTopass, updatePosition, modify);
//                Log.e("GoogleAPIURL", "-" + urlTopass);
//            } else if (mapName.equalsIgnoreCase("OPENSTREET")) {
//                callApiOpenStreetPolyline(updatePosition, modify);
//            } else if (mapName.equalsIgnoreCase("SELFSERVER")) {
//                //Self_URL
//                String selfServerUrl = modify.get(updatePosition).getInfo().getUrl();
//                String urlTopass = makeURLForSelf(selfServerUrl,sourceLatitude, sourceLongitude, destinationLatitude, destinationLongitude);
//                callSelfDirection(urlTopass, updatePosition,modify);
//                Log.e("SelfAPIURL", "-" + urlTopass);
//            }
//        }
//    }
//    private void callApiOpenStreetPolyline(int linePosition,ArrayList<MapPriority> modify) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getOpenStreetPolylineClient().create(ApiInterface.class);
//                String local = LocaleHelper.getLanguage(MyApplication.getInstance());
//                Call<JsonObject> resultCall = apiInterface.createPolyLine(sourceLongitude + "", sourceLatitude + "",
//                        destinationLongitude + "", destinationLatitude + "",
//                        "false", "polyline", "true");
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//                            JSONObject mObj = new JSONObject(response.body().toString());
//                            if(mObj.getString("code").equals("NoRoute")){
//                                callPolylineAterFail(linePosition,modify);
//                                Toast.makeText(mContext, mObj.getString("message"), Toast.LENGTH_SHORT).show();
//                            }else{
//                                JSONArray mArray = mObj.getJSONArray("routes");
//                                JSONObject routes = mArray.getJSONObject(0);
//
//                                List<LatLng> mLatLongListForPolyline = Utils.getLatLngListFromOSM(response.body().toString());
//                                if (mLatLongListForPolyline.size() > 0) {
//                                    runOnUiThread(new Runnable() {
//
//                                        @Override
//                                        public void run() {
//
//                                            try {
//                                                if(pathToDropLocationPolyline != null){
//                                                    pathToDropLocationPolyline.remove();
//                                                }
//                                                pathToDropLocationPolylineOptions = new PolylineOptions();
//
//                                                pathToDropLocationPolylineOptions.color(ContextCompat.getColor(mContext, R.color.dark_blue))
//                                                        .geodesic(true).zIndex(0);
//
//                                                pathToDropLocationPolylineOptions.width(10);
//
//                                                for (int z = 0; z < mLatLongListForPolyline.size(); z++) {
//                                                    pathToDropLocationPolylineOptions.add(mLatLongListForPolyline.get(z));
//                                                }
//
//                                                if (pathToDropLocationPolyline != null) {
//                                                    pathToDropLocationPolyline.remove();
//                                                }
//                                                if (mMap!=null) {
//                                                    pathToDropLocationPolyline = mMap.addPolyline(pathToDropLocationPolylineOptions);
//                                                }
//
//
//                                                builder = new LatLngBounds.Builder();
//                                                builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
//
//                                                int bottom = 50;
//                                                if (mMap!=null) {
//                                                    mMap.setPadding(150, 290, 150, bottom);
//                                                    Log.e("Google-Animater", "11");
//                                                    mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 150), 300, null);
//                                                    mMap.getUiSettings().setAllGesturesEnabled(false);
//                                                    mMap.getUiSettings().setZoomControlsEnabled(false);
//                                                    mMap.getUiSettings().setZoomGesturesEnabled(false);
//                                                }
//                                            } catch (Exception e) {
//                                                e.printStackTrace();
//                                                callPolylineAterFail(linePosition,modify);
//                                            }
//
//                                        }
//                                    });
//                                }else {
//                                    callPolylineAterFail(linePosition,modify);
//                                }
//                            }
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                            callPolylineAterFail(linePosition,modify);
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        callPolylineAterFail(linePosition,modify);
//                        if(t.getMessage().toLowerCase().contains("failed to connect")){
//                            Toast.makeText(mContext, getString(R.string.some_error_occured), Toast.LENGTH_SHORT).show();
//                        }else{
//                            Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
//
//                        }
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//    private void callSelfDirection(String url,int linePosition,ArrayList<MapPriority> modify) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//                Call<JsonObject> resultCall = apiInterface.getGoogleDirection(url);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//                            Gson gsons = new Gson();
//                            String successResponses = gsons.toJson(response.body());
//                            Log.e("SelfServer", successResponses);
//                                    if (response.code() == 400) {
//                                        //for polyline
//                                        callPolylineAterFail(linePosition,modify);
//                                    } else  if (response.code() == 200){
//                                        try {
//                                            JSONObject jsonObject = new JSONObject(response.body().toString());
//                                            if (jsonObject.has("features")) {
//                                                JSONArray featuresArray = jsonObject.getJSONArray("features");
//                                                if (featuresArray.length() > 0) {
//                                                    List<LatLng> mLatLongListForPolyline = extractLatLngFromSelfServer(response.body().toString());
//                                                    if (mLatLongListForPolyline.size() > 0) {
//                                                        runOnUiThread(new Runnable() {
//                                                            @Override
//                                                            public void run() {
//                                                                try {
//                                                                    if(pathToDropLocationPolyline != null){
//                                                                        pathToDropLocationPolyline.remove();
//                                                                    }
//                                                                    pathToDropLocationPolylineOptions = new PolylineOptions();
//
//                                                                    pathToDropLocationPolylineOptions.color(ContextCompat.getColor(mContext, R.color.dark_blue))
//                                                                            .geodesic(true).zIndex(0);
//
//                                                                    pathToDropLocationPolylineOptions.width(10);
//
//                                                                    for (int z = 0; z < mLatLongListForPolyline.size(); z++) {
//                                                                        pathToDropLocationPolylineOptions.add(mLatLongListForPolyline.get(z));
//                                                                    }
//
//                                                                    if (pathToDropLocationPolyline != null) {
//                                                                        pathToDropLocationPolyline.remove();
//                                                                    }
//                                                                    if (mMap!=null) {
//                                                                        pathToDropLocationPolyline = mMap.addPolyline(pathToDropLocationPolylineOptions);
//                                                                    }
//
//
//                                                                    builder = new LatLngBounds.Builder();
//                                                                    builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
//
//                                                                    int bottom = 50;
//                                                                    if (mMap!=null) {
//                                                                        mMap.setPadding(150, 290, 150, bottom);
//                                                                        Log.e("Google-Animater", "11");
//                                                                        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 150), 300, null);
//                                                                        mMap.getUiSettings().setAllGesturesEnabled(false);
//                                                                        mMap.getUiSettings().setZoomControlsEnabled(false);
//                                                                        mMap.getUiSettings().setZoomGesturesEnabled(false);
//                                                                    }
//                                                                } catch (Exception e) {
//                                                                    e.printStackTrace();
//                                                                }
//                                                            }
//                                                        });
//                                                    }
//                                                    else {
//                                                        //for polyline
//                                                        callPolylineAterFail(linePosition,modify);
//                                                    }
//
//                                                } else {
//                                                    //for polyline
//                                                    callPolylineAterFail(linePosition, modify);
//                                                }
//                                            }
//                                            else {
//                                                //for polyline
//                                                callPolylineAterFail(linePosition, modify);
//                                            }
//                                        } catch (Exception e) {
//                                            e.printStackTrace();
//                                            //for polyline
//                                            callPolylineAterFail(linePosition, modify);
//                                        }
//                                    }else {
//                                        //for polyline
//                                        callPolylineAterFail(linePosition, modify);
//                                    }
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                            //for polyline
//                            callPolylineAterFail(linePosition, modify);
//                        }
//                    }
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        callPolylineAterFail(linePosition,modify);
//
//                    }
//                });
//            } catch (Exception e) {
//                callPolylineAterFail(linePosition,modify);
//
//            }
//        }
//    }
//    private void callGoogleDirection(String url,int linePosition, ArrayList<MapPriority> modify ) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//                Call<JsonObject> resultCall = apiInterface.getGoogleDirection(url);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//
//                                    if (response.code() == 400) {
//                                        JSONObject mObj = new JSONObject(response.errorBody().string());
//                                        if (mObj.getString("code").equals("NoRoute")) {
//                                            Toast.makeText(mContext, response.errorBody().string(), Toast.LENGTH_SHORT).show();
//                                        }
//                                        //for polyline
//                                        callPolylineAterFail(linePosition,modify);
//                                    } else {
//                                        try {
//                                            // Tranform the string into a json object
//                                            final JSONObject json = new JSONObject(response.body().toString());
//                                            JSONArray routeArray = json.getJSONArray("routes");
//                                           if (routeArray.length()>0) {
//                                               JSONObject routes = routeArray.getJSONObject(0);
//                                               JSONObject overviewPolylines = routes
//                                                       .getJSONObject("overview_polyline");
//                                               String encodedString = overviewPolylines.getString("points");
//                                               // List<LatLng> list = decodePoly(encodedString);
//                                               List<LatLng> mLatLongListForPolyline = decodePoly(encodedString);
//                                               if (mLatLongListForPolyline.size() > 0) {
//                                                   runOnUiThread(new Runnable() {
//
//                                                       @Override
//                                                       public void run() {
//
//                                                           try {
//                                                               if (pathToDropLocationPolyline != null) {
//                                                                   pathToDropLocationPolyline.remove();
//                                                               }
//                                                               pathToDropLocationPolylineOptions = new PolylineOptions();
//
//                                                               pathToDropLocationPolylineOptions.color(ContextCompat.getColor(mContext, R.color.dark_blue))
//                                                                       .geodesic(true).zIndex(0);
//
//                                                               pathToDropLocationPolylineOptions.width(10);
//
//                                                               for (int z = 0; z < mLatLongListForPolyline.size(); z++) {
//                                                                   pathToDropLocationPolylineOptions.add(mLatLongListForPolyline.get(z));
//                                                               }
//
//                                                               if (pathToDropLocationPolyline != null) {
//                                                                   pathToDropLocationPolyline.remove();
//                                                               }
//                                                               if (mMap != null) {
//                                                                   pathToDropLocationPolyline = mMap.addPolyline(pathToDropLocationPolylineOptions);
//                                                               }
//
//
//                                                               builder = new LatLngBounds.Builder();
//                                                               builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
//
//                                                               int bottom = 50;
//                                                               if (mMap != null) {
//                                                                   mMap.setPadding(150, 290, 150, bottom);
//                                                                   Log.e("Google-Animater", "11");
//                                                                   mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 150), 300, null);
//                                                                   mMap.getUiSettings().setAllGesturesEnabled(false);
//                                                                   mMap.getUiSettings().setZoomControlsEnabled(false);
//                                                                   mMap.getUiSettings().setZoomGesturesEnabled(false);
//                                                               }
//                                                           } catch (Exception e) {
//                                                               e.printStackTrace();
//                                                           }
//
//                                                       }
//                                                   });
//                                               } else {
//                                                   //for polyline
//                                                   callPolylineAterFail(linePosition, modify);
//                                               }
//                                           }else {
//                                               callPolylineAterFail(linePosition, modify);
//                                           }
//
//
//
//                                        } catch (Exception e) {
//                                            e.printStackTrace();
//                                            //for polyline
//                                            callPolylineAterFail(linePosition,modify);
//                                        }
//                                    }
//
//
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    }
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        //for polyline
//                        callPolylineAterFail(linePosition,modify);
//                    }
//                });
//            } catch (Exception e) {
//
//            }
//        }
//    }
//
//
//
//    public Marker addCustomerPointB(GoogleMap map, LatLng latLng, String time) {
//        MarkerOptions poolMarkerOptionEnd = new MarkerOptions();
//        poolMarkerOptionEnd.title("End");
//        poolMarkerOptionEnd.position(latLng);
//        poolMarkerOptionEnd.zIndex(2.0f);
//        // poolMarkerOptionEnd.icon(BitmapDescriptorFactory.fromBitmap(resizeBitmap("arrived_marker_ic",100,150)));
//       /* poolMarkerOptionEnd.icon(BitmapDescriptorFactory.fromBitmap(
//                getArriveTextBitmap(
//                        StartBidActivity.this, "Arrived by "+time, 15))); */
//
//       /* if(!Preferences.get(mContext,Preferences.LAST_SESSION_DATA).equals("")) {
//            poolMarkerOptionEnd.icon(BitmapDescriptorFactory.fromBitmap(getTextBitmap(mContext, "B", 12)));
//
//        }else{
//            poolMarkerOptionEnd.icon(BitmapDescriptorFactory.fromBitmap(
//                    getArriveTextBitmapSvg(
//                            StartBidActivity.this, "Arrived by "+time, 15)));
//        }*/
//
//
//
//
//
//
//        poolMarkerOptionEnd.icon(BitmapDescriptorFactory.fromBitmap(
//                getArriveTextBitmapSvg(
//                        StartBidActivity.this, "Arrived by "+time, 15)));
//
//
//        return map.addMarker(poolMarkerOptionEnd);
//    }
//
//    public Marker addCustomerPointA(GoogleMap map, LatLng latLng,String time) {
//        MarkerOptions poolMarkerOptionStart = new MarkerOptions();
//        poolMarkerOptionStart.title("Pickup location");
//        poolMarkerOptionStart.position(latLng);
//        poolMarkerOptionStart.zIndex(2.0f);
//
//        //  poolMarkerOptionStart.icon(BitmapDescriptorFactory.fromBitmap(getTextBitmap(mContext, time, 12)));
//       /* if(!Preferences.get(mContext,Preferences.LAST_SESSION_DATA).equals("")) {
//            poolMarkerOptionStart.icon(BitmapDescriptorFactory.fromBitmap(getTextBitmap(mContext, "A", 12)));
//        }else{
//            poolMarkerOptionStart.icon(BitmapDescriptorFactory.fromBitmap(createStoreMarker(time)));
//        }*/
//        poolMarkerOptionStart.icon(BitmapDescriptorFactory.fromBitmap(createStoreMarker(time)));
//
//
//        return map.addMarker(poolMarkerOptionStart);
//    }
//
//    private Bitmap createStoreMarker(String time) {
//        View markerLayout = getLayoutInflater().inflate(R.layout.store_marker_layout, null);
//        ImageView markerImage = (ImageView) markerLayout.findViewById(R.id.marker_image);
//        TextView markerRating = (TextView) markerLayout.findViewById(R.id.marker_text);
//        markerImage.setImageResource(R.drawable.marker_newpink);
//        markerRating.setText(time);
//        markerLayout.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
//        markerLayout.layout(0, 0, markerLayout.getMeasuredWidth(), markerLayout.getMeasuredHeight());
//        final Bitmap bitmap = Bitmap.createBitmap(markerLayout.getMeasuredWidth(), markerLayout.getMeasuredHeight(), Bitmap.Config.ARGB_8888);
//        Canvas canvas = new Canvas(bitmap);
//        markerLayout.draw(canvas);
//        return bitmap;
//    }
//
//    private Bitmap getArriveTextBitmapSvg(final Context context, String text, final int fontSize) {
//        View markerLayout = getLayoutInflater().inflate(R.layout.arrived_marker_layout, null);
//        ImageView markerImage = (ImageView) markerLayout.findViewById(R.id.marker_image);
//        TextView markerRating = (TextView) markerLayout.findViewById(R.id.marker_text);
//        markerImage.setImageResource(R.drawable.ic_arrived_marker);
//        markerRating.setText(text);
//        markerLayout.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
//        markerLayout.layout(0, 0, markerLayout.getMeasuredWidth(), markerLayout.getMeasuredHeight());
//        final Bitmap bitmap = Bitmap.createBitmap(markerLayout.getMeasuredWidth(), markerLayout.getMeasuredHeight(), Bitmap.Config.ARGB_8888);
//        Canvas canvas = new Canvas(bitmap);
//        markerLayout.draw(canvas);
//        return bitmap;
//    }
//
//
//    public static Bitmap getArriveTextBitmap(final Context context, String text, final int fontSize) {
//// ic_centre_pin_big
//        final TextView textView = new TextView(context);
//        String textToWrite = text==null?"--":text;
//        textView.setText(textToWrite);
//        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, (int)(2 * (float)fontSize));
//        Typeface typeface = ResourcesCompat.getFont(context, R.font.poppins_semibold);
//        //textView.setGravity(Gravity.CENTER | Gravity.CENTER);
//        textView.setTypeface(typeface);
//        final Rect boundsText = new Rect();
//        int width = (int)(220.0f * 0.85 * 2);
//        int height = (int)(100.0f * 0.85 * 2);
//
//        final Bitmap.Config conf = Bitmap.Config.ARGB_8888;
//        final Bitmap bmpText = Bitmap.createBitmap(width, height, conf);
//
//        final Paint paint = textView.getPaint();
//        paint.getTextBounds(textToWrite, 0, textView.length(), boundsText);
//        paint.setTextAlign(Paint.Align.CENTER);
//        paint.setColor(Color.WHITE);
//        paint.setStyle(Paint.Style.FILL);
//
//
//        final Canvas canvasText = new Canvas(bmpText);
//        Drawable shape = context.getResources().getDrawable(R.drawable.arrived_marker_ic);
//        shape.setBounds(0, 0, bmpText.getWidth(), bmpText.getHeight());
//        shape.draw(canvasText);
//        if(text!=null){
//            canvasText.drawText(textToWrite, canvasText.getWidth() / 2, (25f*2), paint);
//        }else{
//            canvasText.drawText(textToWrite, canvasText.getWidth() / 2, (25f*2), paint);
//
//        }
//        return bmpText;
//    }
//
//
//    private ArrayList<Marker> markersCustomers = new ArrayList<>();
//
//    private void clearCustomerMarkers() {
//        for (Marker marker : markersCustomers) {
//            marker.remove();
//        }
//        markersCustomers.clear();
//    }
//
//    private void addCustomerMarker(Marker marker) {
//        markersCustomers.add(marker);
//    }
//
//
//    @Override
//    public void onBackPressed() {
//        if(isBack){
//            super.onBackPressed();
//        }
//    }
//
//
//    private void callApiLoginAccessToken(Context mContext) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                // DialogPopup.showLoadingDialog(activity, getString(R.string.loading));
//                HashMap<String, String> params = new HashMap<>();
//                String lat =  Preferences.get(this, Preferences.KEY_LATITUDE);
//                String longt =   Preferences.get(this, Preferences.KEY_LONGITUDE);
//                params.put("access_token", Preferences.get(mContext,Preferences.ACCESS_TOKEN));
//                params.put("device_name", MyApplication.getInstance().deviceName());
//                params.put("os_version", MyApplication.getInstance().osVersion());
//                params.put("country", MyApplication.getInstance().country());
//                params.put("latitude", "" + lat);
//                params.put("longitude", "" + longt);
//                // params.put("client_id", Config.getAutosClientId());
//                params.put("login_type", "0");
//                //   params.put("reg_wallet_type", String.valueOf(linkedWallet));
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("OTPparams", "" + new JSONObject(params));
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                Call<RideStatusResponse> resultCall = apiInterface.getUserCurrentStatus(params);
//                resultCall.enqueue(new Callback<RideStatusResponse>() {
//                    @Override
//                    public void onResponse(Call<RideStatusResponse> call, Response<RideStatusResponse> response) {
//                        if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == (response.body() != null ? response.body().getFlag() : null)) {
//
//                            Gson gson = new Gson();
//                            String successResponse = gson.toJson(response.body());
//                            Preferences.save(mContext,Preferences.LAST_RIDE_DATA,"");
//                            if(response.body().getLastEngagementInfo()!= null &&
//                                    (response.body().getFlag() == 132 || response.body().getFlag() == 105) ){
//                                LastEngagementInfo lastEngagementInfo = response.body().getLastEngagementInfo().get(0);
//                                String mLastEngagmentData = gson.toJson(lastEngagementInfo);
//
//                                if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.getStatus() ||
//                                        EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.getStatus() ||
//                                        EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.getStatus() ||
//                                        EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.getStatus()) {
//                                    cancelDriverETATime();
//                                    Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,mLastEngagmentData);
//                                    Intent i  = new Intent(mContext,ArrvingDriverActivity.class);
//                                    i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                                    startActivity(i);
//                                    if(activeBid != null){
//                                        activeBid.clear();
//                                    }
//                                    if(rideRequestDriverLists != null){
//                                        rideRequestDriverLists.clear();
//                                    }
//                                }else{
//                                    cancelDriverETATime();
//                                    Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
//                                    new Handler().postDelayed(() -> {
//                                        Intent intent = new Intent(mContext, HomeActivityNew.class);
//                                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                                        startActivity(intent);
//
//                                    },1000);
//                                }
//                            }
//                            else if(response.body()!= null &&
//                                    response.body().getFlag() == 134){
//
//                                cancelDriverETATime();
//                                Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
//                                LastRide lastRide = response.body().getLastRide();
//                                String mLastRideData = gson.toJson(lastRide);
//                                Preferences.save(mContext,Preferences.LAST_RIDE_DATA,mLastRideData);
//
//                                ArrvingDriverActivity.cancelETATime();
//                                Intent intent = new Intent(mContext, RatingScreenActivityNew.class);
//                                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                                startActivity(intent);
//
//                            }
//                            else{
//                                cancelDriverETATime();
//                                Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
//                                new Handler().postDelayed(() -> {
//                                    Intent intent = new Intent(mContext, HomeActivityNew.class);
//                                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                                    startActivity(intent);
//                                },1000);
//                            }
//
//                        }
//                        else if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == (response.body() != null ? response.body().getFlag() : null)){
//                            Gson gson = new Gson();
//                            if(Preferences.get(mContext,Preferences.ENCRYPTION_URLS).contains("get_current_user_status")){
//                                String decryptedData = EncryptionUtils.decrypt(response.body().getEncryptData());
//                                RideStatusResponse mDataResponse = gson.fromJson(decryptedData, RideStatusResponse.class);
//                                Log.e("EVI===",decryptedData+"");
//                                decryptedDataGetCurrentUserStatus(mDataResponse);
//                                //response.body().setData(mDataResponse);
//                            }
//                        }
//                        else if(response.body()!= null &&
//                                response.body().getFlag() == 134){
//                            cancelDriverETATime();
//                            Gson gson = new Gson();
//                            Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
//                            LastRide lastRide = response.body().getLastRide();
//                            String mLastRideData = gson.toJson(lastRide);
//                            Preferences.save(mContext,Preferences.LAST_RIDE_DATA,mLastRideData);
//                            ArrvingDriverActivity.cancelETATime();
//                            Intent intent = new Intent(mContext, RatingScreenActivityNew.class);
//                            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                            startActivity(intent);
//
//                        }
//                        else if(response.body().getFlag()==101 || response.body().getFlag()==401){
//                            cancelDriverETATime();
//                            Toast.makeText(mContext, response.body().getError(), Toast.LENGTH_SHORT).show();
//                            Intent intent = new Intent(mContext, ChooseLoginActivityNew.class);
//                            intent.putExtra("no_anim", "yes");
//                            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                            mContext.startActivity(intent);
//                        }
//
//                        else
//                        {
//                            //Toast.makeText(mContext, response.body().getError(), Toast.LENGTH_SHORT).show();
////							Intent intent = new Intent(mContext,ChooseLoginActivity.class);
////							intent.putExtra("no_anim", "yes");
////							intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
////							mContext.startActivity(intent);
//                        }
//                    }
//                    @Override
//                    public void onFailure(Call<RideStatusResponse> call, Throwable t) {
//                        t.printStackTrace();
//                        //	Toast.makeText(mContext,  getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
//                    }
//                });
//            }
//            catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//
//    @Override
//    public void onInternetStateChange(Boolean status) {
//        if (status){
//
//        }else {
//
//        }
//    }
//
//
//    Timer checkDriveStatusTimer;
//    TimerTask checkDriveStatusTimerTaskETA;
//    public void checkDriveStatusTimerStart() {
//        String timer = Preferences.get(mContext, Preferences.KEY_CUSTOMER_LOCATION_TIMER);
//        int initialTimer = Integer.valueOf(timer);
//        try {
//            checkDriveStatusTimer = new Timer();
//            checkDriveStatusTimerTaskETA = new TimerTask() {
//                @Override
//                public void run() {
//                    try {
//                        callCheckStatus();
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
//                }
//            };
//            checkDriveStatusTimer.scheduleAtFixedRate(checkDriveStatusTimerTaskETA, initialTimer, initialTimer);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    public void cancelDriveStatusETATime() {
//        Log.e("callCheckStatusAPI","STOPP");
//        try {
//            if (checkDriveStatusTimerTaskETA != null) {
//                checkDriveStatusTimerTaskETA.cancel();
//                checkDriveStatusTimerTaskETA = null;
//            }
//            if (checkDriveStatusTimer != null) {
//                checkDriveStatusTimer.cancel();
//                checkDriveStatusTimer.purge();
//                checkDriveStatusTimer = null;
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    private void callCheckStatus()  {
//        Log.w("callCheckStatusAPI", "callCheckStatus");
//
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("latitude", Preferences.get(mContext, Preferences.KEY_LATITUDE) + "");
//                params.put("longitude", Preferences.get(mContext, Preferences.KEY_LONGITUDE) + "");
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-Prams", "" + new JSONObject(params));
//
//                Call<IsInRideModel> resultCall = apiInterface.isInRide(params);
//                resultCall.enqueue(new Callback<IsInRideModel>() {
//                    @Override
//                    public void onResponse(Call<IsInRideModel> call, Response<IsInRideModel> response) {
//                        try {
//                            if (response.body().getFlag() == 200) {
//                                if(response.body().getData().getIsInRide()){
//                                    callApiLoginAccessToken();
//                                }
//                            }else if (response.body().getFlag() == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                    response.body().getFlag() == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()) {
//
//                                com.inride.client.core.util.Utils.logoutUser(mContext, StartBidActivity.this);
//                                cancelDriverETATime();
//                            } else if (response.body().getFlag() == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
//                                if (!isDialodShow()) {
//                                    somethingWentWrongDialog();
//                                }
//
//                            }
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<IsInRideModel> call, Throwable t) {
//                        t.printStackTrace();
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    private void callApiLoginAccessToken() {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                // DialogPopup.showLoadingDialog(activity, getString(R.string.loading));
//                HashMap<String, String> params = new HashMap<>();
//                String lat =  Preferences.get(this, Preferences.KEY_LATITUDE);
//                String longt =   Preferences.get(this, Preferences.KEY_LONGITUDE);
//                params.put("access_token", Preferences.get(mContext,Preferences.ACCESS_TOKEN));
//                params.put("device_name", MyApplication.getInstance().deviceName());
//                params.put("os_version", MyApplication.getInstance().osVersion());
//                params.put("country", MyApplication.getInstance().country());
//                params.put("latitude", "" + lat);
//                params.put("longitude", "" + longt);
//                // params.put("client_id", Config.getAutosClientId());
//                params.put("login_type", "0");
//                //   params.put("reg_wallet_type", String.valueOf(linkedWallet));
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("OTPparams", "" + new JSONObject(params));
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                Call<RideStatusResponse> resultCall = apiInterface.getUserCurrentStatus(params);
//                resultCall.enqueue(new Callback<RideStatusResponse>() {
//                    @Override
//                    public void onResponse(Call<RideStatusResponse> call, Response<RideStatusResponse> response) {
//                        if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == response.body().getFlag()) {
//
//                            Gson gson = new Gson();
//                            String successResponse = gson.toJson(response.body());
//                            Preferences.save(mContext,Preferences.LAST_RIDE_DATA,"");
//                            if(response.body().getLastEngagementInfo()!= null &&
//                                    (response.body().getFlag() == 132 || response.body().getFlag() == 105) ){
//                                LastEngagementInfo lastEngagementInfo = response.body().getLastEngagementInfo().get(0);
//                                String mLastEngagmentData = gson.toJson(lastEngagementInfo);
//
//                                if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.getStatus() ||
//                                        EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.getStatus() ||
//                                        EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.getStatus() ||
//                                        EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.getStatus()) {
//                                    cancelDriverETATime();
//                                    Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,mLastEngagmentData);
//                                    Intent i  = new Intent(mContext,ArrvingDriverActivity.class);
//                                    i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                                    startActivity(i);
//                                }else{
//                                    cancelDriverETATime();
//                                    Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
//                                    new Handler().postDelayed(() -> {
//                                        Intent intent = new Intent(mContext, HomeActivityNew.class);
//                                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                                        startActivity(intent);
//
//                                    },1000);
//                                }
//                            }
//                            else if(response.body()!= null &&
//                                    response.body().getFlag() == 134){
//
//                                cancelDriverETATime();
//                                Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
//                                LastRide lastRide = response.body().getLastRide();
//                                String mLastRideData = gson.toJson(lastRide);
//                                Preferences.save(mContext,Preferences.LAST_RIDE_DATA,mLastRideData);
//
//                                ArrvingDriverActivity.cancelETATime();
//                                Intent intent = new Intent(mContext, RatingScreenActivityNew.class);
//                                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                                startActivity(intent);
//
//                            }
//                            else{
//                                cancelDriverETATime();
//                                Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
//                                new Handler().postDelayed(() -> {
//                                    Intent intent = new Intent(mContext, HomeActivityNew.class);
//                                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                                    startActivity(intent);
//                                },1000);
//                            }
//
//                        }
//                        else if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == (response.body() != null ? response.body().getFlag() : null)){
//                            Gson gson = new Gson();
//                            if(Preferences.get(mContext,Preferences.ENCRYPTION_URLS).contains("get_current_user_status")){
//                                String decryptedData = EncryptionUtils.decrypt(response.body().getEncryptData());
//                                RideStatusResponse mDataResponse = gson.fromJson(decryptedData, RideStatusResponse.class);
//                                Log.e("EVI===",decryptedData+"");
//                                decryptedDataGetCurrentUserStatus(mDataResponse);
//                                //response.body().setData(mDataResponse);
//                            }
//                        }
//                        else if(response.body()!= null &&
//                                response.body().getFlag() == 134){
//                            cancelDriverETATime();
//                            Gson gson = new Gson();
//                            Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
//                            LastRide lastRide = response.body().getLastRide();
//                            String mLastRideData = gson.toJson(lastRide);
//                            Preferences.save(mContext,Preferences.LAST_RIDE_DATA,mLastRideData);
//                            ArrvingDriverActivity.cancelETATime();
//                            Intent intent = new Intent(mContext, RatingScreenActivityNew.class);
//                            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                            startActivity(intent);
//
//                        }
//                        else if(response.body().getFlag()==101 || response.body().getFlag()==401){
//                            cancelDriverETATime();
//                            Toast.makeText(mContext, response.body().getError(), Toast.LENGTH_SHORT).show();
//                            Intent intent = new Intent(mContext,ChooseLoginActivityNew.class);
//                            intent.putExtra("no_anim", "yes");
//                            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                            mContext.startActivity(intent);
//                        }
//                    }
//                    @Override
//                    public void onFailure(Call<RideStatusResponse> call, Throwable t) {
//                        t.printStackTrace();
//                        //	Toast.makeText(mContext,  getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
//                    }
//                });
//            }
//            catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    public void decryptedDataGetCurrentUserStatus(RideStatusResponse mDataResponse){
//        if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == mDataResponse.getFlag()) {
//
//            Gson gson = new Gson();
//            Preferences.save(mContext,Preferences.LAST_RIDE_DATA,"");
//            if(mDataResponse.getLastEngagementInfo()!= null &&
//                    (mDataResponse.getFlag() == 132 || mDataResponse.getFlag() == 105) ){
//                LastEngagementInfo lastEngagementInfo = mDataResponse.getLastEngagementInfo().get(0);
//                String mLastEngagmentData = gson.toJson(lastEngagementInfo);
//
//                if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.getStatus() ||
//                        EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.getStatus() ||
//                        EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.getStatus() ||
//                        EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.getStatus()) {
//                    cancelDriverETATime();
//                    Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,mLastEngagmentData);
//                    Intent i  = new Intent(mContext,ArrvingDriverActivity.class);
//                    i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                    startActivity(i);
//                    if(activeBid != null){
//                        activeBid.clear();
//                    }
//                    if(rideRequestDriverLists != null){
//                        rideRequestDriverLists.clear();
//                    }
//                }else{
//                    cancelDriverETATime();
//                    Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
//                    new Handler().postDelayed(() -> {
//                        Intent intent = new Intent(mContext, HomeActivityNew.class);
//                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                        startActivity(intent);
//
//                    },1000);
//                }
//            }
//            else if(mDataResponse!= null &&
//                    mDataResponse.getFlag() == 134){
//
//                cancelDriverETATime();
//                Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
//                LastRide lastRide = mDataResponse.getLastRide();
//                String mLastRideData = gson.toJson(lastRide);
//                Preferences.save(mContext,Preferences.LAST_RIDE_DATA,mLastRideData);
//
//                ArrvingDriverActivity.cancelETATime();
//                Intent intent = new Intent(mContext, RatingScreenActivityNew.class);
//                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                startActivity(intent);
//
//            }
//            else{
//                cancelDriverETATime();
//                Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
//                new Handler().postDelayed(() -> {
//                    Intent intent = new Intent(mContext, HomeActivityNew.class);
//                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                    startActivity(intent);
//                },1000);
//            }
//
//        }
//        else if(mDataResponse!= null &&
//                mDataResponse.getFlag() == 134){
//            cancelDriverETATime();
//            Gson gson = new Gson();
//            Preferences.save(mContext,Preferences.LAST_ENGAGEMENT_DATA,"");
//            LastRide lastRide = mDataResponse.getLastRide();
//            String mLastRideData = gson.toJson(lastRide);
//            Preferences.save(mContext,Preferences.LAST_RIDE_DATA,mLastRideData);
//            ArrvingDriverActivity.cancelETATime();
//            Intent intent = new Intent(mContext, RatingScreenActivityNew.class);
//            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//            startActivity(intent);
//
//        }
//        else if(mDataResponse.getFlag()==101 || mDataResponse.getFlag()==401){
//            cancelDriverETATime();
//            Toast.makeText(mContext, mDataResponse.getError(), Toast.LENGTH_SHORT).show();
//            Intent intent = new Intent(mContext,ChooseLoginActivityNew.class);
//            intent.putExtra("no_anim", "yes");
//            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//            mContext.startActivity(intent);
//        }
//    }
//
//
//
//
//}