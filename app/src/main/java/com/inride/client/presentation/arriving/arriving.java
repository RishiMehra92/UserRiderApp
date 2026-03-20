//package com.inride.client.presentation.arriving;
//
//
//
//import static com.inride.client.core.fcm.NotificationConstant.KEY_FLAG;
//import static com.inride.client.core.fcm.NotificationConstant.KEY_MESSAGE;
//import static com.inride.client.core.fcm.NotificationConstant.KEY_TITLE;
//import static com.inride.client.core.util.Utils.decodePoly;
//import static com.inride.client.core.util.Utils.extractLatLngFromSelfServer;
//import static com.inride.client.core.util.Utils.makeURL;
//import static com.inride.client.core.util.Utils.makeURLForSelf;
//import static java.lang.Math.abs;
//import static java.lang.Math.atan;
//
//import android.Manifest;
//import android.annotation.SuppressLint;
//import android.app.ActivityManager;
//import android.app.Dialog;
//import android.app.Notification;
//import android.app.NotificationManager;
//import android.app.PendingIntent;
//import android.content.Context;
//import android.content.Intent;
//import android.content.pm.PackageManager;
//import android.graphics.Bitmap;
//import android.graphics.BitmapFactory;
//import android.graphics.Canvas;
//import android.graphics.Color;
//import android.graphics.Paint;
//import android.graphics.Rect;
//import android.graphics.Typeface;
//import android.graphics.drawable.ColorDrawable;
//import android.graphics.drawable.Drawable;
//import android.location.Criteria;
//import android.location.Location;
//import android.location.LocationManager;
//import android.os.Build;
//import android.os.Bundle;
//import android.os.Handler;
//import android.text.TextUtils;
//import android.util.DisplayMetrics;
//import android.util.Log;
//import android.util.TypedValue;
//import android.view.Gravity;
//import android.view.View;
//import android.view.ViewTreeObserver;
//import android.view.Window;
//import android.view.WindowManager;
//import android.view.inputmethod.InputMethodManager;
//import android.widget.EditText;
//import android.widget.ImageView;
//import android.widget.LinearLayout;
//import android.widget.ProgressBar;
//import android.widget.RelativeLayout;
//import android.widget.ScrollView;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.annotation.NonNull;
//import androidx.annotation.Nullable;
//import androidx.cardview.widget.CardView;
//import androidx.constraintlayout.widget.ConstraintLayout;
//import androidx.core.app.ActivityCompat;
//import androidx.core.app.NotificationCompat;
//import androidx.core.content.ContextCompat;
//import androidx.core.content.res.ResourcesCompat;
//import androidx.core.widget.NestedScrollView;
//import androidx.recyclerview.widget.LinearLayoutManager;
//
//import com.airbnb.lottie.LottieAnimationView;
//import com.bumptech.glide.Glide;
//import com.bumptech.glide.request.target.CustomTarget;
//import com.bumptech.glide.request.transition.Transition;
//import com.google.android.gms.maps.CameraUpdateFactory;
//import com.google.android.gms.maps.GoogleMap;
//import com.google.android.gms.maps.OnMapReadyCallback;
//import com.google.android.gms.maps.SupportMapFragment;
//import com.google.android.gms.maps.model.BitmapDescriptorFactory;
//import com.google.android.gms.maps.model.CameraPosition;
//import com.google.android.gms.maps.model.LatLng;
//import com.google.android.gms.maps.model.LatLngBounds;
//import com.google.android.gms.maps.model.MapStyleOptions;
//import com.google.android.gms.maps.model.Marker;
//import com.google.android.gms.maps.model.MarkerOptions;
//import com.google.android.gms.maps.model.Polyline;
//import com.google.android.gms.maps.model.PolylineOptions;
//import com.google.android.gms.tasks.OnCompleteListener;
//import com.google.android.gms.tasks.Task;
//import com.google.android.material.bottomsheet.BottomSheetBehavior;
//import com.google.android.material.bottomsheet.BottomSheetDialog;
//import com.google.firebase.messaging.FirebaseMessaging;
//import com.google.gson.Gson;
//import com.google.gson.GsonBuilder;
//import com.google.gson.JsonObject;
//import com.google.gson.reflect.TypeToken;
//
//import org.greenrobot.eventbus.EventBus;
//import org.greenrobot.eventbus.Subscribe;
//import org.greenrobot.eventbus.ThreadMode;
//import org.json.JSONArray;
//import org.json.JSONException;
//import org.json.JSONObject;
//
//import java.lang.reflect.Type;
//import java.text.ParseException;
//import java.text.SimpleDateFormat;
//import java.util.ArrayList;
//import java.util.Calendar;
//import java.util.Date;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Locale;
//import java.util.Map;
//import java.util.Timer;
//import java.util.TimerTask;
//import java.util.concurrent.TimeUnit;
//
//import com.google.maps.android.PolyUtil;
//import com.inride.client.R;
//import com.inride.client.core.base.BaseActivity;
//import com.inride.client.core.common.Preferences;
//import com.inride.client.core.common.PushFlags;
//import com.inride.client.core.database.LocationModel;
//import com.inride.client.core.fcm.GCMIntentService;
//import com.inride.client.core.fcm.NotificationConstant;
//import com.inride.client.core.location.IBaseLocationListener;
//import com.inride.client.core.network.retrofit.ApiClient;
//import com.inride.client.core.network.retrofit.ApiInterface;
//import com.inride.client.core.network.retrofit.ApiResponseFlags;
//import com.inride.client.core.network.retrofit.Constants;
//import com.inride.client.core.network.socket.CustomerArrivedSocket;
//import com.inride.client.core.util.ASSL;
//import com.inride.client.core.util.DateOperations;
//import com.inride.client.core.util.EncryptionUtils;
//import com.inride.client.core.util.HomeUtil;
//import com.inride.client.core.util.LocaleHelper;
//import com.inride.client.core.util.MyApplication;
//import com.inride.client.core.util.Utils;
//import com.inride.client.domain.models.EngagementStatus;
//import com.inride.client.domain.models.EventCurrentLocation;
//import com.inride.client.domain.models.LoginOtp.LastEngagementInfo;
//import com.inride.client.domain.models.RequestETAModel;
//import com.inride.client.domain.models.verifyOTP.Datum;
//import com.inride.client.domain.models.verifyOTP.LastRide;
//import com.inride.client.domain.models.verifyOTP.MapPriority;
//import com.inride.client.domain.models.verifyOTP.UserCurrentStatus;
//import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse;
//import com.inride.client.presentation.activity.CallActivity;
//import com.inride.client.presentation.activity.ChatActivity;
//import com.inride.client.presentation.activity.SessionExpiredActivityNew;
//import com.inride.client.presentation.auth.splash.SplashScreenActivityNew;
//import com.inride.client.presentation.changelocation.ChangeDropLocationActivityNew;
//import com.inride.client.presentation.home.helper.CancelRideHelper;
//
//import com.inride.client.home.movecar.AnimationCarUtils;
//import com.inride.client.presentation.auth.login.ChooseLoginActivityNew;
//import com.inride.client.presentation.home.HomeActivityNew;
//import com.inride.client.presentation.rating.RatingScreenActivityNew;
//
//import com.squareup.picasso.Picasso;
//
//import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEvent;
//import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEventListener;
//
//import de.hdodenhof.circleimageview.CircleImageView;
//import retrofit2.Call;
//import retrofit2.Callback;
//import retrofit2.Response;
//
//public class ArrvingDriverActivityNew extends BaseActivity implements OnMapReadyCallback, IBaseLocationListener {
//
//    Context mContext = this;
//    private GoogleMap mMap;
//    double sourceLatitude = 0.0;
//    double destinationLatitude = 0.0;
//    double sourceLongitude = 0.0;
//    double destinationLongitude = 0.0;
//    int timeDifference = 0;
//    long difference_In_Days = 0;
//    double driverLatitude = 0.0;
//    double driverLongitude = 0.0;
//    double rorLatitude = 0.0;
//    double rorLongitude = 0.0;
//
//    PolylineOptions pathToDropLocationPolylineOptions;
//    Polyline pathToDropLocationPolyline;
//    int screenHeight = 0;
//
//    RelativeLayout llNoRegionFound;
//    TextView messagge;
//    View vvCouponCode;
//    RelativeLayout relativeLayoutInRideCoupon;
//    TextView textViewInRidePromoName, tvTest,textViewInRideState;
//    TextView textViewInRideDriverCarNumber, textViewInRideDriverName;
//    LinearLayout llDriverImage;
//    RelativeLayout buttonCallDriver;
//    RelativeLayout llCancelRide,backgroundTransparent,backgroundTransparent_second;
//
//
//    TextView lblVehiclePlate,lblVehicle_Model,lblVehicleColor,tvPickup2,tvDropLoc,textViewPayAmount;
//    TextView tvRemainingMessage;
//
//    CircleImageView imageViewInRideDriver;
//    String driverNumber = "";
//    String engagementID = "";
//    String shareEncyryptedId = "";
//    String driverID = "";
//    int currentStatus = 0;
//    boolean isRoR = false;
//    private CancelRideHelper cancelRideHelper;
//    Marker driverLocationMarker ;
//    LastEngagementInfo lastEngagementInfo;
//    UserCurrentStatus userCurrentStatus;
//    String  userimage = "";
//    Bitmap carImageIcon;
//    String driverName = "";
//    String driverCarPlate = "";
//    int driverETA = 0;
//    ImageView btnCurrentPolyline;
//    View vvBaseLine4;
//    SupportMapFragment mapFragment;
//    ConstraintLayout slidingLayoutAssigning;
//    ConstraintLayout slidingLayoutSafty;
//    ConstraintLayout slidingLayoutEmegrency;
//    BottomSheetBehavior bottomSheetBehaviorCallEmergency;
//    BottomSheetBehavior bottomSheetBehavior;
//    ImageView cancel_button,cancel_button_emergency;
//    RelativeLayout llPaymentMethod;
//    View vvBaseLine2;
//    TextView tvCallSafety,tvDisableSafety;
//    TextView tvMesageSafety;
//
//    int totalSlidinghgt = 0;
//    int llPaymentLayoutHgt = 0;
//    ProgressBar sos_pdLoadingDisable;
//    TextView txt_call_number;
//    String Time_toReac="0";
//
//    RelativeLayout llDropLocationFinal;
//    RelativeLayout rrUpdateFare;
//    RelativeLayout relDriverFinishAnother;
//    LatLng moveCarInitialSource =  null;
//    LatLng moveCarCurrentSource = null;
//    LatLng moveCarDestination = null;
//    LinearLayout ll_Chat;
//    LinearLayout buttonSafty;
//    ScrollView scView;
//    TextView tvLogs;
//    LottieAnimationView lottiChat;
//
//    boolean fromUpdatefare = false;
//    LinearLayout buttonInrideAudio;
//    boolean islocationUpdate = false;
//    NestedScrollView nestedscroll;
//    LottieAnimationView pdLoadingAnimation,pdLoading;
//    ProgressBar pdLoadingSafety;
//
//    RelativeLayout rr_emergencyAssist;
//    RelativeLayout rr_shareDetailsRide,btnPhoneEmergency;
//
//    TextView txt_rideAddress,car_details_txt;
//    ImageView imgChat;
//
//    RelativeLayout rr_card_one;
//    LinearLayout rr_card_two_looking;
//    ProgressBar progressLine;
//    TextView tvCancelRide;
//    String sessionid = "";
//    int sessionTimer = 40;
//
//    RelativeLayout relCustomerWarningMessage;
//    TextView tvCustomerWarning;
//
//    RelativeLayout relPaidWaitingTime;
//    TextView tvPaidWaitingTime;
//    View vvPaidTimer;
//
//    TextView tvLblFreeTime,tvLblPaidTime;
//
//    RelativeLayout relWaitingTime;
//    TextView tvFreeWaitingTime;
//    View vvFreeTimer;
//
//    CardView cardCompanyInfo;
//    TextView tvTaxiCompany,tvLicenseNo,tvCompanyRating;
//
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        DisplayMetrics displayMetrics = new DisplayMetrics();
//        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
//        setContentView(R.layout.activity_request_final);
//        screenHeight = displayMetrics.heightPixels;
//        cancelRideHelper = new CancelRideHelper(this);
//        LinearLayoutManager mLayoutManager = new LinearLayoutManager(getApplicationContext());
//        mapFragment = (SupportMapFragment) getSupportFragmentManager()
//                .findFragmentById(R.id.googleMap);
//        Log.e("BEEANIIIII","dsdsds");
//
//        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(new OnCompleteListener<String>() {
//            @Override
//            public void onComplete(@NonNull Task<String> task) {
//                if (task.isSuccessful()){
//                    if (task.isComplete()) {
//                        Log.e("DeviceToken===", "onComplete: new Token got: " + task.getResult());
//                        Preferences.save(mContext, Preferences.KEY_DEVICE_TOKEN, task.getResult());
//                    }
//                }
//            }
//        });
//        tvCompanyRating = findViewById(R.id.tvCompanyRating);
//        tvLicenseNo = findViewById(R.id.tvLicenseNo);
//        tvTaxiCompany = findViewById(R.id.tvTaxiCompany);
//        cardCompanyInfo = findViewById(R.id.cardCompanyInfo);
//        txt_rideAddress = findViewById(R.id.txt_rideAddress);
//        car_details_txt = findViewById(R.id.car_details_txt);
//        btnPhoneEmergency = findViewById(R.id.btnPhoneEmergency);
//        imgChat = findViewById(R.id.imgChat);
//        lottiChat = findViewById(R.id.lottiChat);
//        scView = findViewById(R.id.scView);
//        relCustomerWarningMessage = findViewById(R.id.relCustomerWarningMessage);
//        tvCustomerWarning = findViewById(R.id.tvCustomerWarning);
//
//        relPaidWaitingTime = findViewById(R.id.relPaidWaitingTime);
//        tvPaidWaitingTime = findViewById(R.id.tvPaidWaitingTime);
//        vvPaidTimer = findViewById(R.id.vvPaidTimer);
//        tvLblFreeTime = findViewById(R.id.tvLblFreeTime);
//        tvLblPaidTime = findViewById(R.id.tvLblPaidTime);
//
//
//        relWaitingTime = findViewById(R.id.relWaitingTime);
//        tvFreeWaitingTime = findViewById(R.id.tvFreeWaitingTime);
//        vvFreeTimer = findViewById(R.id.vvFreeTimer);
//
//        tvCallSafety = findViewById(R.id.tvCallSafety);
//        tvDisableSafety = findViewById(R.id.tvDisableSafety);
//        tvMesageSafety = findViewById(R.id.tvMesageSafety);
//
//        tvLogs = findViewById(R.id.tvLogs);
//        tvCancelRide = findViewById(R.id.tvCancelRide);
//        rr_shareDetailsRide = findViewById(R.id.rr_shareDetailsRide);
//        rr_card_one = findViewById(R.id.rr_card_one);
//        rr_card_two_looking = findViewById(R.id.rr_card_two_looking);
//        progressLine = findViewById(R.id.progressLine);
//        buttonInrideAudio = findViewById(R.id.buttonInrideAudio);
//        rr_emergencyAssist = findViewById(R.id.rr_emergencyAssist);
//        textViewPayAmount = findViewById(R.id.tv_PayAmount);
//        tvRemainingMessage = findViewById(R.id.tvRemainingMessage);
//        tvDropLoc = findViewById(R.id.tvDropLoc);
//        Typeface typeface = ResourcesCompat.getFont(context, R.font.poppins_regular);
//        tvDropLoc.setTypeface(typeface);
//        tvPickup2 = findViewById(R.id.tvPickup2);
//        lblVehiclePlate = findViewById(R.id.lblVehiclePlate);
//        lblVehicle_Model = findViewById(R.id.lblVehicle_Model);
//        lblVehicleColor = findViewById(R.id.lblVehicleColor);
//        sos_pdLoadingDisable = findViewById(R.id.sos_pdLoadingDisable);
//        pdLoadingSafety = findViewById(R.id.pdLoadingSafety);
//        txt_call_number = findViewById(R.id.txt_call_number);
//        vvBaseLine2 = findViewById(R.id.vvBaseLine2);
//        buttonSafty = findViewById(R.id.buttonSafty);
//        slidingLayoutAssigning = findViewById(R.id.slidingLayoutAssigning);
//        slidingLayoutSafty = findViewById(R.id.slidingLayoutSafty);
//        slidingLayoutEmegrency = findViewById(R.id.slidingLayoutEmegrency);
//        bottomSheetBehaviorCallEmergency = BottomSheetBehavior.from(slidingLayoutEmegrency);
//        bottomSheetBehavior = BottomSheetBehavior.from(slidingLayoutAssigning);
//        btnCurrentPolyline = findViewById(R.id.btnCurrentPolyline);
//        cancel_button = findViewById(R.id.cancel_button_safty);
//        cancel_button_emergency = findViewById(R.id.cancel_button_emergency);
//        vvCouponCode = findViewById(R.id.vvCouponCode);
//        relativeLayoutInRideCoupon = findViewById(R.id.relativeLayoutInRideCoupon);
//        llNoRegionFound = findViewById(R.id.llNoRegionFound);
//        messagge = findViewById(R.id.messagge);
//        textViewInRidePromoName = findViewById(R.id.textViewInRidePromoName);
//        tvTest = findViewById(R.id.tvTest);
//        textViewInRideState = findViewById(R.id.textViewInRideState);
//        textViewInRideDriverCarNumber = findViewById(R.id.textViewInRideDriverCarNumber);
//        textViewInRideDriverName = findViewById(R.id.textViewInRideDriverName);
//        buttonCallDriver = findViewById(R.id.buttonCallDriver);
//        llDriverImage = findViewById(R.id.llDriverImage);
//        llCancelRide = findViewById(R.id.llCancelRide);
//        backgroundTransparent = findViewById(R.id.backgroundTransparent);
//        backgroundTransparent_second = findViewById(R.id.backgroundTransparent_second);
//        // vvBaseLine4 = findViewById(R.id.vvBaseLine4);
//        imageViewInRideDriver = findViewById(R.id.imageViewInRideDriver);
//        llPaymentMethod = findViewById(R.id.llPaymentMethod);
//        llDropLocationFinal = findViewById(R.id.llDropLocationFinal);
//        rrUpdateFare = findViewById(R.id.rrUpdateFare);
//        relDriverFinishAnother = findViewById(R.id.relDriverFinishAnother);
//        nestedscroll = findViewById(R.id.nestedscroll);
//        ll_Chat = findViewById(R.id.ll_Chat);
//        nestedscroll = findViewById(R.id.nestedscroll);
//        pdLoadingAnimation = findViewById(R.id.pdLoadingAnimation);
//        pdLoading = findViewById(R.id.pdLoading);
//
//        if(!Preferences.get(mContext,Preferences.LAST_SESSION_DATA).equals("")){
//            callApiLoginAccessToken(mContext,"");
//        }
//
//        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
//        nestedscroll.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
//            @Override
//            public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
//
//                if (v.getChildAt(0).getBottom()<=(nestedscroll.getHeight()+scrollY)) {
//                    pdLoadingAnimation.setVisibility(View.GONE);
//                }
//
//            }
//        });
//
//
//        rrUpdateFare.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
//                nestedscroll.scrollTo(0,0);
//                openUpdateFareDialog();
//            }
//        });
//
//        btnCurrentPolyline.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if(driverLatitude != 0.0){
//                    LatLng currentLocation = new LatLng(driverLatitude, driverLongitude);
//
//                    new Handler().postDelayed(new Runnable() {
//                        @Override
//                        public void run() {
//                            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 17.0f), 1000, null);
//                        }
//                    },500);
//
//                }else{
//                    LatLng currentLocation = new LatLng(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE)),
//                            Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE)));
//
//                    new Handler().postDelayed(new Runnable() {
//                        @Override
//                        public void run() {
//                            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 17.0f), 1000, null);
//                        }
//                    },500);
//
//                    //mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation,17));
//                }
//            }
//        });
//
//        imgChat.setBackgroundResource(R.drawable.ic_chat_icon);
//
//        buttonCallDriver.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Utils.openCallIntent(ArrvingDriverActivityNew.this,driverNumber);
//            }
//        });
//        btnPhoneEmergency.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Utils.openCallIntent(ArrvingDriverActivityNew.this,driverNumber);
//            }
//        });
//
//        llCancelRide.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if(sessionid.equals("")){
//                    String cancelTime =    Preferences.get(mContext,Preferences.CANCELATION_TIME);
//
//                    if (cancelTime != null && !cancelTime.isEmpty() && !cancelTime.equals("null") && !cancelTime.equals("")&& !cancelTime.equals("0")){
//                        long timeDifference = getCurretDateAndTimeForRide(lastEngagementInfo.getRide_accept_time());
//                        int time = Integer.parseInt(cancelTime);
//                        if (difference_In_Days<=0){
//                            if (timeDifference>time){
//                                dialogCancelRide(true);
//                            }else{
//                                dialogCancelRide(false);
//                            }
//                        }else{
//                            dialogCancelRide(false);
//                        }
//                    }else{
//                        dialogCancelRide(false);
//                    }
//                }else{
//                    // Cancel Request
//                    callCancelRequest("BUTTON_CLICK");
//                }
//                //  RideCancellationActivity
//
//
//            }
//        });
//
//        new Handler().postDelayed(new Runnable() {
//            @Override
//            public void run() {
//
//
//                vvBaseLine2.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
//                    @Override
//                    public void onGlobalLayout() {
//                        int[] locationInScreen = new int[2]; // view's position in scrren
//                        int[] parentLocationInScreen = new int[2]; // parent view's position in screen
//
//                        llPaymentMethod.getLocationOnScreen(locationInScreen);
//                        llPaymentMethod.getViewTreeObserver().removeOnGlobalLayoutListener(this);
//                        llPaymentMethod.getHeight();
//
//
//                        Log.d("HomeBehaviour testest",String.valueOf(llPaymentLayoutHgt));
//
//                    }
//                });
//            }
//        }, 400);
//
//        llDropLocationFinal.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                islocationUpdate = false;
//                // Intent i = new Intentactivi(mContext, EditLocationSearchPickupPlaceActivity.class);
//                Intent i = new Intent(mContext, ChangeDropLocationActivityNew.class);
//                i.putExtra("screen","arrving");
//                i.putExtra("engagement_id", engagementID);
//                startActivityForResult(i, 101);
//                // overridePendingTransition(R.anim.slide_in_bottom, R.anim.slide_out_bottom);
//            }
//        });
//
//        bottomSheetBehaviorCallEmergency.setDraggable(false);
//        bottomSheetBehaviorCallEmergency.setHideable(true);
//        bottomSheetBehaviorCallEmergency.setState(BottomSheetBehavior.STATE_HIDDEN);
//        slidingLayoutSafty.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//
//            }
//        });
//
//        buttonSafty.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                slidingLayoutAssigning.setVisibility(View.GONE);
//                slidingLayoutSafty.setVisibility(View.VISIBLE);
//            }
//        });
//        cancel_button.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                EmergencyAlertDisableAPI();
//                slidingLayoutAssigning.setVisibility(View.VISIBLE);
//                bottomSheetBehavior.setDraggable(true);
//                slidingLayoutSafty.setVisibility(View.GONE);
//                backgroundTransparent_second.setVisibility(View.GONE);
//
//            }
//        });
//
//        rr_emergencyAssist.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Utils.openCallIntent(ArrvingDriverActivityNew.this,"911");
//               /* double lat = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
//                double longt = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
//                Geocoder geocoder;
//                geocoder = new Geocoder(mContext, Locale.getDefault());
//                try {
//                    List<Address> addresses;
//                    addresses = geocoder.getFromLocation(lat, longt, 1); // Here 1 represent max location result to returned, by documents it recommended 1 to 5
//                    String address = addresses.get(0).getAddressLine(0);
//                    txt_rideAddress.setText(address);
//
//                } catch (IOException e) {
//                    throw new RuntimeException(e);
//                }
//
//                car_details_txt.setText(lastEngagementInfo.getDriverCarNo()+"."+lastEngagementInfo.getVehicleName());
//                slidingLayoutEmegrency.setVisibility(View.VISIBLE);
//                bottomSheetBehaviorCallEmergency.setState(BottomSheetBehavior.STATE_EXPANDED);
//                cancel_button_emergency.setVisibility(View.VISIBLE);*/
//
//
//
//            }
//        });
//        slidingLayoutEmegrency.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//
//            }
//        });
//        rr_shareDetailsRide.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                try {
//                    String url =  Preferences.get(mContext,Preferences.SharingUrl);
//                    Intent shareIntent = new Intent(Intent.ACTION_SEND);
//                    shareIntent.setType("text/plain");
//                    shareIntent.putExtra(Intent.EXTRA_SUBJECT, "InRide");
//                    shareIntent.putExtra(Intent.EXTRA_TEXT, url+shareEncyryptedId);
//                    startActivity(Intent.createChooser(shareIntent, "choose one"));
//                } catch(Exception e) {
//                    //e.toString();
//                }
//            }
//        });
//
//        tvCallSafety.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                EmergencyAlertAPI();
//            }
//        });
//
//        tvDisableSafety.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                EmergencyAlertDisableAPI();
//            }
//        });
//
//
//        cancel_button_emergency.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                String KEY_EMERGENCY =  Preferences.get(mContext,Preferences.KEY_EMERGENCY);
//                if (KEY_EMERGENCY.equals("0")) {
//                    bottomSheetBehaviorCallEmergency.setState(BottomSheetBehavior.STATE_HIDDEN);
//                    // slidingLayoutEmegrency.setVisibility(View.GONE);
//                }else{
//                    EmergencyAlertDisableAPI();
//                }
//            }
//        });
//
//        if(getIntent().getBooleanExtra("updateFare",false)){
//            try {
//                JSONObject jObj = new JSONObject(getIntent().getStringExtra("messageJson"));
//                if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 304) {
//                    openUpdateFareDialog(jObj.getString("message"),jObj.getInt("ride_id"),jObj.getString("fare"));
//                }
//            }catch (Exception e){
//                e.printStackTrace();
//            }
//        }else{
//            try {
//                if(getIntent().getStringExtra("messageJson") != null) {
//                    JSONObject jObj = new JSONObject(getIntent().getStringExtra("messageJson"));
//
//                    if(!Preferences.get(mContext,Preferences.LAST_ENGAGEMENT_DATA).equals("")) {
//                        Gson gson = new GsonBuilder().create();
//                        LastEngagementInfo   lastEngagementInfo_forChat = gson.fromJson(Preferences.get(mContext, Preferences.LAST_ENGAGEMENT_DATA), new TypeToken<LastEngagementInfo>() {
//                        }.getType());
//
//                        if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 600) {
//                            lottiChat.setVisibility(View.VISIBLE);
//                            Log.e("NIKHIL223", ": " + jObj.getString("rideId"));
//                            Log.e("NIKHIL224", ": " + jObj.getString("receiverId"));
//                            Log.e("NIKHIL225", ": " + jObj.getString("senderId"));
//
//                            Intent in = new Intent(ArrvingDriverActivityNew.this, ChatActivity.class);
//                            in.putExtra("engagementId", jObj.getString("rideId") + "");
//                            in.putExtra("customerID", jObj.getString("receiverId") + "");
//                            in.putExtra("DriverID", jObj.getString("senderId") + "");
//                            in.putExtra("customerName", jObj.getString("sender_user_name") + "");
//                            in.putExtra("vehicle_detail",lastEngagementInfo_forChat.getVehicleName()+"."+lastEngagementInfo_forChat.getDriverCarNo());
//                            in.putExtra("userImage",lastEngagementInfo_forChat.getUserImage());
//                            startActivity(in);
//                        }
//                    }
//                }
//            }catch (Exception e){
//                e.printStackTrace();
//            }
//        }
//
//
//        slidingLayoutAssigning.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//
//            }
//        });
//
//        ll_Chat.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent in = new Intent(ArrvingDriverActivityNew.this, ChatActivity.class);
//                in.putExtra("engagementId",engagementID+"");
//                in.putExtra("customerID",lastEngagementInfo.getUserId()+"");
//                in.putExtra("DriverID",lastEngagementInfo.getDriverId()+"");
//                in.putExtra("customerName",lastEngagementInfo.getUserName()+"");
//                in.putExtra("vehicle_detail",lastEngagementInfo.getVehicleName()+"."+lastEngagementInfo.getDriverCarNo());
//                in.putExtra("userImage",userimage);
//                startActivity(in);
//            }
//        });
//
//
//        if(bottomSheetBehavior.getState() == BottomSheetBehavior.STATE_EXPANDED){
//            backgroundTransparent.setAlpha(1f);
//        } else if (bottomSheetBehavior.getState() == BottomSheetBehavior.STATE_COLLAPSED) {
//            backgroundTransparent.animate().alpha(0f);
//        }
//
//
//        bottomSheetBehavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
//            @Override
//            public void onStateChanged(@NonNull View bottomSheet, int newState) {
//            }
//
//            @Override
//            public void onSlide(@NonNull View bottomSheet, float slideOffset) {
//
//                if (slideOffset > 0.8) {
//                } else if (slideOffset > 0.7) {
//                    backgroundTransparent.setAlpha(1f);
//
//                } else if (slideOffset > 0.6) {
//                    backgroundTransparent.setAlpha(1f);
//                    // backgroundTransparent.setAlpha(0.7f);
//
//                } else if (slideOffset > 0.5) {
//                    // backgroundTransparent.setAlpha(0.5f);
//
//                } else if (slideOffset > 0.4) {
//                    //  backgroundTransparent.setAlpha(0.3f);
//
//                } else if (slideOffset > 0.2) {
//                    //  backgroundTransparent.setAlpha(0.2f);
//
//                } else if (slideOffset == 0.0) {
//                    backgroundTransparent.animate().alpha(0f);
//
//                }
//            }
//        });
//
//        buttonInrideAudio.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if (ContextCompat.checkSelfPermission(ArrvingDriverActivityNew.this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
//                    ActivityCompat.requestPermissions(ArrvingDriverActivityNew.this, new String[]{Manifest.permission.RECORD_AUDIO}, 2);
//                }else{
//                    Intent i = new Intent(mContext,CallActivity.class);
//                    driverName = lastEngagementInfo.getUserName();
//                    String driverImage = lastEngagementInfo.getUserImage();
//                    i.putExtra("callerName",driverName);
//                    i.putExtra("callerImage",driverImage);
//                    i.putExtra("callerID",driverID);
//                    startActivity(i);
//                }
//            }
//        });
//    }
//    private static String getFormattedDateTime(String scheduleDateTime) {
//        String date = DateOperations.parseDateChange(scheduleDateTime);
//        return  DateOperations.addCalendarFieldValueToDateTime(date, 0, Calendar.HOUR);
//    }
//    private static String getFormattedCurrentDateTime(String scheduleDateTime) {
//        String date = DateOperations.CurrentDateChange(scheduleDateTime);
//        return  DateOperations.addCalendarFieldValueToDateTime(date, 0, Calendar.HOUR);
//    }
//    public long getCurretDateAndTimeForRide(String scheduleDate){
//        SimpleDateFormat currentdate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss a", Locale.getDefault());
//        String cdate = currentdate.format(new Date());
//        String end_date = getFormattedCurrentDateTime(cdate);
//        String start_date =   getFormattedDateTime(scheduleDate);
//
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        try {
//            Date d1 = sdf.parse(start_date);
//            Date d2 = sdf.parse(end_date);
//            long difference_In_Time
//                    = d2.getTime() - d1.getTime();
//            // Calculate time difference in
//            // seconds, minutes, hours, years,
//            // and days
//
//            long difference_In_Minutes = (difference_In_Time / (1000 * 60)) % 60;
//
//            long difference_In_Hours = (difference_In_Time / (1000 * 60 * 60)) % 24;
//
//            long difference_In_Years = (difference_In_Time / (1000l * 60 * 60 * 24 * 365));
//
//            difference_In_Days = (difference_In_Time / (1000 * 60 * 60 * 24)) % 365;
//
//            // Print the date difference in
//            // years, in days, in hours, in
//            // minutes, and in seconds
//            return difference_In_Minutes;
//
//        }
//        catch (ParseException e) {
//            e.printStackTrace();
//        }
//        return 0;
//    }
//
//
//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//        if (requestCode == 101) {
//            if (data!=null){
//                islocationUpdate = true;
//                String sds = data.getStringExtra("loc");
//                destinationLatitude   = Double.parseDouble(data.getStringExtra("drop_lat"));
//                destinationLongitude = Double.parseDouble(data.getStringExtra("drop_long"));
//                tvDropLoc.setText(sds);
//                callApiLoginAccessToken(this,"");
//            }
//        }
//    }
//
//    public  void setPeekHeight(){
//
//        new Handler().postDelayed(() -> {
//            totalSlidinghgt = slidingLayoutAssigning.getMeasuredHeight();
//            if(currentStatus == EngagementStatus.ACCEPTED.getOrdinal()){
//                llPaymentLayoutHgt =  llPaymentMethod.getMeasuredHeight() +  llCancelRide.getMeasuredHeight() + (vvBaseLine2.getMeasuredHeight()*16);
//            }else if(currentStatus == EngagementStatus.ARRIVED.getOrdinal()){
//                llPaymentLayoutHgt =  llPaymentMethod.getMeasuredHeight() +  llCancelRide.getMeasuredHeight() + (vvBaseLine2.getMeasuredHeight()*16);
//            }else{
//                llPaymentLayoutHgt =  llPaymentMethod.getMeasuredHeight() +  llCancelRide.getMeasuredHeight() + (vvBaseLine2.getMeasuredHeight()*14);
//            }
//            Log.d("HomeBehaviour FINAL",String.valueOf(totalSlidinghgt));
//            //  bottomSheetBehavior.setPeekHeight(totalSlidinghgt - llPaymentLayoutHgt);
//
//        },1000);
//    }
//
//    private final float HOME_MARKER_ZINDEX = 2.0f;
//
//    public void generateImageToBitmap(String markerUrl){
//        Log.e("markerCreate","2");
//        if(!TextUtils.isEmpty(markerUrl)){
//            Log.e("markerCreate","3");
//            new Handler().postDelayed(new Runnable() {
//                @Override
//                public void run() {
//                    try {
//                        Glide.with(mContext)
//                                .asBitmap()
//                                .load(markerUrl)
//                                .into(new CustomTarget<Bitmap>(60,114) {
//                                    @Override
//                                    public void onResourceReady(@NonNull Bitmap resource11, @Nullable Transition<? super Bitmap> transition) {
//                                        Log.e("markerCreate","310");
//                                        carImageIcon = resource11;
//                                        Log.e("onResourceReady","fsdfdsfds");
//                                    }
//
//                                    @Override
//                                    public void onLoadCleared(@Nullable Drawable placeholder) {
//                                        Log.e("sdfdsfds","fsdfdsfds");
//                                        Log.e("markerCreate","410");
//                                    }
//
//                                    @Override
//                                    public void onLoadFailed(@Nullable Drawable errorDrawable) {
//                                        Log.e("sdfdsfds","fsdfdsfds");
//                                        Log.e("markerCreate","EEEE");
//                                        super.onLoadFailed(errorDrawable);
//                                    }
//                                });
//
//
//                    } catch (Exception e) {
//                        Log.e("markerCreate","30");
//                        Log.e("markerCreate","6");
//                        Log.v("asfwqeds", e.getMessage());
//                        e.printStackTrace();
//                    }
//                }
//            },100);
//
//        }
//    }
//
//    public Marker getAssignedDriverCarMarkerOptions(String line, LatLng driverInfo) {
//        Log.e("markerCreate",line);
//        MarkerOptions markerOptions1 = new MarkerOptions();
//
//        markerOptions1.position(driverInfo);
//        markerOptions1.anchor(0.5f, 0.5f);
//        markerOptions1.zIndex(HOME_MARKER_ZINDEX);
//        if(carImageIcon != null){
//            Log.e("markerCreateNew","10777");
//            markerOptions1.icon(BitmapDescriptorFactory.fromBitmap(carImageIcon));
//        }else{
//            Bitmap bmp = BitmapFactory.decodeResource(mContext.getResources(),
//                    R.drawable.ic_car_marker);
//            markerOptions1.icon(BitmapDescriptorFactory.fromBitmap(bmp));
//        }
//        return mMap.addMarker(markerOptions1);
//        // return driverInfo.addMarkerToMap(driverInfo.getMarkerUrl(), this, map, markerOptions1);
//    }
//
//
//    public void updateDriverCarMarkerOptions(Bitmap b) {
//
//        Log.e("driverLatitude",driverLatitude+"");
//        if(sourceLatitude != driverLatitude){
//            MarkerOptions markerOptions1 = new MarkerOptions();
//            LatLng driverInfo = new LatLng(driverLatitude,driverLongitude);
//            markerOptions1.position(driverInfo);
//            markerOptions1.anchor(0.5f, 0.5f);
//            markerOptions1.zIndex(HOME_MARKER_ZINDEX);
//            if(b != null){
//                Log.e("markerCreateNew","updateDriverCarMarkerOptions2");
//                markerOptions1.icon(BitmapDescriptorFactory.fromBitmap(b));
//            }else{
//                Bitmap bmp = BitmapFactory.decodeResource(mContext.getResources(),
//                        R.drawable.ic_car_marker);
//                markerOptions1.icon(BitmapDescriptorFactory.fromBitmap(bmp));
//            }
//
//            Log.e("markerCreateSize",markersCustomers.size()+"");
//
//            if(markersCustomers!=null && markersCustomers.size()>0){
//                for (int i=0;i<markersCustomers.size();i++){
//                    if(markersCustomers.get(i).getTag() != null && markersCustomers.get(i).getTag().toString().equals("driverMarker")){
//                        markersCustomers.get(i).remove();
//                        break;
//                    }
//                }
//            }
//
//            addCustomerMarker(mMap.addMarker(markerOptions1),"driverMarker");
//        }
//        // return driverInfo.addMarkerToMap(driverInfo.getMarkerUrl(), this, map, markerOptions1);
//    }
//
//    @Override
//    public void onMapReady(GoogleMap googleMap) {
//        mMap = googleMap;
//        mMap.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style));
//        moveCarInitialSource = new LatLng(sourceLatitude, sourceLongitude);
//        moveCarDestination = new LatLng(destinationLatitude, destinationLongitude);
//        mMap.clear();;
//
//        mMap.setPadding(10, 0, 0,200);
//        mMap.getUiSettings().setRotateGesturesEnabled(false);
//
//        LatLng driverLatLng = new LatLng(lastEngagementInfo.getCurrentLocationLatitude(),lastEngagementInfo.getCurrentLocationLongitude());
//
//        Log.e("markerCreateNew",currentStatus+"");
//
//        if(currentStatus == EngagementStatus.ACCEPTED.getOrdinal()){
//            filterPolylineData("1",driverLatLng,moveCarInitialSource,moveCarDestination,true);
//            //callApiOpenStreetPolyline("1",driverLatLng,moveCarInitialSource,moveCarDestination,true);
//        }else if(currentStatus == EngagementStatus.RIDE_ON_RIDE.getOrdinal()){
//            moveCarInitialSource = new LatLng(driverLatitude, driverLongitude);
//            moveCarDestination = new LatLng(sourceLatitude, sourceLongitude);
//            filterPolylineData("6",driverLatLng,moveCarInitialSource,moveCarDestination,true);
//        }else if(currentStatus == EngagementStatus.ARRIVED.getOrdinal()){
//            clearCustomerMarkers();
//            addCustomerMarker(addCustomerPointAArrived(mMap,moveCarInitialSource),"arrivedSource");
//            driverLocationMarker  = getAssignedDriverCarMarkerOptions("1183",driverLatLng);
//            addCustomerMarker(driverLocationMarker,"driverMarker");
//            //callApiOpenStreetPolyline("2",driverLatLng,moveCarInitialSource,moveCarDestination,true);
//        }
//        else{
//            filterPolylineData("3",driverLatLng,moveCarInitialSource,moveCarDestination,true);
//            //callApiOpenStreetPolyline("3",driverLatLng,moveCarInitialSource,moveCarDestination,true);
//        }
//
//        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(moveCarInitialSource,14));
//
//
//        mMap.setOnCameraIdleListener(new GoogleMap.OnCameraIdleListener() {
//            @Override
//            public void onCameraIdle() {
//                mMap.getUiSettings().setScrollGesturesEnabled(true);
//                mMap.getUiSettings().setScrollGesturesEnabledDuringRotateOrZoom(true);
//
//                int zoomLevel = (int) mMap.getCameraPosition().zoom;
//                Log.e("shubham-zoomLevel",zoomLevel+"");
//
//                if(carImageIcon != null){
//
//                       /*if(zoomLevel  <= 12){
//                            Log.e("zoomLevel 120",zoomLevel+"");
//                              Bitmap b = Bitmap.createScaledBitmap(carImageIcon, 35, 67, false);
//                             updateDriverCarMarkerOptions(b);
//                         }
//                        else if(zoomLevel <= 14){
//                            Log.e("zoomLevel14",zoomLevel+"");
//                             Bitmap b = Bitmap.createScaledBitmap(carImageIcon, 40, 76, false);
//                             updateDriverCarMarkerOptions(b);
//                        }
//                        else if(zoomLevel <= 16){
//                            Log.e("zoomLevel16",zoomLevel+"");
//                             Bitmap b = Bitmap.createScaledBitmap(carImageIcon, 50, 95, false);
//                             updateDriverCarMarkerOptions(b);
//                        }
//                        else if(zoomLevel  <= 21){
//                            Log.e("zoomLevel18",zoomLevel+"");
//                             Bitmap b = Bitmap.createScaledBitmap(carImageIcon, 60, 114, false);
//                             updateDriverCarMarkerOptions(b);
//                        }*/
//                }
//            }
//        });
//
//    }
//
//    private boolean isMyServiceRunning(Class<?> serviceClass) {
//        ActivityManager manager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
//        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
//            if (serviceClass.getName().equals(service.service.getClassName())) {
//                return true;
//            }
//        }
//        return false;
//    }
//
//    @Override
//    protected void onResume() {
//        super.onResume();
//        MyApplication.REF_SMART_APPLICATION.getSocketManager().connectSocket(this);
//        MyApplication.REF_SMART_APPLICATION.getSocketRequestManager().connectSocket(this);
//        changeScreenAsPerRideStatus();
//        callApiLoginAccessToken(mContext,"");
//        if(Preferences.getBool(mContext, Preferences.KEY_IS_SOCKET)){
//
//        }else{
//            // getArrivingETA();
//            //callApiLoginAccessToken(mContext);
//        }
//    }
//
//    @Override
//    protected void onPause() {
//        super.onPause();
//        // MyApplication.REF_SMART_APPLICATION.getSocketManager().disconnectSocket();
//        MyApplication.REF_SMART_APPLICATION.getSocketRequestManager().disconnectSocket();
//    }
//
//    public void changeScreenAsPerRideStatus(){
//        if(!Preferences.get(mContext,Preferences.LAST_ENGAGEMENT_DATA).equals("")){
//            Gson gson = new GsonBuilder().create();
//            lastEngagementInfo  = gson.fromJson(Preferences.get(mContext, Preferences.LAST_ENGAGEMENT_DATA), new TypeToken<LastEngagementInfo>() {
//            }.getType());
//
//            if( lastEngagementInfo.getDriverFleet() != null && lastEngagementInfo.getDriverFleet().getFleet_name() != null){
//                cardCompanyInfo.setVisibility(View.VISIBLE);
//                if(Preferences.get(mContext, Preferences.KEY_LANGUAGE).equalsIgnoreCase("en")){
//                    tvTaxiCompany.setText(lastEngagementInfo.getDriverFleet().getFleet_name());
//                }else{
//                    tvTaxiCompany.setText(lastEngagementInfo.getDriverFleet().getFleet_name_ar());
//                }
//
//                tvLicenseNo.setText(lastEngagementInfo.getDriverFleet().getCommercial_reg_no());
//                tvCompanyRating.setText(lastEngagementInfo.getDriverFleet().getCompany_rating());
//            }else{
//                cardCompanyInfo.setVisibility(View.GONE);
//            }
//
//            if(lastEngagementInfo.getCustomer_ride_warning() != null && !lastEngagementInfo.getCustomer_ride_warning().equals("")){
//                relCustomerWarningMessage.setVisibility(View.VISIBLE);
//                tvCustomerWarning.setText(lastEngagementInfo.getCustomer_ride_warning());
//            }else{
//                relCustomerWarningMessage.setVisibility(View.GONE);
//            }
//
//            if(lastEngagementInfo.getPromotion() != null && !lastEngagementInfo.getPromotion().equals("")){
//                relativeLayoutInRideCoupon.setVisibility(View.VISIBLE);
//                vvCouponCode.setVisibility(View.VISIBLE);
//                textViewInRidePromoName.setText(lastEngagementInfo.getPromotion());
//            }else{
//                relativeLayoutInRideCoupon.setVisibility(View.GONE);
//                if(lastEngagementInfo.getCustomer_ride_warning() != null && !lastEngagementInfo.getCustomer_ride_warning().equals("")){
//                    vvCouponCode.setVisibility(View.VISIBLE);
//                }else{
//                    vvCouponCode.setVisibility(View.INVISIBLE);
//                }
//
//            }
//            if(lastEngagementInfo.getTotal_messages() != null &&lastEngagementInfo.getTotal_messages() != 0){
//                lottiChat.setVisibility(View.VISIBLE);
//            }else{
//                lottiChat.setVisibility(View.GONE);
//            }
//            currentStatus = lastEngagementInfo.getStatus();
//            Log.e("onMessageReceivedStatus",currentStatus+"");
//            if(bottomSheetBehavior != null){
//                if (bottomSheetBehaviorCallEmergency.getState()==BottomSheetBehavior.STATE_EXPANDED){
//                    bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
//                    backgroundTransparent.setAlpha(0f);
//                    nestedscroll.scrollTo(0, 0);
//                }else{
//                    bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
//                    nestedscroll.scrollTo(0, 0);
//                    backgroundTransparent.setAlpha(1f);
//                }
//            }
//
//            if (timerDriver != null) {
//                timerDriver.cancel();
//                timerDriver.purge();
//                timerDriver = null;
//            }
//
//            if (currentStatus == 2) {
//                if(lastEngagementInfo.getSlot_matched() != null && lastEngagementInfo.getSlot_matched() != 0) {
//                    rrUpdateFare.setVisibility(View.GONE);
//                }else{
//                    rrUpdateFare.setVisibility(View.VISIBLE);
//                }
//
//                llCancelRide.setVisibility(View.GONE);
//                relDriverFinishAnother.setVisibility(View.GONE);
//                btnCurrentPolyline.setVisibility(View.VISIBLE);
//            }else{
//                if(currentStatus == 1){
//                    rr_card_one.setVisibility(View.VISIBLE);
//                    rr_card_two_looking.setVisibility(View.GONE);
//                    if(lastEngagementInfo.getSlot_matched() != null && lastEngagementInfo.getSlot_matched() != 0) {
//                        rrUpdateFare.setVisibility(View.GONE);
//                    }else{
//                        rrUpdateFare.setVisibility(View.VISIBLE);
//                    }
//                    // Need comment
//                    buttonInrideAudio.setVisibility(View.GONE);
//                    buttonCallDriver.setVisibility(View.VISIBLE);
//                    llDropLocationFinal.setVisibility(View.VISIBLE);
//                }
//                btnCurrentPolyline.setVisibility(View.VISIBLE);
//                rrUpdateFare.setVisibility(View.GONE);
//                llCancelRide.setVisibility(View.VISIBLE);
//                relDriverFinishAnother.setVisibility(View.GONE);
//                if(currentStatus == 20){
//                    btnCurrentPolyline.setVisibility(View.GONE);
//                    relDriverFinishAnother.setVisibility(View.VISIBLE);
//                    isRoR = true;
//                    if(lastEngagementInfo.getRor_latitude() != null){
//                        rorLatitude = lastEngagementInfo.getRor_latitude();;
//                        rorLongitude = lastEngagementInfo.getRor_longitude();;
//                    }
//                }
//            }
//
//
//            if( lastEngagementInfo.getDriverId() != null){
//                driverID =lastEngagementInfo.getDriverId()+"";
//            }
//
//            if( lastEngagementInfo.getEngagementId() != null){
//                engagementID =lastEngagementInfo.getEngagementId()+"";
//            }
//            shareEncyryptedId = lastEngagementInfo.getEncrypted()+"";
//            driverNumber = lastEngagementInfo.getPhoneNo();
//            driverName = lastEngagementInfo.getUserName();
//
//            if(lastEngagementInfo.getEta() != null){
//                driverETA = (int) Math.ceil((double) lastEngagementInfo.getEta());
//                Time_toReac = String.valueOf(driverETA);
//            }
//
//            if (currentStatus == 1) {
//                String arrivingETA = getString(R.string.arriving_in_time) +" "+ driverETA+" " + getString(R.string.min);
//                textViewInRideState.setText(arrivingETA);
//            }else if (currentStatus == 20) {
//                String arrivingETA = getString(R.string.arriving_in_time) +" "+ driverETA+" " + getString(R.string.min);
//                textViewInRideState.setText(arrivingETA);
//            } else if (currentStatus == 2) {
//                String reachingETA = getString(R.string.reaching_in_time) +" "+ driverETA  +" "+ getString(R.string.min);
//                textViewInRideState.setText(reachingETA);
//            }
//
//
//            driverCarPlate = lastEngagementInfo.getDriverCarNo();
//
//            textViewInRideDriverCarNumber.setText(lastEngagementInfo.getDriverCarNo());
//            //   textViewFinalDropLocationClick.setText(lastEngagementInfo.getDropLocationAddress());
//            textViewInRideDriverName.setText(lastEngagementInfo.getUserName());
//
//            if(lastEngagementInfo.getUserImage() != null && !lastEngagementInfo.getUserImage().equals("")){
//                userimage = lastEngagementInfo.getUserImage();
//                Picasso.get()
//                        .load(lastEngagementInfo.getUserImage())
//                        .error(R.drawable.ic_profile)
//                        .placeholder(R.drawable.ic_profile)
//                        .into(imageViewInRideDriver);
//            }
//
//            sourceLatitude =  lastEngagementInfo.getPickupLatitude();
//            sourceLongitude = lastEngagementInfo.getPickupLongitude();
//
//            driverLatitude = lastEngagementInfo.getCurrentLocationLatitude();;
//            driverLongitude = lastEngagementInfo.getCurrentLocationLongitude();;
//
//
//            if (lastEngagementInfo.getVehicle_brand()!= null && !lastEngagementInfo.getVehicle_brand().equals("null") && !lastEngagementInfo.getVehicle_brand().equals("")){
//                lblVehiclePlate.setText(lastEngagementInfo.getVehicle_brand() );
//            }
//            if (lastEngagementInfo.getVehicle_model()!= null && !lastEngagementInfo.getVehicle_model().equals("null") && !lastEngagementInfo.getVehicle_model().equals("")){
//                lblVehicle_Model.setText(", "+lastEngagementInfo.getVehicle_model());
//            }
//            if (lastEngagementInfo.getVehicle_color()!= null && !lastEngagementInfo.getVehicle_color().equals("null") && !lastEngagementInfo.getVehicle_color().equals("")){
//                lblVehicleColor.setText(lastEngagementInfo.getVehicle_color());
//            }
//
//            tvPickup2.setText(lastEngagementInfo.getPickupLocationAddress());
//
//            if (!islocationUpdate){
//                tvDropLoc.setText(lastEngagementInfo.getDropLocationAddress());
//                destinationLatitude = lastEngagementInfo.getOpDropLatitude();
//                destinationLongitude = lastEngagementInfo.getOpDropLongitude();
//            }
//
//            if (!fromUpdatefare){
//                textViewPayAmount.setText(lastEngagementInfo.getCurrency()+""+lastEngagementInfo.getFinal_settled_fare());
//                tvRemainingMessage.setText(lastEngagementInfo.getPayment_description());
//            }
//
//            generateImageToBitmap(lastEngagementInfo.getMarkerIcon());
//
//            new Handler().postDelayed(new Runnable() {
//                @Override
//                public void run() {
//                    mapFragment.getMapAsync(ArrvingDriverActivityNew.this);
//                }
//            },900);
//
//
//            String KEY_EMERGENCY =  Preferences.get(mContext,Preferences.KEY_EMERGENCY);
//            if (KEY_EMERGENCY.equals("1")){
//
//            }
//
//            if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.getStatus()) {
//                llCancelRide.setVisibility(View.VISIBLE);
//                //  vvBaseLine4.setVisibility(View.VISIBLE);
//                // COMMENTED
//                if(Preferences.getBool(mContext, Preferences.KEY_IS_SOCKET)){
//                    // Perform action if required
//                }else{
//                    startShowingETA();
//                }
//
//                /*Intent i = new Intent(mContext, ForegroundLocationService.class);
//                i.putExtra("type","Arriving");
//                i.putExtra("driverName",driverName);
//                i.putExtra("driverETA",driverETA);
//                try{
//                    if(isMyServiceRunning(ForegroundLocationService.class)) {
//                        Log.e("SERVICESTART","ALREADY RUNNING");
//                    }else{
//                        context.startService(i);
//                    }
//                }catch (Exception e){
//                    e.printStackTrace();
//                }*/
//
//            }else if (EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.getStatus()) {
//                llCancelRide.setVisibility(View.VISIBLE);
//                //  vvBaseLine4.setVisibility(View.VISIBLE);
//                // COMMENTED
//                if(Preferences.getBool(mContext, Preferences.KEY_IS_SOCKET)){
//                    // Perform action if required
//                }else{
//                    startShowingETA();
//                }
//
//                /*Intent i = new Intent(mContext, ForegroundLocationService.class);
//                i.putExtra("type","Arriving");
//                i.putExtra("driverName",driverName);
//                i.putExtra("driverETA",driverETA);
//                try{
//                    if(isMyServiceRunning(ForegroundLocationService.class)) {
//                        Log.e("SERVICESTART","ALREADY RUNNING");
//                    }else{
//                        context.startService(i);
//                    }
//                }catch (Exception e){
//                    e.printStackTrace();
//                }*/
//            }
//            else if (EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.getStatus()) {
//                // COMMENTED
//                if(Preferences.getBool(mContext, Preferences.KEY_IS_SOCKET)){
//                    // Perform action if required
//                }else{
//                    startShowingETA();
//                }
//                llCancelRide.setVisibility(View.VISIBLE);
//                //   vvBaseLine4.setVisibility(View.VISIBLE);
//                textViewInRideState.setText(getResources().getString(R.string.arrived_at_pickup));
//
//                LocationModel locationModel = new LocationModel(mContext);
//                if(locationModel.getLatLngArray().size()>0){
//                    String encodeddValue = PolyUtil.encode(locationModel.getLatLngArray());
//                    Log.e("encodeddValue",encodeddValue);
//                    callApiPolyLineUpdate(encodeddValue);
//                }
//
//                Preferences.save(mContext, Preferences.RIDE_ARRIVED_TIME, lastEngagementInfo.getArrived_at());
//                String formatteDate = Utils.parseDateToyyyMMdd(lastEngagementInfo.getArrived_at());
//
//                int mTimeSec = lastEngagementInfo.getFareDetails().getDriverWaitTimeAfterArrival();
//
//                SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//                Date d = null;
//                try {
//                    d = df.parse(formatteDate);
//                } catch (ParseException e) {
//                    e.printStackTrace();
//                }
//
//                Calendar cal = Calendar.getInstance();
//                cal.setTime(d);
//                cal.add(Calendar.MINUTE, mTimeSec);
//                String timeAfter5Min = df.format(cal.getTime());
//
//                Preferences.save(mContext, Preferences.RIDE_ARRIVED_5_MINTIME, timeAfter5Min);
//                Log.e("getTimeDifferencetime1", timeAfter5Min);
//
//                relCustomerWarningMessage.setVisibility(View.GONE);
//                vvCouponCode.setVisibility(View.GONE);
//                checkCancelRequestTimer(lastEngagementInfo);
//                initiateCancelTimer(lastEngagementInfo);
//            }
//            else if (EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.getStatus()) {
//
//                Preferences.save(mContext, Preferences.RIDE_START_TIME, lastEngagementInfo.getRideStartTime());
//
//
//                if(lastEngagementInfo.getCustomer_ride_warning() != null && !lastEngagementInfo.getCustomer_ride_warning().equals("")){
//                    relCustomerWarningMessage.setVisibility(View.VISIBLE);
//                    vvCouponCode.setVisibility(View.VISIBLE);
//                    tvCustomerWarning.setText(lastEngagementInfo.getCustomer_ride_warning());
//                }else{
//                    relCustomerWarningMessage.setVisibility(View.GONE);
//                    vvCouponCode.setVisibility(View.GONE);
//                }
//
//
//
//                relWaitingTime.setVisibility(View.GONE);
//                relPaidWaitingTime.setVisibility(View.GONE);
//                vvPaidTimer.setVisibility(View.GONE);
//                vvFreeTimer.setVisibility(View.GONE);
//
//                clearCancelHandler();
//
//                // COMMENTED
//                if(Preferences.getBool(mContext, Preferences.KEY_IS_SOCKET)){
//                    // Perform action if required
//                }else{
//                    startShowingETA();
//                }
//
//                if(lastEngagementInfo.getSlot_matched() != null && lastEngagementInfo.getSlot_matched() != 0){
//
//                    String formatteDate = Utils.parseDateToyyyMMdd(lastEngagementInfo.getRideStartTime());
//                    SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//                    Date d = null;
//                    try {
//                        d = df.parse(formatteDate);
//                    } catch (ParseException e) {
//                        e.printStackTrace();
//                    }
//
//                    int mTimeSec = (int) (lastEngagementInfo.getSlot_hour() * 60);
//
//                    Calendar cal = Calendar.getInstance();
//                    cal.setTime(d);
//                    cal.add(Calendar.MINUTE, mTimeSec);
//                    String timeAfter5Min = df.format(cal.getTime());
//
//                    Preferences.save(mContext, Preferences.RIDE_HOURLY_AFTER_COMPLETED, timeAfter5Min);
//
//                    initiateHourlyTimer();
//                }
//
//
//            } else if (EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.getStatus()) {
//                clearCancelHandler();
//                llCancelRide.setVisibility(View.VISIBLE);
//            }
//            else{
//                llCancelRide.setVisibility(View.GONE);
//                //  vvBaseLine4.setVisibility(View.GONE);
//                // COMMENTED
//                if(Preferences.getBool(mContext, Preferences.KEY_IS_SOCKET)){
//                    // Perform action if required
//                }else{
//                    startShowingETA();
//                }
//            }
//        }
//    }
//
//    Handler handlerCancelRefresh;
//    Runnable runnableCancelRefresh;
//
//    public void initiateCancelTimer(LastEngagementInfo lastEngagementInfo) {
//        handlerCancelRefresh = new Handler();
//        runnableCancelRefresh = new Runnable() {
//            @Override
//            public void run() {
//                if (handlerCancelRefresh != null) {
//                    handlerCancelRefresh.postDelayed(runnableCancelRefresh, 1000);
//                    checkCancelRequestTimer(lastEngagementInfo);
//                }
//            }
//        };
//
//        handlerCancelRefresh.postDelayed(runnableCancelRefresh, 1000);
//    }
//
//
//    long elapsedTime = 0;
//    public void checkCancelRequestTimer(LastEngagementInfo lastEngagementInfo) {
//        tvLblPaidTime.setText(mContext.getString(R.string.paid_time));
//        tvLblFreeTime.setText(mContext.getString(R.string.free_time));
//        String currentDateandTime = Utils.getCurrentTime();
//
//        String time1 = Utils.parseDateToyyyMMdd(Preferences.get(mContext, Preferences.RIDE_ARRIVED_TIME));
//        String time2 = currentDateandTime;
//        int mTimeSec = lastEngagementInfo.getFareDetails().getDriverWaitTimeAfterArrival();
//
//        long minute3ToMill = mTimeSec * 60 * 1000;
//        long totalTimeInMills = Utils.getTimeDifferenceInMillis(time1, time2);
//        long finalRemainingTime = totalTimeInMills - minute3ToMill;
//        Log.e("TimingCalculation=1=", time2 + "");
//        Log.e("TimingCalculation=2==", time1 + "");
//        Log.e("TimingCalculation=3==", finalRemainingTime + "");
//
//
//        if (finalRemainingTime > 0) {
//            // For displaying paid time
//            elapsedTime = finalRemainingTime;
//            runOnUiThread(new Runnable() {
//                @Override
//                public void run() {
//
//                    elapsedTime += 1000; // Increase by 1 second
//                    long seconds = elapsedTime / 1000;
//                    long minutes = seconds / 60;
//                    seconds = seconds % 60;
//                    tvPaidWaitingTime.setText(String.format("%02d:%02d", minutes, seconds));
//
//                    relWaitingTime.setVisibility(View.GONE);
//                    vvFreeTimer.setVisibility(View.GONE);
//                    vvPaidTimer.setVisibility(View.VISIBLE);
//                    relPaidWaitingTime.setVisibility(View.VISIBLE);
//                }
//            });
//        } else {
//            // For displaying free time
//            relWaitingTime.setVisibility(View.VISIBLE);
//            vvFreeTimer.setVisibility(View.VISIBLE);
//            vvPaidTimer.setVisibility(View.GONE);
//            relPaidWaitingTime.setVisibility(View.GONE);
//
//            long millisUntilFinished = DateOperations.getTimeDifference(Preferences.get(mContext, Preferences.RIDE_ARRIVED_5_MINTIME), currentDateandTime);
//            //long timeDiffInSec = timeDiff / 1000;
//
//            String text = String.format(Locale.getDefault(), "%02d:%02d",
//                    TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished) % 60,
//                    TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) % 60);
//
//            tvFreeWaitingTime.setText(text);
//            if (text.equals("00.00")) {
//                relPaidWaitingTime.setVisibility(View.VISIBLE);
//                relWaitingTime.setVisibility(View.GONE);
//                vvFreeTimer.setVisibility(View.GONE);
//                vvPaidTimer.setVisibility(View.VISIBLE);
//            }
//        }
//    }
//
//
//    public void clearCancelHandler() {
//        if (handlerCancelRefresh != null && runnableCancelRefresh != null) {
//            Preferences.save(mContext, Preferences.RIDE_ARRIVED_5_MINTIME, "");
//            Preferences.save(mContext, Preferences.RIDE_ARRIVED_TIME, "");
//            handlerCancelRefresh.removeCallbacks(runnableCancelRefresh);
//            handlerCancelRefresh = null;
//        }
//    }
//
//
//    Handler handlerHourly;
//    Runnable runnableHourly;
//
//    public void initiateHourlyTimer() {
//        handlerHourly = new Handler();
//        runnableHourly = new Runnable() {
//            @Override
//            public void run() {
//                if (handlerHourly != null) {
//                    handlerHourly.postDelayed(runnableHourly, 1000);
//                    checkHourlyTimer();
//                }
//            }
//        };
//
//        handlerHourly.postDelayed(runnableHourly, 1000);
//    }
//
//
//    long elapsedTimeHourly = 0;
//    public void checkHourlyTimer() {
//        tvLblPaidTime.setText(mContext.getString(R.string.extra_time));
//        tvLblFreeTime.setText(mContext.getString(R.string.reserverd_time));
//
//        String currentDateandTime = Utils.getCurrentTime();
//
//        String time1 = Utils.parseDateToyyyMMdd(Preferences.get(mContext, Preferences.RIDE_START_TIME));
//        String time2 = currentDateandTime;
//        int mTimeSec = (int) (lastEngagementInfo.getSlot_hour() * 60);
//
//        long minute3ToMill = mTimeSec * 60 * 1000;
//        long totalTimeInMills = Utils.getTimeDifferenceInMillis(time1, time2);
//        long finalRemainingTime = totalTimeInMills - minute3ToMill;
//        Log.e("TimingCalculation=1=", time2 + "");
//        Log.e("TimingCalculation=2==", time1 + "");
//        Log.e("TimingCalculation=3==", finalRemainingTime + "");
//
//
//        if (finalRemainingTime > 0) {
//            // For displaying paid time
//            elapsedTimeHourly = finalRemainingTime;
//            runOnUiThread(new Runnable() {
//                @Override
//                public void run() {
//
//                    elapsedTimeHourly += 1000; // Increase by 1 second
//                    long seconds = elapsedTimeHourly / 1000;
//                    long minutes = seconds / 60;
//                    seconds = seconds % 60;
//                    tvPaidWaitingTime.setText(String.format("%02d:%02d", minutes, seconds));
//
//                    relWaitingTime.setVisibility(View.GONE);
//                    vvFreeTimer.setVisibility(View.GONE);
//                    vvPaidTimer.setVisibility(View.VISIBLE);
//                    relPaidWaitingTime.setVisibility(View.VISIBLE);
//                }
//            });
//        } else {
//            // For displaying free time
//            relWaitingTime.setVisibility(View.VISIBLE);
//            vvFreeTimer.setVisibility(View.VISIBLE);
//            vvPaidTimer.setVisibility(View.GONE);
//            relPaidWaitingTime.setVisibility(View.GONE);
//
//            long millisUntilFinished = DateOperations.getTimeDifference(Preferences.get(mContext, Preferences.RIDE_HOURLY_AFTER_COMPLETED), currentDateandTime);
//            //long timeDiffInSec = timeDiff / 1000;
//
//            String text = String.format(Locale.getDefault(), "%02d:%02d",
//                    TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished) % 60,
//                    TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) % 60);
//
//            tvFreeWaitingTime.setText(text);
//            if (text.equals("00.00")) {
//                relPaidWaitingTime.setVisibility(View.VISIBLE);
//                relWaitingTime.setVisibility(View.GONE);
//                vvFreeTimer.setVisibility(View.GONE);
//                vvPaidTimer.setVisibility(View.VISIBLE);
//            }
//        }
//    }
//
//
//    private void dialogCancelRide(boolean hasCharge) {
//        cancelETATime();
//        String chargeMessage;
//        if (hasCharge) {
//            String cancelAmount = Preferences.get(mContext, Preferences.CANCELATION_AMOUNT);
//            String cancelTime = Preferences.get(mContext, Preferences.CANCELATION_TIME);
//            chargeMessage = "Cancellation charge of " + cancelAmount + " SAR will be applied, if you cancel after " + cancelTime + " minutes.";
//        } else {
//            chargeMessage = getString(R.string.you_might_have_to_wait_longer_if_you_cancel);
//        }
//        cancelRideHelper.show(isRoR, chargeMessage);
//    }
//
//
//
//    public  void logoutUser() {
//        try {
//            Preferences.clearPreference(mContext);
//
//            runOnUiThread(new Runnable() {
//
//                @Override
//                public void run() {
//
//                    Intent intent = new Intent(mContext, SessionExpiredActivityNew.class);
//                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
//                    mContext.startActivity(intent);
//                    finish();
//                    overridePendingTransition(
//                            R.anim.left_in,
//                            R.anim.left_out);
//
//                   /* AlertDialog.Builder builder = new AlertDialog.Builder(mContext,AlertDialog.THEME_DEVICE_DEFAULT_LIGHT);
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
//    public  static Timer timerForUpdateETA;
//    public  static  TimerTask timeTaskForUpdateEta;
//    int numberOfAttempts = 0;
//    LatLng pastLatLong;
//    LatLng currentLatLong;
//
//    public void startShowingETA() {
//        try {
//            Thread.sleep(700);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//        cancelETATime();
//        try {
//            timerForUpdateETA = new Timer();
//            timeTaskForUpdateEta = new TimerTask() {
//
//                @Override
//                public void run() {
//                    try {
//                        if (engagementID.equals("") ) {
//                            cancelETATime();
//                        }else if (!sessionid.equals("")) {
//                            cancelETATime();
//                        } else {
//                            runOnUiThread(new Runnable() {
//                                @Override
//                                public void run() {
//                                    tvTest.setText("Calling Api.."+numberOfAttempts);
//                                }
//                            });
//
//                            RequestETAModel mRequestETAModel = new RequestETAModel();
//                            mRequestETAModel.setEngagementId(engagementID);
//                            if(Preferences.getBool(mContext, Preferences.KEY_IS_SOCKET)){
//                                // Perform action if required
//                            }else{
//                                setCurrentLocation();
//                                getArrivingETA();
//                            }
//
//                        }
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
//                }
//            };
//            timerForUpdateETA.scheduleAtFixedRate(timeTaskForUpdateEta, 10000, 10000);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//
//    public void setCurrentLocation(){
//        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
//            return;
//        }
//        fusedLocationClient.getLastLocation().addOnSuccessListener(ArrvingDriverActivityNew.this, location -> {
//            if (location != null) {
//                Preferences.save(this, Preferences.KEY_LATITUDE, String.valueOf(location.getLatitude()));
//                Preferences.save(this, Preferences.KEY_LONGITUDE, String.valueOf(location.getLongitude()));
//            } else {
//                locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
//                if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
//                    Criteria criteria = new Criteria();
//                    criteria.setAccuracy(Criteria.ACCURACY_COARSE);
//                    if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
//
//                    }
//                    locationManager.requestSingleUpdate(criteria, this, null);
//                } else if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
//                    Criteria criteria = new Criteria();
//                    criteria.setAccuracy(Criteria.ACCURACY_COARSE);
//                    locationManager.requestSingleUpdate(criteria, this, null);
//                }
//            }
//        });
//    }
//
//    private void animateCamera(LatLng latLng) {
//        CameraPosition cameraPosition = new CameraPosition.Builder().target(latLng).zoom(15f).build();
//        Log.e("MapZoom-animate6","20");
//        mMap.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition));
//    }
//
//    public static void cancelETATime() {
//
//        Log.e("cancelETATime","cancelETATime");
//        try {
//            if (timeTaskForUpdateEta != null) {
//                timeTaskForUpdateEta.cancel();
//                timeTaskForUpdateEta = null;
//            }
//
//            if (timerForUpdateETA != null) {
//                timerForUpdateETA.cancel();
//                timerForUpdateETA.purge();
//                timerForUpdateETA = null;
//            }
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    public void EmergencyAlertAPI() {
//        if(MyApplication.getInstance().isOnline()){
//            try {
//
//                pdLoadingSafety.setVisibility(View.VISIBLE);
//                tvCallSafety.setVisibility(View.GONE);
//
//                HashMap<String, String> params = new HashMap<String, String>();
//                params.put(Constants.KEY_ACCESS_TOKEN, Preferences.get(mContext,Preferences.ACCESS_TOKEN));
//                params.put(Constants.KEY_ENGAGEMENT_ID, engagementID+"");
//                params.put("product_type", "1");
//                params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE) + "");
//                params.put("longitude", "" + Preferences.get(mContext,Preferences.KEY_LONGITUDE));
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                HomeUtil.addDefaultParams(params);
//
//                Log.i("EmergencyAlert", "" + new JSONObject(params));
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//                Call<JsonObject> resultCall = apiInterface.emergencyAlert(params);
//
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        pdLoadingSafety.setVisibility(View.GONE);
//                        tvCallSafety.setVisibility(View.VISIBLE);
//                        try{
//                            JSONObject jObj = new JSONObject(response.body().toString());
//
//                            Gson gson = new Gson();
//                            String successResponse = gson.toJson(response.body());
//                            Log.i("EmergencyAlertResponse", "" + successResponse);
//                            if (jObj.has("flag")) {
//                                int flag = jObj.getInt("flag");
//                                String msg = jObj.getString("message");
//                                if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == flag) {
//                                    tvMesageSafety.setVisibility(View.VISIBLE);
//                                    tvMesageSafety.setText(mContext.getString(R.string.operation_team_call));
//                                    Preferences.save(mContext,Preferences.KEY_EMERGENCY,"1");
//                                    new Handler().postDelayed(new Runnable() {
//                                        @Override
//                                        public void run() {
//                                            tvMesageSafety.setText(mContext.getString(R.string.everything_is_ok_i_don_t_need_help));
//                                            tvCallSafety.setVisibility(View.GONE);
//                                            tvDisableSafety.setVisibility(View.VISIBLE);
//
//                                            slidingLayoutAssigning.setVisibility(View.VISIBLE);
//                                            bottomSheetBehavior.setDraggable(true);
//                                            slidingLayoutSafty.setVisibility(View.GONE);
//                                            backgroundTransparent_second.setVisibility(View.GONE);
//
//                                        }
//                                    },2000);
//                                }
//                                else if(flag==ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                        flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
//
//                                    Utils.logoutUser(mContext, ArrvingDriverActivityNew.this);
//                                }
//                            }
//                        }catch (Exception e){
//                            e.printStackTrace();
//                        }
//                    }
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        pdLoadingSafety.setVisibility(View.GONE);
//                        tvCallSafety.setVisibility(View.VISIBLE);
//                        t.printStackTrace();
//                        Toast.makeText(mContext,  mContext.getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
//                    }
//                });
//            } catch (Exception e) {
//                pdLoadingSafety.setVisibility(View.GONE);
//                tvCallSafety.setVisibility(View.VISIBLE);
//                e.printStackTrace();
//            }
//        }else{
//        }
//
//    }
//    public void EmergencyAlertDisableAPI() {
//        if(MyApplication.getInstance().isOnline()){
//            try {
//
//                pdLoadingSafety.setVisibility(View.VISIBLE);
//                tvDisableSafety.setVisibility(View.GONE);
//
//                HashMap<String, String> params = new HashMap<String, String>();
//                params.put(Constants.KEY_ACCESS_TOKEN, Preferences.get(mContext,Preferences.ACCESS_TOKEN));
//                params.put(Constants.KEY_ENGAGEMENT_ID, engagementID+"");
//                params.put("product_type", "1");
//                params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE) + "");
//                params.put("longitude", "" + Preferences.get(mContext,Preferences.KEY_LONGITUDE));
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                HomeUtil.addDefaultParams(params);
//                Log.i("EmergencyAlert", "" + new JSONObject(params));
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//                Call<JsonObject> resultCall = apiInterface.emergencyAlertDisable(params);
//
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        pdLoadingSafety.setVisibility(View.GONE);
//                        tvDisableSafety.setVisibility(View.VISIBLE);
//                        try{
//                            JSONObject jObj = new JSONObject(response.body().toString());
//
//                            Gson gson = new Gson();
//                            String successResponse = gson.toJson(response.body());
//                            Log.i("EmergencyAlertResponse", "" + successResponse);
//                            if (jObj.has("flag")) {
//                                int flag = jObj.getInt("flag");
//                                String msg = jObj.getString("message");
//                                if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == flag) {
//                                    Preferences.save(mContext,Preferences.KEY_EMERGENCY,"0");
//                                    slidingLayoutAssigning.setVisibility(View.VISIBLE);
//                                    bottomSheetBehavior.setDraggable(true);
//                                    slidingLayoutSafty.setVisibility(View.GONE);
//                                    backgroundTransparent_second.setVisibility(View.GONE);
//
//                                    tvMesageSafety.setText("");
//                                    tvCallSafety.setVisibility(View.VISIBLE);
//                                    tvDisableSafety.setVisibility(View.GONE);
//
//
//                                }
//                                else if(flag==ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                        flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
//                                    Utils.logoutUser(mContext, ArrvingDriverActivityNew.this);
//                                }
//                                else{
//                                    pdLoading.setVisibility(View.GONE);
//                                    cancel_button_emergency.setVisibility(View.VISIBLE);
//                                }
//                            }
//                        }catch (Exception e){
//                            e.printStackTrace();
//
//                            pdLoading.setVisibility(View.GONE);
//                            cancel_button_emergency.setVisibility(View.VISIBLE);
//
//                        }
//                    }
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        t.printStackTrace();
//                        pdLoadingSafety.setVisibility(View.GONE);
//                        tvDisableSafety.setVisibility(View.VISIBLE);
//                        pdLoading.setVisibility(View.GONE);
//                        cancel_button_emergency.setVisibility(View.VISIBLE);
//
//                        Toast.makeText(mContext,  mContext.getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
//                    }
//                });
//            } catch (Exception e) {
//                pdLoadingSafety.setVisibility(View.GONE);
//                tvDisableSafety.setVisibility(View.VISIBLE);
//                e.printStackTrace();
//
//            }
//        }else{
//
//        }
//
//    }
//
//
//    public void getArrivingETA(){
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                RequestETAModel mRequestETAModel = new RequestETAModel();
//                mRequestETAModel.setEngagementId(engagementID);
//                mRequestETAModel.setLocale(Preferences.get(mContext, Preferences.KEY_LANGUAGE));
//                mRequestETAModel.setLatitude(Preferences.get(mContext, Preferences.KEY_LATITUDE));
//                mRequestETAModel.setLongitude(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
//
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                Call<JsonObject> resultCall = apiInterface.getDriverETA(mRequestETAModel);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try{
//                            JSONObject jObj = new JSONObject(response.body().toString());
//
//                            final int flag = jObj.getInt("flag");
//                            if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == flag) {
//                                try {
//                                    JSONObject mDataObj = jObj.getJSONObject("data");
//                                    int total = (int) Math.ceil(mDataObj.getDouble("ride_time"));
//                                    Time_toReac = String.valueOf(total);
//                                    if (currentStatus == 1) {
//                                        String arrivingETA = getString(R.string.arriving_in_time) +" "+ total+" " + getString(R.string.min);
//                                        textViewInRideState.setText(arrivingETA);
//                                    }else if (currentStatus == 20) {
//                                        String arrivingETA = getString(R.string.arriving_in_time) +" "+ total+" " + getString(R.string.min);
//                                        textViewInRideState.setText(arrivingETA);
//                                    } else if (currentStatus == 2) {
//                                        String reachingETA = getString(R.string.reaching_in_time) +" "+ total  +" "+ getString(R.string.min);
//                                        textViewInRideState.setText(reachingETA);
//                                    }
//                                    double lat = mDataObj.getDouble("start_latitude");
//                                    double lngg = mDataObj.getDouble("start_longitude");
//
//                                    driverLatitude = lat;
//                                    driverLongitude = lngg;
//
//                                    // Accepter
//                                    Log.e("CHECKStatus--",mDataObj.getInt("status")+"--"+currentStatus );
//                                    if(mDataObj.getInt("status") != currentStatus){
//                                        callApiLoginAccessToken(mContext,"");
//                                    }
//                                    //tvTest.setText(mDataObj.toString());
//
//                                    LatLng updateLatLng = new LatLng(lat, lngg);
//
//                                    if (currentLatLong != null && pastLatLong != null) {
//                                        pastLatLong = currentLatLong;
//                                        currentLatLong = updateLatLng;
//                                    } else {
//                                        pastLatLong = updateLatLng;
//                                        currentLatLong = updateLatLng;
//                                    }
//
//                                    if(currentLatLong.latitude == pastLatLong.latitude){
//                                        numberOfAttempts = numberOfAttempts + 1;
//                                    }else{
//                                        numberOfAttempts = 0;
//                                    }
//                                    if(numberOfAttempts == 6){
//
//                                        numberOfAttempts = 0;
//                                    }
//
//                                    runOnUiThread(new Runnable() {
//                                        @Override
//                                        public void run() {
//                                            //animateCamera(pastLatLong);
//                                            if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) {
//                                                AnimationCarUtils.updateBusLocation(pastLatLong, currentLatLong, driverLocationMarker);
//                                            } else if (currentStatus == EngagementStatus.STARTED.getOrdinal()) {
//                                                AnimationCarUtils.updateBusLocation(pastLatLong, currentLatLong, driverLocationMarker);
//                                            }else if (currentStatus == EngagementStatus.RIDE_ON_RIDE.getOrdinal()) {
//                                                AnimationCarUtils.updateBusLocation(pastLatLong, currentLatLong, driverLocationMarker);
//                                            }else if (currentStatus == EngagementStatus.ARRIVED.getOrdinal()) {
//                                                AnimationCarUtils.updateBusLocation(pastLatLong, currentLatLong, driverLocationMarker);
//                                            }else  if (currentStatus == 3) {
//                                                AnimationCarUtils.updateBusLocation(pastLatLong, currentLatLong, driverLocationMarker);
//                                            }
//                                            new Handler().postDelayed(new Runnable() {
//                                                @Override
//                                                public void run() {
//                                                    moveCarCurrentSource = updateLatLng;
//
//                                                    if(currentStatus == EngagementStatus.ACCEPTED.getOrdinal()){
//                                                        AnimatefilterPolylineData("4",pastLatLong, currentLatLong,moveCarCurrentSource,moveCarInitialSource,moveCarDestination,true);
//                                                        //callOpenStreetAnimatePolyline("4",pastLatLong, currentLatLong,moveCarCurrentSource,moveCarInitialSource,moveCarDestination,true);
//                                                    }else if(currentStatus == EngagementStatus.RIDE_ON_RIDE.getOrdinal()){
//                                                        AnimatefilterPolylineData("4",pastLatLong, currentLatLong,moveCarCurrentSource,moveCarInitialSource,moveCarDestination,true);
//                                                    }else if(currentStatus == EngagementStatus.ARRIVED.getOrdinal()){
//                                                        clearCustomerMarkers();
//                                                        addCustomerMarker(addCustomerPointAArrived(mMap,moveCarInitialSource),"arrivedSource");
//                                                        driverLocationMarker  = getAssignedDriverCarMarkerOptions("1183",moveCarCurrentSource);
//                                                        addCustomerMarker(driverLocationMarker,"driverMarker");
//                                                        //callOpenStreetAnimatePolyline("5",pastLatLong, currentLatLong,moveCarCurrentSource,moveCarInitialSource,moveCarDestination,true);
//                                                    }else{
//                                                        AnimatefilterPolylineData("4",pastLatLong, currentLatLong,moveCarCurrentSource,moveCarInitialSource,moveCarDestination,true);
//                                                        // callOpenStreetAnimatePolyline("6",pastLatLong, currentLatLong,moveCarCurrentSource,moveCarInitialSource,moveCarDestination,true);
//                                                    }
//                                                }
//                                            },5000);
//                                        }
//                                    });
//
//
//                                } catch (Exception e) {
//                                    e.printStackTrace();
//                                }
//                            }
//
//                            else  if(flag== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                    flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
//
//                                Utils.logoutUser(mContext, ArrvingDriverActivityNew.this);
//                            }
//                            else if(flag== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
//                                if (!isDialodShow()){
//                                    somethingWentWrongDialog();
//                                }
//                            }else{
//                                Log.e("cancelETATime","cancelETATime");
//                                cancelETATime();
//                            }
//
//
//                        }catch (Exception e){
//                            e.printStackTrace();
//                        }
//                    }
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//
//                    }
//                });
//            }
//            catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    private void callApiPolyLineUpdate(String encoded_path) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("engagement_id", lastEngagementInfo.getEngagementId() + "");
//                params.put("action_type", "CLIENT");
//                params.put("encoded_path", encoded_path);
//                params.put("polygon_type", "ARRIVAL");
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("UpdatePolyline-Prams", "" + new JSONObject(params));
//
//
//                addTextToTextView("API PARAMS PolylineUpdate -"+new JSONObject(params));
//                Call<JsonObject> resultCall = apiInterface.updatePolyLine(params);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//
//                        JSONObject jObj = null;
//                        try {
//                            jObj = new JSONObject(response.body().toString());
//
//                            if(jObj.getInt("flag")== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                    jObj.getInt("flag")==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
//
//                                Utils.logoutUser(mContext, ArrvingDriverActivityNew.this);
//                            }
//                            else if(jObj.getInt("flag")== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
//
//                                if (!isDialodShow()){
//                                    //  somethingWentWrongDialog();
//                                }
//                            }
//                            else {
//                                LocationModel locationModel = new LocationModel(mContext);
//                                locationModel.deleteLocationData();
//
//                                /*Intent i = new Intent(mContext, ForegroundLocationService.class);
//                                i.putExtra("type","Arrived");
//                                i.putExtra("driverName",driverName);
//                                i.putExtra("driverCarPlate",driverCarPlate);
//
//                                try{
//                                    if(isMyServiceRunning(ForegroundLocationService.class)) {
//                                        Log.e("SERVICESTART","ALREADY RUNNING");
//                                    }else{
//                                        context.startService(i);
//                                    }
//                                }catch (Exception e){
//                                    e.printStackTrace();
//                                }*/
//                            }
//                        } catch (JSONException e) {
//                            throw new RuntimeException(e);
//                        }
//
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        t.printStackTrace();
//                        if (!isDialodShow()){
//                            //  somethingWentWrongDialog();
//                        }
//                        addTextToTextView("API FAIL PolylineUpdate -"+t.getMessage());
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    @Override
//    public void onStart() {
//        super.onStart();
//        if (!EventBus.getDefault().isRegistered(this)) {
//            EventBus.getDefault().register(this);
//        }
//
//    }
//
//    @Override
//    protected void onDestroy() {
//        super.onDestroy();
//        if (EventBus.getDefault().isRegistered(this)) {
//            EventBus.getDefault().unregister(this);
//        }
//        cancelETATime();
//        MyApplication.REF_SMART_APPLICATION.getSocketManager().disconnectSocket();
//        // MyApplication.REF_SMART_APPLICATION.getSocketRequestManager().disconnectSocket();
//    }
//
//    @Subscribe(threadMode = ThreadMode.MAIN)
//    public void onEvent(Map data) {
//        Log.e("DheerajJi-Arr-",""+data);
//        //GCMIntentService.clearNotifications(mContext);
//        if(data!= null){
//            String message = String.valueOf(data.get(KEY_MESSAGE));
//            try {
//                JSONObject jObj = new JSONObject(message);
//                if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 304) {
//                    openUpdateFareDialog(jObj.getString("message"),jObj.getInt("ride_id"),jObj.getString("fare"));
//                }
//                if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 600) {
//                    lottiChat.setVisibility(View.VISIBLE);
//                }
//                if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 308) {
//                    if (jObj.has("fare")){
//                        fromUpdatefare = true;
//                        String fare = jObj.getString("fare");
//                        textViewPayAmount.setText(lastEngagementInfo.getCurrency()+""+fare);
//                        tvRemainingMessage.setText(lastEngagementInfo.getPayment_description());
//                    }
//                }
//                if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 317) {
//                    callApiLoginAccessToken(this,"");
//                }
//                if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 319) {
//                    Toast.makeText(mContext, jObj.getString(KEY_MESSAGE), Toast.LENGTH_SHORT).show();
//                    callApiLoginAccessToken(this,"");
//                }
//
//                if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal()) {
//                    String title = jObj.optString(KEY_TITLE, getResources().getString(R.string.app_name));
//                    notificationManager(this, title, "" + jObj.getString(KEY_MESSAGE));
//
//                    new Handler().postDelayed(new Runnable() {
//                        @Override
//                        public void run() {
//                            callApiLoginAccessToken(mContext,"7");
//                        }
//                    },500);
//                }
//                if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 321) {
//                    callApiLoginAccessToken(mContext,"");
//                }
//
//            }catch (Exception e){
//                e.printStackTrace();
//            }
//        }
//        // homeTabAdapter.notifyDataSetChanged();
//    }
//
//
//    @Subscribe(threadMode = ThreadMode.MAIN)
//    public void onEvent(EventCurrentLocation eventCurrentLocation) {
//        addTextToTextView("Current location: "+eventCurrentLocation.getCurrentLatitude()+","+eventCurrentLocation.getCurrentLongitude());
//    }
//
//    //aman check
//
//    @Subscribe(threadMode = ThreadMode.MAIN)
//    public void onEvent(CustomerArrivedSocket data) {
//        android.util.Log.e("DheerajJi-ArrivingScreen",""+data.getMessage());
//        try {
//            JSONObject jObj = new JSONObject(data.getMessage());
//            int flag = jObj.getInt(KEY_FLAG);
//            if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 143) {
//                if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == flag) {
//                    try {
//                        JSONObject mDataObj = jObj.getJSONObject("data");
//                        int total = (int) Math.ceil(mDataObj.getDouble("ride_time"));
//                        Time_toReac = String.valueOf(total);
//                        if (currentStatus == 1) {
//                            String arrivingETA = getString(R.string.arriving_in_time) +" "+ total+" " + getString(R.string.min);
//                            textViewInRideState.setText(arrivingETA);
//                        } else if (currentStatus == 2) {
//                            String reachingETA = getString(R.string.reaching_in_time) +" "+ total  +" "+ getString(R.string.min);
//                            textViewInRideState.setText(reachingETA);
//                        }
//                        double lat = mDataObj.getDouble("start_latitude");
//                        double lngg = mDataObj.getDouble("start_longitude");
//
//                        driverLatitude = lat;
//                        driverLongitude = lngg;
//
//                        // Accepter
//                        Log.e("CHECKStatus--",mDataObj.getInt("status")+"--"+currentStatus );
//                        if(mDataObj.getInt("status") != currentStatus){
//                            callApiLoginAccessToken(mContext,"");
//                        }
//                        //tvTest.setText(mDataObj.toString());
//
//                        LatLng updateLatLng = new LatLng(lat, lngg);
//
//                        if (currentLatLong != null && pastLatLong != null) {
//                            pastLatLong = currentLatLong;
//                            currentLatLong = updateLatLng;
//                        } else {
//                            pastLatLong = updateLatLng;
//                            currentLatLong = updateLatLng;
//                        }
//
//                        if(currentLatLong.latitude == pastLatLong.latitude){
//                            numberOfAttempts = numberOfAttempts + 1;
//                        }else{
//                            numberOfAttempts = 0;
//                        }
//                        if(numberOfAttempts == 6){
//
//                            numberOfAttempts = 0;
//                        }
//
//                        runOnUiThread(new Runnable() {
//                            @Override
//                            public void run() {
//                                //animateCamera(pastLatLong);
//                                if (currentStatus == EngagementStatus.ACCEPTED.getOrdinal()) {
//                                    AnimationCarUtils.updateBusLocation(pastLatLong, currentLatLong, driverLocationMarker);
//                                } else if (currentStatus == EngagementStatus.STARTED.getOrdinal()) {
//                                    AnimationCarUtils.updateBusLocation(pastLatLong, currentLatLong, driverLocationMarker);
//                                }else if (currentStatus == EngagementStatus.ARRIVED.getOrdinal()) {
//                                    AnimationCarUtils.updateBusLocation(pastLatLong, currentLatLong, driverLocationMarker);
//                                }else  if (currentStatus == 3) {
//                                    AnimationCarUtils.updateBusLocation(pastLatLong, currentLatLong, driverLocationMarker);
//                                }
//                                new Handler().postDelayed(new Runnable() {
//                                    @Override
//                                    public void run() {
//                                        moveCarCurrentSource = updateLatLng;
//
//                                        if(currentStatus == EngagementStatus.ACCEPTED.getOrdinal()){
//                                            AnimatefilterPolylineData("4",pastLatLong, currentLatLong,moveCarCurrentSource,moveCarInitialSource,moveCarDestination,true);
//
//                                            //  callOpenStreetAnimatePolyline("4",pastLatLong, currentLatLong,moveCarCurrentSource,moveCarInitialSource,moveCarDestination,true);
//                                        }else if(currentStatus == EngagementStatus.ARRIVED.getOrdinal()){
//                                            clearCustomerMarkers();
//                                            addCustomerMarker(addCustomerPointAArrived(mMap,moveCarInitialSource),"arrivedSource");
//                                            driverLocationMarker  = getAssignedDriverCarMarkerOptions("1183",moveCarCurrentSource);
//                                            addCustomerMarker(driverLocationMarker,"driverMarker");
//                                            //callOpenStreetAnimatePolyline("5",pastLatLong, currentLatLong,moveCarCurrentSource,moveCarInitialSource,moveCarDestination,true);
//                                        }else{
//                                            AnimatefilterPolylineData("4",pastLatLong, currentLatLong,moveCarCurrentSource,moveCarInitialSource,moveCarDestination,true);
//
//                                            // callOpenStreetAnimatePolyline("6",pastLatLong, currentLatLong,moveCarCurrentSource,moveCarInitialSource,moveCarDestination,true);
//                                        }
//                                    }
//                                },5000);
//                            }
//                        });
//
//
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
//                }
//
//                else if(flag== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                        flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
//
//                    Utils.logoutUser(mContext, ArrvingDriverActivityNew.this);
//                }
//                else if(flag== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
//                    if (!isDialodShow()){
//                        somethingWentWrongDialog();
//                    }
//                }else{
//                    Log.e("cancelETATime","cancelETATime");
//                    cancelETATime();
//                }
//            }
//            if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 5) {
//                callApiLoginAccessToken(this,"");
//            }
//            if (PushFlags.DRIVER_ARRIVED.getOrdinal() == flag) {
//                Log.i("GCMIntentServices","DRIVER_ARRIVED :");
//                callApiLoginAccessToken(this,"");
//            }
//            if (PushFlags.RIDE_STARTED.getOrdinal() == flag) {
//                Log.i("GCMIntentServices","RIDE_STARTED :");
//                callApiLoginAccessToken(this,"");
//            }
//            if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 304) {
//                openUpdateFareDialog(jObj.getString("message"),jObj.getInt("ride_id"),jObj.getString("fare"));
//            }
//            if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 600) {
//                lottiChat.setVisibility(View.VISIBLE);
//            }
//            if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 308) {
//                if (jObj.has("fare")){
//                    fromUpdatefare = true;
//                    String fare = jObj.getString("fare");
//                    textViewPayAmount.setText(lastEngagementInfo.getCurrency()+""+fare);
//                    tvRemainingMessage.setText(lastEngagementInfo.getPayment_description());
//                }
//            }
//            if (PushFlags.RIDE_ENDED.getOrdinal() == flag) {
//                Log.i("GCMIntentServices","RIDE_ENDED :"+jObj.get("total_fare"));
//                Preferences.save(this,Preferences.LAST_ENGAGEMENT_DATA,"");
//                callApiLoginAccessToken(this,"");
//            }
//
//            if (PushFlags.RIDE_REJECTED_BY_DRIVER.getOrdinal() == flag) {
//                callApiLoginAccessToken(mContext,"7");
//            }
//            if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 19) {
//                callApiLoginAccessToken(this,"");
//            }
//            if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 317) {
//                callApiLoginAccessToken(this,"");
//            }
//            if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 319) {
//                Toast.makeText(mContext, jObj.getString(KEY_MESSAGE), Toast.LENGTH_SHORT).show();
//                callApiLoginAccessToken(this,"");
//            }
//            if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 321) {
//                callApiLoginAccessToken(mContext,"");
//            }
//
//            if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 1323) {
//
//                JSONObject breakJson = new JSONObject(jObj.getString(KEY_MESSAGE));
//                String callerName = breakJson.getString("otherusername");
//                //String callerImage = breakJson.getString("sender_image");
//                Intent receiveCallAction = new Intent(getApplicationContext(), CallActivity.class);
//                receiveCallAction.putExtra("callerName",callerName);
//                //receiveCallAction.putExtra("callerImage",callerImage);
//                receiveCallAction.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                startActivity(receiveCallAction);
//            }
//
//        }catch (Exception e){
//            e.printStackTrace();
//        }
//    }
//
//
//    Dialog dialogOffer;
//    public void openUpdateFareDialog(String msg,int ride_id,String fare){
//        dialogOffer = com.inride.client.presentation.composables.DialogBridge.showFareRequestDialogReturning(
//                mContext,
//                msg,
//                new Runnable() {
//                    @Override
//                    public void run() {
//                        callDeclinedUpdatedFareRide(ride_id, fare, dialogOffer);
//                    }
//                },
//                new Runnable() {
//                    @Override
//                    public void run() {
//                        callAcceptUpdatedFareRide(ride_id, fare, dialogOffer);
//                    }
//                }
//        );
//    }
//
//    public void callAcceptUpdatedFareRide(long ride_id,String fare,Dialog mDialog) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("login_type", "0");
//                params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE) + "");
//                params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE) + "");
//                params.put("current_latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE) + "");
//                params.put("current_longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE) + "");
//                params.put("fare", fare);
//                params.put("engagement_id", ride_id + "");
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-Prams", "" + new JSONObject(params));
//
//                Call<JsonObject> resultCall = apiInterface.acceptUpdatedFare(params);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//                            JSONObject jObj = new JSONObject(response.body().toString());
//                            int flag = jObj.getInt("flag");
//                            if(jObj.getInt("flag") == 200){
//                                if(mDialog != null){
//                                    mDialog.dismiss();
//                                    textViewPayAmount.setText(lastEngagementInfo.getCurrency()+""+fare);
//                                    tvRemainingMessage.setText(lastEngagementInfo.getPayment_description());
//                                }
//                            }
//                            else if(jObj.getInt("flag")== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
//                                if (!isDialodShow()){
//                                    somethingWentWrongDialog();
//                                }
//                            }
//
//                            else if(flag==ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                    flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
//
//                                Utils.logoutUser(mContext, ArrvingDriverActivityNew.this);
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
//    public void callDeclinedUpdatedFareRide(long ride_id,String fare,Dialog mDialog) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("login_type", "0");
//                params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE) + "");
//                params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE) + "");
//                params.put("current_latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE) + "");
//                params.put("current_longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE) + "");
//                params.put("fare", fare);
//                params.put("engagement_id", ride_id + "");
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-Prams", "" + new JSONObject(params));
//
//                Call<JsonObject> resultCall = apiInterface.declinedUpdatedFare(params);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//                            JSONObject jObj = new JSONObject(response.body().toString());
//                            int  flag = jObj.getInt("flag");
//                            if(jObj.getInt("flag") == 200){
//                                if(mDialog != null){
//                                    mDialog.dismiss();
//                                    mDialog.cancel();
//                                }
//                            }
//
//                            else if(flag==ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                    flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
//
//                                Utils.logoutUser(mContext, ArrvingDriverActivityNew.this);
//                            }
//                            else if(jObj.getInt("flag")== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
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
//
//
//    BottomSheetDialog bottomSheetDialog;
//    public void openUpdateFareDialog() {
//        bottomSheetDialog = com.inride.client.presentation.composables.DialogBridge.showOfferFareBottomSheet(
//                this,
//                lastEngagementInfo.getCurrency(),
//                new com.inride.client.presentation.composables.DialogBridge.OfferFareCallback() {
//                    @Override
//                    public void onConfirm(String price) {
//                        if (!price.isEmpty()) {
//                            try {
//                                double enteredFare = Double.parseDouble(price);
//                                if (enteredFare != 0.0) {
//                                    double rideFare = 0;
//                                    if (lastEngagementInfo.getFinal_settled_fare() != null) {
//                                        rideFare = Double.parseDouble(lastEngagementInfo.getFinal_settled_fare());
//                                        if (rideFare < enteredFare) {
//                                            updateOfferFareByCustomer(enteredFare + "");
//                                        } else {
//                                            Toast.makeText(mContext, "Amount should be greater than ride fare", Toast.LENGTH_SHORT).show();
//                                        }
//                                    }
//                                }
//                            } catch (NumberFormatException e) {
//                                e.printStackTrace();
//                            }
//                        }
//                    }
//
//                    @Override
//                    public void onCancel() {
//                        // bottom sheet already dismissed by bridge
//                    }
//                }
//        );
//    }
//
//    public void updateOfferFareByCustomer(String fare) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("login_type", "0");
//                params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE) + "");
//                params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE) + "");
//                params.put("current_latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE) + "");
//                params.put("current_longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE) + "");
//                params.put("fare", fare);
//                params.put("engagement_id", engagementID + "");
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-Prams", "" + new JSONObject(params));
//
//                Call<JsonObject> resultCall = apiInterface.updatedMyFare(params);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//                            JSONObject jObj = new JSONObject(response.body().toString());
//                            int flag = jObj.getInt("flag");
//                            if(jObj.getInt("flag") == 200){
//                                messagge.setText(""+jObj.getString("message"));
//                                if (llNoRegionFound.getVisibility()!=View.VISIBLE){
//                                    llNoRegionFound.setVisibility(View.VISIBLE);
//                                    llNoRegionFound.postDelayed(new Runnable() {
//                                        public void run() {
//                                            llNoRegionFound.setVisibility(View.GONE);
//                                        }
//                                    }, 3000);
//
//                                }
//                                if(bottomSheetDialog != null){
//                                    bottomSheetDialog.dismiss();
//                                }
//                            }
//                            else if(flag==ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                    flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
//
//                                Utils.logoutUser(mContext, ArrvingDriverActivityNew.this);
//                            }
//                            else if(jObj.getInt("flag")== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
//                                if (!isDialodShow()){
//                                    if (!isDialodShow()){
//                                        somethingWentWrongDialog();
//                                    }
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
//                        addTextToTextView("API PARAMS UpdateCustomer -"+t.getMessage());
//                        if (!isDialodShow()){
//                            if (!isDialodShow()){
//                                somethingWentWrongDialog();
//                            }
//                        }
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    private ArrayList<Marker> markersCustomers = new ArrayList<>();
//
//    private void clearCustomerMarkers() {
//        Log.e("ClearMarker","clear");
//        for (Marker marker : markersCustomers) {
//            marker.remove();
//        }
//        markersCustomers.clear();
//    }
//
//
//    private void clearOtherMarkers() {
//        Log.e("ClearMarker","clear");
//        for (Marker marker : markersCustomers) {
//            if(marker.getTag() != null && !marker.getTag().toString().equals("driverMarker"))
//                marker.remove();
//        }
//        markersCustomers.clear();
//    }
//
//    private void addCustomerMarker(Marker marker,String tag) {
//        marker.setTag(tag);
//        markersCustomers.add(marker);
//    }
//
//    public Marker addCustomerPointB(GoogleMap map, LatLng latLng) {
//        MarkerOptions markerOptions = new MarkerOptions();
//        markerOptions.snippet("");
//        markerOptions.position(latLng);
//        markerOptions.anchor(0.5f, 0.5f);
//        markerOptions.zIndex(2.0f);
//        markerOptions.icon(BitmapDescriptorFactory.fromBitmap(
//                getArriveTextBitmapSvg(mContext, mContext.getString(R.string.arriving_in_time)+" "+Time_toReac+mContext.getString(R.string.mins), 15)));
//        // markerOptions.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_destination_marler));
//        return map.addMarker(markerOptions);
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
//    public Bitmap getArriveTextBitmap(final Context context, String text, final int fontSize) {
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
//    public Marker addCustomerPointA(GoogleMap map, LatLng latLng) {
//        MarkerOptions markerOptions = new MarkerOptions();
//        markerOptions.snippet("");
//        markerOptions.position(latLng);
//        markerOptions.anchor(0.5f, 0.5f);
//        markerOptions.zIndex(2.0f);
//        // markerOptions.icon(BitmapDescriptorFactory.fromBitmap(getTextBitmap(mContext, Time_toReac, 16)));
//        markerOptions.icon(BitmapDescriptorFactory.fromBitmap(createStoreMarker(Time_toReac)));
//        //  markerOptions.icon(BitmapDescriptorFactory.fromResource(R.drawable.source_marker));
//        return map.addMarker(markerOptions);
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
//    public Marker addCustomerPointAArrived(GoogleMap map, LatLng latLng) {
//        MarkerOptions markerOptions = new MarkerOptions();
//        markerOptions.snippet("");
//        markerOptions.position(latLng);
//        markerOptions.anchor(0.5f, 0.5f);
//        markerOptions.zIndex(2.0f);
//        // markerOptions.icon(BitmapDescriptorFactory.fromBitmap(getTextBitmap(mContext, Time_toReac, 16)));
//        markerOptions.icon(BitmapDescriptorFactory.fromBitmap(createArrivedMarker()));
//        //  markerOptions.icon(BitmapDescriptorFactory.fromResource(R.drawable.source_marker));
//        return map.addMarker(markerOptions);
//    }
//
//    private Bitmap createArrivedMarker() {
//        View markerLayout = getLayoutInflater().inflate(R.layout.pink_marker_layout, null);
//        ImageView markerImage = (ImageView) markerLayout.findViewById(R.id.marker_image);
//        markerImage.setImageResource(R.drawable.source_new_pink_icon);
//        markerLayout.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
//        markerLayout.layout(0, 0, markerLayout.getMeasuredWidth(), markerLayout.getMeasuredHeight());
//        final Bitmap bitmap = Bitmap.createBitmap(markerLayout.getMeasuredWidth(), markerLayout.getMeasuredHeight(), Bitmap.Config.ARGB_8888);
//        Canvas canvas = new Canvas(bitmap);
//        markerLayout.draw(canvas);
//        return bitmap;
//    }
//
//    public Marker addCustomerPointBArrived(GoogleMap map, LatLng latLng) {
//        MarkerOptions markerOptions = new MarkerOptions();
//        markerOptions.snippet("");
//        markerOptions.position(latLng);
//        markerOptions.anchor(0.5f, 0.5f);
//        markerOptions.zIndex(2.0f);
//        markerOptions.icon(BitmapDescriptorFactory.fromBitmap(createArrivedDestinationMarker()));
//        // markerOptions.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_destination_marler));
//        return map.addMarker(markerOptions);
//    }
//
//    private Bitmap createArrivedDestinationMarker() {
//        View markerLayout = getLayoutInflater().inflate(R.layout.destination_marker_layout, null);
//        ImageView markerImage = (ImageView) markerLayout.findViewById(R.id.marker_image);
//        markerImage.setImageResource(R.drawable.ic_setmap_destination);
//        markerLayout.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
//        markerLayout.layout(0, 0, markerLayout.getMeasuredWidth(), markerLayout.getMeasuredHeight());
//        final Bitmap bitmap = Bitmap.createBitmap(markerLayout.getMeasuredWidth(), markerLayout.getMeasuredHeight(), Bitmap.Config.ARGB_8888);
//        Canvas canvas = new Canvas(bitmap);
//        markerLayout.draw(canvas);
//        return bitmap;
//    }
//
//
//    public Bitmap getTextBitmap(final Context context, String text, final int fontSize) {
//// ic_centre_pin_big
//        float scale = Math.min(ASSL.Xscale(), ASSL.Yscale());
//        final TextView textView = new TextView(context);
//        String textToWrite = text==null?"--":text;
//        textView.setText(textToWrite);
//
//        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, (int)(2 * (float)fontSize));
//        Typeface typeface = ResourcesCompat.getFont(context, R.font.poppins_semibold);
//        textView.setTypeface(typeface);
//        textView.setPadding(0,5,0,0);
//        final Rect boundsText = new Rect();
//        int width = (int)(57.0f * 0.85 * 2);
//        int height = (int)(95.0f * 0.85 * 2);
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
//        if(text!=null){
//            String minsText = context.getString(R.string.min).toUpperCase();
//            try{
//                minsText = Math.round(Double.parseDouble(text)) > 1 ? context.getString(R.string.mins).toUpperCase() : context.getString(R.string.min).toUpperCase();
//            } catch (Exception e){
//                e.printStackTrace();
//            }
//            int extraMargin = text.equalsIgnoreCase("-") ? (int)(50f*2):0;
//            canvasText.drawText(minsText, canvasText.getWidth() / 2, (int)(23f*2) + boundsText.height() + extraMargin, paint);
//            canvasText.drawText(textToWrite, canvasText.getWidth() / 2, (20f*2), paint);
//
//        }else{
//            canvasText.drawText(textToWrite, canvasText.getWidth() / 2, (23f*2), paint);
//
//        }
//        return bmpText;
//    }
//    @Override
//    public void onBackPressed() {
//        super.onBackPressed();
//        Intent startMain = new Intent(Intent.ACTION_MAIN);
//        startMain.addCategory(Intent.CATEGORY_HOME);
//        startMain.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//        startActivity(startMain);
//        finishAffinity();
//    }
//    public void addTextToTextView(String strTemp)
//    {
//
//        if(tvLogs != null){
//            runOnUiThread(new Runnable() {
//                @Override
//                public void run() {
//                    SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
//                    String currentDateandTime = sdf.format(new Date());
//
//                    //append the new text to the bottom of the TextView
//                    tvLogs.append(currentDateandTime+" ~ "+strTemp+"\n**********************\n");
//
//                    //scroll chat all the way to the bottom of the text
//                    //HOWEVER, this won't scroll all the way down !!!
//                    //chat_ScrollView.fullScroll(View.FOCUS_DOWN);
//
//                    //INSTEAD, scroll all the way down with:
//                    scView.post(new Runnable()
//                    {
//                        public void run()
//                        {
//                            scView.fullScroll(View.FOCUS_DOWN);
//                        }
//                    });
//                }
//            });
//
//        }
//    }
//    public Float getRotation(LatLng start, LatLng end) {
//        Double latDifference = abs(start.latitude - end.latitude);
//        Double lngDifference = abs(start.longitude - end.longitude);
//        float rotation = -1F;
//        if(start.latitude < end.latitude && start.longitude < end.longitude){
//            rotation = (float) Math.toDegrees(atan(lngDifference / latDifference));
//        }
//        if(start.latitude >= end.latitude && start.longitude < end.longitude) {
//            rotation = (float) (90 - Math.toDegrees(atan(lngDifference / latDifference)) + 90);
//        }
//        if(start.latitude >= end.latitude && start.longitude >= end.longitude)  {
//            rotation = (float) (Math.toDegrees(atan(lngDifference / latDifference)) + 180);
//        }
//        if(start.latitude < end.latitude && start.longitude >= end.longitude) {
//            rotation =
//                    (float) (90 - Math.toDegrees(atan(lngDifference / latDifference)) + 270);
//        }
//        return rotation;
//    }
//
//
////====================without animation=================
//
//    private void filterPolylineData(String type,LatLng driverLatLng,LatLng source, LatLng destination,Boolean isZoomPerform){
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
//                    callGoogleDirection1(linePosition,modify, type,driverLatLng, source,destination,isZoomPerform);
//                } else if (mapName.equalsIgnoreCase("OPENSTREET")) {
//                    callApiOpenStreetPolyline(linePosition,modify,  type,driverLatLng, source,destination,isZoomPerform);
//                }else if (mapName.equalsIgnoreCase("SELFSERVER")) {
//                    //Self_URL
//                    callSelfDirection1(linePosition,modify,  type,driverLatLng, source,destination,isZoomPerform);
//                }
//            }
//
//        }
//    }
//
//    private void callPolylineAterFail(int linePosition,ArrayList<MapPriority> modify,String type,LatLng driverLatLng,LatLng source, LatLng destination,Boolean isZoomPerform){
//        int updatePosition = linePosition+1;
//        if (updatePosition >=  modify.size()) {
//            System.out.println("Position is greater than the list size.");
//        } else {
//            String mapName = modify.get(updatePosition).getMapName();
//
//            if(mapName.equalsIgnoreCase("GOOGLE")){
//                //aman line
//                callGoogleDirection1(updatePosition,modify, type,driverLatLng, source,destination,isZoomPerform);
//            } else if (mapName.equalsIgnoreCase("OPENSTREET")) {
//                callApiOpenStreetPolyline(updatePosition,modify,  type,driverLatLng, source,destination,isZoomPerform);
//            }else if (mapName.equalsIgnoreCase("SELFSERVER")) {
//                //Self_URL
//
//                callSelfDirection1(updatePosition,modify,  type,driverLatLng, source,destination,isZoomPerform);
//            }
//        }
//    }
//
//    private void callApiOpenStreetPolyline(int linePosition,ArrayList<MapPriority> modify,String type,LatLng driverLatLng,LatLng source, LatLng destination,Boolean isZoomPerform) {
//        Log.e("typetypetype",isZoomPerform+"");
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                clearCustomerMarkers();
//                if(currentStatus == EngagementStatus.ACCEPTED.getOrdinal()){
//                    addCustomerMarker(addCustomerPointA(mMap,source),"acceptedSource");
//                }else if(currentStatus == EngagementStatus.ARRIVED.getOrdinal()){
//                    addCustomerMarker(addCustomerPointA(mMap,source),"arrivedSource");
//                    addCustomerMarker(addCustomerPointB(mMap,destination),"arrivedDestination");
//                }else if(currentStatus == EngagementStatus.RIDE_ON_RIDE.getOrdinal()){
//                    addCustomerMarker(addCustomerPointA(mMap,source),"acceptedSource");
//                }else{
//                    // addCustomerMarker(addCustomerPointA(mMap,source));
//                    addCustomerMarker(addCustomerPointB(mMap,destination),"destination");
//                }
//                if(!isZoomPerform){
//                    driverLocationMarker  = getAssignedDriverCarMarkerOptions("1183",moveCarCurrentSource);
//                    addCustomerMarker(driverLocationMarker,"driverMarker");
//                }else{
//                    driverLocationMarker  = getAssignedDriverCarMarkerOptions("1186",driverLatLng);
//                    addCustomerMarker(driverLocationMarker,"driverMarker");
//                }
//                Location prevLoc = new Location("service Provider");
//                prevLoc.setLatitude(destination.latitude);
//                prevLoc.setLongitude(destination.longitude);
//                Log.i("newDest", "" + prevLoc.toString());
//                Location newLoc = new Location("service Provider");
//                newLoc.setLatitude(source.latitude);
//                newLoc.setLongitude(source.longitude);
//                Log.i("newSource", "" + newLoc.toString());
//
//                float rotation = prevLoc.bearingTo(newLoc);
//                driverLocationMarker.setRotation(rotation);
//
//                String polySourceLatitude = "";
//                String polySourceLongitude = "";
//                String polyDestinationLatitude = "";
//                String polyDestinationLongitude = "";
//
//                if(currentStatus == EngagementStatus.ACCEPTED.getOrdinal()){
//                    polySourceLatitude = driverLatLng.latitude+"";
//                    polySourceLongitude = driverLatLng.longitude+"";
//                    polyDestinationLatitude = source.latitude+"";
//                    polyDestinationLongitude = source.longitude+"";
//                }else if(currentStatus == EngagementStatus.STARTED.getOrdinal()){
//                    polySourceLatitude = driverLatLng.latitude+"";
//                    polySourceLongitude = driverLatLng.longitude+"";
//                    polyDestinationLatitude = destination.latitude+"";
//                    polyDestinationLongitude = destination.longitude+"";
//                }
//                else{
//                    polySourceLatitude = source.latitude+"";
//                    polySourceLongitude = source.longitude+"";
//                    polyDestinationLatitude = destination.latitude+"";
//                    polyDestinationLongitude = destination.longitude+"";
//                }
//                Log.i("polySourceLatlong", "" + driverLatLng.latitude+","+driverLatLng.longitude  +"-"+polyDestinationLatitude+","+polyDestinationLongitude);
//                Log.i("polyDestinationLatlong", "" + polyDestinationLatitude+","+polyDestinationLongitude);
//
//                ApiInterface apiInterface = ApiClient.getOpenStreetPolylineClient().create(ApiInterface.class);
//                String local = LocaleHelper.getLanguage(MyApplication.getInstance());
//
//                Call<JsonObject> resultCall = apiInterface.createPolyLine(polySourceLongitude,
//                        polySourceLatitude,
//                        polyDestinationLongitude,polyDestinationLatitude,
//                        "false", "polyline", "true" );
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try{
//                            if(response.code() == 400){
//                                JSONObject mObj = new JSONObject(response.errorBody().string());
//                                if(mObj.getString("code").equals("NoRoute")){
//                                    Toast.makeText(mContext, mObj.getString("code"), Toast.LENGTH_SHORT).show();
//                                }else{
//                                    Toast.makeText(mContext, response.errorBody().string(), Toast.LENGTH_SHORT).show();
//                                }
//                                callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//
//                            }else{
//                                JSONObject mObj = new JSONObject(response.body().toString());
//                                JSONArray mArray = mObj.getJSONArray("routes");
//                                JSONObject routes = mArray.getJSONObject(0);
//
//                                List<LatLng> mLatLongListForPolyline = Utils.getLatLngListFromOSM(response.body().toString());
//
//                                //  if(currentStatus != EngagementStatus.ARRIVED.getOrdinal()){
//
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
//                                                if(currentStatus == 2){
//                                                    pathToDropLocationPolylineOptions.color(ContextCompat.getColor(mContext, R.color.dark_blue))
//                                                            .geodesic(true).zIndex(0);
//                                                }else{
//                                                    pathToDropLocationPolylineOptions.color(ContextCompat.getColor(mContext, R.color.blue_new))
//                                                            .geodesic(true).zIndex(0);
//                                                }
//
//                                                pathToDropLocationPolylineOptions.width(10);
//
//
//                                                for (int z = 0; z < mLatLongListForPolyline.size(); z++) {
//                                                    pathToDropLocationPolylineOptions.add(mLatLongListForPolyline.get(z));
//                                                }
//
//                                                if (pathToDropLocationPolyline != null) {
//                                                    pathToDropLocationPolyline.remove();
//                                                }
//
//                                                pathToDropLocationPolyline = mMap.addPolyline(pathToDropLocationPolylineOptions);
//
//
//                                                if(isZoomPerform) {
//
//                                                    LatLngBounds.Builder builder = new LatLngBounds.Builder();
//                                                    builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
//
//                                                    int bottom = (int) (screenHeight / 100.0f) * 8;
//                                                    int top = (int) (screenHeight / 100.0f) * 25;
//                                                    int padding = (int) (screenHeight / 100.0f) * 15;
//
//                                                    //   mMap.setPadding(10, 0, 0, 400);
//                                                    Log.e("Google-Animater", "12");
//                                                    mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), padding), 1000, null);
//
////                                                        LatLngBounds.Builder builder = new LatLngBounds.Builder();
////                                                        //builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
////                                                        Log.i("polyLineAman", "" + mLatLongListForPolyline.get(0));
////                                                        int bottom = 650;
////                                                        mMap.setPadding(150, 150, 150, bottom);
////                                                        Log.e("Google-Animater", "11");
////                                                        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 80), 300, null);
//                                                }
//                                            } catch (Exception e) {
//                                                e.printStackTrace();
//                                                callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//
//                                            }
//                                        }
//                                    });
//                                }
//
//                                else{
//                                    callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//                                }
//
//                                // }
//
//                            }
//                        }catch (Exception e){
//                            e.printStackTrace();
//                            callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//
//                        }
//                    }
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        addTextToTextView("API Failure Polyline: "+t.getMessage());
//                        callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//
//                    }
//                });
//            }
//            catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    private void callGoogleDirection1(int linePosition,ArrayList<MapPriority> modify,String type,LatLng driverLatLng,LatLng source, LatLng destination,Boolean isZoomPerform) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//
//                clearCustomerMarkers();
//                if(currentStatus == EngagementStatus.ACCEPTED.getOrdinal()){
//                    addCustomerMarker(addCustomerPointA(mMap,source),"acceptedSource");
//                }else if(currentStatus == EngagementStatus.RIDE_ON_RIDE.getOrdinal()){
//                    addCustomerMarker(addCustomerPointA(mMap,source),"acceptedSource");
//                }else if(currentStatus == EngagementStatus.ARRIVED.getOrdinal()){
//                    addCustomerMarker(addCustomerPointA(mMap,source),"arrivedSource");
//                    addCustomerMarker(addCustomerPointB(mMap,destination),"arrivedDestination");
//                }else{
//                    // addCustomerMarker(addCustomerPointA(mMap,source));
//                    addCustomerMarker(addCustomerPointB(mMap,destination),"destination");
//                }
//                if(!isZoomPerform){
//                    driverLocationMarker  = getAssignedDriverCarMarkerOptions("1183",moveCarCurrentSource);
//                    addCustomerMarker(driverLocationMarker,"driverMarker");
//                }else{
//                    driverLocationMarker  = getAssignedDriverCarMarkerOptions("1186",driverLatLng);
//                    addCustomerMarker(driverLocationMarker,"driverMarker");
//                }
//                Location prevLoc = new Location("service Provider");
//                prevLoc.setLatitude(destination.latitude);
//                prevLoc.setLongitude(destination.longitude);
//                Log.i("newDest", "" + prevLoc.toString());
//                Location newLoc = new Location("service Provider");
//                newLoc.setLatitude(source.latitude);
//                newLoc.setLongitude(source.longitude);
//                Log.i("newSource", "" + newLoc.toString());
//
//                float rotation = prevLoc.bearingTo(newLoc);
//                driverLocationMarker.setRotation(rotation);
//
//                String polySourceLatitude = "";
//                String polySourceLongitude = "";
//                String polyDestinationLatitude = "";
//                String polyDestinationLongitude = "";
//
//                if(currentStatus == EngagementStatus.ACCEPTED.getOrdinal()){
//                    polySourceLatitude = driverLatLng.latitude+"";
//                    polySourceLongitude = driverLatLng.longitude+"";
//                    polyDestinationLatitude = source.latitude+"";
//                    polyDestinationLongitude = source.longitude+"";
//                }else if(currentStatus == EngagementStatus.STARTED.getOrdinal()){
//                    polySourceLatitude = driverLatLng.latitude+"";
//                    polySourceLongitude = driverLatLng.longitude+"";
//                    polyDestinationLatitude = destination.latitude+"";
//                    polyDestinationLongitude = destination.longitude+"";
//                }
//                else{
//                    polySourceLatitude = source.latitude+"";
//                    polySourceLongitude = source.longitude+"";
//                    polyDestinationLatitude = destination.latitude+"";
//                    polyDestinationLongitude = destination.longitude+"";
//                }
//                Log.i("polySourceLatlong", "" + driverLatLng.latitude+","+driverLatLng.longitude  +"-"+polyDestinationLatitude+","+polyDestinationLongitude);
//                Log.i("polyDestinationLatlong", "" + polyDestinationLatitude+","+polyDestinationLongitude);
//
//                String google_key =  Preferences.get(mContext, Preferences.KEY_GOOGLE_MAP_KEY);
//                String urlTopass = makeURL(google_key,Double.parseDouble(polySourceLatitude),Double.parseDouble(polySourceLongitude),Double.parseDouble(polyDestinationLatitude),
//                        Double.parseDouble(polyDestinationLongitude));
//
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                Call<JsonObject> resultCall = apiInterface.getGoogleDirection(urlTopass);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//
//                            if (response.code() == 400) {
//                                JSONObject mObj = new JSONObject(response.errorBody().string());
//                                if (mObj.getString("code").equals("NoRoute")) {
//                                    Toast.makeText(mContext, response.errorBody().string(), Toast.LENGTH_SHORT).show();
//                                }
//                                callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//
//                            } else {
//                                try {
//                                    // Tranform the string into a json object
//                                    final JSONObject json = new JSONObject(response.body().toString());
//                                    JSONArray routeArray = json.getJSONArray("routes");
//                                    if (routeArray.length()>0){
//                                        JSONObject routes = routeArray.getJSONObject(0);
//                                        JSONObject overviewPolylines = routes
//                                                .getJSONObject("overview_polyline");
//                                        String encodedString = overviewPolylines.getString("points");
//                                        // List<LatLng> list = decodePoly(encodedString);
//                                        List<LatLng> mLatLongListForPolyline = decodePoly(encodedString);
//                                        if (mLatLongListForPolyline.size() > 0) {
//                                            runOnUiThread(new Runnable() {
//
//                                                @Override
//                                                public void run() {
//
//                                                    try {
//                                                        if (pathToDropLocationPolyline != null) {
//                                                            pathToDropLocationPolyline.remove();
//                                                        }
//                                                        pathToDropLocationPolylineOptions = new PolylineOptions();
//
//                                                        if (currentStatus == 2) {
//                                                            pathToDropLocationPolylineOptions.color(ContextCompat.getColor(mContext, R.color.dark_blue))
//                                                                    .geodesic(true).zIndex(0);
//                                                        } else {
//                                                            pathToDropLocationPolylineOptions.color(ContextCompat.getColor(mContext, R.color.blue_new))
//                                                                    .geodesic(true).zIndex(0);
//                                                        }
//
//                                                        pathToDropLocationPolylineOptions.width(10);
//
//
//                                                        for (int z = 0; z < mLatLongListForPolyline.size(); z++) {
//                                                            pathToDropLocationPolylineOptions.add(mLatLongListForPolyline.get(z));
//                                                        }
//
//                                                        if (pathToDropLocationPolyline != null) {
//                                                            pathToDropLocationPolyline.remove();
//                                                        }
//
//                                                        pathToDropLocationPolyline = mMap.addPolyline(pathToDropLocationPolylineOptions);
//
//
//                                                        if (isZoomPerform) {
//
//                                                            LatLngBounds.Builder builder = new LatLngBounds.Builder();
//                                                            builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
//
//                                                            int bottom = (int) (screenHeight / 100.0f) * 8;
//                                                            int top = (int) (screenHeight / 100.0f) * 25;
//                                                            int padding = (int) (screenHeight / 100.0f) * 15;
//
//                                                            //   mMap.setPadding(10, 0, 0, 400);
//                                                            Log.e("Google-Animater", "12");
//                                                            mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), padding), 1000, null);
//
////                                                        LatLngBounds.Builder builder = new LatLngBounds.Builder();
////                                                        //builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
////                                                        Log.i("polyLineAman", "" + mLatLongListForPolyline.get(0));
////                                                        int bottom = 650;
////                                                        mMap.setPadding(150, 150, 150, bottom);
////                                                        Log.e("Google-Animater", "11");
////                                                        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 80), 300, null);
//                                                        }
//                                                    } catch (Exception e) {
//                                                        e.printStackTrace();
//                                                        callPolylineAterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform);
//
//                                                    }
//                                                }
//                                            });
//                                        } else {
//                                            callPolylineAterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform);
//                                        }
//                                    }else{
//                                        callPolylineAterFail(linePosition, modify, type, driverLatLng, source, destination, isZoomPerform);
//
//                                    }
//                                } catch (Exception e) {
//                                    e.printStackTrace();
//                                    callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//                                }
//                            }
//
//
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    }
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//                    }
//                });
//            } catch (Exception e) {
//                callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//
//            }
//        }
//    }
//
//    private void callSelfDirection1(int linePosition,ArrayList<MapPriority> modify,String type,LatLng driverLatLng,LatLng source, LatLng destination,Boolean isZoomPerform) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                clearCustomerMarkers();
//                if(currentStatus == EngagementStatus.ACCEPTED.getOrdinal()){
//                    addCustomerMarker(addCustomerPointA(mMap,source),"acceptedSource");
//                }else if(currentStatus == EngagementStatus.RIDE_ON_RIDE.getOrdinal()){
//                    addCustomerMarker(addCustomerPointA(mMap,source),"acceptedSource");
//                }else if(currentStatus == EngagementStatus.ARRIVED.getOrdinal()){
//                    addCustomerMarker(addCustomerPointA(mMap,source),"arrivedSource");
//                    addCustomerMarker(addCustomerPointB(mMap,destination),"arrivedDestination");
//                }else{
//                    // addCustomerMarker(addCustomerPointA(mMap,source));
//                    addCustomerMarker(addCustomerPointB(mMap,destination),"destination");
//                }
//                if(!isZoomPerform){
//                    driverLocationMarker  = getAssignedDriverCarMarkerOptions("1183",moveCarCurrentSource);
//                    addCustomerMarker(driverLocationMarker,"driverMarker");
//                }else{
//                    driverLocationMarker  = getAssignedDriverCarMarkerOptions("1186",driverLatLng);
//                    addCustomerMarker(driverLocationMarker,"driverMarker");
//                }
//                Location prevLoc = new Location("service Provider");
//                prevLoc.setLatitude(destination.latitude);
//                prevLoc.setLongitude(destination.longitude);
//                Log.i("newDest", "" + prevLoc.toString());
//                Location newLoc = new Location("service Provider");
//                newLoc.setLatitude(source.latitude);
//                newLoc.setLongitude(source.longitude);
//                Log.i("newSource", "" + newLoc.toString());
//
//                float rotation = prevLoc.bearingTo(newLoc);
//                driverLocationMarker.setRotation(rotation);
//
//                String polySourceLatitude = "";
//                String polySourceLongitude = "";
//                String polyDestinationLatitude = "";
//                String polyDestinationLongitude = "";
//
//                if(currentStatus == EngagementStatus.ACCEPTED.getOrdinal()){
//                    polySourceLatitude = driverLatLng.latitude+"";
//                    polySourceLongitude = driverLatLng.longitude+"";
//                    polyDestinationLatitude = source.latitude+"";
//                    polyDestinationLongitude = source.longitude+"";
//                }else if(currentStatus == EngagementStatus.STARTED.getOrdinal()){
//                    polySourceLatitude = driverLatLng.latitude+"";
//                    polySourceLongitude = driverLatLng.longitude+"";
//                    polyDestinationLatitude = destination.latitude+"";
//                    polyDestinationLongitude = destination.longitude+"";
//                }
//                else{
//                    polySourceLatitude = source.latitude+"";
//                    polySourceLongitude = source.longitude+"";
//                    polyDestinationLatitude = destination.latitude+"";
//                    polyDestinationLongitude = destination.longitude+"";
//                }
//                Log.i("polySourceLatlong", "" + driverLatLng.latitude+","+driverLatLng.longitude  +"-"+polyDestinationLatitude+","+polyDestinationLongitude);
//                Log.i("polyDestinationLatlong", "" + polyDestinationLatitude+","+polyDestinationLongitude);
//                String selfServerUrl = modify.get(linePosition).getInfo().getUrl();
//
//                String urlTopass = makeURLForSelf(selfServerUrl,Double.parseDouble(polySourceLatitude),Double.parseDouble(polySourceLongitude),Double.parseDouble(polyDestinationLatitude),
//                        Double.parseDouble(polyDestinationLongitude));
//
//
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//                Call<JsonObject> resultCall = apiInterface.getGoogleDirection(urlTopass);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//                            Gson gsons = new Gson();
//                            String successResponses = gsons.toJson(response.body());
//                            Log.e("SelfServer", successResponses);
//                            if (response.code() == 400) {
//                                callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//
//                            } else  if (response.code() == 200){
//                                try {
//                                    JSONObject jsonObject = new JSONObject(response.body().toString());
//                                    if (jsonObject.has("features")) {
//                                        JSONArray featuresArray = jsonObject.getJSONArray("features");
//                                        if (featuresArray.length() > 0) {
//                                            List<LatLng> mLatLongListForPolyline = extractLatLngFromSelfServer(response.body().toString());
//                                            if (mLatLongListForPolyline.size() > 0) {
//                                                runOnUiThread(new Runnable() {
//
//                                                    @Override
//                                                    public void run() {
//
//                                                        try {
//                                                            if(pathToDropLocationPolyline != null){
//                                                                pathToDropLocationPolyline.remove();
//                                                            }
//                                                            pathToDropLocationPolylineOptions = new PolylineOptions();
//
//                                                            if(currentStatus == 2){
//                                                                pathToDropLocationPolylineOptions.color(ContextCompat.getColor(mContext, R.color.dark_blue))
//                                                                        .geodesic(true).zIndex(0);
//                                                            }else{
//                                                                pathToDropLocationPolylineOptions.color(ContextCompat.getColor(mContext, R.color.blue_new))
//                                                                        .geodesic(true).zIndex(0);
//                                                            }
//
//                                                            pathToDropLocationPolylineOptions.width(10);
//
//
//                                                            for (int z = 0; z < mLatLongListForPolyline.size(); z++) {
//                                                                pathToDropLocationPolylineOptions.add(mLatLongListForPolyline.get(z));
//                                                            }
//
//                                                            if (pathToDropLocationPolyline != null) {
//                                                                pathToDropLocationPolyline.remove();
//                                                            }
//
//                                                            pathToDropLocationPolyline = mMap.addPolyline(pathToDropLocationPolylineOptions);
//
//
//                                                            if(isZoomPerform) {
//
//                                                                LatLngBounds.Builder builder = new LatLngBounds.Builder();
//                                                                builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
//
//                                                                int bottom = (int) (screenHeight / 100.0f) * 8;
//                                                                int top = (int) (screenHeight / 100.0f) * 25;
//                                                                int padding = (int) (screenHeight / 100.0f) * 15;
//
//                                                                //   mMap.setPadding(10, 0, 0, 400);
//                                                                Log.e("Google-Animater", "12");
//                                                                mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), padding), 1000, null);
//
////                                                        LatLngBounds.Builder builder = new LatLngBounds.Builder();
////                                                        //builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
////                                                        Log.i("polyLineAman", "" + mLatLongListForPolyline.get(0));
////                                                        int bottom = 650;
////                                                        mMap.setPadding(150, 150, 150, bottom);
////                                                        Log.e("Google-Animater", "11");
////                                                        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 80), 300, null);
//                                                            }
//                                                        } catch (Exception e) {
//                                                            e.printStackTrace();
//                                                            callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//
//                                                        }
//                                                    }
//                                                });
//                                            }
//                                            else {
//                                                callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//
//                                            }
//
//                                        } else {
//                                            callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//
//                                        }
//                                    }
//                                    else {
//                                        callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//
//                                    }
//                                } catch (Exception e) {
//                                    e.printStackTrace();
//                                    callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//
//                                }
//                            }else {
//                                callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//
//                            }
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                            callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//
//                        }
//                    }
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//
//                        callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//
//                    }
//                });
//            } catch (Exception e) {
//                callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//
//            }
//        }
//    }
//
//
//    // ==========  animation ============
//
//    private void AnimatefilterPolylineData(String type,LatLng pastLatLong, LatLng currentLatLong,LatLng driverLatLng,LatLng source, LatLng destination,Boolean isZoomPerform){
//        Log.e("AnimatefilterPolylineData",type);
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
//                    callGoogleDirection(linePosition,modify, "6",pastLatLong, currentLatLong,driverLatLng,source,destination,isZoomPerform);
//                } else if (mapName.equalsIgnoreCase("OPENSTREET")) {
//                    callOpenStreetAnimatePolyline(linePosition,modify, "6",pastLatLong, currentLatLong,driverLatLng,source,destination,isZoomPerform);
//                }else if (mapName.equalsIgnoreCase("SELFSERVER")) {
//                    //Self_URL
//                    callSelfDirection(linePosition,modify, "6",pastLatLong, currentLatLong,driverLatLng,source,destination,isZoomPerform);
//                }
//            }
//
//        }
//    }
//
//    private void callAnimatePolylineAterFail(int linePosition,ArrayList<MapPriority> modify,String type,LatLng pastLatLong, LatLng currentLatLong,LatLng driverLatLng,LatLng source, LatLng destination,Boolean isZoomPerform ){
//        int updatePosition = linePosition+1;
//        if (updatePosition >=  modify.size()) {
//            System.out.println("Position is greater than the list size.");
//        } else {
//            String mapName = modify.get(updatePosition).getMapName();
//
//            if(mapName.equalsIgnoreCase("GOOGLE")){
//                //aman line
//                callGoogleDirection(updatePosition,modify, "6",pastLatLong, currentLatLong,driverLatLng,source,destination,isZoomPerform);
//            } else if (mapName.equalsIgnoreCase("OPENSTREET")) {
//                callOpenStreetAnimatePolyline(updatePosition,modify, "6",pastLatLong, currentLatLong,driverLatLng,source,destination,isZoomPerform);
//            }else if (mapName.equalsIgnoreCase("SELFSERVER")) {
//                //Self_URL
//                callSelfDirection(updatePosition, modify, "6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform);
//            }
//        }
//    }
//
//    private void callOpenStreetAnimatePolyline(int linePosition,ArrayList<MapPriority> modify ,String type,LatLng pastLatLong, LatLng currentLatLong,LatLng driverLatLng,LatLng source, LatLng destination,Boolean isZoomPerform) {
//
//        Log.e("typetypetype",driverLatLng.latitude+"");
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                clearOtherMarkers();
//                //clearCustomerMarkers();
//                if(currentStatus == EngagementStatus.ACCEPTED.getOrdinal()){
//                    addCustomerMarker(addCustomerPointA(mMap,source),"acceptedSource");
//                }else if(currentStatus == EngagementStatus.RIDE_ON_RIDE.getOrdinal()){
//                    addCustomerMarker(addCustomerPointA(mMap,source),"acceptedSource");
//                }else if(currentStatus == EngagementStatus.ARRIVED.getOrdinal()){
//                    addCustomerMarker(addCustomerPointAArrived(mMap,source),"arrivedSource");
//                    addCustomerMarker(addCustomerPointBArrived(mMap,destination),"arrivedDestination");
//                }else{
//                    // addCustomerMarker(addCustomerPointA(mMap,source));
//                    addCustomerMarker(addCustomerPointB(mMap,destination),"destination");
//                }
//                String polySourceLatitude = "";
//                String polySourceLongitude = "";
//                String polyDestinationLatitude = "";
//                String polyDestinationLongitude = "";
//
//                if(currentStatus == EngagementStatus.ACCEPTED.getOrdinal()){
//                    polySourceLatitude = driverLatLng.latitude+"";
//                    polySourceLongitude = driverLatLng.longitude+"";
//                    polyDestinationLatitude = source.latitude+"";
//                    polyDestinationLongitude = source.longitude+"";
//                }else if(currentStatus == EngagementStatus.STARTED.getOrdinal()){
//                    polySourceLatitude = driverLatLng.latitude+"";
//                    polySourceLongitude = driverLatLng.longitude+"";
//                    polyDestinationLatitude = destination.latitude+"";
//                    polyDestinationLongitude = destination.longitude+"";
//                }
//                else{
//                    polySourceLatitude = source.latitude+"";
//                    polySourceLongitude = source.longitude+"";
//                    polyDestinationLatitude = destination.latitude+"";
//                    polyDestinationLongitude = destination.longitude+"";
//                }
//                Log.i("polySourceLatlong", "" + driverLatLng.latitude+","+driverLatLng.longitude  +"-"+polyDestinationLatitude+","+polyDestinationLongitude);
//                Log.i("polyDestinationLatlong", "" + polyDestinationLatitude+","+polyDestinationLongitude);
//
//                ApiInterface apiInterface = ApiClient.getOpenStreetPolylineClient().create(ApiInterface.class);
//                String local = LocaleHelper.getLanguage(MyApplication.getInstance());
//
//                Call<JsonObject> resultCall = apiInterface.createPolyLine(polySourceLongitude,
//                        polySourceLatitude,
//                        polyDestinationLongitude,polyDestinationLatitude,
//                        "false", "polyline", "true" );
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try{
//                            if(response.code() == 400){
//                                JSONObject mObj = new JSONObject(response.errorBody().string());
//                                if(mObj.getString("code").equals("NoRoute")){
//                                    Toast.makeText(mContext, mObj.getString("code"), Toast.LENGTH_SHORT).show();
//                                }else{
//                                    Toast.makeText(mContext, response.errorBody().string(), Toast.LENGTH_SHORT).show();
//                                }
//
//                                callAnimatePolylineAterFail(linePosition,modify,"6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform);
//
//
//                            }else{
//                                JSONObject mObj = new JSONObject(response.body().toString());
//                                JSONArray mArray = mObj.getJSONArray("routes");
//                                JSONObject routes = mArray.getJSONObject(0);
//
//                                List<LatLng> mLatLongListForPolyline = Utils.getLatLngListFromOSM(response.body().toString());
//
//                                //  if(currentStatus != EngagementStatus.ARRIVED.getOrdinal()){
//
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
//                                                if(currentStatus == 2){
//                                                    pathToDropLocationPolylineOptions.color(ContextCompat.getColor(mContext, R.color.dark_blue))
//                                                            .geodesic(true).zIndex(0);
//                                                }else{
//                                                    pathToDropLocationPolylineOptions.color(ContextCompat.getColor(mContext, R.color.blue_new))
//                                                            .geodesic(true).zIndex(0);
//                                                }
//
//                                                pathToDropLocationPolylineOptions.width(10);
//
//
//                                                for (int z = 0; z < mLatLongListForPolyline.size(); z++) {
//                                                    pathToDropLocationPolylineOptions.add(mLatLongListForPolyline.get(z));
//                                                }
//
//                                                if (pathToDropLocationPolyline != null) {
//                                                    pathToDropLocationPolyline.remove();
//                                                }
//
//                                                pathToDropLocationPolyline = mMap.addPolyline(pathToDropLocationPolylineOptions);
//
//
//                                                if(isZoomPerform) {
//
//                                                    LatLngBounds.Builder builder = new LatLngBounds.Builder();
//                                                    builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
//
//                                                    int bottom = (int) (screenHeight / 100.0f) * 8;
//                                                    int top = (int) (screenHeight / 100.0f) * 25;
//                                                    int padding = (int) (screenHeight / 100.0f) * 15;
//
//                                                    //  mMap.setPadding(10, 0, 0, 400);
//                                                    Log.e("Google-Animater", "15");
//                                                    mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), padding), 800, null);
//
////                                                        LatLngBounds.Builder builder = new LatLngBounds.Builder();
////                                                        //builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
////                                                        Log.i("polyLineAman", "" + mLatLongListForPolyline.get(0));
////                                                        int bottom = 650;
////                                                        mMap.setPadding(150, 150, 150, bottom);
////                                                        Log.e("Google-Animater", "11");
////                                                        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 80), 300, null);
//                                                }
//                                            } catch (Exception e) {
//                                                e.printStackTrace();
//                                                callAnimatePolylineAterFail(linePosition,modify,"6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform);
//                                            }
//                                        }
//                                    });
//                                }else {
//                                    callAnimatePolylineAterFail(linePosition,modify,"6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform);
//                                }
//
//                                // }
//
//                            }
//                        }catch (Exception e){
//                            e.printStackTrace();
//                            callAnimatePolylineAterFail(linePosition,modify,"6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform);
//                        }
//                    }
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        addTextToTextView("API Failure Polyline: "+t.getMessage());
//                        callAnimatePolylineAterFail(linePosition,modify,"6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform);
//                    }
//                });
//            }
//            catch (Exception e) {
//                e.printStackTrace();
//                callAnimatePolylineAterFail(linePosition,modify,"6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform);
//
//            }
//        }
//    }
//
//    private void callGoogleDirection(int linePosition, ArrayList<MapPriority> modify,String type,LatLng pastLatLong, LatLng currentLatLong,LatLng driverLatLng,LatLng source, LatLng destination,Boolean isZoomPerform ) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//
//                clearOtherMarkers();
//                //clearCustomerMarkers();
//                if(currentStatus == EngagementStatus.ACCEPTED.getOrdinal()){
//                    addCustomerMarker(addCustomerPointA(mMap,source),"acceptedSource");
//                }else if(currentStatus == EngagementStatus.RIDE_ON_RIDE.getOrdinal()){
//                    addCustomerMarker(addCustomerPointA(mMap,source),"acceptedSource");
//                }else if(currentStatus == EngagementStatus.ARRIVED.getOrdinal()){
//                    addCustomerMarker(addCustomerPointAArrived(mMap,source),"arrivedSource");
//                    addCustomerMarker(addCustomerPointBArrived(mMap,destination),"arrivedDestination");
//                }else{
//                    // addCustomerMarker(addCustomerPointA(mMap,source));
//                    addCustomerMarker(addCustomerPointB(mMap,destination),"destination");
//                }
//                String polySourceLatitude = "";
//                String polySourceLongitude = "";
//                String polyDestinationLatitude = "";
//                String polyDestinationLongitude = "";
//
//                if(currentStatus == EngagementStatus.ACCEPTED.getOrdinal()){
//                    polySourceLatitude = driverLatLng.latitude+"";
//                    polySourceLongitude = driverLatLng.longitude+"";
//                    polyDestinationLatitude = source.latitude+"";
//                    polyDestinationLongitude = source.longitude+"";
//                }else if(currentStatus == EngagementStatus.STARTED.getOrdinal()){
//                    polySourceLatitude = driverLatLng.latitude+"";
//                    polySourceLongitude = driverLatLng.longitude+"";
//                    polyDestinationLatitude = destination.latitude+"";
//                    polyDestinationLongitude = destination.longitude+"";
//                }
//                else{
//                    polySourceLatitude = source.latitude+"";
//                    polySourceLongitude = source.longitude+"";
//                    polyDestinationLatitude = destination.latitude+"";
//                    polyDestinationLongitude = destination.longitude+"";
//                }
//                Log.i("polySourceLatlong", "" + driverLatLng.latitude+","+driverLatLng.longitude  +"-"+polyDestinationLatitude+","+polyDestinationLongitude);
//                Log.i("polyDestinationLatlong", "" + polyDestinationLatitude+","+polyDestinationLongitude);
//
//                String google_key =  Preferences.get(mContext, Preferences.KEY_GOOGLE_MAP_KEY);
//                String urlTopass = makeURL(google_key,Double.parseDouble(polySourceLatitude),Double.parseDouble(polySourceLongitude),Double.parseDouble(polyDestinationLatitude),
//                        Double.parseDouble(polyDestinationLongitude));
//
//                ApiInterface apiInterface = ApiClient.getGoogleClient().create(ApiInterface.class);
//
//                Call<JsonObject> resultCall = apiInterface.getGoogleDirection(urlTopass);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//
//                            if (response.code() == 400) {
//                                JSONObject mObj = new JSONObject(response.errorBody().string());
//                                if (mObj.getString("code").equals("NoRoute")) {
//                                    Toast.makeText(mContext, response.errorBody().string(), Toast.LENGTH_SHORT).show();
//                                }
//                                //for polyline
//                                callAnimatePolylineAterFail(linePosition,modify,"6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform);
//                            } else {
//                                try {
//                                    // Tranform the string into a json object
//                                    final JSONObject json = new JSONObject(response.body().toString());
//                                    JSONArray routeArray = json.getJSONArray("routes");
//                                    if (routeArray.length()>0){
//                                        JSONObject routes = routeArray.getJSONObject(0);
//                                        JSONObject overviewPolylines = routes
//                                                .getJSONObject("overview_polyline");
//                                        String encodedString = overviewPolylines.getString("points");
//                                        // List<LatLng> list = decodePoly(encodedString);
//                                        List<LatLng> mLatLongListForPolyline = decodePoly(encodedString);
//                                        if (mLatLongListForPolyline.size() > 0) {
//                                            runOnUiThread(new Runnable() {
//
//                                                @Override
//                                                public void run() {
//
//                                                    try {
//                                                        if (pathToDropLocationPolyline != null) {
//                                                            pathToDropLocationPolyline.remove();
//                                                        }
//                                                        pathToDropLocationPolylineOptions = new PolylineOptions();
//
//                                                        if (currentStatus == 2) {
//                                                            pathToDropLocationPolylineOptions.color(ContextCompat.getColor(mContext, R.color.dark_blue))
//                                                                    .geodesic(true).zIndex(0);
//                                                        } else {
//                                                            pathToDropLocationPolylineOptions.color(ContextCompat.getColor(mContext, R.color.blue_new))
//                                                                    .geodesic(true).zIndex(0);
//                                                        }
//
//                                                        pathToDropLocationPolylineOptions.width(10);
//
//
//                                                        for (int z = 0; z < mLatLongListForPolyline.size(); z++) {
//                                                            pathToDropLocationPolylineOptions.add(mLatLongListForPolyline.get(z));
//                                                        }
//
//                                                        if (pathToDropLocationPolyline != null) {
//                                                            pathToDropLocationPolyline.remove();
//                                                        }
//
//                                                        pathToDropLocationPolyline = mMap.addPolyline(pathToDropLocationPolylineOptions);
//
//
//                                                        if (isZoomPerform) {
//
//                                                            LatLngBounds.Builder builder = new LatLngBounds.Builder();
//                                                            builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
//
//                                                            int bottom = (int) (screenHeight / 100.0f) * 8;
//                                                            int top = (int) (screenHeight / 100.0f) * 25;
//                                                            int padding = (int) (screenHeight / 100.0f) * 15;
//
//                                                            //  mMap.setPadding(10, 0, 0, 400);
//                                                            Log.e("Google-Animater", "15");
//                                                            mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), padding), 800, null);
//
////                                                        LatLngBounds.Builder builder = new LatLngBounds.Builder();
////                                                        //builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
////                                                        Log.i("polyLineAman", "" + mLatLongListForPolyline.get(0));
////                                                        int bottom = 650;
////                                                        mMap.setPadding(150, 150, 150, bottom);
////                                                        Log.e("Google-Animater", "11");
////                                                        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 80), 300, null);
//                                                        }
//                                                    } catch (Exception e) {
//                                                        e.printStackTrace();
//                                                    }
//                                                }
//                                            });
//                                        } else {
//                                            //for polyline
//                                            callAnimatePolylineAterFail(linePosition, modify, "6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform);
//                                        }
//                                    }else {
//                                        callAnimatePolylineAterFail(linePosition, modify, "6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform);
//                                    }
//
//                                } catch (Exception e) {
//                                    e.printStackTrace();
//                                    //for polyline
//                                    callAnimatePolylineAterFail(linePosition,modify,"6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform);
//                                }
//                            }
//
//
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    }
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        //for polyline
//                        callAnimatePolylineAterFail(linePosition,modify,"6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform);
//                    }
//                });
//            } catch (Exception e) {
//                callAnimatePolylineAterFail(linePosition,modify,"6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform);
//
//            }
//        }
//    }
//
//    private void callSelfDirection(int linePosition,ArrayList<MapPriority> modify,String type,LatLng pastLatLong, LatLng currentLatLong,LatLng driverLatLng,LatLng source, LatLng destination,Boolean isZoomPerform) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                clearOtherMarkers();
//                //clearCustomerMarkers();
//                if(currentStatus == EngagementStatus.ACCEPTED.getOrdinal()){
//                    addCustomerMarker(addCustomerPointA(mMap,source),"acceptedSource");
//                }else if(currentStatus == EngagementStatus.RIDE_ON_RIDE.getOrdinal()){
//                    addCustomerMarker(addCustomerPointA(mMap,source),"acceptedSource");
//                }else if(currentStatus == EngagementStatus.ARRIVED.getOrdinal()){
//                    addCustomerMarker(addCustomerPointAArrived(mMap,source),"arrivedSource");
//                    addCustomerMarker(addCustomerPointBArrived(mMap,destination),"arrivedDestination");
//                }else{
//                    // addCustomerMarker(addCustomerPointA(mMap,source));
//                    addCustomerMarker(addCustomerPointB(mMap,destination),"destination");
//                }
//                String polySourceLatitude = "";
//                String polySourceLongitude = "";
//                String polyDestinationLatitude = "";
//                String polyDestinationLongitude = "";
//
//                if(currentStatus == EngagementStatus.ACCEPTED.getOrdinal()){
//                    polySourceLatitude = driverLatLng.latitude+"";
//                    polySourceLongitude = driverLatLng.longitude+"";
//                    polyDestinationLatitude = source.latitude+"";
//                    polyDestinationLongitude = source.longitude+"";
//                }else if(currentStatus == EngagementStatus.STARTED.getOrdinal()){
//                    polySourceLatitude = driverLatLng.latitude+"";
//                    polySourceLongitude = driverLatLng.longitude+"";
//                    polyDestinationLatitude = destination.latitude+"";
//                    polyDestinationLongitude = destination.longitude+"";
//                }
//                else{
//                    polySourceLatitude = source.latitude+"";
//                    polySourceLongitude = source.longitude+"";
//                    polyDestinationLatitude = destination.latitude+"";
//                    polyDestinationLongitude = destination.longitude+"";
//                }
//                Log.i("polySourceLatlong", "" + driverLatLng.latitude+","+driverLatLng.longitude  +"-"+polyDestinationLatitude+","+polyDestinationLongitude);
//                Log.i("polyDestinationLatlong", "" + polyDestinationLatitude+","+polyDestinationLongitude);
//
//                String selfServerUrl = modify.get(linePosition).getInfo().getUrl();
//                String urlTopass = makeURLForSelf(selfServerUrl,Double.parseDouble(polySourceLatitude),Double.parseDouble(polySourceLongitude),Double.parseDouble(polyDestinationLatitude),
//                        Double.parseDouble(polyDestinationLongitude));
//
//
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//                Call<JsonObject> resultCall = apiInterface.getGoogleDirection(urlTopass);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//                            Gson gsons = new Gson();
//                            String successResponses = gsons.toJson(response.body());
//                            Log.e("SelfServer", successResponses);
//                            if (response.code() == 400) {
//                                //for polyline
//                                callAnimatePolylineAterFail(linePosition,modify,"6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform);
//                            } else  if (response.code() == 200){
//                                try {
//                                    JSONObject jsonObject = new JSONObject(response.body().toString());
//                                    if (jsonObject.has("features")) {
//                                        JSONArray featuresArray = jsonObject.getJSONArray("features");
//                                        if (featuresArray.length() > 0) {
//                                            List<LatLng> mLatLongListForPolyline = extractLatLngFromSelfServer(response.body().toString());
//                                            if (mLatLongListForPolyline.size() > 0) {
//                                                runOnUiThread(new Runnable() {
//
//                                                    @Override
//                                                    public void run() {
//
//                                                        try {
//                                                            if(pathToDropLocationPolyline != null){
//                                                                pathToDropLocationPolyline.remove();
//                                                            }
//                                                            pathToDropLocationPolylineOptions = new PolylineOptions();
//
//                                                            if(currentStatus == 2){
//                                                                pathToDropLocationPolylineOptions.color(ContextCompat.getColor(mContext, R.color.dark_blue))
//                                                                        .geodesic(true).zIndex(0);
//                                                            }else{
//                                                                pathToDropLocationPolylineOptions.color(ContextCompat.getColor(mContext, R.color.blue_new))
//                                                                        .geodesic(true).zIndex(0);
//                                                            }
//
//                                                            pathToDropLocationPolylineOptions.width(10);
//
//
//                                                            for (int z = 0; z < mLatLongListForPolyline.size(); z++) {
//                                                                pathToDropLocationPolylineOptions.add(mLatLongListForPolyline.get(z));
//                                                            }
//
//                                                            if (pathToDropLocationPolyline != null) {
//                                                                pathToDropLocationPolyline.remove();
//                                                            }
//
//                                                            pathToDropLocationPolyline = mMap.addPolyline(pathToDropLocationPolylineOptions);
//
//
//                                                            if(isZoomPerform) {
//
//                                                                LatLngBounds.Builder builder = new LatLngBounds.Builder();
//                                                                builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
//
//                                                                int bottom = (int) (screenHeight / 100.0f) * 8;
//                                                                int top = (int) (screenHeight / 100.0f) * 25;
//                                                                int padding = (int) (screenHeight / 100.0f) * 15;
//
//                                                                //  mMap.setPadding(10, 0, 0, 400);
//                                                                Log.e("Google-Animater", "15");
//                                                                mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), padding), 800, null);
//
////                                                        LatLngBounds.Builder builder = new LatLngBounds.Builder();
////                                                        //builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
////                                                        Log.i("polyLineAman", "" + mLatLongListForPolyline.get(0));
////                                                        int bottom = 650;
////                                                        mMap.setPadding(150, 150, 150, bottom);
////                                                        Log.e("Google-Animater", "11");
////                                                        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 80), 300, null);
//                                                            }
//                                                        } catch (Exception e) {
//                                                            e.printStackTrace();
//                                                        }
//                                                    }
//                                                });
//                                            }
//                                            else {
//                                                //for polyline
//                                                callAnimatePolylineAterFail(linePosition,modify,"6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform);
//                                            }
//
//                                        } else {
//                                            //for polyline
//                                            callAnimatePolylineAterFail(linePosition,modify,"6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform);
//                                        }
//                                    }
//                                    else {
//                                        //for polyline
//                                        callAnimatePolylineAterFail(linePosition,modify,"6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform);
//                                    }
//                                } catch (Exception e) {
//                                    e.printStackTrace();
//                                    //for polyline
//                                    callAnimatePolylineAterFail(linePosition,modify,"6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform);
//                                }
//                            }else {
//                                //for polyline
//                                callAnimatePolylineAterFail(linePosition,modify,"6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform);
//                            }
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                            //for polyline
//                            callAnimatePolylineAterFail(linePosition,modify,"6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform);
//                        }
//                    }
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        callAnimatePolylineAterFail(linePosition,modify,"6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform);
//
//                    }
//                });
//            } catch (Exception e) {
//                callAnimatePolylineAterFail(linePosition,modify,"6", pastLatLong, currentLatLong, driverLatLng, source, destination, isZoomPerform);
//
//            }
//        }
//    }
//
//    // ======== Multi Color Polyline
//
//    private void filterMultiColorPolylineData(String type,LatLng driverLatLng,LatLng source, LatLng destination,Boolean isZoomPerform){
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
//                callApiOpenStreetMultiColorPolyline(linePosition,modify,  type,driverLatLng, source,destination,isZoomPerform);
//
//
//                /*if(mapName.equalsIgnoreCase("GOOGLE")){
//                    //aman line
//                    callGoogleDirectionMultiColor(linePosition,modify, type,driverLatLng, source,destination,isZoomPerform);
//                } else if (mapName.equalsIgnoreCase("OPENSTREET")) {
//                    callApiOpenStreetMultiColorPolyline(linePosition,modify,  type,driverLatLng, source,destination,isZoomPerform);
//                }else if (mapName.equalsIgnoreCase("SELFSERVER")) {
//                    //Self_URL
//                    callSelfDirectionMultiColor(linePosition,modify,  type,driverLatLng, source,destination,isZoomPerform);
//                }*/
//            }
//        }
//    }
//
//
//    private void callApiOpenStreetMultiColorPolyline(int linePosition,ArrayList<MapPriority> modify,String type,LatLng driverLatLng,LatLng source, LatLng destination,Boolean isZoomPerform) {
//        Log.e("typetypetype",isZoomPerform+"");
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//
//                clearCustomerMarkers();
//                if(currentStatus == EngagementStatus.ACCEPTED.getOrdinal()){
//                    addCustomerMarker(addCustomerPointA(mMap,source),"acceptedSource");
//                }else if(currentStatus == EngagementStatus.RIDE_ON_RIDE.getOrdinal()){
//                    addCustomerMarker(addCustomerPointA(mMap,source),"acceptedSource");
//                }else if(currentStatus == EngagementStatus.ARRIVED.getOrdinal()){
//                    addCustomerMarker(addCustomerPointA(mMap,source),"arrivedSource");
//                    addCustomerMarker(addCustomerPointB(mMap,destination),"arrivedDestination");
//                }else{
//                    // addCustomerMarker(addCustomerPointA(mMap,source));
//                    addCustomerMarker(addCustomerPointB(mMap,destination),"destination");
//                }
//                if(!isZoomPerform){
//                    driverLocationMarker  = getAssignedDriverCarMarkerOptions("1183",moveCarCurrentSource);
//                    addCustomerMarker(driverLocationMarker,"driverMarker");
//                }else{
//                    driverLocationMarker  = getAssignedDriverCarMarkerOptions("1186",driverLatLng);
//                    addCustomerMarker(driverLocationMarker,"driverMarker");
//                }
//                Location prevLoc = new Location("service Provider");
//                prevLoc.setLatitude(destination.latitude);
//                prevLoc.setLongitude(destination.longitude);
//                Log.i("newDest", "" + prevLoc.toString());
//                Location newLoc = new Location("service Provider");
//                newLoc.setLatitude(source.latitude);
//                newLoc.setLongitude(source.longitude);
//                Log.i("newSource", "" + newLoc.toString());
//
//                float rotation = prevLoc.bearingTo(newLoc);
//                driverLocationMarker.setRotation(rotation);
//
//                String polySourceLatitude = "";
//                String polySourceLongitude = "";
//                String polyDestinationLatitude = "";
//                String polyDestinationLongitude = "";
//
//                if(currentStatus == EngagementStatus.ACCEPTED.getOrdinal()){
//                    polySourceLatitude = driverLatLng.latitude+"";
//                    polySourceLongitude = driverLatLng.longitude+"";
//                    polyDestinationLatitude = source.latitude+"";
//                    polyDestinationLongitude = source.longitude+"";
//                }else if(currentStatus == EngagementStatus.STARTED.getOrdinal()){
//                    polySourceLatitude = driverLatLng.latitude+"";
//                    polySourceLongitude = driverLatLng.longitude+"";
//                    polyDestinationLatitude = destination.latitude+"";
//                    polyDestinationLongitude = destination.longitude+"";
//                }
//                else{
//                    polySourceLatitude = driverLatLng.latitude+"";
//                    polySourceLongitude = driverLatLng.longitude+"";
//                    polyDestinationLatitude = destination.latitude+"";
//                    polyDestinationLongitude = destination.longitude+"";
//                }
//                Log.i("polySourceLatlong", "" + driverLatLng.latitude+","+driverLatLng.longitude  +"-"+polyDestinationLatitude+","+polyDestinationLongitude);
//                Log.i("polyDestinationLatlong", "" + polyDestinationLatitude+","+polyDestinationLongitude);
//
//
//                Log.i("polySourceLatlong", "" + driverLatLng.latitude+","+driverLatLng.longitude  +"-"+polyDestinationLatitude+","+polyDestinationLongitude);
//                Log.i("polyDestinationLatlong", "" + polyDestinationLatitude+","+polyDestinationLongitude);
//
//
//                Log.i("MULTICOLOR===1", "" + polySourceLatitude+","+polySourceLongitude);
//                Log.i("MULTICOLOR===1", "" + polyDestinationLongitude+","+polyDestinationLatitude);
//
//
//                ApiInterface apiInterface = ApiClient.getOpenStreetPolylineClient().create(ApiInterface.class);
//
//                Call<JsonObject> resultCall = apiInterface.createPolyLine(polySourceLongitude,
//                        polySourceLatitude,
//                        polyDestinationLongitude,polyDestinationLatitude,
//                        "false", "polyline", "true" );
//
//                /*Call<JsonObject> resultCall = apiInterface.createPolyLine("75.8577",
//                        "22.7196",
//                        "76.0534","22.9676",
//                        "false", "polyline", "true" );*/
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//
//                        try{
//                            if(response.code() == 400){
//                                JSONObject mObj = new JSONObject(response.errorBody().string());
//                                if(mObj.getString("code").equals("NoRoute")){
//                                    Toast.makeText(mContext, mObj.getString("code"), Toast.LENGTH_SHORT).show();
//                                }else{
//                                    Toast.makeText(mContext, response.errorBody().string(), Toast.LENGTH_SHORT).show();
//                                }
//                                callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//
//                            }else{
//                                JSONObject mObj = new JSONObject(response.body().toString());
//                                JSONArray mArray = mObj.getJSONArray("routes");
//                                JSONObject routes = mArray.getJSONObject(0);
//                                List<LatLng> mLatLongListForPolyline = Utils.getLatLngListFromOSM(response.body().toString());
//                                if (mLatLongListForPolyline.size() > 0) {
//                                    runOnUiThread(new Runnable() {
//                                        @Override
//                                        public void run() {
//
//                                            try {
//                                                if(pathToDropLocationPolyline != null){
//                                                    pathToDropLocationPolyline.remove();
//                                                }
//                                                PolylineOptions pathToDropLocationPolylineOptions = new PolylineOptions();
//                                                pathToDropLocationPolylineOptions.color(ContextCompat.getColor(mContext, R.color.dark_blue));
//                                                pathToDropLocationPolylineOptions.width(10);
//
//
//                                                for (int z = 0; z < mLatLongListForPolyline.size(); z++) {
//                                                    pathToDropLocationPolylineOptions.add(mLatLongListForPolyline.get(z));
//                                                }
//
//                                                mMap.addPolyline(pathToDropLocationPolylineOptions);
//
//                                                Log.i("MULTICOLOR===2", "" + destination.latitude+","+destination.longitude);
//                                                Log.i("MULTICOLOR===2", "" + sourceLongitude+","+sourceLatitude);
//
//
//
//                                                Call<JsonObject> resultCall2 = apiInterface.createPolyLine(destination.longitude+"",
//                                                        destination.latitude+"",
//                                                        sourceLongitude+"",sourceLatitude+"",
//                                                        "false", "polyline", "true" );
//
//                                                /*Call<JsonObject> resultCall2 = apiInterface.createPolyLine( "76.0534",
//                                                        "22.9676",
//                                                        "75.7885","23.1765",
//                                                        "false", "polyline", "true" );*/
//                                                resultCall2.enqueue(new Callback<JsonObject>() {
//                                                    @Override
//                                                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                                                        try{
//                                                            JSONObject mObj = new JSONObject(response.body().toString());
//                                                            JSONArray mArray = mObj.getJSONArray("routes");
//                                                            List<LatLng> mLatLongListForPolyline2 = Utils.getLatLngListFromOSM(response.body().toString());
//                                                            if (mLatLongListForPolyline2.size() > 0) {
//                                                                runOnUiThread(new Runnable() {
//                                                                    @Override
//                                                                    public void run() {
//                                                                        try {
//                                                                            PolylineOptions pathToDropLocationPolylineOptions2 = new PolylineOptions();
//                                                                            pathToDropLocationPolylineOptions2.color(ContextCompat.getColor(mContext, R.color.blue_bg));
//                                                                            pathToDropLocationPolylineOptions2.width(10);
//                                                                            for (int l = 0; l < mLatLongListForPolyline2.size(); l++) {
//                                                                                pathToDropLocationPolylineOptions2.add(mLatLongListForPolyline2.get(l));
//                                                                            }
//                                                                            mMap.addPolyline(pathToDropLocationPolylineOptions2);
//
//                                                                        } catch (Exception e) {
//                                                                            e.printStackTrace();
//                                                                        }
//                                                                    }
//                                                                });
//                                                            }
//                                                        }catch (Exception e){
//                                                            e.printStackTrace();
//                                                        }
//                                                    }
//                                                    @Override
//                                                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                                                        addTextToTextView("API Failure Polyline: "+t.getMessage());
//                                                        callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//
//                                                    }
//                                                });
//
//
//
//                                                if(isZoomPerform) {
//
//                                                    LatLngBounds.Builder builder = new LatLngBounds.Builder();
//                                                    builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
//
//                                                    int padding = (int) (screenHeight / 100.0f) * 15;
//                                                    Log.e("Google-Animater", "12");
//                                                    mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), padding), 1000, null);
//                                                }
//                                            } catch (Exception e) {
//                                                e.printStackTrace();
//                                                callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//
//                                            }
//                                        }
//                                    });
//                                }
//
//                                else{
//                                    callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//                                }
//
//                                // }
//
//                            }
//                        }catch (Exception e){
//                            e.printStackTrace();
//                            callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//
//                        }
//                    }
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        addTextToTextView("API Failure Polyline: "+t.getMessage());
//                        callPolylineAterFail(linePosition,modify,type,driverLatLng,source,destination,isZoomPerform);
//                    }
//                });
//            }
//            catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    TimerTask driverTimerTaskETA;
//    Timer timerDriver;
//    public  void startTimerForLookingDriver(){
//        Log.e("startTimerForLookingDriver===","calling");
//        progressLine.setMax(40);
//        timerDriver = new Timer();
//        driverTimerTaskETA =  new TimerTask() {
//            @Override
//            public void run() {
//                int finalProgress = sessionTimer - 1;
//                sessionTimer =  finalProgress;
//                progressLine.setProgress(sessionTimer);
//                Log.e("ssddsfdfds",finalProgress+"");
//                if(finalProgress < 0){
//                    callCancelRequest("TIMER_END");
//                    cancelDriverTimer();
//                    runOnUiThread(new Runnable() {
//                        public void run() {
//                            if(!isFinishing())
//                                dialogLookingDriverTimeout();
//                        }
//                    });
//                }
//            }
//        };
//
//        timerDriver.scheduleAtFixedRate(driverTimerTaskETA, 1000, 1000);
//    }
//
//    public void  cancelDriverTimer(){
//        if (timerDriver != null) {
//            timerDriver.cancel();
//            timerDriver.purge();
//            timerDriver = null;
//        }
//        if (driverTimerTaskETA != null) {
//            driverTimerTaskETA.cancel();
//            driverTimerTaskETA = null;
//        }
//    }
//
//    private void dialogLookingDriverTimeout() {
//        com.inride.client.presentation.composables.DialogBridge.showTimeoutDialog(this, new Runnable() {
//            @Override
//            public void run() {
//                new Handler().postDelayed(new Runnable() {
//                    @Override
//                    public void run() {
//                        Intent intent = new Intent(mContext, HomeActivityNew.class);
//                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                        startActivity(intent);
//                        finish();
//                    }
//                }, 2500);
//            }
//        });
//
//
//
//    }
//
//    public void callCancelRequest(String mType) {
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
//                params.put("session_id", sessionid + "");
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
//                        Preferences.save(mContext,Preferences.LAST_SESSION_DATA,"");
//                        JSONObject jObj = null;
//                        try {
//                            if(response != null && response.body() != null){
//                                jObj = new JSONObject(response.body().toString());
//                                int flag = jObj.getInt("flag");
//
//                                if(flag==ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                        flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
//                                    Utils.logoutUser(mContext, ArrvingDriverActivityNew.this);
//                                }
//                                else if(jObj.getInt("flag")== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
//
//                                    if (!isDialodShow()){
//                                        somethingWentWrongDialog();
//                                    }
//                                }else{
//                                    if(mType.equals("BUTTON_CLICK")){
//                                        Intent intent = new Intent(mContext, HomeActivityNew.class);
//                                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                                        startActivity(intent);
//                                        finish();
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
//    private void callApiLoginAccessToken(Context mContext,String type) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                Utils.hideKeyboard(this);
//                // DialogPopup.showLoadingDialog(activity, getString(R.string.loading));
//                HashMap<String, String> params = new HashMap<>();
//                String lat = Preferences.get(this, Preferences.KEY_LATITUDE);
//                String longt = Preferences.get(this, Preferences.KEY_LONGITUDE);
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("device_name", MyApplication.getInstance().deviceName());
//                params.put("os_version", MyApplication.getInstance().osVersion());
//                params.put("country", MyApplication.getInstance().country());
//                params.put("latitude", "" + lat);
//                params.put("longitude", "" + longt);
//                // params.put("client_id", Config.getAutosClientId());
//                params.put("login_type", "0");
//                params.put("device_token", Preferences.get(mContext,Preferences.KEY_DEVICE_TOKEN));
//
//                //   params.put("reg_wallet_type", String.valueOf(linkedWallet));
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("OTPparams", "" + new JSONObject(params));
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                Call<VerifyOTPResponse> resultCall = apiInterface.loginUsingAccessToken(params);
//                resultCall.enqueue(new Callback<VerifyOTPResponse>() {
//                    @Override
//                    public void onResponse(Call<VerifyOTPResponse> call, Response<VerifyOTPResponse> response) {
//
//                        if (response.code() == 401 || response.code() == 101) {
//                            logoutUser();
//                        } else if (response.code() == 500 || response.code() == 502) {
//                            somethingWentWrongDialog();
//                        } else {
//                            if(response.body().getFlag() != null) {
//                                if (ApiResponseFlags.SUCCESS_FLAG.getOrdinal() == response.body().getFlag()) {
//                                    sessionid = "";   // For managing driver eta timer
//                                    bottomSheetBehavior.setDraggable(true);
//                                    tvCancelRide.setText(mContext.getResources().getString(R.string.cancel_ride));
//                                    Gson gson = new Gson();
//                                    String successResponse = gson.toJson(response.body());
//                                    Log.i("ResponseLogin - ", successResponse);
//
//                                    if(Preferences.get(mContext,Preferences.ENCRYPTION_URLS).contains("login_using_access_token")){
//                                        String decryptedData = EncryptionUtils.decrypt(response.body().getEncryptedData());
//                                        Datum mDataResponse = gson.fromJson(decryptedData, Datum.class);
//                                        response.body().setData(mDataResponse);
//                                    }
//
//
//                                    if(response.body().getData().getLocale() != null && !response.body().getData().getLocale().equals("")){
//                                        Preferences.save(mContext, Preferences.KEY_LANGUAGE, response.body().getData().getLocale());
//                                    }else{
//                                        String current_deviceLanguage  = "";
//                                        if(Preferences.get(mContext, Preferences.KEY_LANGUAGE).equals("")){
//                                            current_deviceLanguage = LocaleHelper.getLanguage(MyApplication.getInstance());
//                                        }else{
//                                            current_deviceLanguage = Preferences.get(mContext, Preferences.KEY_LANGUAGE);
//                                        }
//                                        Preferences.save(mContext, Preferences.KEY_LANGUAGE, current_deviceLanguage);
//                                    }
//
//                                    ChangeLang();
//
//                                    if (response.body().getData().getMapPriority() != null) {
//                                        ArrayList<MapPriority> mapPriorities = new ArrayList<>();
//                                        mapPriorities = (ArrayList<MapPriority>) response.body().getData().getMapPriority();
//                                        Gson gsonMap = new Gson();
//                                        String mapPrioritiesJson = gsonMap.toJson(mapPriorities);
//                                        Log.i("mapPrioritiesJson-", mapPrioritiesJson);
//                                        Preferences.save(mContext, Preferences.KEY_MAP_SEQUANCE, mapPrioritiesJson);
//                                    } else {
//                                        Preferences.save(mContext, Preferences.KEY_MAP_SEQUANCE, "");
//                                    }
//
//
//                                    if (response.body().getData().getSession_timer() != null) {
//                                        sessionTimer = response.body().getData().getSession_timer();
//                                    }
//
//                                    Preferences.save(mContext, Preferences.LAST_RIDE_DATA, "");
//                                    Preferences.save(mContext, Preferences.LAST_SESSION_DATA, "");
//                                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "");
//
//                                    if (response.body().getData().getUserCurrentStatus() != null &&
//                                            response.body().getData().getUserCurrentStatus().getFlag() == 132) {
//                                        com.inride.client.domain.models.verifyOTP.LastEngagementInfo lastEngagementInfo = response.body().getData().getUserCurrentStatus().getLastEngagementInfo().get(0);
//                                        String mLastEngagmentData = gson.toJson(lastEngagementInfo);
//
//                                        if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.getStatus() ||
//                                                EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.getStatus() ||
//                                                EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.getStatus() ||
//                                                EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.getStatus()) {
//                                            Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, mLastEngagmentData);
//                                            changeScreenAsPerRideStatus();
//                                        } else {
//                                            Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "");
//                                            new Handler().postDelayed(() -> {
//
//                                                if (response.body().getData().getForceUpdate() != null) {
//                                                    if (response.body().getData().getForceUpdate().getCur_version() != null) {
//                                                        if (response.body().getData().getForceUpdate().getCur_version() == MyApplication.getInstance().appVersion()) {
//                                                            RedirectToHome("1");
//                                                        }
//                                                    } else {
//                                                        RedirectToHome("1");
//                                                    }
//                                                } else {
//                                                    RedirectToHome("1");
//                                                }
//
//                                            }, 1000);
//                                        }
//                                    }
//                                    else if (response.body().getData().getUserCurrentStatus() != null &&
//                                            (response.body().getData().getUserCurrentStatus().getFlag() == 402 ||
//                                                    response.body().getData().getUserCurrentStatus().getFlag() == 105)) {
//
//                                        UserCurrentStatus userCurrentStatus = response.body().getData().getUserCurrentStatus();
//                                        sessionid = userCurrentStatus.getSessionId()+"";
//                                        tvCancelRide.setText(mContext.getResources().getString(R.string.cancel_request));
//                                        tvPickup2.setText(userCurrentStatus.getPickupLocationAddress());
//                                        tvDropLoc.setText(userCurrentStatus.getDropLocationAddress());
//                                        textViewPayAmount.setText(userCurrentStatus.getCurrency()+""+userCurrentStatus.getFinalSettledFare());
//                                        tvRemainingMessage.setText(userCurrentStatus.getPayment_description());
//
//                                        if(userCurrentStatus.getRebooked_after_cancel() == 1){
//                                            rr_card_one.setVisibility(View.GONE);
//                                            rr_card_two_looking.setVisibility(View.VISIBLE);
//                                            bottomSheetBehavior.setDraggable(false);
//                                            bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
//
//                                            rrUpdateFare.setVisibility(View.GONE);
//                                            buttonInrideAudio.setVisibility(View.GONE);
//                                            buttonCallDriver.setVisibility(View.GONE);
//                                            llDropLocationFinal.setVisibility(View.GONE);
//                                            startTimerForLookingDriver();
//                                        }else{
//                                            callCancelRequest("BUTTON_CLICK");
//                                        }
//                                    } else if (response.body().getData().getUserCurrentStatus() != null &&
//                                            response.body().getData().getUserCurrentStatus().getFlag() == 134) {
//
//                                        Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "");
//                                        LastRide lastRide = response.body().getData().getUserCurrentStatus().getLastRide();
//                                        String mLastRideData = gson.toJson(lastRide);
//                                        Preferences.save(mContext, Preferences.LAST_RIDE_DATA, mLastRideData);
//                                        ArrvingDriverActivityNew.cancelETATime();
//                                        Intent intent = new Intent(mContext, RatingScreenActivityNew.class);
//                                        startActivity(intent);
//                                        finishAffinity();
//
//                                    } else {
//                                        Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "");
//                                        new Handler().postDelayed(() -> {
//                                            if (response.body().getData().getForceUpdate() != null) {
//                                                if (response.body().getData().getForceUpdate().getCur_version() != null) {
//                                                    if (response.body().getData().getForceUpdate().getCur_version() == MyApplication.getInstance().appVersion()) {
//                                                        RedirectToHome("1");
//                                                    }
//                                                } else {
//                                                    RedirectToHome("1");
//                                                }
//                                            } else {
//                                                if(type.equals("7")){
//                                                    Intent in = new Intent(mContext, HomeActivityNew.class);
//                                                    in.putExtra("RideCancel","Yes");
//                                                    startActivity(in);
//                                                    finishAffinity();
//                                                }else{
//                                                    RedirectToHome("1");
//                                                }
//                                            }
//                                        }, 1000);
//                                    }
//
//                                }
//                                else if (response.body().getFlag() == 401) {
//                                    logoutUser();
//                                }
//                                else {
//                                    if (response.body().getData().getForceUpdate() != null) {
//                                        if (response.body().getData().getForceUpdate().getCur_version() != null) {
//                                            if (response.body().getData().getForceUpdate().getCur_version() == MyApplication.getInstance().appVersion()) {
//                                                RedirectToHome("2");
//                                            }
//                                        } else {
//                                            RedirectToHome("2");
//                                        }
//                                    } else {
//                                        RedirectToHome("2");
//                                    }
//                                }
//                            }
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<VerifyOTPResponse> call, Throwable t) {
//                        t.printStackTrace();
//                       /* Intent intent = new Intent(mContext, ChooseLoginActivity.class);
//                        intent.putExtra("no_anim", "yes");
//                        mContext.startActivity(intent);
//                        finish();*/
//                    }
//                });
//            } catch (Exception e) {
//                Intent intent = new Intent(mContext, ChooseLoginActivityNew.class);
//                intent.putExtra("no_anim", "yes");
//                mContext.startActivity(intent);
//                finish();
//                e.printStackTrace();
//            }
//        }
//    }
//
//    private void RedirectToHome(String from){
//        clearCancelHandler();
//        if (from.equalsIgnoreCase("1")){
//            Intent intent = new Intent(mContext, HomeActivityNew.class);
//            startActivity(intent);
//            finishAffinity();
//            overridePendingTransition(R.anim.left_in, R.anim.left_out);
//        }else if(from.equalsIgnoreCase("2")){
//            Intent intent = new Intent(mContext, ChooseLoginActivityNew.class);
//            intent.putExtra("no_anim", "yes");
//            mContext.startActivity(intent);
//            finish();
//        }
//
//    }
//
//
//    public void notificationManager(Context context, String title, String message) {
//        try {
//            long when = System.currentTimeMillis();
//
//            NotificationManager notificationManager = GCMIntentService.getNotificationManager(this, NotificationConstant.NOTIF_CHANNEL_DEFAULT);
//
//            Intent notificationIntent;
//            if(!Preferences.get(context,Preferences.ACCESS_TOKEN).equals("")){
//                notificationIntent = new Intent(context, SplashScreenActivityNew.class);
//            } else{
//                Log.i("NTS_NEW","GCMIntentService : notificationManager :2");
//                notificationIntent = new Intent(context, ChooseLoginActivityNew.class);
//            }
//            notificationIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
//            PendingIntent intent = PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE);
//            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, NotificationConstant.NOTIF_CHANNEL_DEFAULT);
//            builder.setAutoCancel(true);
//            builder.setContentTitle(title);
//            builder.setStyle(new NotificationCompat.BigTextStyle().bigText(message));
//            builder.setContentText(message);
//            builder.setTicker(message);
//            builder.setChannelId(NotificationConstant.NOTIF_CHANNEL_DEFAULT);
//            builder.setWhen(when);
//            builder.setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher));
//            builder.setSmallIcon(R.mipmap.new_notification_ic);
//            builder.setContentIntent(intent);
//            if(Build.VERSION.SDK_INT >= 16){
//                builder.setPriority(Notification.COLOR_DEFAULT);
//            }
//            Log.i("NTS_NEW","GCMIntentService : notificationManager :3");
//            Notification notification = builder.build();
//            //hideSmallIcon(notification);
//
//            if(MyApplication.appMinimized){
//                if (notificationManager != null) {
//                    notificationManager.notify(2090, notification);
//                }
//            }else{
//                if(MyApplication.appActivity.equals("com.inride.client.activity.ArrvingDriverActivity")){
//
//                }else{
//                    Log.v("SHUBHAMmessage2222","Inn");
//                    if (notificationManager != null) {
//                        notificationManager.notify(1, notification);
//                    }
//                }
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//    }
//
//    @Override
//    public void onLocationChanged(Location location) {
//        Log.e("GettingCurrentLocation",""+location.getLatitude());
//        Log.e("--","shubhamjain"+location.getLatitude());
//        if (location != null) {
//            Preferences.save(this, Preferences.KEY_LATITUDE, String.valueOf(location.getLatitude()));
//            Preferences.save(this, Preferences.KEY_LONGITUDE, String.valueOf(location.getLongitude()));
//        }
//    }
//
//    @Override
//    public void onProviderDisabled() {
//
//    }
//
//    @Override
//    public void onProviderEnabled() {
//
//    }
//
//    @Override
//    public void onStatusChanged(String provider, int status, Bundle extras) {
//
//    }
//
//    @Override
//    public void onGpsStatusChanged(int event) {
//
//    }
//
//
//
//}