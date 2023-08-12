package com.inride.android.activity;

import static android.Manifest.permission.ACCESS_COARSE_LOCATION;
import static android.Manifest.permission.ACCESS_FINE_LOCATION;

import static java.lang.Math.abs;
import static java.lang.Math.atan;

import androidx.annotation.Nullable;
import androidx.coordinatorlayout.widget.CoordinatorLayout;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;


import android.Manifest;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.StrictMode;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.Editable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.transition.AutoTransition;
import android.transition.TransitionManager;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.DragEvent;
import android.view.Gravity;
import android.view.Menu;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.BounceInterpolator;
import android.view.animation.Interpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.facebook.shimmer.Shimmer;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.github.florent37.singledateandtimepicker.SingleDateAndTimePicker;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.Dash;
import com.google.android.gms.maps.model.Gap;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MapStyleOptions;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PatternItem;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.AutocompleteSupportFragment;
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.google.maps.android.SphericalUtil;
import com.inride.android.Account.AccountActivity;
import com.inride.android.Account.EditAccountActivity;
import com.inride.android.HomeUtil;
import com.inride.android.LocaleHelper;
import com.inride.android.Models.driveNearby.AnimationCarUtils;
import com.inride.android.Models.driveNearby.MapUtils;
import com.inride.android.Models.driveNearby.NearDriverModel;
import com.inride.android.Models.fetchaddress.FetchAddress;
import com.inride.android.Models.fetchaddress.Recent;
import com.inride.android.Models.fetchaddress.SavedAddress;
import com.inride.android.Models.hometab.Datum;
import com.inride.android.Models.hometab.HomeTabListModel;
import com.inride.android.Models.hometab.MessageEvent;
import com.inride.android.Models.regionfare.Driver;
import com.inride.android.Models.regionfare.Region;
import com.inride.android.Models.regionfare.RegionFareModel;
import com.inride.android.Models.settingModel.BiddingText;
import com.inride.android.Models.settingModel.SettingResponse;
import com.inride.android.Models.settingModel.SideMenu;
import com.inride.android.NewSchedule.ScheduleSearchPickupPlaceActivity;
import com.inride.android.R;
import com.inride.android.Utils.ASSL;
import com.inride.android.Utils.MyApplication;
import com.inride.android.Wallet.WalletBalanceActivity;
import com.inride.android.Models.settingModel.RegionImage;
import com.inride.android.Utils.ASSL;
import com.inride.android.Utils.DateOperations;
import com.inride.android.activity.placepicker.CurrentModel.GetCurrenCityModel;
import com.inride.android.adapters.GoogleMapAutocompleteAdapter;
import com.inride.android.adapters.MenuListAdapter;
import com.inride.android.adapters.VehiclesRegionAdapter;
import com.inride.android.adapters.VehiclesSecondRegionAdapter;
import com.inride.android.adapters.ViewPager2Adapter;
import com.inride.android.common.MapStateListener;
import com.inride.android.common.Preferences;
import com.inride.android.common.TopSheetBehavior;
import com.inride.android.common.TouchableMapFragment;
import com.inride.android.common.Utils;
import com.inride.android.common.WhereToKeyboardMode;
import com.inride.android.location.IBaseLocationListener;

import com.inride.android.locationservuce.ForegroundLocationService;
import com.inride.android.mydialog.BottomSheetNoRegionDialog;
import com.inride.android.receiver.MyReceiver;
import com.inride.android.responseModel.autocompleteResponse.PlacesAutocompleteResponse;
import com.inride.android.responseModel.autocompleteResponse.Prediction;
import com.inride.android.retrofit.ApiClient;
import com.inride.android.retrofit.ApiInterface;
import com.inride.android.retrofit.ApiResponseFlags;
import com.makeramen.roundedimageview.RoundedImageView;
import com.squareup.picasso.Picasso;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;

import com.inride.android.Account.AccountActivity;
import com.inride.android.HomeUtil;
import com.inride.android.Models.fetchaddress.FetchAddress;
import com.inride.android.Models.fetchaddress.Recent;
import com.inride.android.Models.fetchaddress.SavedAddress;
import com.inride.android.Models.hometab.Datum;
import com.inride.android.Models.hometab.HomeTabListModel;
import com.inride.android.Models.hometab.MessageEvent;
import com.inride.android.Models.settingModel.SettingResponse;
import com.inride.android.Models.settingModel.SideMenu;
import com.inride.android.R;
import com.inride.android.Utils.MyApplication;
import com.inride.android.Wallet.WalletBalanceActivity;
import com.inride.android.adapters.GoogleMapAutocompleteAdapter;
import com.inride.android.adapters.MenuListAdapter;
import com.inride.android.common.MapStateListener;
import com.inride.android.common.Preferences;
import com.inride.android.common.TopSheetBehavior;
import com.inride.android.common.TouchableMapFragment;
import com.inride.android.common.Utils;

import com.inride.android.location.IBaseLocationListener;
import com.inride.android.receiver.MyReceiver;
import com.inride.android.responseModel.autocompleteResponse.PlacesAutocompleteResponse;
import com.inride.android.responseModel.autocompleteResponse.Prediction;
import com.inride.android.retrofit.ApiClient;
import com.inride.android.retrofit.ApiInterface;

import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEvent;
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEventListener;

import kotlin.jvm.internal.Intrinsics;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends BaseActivity implements OnMapReadyCallback,
        DrawerLayout.DrawerListener, IBaseLocationListener, GoogleMap.OnMarkerClickListener {
    ShimmerFrameLayout shimmer_view_home;
    protected LocationManager locationManager;
    private ArrayList permissionsToRequest;
    private ArrayList permissions = new ArrayList();
    private final static int ALL_PERMISSIONS_RESULT = 101;
    Context mContext = this;
    private GoogleMap mMap;
    int previousZoomLevel = 14;
    TouchableMapFragment mapTouchFragment;
    boolean isFromMarkerClick = false;

    double currentLatitude = 0.0;
    double currentLongitude = 0.0;
    boolean isOfferFareShow = false;
    ConstraintLayout slidingLayoutInital, topBarAnimation;
    public static BottomSheetBehavior behaviorInitial;
    TopSheetBehavior topBehaviour;
    RelativeLayout rr_whereTOBackground;
    CoordinatorLayout whereToLayout;
    TextView cancelTxtView;
    LinearLayout llSearchView, ll_schedule,ll_finddriver_scheduleride;
    ;
    LinearLayout imgSetOnMapDestination, imgSetOnMapSource;
    ImageView imageViewSearchGPSIcon, imageViewSearchInital;
    TabLayout tabLayout;
    TabLayout tabsInside;
    LatLng pastLatLngRide, newLatLngRide;
    LatLngBounds.Builder builder;
    List<com.inride.android.Models.driveNearby.Datum> mMarkerList = new ArrayList<>();
    View vvLineinitial12;
    TextView tvLogs;
    ScrollView scView;
    RelativeLayout relDestinationWhereTo, relSourceWhereTo, llWhereTo;
    TextView textScheduleTimeDate,txt_main_heading;
    EditText editTextSearchDestInitial, editTextSearchInitial;
    int screenHeight = 0;
    double bottomSheetOffset = 0.0;
    RelativeLayout imageViewBackSearch;
    private boolean isBottomSheetSlide = true;
    private boolean isBackButtonPress = false;
    private boolean isPickUp = true;
    LinearLayout linearRecentView, llTabs;
    private boolean isScheduleON = false;
    private boolean isBackPress = false;
    TextView txt_TextUserName;
    ImageView imgCloseDestination, imgCloseSource;
    RecyclerView recyclerAutoCompleteSearch;
    RecyclerView recyclerMenuList;
    TextView textViewTitleWhere;
    List<SideMenu> mUserMenu = new ArrayList<>();
    List<RegionImage> regionImages = new ArrayList<>();
    List<SideMenu> newMenu = new ArrayList<>();
    ImageView imgCurrentLocation,google_logo;
    Menu navigationMenu;
    ViewPager2 viewPager;
    ViewPager2 viewPagerInside;
    RoundedImageView RIUserImage;
    RelativeLayout rr_becomeDriverView;
    RelativeLayout rlAddressDest;
    String scheduleDateTime = "";

    TextView buttonScheduleTime;
    TextView txt_newScheduleView, txt_scheduleTimeView,txtfindDriverScheduleTime;
    LinearLayout inner,ll_now_findD_schedule;
    DrawerLayout drawerLayout;
    ImageView menuImgView, menuImgViewForNoInternet;
    int gofromfindDriver = 0;
    //  ViewPagerAdapter viewPagerAdapter;
    ViewPager2Adapter viewPagerAdapter;
    ViewPager2Adapter viewPagerAdapterInside;
    List<Datum> homeTabListModel = new ArrayList<>();
    private FusedLocationProviderClient fusedLocationClient;

    SupportMapFragment mapFragment;
    private BroadcastReceiver mReciever = null;

    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }

    public static WhereToKeyboardMode whereToKeyboardMode;


    // Find a Driver
    boolean isToLong =false;
    double sourceLatitude = 0.0;
    double destinationLatitude = 0.0;
    double sourceLongitude = 0.0;
    double destinationLongitude = 0.0;
    String rideTime = "";
    String rideDistance = "";

    RelativeLayout relativeFindDriver;
    PolylineOptions pathToDropLocationPolylineOptions;
    Polyline pathToDropLocationPolyline;
    String selected_date, mCurrency;
    TextView selectedDateTxtv;
    RecyclerView recyclerViewVehicle;
    RecyclerView recyclerViewVehicleSecond;
    TextView buttonConfirmRequest, tvBeePayment, textViewOffersConfirm, btnConfirmRequestDisabled;
    RelativeLayout llNoRegionFound, relBottomConfirm, relativeLayoutSearchContainerNew;
    TextView tvNoRegionTitle;
    VehiclesRegionAdapter vehiclesRegionAdapter;
    VehiclesSecondRegionAdapter vehiclesSecondRegionAdapter;
    private ArrayList<com.inride.android.Models.regionfare.Region> Oldregions = new ArrayList<>();
    private ArrayList<com.inride.android.Models.regionfare.Region> regions = new ArrayList<>();
    private ArrayList<com.inride.android.Models.regionfare.Region> Secondregions = new ArrayList<>();
    ConstraintLayout slidingLayoutConfirm,slidingLayoutBottomConfirm;
    BottomSheetBehavior behaviorConfirm;
    boolean isupDonw = false;
    BottomSheetBehavior behaviorConfirmButton;
    TextView textViewDestSearchNew;
    RelativeLayout imgDestinationBack, imgDestinationRight;
    LinearLayout llPaymentDialog;
    LinearLayout llamount;
    View vvCouponCodeConfirm;
    RelativeLayout relativeCouponCode;
    TextView tvCouponCode;
    ArrayList<Driver> mDriverList = new ArrayList<>();
    Dialog dialogOffer;
    BottomSheetDialog bottomSheetDialog;
    BottomSheetDialog  SchedulebottomSheetDialog;;
    Dialog dialogSchedule;
    ImageView imgDimmer;
    ShimmerFrameLayout shimmerLayout;
    ShimmerFrameLayout shimmer_view_container_car_list;
    ShimmerFrameLayout shimmer_view_container_two;
    RelativeLayout rr_paymentView;
    int sessionId = 0;
    LinearLayout llWhereSourceForBottom,   llWhereDestinationForBottom ;
    ImageView imgCollepseSheet;
    LinearLayout llConfirmScreen;

    // Place Picker Layout
    ConstraintLayout llPlacePickerMain;
    AutocompleteSupportFragment placeAutocomplete;
    ConstraintLayout shimmer_view_dialogFindDriverConfirm;
    FrameLayout no_regionDriver_info_layout;
    FrameLayout info_layout;
    TextView tvNodriver_Title;
    TextView btnChangeRegion;
    TextView tvPlaceNameOnSetOnMap, tvPlaceAddressOnSetOnMap;
    TextView btnConfirmDestinationOnSetOnMap;
    TextView btnConfirmNoRegionOnSetOnMap;
    RelativeLayout llDataFounOnSetOnMap, llNoLocationOnSetOnMap;
    RelativeLayout rr_blur_toolbar;
    ImageView btnMyLocationOnSetOnMap;
    RelativeLayout btnBackOnSetOnMap;
    TextView tvNoPlaceFoundTitle, tvNoPlaceFoundSubTitle;
    ImageView markerSadowImageView, markerImage;
    Double selectedLatSetOnMap = 0.0;
    Double selectedLongSetOnMap = 0.0;
    String selectedPlaceSetOnMap = "";
    ApiResponseFlags manageState = ApiResponseFlags.HOME_INITIAL;
    boolean isErrorShow = true;
    public int getStatusBarHeight() {
        int result = 0;
        int resourceId = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId > 0) {
            result = getResources().getDimensionPixelSize(resourceId);
        }
        return result;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!Preferences.get(mContext, Preferences.LAST_SESSION_DATA).equals("")) {
            Intent i = new Intent(mContext, StartBidActivity.class);
            startActivity(i);
        }
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        screenHeight = displayMetrics.heightPixels;


        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        //getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        getWindow().setStatusBarColor(Color.WHITE);
        getWindow().setNavigationBarColor(Color.WHITE);


        setContentView(R.layout.activity_home);

        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();

        StrictMode.setThreadPolicy(policy);

        LocationRequest mLocationRequest = LocationRequest.create();
        mLocationRequest.setInterval(6000);
        mLocationRequest.setFastestInterval(5000);
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        LocationCallback mLocationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                if (locationResult == null) {
                    return;
                }
                for (Location location : locationResult.getLocations()) {
                    if (location != null) {

                        if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
                            currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
                            currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
                        }
                        LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);

                        clearCurrentLocationMarker();
                        if(mMap != null){
                            // addCurrentLocationList(addCurrentLocationMarker(mMap,currentLocation));
                        }
                    }
                }
            }
        };

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        fusedLocationClient.requestLocationUpdates(mLocationRequest, mLocationCallback, null);

        tabLayout = (TabLayout) findViewById(R.id.tabs);
        tabsInside = (TabLayout) findViewById(R.id.tabsInside);
        viewPager = (ViewPager2) findViewById(R.id.viewPager);
        viewPagerInside = (ViewPager2) findViewById(R.id.viewPagerInside);
        linearRecentView = findViewById(R.id.linearRecentView);
        llTabs = findViewById(R.id.llTabs);

        tabLayout.setOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                viewPager.setCurrentItem(tab.getPosition());
                tabLayout.getTabAt(tab.getPosition()).select();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                super.onPageScrolled(position, positionOffset, positionOffsetPixels);
            }

            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                viewPager.setCurrentItem(position);
                tabLayout.getTabAt(position).select();
                Log.e("Selected_Page", String.valueOf(position));
            }

            @Override
            public void onPageScrollStateChanged(int state) {
                super.onPageScrollStateChanged(state);
            }
        });
      /*  viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            }

            @Override
            public void onPageSelected(int position) {
                viewPager.setCurrentItem(position);
                tabLayout.getTabAt(position).select();
            }

            @Override
            public void onPageScrollStateChanged(int state) {
            }
        });*/

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                super.onPageScrolled(position, positionOffset, positionOffsetPixels);
            }

            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                viewPagerInside.setCurrentItem(position);
                tabsInside.getTabAt(position).select();
                Log.e("Selected_Page", String.valueOf(position));
            }

            @Override
            public void onPageScrollStateChanged(int state) {
                super.onPageScrollStateChanged(state);
            }
        });

      /*  viewPagerInside.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            }

            @Override
            public void onPageSelected(int position) {
                viewPagerInside.setCurrentItem(position);
                tabsInside.getTabAt(position).select();
            }

            @Override
            public void onPageScrollStateChanged(int state) {
            }
        });*/

        tabsInside.setOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                viewPagerInside.setCurrentItem(tab.getPosition());
                tabsInside.getTabAt(tab.getPosition()).select();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });

        if (getIntent().getBooleanExtra("isFromSignup", false)) {
            if (this.getIntent().getExtras() != null && this.getIntent().getExtras().containsKey("referralCode")) {
                String referralCode = getIntent().getStringExtra("referralCode");
                if (!referralCode.equalsIgnoreCase("")){
                    String title = getIntent().getStringExtra("referralTitle");
                    String description = getIntent().getStringExtra("referralDescription");
                    referralDialog(title,description);
                }
            }
        }
        // Stop Service if start
        Intent stopForground = new Intent(mContext, ForegroundLocationService.class);
        stopService(stopForground);
        if (Preferences.get(mContext, Preferences.KEY_LAST_SYNC_DATE).equals("")) {
            SimpleDateFormat timeStampFormat = new SimpleDateFormat("dd/MM/yyyy");
            Date myDate = new Date();
            String currentDate = timeStampFormat.format(myDate);
            Preferences.save(mContext, Preferences.KEY_LAST_SYNC_DATE, currentDate);
            Log.d("rajuuuuu", currentDate);
            callFetchAddress("1");
        } else {
            try {
                String lastDate = Preferences.get(mContext, Preferences.KEY_LAST_SYNC_DATE);
                Log.d("rajuuuuu11", Preferences.get(mContext, Preferences.KEY_LAST_SYNC_DATE));

                Date myDate = new Date();
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                String currentDate = sdf.format(myDate);
                Log.d("rajuuuuu22", currentDate);
                if (currentDate.equals(lastDate)) {
                    Log.d("rajuuuuu", "111");
                } else {
                    Log.d("rajuuuuu", "2222");
                    Preferences.save(mContext, Preferences.KEY_LAST_SYNC_DATE, currentDate);
                    Log.d("rajuuuuu", currentDate);
                    callFetchAddress("2");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        rlAddressDest = (RelativeLayout) findViewById(R.id.rlAddressDest);

        mReciever = new MyReceiver(this);
        broadcastIntent();
//        if (!Preferences.get(mContext, Preferences.POPUP_URL).equals("") &&
//                !Preferences.getBool(this, Preferences.IS_POPUP_DISPLAYED)){
//            Preferences.saveBool(this, Preferences.IS_POPUP_DISPLAYED,true);
//            Dialog dialog=new Dialog(mContext,android.R.style.Theme_Translucent_NoTitleBar);
//            dialog.setContentView(R.layout.popup_from_api);
//            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
//            ImageView imagefromAPi=dialog.findViewById(R.id.iv_image);
//            ImageView imgBack=dialog.findViewById(R.id.imgBack);
//            imgBack.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View view) {
//                    dialog.dismiss();
//                }
//            });
//            Picasso.get().load(Preferences.get(mContext, Preferences.POPUP_URL)).into(imagefromAPi);
//            imagefromAPi.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View view) {
//                    if(!Preferences.get(mContext, Preferences.GOTO_URL).equals("")){
//
//                    }
//                }
//            });
//            dialog.show();
//        }

        if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
            currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
            currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
        }

        permissions.add(ACCESS_FINE_LOCATION);
        permissions.add(ACCESS_COARSE_LOCATION);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        permissionsToRequest = findUnAskedPermissions(permissions);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (permissionsToRequest.size() > 0)
                requestPermissions((String[]) permissionsToRequest.toArray(new String[permissionsToRequest.size()]), ALL_PERMISSIONS_RESULT);
        }

        mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.googleMap);
        mapFragment.getMapAsync(this);

        imgCurrentLocation = findViewById(R.id.imgCurrentLocation);
        google_logo = findViewById(R.id.google_logo);
        drawerLayout = findViewById(R.id.drawerLayout);
        menuImgView = findViewById(R.id.menuImgView);
        menuImgView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });

        menuImgViewForNoInternet =  findViewById(R.id.menuImgViewForNoInternet);
        menuImgViewForNoInternet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });
        drawerLayout.setDrawerListener(this);
        NavigationView navigationView = findViewById(R.id.navigationView);
        navigationView.setItemIconTintList(null);

        float offset = .15f * getResources().getDisplayMetrics().widthPixels;
        float width = getResources().getDisplayMetrics().widthPixels - offset;
        DrawerLayout.LayoutParams params = (DrawerLayout.LayoutParams) navigationView.getLayoutParams();
        params.width = (int) width;
        navigationView.setLayoutParams(params);
        navigationMenu = navigationView.getMenu();
        //final MenuItem navigationFirstMenuItem = navigationMenu.getItem(0);

        RIUserImage = findViewById(R.id.nav_imageProfile);
        rr_becomeDriverView = findViewById(R.id.rr_becomeDriverView);
        ConstraintLayout profile_headerView = findViewById(R.id.profile_headerView);
        txt_TextUserName = findViewById(R.id.txt_TextUserName);

        txt_TextUserName.setText("Guest");

        profile_headerView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                drawerLayout.closeDrawers();
                Intent in = new Intent(HomeActivity.this, AccountActivity.class);
                startActivity(in);
            }
        });

        rr_becomeDriverView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://bee-ride.com/site/step1"));
                startActivity(browserIntent);
            }
        });

        mapTouchFragment = (TouchableMapFragment) getSupportFragmentManager().findFragmentById(R.id.googleMap);

        textViewTitleWhere = findViewById(R.id.textViewTitleWhere);
        relSourceWhereTo = findViewById(R.id.relSourceWhereTo);
        imgSetOnMapSource = findViewById(R.id.imgSetOnMapSource);
        imageViewSearchInital = findViewById(R.id.imageViewSearchInital);
        imageViewSearchGPSIcon = findViewById(R.id.imageViewSearchGPSIcon);
        imgSetOnMapDestination = findViewById(R.id.imgSetOnMapDestination);
        imgCloseSource = findViewById(R.id.imgCloseSource);
        imgCloseDestination = findViewById(R.id.imgCloseDestination);
        imageViewBackSearch = findViewById(R.id.imageViewBackSearch);
        editTextSearchDestInitial = findViewById(R.id.editTextSearchDestInitial);
        editTextSearchInitial = findViewById(R.id.editTextSearchInitial);
        llWhereTo = findViewById(R.id.llWhereTo);
        vvLineinitial12 = findViewById(R.id.vvLineinitial12);
        txt_main_heading = findViewById(R.id.txt_main_heading);
        textScheduleTimeDate = findViewById(R.id.textScheduleTimeDate);

        ll_schedule = findViewById(R.id.ll_schedule);
        ll_finddriver_scheduleride = findViewById(R.id.ll_finddriver_scheduleride);


        ll_now_findD_schedule = findViewById(R.id.ll_now_findD_schedule);
        txt_newScheduleView = findViewById(R.id.txt_newScheduleView);
        txt_scheduleTimeView = findViewById(R.id.txt_scheduleTimeView);
        txtfindDriverScheduleTime = findViewById(R.id.txtfindDriverScheduleTime);


        tvLogs = findViewById(R.id.tvLogs);
        scView = findViewById(R.id.scView);
        relDestinationWhereTo = findViewById(R.id.relDestinationWhereTo);
        llSearchView = findViewById(R.id.llSearchView);
        recyclerAutoCompleteSearch = findViewById(R.id.recyclerAutoCompleteSearch);
        recyclerMenuList = findViewById(R.id.recyclerMenuList);

        LinearLayoutManager mLayoutManager2 = new LinearLayoutManager(getApplicationContext());
        LinearLayoutManager mLayoutManager5 = new LinearLayoutManager(getApplicationContext());
        recyclerAutoCompleteSearch.setLayoutManager(mLayoutManager2);
        recyclerMenuList.setLayoutManager(mLayoutManager5);

        topBarAnimation = findViewById(R.id.topBarAnimation);
        slidingLayoutInital = findViewById(R.id.slidingLayoutInital);
        behaviorInitial = BottomSheetBehavior.from(slidingLayoutInital);
        inner = findViewById(R.id.ggg);
        whereToLayout = findViewById(R.id.whereToLayout);
        llWhereSourceForBottom = findViewById(R.id.llWhereSourceForBottoms);
        llWhereDestinationForBottom = findViewById(R.id.llWhereDestinationForBottoms);
        imgCollepseSheet = findViewById(R.id.imgCollepseSheet);
        llConfirmScreen = findViewById(R.id.llConfirmScreen);
        rr_whereTOBackground = findViewById(R.id.rr_whereTOBackground);
        topBehaviour = TopSheetBehavior.from(topBarAnimation);

        shimmer_view_home = findViewById(R.id.shimmer_view_home);
        shimmer_view_home.setShimmer(new Shimmer.AlphaHighlightBuilder().setDuration(2000L).build());

        //****** Find a driver ********//
        relativeFindDriver = findViewById(R.id.relativeFindDriver);


        fetcurrentLocation();
        imgDimmer = findViewById(R.id.imgDimmer);
        tvCouponCode = findViewById(R.id.tvCouponCode);
        vvCouponCodeConfirm = findViewById(R.id.vvCouponCodeConfirm);
        relativeCouponCode = findViewById(R.id.relativeLayoutPoolInfoBarConfirm);
        imgDestinationBack = findViewById(R.id.imgDestinationBack);
        imgDestinationRight = findViewById(R.id.imgDestinationRight);
        slidingLayoutConfirm = findViewById(R.id.slidingLayoutConfirm);
        slidingLayoutBottomConfirm = findViewById(R.id.slidingLayoutBottomConfirm);
        llNoRegionFound = findViewById(R.id.llNoRegionFound);
        tvNoRegionTitle = findViewById(R.id.tvNoRegionTitle);
        relBottomConfirm = findViewById(R.id.relBottomConfirm);
        buttonConfirmRequest = findViewById(R.id.buttonConfirmRequest);
        btnConfirmRequestDisabled = findViewById(R.id.btnConfirmRequestDisabled);
        relativeLayoutSearchContainerNew = findViewById(R.id.relativeLayoutSearchContainerNew);
        textViewDestSearchNew = findViewById(R.id.textViewDestSearchNew);
        recyclerViewVehicle = findViewById(R.id.recyclerViewVehicle);
        recyclerViewVehicleSecond = findViewById(R.id.recyclerViewVehicleSecond);




        LinearLayoutManager mLayoutManager = new LinearLayoutManager(getApplicationContext());
        LinearLayoutManager mLayoutManagerSec = new LinearLayoutManager(getApplicationContext());
        recyclerViewVehicle.setLayoutManager(mLayoutManager);
        recyclerViewVehicleSecond.setLayoutManager(mLayoutManagerSec);
        behaviorConfirm = BottomSheetBehavior.from(slidingLayoutConfirm);
        behaviorConfirmButton = BottomSheetBehavior.from(slidingLayoutBottomConfirm);
        tvBeePayment = findViewById(R.id.tvBeePayment);
        textViewOffersConfirm = findViewById(R.id.textViewOffersConfirm);
        llPaymentDialog = findViewById(R.id.llPaymentDialog);
        llamount = findViewById(R.id.llamount);
        selectedDateTxtv = findViewById(R.id.selected_date);
        shimmerLayout = findViewById(R.id.shimmer_view_container);
        shimmer_view_container_two = findViewById(R.id.shimmer_view_container_two);
        shimmer_view_container_car_list = findViewById(R.id.shimmer_view_container_car_list);
        rr_paymentView = findViewById(R.id.rr_paymentView);
        shimmerLayout.setShimmer(new Shimmer.AlphaHighlightBuilder().setDuration(2000L).build());
        shimmer_view_container_car_list.setShimmer(new Shimmer.AlphaHighlightBuilder().setDuration(2000L).build());
        shimmer_view_container_two.setShimmer(new Shimmer.AlphaHighlightBuilder().setDuration(2000L).build());
        // behaviorConfirm.setPeekHeight(400 * 3);
        behaviorConfirm.setMaxHeight(600*3);
        behaviorConfirmButton.setMaxHeight(300*3);


        //****** Place Picker ********//

        llPlacePickerMain = findViewById(R.id.llPlacePickerMain);
        no_regionDriver_info_layout = findViewById(R.id.no_regionDriver_info_layout);
        info_layout = findViewById(R.id.info_layout);
        tvNodriver_Title = findViewById(R.id.tvNodriver_Title);
        btnChangeRegion = findViewById(R.id.btnChangeRegion);
        shimmer_view_dialogFindDriverConfirm = findViewById(R.id.shimmer_view_dialogFindDriverConfirm);
        tvPlaceNameOnSetOnMap = findViewById(R.id.tvPlaceNameOnSetOnMap);
        tvPlaceAddressOnSetOnMap = findViewById(R.id.tvPlaceAddressOnSetOnMap);
        btnConfirmDestinationOnSetOnMap = findViewById(R.id.btnConfirmDestinationOnSetOnMap);
        btnConfirmNoRegionOnSetOnMap = findViewById(R.id.btnConfirmNoRegionOnSetOnMap);
        llDataFounOnSetOnMap = findViewById(R.id.llDataFounOnSetOnMap);
        llNoLocationOnSetOnMap = findViewById(R.id.llNoLocationOnSetOnMap);
        btnMyLocationOnSetOnMap = findViewById(R.id.btnMyLocationOnSetOnMap);
        rr_blur_toolbar = findViewById(R.id.rr_blur_toolbar);
        btnBackOnSetOnMap = findViewById(R.id.btnBackSetOnMap);
        tvNoPlaceFoundTitle = findViewById(R.id.tvNoPlaceFoundTitle);
        tvNoPlaceFoundSubTitle = findViewById(R.id.tvNoPlaceFoundSubTitle);
        markerSadowImageView = findViewById(R.id.markerSadowImageView);
        markerImage = findViewById(R.id.markerImage);


      /*  relativeFindDriver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (behaviorConfirm.getState() == BottomSheetBehavior.STATE_EXPANDED){
                    behaviorConfirm.setState(BottomSheetBehavior.STATE_COLLAPSED);
                }
            }
        });*/
        btnMyLocationOnSetOnMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
                    currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
                    currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
                }
                LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f), 800, null);
            }
        });

        no_regionDriver_info_layout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });

        llPaymentDialog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(mContext, WalletBalanceActivity.class);
                i.putExtra("isFromWhereTo",true);
                startActivity(i);
            }
        });

        placeAutocomplete = (AutocompleteSupportFragment) getSupportFragmentManager().findFragmentById(R.id.place_autocomplete);
        placeAutocomplete.setPlaceFields(
                Arrays.asList(
                        Place.Field.ID,
                        Place.Field.NAME,
                        Place.Field.LAT_LNG,
                        Place.Field.ADDRESS,
                        Place.Field.ADDRESS_COMPONENTS
                )
        );


        placeAutocomplete.setOnPlaceSelectedListener(new PlaceSelectionListener() {
            @Override
            public void onError(@NonNull Status status) {

            }

            @Override
            public void onPlaceSelected(@NonNull Place place) {
                double latitude = place.getLatLng().latitude;
                double longitude = place.getLatLng().longitude;
                mMap.clear();
                mMap.setOnMapLoadedCallback(new GoogleMap.OnMapLoadedCallback() {
                    @Override
                    public void onMapLoaded() {

                        callGetCityApiOnSetOnMap(latitude, longitude);
                        if(isPickUp)
                            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(latitude, longitude), 17));
                        else
                            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(latitude, longitude), 15));
                    }
                });
            }
        });

        btnConfirmDestinationOnSetOnMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(manageState == ApiResponseFlags.OPEN_PLACE_SOURCE){
                    llPlacePickerMain.setVisibility(View.GONE);
                    whereToLayout.setVisibility(View.VISIBLE);
                    Preferences.save(mContext,Preferences.KEY_SOURCE_LAT,selectedLatSetOnMap+"");
                    Preferences.save(mContext,Preferences.KEY_SOURCE_LONG,selectedLongSetOnMap+"");
                    Preferences.save(mContext,Preferences.KEY_SOURCE_NAME,selectedPlaceSetOnMap+"");

                    if(!isFromMarkerClick){
                        Preferences.save(context, Preferences.SELECTED_PLACE,"PLACE_CLICK");
                        Preferences.saveInt(context,Preferences.SELECTED_PLACE_LENGTH,selectedPlaceSetOnMap.length());
                        editTextSearchInitial.setText(selectedPlaceSetOnMap);

                        editTextSearchDestInitial.requestFocus();
                    }
                }else if(manageState == ApiResponseFlags.OPEN_PLACE_DEST){
                    llPlacePickerMain.setVisibility(View.GONE);
                    whereToLayout.setVisibility(View.VISIBLE);
                    Preferences.save(mContext,Preferences.KEY_DESTINATION_LAT,selectedLatSetOnMap+"");
                    Preferences.save(mContext,Preferences.KEY_DESTINATION_LONG,selectedLongSetOnMap+"");
                    Preferences.save(mContext,Preferences.KEY_DESTINATION_NAME,selectedPlaceSetOnMap+"");

                    openFindADriverScreen();
                }else if(manageState == ApiResponseFlags.OPEN_PLACE_SOURCE_MAPMARKER){

                    llPlacePickerMain.setVisibility(View.GONE);
                    relativeFindDriver.setVisibility(View.VISIBLE);
                    menuImgView.setVisibility(View.GONE);
                    txt_main_heading.setVisibility(View.GONE);
                    whereToLayout.setVisibility(View.GONE);
                    clearCustomerMarkers();
                    if(pathToDropLocationPolyline!= null){
                        pathToDropLocationPolyline.remove();
                    }


                    Preferences.save(mContext,Preferences.KEY_SOURCE_LAT,selectedLatSetOnMap+"");
                    Preferences.save(mContext,Preferences.KEY_SOURCE_LONG,selectedLongSetOnMap+"");
                    Preferences.save(mContext,Preferences.KEY_SOURCE_NAME,selectedPlaceSetOnMap+"");

                    if(!isFromMarkerClick) {
                        editTextSearchInitial.setText(selectedPlaceSetOnMap);
                    }
                    openFindADriverScreen();
                }else if(manageState == ApiResponseFlags.OPEN_PLACE_DEST_MAPMARKER){
                    llPlacePickerMain.setVisibility(View.GONE);
                    relativeFindDriver.setVisibility(View.VISIBLE);
                    relativeFindDriver.setEnabled(true);
                    menuImgView.setVisibility(View.GONE);
                    txt_main_heading.setVisibility(View.GONE);
                    whereToLayout.setVisibility(View.GONE);
                    clearCustomerMarkers();
                    if(pathToDropLocationPolyline!= null){
                        pathToDropLocationPolyline.remove();
                    }
                    Preferences.save(mContext,Preferences.KEY_DESTINATION_LAT,selectedLatSetOnMap+"");
                    Preferences.save(mContext,Preferences.KEY_DESTINATION_LONG,selectedLongSetOnMap+"");
                    Preferences.save(mContext,Preferences.KEY_DESTINATION_NAME,selectedPlaceSetOnMap+"");
                    openFindADriverScreen();
                }
            }
        });

        btnBackOnSetOnMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                drawerLayout.setFitsSystemWindows(true);

                imgCurrentLocation.setVisibility(View.VISIBLE);
                google_logo.setVisibility(View.VISIBLE);
                rr_blur_toolbar.setVisibility(View.VISIBLE);
                if(manageState == ApiResponseFlags.OPEN_PLACE_SOURCE){
                    llPlacePickerMain.setVisibility(View.GONE);
                    whereToLayout.setVisibility(View.VISIBLE);
                    menuImgView.setVisibility(View.VISIBLE);
                    txt_main_heading.setVisibility(View.VISIBLE);


                    if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
                        currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
                        currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
                    }
                    LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
                    int padding =  (int) (screenHeight / 100.0f) * 42;;
                    mMap.setPadding(0, 0, 150, padding);
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f), 800, null);

                }else if(manageState == ApiResponseFlags.OPEN_PLACE_DEST){
                    llPlacePickerMain.setVisibility(View.GONE);
                    whereToLayout.setVisibility(View.VISIBLE);
                    menuImgView.setVisibility(View.VISIBLE);
                    txt_main_heading.setVisibility(View.VISIBLE);

                    if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
                        currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
                        currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
                    }
                    LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
                    int padding =  (int) (screenHeight / 100.0f) * 42;;
                    mMap.setPadding(0, 0, 150, padding);
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f), 800, null);

                }else if(manageState == ApiResponseFlags.OPEN_PLACE_SOURCE_MAPMARKER){
                    llPlacePickerMain.setVisibility(View.GONE);
                    relativeFindDriver.setVisibility(View.VISIBLE);
                    relativeFindDriver.setEnabled(true);
                    menuImgView.setVisibility(View.GONE);
                    txt_main_heading.setVisibility(View.GONE);
                    whereToLayout.setVisibility(View.GONE);
                    if(markersCustomers != null && markersCustomers.size()>0){
                        markersCustomers.get(0).setVisible(true);
                        markersCustomers.get(1).setVisible(true);
                    }
                    if(pathToDropLocationPolyline!= null){
                        pathToDropLocationPolyline.setVisible(true);
                    }

                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {

                            Double sourceLat = Double.parseDouble(Preferences.get(mContext,Preferences.KEY_SOURCE_LAT));
                            Double sourceLong = Double.parseDouble(Preferences.get(mContext,Preferences.KEY_SOURCE_LONG));
                            LatLng sourceLocation = new LatLng(sourceLat,sourceLong);

                            Double destinationLat = Double.parseDouble(Preferences.get(mContext,Preferences.KEY_DESTINATION_LAT));
                            Double destinationLong = Double.parseDouble(Preferences.get(mContext,Preferences.KEY_DESTINATION_LONG));
                            LatLng destinationLocation = new LatLng(destinationLat,destinationLong);

                            LatLngBounds.Builder builder = new LatLngBounds.Builder();
                            builder.include(sourceLocation).include(destinationLocation);

                            int bottom =  (int) (screenHeight / 100.0f) * 45;;
                            int top =  (int) (screenHeight / 100.0f) * 10;;
                            int padding =  (int) (screenHeight / 100.0f) * 12;;
                            mMap.setPadding(150, top, 150, bottom);
                            Log.e("MapPadding","1");


                            Log.e("Google-Animater", "11");
                            mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), padding), 1000, null);
                        }
                    },1000);
                }else if(manageState == ApiResponseFlags.OPEN_PLACE_DEST_MAPMARKER){
                    llPlacePickerMain.setVisibility(View.GONE);
                    relativeFindDriver.setVisibility(View.VISIBLE);
                    relativeFindDriver.setEnabled(true);
                    menuImgView.setVisibility(View.GONE);
                    txt_main_heading.setVisibility(View.GONE);
                    whereToLayout.setVisibility(View.GONE);
                    if(markersCustomers != null && markersCustomers.size()>0){
                        markersCustomers.get(0).setVisible(true);
                        markersCustomers.get(1).setVisible(true);
                    }
                    if(pathToDropLocationPolyline!= null){
                        pathToDropLocationPolyline.setVisible(true);
                    }

                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {

                            Double sourceLat = Double.parseDouble(Preferences.get(mContext,Preferences.KEY_SOURCE_LAT));
                            Double sourceLong = Double.parseDouble(Preferences.get(mContext,Preferences.KEY_SOURCE_LONG));
                            LatLng sourceLocation = new LatLng(sourceLat,sourceLong);

                            Double destinationLat = Double.parseDouble(Preferences.get(mContext,Preferences.KEY_DESTINATION_LAT));
                            Double destinationLong = Double.parseDouble(Preferences.get(mContext,Preferences.KEY_DESTINATION_LONG));
                            LatLng destinationLocation = new LatLng(destinationLat,destinationLong);

                            LatLngBounds.Builder builder = new LatLngBounds.Builder();
                            builder.include(sourceLocation).include(destinationLocation);

                            int bottom =  (int) (screenHeight / 100.0f) * 45;;
                            int top =  (int) (screenHeight / 100.0f) * 10;;
                            int padding =  (int) (screenHeight / 100.0f) * 12;;
                            mMap.setPadding(150, top, 150, bottom);
                            Log.e("MapPadding","2");

                            Log.e("Google-Animater", "11");
                            mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), padding), 1000, null);
                        }
                    },1000);
                }
            }
        });

        imgDestinationBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                rideTime = "";
                rideDistance = "";
                whereToInitialScreen();
                if(mDriverList != null && mDriverList.size()>0){
                    mDriverList.clear();
                }
            }
        });
        btnChangeRegion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                rideTime = "";
                rideDistance = "";
                whereToInitialScreen();
                behaviorInitial.setState(BottomSheetBehavior.STATE_EXPANDED);
            }
        });

        imgDestinationRight.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                rideTime = "";
                rideDistance = "";
                whereToInitialScreen();
                openWhereToBotoomSheet();
            }
        });

        buttonConfirmRequest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Note that this is not the Android LatLng
                //setConfirmPickupScreenOpen();
                if(vehiclesRegionAdapter.getSelectedRegion().getNearestDriverEta()==0){
                    String title = vehiclesRegionAdapter.getSelectedRegion().getRegionName() + " "+getString(R.string.cars_busy);;
                    tvNoRegionTitle.setText(title);

                    llNoRegionFound.setVisibility(View.VISIBLE);
                    llNoRegionFound.postDelayed(new Runnable() {
                        public void run() {
                            llNoRegionFound.setVisibility(View.GONE);
                        }
                    }, 3000);
                }else{
                    gofromfindDriver = 1;
                    llNoRegionFound.setVisibility(View.GONE);
                    //openOfferFareDialog(vehiclesRegionAdapter.getSelectedRegion(), mCurrency);

                    showBottomSheetDialog(vehiclesRegionAdapter.getSelectedRegion(), mCurrency);
                }
            }
        });

        imgCurrentLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //amn back
                if(relativeFindDriver.getVisibility() == View.VISIBLE){
                    int bottom = (int) (screenHeight / 100.0f) * 45;
                    ;
                    int top = (int) (screenHeight / 100.0f) * 11;
                    ;
                    int padding = (int) (screenHeight / 100.0f) * 11;
                    ;

                    Log.e("MapPadding","3");
                    mMap.setPadding(80, top, 80, bottom);

                    Log.e("Google-Animater", "12");
                    mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), padding), 1000, null);

                }else{
                    showCurrentLocationAndCenter();
                }

            }
        });

        behaviorConfirm.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override
            public void onStateChanged(@NonNull View bottomSheet, int newState) {
                if (newState == BottomSheetBehavior.STATE_EXPANDED) {
                    behaviorConfirmButton.setHideable(true);
                    behaviorConfirmButton.setState(BottomSheetBehavior.STATE_HIDDEN);
                    vehiclesRegionAdapter.notifyDataSetChanged();
                    //  relativeFindDriver.setClickable(true);

                    //fade from here
                    recyclerViewVehicleSecond.setAlpha(0f);
                    recyclerViewVehicle.animate().alpha(1f).start();

                }
                else if (newState == BottomSheetBehavior.STATE_COLLAPSED) {

                    behaviorConfirmButton.setHideable(false);
                    behaviorConfirmButton.setState(BottomSheetBehavior.STATE_EXPANDED);
                    vehiclesRegionAdapter.notifyDataSetChanged();
                    // relativeFindDriver.setClickable(true);

//fade from here
                    recyclerViewVehicleSecond.animate().alpha(1f);
                    recyclerViewVehicle.animate().alpha(0f).start();

                }
            }

            @Override
            public void onSlide(@NonNull View bottomSheet, float slideOffset) {
                imgDimmer.setAlpha(slideOffset);
                //  behaviorConfirmButton.setDraggable(true);
                //    relativeFindDriver.setClickable(true);
                bottomSheet.requestLayout();
                bottomSheet.invalidate();
                if (slideOffset > 0.8) {
                    isupDonw = true;
                    recyclerViewVehicleSecond.setAlpha(0f);
                    // recyclerViewVehicle.animate().alpha(1f).start();
                    recyclerViewVehicle.animate().alpha(slideOffset).start();
                    recyclerViewVehicleSecond.setVisibility(View.GONE);
                    recyclerViewVehicle.setVisibility(View.VISIBLE);
                    behaviorConfirmButton.setHideable(true);
                    behaviorConfirmButton.setState(BottomSheetBehavior.STATE_HIDDEN);
                } else if (slideOffset > 0.7) {
                    isupDonw = true;
                    recyclerViewVehicleSecond.setAlpha(0f);
                    // recyclerViewVehicle.animate().alpha(0.3f).start();
                    recyclerViewVehicle.animate().alpha(slideOffset).start();
                    behaviorConfirmButton.setHideable(true);
                    behaviorConfirmButton.setState(BottomSheetBehavior.STATE_HIDDEN);

                    isupDonw = true;
                } else if (slideOffset > 0.6) {
                   /* llWhereTo.setVisibility(View.GONE);
                    llWhereDestinationForBottom.setVisibility(View.VISIBLE);*/
                    recyclerViewVehicleSecond.setAlpha(0.0f);
                    behaviorConfirmButton.setHideable(true);
                    behaviorConfirmButton.setState(BottomSheetBehavior.STATE_HIDDEN);
                    //recyclerViewVehicle.animate().alpha(0.5f).start();
                    recyclerViewVehicle.animate().alpha(slideOffset).start();
                } else if (slideOffset > 0.5) {

                    if (isupDonw){

                    }else{

                    }



                    recyclerViewVehicleSecond.setAlpha(0.0f);
                    //  recyclerViewVehicle.animate().alpha(0.6f).start();
                    recyclerViewVehicle.animate().alpha(slideOffset).start();
                    behaviorConfirmButton.setHideable(true);
                    behaviorConfirmButton.setState(BottomSheetBehavior.STATE_HIDDEN);
                }  else if (slideOffset > 0.3) {

                    recyclerViewVehicleSecond.setAlpha(0.6f);
                    //  recyclerViewVehicle.animate().alpha(0.4f).start();
                    recyclerViewVehicle.animate().alpha(slideOffset).start();
                    behaviorConfirmButton.setHideable(true);
                    behaviorConfirmButton.setState(BottomSheetBehavior.STATE_HIDDEN);

                } else if (slideOffset > 0.2) {
                    recyclerViewVehicleSecond.setAlpha(0.8f);
                    // recyclerViewVehicle.animate().alpha(0f).start();
                    recyclerViewVehicle.animate().alpha(slideOffset).start();
                    behaviorConfirmButton.setHideable(true);
                    behaviorConfirmButton.setState(BottomSheetBehavior.STATE_HIDDEN);

                } else if (slideOffset == 0.0) {
                    recyclerViewVehicleSecond.animate().alpha(1f);
                    recyclerViewVehicle.animate().alpha(slideOffset).start();
                    // recyclerViewVehicle.animate().alpha(0f).start();
                    recyclerViewVehicle.setVisibility(View.GONE);
                    recyclerViewVehicleSecond.setVisibility(View.VISIBLE);
                    behaviorConfirmButton.setHideable(false);
                    behaviorConfirmButton.setState(BottomSheetBehavior.STATE_EXPANDED);
                    isupDonw = false;
                }

            }
        }); behaviorConfirmButton.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override
            public void onStateChanged(@NonNull View bottomSheet, int newState) {}

            @Override
            public void onSlide(@NonNull View bottomSheet, float slideOffset) {

            }
        });

        recyclerAutoCompleteSearch.setOnTouchListener((view, motionEvent) -> {
            Utils.hideKeyboard(HomeActivity.this);
            return false;
        });

        imgSetOnMapDestination.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setOnMapDestinationClick();
            }
        });

        imgSetOnMapSource.setOnClickListener(view -> setOnMapSourceClick());

        editTextSearchDestInitial.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!s.toString().equals("")) {
                    Preferences.saveBool(mContext,Preferences.KEY_IS_DEST_LOCATION_EDIT,true);
                    topBehaviour.setState(TopSheetBehavior.STATE_EXPANDED);
                    if (!s.toString().equals("")) {
                        imgCloseDestination.setVisibility(View.VISIBLE);

                        if (s.toString().length() > 3) {
                            Log.e("SearchView","Visibile");
                            llSearchView.setVisibility(View.VISIBLE);
                            linearRecentView.setVisibility(View.GONE);
                            if (s.toString().length() % 2 == 0) {
                                callGoogleMapAutoCompleteApi(s.toString(), "destination");
                            }
                        }
                    } else {
                        imgCloseDestination.setVisibility(View.GONE);
                        llSearchView.setVisibility(View.GONE);
                        //   linearRecentView.setVisibility(View.VISIBLE);
                        //  setvisibilityRecentList();
                    }
                } else {
                    imgCloseDestination.setVisibility(View.GONE);
                    imgCloseDestination.setVisibility(View.GONE);
                    llSearchView.setVisibility(View.GONE);
                    //  linearRecentView.setVisibility(View.VISIBLE);
                    // setvisibilityRecentList();
                }
            }
        });

        editTextSearchInitial.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!s.toString().equals("")) {
                    //topBehaviour.setState(TopSheetBehavior.STATE_EXPANDED);

                    if (!s.toString().equals("") && !s.toString().equals(getString(R.string.current_location))) {

                        Log.e("SELECTED_PLACE_editTextSearchInitial",editTextSearchInitial.getText().length()+"");
                        Log.e("SELECTED_PLACE",Preferences.get(context, Preferences.SELECTED_PLACE)+"");
                        Log.e("SELECTED_PLACE_LEN",Preferences.getInt(context, Preferences.SELECTED_PLACE_LENGTH)+"");
                        if(!Preferences.get(context, Preferences.SELECTED_PLACE).equals("") ||
                                Preferences.get(context, Preferences.SELECTED_PLACE).equals("PLACE_CLICK")){

                            if(editTextSearchInitial.getText().length() != Preferences.getInt(mContext,Preferences.SELECTED_PLACE_LENGTH)){
                                Preferences.save(context, Preferences.SELECTED_PLACE,"SEARCHING");
                                Preferences.save(mContext,Preferences.KEY_SOURCE_LAT,currentLatitude+"");
                                Preferences.save(mContext,Preferences.KEY_SOURCE_LONG,currentLongitude+"");
                            }
                        }else{
                            Preferences.save(context, Preferences.SELECTED_PLACE,"SEARCHING");
                            Preferences.save(mContext,Preferences.KEY_SOURCE_LAT,currentLatitude+"");
                            Preferences.save(mContext,Preferences.KEY_SOURCE_LONG,currentLongitude+"");
                        }


                        if (s.toString().length() > 3) {
                            Log.e("SearchView","Visibile2");
                            if(editTextSearchInitial.getText().length() != Preferences.getInt(mContext,Preferences.SELECTED_PLACE_LENGTH)){
                                llSearchView.setVisibility(View.VISIBLE);
                                linearRecentView.setVisibility(View.GONE);

                                if (s.toString().length() % 2 == 0) {
                                    callGoogleMapAutoCompleteApi(s.toString(), "source");
                                }
                            }
                        }

                        Preferences.saveBool(mContext,Preferences.KEY_IS_SOURCE_LOCATION_EDIT,true);
                        imgCloseSource.setVisibility(View.VISIBLE);
                    } else {
                        imgCloseSource.setVisibility(View.GONE);
                    }
                } else {
                    imgCloseSource.setVisibility(View.GONE);
                    llSearchView.setVisibility(View.GONE);
                    // linearRecentView.setVisibility(View.VISIBLE);
                    // setvisibilityRecentList();
                }
            }
        });


        editTextSearchDestInitial.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean b) {

                if (b){
                    if (isScheduleON){
                        textScheduleTimeDate.setText(scheduleDateTime);
                    }else{
                        textScheduleTimeDate.setText(getString(R.string.assigning_state_edit_text_hint));

                    }

                }

                if (!isBackButtonPress) {
                    isPickUp = false;
                    textViewTitleWhere.setText(mContext.getString(R.string.assigning_state_edit_text_hint));

                    //relDestinationWhereTo.setBackground(getDrawable(R.drawable.bg_grey_corner));
                    relSourceWhereTo.setBackground(getDrawable(R.drawable.bg_grey_corner));
                    relDestinationWhereTo.setBackground(getDrawable(R.drawable.bg_menu_item_color_black));

                    Log.e("setLocation", "D-1"+Preferences.get(mContext,Preferences.SELECTED_PLACE));

                    EventBus.getDefault().post(new MessageEvent("DESTINATION"));

                    imgSetOnMapDestination.setVisibility(View.VISIBLE);
                    imgSetOnMapSource.setVisibility(View.GONE);
                    imageViewSearchGPSIcon.setImageResource(R.drawable.ic_source_front);
                    imageViewSearchInital.setImageResource(R.drawable.ic_search_black);

                    Log.e("setLocation", "D-2-" + editTextSearchInitial.getText().toString());
                    if (editTextSearchInitial.getText().toString().equals("")) {
                        editTextSearchInitial.setText(getString(R.string.current_location));
                    } else {
                        if (editTextSearchInitial.getText().toString().equals(Preferences.get(mContext, Preferences.KEY_CURRENT_LOCATION))) {
                            editTextSearchInitial.setText(getString(R.string.current_location));
                        } else if (editTextSearchInitial.getText().toString().equals(getString(R.string.current_location))) {
                            editTextSearchInitial.setText(getString(R.string.current_location));
                        } else {
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    if(Preferences.get(mContext,Preferences.SELECTED_PLACE).equals("SEARCHING")){
                                        editTextSearchInitial.setText(getString(R.string.current_location));
                                    }
                                }
                            },500);
                        }
                    }
                }
            }
        });

//AmanFocus
        editTextSearchInitial.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean b) {
                if (b){

                    if (isScheduleON){
                        textScheduleTimeDate.setText(scheduleDateTime);
                    }else{
                        textScheduleTimeDate.setText(getString(R.string.set_pickup_location));

                    }


                }
                EventBus.getDefault().post(new MessageEvent("PICKUPPPP"));
                isPickUp = true;
                textViewTitleWhere.setText(mContext.getString(R.string.set_pickup_location));
                //relSourceWhereTo.setBackground(getDrawable(R.drawable.bg_grey_corner));
                relDestinationWhereTo.setBackground(getDrawable(R.drawable.bg_grey_corner));
                relSourceWhereTo.setBackground(getDrawable(R.drawable.bg_menu_item_color_black));

                imgSetOnMapDestination.setVisibility(View.GONE);
                imgSetOnMapSource.setVisibility(View.VISIBLE);
                imageViewSearchGPSIcon.setImageResource(R.drawable.ic_search_black);
                imageViewSearchInital.setImageResource(R.drawable.ic_destination_front);

                // Hide bottom search list when focus change
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        editTextSearchDestInitial.setText("");
                        //editTextSearchDestInitial.clearFocus();
                        llSearchView.setVisibility(View.GONE);
                    }
                },500);

                //llSearchView.setVisibility(View.GONE);
                if (editTextSearchInitial.getText().toString().equals("")) {
                    editTextSearchInitial.setText("");
                } else {
                    if (editTextSearchInitial.getText().toString().equals(getString(R.string.current_location))) {
                        editTextSearchInitial.setText("");
                    }
                }


            }
        });

        imgCloseSource.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                editTextSearchInitial.setText("");
            }
        });

        imgCloseDestination.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                editTextSearchDestInitial.setText("");
            }
        });

        llWhereTo.setOnClickListener(v -> {

            manageState = ApiResponseFlags.OPEN_WHERE_TO;
            // openWhereToBotoomSheet();
            behaviorInitial.setState(BottomSheetBehavior.STATE_EXPANDED);

        });

        imgCollepseSheet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    InputMethodManager imm = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
                    imm.hideSoftInputFromWindow(imgCollepseSheet.getWindowToken(), InputMethodManager.RESULT_UNCHANGED_SHOWN);

                }catch (Exception e){

                }


                Preferences.save(context, Preferences.SELECTED_PLACE,"SEARCHING");
                Preferences.save(mContext,Preferences.KEY_SOURCE_LAT,currentLatitude+"");
                Preferences.save(mContext,Preferences.KEY_SOURCE_LONG,currentLongitude+"");

                behaviorInitial.setState(BottomSheetBehavior.STATE_COLLAPSED);
            }
        });

        behaviorInitial.setDraggable(true);
        slidingLayoutInital.setOnDragListener(new View.OnDragListener() {
            @Override
            public boolean onDrag(View view, DragEvent dragEvent) {
                Log.e("Aman--", "dragEvent+ " + dragEvent);
                return false;
            }
        });

        topBehaviour.setTopSheetCallback(new TopSheetBehavior.TopSheetCallback() {
            @Override
            public void onStateChanged(@NonNull View bottomSheet, int newState) {
                Log.d("TopBehavioue", newState + "");
            }

            @Override
            public void onSlide(@NonNull View bottomSheet, float slideOffset) {

            }
        });

        if (getIntent().getBooleanExtra("isFromRatingScreen", false)) {
            try {
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        behaviorInitial.setState(BottomSheetBehavior.STATE_COLLAPSED);
                        topBehaviour.setState(TopSheetBehavior.STATE_COLLAPSED);
                    }
                }, 100);
            } catch (Exception e12) {
                e12.printStackTrace();
            }
        }









        behaviorInitial.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override
            public void onStateChanged(@NonNull View bottomSheet, int newState) {


                if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
                    TransitionManager.beginDelayedTransition(llWhereTo, new AutoTransition());
                    llWhereTo.animate().alpha(1.0f).start();
                    llWhereDestinationForBottom.animate().alpha(0.0f).start();
                    llWhereSourceForBottom.animate().alpha(0.0f).start();
                    imgCollepseSheet.animate().alpha(0.0f).start();
                    textScheduleTimeDate.animate().alpha(0.0f).start();
                    Utils.hideKeyboard(HomeActivity.this);
                    llWhereTo.setVisibility(View.VISIBLE);
                    vvLineinitial12.setVisibility(View.VISIBLE);
                    //  imgCurrentLocation.setVisibility(View.VISIBLE);
                    llWhereSourceForBottom.setVisibility(View.GONE);
                    llWhereDestinationForBottom.setVisibility(View.GONE);
                    editTextSearchDestInitial.clearFocus();
                    Log.e("editTextSearchDestInitial KeyboardFocus", "clear");
                    editTextSearchDestInitial.setText("");
                    if (isScheduleON){
                        textScheduleTimeDate.setText(scheduleDateTime);
                    }else{
                        textScheduleTimeDate.setText(getString(R.string.assigning_state_edit_text_hint));

                    }
                    TransitionManager.beginDelayedTransition(llWhereDestinationForBottom, new AutoTransition());
                    TransitionManager.beginDelayedTransition(llWhereSourceForBottom, new AutoTransition());
                } else if (newState == BottomSheetBehavior.STATE_EXPANDED) {
                    TransitionManager.beginDelayedTransition(llWhereTo, new AutoTransition());
                    TransitionManager.beginDelayedTransition(llWhereDestinationForBottom, new AutoTransition());
                    TransitionManager.beginDelayedTransition(llWhereSourceForBottom, new AutoTransition());

                    llWhereTo.animate().alpha(0.0f).start();
                    llWhereDestinationForBottom.animate().alpha(1.0f).start();
                    llWhereSourceForBottom.animate().alpha(1.0f).start();
                    imgCollepseSheet.animate().alpha(1.0f).start();
                    textScheduleTimeDate.animate().alpha(1.0f).start();

                    llWhereTo.setVisibility(View.GONE);
                    vvLineinitial12.setVisibility(View.GONE);
                    //   imgCurrentLocation.setVisibility(View.GONE);
                    llWhereSourceForBottom.setVisibility(View.VISIBLE);
                    llWhereDestinationForBottom.setVisibility(View.VISIBLE);
                    editTextSearchDestInitial.requestFocus();
                    Utils.showKeyboard(HomeActivity.this, editTextSearchDestInitial);


                }


            }

            @Override
            public void onSlide(@NonNull View bottomSheet, float slideOffset) {


                if (slideOffset > 0.8) {
                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.plan_rounded_dialog));
                } else if (slideOffset > 0.7) {
                    llWhereTo.setAlpha(0f);
                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.plan_rounded_dialog));
                    //  imgCurrentLocation.setAlpha(0f);
                    llWhereDestinationForBottom.animate().alpha(1f).start();
                    llWhereSourceForBottom.animate().alpha(1f).start();
                    imgCollepseSheet.animate().alpha(1f).start();
                    textScheduleTimeDate.animate().alpha(1f).start();

                } else if (slideOffset > 0.6) {
                    llWhereTo.setVisibility(View.GONE);
                    vvLineinitial12.setVisibility(View.GONE);
                    llWhereDestinationForBottom.setVisibility(View.VISIBLE);
                    llWhereSourceForBottom.setVisibility(View.VISIBLE);
                    imgCollepseSheet.setVisibility(View.VISIBLE);
                    textScheduleTimeDate.setVisibility(View.VISIBLE);
                    try {
                        InputMethodManager imm = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
                        imm.hideSoftInputFromWindow(imgCollepseSheet.getWindowToken(), InputMethodManager.RESULT_UNCHANGED_SHOWN);

                    }catch (Exception e){

                    }
                    //   imgCurrentLocation.setVisibility(View.GONE);
                    llWhereTo.setAlpha(0.3f);
                    //  imgCurrentLocation.setAlpha(0.1f);
                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.rounded_dialog));
                    llWhereDestinationForBottom.animate().alpha(0.5f).start();
                    llWhereSourceForBottom.animate().alpha(0.5f).start();
                    imgCollepseSheet.animate().alpha(0.5f).start();
                    textScheduleTimeDate.animate().alpha(0.5f).start();
                } else if (slideOffset > 0.5) {
                    llWhereTo.setAlpha(0.5f);
                    //  imgCurrentLocation.setAlpha(0.3f);
                    llWhereDestinationForBottom.animate().alpha(0.5f).start();
                    llWhereSourceForBottom.animate().alpha(0.5f).start();
                    imgCollepseSheet.animate().alpha(0.5f).start();
                    textScheduleTimeDate.animate().alpha(0.5f).start();
                } else if (slideOffset > 0.4) {
                    llWhereTo.setAlpha(0.7f);
                    //  imgCurrentLocation.setAlpha(0.5f);
                    llWhereDestinationForBottom.animate().alpha(0.4f).start();
                    llWhereSourceForBottom.animate().alpha(0.4f).start();
                    imgCollepseSheet.animate().alpha(0.4f).start();
                    textScheduleTimeDate.animate().alpha(0.4f).start();
                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.rounded_dialog));

                } else if (slideOffset > 0.2) {
                    llWhereTo.setAlpha(1f);
                    //  imgCurrentLocation.setAlpha(0.7f);
                    llWhereDestinationForBottom.animate().alpha(0.2f).start();
                    llWhereSourceForBottom.animate().alpha(0.2f).start();
                    imgCollepseSheet.animate().alpha(0.2f).start();
                    textScheduleTimeDate.animate().alpha(0.2f).start();
                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.rounded_dialog));
                } else if (slideOffset == 0.0) {
                    llWhereTo.animate().alpha(1f);
                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.rounded_dialog));
                    //  imgCurrentLocation.animate().alpha(1f);
                    llWhereDestinationForBottom.animate().alpha(0f).start();
                    llWhereSourceForBottom.animate().alpha(0f).start();
                    imgCollepseSheet.animate().alpha(0f).start();
                    textScheduleTimeDate.animate().alpha(0f).start();
                }
            }
        });

        behaviorInitial.removeBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override
            public void onStateChanged(@NonNull View bottomSheet, int newState) {


                if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
                    TransitionManager.beginDelayedTransition(llWhereTo, new AutoTransition());
                    llWhereTo.animate().alpha(1.0f).start();
                    llWhereDestinationForBottom.animate().alpha(0.0f).start();
                    llWhereSourceForBottom.animate().alpha(0.0f).start();
                    imgCollepseSheet.animate().alpha(0.0f).start();
                    textScheduleTimeDate.animate().alpha(0.0f).start();
                    Utils.hideKeyboard(HomeActivity.this);
                    llWhereTo.setVisibility(View.VISIBLE);
                    //  imgCurrentLocation.setVisibility(View.VISIBLE);
                    llWhereSourceForBottom.setVisibility(View.GONE);
                    llWhereDestinationForBottom.setVisibility(View.GONE);
                    editTextSearchDestInitial.clearFocus();
                    Log.e("editTextSearchDestInitial2 KeyboardFocus", "clear");
                    editTextSearchDestInitial.setText("");

                    TransitionManager.beginDelayedTransition(llWhereDestinationForBottom, new AutoTransition());
                    TransitionManager.beginDelayedTransition(llWhereSourceForBottom, new AutoTransition());
                } else if (newState == BottomSheetBehavior.STATE_EXPANDED) {
                    TransitionManager.beginDelayedTransition(llWhereTo, new AutoTransition());
                    TransitionManager.beginDelayedTransition(llWhereDestinationForBottom, new AutoTransition());
                    TransitionManager.beginDelayedTransition(llWhereSourceForBottom, new AutoTransition());

                    llWhereTo.animate().alpha(0.0f).start();
                    llWhereDestinationForBottom.animate().alpha(1.0f).start();
                    llWhereSourceForBottom.animate().alpha(1.0f).start();
                    imgCollepseSheet.animate().alpha(1.0f).start();
                    textScheduleTimeDate.animate().alpha(1.0f).start();

                    llWhereTo.setVisibility(View.GONE);
                    //   imgCurrentLocation.setVisibility(View.GONE);
                    llWhereSourceForBottom.setVisibility(View.VISIBLE);
                    llWhereDestinationForBottom.setVisibility(View.VISIBLE);
                    editTextSearchDestInitial.requestFocus();
                    Utils.showKeyboard(HomeActivity.this, editTextSearchDestInitial);


                }


            }

            @Override
            public void onSlide(@NonNull View bottomSheet, float slideOffset) {


                if (slideOffset > 0.8) {
                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.plan_rounded_dialog));
                } else if (slideOffset > 0.7) {
                    llWhereTo.setAlpha(0f);
                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.plan_rounded_dialog));
                    //  imgCurrentLocation.setAlpha(0f);
                    llWhereDestinationForBottom.animate().alpha(1f).start();
                    llWhereSourceForBottom.animate().alpha(1f).start();
                    imgCollepseSheet.animate().alpha(1f).start();
                    textScheduleTimeDate.animate().alpha(1f).start();

                } else if (slideOffset > 0.6) {
                    llWhereTo.setVisibility(View.GONE);
                    llWhereDestinationForBottom.setVisibility(View.VISIBLE);
                    llWhereSourceForBottom.setVisibility(View.VISIBLE);
                    imgCollepseSheet.setVisibility(View.VISIBLE);
                    textScheduleTimeDate.setVisibility(View.VISIBLE);

                    //   imgCurrentLocation.setVisibility(View.GONE);
                    llWhereTo.setAlpha(0.3f);
                    //  imgCurrentLocation.setAlpha(0.1f);
                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.rounded_dialog));
                    llWhereDestinationForBottom.animate().alpha(0.5f).start();
                    llWhereSourceForBottom.animate().alpha(0.5f).start();
                    imgCollepseSheet.animate().alpha(0.5f).start();
                    textScheduleTimeDate.animate().alpha(0.5f).start();
                } else if (slideOffset > 0.5) {
                    llWhereTo.setAlpha(0.5f);
                    //  imgCurrentLocation.setAlpha(0.3f);
                    llWhereDestinationForBottom.animate().alpha(0.5f).start();
                    llWhereSourceForBottom.animate().alpha(0.5f).start();
                    imgCollepseSheet.animate().alpha(0.5f).start();
                    textScheduleTimeDate.animate().alpha(0.5f).start();
                } else if (slideOffset > 0.4) {
                    llWhereTo.setAlpha(0.7f);
                    //  imgCurrentLocation.setAlpha(0.5f);
                    llWhereDestinationForBottom.animate().alpha(0.4f).start();
                    llWhereSourceForBottom.animate().alpha(0.4f).start();
                    imgCollepseSheet.animate().alpha(0.4f).start();
                    textScheduleTimeDate.animate().alpha(0.4f).start();
                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.rounded_dialog));

                } else if (slideOffset > 0.2) {
                    llWhereTo.setAlpha(1f);
                    //  imgCurrentLocation.setAlpha(0.7f);
                    llWhereDestinationForBottom.animate().alpha(0.2f).start();
                    llWhereSourceForBottom.animate().alpha(0.2f).start();
                    imgCollepseSheet.animate().alpha(0.2f).start();
                    textScheduleTimeDate.animate().alpha(0.2f).start();
                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.rounded_dialog));
                } else if (slideOffset == 0.0) {
                    llWhereTo.animate().alpha(1f);
                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.rounded_dialog));
                    //  imgCurrentLocation.animate().alpha(1f);
                    llWhereDestinationForBottom.animate().alpha(0f).start();
                    llWhereSourceForBottom.animate().alpha(0f).start();
                    imgCollepseSheet.animate().alpha(0f).start();
                    textScheduleTimeDate.animate().alpha(0f).start();
                }
            }
        });

//        behaviorInitial.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
//            @Override
//            public void onStateChanged(@NonNull View bottomSheet, int newState) {
//
//                Log.d("SHUBHAMNEWS", newState + "");
//                if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
//                    behaviorInitial.setDraggable(true);
//                    //behaviorInitial.setAllowUserDragging(true);
//                    isBottomSheetSlide = true;
//                 //   slidingLayoutInital.animate().alpha(1f).setDuration(100);
//                    linearRecentView.setVisibility(View.GONE);
//                    llSearchView.setVisibility(View.GONE);
//                    if (topBehaviour.getState() == TopSheetBehavior.STATE_EXPANDED) {
//                        topBehaviour.setState(TopSheetBehavior.STATE_COLLAPSED);
//                    }
//                    topBarAnimation.setAlpha(1);
//                    Utils.hideSoftKeyboard(HomeActivity.this, editTextSearchDestInitial);
//                } else if (newState == BottomSheetBehavior.STATE_EXPANDED) {
//                  //  behaviorInitial.setDraggable(false);
//                    // linearRecentView.setVisibility(View.VISIBLE);
//                  //  isBottomSheetSlide = false;
//                    new Handler().postDelayed(new Runnable() {
//                        @Override
//                        public void run() {
//                            if(relativeFindDriver.getVisibility() == View.GONE){
//                          //      Utils.showKeyboard(HomeActivity.this, editTextSearchDestInitial);
//                            }
//                        }
//                    }, 300);
//                }
//            }
//
//            @Override
//            public void onSlide(@NonNull View bottomSheet, float slideOffset) {
//                int[] locationOnScreen = new int[2];
//                bottomSheet.getLocationOnScreen(locationOnScreen);
//                double newvalueWHere = 1.0 - (slideOffset);
//                double newvalue = 1.0 - (slideOffset + 0.2);
//                double newvalueForWhere = 1.0 - (slideOffset + 0.7);
//
//                bottomSheetOffset = slideOffset;
//                Log.d(
//                        "slideOffset",
//                        slideOffset + "-" + isBottomSheetSlide
//                );
//
//                if (slideOffset > 0.8) {
//                    if (isBottomSheetSlide) {
//                        Log.e("setLocation", "2-" + editTextSearchInitial.getText().toString());
//
//                        if (editTextSearchInitial.getText().toString().equals("")) {
//                            editTextSearchInitial.setText(getString(R.string.current_location));
//                        } else {
//                            if (editTextSearchInitial.getText().toString().equals(Preferences.get(mContext, Preferences.KEY_CURRENT_LOCATION))) {
//                                editTextSearchInitial.setText(getString(R.string.current_location));
//                            } else if (editTextSearchInitial.getText().toString().equals(getString(R.string.current_location))) {
//                                editTextSearchInitial.setText(getString(R.string.current_location));
//                            } else {
//                                Log.e("setLocation", "2");
//                                editTextSearchInitial.setText(Preferences.get(mContext, Preferences.KEY_CURRENT_LOCATION));
//                            }
//                        }
//
//                        Log.d("PRAAAA", "22222");
//                        //behaviorInitial.setDraggable(false);
//                        linearRecentView.setVisibility(View.VISIBLE);
//                        llSearchView.setVisibility(View.GONE);
//                        setvisibilityRecentList();
//                        editTextSearchDestInitial.requestFocus();
//                        //behaviorInitial.setState(BottomSheetBehavior.STATE_EXPANDED);
//                        //textViewRecentAddresses.setTextColor(getResources().getColor(R.color.greennew));
//                        behaviorInitial.setDraggable(false);
//                        //llWhereTo.setAlpha(0.f);
//                    }
//                } else if (slideOffset > 0.7) {
//                    //llWhereTo.setAlpha(0f);
//                } else if (slideOffset > 0.6) {
//                    //llWhereTo.setAlpha(0.1f);
//                } else if (slideOffset > 0.5) {
//                    //llWhereTo.setAlpha(0.3f);
//                } else if (slideOffset > 0.4) {
//                   // llWhereTo.setAlpha(0.5f);
//                    Log.d("SHUBHAMM0002 0.4", "0.4");
//                    llSearchView.setAlpha(0);
//                    linearRecentView.setAlpha(0);
//                    isBottomSheetSlide = true;
//                    //llTabs.animate().alpha(0f).setDuration(700);
//                } else if (slideOffset > 0.2) {
//
//                    Log.d("SHUBHAMM0002", "0.2");
//
//                    llSearchView.setAlpha(0);
//                    linearRecentView.setAlpha(0);
//                    //llTabs.animate().alpha(0f).setDuration(700);
//                } else if (slideOffset == 0.0) {
//                    Log.d("SHUBHAMM0002", "0.0");
//                    //slidingLayoutInital.animate().alpha(1f).setDuration(100);
//                    //llWhereTo.animate().alpha(1f).setDuration(700);
//                    linearRecentView.setVisibility(View.GONE);
//                    llSearchView.setVisibility(View.GONE);
//                    editTextSearchDestInitial.clearFocus();
//                    //llTabs.animate().alpha(1f).setDuration(700);
//
//                    Utils.hideKeyboard(HomeActivity.this);
//                    Log.d("AMANA", topBehaviour.getState() + "");
//
//                    new Handler().postDelayed(new Runnable() {
//                        @Override
//                        public void run() {
//                            if (bottomSheetOffset == 0.0 && topBehaviour.getPeekHeight() > 0) {
//                                Log.e("AmanRajhans", "bottomSheetOffset");
//                                Log.e("Aman new fnction ", String.valueOf(topBehaviour.getPeekHeight()));
//                                topBehaviour.setPeekHeight((int) 0);
//                                topBehaviour.setState(TopSheetBehavior.STATE_COLLAPSED);
//                            }
//                        }
//                    }, 500);
//                } else {
//                    // llTabs.animate().alpha((float) newvalue).setDuration(700);
//                    // recyclerRecentHome.animate().alpha((float) newvalue).setDuration(700);
//                    //rlAddressDest.animate().alpha((float) newvalueWHere ).setDuration(700);
//                }
//
//                if (isBottomSheetSlide) {
//                    runOnUiThread(new Runnable() {
//                        @Override
//                        public void run() {
//                            int mVal = topBarAnimation.getMeasuredHeight() - (locationOnScreen[1]);
//                            double calcualtePerce = (screenHeight / 100.0f) * 22;
//                            double mValWithPlus = mVal + calcualtePerce;
//
////                            Log.e("Amanann FINAL+cl_pickup_drop", String.valueOf(topBehaviour.getPeekHeight()));
////                            Log.e("HomeBehaviour FINAL+locationOnScreen", String.valueOf(locationOnScreen[1]));
////                            Log.e("HomeBehaviour FINAL+mVal", String.valueOf(mVal));
////                            Log.e("HomeBehaviour FINAL+calcualtePerce", String.valueOf(calcualtePerce));
////                            Log.e("HomeBehaviour FINALPEEK+mValWithPlus", String.valueOf(mValWithPlus));
////                            Log.e("HomeBehaviour FINALPEEK+slidingLayoutInital", String.valueOf(slidingLayoutInital.getMeasuredHeight()));
//
//
//                            //Log.e("Aman HomeBehaviour mValWithPlus", String.valueOf(mValWithPlus));
//                            if (mValWithPlus > topBarAnimation.getMeasuredHeight()) {
//                                Log.e("Aman-IN", String.valueOf(mVal));
//                                //Log.e("AmanRajhans","IF");
//                                topBehaviour.setPeekHeight((int) topBarAnimation.getMeasuredHeight());
//                            } else {
//                                Log.e("Aman-OUT", String.valueOf(mValWithPlus));
//                                // Log.e("AmanRajhans","ELse");
//                                // Log.e("AmanCC HomeBehaviour bottomSheetOffset", String.valueOf(bottomSheetOffset));
//                                topBehaviour.setPeekHeight((int) mValWithPlus);
//
//                                new Handler().postDelayed(new Runnable() {
//                                    @Override
//                                    public void run() {
//                                        if (bottomSheetOffset == 0.0 && topBehaviour.getPeekHeight() > 0) {
//                                            //  Log.e("AmanRajhans","postDelayed");
//                                            //  Log.e("Aman new fnction ", String.valueOf(topBehaviour.getPeekHeight() ));
//                                            topBehaviour.setPeekHeight((int) 0);
//                                            topBehaviour.setState(TopSheetBehavior.STATE_COLLAPSED);
//                                        }
//                                    }
//                                }, 500);
//                            }
//
//                            topBarAnimation.requestLayout();
//                            bottomSheet.requestLayout();
//                        }
//                    });
//
//                }
//            }
//        });

        imageViewBackSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isBackPress) {

                } else {
                    isBackPress = true;
                    onBackPressed();
                }
            }
        });

       /* //new Date picker and set 2 hours later time
        Date currentdate = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(currentdate);
        calendar.add(Calendar.HOUR, 2);
        Date currentDate = calendar.getTime();
        final SingleDateAndTimePicker singleDateAndTimePicker = findViewById(R.id.single_day_picker);

        singleDateAndTimePicker.setDefaultDate(currentDate);
        SingleDateAndTimePicker.OnDateChangedListener changeListener = (displayed, date) ->
                display(displayed, String.valueOf(date));

        singleDateAndTimePicker.addOnDateChangedListener(changeListener);*/

        //aman schedule
        ll_schedule.setOnClickListener(v -> {
            /*Intent i = new Intent(mContext, AndroidDatabaseManager.class);
            startActivity(i);*/

            openScheduleDialog();
            // slidingLayoutInital.setVisibility(View.GONE);

        });  ll_finddriver_scheduleride.setOnClickListener(v -> {
            openScheduleDialogFromFindDriver();
        });



        callHandler();


        if (!Preferences.get(mContext, Preferences.POPUP_URL).equals("") &&
                !Preferences.getBool(this, Preferences.IS_POPUP_DISPLAYED)){

            Preferences.saveBool(this, Preferences.IS_POPUP_DISPLAYED,true);
            Dialog dialog=new Dialog(mContext,android.R.style.Theme_Translucent_NoTitleBar);
            dialog.setContentView(R.layout.popup_from_api);
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            ImageView imagefromAPi=dialog.findViewById(R.id.iv_image);
            ImageView imgBack=dialog.findViewById(R.id.imgBack);
            imagefromAPi.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    String url = Preferences.get(mContext, Preferences.GOTO_URL);

                    if (!url.equalsIgnoreCase("")){
                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        intent.setData(Uri.parse(url));
                        startActivity(intent);
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                dialog.dismiss();
                            }
                        },600);


                    }else {
                        dialog.dismiss();
                    }

                }
            });
            Picasso.get().load(Preferences.get(mContext, Preferences.POPUP_URL)).into(imagefromAPi);
            dialog.show();
        }

    }




    public void openScheduleDialog() {
        SchedulebottomSheetDialog = new BottomSheetDialog(this);
        SchedulebottomSheetDialog.setContentView(R.layout.schedule_dialog_layout);
        SchedulebottomSheetDialog.setCancelable(false);
        /*SchedulebottomSheetDialog.getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|
                        WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        SchedulebottomSheetDialog.getBehavior().setDraggable(false);
        SchedulebottomSheetDialog.getBehavior().setMaxHeight(600*3);*/


        //new Date picker and set 2 hours later time
        Date currentdate = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(currentdate);
        calendar.add(Calendar.HOUR, 2);
        Date currentDate = calendar.getTime();
        final SingleDateAndTimePicker singleDateAndTimePicker = SchedulebottomSheetDialog.findViewById(R.id.single_day_picker);

        singleDateAndTimePicker.setDefaultDate(currentDate);
        SingleDateAndTimePicker.OnDateChangedListener changeListener = (displayed, date) ->
                display(displayed, String.valueOf(date));

        singleDateAndTimePicker.addOnDateChangedListener(changeListener);
        buttonScheduleTime = SchedulebottomSheetDialog.findViewById(R.id.buttonScheduleTime);
        cancelTxtView = SchedulebottomSheetDialog.findViewById(R.id.cancelTxtView);
        if (isScheduleON){
            cancelTxtView.setText(getString(R.string.set_current_date));
        }else{
            cancelTxtView.setText(getString(R.string.cancel));

        }

        cancelTxtView.setOnClickListener(v -> {
            isScheduleON = false;
            scheduleDateTime = "";
            SchedulebottomSheetDialog.dismiss();

            slidingLayoutInital.setVisibility(View.VISIBLE);
            txt_newScheduleView.setVisibility(View.VISIBLE);
            txt_scheduleTimeView.setVisibility(View.GONE);
        });

        buttonScheduleTime.setOnClickListener(v -> {

            if (!scheduleDateTime.equalsIgnoreCase("")) {
                txt_newScheduleView.setVisibility(View.GONE);
                txt_scheduleTimeView.setVisibility(View.VISIBLE);
                txt_scheduleTimeView.setText(scheduleDateTime);
                isScheduleON = true;
                SchedulebottomSheetDialog.dismiss();
                slidingLayoutInital.setVisibility(View.VISIBLE);
                long xtimeDifference = getCurretDateAndTimeForRide(scheduleDateTime);
               /* long timeDifference = getCurretDateAndTimeForRide(scheduleDateTime);
                if (timeDifference>=2){
                    txt_newScheduleView.setVisibility(View.GONE);
                    txt_scheduleTimeView.setVisibility(View.VISIBLE);
                    txt_scheduleTimeView.setText(scheduleDateTime);
                    isScheduleON = true;
                    dialogSchedule.dismiss();
                    slidingLayoutInital.setVisibility(View.VISIBLE);
                    long xtimeDifference = getCurretDateAndTimeForRide(scheduleDateTime);
                }else{

                }*/

                /* Intent i = new Intent(mContext, ScheduleSearchPickupPlaceActivity.class);
                i.putExtra("ScheduleTime", scheduleDateTime);
                startActivity(i);
                overridePendingTransition(R.anim.slide_in_bottom, R.anim.slide_out_bottom);*/
            }
        });
        SchedulebottomSheetDialog.show();
    }


    public void openScheduleDialogFromFindDriver() {
        SchedulebottomSheetDialog = new BottomSheetDialog(this);
        SchedulebottomSheetDialog.setContentView(R.layout.schedule_dialog_layout);
        SchedulebottomSheetDialog.setCancelable(false);
        SchedulebottomSheetDialog.getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|
                        WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        SchedulebottomSheetDialog.getBehavior().setDraggable(false);
        SchedulebottomSheetDialog.getBehavior().setMaxHeight(600*3);


        //new Date picker and set 2 hours later time
        Date currentdate = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(currentdate);
        calendar.add(Calendar.HOUR, 2);
        Date currentDate = calendar.getTime();
        final SingleDateAndTimePicker singleDateAndTimePicker = SchedulebottomSheetDialog.findViewById(R.id.single_day_picker);
        singleDateAndTimePicker.setDefaultDate(currentDate);
        SingleDateAndTimePicker.OnDateChangedListener changeListener = (displayed, date) ->
                display(displayed, String.valueOf(date));
        singleDateAndTimePicker.addOnDateChangedListener(changeListener);
        buttonScheduleTime = SchedulebottomSheetDialog.findViewById(R.id.buttonScheduleTime);
        cancelTxtView = SchedulebottomSheetDialog.findViewById(R.id.cancelTxtView);
        if (isScheduleON){
            cancelTxtView.setText(getString(R.string.set_current_date));
        }else{
            cancelTxtView.setText(getString(R.string.cancel));

        }

        cancelTxtView.setOnClickListener(v -> {
            isScheduleON = false;
            scheduleDateTime = "";
            SchedulebottomSheetDialog.dismiss();
            ll_now_findD_schedule.setVisibility(View.VISIBLE);
            txtfindDriverScheduleTime.setVisibility(View.GONE);
        });

        buttonScheduleTime.setOnClickListener(v -> {

            if (!scheduleDateTime.equalsIgnoreCase("")) {
                ll_now_findD_schedule.setVisibility(View.GONE);
                txtfindDriverScheduleTime.setVisibility(View.VISIBLE);
                txtfindDriverScheduleTime.setText(scheduleDateTime);
                isScheduleON = true;
                SchedulebottomSheetDialog.dismiss();
                long xtimeDifference = getCurretDateAndTimeForRide(scheduleDateTime);
               /* long timeDifference = getCurretDateAndTimeForRide(scheduleDateTime);
                if (timeDifference>=2){
                    txt_newScheduleView.setVisibility(View.GONE);
                    txt_scheduleTimeView.setVisibility(View.VISIBLE);
                    txt_scheduleTimeView.setText(scheduleDateTime);
                    isScheduleON = true;
                    dialogSchedule.dismiss();
                    slidingLayoutInital.setVisibility(View.VISIBLE);
                    long xtimeDifference = getCurretDateAndTimeForRide(scheduleDateTime);
                }else{

                }*/

                /* Intent i = new Intent(mContext, ScheduleSearchPickupPlaceActivity.class);
                i.putExtra("ScheduleTime", scheduleDateTime);
                startActivity(i);
                overridePendingTransition(R.anim.slide_in_bottom, R.anim.slide_out_bottom);*/
            }
        });
        SchedulebottomSheetDialog.show();
    }

    public long getCurretDateAndTimeForRide(String scheduleDate){
        SimpleDateFormat currentdate = new SimpleDateFormat("yyyy-MM-dd HH:mm a", Locale.getDefault());
        String cdate = currentdate.format(new Date());
        String start_date = getFormattedCurrentDateTime(cdate);
        String end_date =   getFormattedDateTime(scheduleDate);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        try {
            Date d1 = sdf.parse(start_date);
            Date d2 = sdf.parse(end_date);
            long difference_In_Time
                    = d2.getTime() - d1.getTime();
            // Calculate time difference in
            // seconds, minutes, hours, years,
            // and days

            long difference_In_Minutes = (difference_In_Time / (1000 * 60)) % 60;

            long difference_In_Hours = (difference_In_Time / (1000 * 60 * 60)) % 24;

            long difference_In_Years = (difference_In_Time / (1000l * 60 * 60 * 24 * 365));

            long difference_In_Days = (difference_In_Time / (1000 * 60 * 60 * 24)) % 365;

            // Print the date difference in
            // years, in days, in hours, in
            // minutes, and in seconds
            return difference_In_Hours;
        }
        catch (ParseException e) {
            e.printStackTrace();
        }
        return 0;
    }



    private static String getFormattedDateTime(String scheduleDateTime) {
        String date = DateOperations.parseDateChange(scheduleDateTime);
        return  DateOperations.addCalendarFieldValueToDateTime(date, 0, Calendar.HOUR);
    }  private static String getFormattedCurrentDateTime(String scheduleDateTime) {
        String date = DateOperations.CurrentDateChange(scheduleDateTime);
        return  DateOperations.addCalendarFieldValueToDateTime(date, 0, Calendar.HOUR);
    }


    //aman
    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            View view = getCurrentFocus();
            if (view != null && view instanceof EditText) {
                Rect r = new Rect();
                view.getGlobalVisibleRect(r);
                int rawX = (int)ev.getRawX();
                int rawY = (int)ev.getRawY();
                if (!r.contains(rawX, rawY)) {
                    //view.clearFocus();
                    Log.e("view KeyboardFocus", "clear");
                    //hideKeyboard(view);
                }
            }

            if (behaviorConfirm.getState()==BottomSheetBehavior.STATE_EXPANDED) {

                Rect outRect = new Rect();
                slidingLayoutConfirm.getGlobalVisibleRect(outRect);

                if(!outRect.contains((int)ev.getRawX(), (int)ev.getRawY()))
                    behaviorConfirm.setState(BottomSheetBehavior.STATE_COLLAPSED);
            }

            /*if (behaviorConfirm.getState()==BottomSheetBehavior.STATE_EXPANDED) {
                behaviorConfirm.setState(BottomSheetBehavior.STATE_COLLAPSED);

                Rect outRect = new Rect();
                slidingLayoutConfirm.getGlobalVisibleRect(outRect);

                if(!outRect.contains((int)ev.getRawX(), (int)ev.getRawY()))
                    behaviorConfirm.setState(BottomSheetBehavior.STATE_COLLAPSED);
            }*/


        }
        return super.dispatchTouchEvent(ev);
    }

    public void hideKeyboard(View view) {
        InputMethodManager inputMethodManager =(InputMethodManager)getSystemService(Activity.INPUT_METHOD_SERVICE);
        inputMethodManager.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    private void callHandler( ) {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                showLocation(false);
                callHandler( );
            }
        },5000);
    }

    private void display(String toDisplay, String date) {
        //Toast.makeText(this, toDisplay, Toast.LENGTH_SHORT).show();
        scheduleDateTime = toDisplay;

    }


    private void referralDialog(String title, String description) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_user_changelocation);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        TextView txt_referrelTitle = dialog.findViewById(R.id.lblCancelRequest);
        TextView txt_referrelDesc = dialog.findViewById(R.id.tvCancelRequestMessage);
        txt_referrelTitle.setText(title);
        txt_referrelDesc.setText(description);

        TextView btnBack = dialog.findViewById(R.id.btnBack);
        btnBack.setVisibility(View.GONE);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();

            }
        });

        TextView brnOK = dialog.findViewById(R.id.brnOK);

        brnOK.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        dialog.show();

    }

    public void backFromSearchToInitial() {
        try {
            setUpTopAndBottomBehaviourPeekHght();
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    llSearchView.setVisibility(View.GONE);
                    linearRecentView.setVisibility(View.GONE);
                }
            }, 100);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }


    public void setUpTopAndBottomBehaviourPeekHght() {

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                int totalHght = slidingLayoutInital.getMeasuredHeight();
                int totalPeekHeight = behaviorInitial.getPeekHeight();
                int finalDefaultHgt = totalHght - totalPeekHeight;

                int mVal = topBarAnimation.getMeasuredHeight() - finalDefaultHgt;
                double calcualtePerce = (screenHeight / 100.0f) * 22;
                double mValWithPlus = mVal + calcualtePerce;
                Log.d("MMMMMM", mValWithPlus + "");
                topBehaviour.setPeekHeight((int) 0);

                behaviorInitial.setPeekHeight((int) totalPeekHeight);

                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        behaviorInitial.setState(BottomSheetBehavior.STATE_COLLAPSED);
                        topBehaviour.setState(TopSheetBehavior.STATE_COLLAPSED);
                    }
                }, 100);


                topBarAnimation.requestLayout();
            }
        }, 100);
    }

    private ArrayList findUnAskedPermissions(ArrayList wanted) {
        ArrayList result = new ArrayList();

        for (Object perm : wanted) {
            if (!hasPermission((String) perm)) {
                result.add(perm);
            }
        }

        return result;
    }

    private boolean hasPermission(String permission) {
        if (canMakeSmores()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                return (checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED);
            }
        }
        return true;
    }

    private boolean canMakeSmores() {
        return (Build.VERSION.SDK_INT > Build.VERSION_CODES.LOLLIPOP_MR1);
    }

    // Open Find a Driver Layout
    public void openFindADriverScreen() {
        if (isScheduleON){
            ll_now_findD_schedule.setVisibility(View.GONE);
            txtfindDriverScheduleTime.setVisibility(View.VISIBLE);
            txtfindDriverScheduleTime.setText(scheduleDateTime);
        }else{
            ll_now_findD_schedule.setVisibility(View.VISIBLE);
            txtfindDriverScheduleTime.setText("");
            txtfindDriverScheduleTime.setVisibility(View.GONE);

        }

        whereToLayout.setVisibility(View.GONE);
        menuImgView.setVisibility(View.GONE);
        txt_main_heading.setVisibility(View.GONE);
        menuImgViewForNoInternet.setVisibility(View.GONE);
        relativeFindDriver.setVisibility(View.VISIBLE);

        sourceLatitude = Double.parseDouble(Preferences.get(this, Preferences.KEY_SOURCE_LAT));
        sourceLongitude = Double.parseDouble(Preferences.get(this, Preferences.KEY_SOURCE_LONG));
        destinationLatitude = Double.parseDouble(Preferences.get(this, Preferences.KEY_DESTINATION_LAT));
        destinationLongitude = Double.parseDouble(Preferences.get(this, Preferences.KEY_DESTINATION_LONG));


        String destinationName = Preferences.get(this, Preferences.KEY_DESTINATION_NAME);
        String sourceName = Preferences.get(this, Preferences.KEY_SOURCE_NAME);
        textViewDestSearchNew.setText(destinationName);
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                isToLong = false;
                callApiOpenStreetPolyline();
                callApiGetRegionFare();
            }
        });
        behaviorInitial.setState(BottomSheetBehavior.STATE_COLLAPSED);
    }

    private void openWhereToBotoomSheet(){
        try {
            no_regionDriver_info_layout.setVisibility(View.GONE);
            isPickUp = false;
            isBottomSheetSlide = true;
            behaviorInitial.setState(BottomSheetBehavior.STATE_EXPANDED);
            editTextSearchDestInitial.setText("");

            new Handler().post(new Runnable() {
                @Override
                public void run() {
                    Log.e("AmanRajhans", "llWhereTo");
                    topBehaviour.setPeekHeight((int) topBarAnimation.getMeasuredHeight());
                    topBarAnimation.requestLayout();
                }
            });
        } catch (Exception e12) {
            e12.printStackTrace();
        }
    }

    public void whereToInitialScreen() {
        //amnchange
        mMarkerList.clear();
        whereToLayout.setVisibility(View.VISIBLE);
        menuImgView.setVisibility(View.VISIBLE);
        txt_main_heading.setVisibility(View.VISIBLE);
        relativeFindDriver.setVisibility(View.GONE);
        no_regionDriver_info_layout.setVisibility(View.GONE);
        if (pathToDropLocationPolyline != null) {
            pathToDropLocationPolyline.remove();
        }
        mMap.clear();
        clearCustomerMarkers();

        if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
            currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
            currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
        }
        LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
        mMap.moveCamera(CameraUpdateFactory.newLatLng(currentLocation));
        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 14.0f), 800, null);

    }

    // Open Place Picket Layout
    public void openPlacePicker() {
        showLocation(false);
        whereToLayout.setVisibility(View.GONE);
        menuImgView.setVisibility(View.GONE);
        txt_main_heading.setVisibility(View.GONE);
        llPlacePickerMain.setVisibility(View.VISIBLE);

        if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
            currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
            currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
        }
        LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
        if(isPickUp){
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 14));
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 17.0f), 800, null);
            markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_source));
            btnConfirmDestinationOnSetOnMap.setText(getString(R.string.confirm_location));
            btnConfirmNoRegionOnSetOnMap.setText(getString(R.string.confirm_location));
        }else{
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 18));
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 15.0f), 800, null);

            markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_destination));
            btnConfirmDestinationOnSetOnMap.setText(getString(R.string.confirm_destination));
            btnConfirmNoRegionOnSetOnMap.setText(getString(R.string.confirm_destination));

        }
    }

    public void setOnMapSourceClick(){
        Log.e("MapPadding","4");
        mMap.setPadding(0, 0, 0, 0);

        if(pathToDropLocationPolyline != null){
            pathToDropLocationPolyline.remove();
        }
        clearCustomerMarkers();
        isFromMarkerClick = false;
        imgCurrentLocation.setVisibility(View.GONE);
        google_logo.setVisibility(View.GONE);
        rr_blur_toolbar.setVisibility(View.GONE);
        manageState = ApiResponseFlags.OPEN_PLACE_SOURCE;; // Open Set on Map click on source
        Utils.hideKeyboard(HomeActivity.this);
        isPickUp = true;
        openPlacePicker();
    }

    public void setOnMapDestinationClick(){
        Log.e("MapPadding","5");
        mMap.setPadding(0, 0, 0, 0);


        if(pathToDropLocationPolyline != null){
            pathToDropLocationPolyline.remove();
        }
        clearCustomerMarkers();
        isFromMarkerClick = false;
        //drawerLayout.setFitsSystemWindows(false);
        imgCurrentLocation.setVisibility(View.GONE);
        google_logo.setVisibility(View.GONE);
        rr_blur_toolbar.setVisibility(View.GONE);
        manageState = ApiResponseFlags.OPEN_PLACE_DEST; // Open Set on Map click on destination
        Utils.hideKeyboard(HomeActivity.this);
        /*isPickUp = false;
        Preferences.save(mContext,Preferences.KEY_SOURCE_NAME,editTextSearchInitial.getText().toString());
        Intent intent = new PlacePicker.IntentBuilder()
                .setLatLong(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE)), Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE)))
                .showLatLong(true)
                .setIsSoruce(2)
                .setMapType(MapType.NORMAL)
                .build(HomeActivity.this);
        startActivityForResult(intent,2022);*/

        isPickUp = false;
        openPlacePicker();
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        Log.e("screenHeight==",screenHeight+"");
        int padding = (int) (screenHeight / 100.0f) * 42;
        mMap.setPadding(0,0,0,padding);
        mMap.setOnMarkerClickListener(this);

        // Add a marker in Sydney and move the camera
        mMap.getUiSettings().setMapToolbarEnabled(false);

        if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
            currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
            currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
        }
        LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);

        clearCurrentLocationMarker();
        //addCurrentLocationList(addCurrentLocationMarker(mMap,currentLocation));

        mMap.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style_json));
        //mMap.moveCamera(CameraUpdateFactory.newLatLng(currentLocation));

        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 14.0f), 900, null);



        mMap.getUiSettings().setMyLocationButtonEnabled(false);
        mMap.getUiSettings().setCompassEnabled(false);
        mMap.getUiSettings().setRotateGesturesEnabled(false);

        mMap.getUiSettings().setScrollGesturesEnabled(false);
        mMap.getUiSettings().setScrollGesturesEnabledDuringRotateOrZoom(false);

        Preferences.save(mContext,Preferences.KEY_SOURCE_LAT,currentLatitude+"");
        Preferences.save(mContext,Preferences.KEY_SOURCE_LONG,currentLongitude+"");
        callGetSetting();
        callApiFindDriverNearMe();

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                updateTabAddress();
            }
        },500);


        new MapStateListener(mMap, mapTouchFragment, this) {
            @Override
            public void onMapTouched() {

            }

            @Override
            public void onMapReleased() {
                // Map released
            }

            @Override
            public void onMapUnsettled() {
                // Map unsettled
            }

            @Override
            public void onMapSettled() {
                // Map settled

                float dis = Utils.distanceFrom_in_Km(currentLatitude,currentLongitude,mMap.getCameraPosition().target.latitude,mMap.getCameraPosition().target.longitude);
                Log.e("cameramoveeee","testset"+dis);
                if(dis > 200){
                    // imgCurrentLocation.setVisibility(View.VISIBLE);
                }else{
                    //  imgCurrentLocation.setVisibility(View.INVISIBLE);
                }
            }
        };

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        mMap.setMyLocationEnabled(true);

        mMap.setOnCameraMoveListener(new GoogleMap.OnCameraMoveListener() {
            @Override
            public void onCameraMove() {
                if(llPlacePickerMain.getVisibility() == View.VISIBLE){
                    markerSadowImageView.setVisibility(View.VISIBLE);
                }
            }
        });


        mMap.setOnCameraMoveListener(new GoogleMap.OnCameraMoveListener() {
            @Override
            public void onCameraMove() {
                int zoomLevel = (int) mMap.getCameraPosition().zoom;
                if(previousZoomLevel != (int) mMap.getCameraPosition().zoom)
                {
                    mMap.getUiSettings().setScrollGesturesEnabled(false);
                    mMap.getUiSettings().setScrollGesturesEnabledDuringRotateOrZoom(false);
                }
                previousZoomLevel = (int) mMap.getCameraPosition().zoom;
            }
        });

        mMap.setOnCameraIdleListener(new GoogleMap.OnCameraIdleListener() {
            @Override
            public void onCameraIdle() {
                mMap.getUiSettings().setScrollGesturesEnabled(true);
                mMap.getUiSettings().setScrollGesturesEnabledDuringRotateOrZoom(true);

                int zoomLevel = (int) mMap.getCameraPosition().zoom;
                Log.e("shubham-zoomLevel",zoomLevel+"");

                if(mMarkerList != null && mMarkerList.size()>0){
                    for (int i = 0; i < mMarkerList.size(); i++) {
                        mMarkerList.get(i).getMarker().remove();
                        int finalI = i;
                        if(zoomLevel  <= 12){
                            Log.e("zoomLevel 120",zoomLevel+"");
                            mMarkerList.get(finalI).setMarker(addCarMarkerAndGet(new LatLng(mMarkerList.get(finalI).getLatitude(),
                                    mMarkerList.get(finalI).getLongitude())));

                            Glide.with(mContext)
                                    .asBitmap()
                                    .load(mMarkerList.get(i).getHistory_icon())
                                    .into(new CustomTarget<Bitmap>(35,67) {
                                        @Override
                                        public void onResourceReady(@NonNull Bitmap resource11, @Nullable Transition<? super Bitmap> transition) {
                                            mMarkerList.get(finalI).getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(resource11));
                                            if(newLatLngRide != null && pastLatLngRide != null){
                                                float rotation = getRotation(pastLatLngRide,newLatLngRide);
                                                if (!Float.isNaN(rotation)) {
                                                    mMarkerList.get(finalI).getMarker().setRotation(rotation);
                                                }
                                            }
                                            Log.e("onResourceReady","fsdfdsfds");

                                        }

                                        @Override
                                        public void onLoadCleared(@Nullable Drawable placeholder) {
                                            Log.e("sdfdsfds","fsdfdsfds");
                                        }

                                    });
                        }
                        else if(zoomLevel <= 14){
                            Log.e("zoomLevel14",zoomLevel+"");
                            mMarkerList.get(finalI).setMarker(addCarMarkerAndGet(new LatLng(mMarkerList.get(finalI).getLatitude(),
                                    mMarkerList.get(finalI).getLongitude())));

                            Glide.with(mContext)
                                    .asBitmap()
                                    .load(mMarkerList.get(i).getHistory_icon())
                                    .into(new CustomTarget<Bitmap>(40,76) {
                                        @Override
                                        public void onResourceReady(@NonNull Bitmap resource11, @Nullable Transition<? super Bitmap> transition) {
                                            mMarkerList.get(finalI).getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(resource11));
                                            if(newLatLngRide != null && pastLatLngRide != null){
                                                float rotation = getRotation(pastLatLngRide,newLatLngRide);
                                                if (!Float.isNaN(rotation)) {
                                                    mMarkerList.get(finalI).getMarker().setRotation(rotation);
                                                }
                                            }
                                            Log.e("onResourceReady","fsdfdsfds");
                                        }

                                        @Override
                                        public void onLoadCleared(@Nullable Drawable placeholder) {
                                            Log.e("sdfdsfds","fsdfdsfds");
                                        }

                                    });
                        }
                        else if(zoomLevel <= 16){
                            Log.e("zoomLevel16",zoomLevel+"");
                            mMarkerList.get(finalI).setMarker(addCarMarkerAndGet(new LatLng(mMarkerList.get(finalI).getLatitude(),
                                    mMarkerList.get(finalI).getLongitude())));


                            Glide.with(mContext)
                                    .asBitmap()
                                    .load(mMarkerList.get(i).getHistory_icon())
                                    .into(new CustomTarget<Bitmap>(50,95) {
                                        @Override
                                        public void onResourceReady(@NonNull Bitmap resource11, @Nullable Transition<? super Bitmap> transition) {
                                            mMarkerList.get(finalI).getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(resource11));
                                            if(newLatLngRide != null && pastLatLngRide != null){
                                                float rotation = getRotation(pastLatLngRide,newLatLngRide);
                                                if (!Float.isNaN(rotation)) {
                                                    mMarkerList.get(finalI).getMarker().setRotation(rotation);
                                                }
                                            }
                                            Log.e("onResourceReady","fsdfdsfds");

                                        }

                                        @Override
                                        public void onLoadCleared(@Nullable Drawable placeholder) {
                                            Log.e("sdfdsfds","fsdfdsfds");
                                        }

                                    });
                        }
                        else if(zoomLevel  <= 21){
                            Log.e("zoomLevel18",zoomLevel+"");
                            mMarkerList.get(finalI).setMarker(addCarMarkerAndGet(new LatLng(mMarkerList.get(finalI).getLatitude(),
                                    mMarkerList.get(finalI).getLongitude())));

                            Glide.with(mContext)
                                    .asBitmap()
                                    .load(mMarkerList.get(i).getHistory_icon())
                                    .into(new CustomTarget<Bitmap>(60,114) {
                                        @Override
                                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                            mMarkerList.get(finalI).getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(resource));
                                            if(newLatLngRide != null && pastLatLngRide != null){
                                                float rotation = getRotation(pastLatLngRide,newLatLngRide);
                                                if (!Float.isNaN(rotation)) {
                                                    mMarkerList.get(finalI).getMarker().setRotation(rotation);
                                                }
                                            }
                                        }

                                        @Override
                                        public void onLoadCleared(@Nullable Drawable placeholder) {
                                        }
                                    });
                        }
                    }
                }


                if(mDriverList != null && mDriverList.size()>0){
                    for (int i = 0; i < mDriverList.size(); i++) {
                        if(Objects.equals(vehiclesRegionAdapter.getSelectedRegion().getVehicleType(), mDriverList.get(i).getVehicleType())){
                            mDriverList.get(i).getMarker().remove();
                            int finalI = i;
                            if(zoomLevel  <= 12){
                                Log.e("zoomLevel 120",zoomLevel+"");
                                mDriverList.get(finalI).setMarker(addCarMarkerAndGet(new LatLng(mDriverList.get(finalI).getLatitude(),
                                        mDriverList.get(finalI).getLongitude())));

                                Glide.with(mContext)
                                        .asBitmap()
                                        .load(mDriverList.get(i).getHistoryIcon())
                                        .into(new CustomTarget<Bitmap>(35,67) {
                                            @Override
                                            public void onResourceReady(@NonNull Bitmap resource11, @Nullable Transition<? super Bitmap> transition) {
                                                mDriverList.get(finalI).getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(resource11));
                                                if(newLatLngRide != null && pastLatLngRide != null){
                                                    float rotation = getRotation(pastLatLngRide,newLatLngRide);
                                                    if (!Float.isNaN(rotation)) {
                                                        mDriverList.get(finalI).getMarker().setRotation(rotation);
                                                    }
                                                }
                                                Log.e("onResourceReady","fsdfdsfds");

                                            }

                                            @Override
                                            public void onLoadCleared(@Nullable Drawable placeholder) {
                                                Log.e("sdfdsfds","fsdfdsfds");
                                            }

                                        });
                            }
                            else if(zoomLevel <= 14){
                                Log.e("zoomLevel14",zoomLevel+"");
                                mDriverList.get(finalI).setMarker(addCarMarkerAndGet(new LatLng(mDriverList.get(finalI).getLatitude(),
                                        mDriverList.get(finalI).getLongitude())));

                                Glide.with(mContext)
                                        .asBitmap()
                                        .load(mDriverList.get(i).getHistoryIcon())
                                        .into(new CustomTarget<Bitmap>(40,76) {
                                            @Override
                                            public void onResourceReady(@NonNull Bitmap resource11, @Nullable Transition<? super Bitmap> transition) {
                                                mDriverList.get(finalI).getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(resource11));
                                                if(newLatLngRide != null && pastLatLngRide != null){
                                                    float rotation = getRotation(pastLatLngRide,newLatLngRide);
                                                    if (!Float.isNaN(rotation)) {
                                                        mDriverList.get(finalI).getMarker().setRotation(rotation);
                                                    }
                                                }
                                                Log.e("onResourceReady","fsdfdsfds");
                                            }

                                            @Override
                                            public void onLoadCleared(@Nullable Drawable placeholder) {
                                                Log.e("sdfdsfds","fsdfdsfds");
                                            }

                                        });
                            }
                            else if(zoomLevel <= 16){
                                Log.e("zoomLevel16",zoomLevel+"");
                                mDriverList.get(finalI).setMarker(addCarMarkerAndGet(new LatLng(mDriverList.get(finalI).getLatitude(),
                                        mDriverList.get(finalI).getLongitude())));


                                Glide.with(mContext)
                                        .asBitmap()
                                        .load(mDriverList.get(i).getHistoryIcon())
                                        .into(new CustomTarget<Bitmap>(50,95) {
                                            @Override
                                            public void onResourceReady(@NonNull Bitmap resource11, @Nullable Transition<? super Bitmap> transition) {
                                                mDriverList.get(finalI).getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(resource11));
                                                if(newLatLngRide != null && pastLatLngRide != null){
                                                    float rotation = getRotation(pastLatLngRide,newLatLngRide);
                                                    if (!Float.isNaN(rotation)) {
                                                        mDriverList.get(finalI).getMarker().setRotation(rotation);
                                                    }
                                                }
                                                Log.e("onResourceReady","fsdfdsfds");

                                            }

                                            @Override
                                            public void onLoadCleared(@Nullable Drawable placeholder) {
                                                Log.e("sdfdsfds","fsdfdsfds");
                                            }

                                        });
                            }
                            else if(zoomLevel  <= 21){
                                Log.e("zoomLevel18",zoomLevel+"");
                                mDriverList.get(finalI).setMarker(addCarMarkerAndGet(new LatLng(mDriverList.get(finalI).getLatitude(),
                                        mDriverList.get(finalI).getLongitude())));

                                Glide.with(mContext)
                                        .asBitmap()
                                        .load(mDriverList.get(i).getHistoryIcon())
                                        .into(new CustomTarget<Bitmap>(60,114) {
                                            @Override
                                            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                                mDriverList.get(finalI).getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(resource));
                                                if(newLatLngRide != null && pastLatLngRide != null){
                                                    float rotation = getRotation(pastLatLngRide,newLatLngRide);
                                                    if (!Float.isNaN(rotation)) {
                                                        mDriverList.get(finalI).getMarker().setRotation(rotation);
                                                    }
                                                }
                                            }

                                            @Override
                                            public void onLoadCleared(@Nullable Drawable placeholder) {
                                            }
                                        });
                            }
                        }
                    }
                }

                if(llPlacePickerMain.getVisibility() == View.VISIBLE){
                    markerSadowImageView.setVisibility(View.GONE);
                    LatLng latLng = mMap.getCameraPosition().target;
                    callGetCityApiOnSetOnMap(latLng.latitude,latLng.longitude);
                    Utils.vibration(mContext);
                }
            }
        });
    }

    public Bitmap getResizedBitmap(Bitmap bm, int newWidth, int newHeight) {
        int width = bm.getWidth();
        int height = bm.getHeight();
        float scaleWidth = ((float) newWidth) / width;
        float scaleHeight = ((float) newHeight) / height;
        // CREATE A MATRIX FOR THE MANIPULATION
        Matrix matrix = new Matrix();
        // RESIZE THE BIT MAP
        matrix.postScale(scaleWidth, scaleHeight);

        // "RECREATE" THE NEW BITMAP
        Bitmap resizedBitmap = Bitmap.createBitmap(
                bm, 0, 0, width, height, matrix, false);

        bm.recycle();
        return resizedBitmap;
    }

    private void setMarkerBounce(final Marker marker) {
        final Handler handler = new Handler();
        final long startTime = SystemClock.uptimeMillis();
        final long duration = 2000;
        final Interpolator interpolator = new BounceInterpolator();
        handler.post(new Runnable() {
            @Override
            public void run() {
                long elapsed = SystemClock.uptimeMillis() - startTime;
                float t = Math.max(1 - interpolator.getInterpolation((float) elapsed/duration), 0);
                marker.setAnchor(0.5f, 1.0f +  t);

                if (t > 0.0) {
                    handler.postDelayed(this, 16);
                } else {
                    setMarkerBounce(marker);
                }
            }
        });
    }

    Timer findDriverETATimer;
    TimerTask findDriverETATimerTaskETA;
    public void findDriverETATimerStart() {
        //  cancelFindDriverETATime();
        try {
            findDriverETATimer = new Timer();
            findDriverETATimerTaskETA = new TimerTask() {
                @Override
                public void run() {
                    try {
                        if(rideTime.equals("")){
                            callApiFindDriverNearMe();
                        }else{
                            if(llPlacePickerMain.getVisibility() != View.VISIBLE){
                                callGetRegionFareLoop();
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
            findDriverETATimer.scheduleAtFixedRate(findDriverETATimerTaskETA, 10000, 10000);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void cancelFindDriverETATime() {
        try {
            if (findDriverETATimerTaskETA != null) {
                findDriverETATimerTaskETA.cancel();
                findDriverETATimerTaskETA = null;
            }
            if (findDriverETATimer != null) {
                findDriverETATimer.cancel();
                findDriverETATimer.purge();
                findDriverETATimer = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void callApiFindDriverNearMe() {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

                HashMap<String, String> params = new HashMap<>();
                params.put("client_id", "EEBUOvQq7RRJBxJm");
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
                params.put("latitude", currentLatitude + "");
                params.put("promo_to_apply", "-1");
                params.put("longitude", currentLongitude + "");

                new HomeUtil().putDefaultParams(params);
                Log.i("FindADriver-Prams", "" + new JSONObject(params));
                Log.i("Timer", "-10 sec" );

                Call<NearDriverModel> resultCall = apiInterface.getDriverNearBy(params);
                resultCall.enqueue(new Callback<NearDriverModel>() {
                    @Override
                    public void onResponse(Call<NearDriverModel> call, Response<NearDriverModel> response) {
                        try {

                            if (response.code() ==200) {

                                if (response.body().getFlag() ==200) {
                                    Gson gson = new GsonBuilder().create();
                                    String myJson = gson.toJson(response.body());
                                    Log.i("LookupDriver", ""+myJson);

                                    if(tvLogs != null){
                                        runOnUiThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
                                                String currentDateandTime = sdf.format(new Date());

                                                //append the new text to the bottom of the TextView
                                                tvLogs.append(currentDateandTime+" ~ "+myJson+"\n**********************\n");

                                                //scroll chat all the way to the bottom of the text
                                                //HOWEVER, this won't scroll all the way down !!!
                                                //chat_ScrollView.fullScroll(View.FOCUS_DOWN);

                                                //INSTEAD, scroll all the way down with:
                                                scView.post(new Runnable()
                                                {
                                                    public void run()
                                                    {
                                                        scView.fullScroll(View.FOCUS_DOWN);
                                                    }
                                                });
                                            }
                                        });

                                    }


                                    Bitmap bmp = BitmapFactory.decodeResource(mContext.getResources(),
                                            R.drawable.ic_car_marker);


                                    if (mMarkerList!= null && mMarkerList.size() == 0) {
                                        Log.e("Inside LookupAPI","LookupAPI");
                                        mMarkerList = response.body().getData();
                                        for (int i = 0; i < response.body().getData().size(); i++) {
                                            int finalI = i;
                                            int zoomLevel = (int) mMap.getCameraPosition().zoom;
                                            //Log.e("zoomLevel",zoomLevel+"");
                                            if(zoomLevel  <= 12){
                                                Log.e("zoomLevel 12",zoomLevel+"");

                                                mMarkerList.get(finalI).setMarker(addCarMarkerAndGet(new LatLng(mMarkerList.get(finalI).getLatitude(),
                                                        mMarkerList.get(finalI).getLongitude())));

                                                Glide.with(mContext)
                                                        .asBitmap()
                                                        .load(mMarkerList.get(i).getHistory_icon())
                                                        .into(new CustomTarget<Bitmap>(10,10) {
                                                            @Override
                                                            public void onResourceReady(@NonNull Bitmap resource11, @Nullable Transition<? super Bitmap> transition) {
                                                                mMarkerList.get(finalI).getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(resource11));
                                                                Log.e("onResourceReady","fsdfdsfds");

                                                            }

                                                            @Override
                                                            public void onLoadCleared(@Nullable Drawable placeholder) {
                                                                Log.e("sdfdsfds","fsdfdsfds");
                                                            }

                                                        });
                                            }
                                            else if(zoomLevel <= 14){
                                                Log.e("zoomLevel14",zoomLevel+"");
                                                mMarkerList.get(finalI).setMarker(addCarMarkerAndGet(new LatLng(mMarkerList.get(finalI).getLatitude(),
                                                        mMarkerList.get(finalI).getLongitude())));

                                                Glide.with(mContext)
                                                        .asBitmap()
                                                        .load(mMarkerList.get(i).getHistory_icon())
                                                        .into(new CustomTarget<Bitmap>(40,57) {
                                                            @Override
                                                            public void onResourceReady(@NonNull Bitmap resource11, @Nullable Transition<? super Bitmap> transition) {
                                                                mMarkerList.get(finalI).getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(resource11));
                                                                Log.e("onResourceReady","fsdfdsfds");

                                                            }

                                                            @Override
                                                            public void onLoadCleared(@Nullable Drawable placeholder) {
                                                                Log.e("sdfdsfds","fsdfdsfds");
                                                            }

                                                        });
                                            }
                                            else if(zoomLevel <= 16){
                                                Log.e("zoomLevel16",zoomLevel+"");
                                                mMarkerList.get(finalI).setMarker(addCarMarkerAndGet(new LatLng(mMarkerList.get(finalI).getLatitude(),
                                                        mMarkerList.get(finalI).getLongitude())));

                                                Glide.with(mContext)
                                                        .asBitmap()
                                                        .load(mMarkerList.get(i).getHistory_icon())
                                                        .into(new CustomTarget<Bitmap>(50,95) {
                                                            @Override
                                                            public void onResourceReady(@NonNull Bitmap resource11, @Nullable Transition<? super Bitmap> transition) {
                                                                mMarkerList.get(finalI).getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(resource11));
                                                                Log.e("onResourceReady","fsdfdsfds");

                                                            }

                                                            @Override
                                                            public void onLoadCleared(@Nullable Drawable placeholder) {
                                                                Log.e("sdfdsfds","fsdfdsfds");
                                                            }

                                                        });
                                            }
                                            else if(zoomLevel  <= 18){
                                                Log.e("zoomLevel18",zoomLevel+"");
                                                mMarkerList.get(finalI).setMarker(addCarMarkerAndGet(new LatLng(mMarkerList.get(finalI).getLatitude(),
                                                        mMarkerList.get(finalI).getLongitude())));

                                                Glide.with(mContext)
                                                        .asBitmap()
                                                        .load(mMarkerList.get(i).getHistory_icon())
                                                        .into(new CustomTarget<Bitmap>(60,110) {
                                                            @Override
                                                            public void onResourceReady(@NonNull Bitmap resource11, @Nullable Transition<? super Bitmap> transition) {
                                                                mMarkerList.get(finalI).getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(resource11));
                                                                Log.e("onResourceReady","fsdfdsfds");
                                                            }

                                                            @Override
                                                            public void onLoadCleared(@Nullable Drawable placeholder) {
                                                                Log.e("sdfdsfds","fsdfdsfds");
                                                            }

                                                        });
                                            }
                                        }
                                    }
                                    else{
                                        for (int i = 0; i < mMarkerList.size(); i++) {
                                            for (int j = 0; j < response.body().getData().size(); j++) {
                                                if(Objects.equals(mMarkerList.get(i).getDriverId(), response.body().getData().get(j).getDriverId())){
                                                    //Log.e("CarMoveee","chall");

                                                    pastLatLngRide = new LatLng(mMarkerList.get(i).getLatitude(),
                                                            mMarkerList.get(i).getLongitude());

                                                    SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
                                                    String currentDateandTime = sdf.format(new Date());

                                                    //append the new text to the bottom of the TextView
                                                    tvLogs.append(currentDateandTime+" ~ pastLatLng = "+mMarkerList.get(i).getLatitude()+","+
                                                            mMarkerList.get(i).getLongitude()+"\n**********************\n");

                                                    int finalJ = j;
                                                    runOnUiThread(new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
                                                            String currentDateandTime = sdf.format(new Date());

                                                            //append the new text to the bottom of the TextView
                                                            tvLogs.append(currentDateandTime+" ~ newlatlng = "+response.body().getData().get(finalJ).getLatitude()+""+
                                                                    response.body().getData().get(finalJ).getLongitude()+"\n**********************\n");

                                                            //INSTEAD, scroll all the way down with:
                                                            scView.post(new Runnable()
                                                            {
                                                                public void run()
                                                                {
                                                                    scView.fullScroll(View.FOCUS_DOWN);
                                                                }
                                                            });
                                                        }
                                                    });

                                                    newLatLngRide = new LatLng( response.body().getData().get(j).getLatitude(),
                                                            response.body().getData().get(j).getLongitude());
                                                    updateBusLocation("3",pastLatLngRide, newLatLngRide,mMarkerList.get(i).getMarker());
                                                    mMarkerList.get(i).setLatitude(response.body().getData().get(j).getLatitude());
                                                    mMarkerList.get(i).setLongitude(response.body().getData().get(j).getLongitude());
                                                }
                                            }
                                        }
                                    }
                                }else if (response.body().getFlag() ==603) {
                                    logoutUser();
                                    cancelFindDriverETATime();
                                }
                                else if(response.code()==ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
                                    if (!isDialodShow()){
                                        somethingWentWrongDialog();
                                    }

                                }
                            }
                            else if(response.code()==ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    response.code()==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                                com.inride.android.Utils.Utils.logoutUser(mContext, HomeActivity.this);
                                cancelFindDriverETATime();
                            } else if(response.code()==ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                                if (!isDialodShow()){
                                    somethingWentWrongDialog();
                                }

                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onFailure(Call<NearDriverModel> call, Throwable t) {
                        t.printStackTrace();
                        if (!isDialodShow()){
                            somethingWentWrongDialog();
                        }

                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private final Marker addCarMarkerAndGet(LatLng latLng) {
        BitmapDescriptor var10000 = BitmapDescriptorFactory.fromBitmap(MapUtils.INSTANCE.getCarBitmap((Context)this));
        Intrinsics.checkNotNullExpressionValue(var10000, "BitmapDescriptorFactory.…Utils.getCarBitmap(this))");
        BitmapDescriptor bitmapDescriptor = var10000;
        GoogleMap var3 = this.mMap;
        if (var3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("googleMap");
        }

        return var3.addMarker((new MarkerOptions()).position(latLng).flat(true).icon(bitmapDescriptor));
    }

    private final void updateBusLocation(String type,final LatLng pastLatLng, final LatLng newLatLng, final Marker marker) {
        tvLogs.append("Type---"+type);
        float[] dist = new float[1];
        Location.distanceBetween(pastLatLng.latitude, pastLatLng.longitude, newLatLng.latitude, newLatLng.longitude, dist);
        if ((dist[0] < 50)) {
            return;
        }
        Log.d("MAPS", "Distance" + dist[0]);
        ValueAnimator valueAnimator = AnimationCarUtils.INSTANCE.carAnimator();
        valueAnimator.addUpdateListener((ValueAnimator.AnimatorUpdateListener)(new ValueAnimator.AnimatorUpdateListener() {
            public final void onAnimationUpdate(ValueAnimator va) {
                if (newLatLng != null && pastLatLng != null) {
                    float multiplier = va.getAnimatedFraction();
                    LatLng nextLocation = new LatLng((double)multiplier * newLatLng.latitude + (1 - multiplier) * pastLatLng.latitude, multiplier * newLatLng.longitude + (1 - multiplier) * pastLatLng.longitude);
                    marker.setPosition(nextLocation);
                    float rotation = getRotation(pastLatLng, nextLocation);
                    if (!Float.isNaN(rotation)) {
                        marker.setRotation(rotation);
                    }
                    marker.setAnchor(0.5F, 0.5F);
                    marker.showInfoWindow();
                }
            }
        }));
        valueAnimator.start();

    }


    public void setProfileData() {
        String userName =    Preferences.get(HomeActivity.this, Preferences.USER_NAME);
        String userImage =    Preferences.get(HomeActivity.this, Preferences.USER_IMAGE);

        if(!TextUtils.isEmpty(userName)) {
            txt_TextUserName.setVisibility(View.VISIBLE);
            txt_TextUserName.setText(userName);
        } else{
            txt_TextUserName.setVisibility(View.GONE);
        }
        if(!"".equalsIgnoreCase(userImage)) {
            Picasso.get()
                    .load(userImage)
                    .error(R.drawable.ic_driver)
                    .placeholder(R.drawable.ic_driver)
                    .into(RIUserImage);
        }
        else {
            RIUserImage.setImageDrawable(ContextCompat.getDrawable(this,R.drawable.ic_driver));
        }
    }


    @Override
    protected void onResume() {
        super.onResume();
        showLocation(false);
        callApiOpenStreetGeoCode();
        setProfileData();


    }

    public void callFetchAddress(String type) {
        Log.e("testestest",type);
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

                HashMap<String, String> params = new HashMap<>();
                params.put("client_id", "EEBUOvQq7RRJBxJm");
                params.put("access_token", Preferences.get(mContext,Preferences.ACCESS_TOKEN));
                params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE));
                params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE));
                new HomeUtil().putDefaultParams(params);
                Log.i("CallFetchAddeess-Req", "" + new JSONObject(params));

                Call<FetchAddress> resultCall = apiInterface.fetchUserAddressNew(params);
                resultCall.enqueue(new Callback<FetchAddress>() {
                    @Override
                    public void onResponse(Call<FetchAddress> call, Response<FetchAddress> response) {
                        Log.i("CallFetchAddeess-Res", "" + response.body().toString());

                        try{
                            if(response.body().getFlag() == 401 || response.body().getFlag() == 101 ){
                                logoutUser();
                            }else{
                                if(response.body().getFlag() == 200){
                                    // Clear home tab list
                                    homeTabListModel.clear();
                                    Preferences.save(mContext, Preferences.KEY_HOME_TAB_LIST, "");
                                    setupRecentLocationOnHome(response.body().getData().getSavedAddress(),response.body().getData().getRecent());
                                }else if(response.body().getFlag()==401){
                                    logoutUser();
                                }  else if(response.body().getFlag()== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                                    if (!isDialodShow()){
                                        somethingWentWrongDialog();
                                    }

                                }else{
                                    callHomeTabList();
                                }
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                    @Override
                    public void onFailure(Call<FetchAddress> call, Throwable t) {
                        t.printStackTrace();
                        if (!isDialodShow()){
                            somethingWentWrongDialog();
                        }

                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }



    public void setupRecentLocationOnHome(List<SavedAddress> mSavedAddress,List<Recent> mRecentUsed){
        ArrayList<Datum> mHomeRecentArray = new ArrayList<>();

        if(mSavedAddress.size()>0){
            Datum mSavedAddressModel = new Datum();
            mSavedAddressModel.setTypeId(-2);
            mSavedAddressModel.setTypeName(getString(R.string.saved));
            ArrayList<com.inride.android.Models.hometab.List> mHomeList = new ArrayList<>();

            for (int i=0;i<mSavedAddress.size();i++){
                com.inride.android.Models.hometab.List mList = new com.inride.android.Models.hometab.List();
                mList.setAddressDes(mSavedAddress.get(i).getInstr());
                mList.setAddressName(mSavedAddress.get(i).getAddr());
                mList.setLatitude(mSavedAddress.get(i).getLat());
                mList.setLongitude(mSavedAddress.get(i).getLng());
                mList.setAddressID(mSavedAddress.get(i).getId());
                mList.setFavorite(true);
                mHomeList.add(mList);
            }
            mSavedAddressModel.setList(mHomeList);
            homeTabListModel.add(0,mSavedAddressModel);

        }

        if(mRecentUsed.size()>0){
            Datum recentSearchModel = new Datum();
            recentSearchModel.setTypeId(-1);
            recentSearchModel.setTypeName(getString(R.string.recent));

            ArrayList<com.inride.android.Models.hometab.List> mHomeList = new ArrayList<>();
            for (int i=0;i<mRecentUsed.size();i++){
                com.inride.android.Models.hometab.List mList = new com.inride.android.Models.hometab.List();
                mList.setAddressDes(mRecentUsed.get(i).getInstr());
                mList.setAddressName(mRecentUsed.get(i).getAddr());
                mList.setLatitude(mRecentUsed.get(i).getLat());
                mList.setLongitude(mRecentUsed.get(i).getLng());
                mList.setAddressID(mRecentUsed.get(i).getId());
                mHomeList.add(mList);
            }

            recentSearchModel.setList(mHomeList);
            if(mSavedAddress.size()==0){
                homeTabListModel.add(0,recentSearchModel);
            }else{
                homeTabListModel.add(1,recentSearchModel);
            }

        }
        callHomeTabList();

    }

    public void callHomeTabList( ) {
        shimmer_view_home.startShimmer();
        shimmer_view_home.setVisibility(View.VISIBLE);
        if (MyApplication.getInstance().isOnline()) {
            try {

                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                HashMap<String, String> params = new HashMap<>();
                params.put("client_id", "EEBUOvQq7RRJBxJm");
                params.put("access_token", Preferences.get(mContext,Preferences.ACCESS_TOKEN));
                params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE));
                params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE));
                new HomeUtil().putDefaultParams(params);
                Log.i("FindADriver-Prams", "" + new JSONObject(params));

                Call<HomeTabListModel> resultCall = apiInterface.callHomeTabList(params);
                resultCall.enqueue(new Callback<HomeTabListModel>() {
                    @Override
                    public void onResponse(Call<HomeTabListModel> call, Response<HomeTabListModel> response) {
                        try{
                            if(response.code() == 401 || response.code() == 401 ){
                                logoutUser();
                            }else{
                                if(response.body().getFlag() == 200){
                                    // Add home tab list
                                    shimmer_view_home.stopShimmer();
                                    shimmer_view_home.setVisibility(View.GONE);
                                    homeTabListModel.addAll(response.body().getData());

                                    if(homeTabListModel != null && homeTabListModel.size()>0){
                                        for (int i = 0;i<homeTabListModel.size();i++){
                                            List<com.inride.android.Models.hometab.List> mHomeTabInside =  homeTabListModel.get(i).getList();
                                            com.inride.android.Models.hometab.List mTabList = new com.inride.android.Models.hometab.List();
                                            mTabList.setAddressName(getString(R.string.current_location));
                                            mTabList.setAddressDes("Set your current location");
                                            mHomeTabInside.add(0,mTabList);

                                            com.inride.android.Models.hometab.List mTabList1 = new com.inride.android.Models.hometab.List();
                                            mTabList1.setAddressName("Set On Map");
                                            mTabList1.setAddressDes("Set location on map");
                                            mHomeTabInside.add(1,mTabList1);

//                                            for (int j=0;j<homeTabListModel.get(i).getList().size();j++){
//                                                homeTabListModel.get(i).setList(homeTabListModel.get(i).getList());
//                                            }
                                        }
                                    }
                                    Gson gson = new GsonBuilder().create();
                                    String myJson = gson.toJson(homeTabListModel);
                                    Preferences.save(mContext, Preferences.KEY_HOME_TAB_LIST, myJson);

                                    // tabLayout.setupWithViewPager(viewPager);
                                    viewPagerAdapter = new ViewPager2Adapter(mContext,getSupportFragmentManager(),
                                            FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                                            homeTabListModel.size(),homeTabListModel,"1",getLifecycle());

                                    for (int i = 0; i < viewPagerAdapter.getItemCount(); i++) {
                                        tabLayout.addTab(tabLayout.newTab().setText(homeTabListModel.get(i).getTypeName()));
                                    }

                                    tabLayout.setTabGravity(TabLayout.GRAVITY_FILL);
                                    viewPager.setAdapter(viewPagerAdapter);

                                    viewPagerAdapterInside = new ViewPager2Adapter(mContext,getSupportFragmentManager(),
                                            FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                                            homeTabListModel.size(),homeTabListModel,"2",getLifecycle());

                                    for (int i = 0; i < viewPagerAdapterInside.getItemCount(); i++) {
                                        tabsInside.addTab(tabsInside.newTab().setText(homeTabListModel.get(i).getTypeName()));
                                    }
                                    tabsInside.setTabGravity(TabLayout.GRAVITY_FILL);
                                    viewPagerInside.setAdapter(viewPagerAdapterInside);

/*
                                    viewPagerInside.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
                                    viewPager.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
                                    tabsInside.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
                                    tabLayout.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
*/

                                }else if(response.body().getFlag()==401){
                                    logoutUser();
                                }
                                else if(response.body().getFlag()== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                                    if (!isDialodShow()){
                                        somethingWentWrongDialog();
                                    }

                                }
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                    @Override
                    public void onFailure(Call<HomeTabListModel> call, Throwable t) {
                        t.printStackTrace();
                        if (!isDialodShow()){
                            somethingWentWrongDialog();
                        }

                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void callGetSetting(){
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                HashMap<String, String> params = new HashMap<>();
                params.put("access_token", Preferences.get(mContext,Preferences.ACCESS_TOKEN));
                params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE));
                params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE));
                new HomeUtil().putDefaultParams(params);
                Log.i("callGetSetting-params", "" + new JSONObject(params));

                Call<SettingResponse> resultCall = apiInterface.getSetting(params);
                resultCall.enqueue(new Callback<SettingResponse>() {
                    @Override
                    public void onResponse(Call<SettingResponse> call, Response<SettingResponse> response) {
                        try{
                            if(response.body().getFlag() == 200){
                                Preferences.save(mContext, Preferences.KEY_GOOGLE_MAP_KEY,response.body().getData().getMapKey());

                                Gson g_son = new GsonBuilder().create();
                                String myJson = g_son.toJson(response.body());
                                Log.i("RegionCarResponse", ""+myJson);
//amanmenu
                                newMenu.clear();
                                mUserMenu = response.body().getData().getSideMenus();
                                regionImages = response.body().getData().getRegionImages();


                                if(mUserMenu != null && mUserMenu.size()>0) {
                                    for (int i = 0; i < mUserMenu.size(); i++) {
                                        String menuTag =  mUserMenu.get(i).getTag();
                                        if (!menuTag.equals("call_support")){
                                            newMenu.add(mUserMenu.get(i));
                                        }
                                    }
                                    MenuListAdapter menuListAdapter = new MenuListAdapter(newMenu,mContext,drawerLayout);
                                    recyclerMenuList.setAdapter(menuListAdapter);
                                }
                                Preferences.save(mContext,Preferences.CURRENCY,response.body().getData().getCityData().getCurrency());
                                Gson gson = new Gson();
                                String bidMessage = gson.toJson(response.body().getData().getBiddingText());
                                Preferences.save(mContext,Preferences.BID_MESAGE, bidMessage);
                                String cancellationReason = gson.toJson(response.body().getData().getCancellation());




                                Preferences.save(mContext,Preferences.CANCELATION_REASON, cancellationReason);

                                if(response.body().getData().getCityData() != null){
                                    Preferences.save(mContext, Preferences.CusetomerSupportNumber,response.body().getData().getCityData().getCustomer_support_number());
                                    Preferences.save(mContext, Preferences.Support_Chat,response.body().getData().getCityData().getWhatApp_chat_number());
                                    try {
                                        JSONObject jObj = new JSONObject(response.body().getData().getCityData().getSocial_links());
                                        String support_email = jObj.getString("support_email");
                                        Preferences.save(mContext, Preferences.Support_Email, support_email);
                                    }
                                    catch (Exception e){
                                        e.printStackTrace();
                                    }
                                }

                            }else  if(response.body().getFlag()== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    response.body().getFlag()==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                                com.inride.android.Utils.Utils.logoutUser(mContext, HomeActivity.this);
                            }
                            else if(response.body().getFlag()== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                                if (!isDialodShow()){
                                    somethingWentWrongDialog();
                                }

                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                    @Override
                    public void onFailure(Call<SettingResponse> call, Throwable t) {
                        t.printStackTrace();
                        if (!isDialodShow()){
                            somethingWentWrongDialog();
                        }

                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    private void callGoogleMapAutoCompleteApi(String searchKey,String sourceType) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                String lat =  Preferences.get(this, Preferences.KEY_LATITUDE);
                String longt =   Preferences.get(this, Preferences.KEY_LONGITUDE);
                String langugage =   Preferences.get(this, Preferences.KEY_LANGUAGE);
                String googleMapKey =   Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY);
                ApiInterface apiInterface = ApiClient.getGoogleMapClient().create(ApiInterface.class);

                String location = lat+","+longt;
                String local = LocaleHelper.getLanguage(MyApplication.getInstance());

                Call<JsonObject> resultCall = apiInterface.getAutoCompleteApi(searchKey,location,"100",langugage,googleMapKey,local);
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try{
                            JSONObject mObj = new JSONObject(response.body().toString());

                            PlacesAutocompleteResponse placesAutocompleteResponse =
                                    new GsonBuilder().create().fromJson(mObj.toString(), PlacesAutocompleteResponse.class);

                            GoogleMapAutocompleteAdapter googleMapAutocompleteAdapter = new GoogleMapAutocompleteAdapter(mContext,
                                    (ArrayList<Prediction>) placesAutocompleteResponse.getPredictions(),sourceType);
                            recyclerAutoCompleteSearch.setAdapter(googleMapAutocompleteAdapter);

                        }catch (Exception e){
                            e.printStackTrace();
                        }

                    }
                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        t.printStackTrace();

                        if (!isDialodShow()){
                            somethingWentWrongDialog();
                        }
                        // Toast.makeText(mContext,   getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    public void setvisibilityRecentList( ){
        linearRecentView.setAlpha(1);
        llSearchView.setAlpha(1);
        topBarAnimation.setAlpha(1);
        CoordinatorLayout.LayoutParams layoutParams = (CoordinatorLayout.LayoutParams) linearRecentView.getLayoutParams();
        layoutParams.topMargin = (int) topBarAnimation.getHeight()-10;
        linearRecentView.setLayoutParams(layoutParams);

        CoordinatorLayout.LayoutParams layoutParams2 = (CoordinatorLayout.LayoutParams) llSearchView.getLayoutParams();
        layoutParams2.topMargin = (int) topBarAnimation.getHeight()-10;
        llSearchView.setLayoutParams(layoutParams2);
    }

    public  void logoutUser() {
        try {
            Preferences.clearPreference(mContext);

            runOnUiThread(new Runnable() {

                @Override
                public void run() {

                    Intent intent = new Intent(mContext, SessionExpiredActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    mContext.startActivity(intent);
                    finish();
                    overridePendingTransition(
                            R.anim.left_in,
                            R.anim.left_out);

                    /*AlertDialog.Builder builder = new AlertDialog.Builder(mContext,AlertDialog.THEME_DEVICE_DEFAULT_LIGHT);
                    builder.setMessage(mContext.getResources().getString(R.string.your_login_session_expired)).setTitle(mContext.getResources().getString(R.string.alert));
                    builder.setCancelable(false);
                    builder.setPositiveButton(getResources().getString(R.string.ok), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            try {
                                dialog.dismiss();
                                Intent intent = new Intent(mContext, SplashScreenActivity.class);
                                intent.putExtra("no_anim", "yes");
                                mContext.startActivity(intent);
                                finish();
                                overridePendingTransition(
                                        R.anim.left_in,
                                        R.anim.left_out);
                            } catch (Exception e) {
                                Log.i("excption logout",
                                        e.toString());
                            }
                        }
                    });

                    AlertDialog alertDialog = builder.create();
                    alertDialog.show();*/
                }
            });

            //TODO commented branch.io
//            Branch.getInstance(cont).logout();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setSourceTextFromAdapter(String source,String sourceType){
        if(sourceType.equals("source")){
            //Preferences.save(mContext,Preferences.KEY_CURRENT_LOCATION,source);
            Log.e("setLocation","3");
            editTextSearchInitial.setText(source);

            Log.e("","3");
            editTextSearchDestInitial.requestFocus();
        }else{
            editTextSearchDestInitial.setText(source);
            Utils.hideKeyboard(HomeActivity.this);
            //       behaviorInitial.setState(BottomSheetBehavior.STATE_COLLAPSED);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && requestCode == 2022){
            Double latitude = data.getDoubleExtra("sourceLatitude",Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE)));
            Double longitude = data.getDoubleExtra("sourceLongitude",Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE)));
            String fullAddress = data.getStringExtra("fullAddress");

            Preferences.save(mContext,Preferences.KEY_SOURCE_LAT,latitude+"");
            Preferences.save(mContext,Preferences.KEY_SOURCE_LONG,longitude+"");
            Preferences.save(mContext,Preferences.KEY_SOURCE_NAME,fullAddress+"");
            Log.e("setLocation","4");
            editTextSearchInitial.setText(fullAddress);
            editTextSearchDestInitial.requestFocus();

        }
    }

    @Override
    public void onBackPressed() {

        if (isOfferFareShow){
            //dialogOffer.dismiss();
            bottomSheetDialog.dismiss();
            isOfferFareShow= false;
        }
        if(relativeFindDriver.getVisibility() == View.VISIBLE){
            rideTime = "";
            rideDistance = "";
            // For avoiding double car image for single location
            if(mDriverList != null && mDriverList.size()>0){
                mDriverList.clear();
            }
            whereToInitialScreen();
            behaviorInitial.setState(BottomSheetBehavior.STATE_COLLAPSED);
        }else{
            // isBackButtonPress for manage keyboard on desctination onfocus
            isBackButtonPress = true;
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    isBackPress = false;
                    isBackButtonPress = false;
                }
            },300);
            Utils.hideKeyboard(HomeActivity.this);
            editTextSearchDestInitial.clearFocus();

            if (llPlacePickerMain.getVisibility()==View.VISIBLE){
                imgCurrentLocation.setVisibility(View.GONE);
                google_logo.setVisibility(View.GONE);

                int padding = (int) (screenHeight / 100.0f) * 40;
                mMap.setPadding(0,0,0,padding);

            }else{
                imgCurrentLocation.setVisibility(View.VISIBLE);
                google_logo.setVisibility(View.VISIBLE);
            }

            Log.e("editTextSearchDestInitial3 KeyboardFocus", "clear");
            if(behaviorInitial.getState() == BottomSheetBehavior.STATE_EXPANDED||topBehaviour.getState() == TopSheetBehavior.STATE_EXPANDED){
                backFromSearchToInitial();
            }
            else{
                super.onBackPressed();
            }
        }
    }

    private void callApiOpenStreetGeoCode( ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                String lat =  Preferences.get(this, Preferences.KEY_LATITUDE);
                String longt =   Preferences.get(this, Preferences.KEY_LONGITUDE);
                ApiInterface apiInterface = ApiClient.getOpenStreetClient().create(ApiInterface.class);
                String local = LocaleHelper.getLanguage(MyApplication.getInstance());

                Call<JsonObject> resultCall = apiInterface.geoCodeNew("json",lat,longt,local);
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try{
                            JSONObject mObj = new JSONObject(response.body().toString());
                            String splitName[] = mObj.getString("display_name").split(",");
                            Preferences.save(mContext,Preferences.KEY_CURRENT_LOCATION,splitName[0]);
                            Preferences.save(mContext,Preferences.KEY_SOURCE_NAME,mObj.getString("display_name"));

                            // callApiFindDriver();
                        }catch (Exception e){
                            e.printStackTrace();
                        }

                    }
                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        t.printStackTrace();
                        Toast.makeText(mContext,   getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void callCurrentLocation( ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                String lat =  Preferences.get(this, Preferences.KEY_LATITUDE);
                String longt =   Preferences.get(this, Preferences.KEY_LONGITUDE);
                ApiInterface apiInterface = ApiClient.getOpenStreetClient().create(ApiInterface.class);
                String local = LocaleHelper.getLanguage(MyApplication.getInstance());

                Call<JsonObject> resultCall = apiInterface.geoCodeNew("json",lat,longt,local);
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try{
                            JSONObject mObj = new JSONObject(response.body().toString());
                            String splitName[] = mObj.getString("display_name").split(",");
                            Preferences.save(mContext,Preferences.KEY_CURRENT_LOCATION,splitName[0]);
                            editTextSearchInitial.setText(getString(R.string.current_location));
                            editTextSearchDestInitial.requestFocus();
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {

                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void showLocation(Boolean isApiCall) {

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                if (location.getLongitude() != 0.0) {
                    Preferences.save(this, Preferences.KEY_LATITUDE, String.valueOf(location.getLatitude()));
                    Preferences.save(this, Preferences.KEY_LONGITUDE, String.valueOf(location.getLongitude()));
                    if(isApiCall){
                        callCurrentLocation();
                    }

                    if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
                        currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
                        currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
                    }
                    LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);

                    clearCurrentLocationMarker();
                    // addCurrentLocationList(addCurrentLocationMarker(mMap,currentLocation));

                } else {
                    Toast.makeText(mContext, "Unable to fetch your location", Toast.LENGTH_SHORT).show();
                }
            } else {
                locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
                if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    Criteria criteria = new Criteria();
                    criteria.setAccuracy(Criteria.ACCURACY_COARSE);
                    if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                        return;
                    }
                    locationManager.requestSingleUpdate(criteria, this, null);
                } else if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    Criteria criteria = new Criteria();
                    criteria.setAccuracy(Criteria.ACCURACY_COARSE);
                    locationManager.requestSingleUpdate(criteria, this, null);
                } else {
                    Toast.makeText(this, "Please enable GPS", Toast.LENGTH_SHORT).show();
                    startActivityForResult(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS), 155);
                }
            }
        });
    }

    public void showCurrentLocationAndCenter() {

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                if (location.getLongitude() != 0.0) {
                    Preferences.save(this, Preferences.KEY_LATITUDE, String.valueOf(location.getLatitude()));
                    Preferences.save(this, Preferences.KEY_LONGITUDE, String.valueOf(location.getLongitude()));
                    mapFragment.getMapAsync(this);
                } else {
                    Toast.makeText(mContext, "Unable to fetch your location", Toast.LENGTH_SHORT).show();
                }
            } else {
                locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
                if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    Criteria criteria = new Criteria();
                    criteria.setAccuracy(Criteria.ACCURACY_COARSE);
                    if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                        return;
                    }
                    locationManager.requestSingleUpdate(criteria, this, null);
                } else if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    Criteria criteria = new Criteria();
                    criteria.setAccuracy(Criteria.ACCURACY_COARSE);
                    locationManager.requestSingleUpdate(criteria, this, null);
                } else {
                    Toast.makeText(this, "Please enable GPS", Toast.LENGTH_SHORT).show();
                    startActivityForResult(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS), 155);
                }
            }
        });
    }

    @Override
    public void onLocationChanged(Location location) {
        Log.e("--","lll"+location.getLatitude());
        if (location != null) {
            Preferences.save(this, Preferences.KEY_LATITUDE, String.valueOf(location.getLatitude()));
            Preferences.save(this, Preferences.KEY_LONGITUDE, String.valueOf(location.getLongitude()));
            mapFragment.getMapAsync(this);
            callCurrentLocation();

            if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
                currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
                currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
            }
            LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);

            clearCurrentLocationMarker();
            // addCurrentLocationList(addCurrentLocationMarker(mMap,currentLocation));

        }
    }

    @Override
    public void onProviderDisabled() {

    }

    @Override
    public void onProviderEnabled() {

    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {

    }

    @Override
    public void onGpsStatusChanged(int event) {
    }


    @Override
    public void onDrawerSlide(@NonNull View drawerView, float slideOffset) {

    }

    @Override
    public void onDrawerOpened(@NonNull View drawerView) {
        getWindow().setNavigationBarColor(Color.WHITE);
    }

    @Override
    public void onDrawerClosed(@NonNull View drawerView) {
        //getWindow().setNavigationBarColor(Color.GREEN);
    }

    @Override
    public void onDrawerStateChanged(int newState) {

    }

    public  int convertPxToDp(int px){
        float scale = getResources().getDisplayMetrics().density;
        return (int) (px / scale + 0.5f);
        //return (int) (px / Resources.getSystem().getDisplayMetrics().density);
    }

    public  boolean getCurrentEditFocus(){
        return  isPickUp ;
    }

    @Override
    public void onStart() {
        super.onStart();
        EventBus.getDefault().register(this);
        findDriverETATimerStart();
    }

    @Override
    public void onStop() {
        super.onStop();
        EventBus.getDefault().unregister(this);
        cancelFindDriverETATime();
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(MessageEvent event) {

    }

    public void  updateTabAddress(){
        if(!Preferences.get(mContext,Preferences.KEY_HOME_TAB_LIST).equals("")){
            Gson gson = new GsonBuilder().create();
            homeTabListModel = gson.fromJson(Preferences.get(mContext, Preferences.KEY_HOME_TAB_LIST), new TypeToken<List<Datum>>() {
            }.getType());
            shimmer_view_home.setVisibility(View.GONE);

            if(viewPagerAdapter == null){
                viewPagerAdapter = new ViewPager2Adapter(mContext,getSupportFragmentManager(),
                        FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                        homeTabListModel.size(),homeTabListModel,"1",getLifecycle());

                for (int i = 0; i < viewPagerAdapter.getItemCount(); i++) {
                    tabLayout.addTab(tabLayout.newTab().setText(homeTabListModel.get(i).getTypeName()));
                }
                tabLayout.setTabGravity(TabLayout.GRAVITY_FILL);
                viewPager.setAdapter(viewPagerAdapter);
                viewPager.setOffscreenPageLimit(homeTabListModel.size());

            }else{

                viewPager.setSaveFromParentEnabled(false);
                viewPagerAdapter = null;
                tabLayout.removeAllTabs();

                viewPagerAdapter = new ViewPager2Adapter(mContext,getSupportFragmentManager(),
                        FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                        homeTabListModel.size(),homeTabListModel,"1",getLifecycle());


                for (int i = 0; i < viewPagerAdapter.getItemCount(); i++) {
                    tabLayout.addTab(tabLayout.newTab().setText(homeTabListModel.get(i).getTypeName()));
                }
                viewPager.setAdapter(viewPagerAdapter);
                viewPager.setOffscreenPageLimit(homeTabListModel.size());

            }


            if(viewPagerAdapterInside == null){

                viewPagerAdapterInside = new ViewPager2Adapter(mContext,getSupportFragmentManager(),
                        FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                        homeTabListModel.size(),homeTabListModel,"2",getLifecycle());

                for (int i = 0; i < viewPagerAdapterInside.getItemCount(); i++) {
                    tabsInside.addTab(tabsInside.newTab().setText(homeTabListModel.get(i).getTypeName()));
                }
                tabsInside.setTabGravity(TabLayout.GRAVITY_FILL);
                viewPagerInside.setAdapter(viewPagerAdapterInside);
                viewPagerInside.setOffscreenPageLimit(homeTabListModel.size());


            }else{

                viewPagerInside.setSaveFromParentEnabled(false);
                viewPagerAdapterInside = null;
                tabsInside.removeAllTabs();

                viewPagerAdapterInside = new ViewPager2Adapter(mContext,getSupportFragmentManager(),
                        FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                        homeTabListModel.size(),homeTabListModel,"2",getLifecycle());


                for (int i = 0; i < viewPagerAdapterInside.getItemCount(); i++) {
                    tabsInside.addTab(tabsInside.newTab().setText(homeTabListModel.get(i).getTypeName()));
                }
                viewPagerInside.setAdapter(viewPagerAdapterInside);
                viewPagerInside.setOffscreenPageLimit(homeTabListModel.size());
            }
        }
    }


    /////////************** Find a Driver ******************//////////////

    private void callApiOpenStreetPolyline() {
        Log.e("callApiOpenStreetPolyline","callApiOpenStreetPolyline");
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getOpenStreetPolylineClient().create(ApiInterface.class);
                String local = LocaleHelper.getLanguage(MyApplication.getInstance());

                Call<JsonObject> resultCall = apiInterface.createPolyLine(sourceLongitude + "", sourceLatitude + "",
                        destinationLongitude + "", destinationLatitude + "",
                        "false", "polyline", "true");
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try {
                            if (!isToLong) {
                                if (response.code() == 400) {
                                    JSONObject mObj = new JSONObject(response.errorBody().string());
                                    if (mObj.getString("code").equals("NoRoute")) {
                                        BottomSheetNoRegionDialog bottomSheetNoRegionDialog = new BottomSheetNoRegionDialog(mContext, HomeActivity.this);
                                        bottomSheetNoRegionDialog.setCancelable(false);
                                        bottomSheetNoRegionDialog.show(getSupportFragmentManager(), "ModalBottomSheet");
                                    } else {
                                        Toast.makeText(mContext, response.errorBody().string(), Toast.LENGTH_SHORT).show();
                                    }
                                } else {
                                    JSONObject mObj = new JSONObject(response.body().toString());
                                    if (mObj.getString("code").equals("NoRoute")) {
                                        Toast.makeText(mContext, mObj.getString("message"), Toast.LENGTH_SHORT).show();
                                    } else {
                                        JSONArray mArray = mObj.getJSONArray("routes");
                                        JSONObject routes = mArray.getJSONObject(0);

                                        List<LatLng> mLatLongListForPolyline = com.inride.android.Utils.Utils.getLatLngListFromOSM(response.body().toString());
                                        if (mLatLongListForPolyline.size() > 0) {
                                            runOnUiThread(new Runnable() {

                                                @Override
                                                public void run() {

                                                    try {
                                                        if (pathToDropLocationPolyline != null) {
                                                            pathToDropLocationPolyline.remove();
                                                        }
                                                        pathToDropLocationPolylineOptions = new PolylineOptions();

                                                        pathToDropLocationPolylineOptions.color(ContextCompat.getColor(mContext, R.color.pink_new))
                                                                .geodesic(true).zIndex(0);

                                                        pathToDropLocationPolylineOptions.width(10);

                                                        for (int z = 0; z < mLatLongListForPolyline.size(); z++) {
                                                            pathToDropLocationPolylineOptions.add(mLatLongListForPolyline.get(z));
                                                        }

                                                        if (pathToDropLocationPolyline != null) {
                                                            pathToDropLocationPolyline.remove();
                                                        }
                                                        pathToDropLocationPolyline = mMap.addPolyline(pathToDropLocationPolylineOptions);

                                                        builder = new LatLngBounds.Builder();
                                                        builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));

                                                        int bottom = (int) (screenHeight / 100.0f) * 45;
                                                        ;
                                                        int top = (int) (screenHeight / 100.0f) * 11;
                                                        ;
                                                        int padding = (int) (screenHeight / 100.0f) * 11;
                                                        ;

                                                        Log.e("MapPadding","7");
                                                        mMap.setPadding(60, top, 60, bottom);

                                                        Log.e("Google-Animater", "12");
                                                        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), padding), 1000, null);


                                                    } catch (Exception e) {
                                                        e.printStackTrace();
                                                    }
                                                }
                                            });
                                        }
                                    }
                                }
                            }


                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        if(t.getMessage().toLowerCase().contains("failed to connect")){
                            Toast.makeText(mContext, getString(R.string.some_error_occured), Toast.LENGTH_SHORT).show();
                        }else{
                            Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                        }
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void showCurvedPolyline (LatLng p1, LatLng p2, double k) {
        //Calculate distance and heading between two points
        double d = SphericalUtil.computeDistanceBetween(p1,p2);
        double h = SphericalUtil.computeHeading(p1, p2);

        //Midpoint position
        LatLng p = SphericalUtil.computeOffset(p1, d*0.5, h);

        //Apply some mathematics to calculate position of the circle center
        double x = (1-k*k)*d*0.5/(2*k);
        double r = (1+k*k)*d*0.5/(2*k);

        LatLng c = SphericalUtil.computeOffset(p, x, h + 90.0);

        //Polyline options
        PolylineOptions options = new PolylineOptions();
        List<PatternItem> pattern = Arrays.<PatternItem>asList(new Dash(1), new Gap(0));

        //Calculate heading between circle center and two points
        double h1 = SphericalUtil.computeHeading(c, p1);
        double h2 = SphericalUtil.computeHeading(c, p2);

        //Calculate positions of points on circle border and add them to polyline options
        int numpoints = 100;
        double step = (h2 -h1) / numpoints;

        for (int i=0; i < numpoints; i++) {
            LatLng pi = SphericalUtil.computeOffset(c, r, h1 + i * step);
            options.add(pi);
        }
        mMap.clear();
        //Draw polyline
        addCustomerPointNoneA(mMap, p1);
        addCustomerPointNoneB(mMap, p2);
        LatLngBounds.Builder builder = new LatLngBounds.Builder();
        builder.include(p1).include(p2);
        //builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
        //  Log.i("polyLineAman", "" + mLatLongListForPolyline.get(0));
        int bottom = 650;
        Log.e("MapPadding","8");
        mMap.setPadding(150, 150, 150, bottom);


        Log.e("Google-Animater", "11");
        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 80), 300, null);
        mMap.addPolyline(options.width(10).color(getColor(R.color.pink_new)).geodesic(false).pattern(pattern));
//aman poly
    }

    private void callApiGetRegionFare()  {
        mMap.clear();
        clearCustomerMarkers();
        mMarkerList.clear();

        if (MyApplication.getInstance().isOnline()) {
            shimmerLayout.setVisibility(View.VISIBLE);
            shimmer_view_container_car_list.setVisibility(View.VISIBLE);
            shimmer_view_container_car_list.startShimmer();
            shimmer_view_container_two.startShimmer();
            shimmer_view_dialogFindDriverConfirm.setVisibility(View.VISIBLE);
            recyclerViewVehicle.setVisibility(View.GONE);
            recyclerViewVehicleSecond.setVisibility(View.GONE);
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

                HashMap<String, String> params = new HashMap<>();
                params.put("client_id", "EEBUOvQq7RRJBxJm");
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
                params.put("drop_location_address", Preferences.get(mContext,Preferences.KEY_DESTINATION_NAME) + "");
                params.put("ride_distance", "0");
                params.put("latitude", sourceLatitude + "");
                params.put("op_drop_latitude", destinationLatitude + "");
                params.put("pickup_location_address", Preferences.get(mContext,Preferences.KEY_SOURCE_NAME));
                params.put("promo_to_apply", "-1");
                params.put("ride_time", "0");
                params.put("requestType", "SEARCH");
                params.put("op_drop_longitude", destinationLongitude + "");
                params.put("longitude", sourceLongitude + "");

                new HomeUtil().putDefaultParams(params);
                Log.i("FindADriver-Prams", "" + new JSONObject(params));

                Call<RegionFareModel> resultCall = apiInterface.getRegionFare(params);
                resultCall.enqueue(new Callback<RegionFareModel>() {
                    @Override
                    public void onResponse(Call<RegionFareModel> call, Response<RegionFareModel> response) {
                        shimmerLayout.stopShimmer();
                        shimmer_view_container_car_list.stopShimmer();
                        shimmer_view_container_two.stopShimmer();

                        shimmerLayout.setVisibility(View.GONE);
                        shimmer_view_container_car_list.setVisibility(View.GONE);
                        shimmer_view_dialogFindDriverConfirm.setVisibility(View.GONE);
                        Gson gsons = new Gson();
                        String successResponses = gsons.toJson(response.body());
                        Log.i("ResionFare",   successResponses);

                        //AmanShimmer
                        try {
                            if (response.body().getFlag() == 200) {
                                imgCurrentLocation.setVisibility(View.VISIBLE);
                                google_logo.setVisibility(View.VISIBLE);
                                Gson gson = new Gson();
                                String successResponse = gson.toJson(response.body());
                                rideTime = response.body().getCustomerrideTime()+"";
                                rideDistance = response.body().getCustomerRideDistance()+"";
                                mCurrency = response.body().getCurrency();
                                recyclerViewVehicle.setVisibility(View.GONE);
                                recyclerViewVehicleSecond.setVisibility(View.VISIBLE);
                                rr_paymentView.setVisibility(View.VISIBLE);


                                if (response.body().getRegions().size()>0){

                                    if (regions.size()>0){
                                        for (int i = 0; i < regions.size(); i++) {
                                            int regId =   regions.get(i).getRegionId();
                                            boolean isOldSelected = regions.get(i).isSelected();

                                            for (int j = 0; j <response.body().getRegions().size() ; j++) {
                                                int id = response.body().getRegions().get(j).getRegionId();
                                                int rideTime = response.body().getRegions().get(j).getRideTime();
                                                int resionCar = response.body().getRegions().get(j).getNearestDriverEta();

                                                int maxppl = response.body().getRegions().get(j).getMaxPeople();
                                                int fare = response.body().getRegions().get(j).getFare();
                                                double fare_min = response.body().getRegions().get(j).getMinFare();
                                                int fare_max = response.body().getRegions().get(j).getMaxFare();


                                                if (regId == id ){

                                                    regions.get(i).setSelected(isOldSelected);
                                                    regions.get(i).setRideTime(rideTime);
                                                    regions.get(i).setMaxPeople(maxppl);
                                                    regions.get(i).setFare(fare);
                                                    regions.get(i).setMinFare(fare_min);
                                                    regions.get(i).setMaxFare(fare_max);

                                                    if(resionCar==0){
                                                        regions.get(i).setBusy(true);
                                                        regions.get(i).setNearestDriverEta(resionCar);
                                                    }else{
                                                        regions.get(i).setBusy(false);
                                                        regions.get(i).setNearestDriverEta(resionCar);
                                                    }
                                                }
                                            }
                                        }
                                        vehiclesRegionAdapter.notifyDataSetChanged();
                                    }

                                    if (Oldregions.size()>0){
                                        for (int i = 0; i < Oldregions.size(); i++) {
                                            int regId =   Oldregions.get(i).getRegionId();
                                            boolean isOldSelected = Oldregions.get(i).isSelected();
                                            for (int j = 0; j <response.body().getRegions().size() ; j++) {
                                                int id = response.body().getRegions().get(j).getRegionId();
                                                int rideTime = response.body().getRegions().get(j).getRideTime();
                                                int resionCar = response.body().getRegions().get(j).getNearestDriverEta();

                                                int maxppl = response.body().getRegions().get(j).getMaxPeople();
                                                int fare = response.body().getRegions().get(j).getFare();
                                                double fare_min = response.body().getRegions().get(j).getMinFare();
                                                int fare_max = response.body().getRegions().get(j).getMaxFare();


                                                if (regId == id ){

                                                    Oldregions.get(i).setSelected(isOldSelected);
                                                    Oldregions.get(i).setRideTime(rideTime);

                                                    Oldregions.get(i).setMaxPeople(maxppl);
                                                    Oldregions.get(i).setFare(fare);
                                                    Oldregions.get(i).setMinFare(fare_min);
                                                    Oldregions.get(i).setMaxFare(fare_max);


                                                    if(resionCar==0){
                                                        Oldregions.get(i).setBusy(true);
                                                        Oldregions.get(i).setNearestDriverEta(resionCar);
                                                    }else{
                                                        Oldregions.get(i).setBusy(false);
                                                        Oldregions.get(i).setNearestDriverEta(resionCar);
                                                    }
                                                }
                                            }
                                        }
                                        // vehiclesRegionAdapter.notifyDataSetChanged();
                                    }
                                    if (Secondregions.size()>0){
                                        for (int i = 0; i < Secondregions.size(); i++) {
                                            int regId =   Secondregions.get(i).getRegionId();
                                            boolean isOldSelected = Secondregions.get(i).isSelected();
                                            for (int j = 0; j <response.body().getRegions().size() ; j++) {
                                                int id = response.body().getRegions().get(j).getRegionId();
                                                int rideTime = response.body().getRegions().get(j).getRideTime();
                                                int resionCar = response.body().getRegions().get(j).getNearestDriverEta();


                                                int maxppl = response.body().getRegions().get(j).getMaxPeople();
                                                int fare = response.body().getRegions().get(j).getFare();
                                                double fare_min = response.body().getRegions().get(j).getMinFare();
                                                int fare_max = response.body().getRegions().get(j).getMaxFare();


                                                if (regId == id ){

                                                    Secondregions.get(i).setSelected(isOldSelected);
                                                    Secondregions.get(i).setRideTime(rideTime);

                                                    Secondregions.get(i).setMaxPeople(maxppl);
                                                    Secondregions.get(i).setFare(fare);
                                                    Secondregions.get(i).setMinFare(fare_min);
                                                    Secondregions.get(i).setMaxFare(fare_max);


                                                    if(resionCar==0){
                                                        Secondregions.get(i).setBusy(true);
                                                        Secondregions.get(i).setNearestDriverEta(resionCar);
                                                    }else{
                                                        Secondregions.get(i).setBusy(false);
                                                        Secondregions.get(i).setNearestDriverEta(resionCar);
                                                    }
                                                }
                                            }
                                        }
                                        vehiclesSecondRegionAdapter.notifyDataSetChanged();
                                    }
                                    if (Oldregions.size()==0){
                                        for (int i = 0; i < response.body().getRegions().size(); i++) {

                                            Oldregions.add(i,response.body().getRegions().get(i));
                                            regions.add(i,response.body().getRegions().get(i));
                                        }

                                        for (int i = 0; i < response.body().getRegions().size(); i++) {

                                            if (i<=2){
                                                Secondregions.add(i,response.body().getRegions().get(i));
                                            }


                                        }

                                        vehiclesSecondRegionAdapter = new VehiclesSecondRegionAdapter(mContext,
                                                Secondregions,
                                                response.body().getCurrency(),behaviorConfirm,Oldregions,regions);
                                        vehiclesRegionAdapter = new VehiclesRegionAdapter(mContext,
                                                regions,
                                                response.body().getCurrency(),behaviorConfirm,Oldregions, Secondregions,vehiclesSecondRegionAdapter);

                                        recyclerViewVehicle.setAdapter(vehiclesRegionAdapter);
                                        recyclerViewVehicleSecond.setAdapter(vehiclesSecondRegionAdapter);
                                    }

                                }



                                btnConfirmRequestDisabled.setVisibility(View.GONE);
                                buttonConfirmRequest.setVisibility(View.VISIBLE);

                                changeTimeInMarkerRegion(response.body().getRegions(),0);

                                Bitmap bmp = BitmapFactory.decodeResource(mContext.getResources(),
                                        R.drawable.ic_car_marker);

                                if (mDriverList!= null && mDriverList.size() == 0) {
                                    mDriverList = (ArrayList<Driver>) response.body().getDrivers();
                                    for (int i = 0; i < mDriverList.size(); i++) {
                                        try {
                                            URL url = new URL(mDriverList.get(i).getHistoryIcon());
                                            bmp = BitmapFactory.decodeStream(url.openConnection().getInputStream());
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }
                                        mDriverList.get(i).setMarker(addCarMarkerAndGet(new LatLng(response.body().getDrivers().get(i).getLatitude(),
                                                response.body().getDrivers().get(i).getLongitude())));
                                        mDriverList.get(i).getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(bmp));
                                    }
                                }
                            } else if(response.body().getFlag()==ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    response.body().getFlag()==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                                com.inride.android.Utils.Utils.logoutUser(mContext, HomeActivity.this);
                                cancelFindDriverETATime();
                            }else if (response.body().getFlag() == 204 || response.body().getFlag() == 205 || response.body().getFlag() == 206) {
                                isToLong = true;
                                no_regionDriver_info_layout.setVisibility(View.VISIBLE);
                                imgCurrentLocation.setVisibility(View.GONE);
                                tvNodriver_Title.setText(response.body().getMessage());
                                LatLng sydney1 = new LatLng(sourceLatitude,sourceLongitude);
                                LatLng  sydney2 = new LatLng(destinationLatitude,destinationLongitude);
                                showCurvedPolyline (sydney1,sydney2,5);
                            }
                            else if(response.body().getFlag()==ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
                                if (!isDialodShow()){
                                    somethingWentWrongDialog();
                                }

                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onFailure(Call<RegionFareModel> call, Throwable t) {
                        shimmerLayout.stopShimmer();
                        shimmerLayout.setVisibility(View.GONE);
                        shimmer_view_dialogFindDriverConfirm.setVisibility(View.GONE);
                        t.printStackTrace();
                        if (!isDialodShow()){
                            somethingWentWrongDialog();
                        }

                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void callGetRegionFareLoop()  {

        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

                HashMap<String, String> params = new HashMap<>();
                params.put("client_id", "EEBUOvQq7RRJBxJm");
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
                params.put("drop_location_address", Preferences.get(mContext,Preferences.KEY_DESTINATION_NAME) + "");
                params.put("ride_distance", rideDistance);
                params.put("latitude", sourceLatitude + "");
                params.put("op_drop_latitude", destinationLatitude + "");
                params.put("pickup_location_address", Preferences.get(mContext,Preferences.KEY_SOURCE_NAME));
                params.put("promo_to_apply", "-1");
                params.put("ride_time", rideTime);
                params.put("requestType", "LOOP");
                params.put("op_drop_longitude", destinationLongitude + "");
                params.put("longitude", sourceLongitude + "");

                new HomeUtil().putDefaultParams(params);
                Log.i("FindADriver-Prams", "" + new JSONObject(params));

                Call<RegionFareModel> resultCall = apiInterface.getRegionFare(params);
                resultCall.enqueue(new Callback<RegionFareModel>() {
                    @Override
                    public void onResponse(Call<RegionFareModel> call, Response<RegionFareModel> response) {
                        try {
                            if (response.body().getFlag() == 200) {
                                if (response.body().getRegions().size()>0){

                                    if (regions.size()>0){
                                        for (int i = 0; i < regions.size(); i++) {
                                            int regId =   regions.get(i).getRegionId();
                                            boolean isOldSelected = regions.get(i).isSelected();

                                            for (int j = 0; j <response.body().getRegions().size() ; j++) {
                                                int id = response.body().getRegions().get(j).getRegionId();
                                                int rideTime = response.body().getRegions().get(j).getRideTime();
                                                int resionCar = response.body().getRegions().get(j).getNearestDriverEta();


                                                int maxppl = response.body().getRegions().get(j).getMaxPeople();
                                                int fare = response.body().getRegions().get(j).getFare();
                                                double fare_min = response.body().getRegions().get(j).getMinFare();
                                                int fare_max = response.body().getRegions().get(j).getMaxFare();
                                                if (regId == id ){

                                                    regions.get(i).setSelected(isOldSelected);
                                                    regions.get(i).setRideTime(rideTime);

                                                    regions.get(i).setMaxPeople(maxppl);
                                                    regions.get(i).setFare(fare);
                                                    regions.get(i).setMinFare(fare_min);
                                                    regions.get(i).setMaxFare(fare_max);


                                                    if(resionCar==0){
                                                        regions.get(i).setBusy(true);
                                                        regions.get(i).setNearestDriverEta(resionCar);
                                                    }else{
                                                        regions.get(i).setBusy(false);
                                                        regions.get(i).setNearestDriverEta(resionCar);
                                                    }
                                                }
                                            }
                                        }
                                        vehiclesRegionAdapter.notifyDataSetChanged();
                                    }

                                    if (Oldregions.size()>0){
                                        for (int i = 0; i < Oldregions.size(); i++) {
                                            int regId =   Oldregions.get(i).getRegionId();
                                            boolean isOldSelected = Oldregions.get(i).isSelected();
                                            for (int j = 0; j <response.body().getRegions().size() ; j++) {
                                                int id = response.body().getRegions().get(j).getRegionId();
                                                int rideTime = response.body().getRegions().get(j).getRideTime();
                                                int resionCar = response.body().getRegions().get(j).getNearestDriverEta();


                                                int maxppl = response.body().getRegions().get(j).getMaxPeople();
                                                int fare = response.body().getRegions().get(j).getFare();
                                                double fare_min = response.body().getRegions().get(j).getMinFare();
                                                int fare_max = response.body().getRegions().get(j).getMaxFare();
                                                if (regId == id ){

                                                    Oldregions.get(i).setSelected(isOldSelected);
                                                    Oldregions.get(i).setRideTime(rideTime);

                                                    Oldregions.get(i).setMaxPeople(maxppl);
                                                    Oldregions.get(i).setFare(fare);
                                                    Oldregions.get(i).setMinFare(fare_min);
                                                    Oldregions.get(i).setMaxFare(fare_max);


                                                    if(resionCar==0){
                                                        Oldregions.get(i).setBusy(true);
                                                        Oldregions.get(i).setNearestDriverEta(resionCar);
                                                    }else{
                                                        Oldregions.get(i).setBusy(false);
                                                        Oldregions.get(i).setNearestDriverEta(resionCar);
                                                    }
                                                }
                                            }
                                        }
                                        // vehiclesRegionAdapter.notifyDataSetChanged();
                                    }
                                    if (Secondregions.size()>0){
                                        for (int i = 0; i < Secondregions.size(); i++) {
                                            int regId =   Secondregions.get(i).getRegionId();
                                            boolean isOldSelected = Secondregions.get(i).isSelected();
                                            for (int j = 0; j <response.body().getRegions().size() ; j++) {
                                                int id = response.body().getRegions().get(j).getRegionId();
                                                int rideTime = response.body().getRegions().get(j).getRideTime();
                                                int resionCar = response.body().getRegions().get(j).getNearestDriverEta();

                                                int maxppl = response.body().getRegions().get(j).getMaxPeople();
                                                int fare = response.body().getRegions().get(j).getFare();
                                                double fare_min = response.body().getRegions().get(j).getMinFare();
                                                int fare_max = response.body().getRegions().get(j).getMaxFare();

                                                if (regId == id ){

                                                    Secondregions.get(i).setSelected(isOldSelected);
                                                    Secondregions.get(i).setRideTime(rideTime);
                                                    Secondregions.get(i).setMaxPeople(maxppl);
                                                    Secondregions.get(i).setFare(fare);
                                                    Secondregions.get(i).setMinFare(fare_min);
                                                    Secondregions.get(i).setMaxFare(fare_max);

                                                    if(resionCar==0){
                                                        Secondregions.get(i).setBusy(true);
                                                        Secondregions.get(i).setNearestDriverEta(resionCar);
                                                    }else{
                                                        Secondregions.get(i).setBusy(false);
                                                        Secondregions.get(i).setNearestDriverEta(resionCar);
                                                    }
                                                }
                                            }
                                        }
                                        vehiclesSecondRegionAdapter.notifyDataSetChanged();
                                    }
                                    if (regions.size()==0){
                                        for (int i = 0; i < response.body().getRegions().size(); i++) {
                                            Oldregions.add(i,response.body().getRegions().get(i));
                                            regions.add(i,response.body().getRegions().get(i));
                                        }
                                        for (int i = 0; i < response.body().getRegions().size(); i++) {

                                            if (i<=2){
                                                Secondregions.add(i,response.body().getRegions().get(i));
                                            }
                                        }


                                        vehiclesSecondRegionAdapter = new VehiclesSecondRegionAdapter(mContext,
                                                regions,
                                                response.body().getCurrency(),behaviorConfirm,Oldregions,regions);

                                        vehiclesRegionAdapter = new VehiclesRegionAdapter(mContext,
                                                regions,
                                                response.body().getCurrency(),behaviorConfirm,Oldregions,Secondregions,vehiclesSecondRegionAdapter);

                                        recyclerViewVehicle.setAdapter(vehiclesRegionAdapter);
                                        recyclerViewVehicleSecond.setAdapter(vehiclesSecondRegionAdapter);
                                    }

                                }
                                btnConfirmRequestDisabled.setVisibility(View.GONE);
                                buttonConfirmRequest.setVisibility(View.VISIBLE);

                                //changeTimeInMarkerRegion(response.body().getRegions(),0);

                                Bitmap bmp = BitmapFactory.decodeResource(mContext.getResources(),
                                        R.drawable.ic_car_marker);

                                if (mDriverList!= null && mDriverList.size() == 0) {
                                    mDriverList = (ArrayList<Driver>) response.body().getDrivers();
                                    for (int i = 0; i < mDriverList.size(); i++) {
                                        try {
                                            URL url = new URL(mDriverList.get(i).getHistoryIcon());
                                            bmp = BitmapFactory.decodeStream(url.openConnection().getInputStream());
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }
                                        mDriverList.get(i).setMarker(addCarMarkerAndGet(new LatLng(response.body().getDrivers().get(i).getLatitude(),
                                                response.body().getDrivers().get(i).getLongitude())));
                                        mDriverList.get(i).getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(bmp));
                                    }
                                }else{
                                    tvLogs.append(" ~ SelectedCate = "+vehiclesRegionAdapter.getSelectedRegion().getRegionName()+"\n**********************\n");
                                    for (int i = 0; i < mDriverList.size(); i++) {
                                        if(Objects.equals(vehiclesRegionAdapter.getSelectedRegion().getVehicleType(), mDriverList.get(i).getVehicleType())){
                                            for (int j = 0; j < response.body().getDrivers().size(); j++) {
                                                if(Objects.equals(mDriverList.get(i).getDriverId(), response.body().getDrivers().get(j).getDriverId())){

                                                    pastLatLngRide = new LatLng(mDriverList.get(i).getLatitude(),
                                                            mDriverList.get(i).getLongitude());

                                                    SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
                                                    String currentDateandTime = sdf.format(new Date());

                                                    //append the new text to the bottom of the TextView
                                                    tvLogs.append(currentDateandTime+" ~ pastLatLng = "+mDriverList.get(i).getLatitude()+","+
                                                            mDriverList.get(i).getLongitude()+"\n**********************\n");

                                                    int finalJ = j;
                                                    runOnUiThread(new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
                                                            String currentDateandTime = sdf.format(new Date());

                                                            //append the new text to the bottom of the TextView
                                                            tvLogs.append(currentDateandTime+" ~ newlatlng = "+response.body().getDrivers().get(finalJ).getLatitude()+""+
                                                                    response.body().getDrivers().get(finalJ).getLongitude()+"\n**********************\n");

                                                            //INSTEAD, scroll all the way down with:
                                                            scView.post(new Runnable()
                                                            {
                                                                public void run()
                                                                {
                                                                    scView.fullScroll(View.FOCUS_DOWN);
                                                                }
                                                            });
                                                        }
                                                    });

                                                    newLatLngRide = new LatLng( response.body().getDrivers().get(j).getLatitude(),
                                                            response.body().getDrivers().get(j).getLongitude());
                                                    updateBusLocation("3",pastLatLngRide, newLatLngRide,mDriverList.get(i).getMarker());
                                                    mDriverList.get(i).setLatitude(response.body().getDrivers().get(j).getLatitude());
                                                    mDriverList.get(i).setLongitude(response.body().getDrivers().get(j).getLongitude());
                                                }
                                            }
                                        }
                                        else{
                                            Log.e("Insidee Loop 4779" ,mDriverList.get(i).getVehicleType()+"");
                                            mDriverList.get(i).getMarker().remove();
                                        }
                                    }
                                }
                            }
                            else if(response.body().getFlag()==ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    response.body().getFlag()==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                                com.inride.android.Utils.Utils.logoutUser(mContext, HomeActivity.this);
                                cancelFindDriverETATime();
                            }
                            else if(response.body().getFlag()==ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
                                if (!isDialodShow()){
                                    somethingWentWrongDialog();
                                }

                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onFailure(Call<RegionFareModel> call, Throwable t) {
                        t.printStackTrace();
                        if (!isDialodShow()){
                            somethingWentWrongDialog();
                        }

                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    public void updateDriverMarker(){
        if(vehiclesRegionAdapter != null){
            Region selectedRegion = vehiclesRegionAdapter.getSelectedRegion();
            Bitmap bmp = BitmapFactory.decodeResource(mContext.getResources(),
                    R.drawable.ic_car_marker);


            if(mDriverList.size()>0 && selectedRegion.getRegionName() != null){
                for (int i = 0; i < mDriverList.size(); i++) {
                    if(selectedRegion != null && Objects.equals(selectedRegion.getVehicleType(), mDriverList.get(i).getVehicleType())){
                        try {
                            URL url = new URL(mDriverList.get(i).getHistoryIcon());
                            bmp = BitmapFactory.decodeStream(url.openConnection().getInputStream());
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        mDriverList.get(i).setMarker(addCarMarkerAndGet(new LatLng(mDriverList.get(i).getLatitude(),
                                mDriverList.get(i).getLongitude())));
                        mDriverList.get(i).getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(bmp));
                    }else{
                        mDriverList.get(i).getMarker().remove();
                    }
                }
            }else{
                for (int i = 0; i < mDriverList.size(); i++) {
                    try {
                        URL url = new URL(mDriverList.get(i).getHistoryIcon());
                        bmp = BitmapFactory.decodeStream(url.openConnection().getInputStream());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    mDriverList.get(i).setMarker(addCarMarkerAndGet(new LatLng(mDriverList.get(i).getLatitude(),
                            mDriverList.get(i).getLongitude())));
                    mDriverList.get(i).getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(bmp));

                    LatLng pastLatLng = new LatLng(mDriverList.get(i).getLatitude(),
                            mDriverList.get(i).getLongitude());

                    mDriverList.get(i).setMarker(addCarMarkerAndGet(pastLatLng));

                    for (int j = 0; j < mDriverList.size(); j++) {
                        if(mDriverList.get(i).getDriverId() == mDriverList.get(j).getDriverId()){
                            //Log.e("CarMoveee","chall");
                            LatLng newLatLng = new LatLng( mDriverList.get(j).getLatitude(),
                                    mDriverList.get(j).getLongitude());

                            updateBusLocation("2",pastLatLng, newLatLng,mDriverList.get(i).getMarker());
                        }
                    }
                }
            }
        }
    }

    public void changeTimeInMarkerRegion(List<Region> regions, int pos){
        LatLng currentLocationz = new LatLng(sourceLatitude, sourceLongitude);
        LatLng destLoc = new LatLng(destinationLatitude, destinationLongitude);
        int timeToReachCustomer = 0;
        int timeToReachDestination = 0;
        if(regions!= null && regions.size()>0){
            for (int i=0;i<regions.size();i++){
                if(i == pos){
                    timeToReachCustomer = regions.get(i).getNearestDriverEta();
                    timeToReachDestination = regions.get(i).getRideTime();
                    break;
                }
            }
            clearCustomerMarkers();
            if(regions.get(pos).getBusy()){

                addCustomerMarker(addCustomerPointNoneA(mMap,currentLocationz));
                addCustomerMarker(addCustomerPointNoneB(mMap,destLoc));

            }else{
                addCustomerMarker(addCustomerPointA(mMap,currentLocationz,""+timeToReachCustomer));

                Calendar currentTimeNow = Calendar.getInstance();
                System.out.println("Current time now : " + currentTimeNow.getTime());
                currentTimeNow.add(Calendar.MINUTE, (timeToReachCustomer+timeToReachDestination) );
                Date tenMinsFromNow = currentTimeNow.getTime();

                SimpleDateFormat sdf = new SimpleDateFormat("hh:mm", Locale.getDefault());
                String currentDateandTime = sdf.format(tenMinsFromNow);

                addCustomerMarker(addCustomerPointB(mMap,destLoc,currentDateandTime));
            }


            //setMarkerBounce(markersCustomers.get(0));
        }else{
            addCustomerMarker(addCustomerPointA(mMap,currentLocationz,"NA"));
            addCustomerMarker(addCustomerPointB(mMap,destLoc,"NA"));
        }
    }

    public Marker addCustomerPointB(GoogleMap map, LatLng latLng,String time) {
        MarkerOptions poolMarkerOptionEnd = new MarkerOptions();
        poolMarkerOptionEnd.title("End");
        poolMarkerOptionEnd.position(latLng);
        poolMarkerOptionEnd.zIndex(2.0f);
        // poolMarkerOptionEnd.icon(BitmapDescriptorFactory.fromBitmap(resizeBitmap("arrived_marker_ic",100,150)));
        poolMarkerOptionEnd.icon(BitmapDescriptorFactory.fromBitmap(
                getArriveTextBitmapSvg(mContext, "Arrived by "+time, 15)));

        return map.addMarker(poolMarkerOptionEnd);
    }

    public Marker addCustomerPointA(GoogleMap map, LatLng latLng,String time) {
        MarkerOptions poolMarkerOptionStart = new MarkerOptions();
        poolMarkerOptionStart.title("Pickup location");
        poolMarkerOptionStart.position(latLng);
        poolMarkerOptionStart.zIndex(2.0f);
        // poolMarkerOptionStart.icon(BitmapDescriptorFactory.fromBitmap(getTextBitmap(mContext, time, 16)));
        poolMarkerOptionStart.icon(BitmapDescriptorFactory.fromBitmap(createStoreMarker(time)));
        return map.addMarker(poolMarkerOptionStart);
    }

    public Marker addCustomerPointNoneA(GoogleMap map, LatLng latLng) {

        MarkerOptions markerOptions = new MarkerOptions().position(latLng)
                .title(getString(R.string.current_location))
                .snippet("Thinking of finding some thing...")
                .icon(bitmapDescriptorFromVector(mContext,R.drawable.ic_source_no_driver));

        return map.addMarker(markerOptions);

    }

    public Marker addCurrentLocationMarker(GoogleMap map, LatLng latLng) {

        Preferences.save(mContext,Preferences.KEY_SOURCE_LAT,latLng.latitude+"");
        Preferences.save(mContext,Preferences.KEY_SOURCE_LONG,latLng.longitude+"");



        MarkerOptions markerOptions = new MarkerOptions().position(latLng)
                .title(getString(R.string.current_location))
                .snippet("Current")
                .icon(bitmapDescriptorFromVector(mContext,R.drawable.current_location_pin));
        return map.addMarker(markerOptions);

    }

    private BitmapDescriptor bitmapDescriptorFromVector(Context context, int vectorResId) {
        Drawable vectorDrawable = ContextCompat.getDrawable(context, vectorResId);
        vectorDrawable.setBounds(0, 0, vectorDrawable.getIntrinsicWidth(), vectorDrawable.getIntrinsicHeight());
        Bitmap bitmap = Bitmap.createBitmap(vectorDrawable.getIntrinsicWidth(), vectorDrawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        vectorDrawable.draw(canvas);
        return BitmapDescriptorFactory.fromBitmap(bitmap);
    }

    public Marker addCustomerPointNoneB(GoogleMap map, LatLng latLng) {
        MarkerOptions markerOptions = new MarkerOptions().position(latLng)
                .title(getString(R.string.current_location))
                .snippet("Thinking of finding some thing...")
                .icon(bitmapDescriptorFromVector(mContext,R.drawable.ic_destination_no_driver));

        return map.addMarker(markerOptions);

    }

    private ArrayList<Marker> markersCustomers = new ArrayList<>();

    private void clearCustomerMarkers() {
        for (Marker marker : markersCustomers) {
            marker.remove();
        }
        markersCustomers.clear();
    }

    private void addCustomerMarker(Marker marker) {
        markersCustomers.add(marker);
    }

    private ArrayList<Marker> markersCurrentLocation = new ArrayList<>();

    private void clearCurrentLocationMarker() {
        for (Marker marker : markersCurrentLocation) {
            marker.remove();
        }
        markersCurrentLocation.clear();
    }

    private void addCurrentLocationList(Marker marker) {
        markersCurrentLocation.add(marker);
    }



    public Bitmap getTextBitmap(final Context context, String text, final int fontSize) {
// ic_centre_pin_big
        float scale = Math.min(ASSL.Xscale(), ASSL.Yscale());
        final TextView textView = new TextView(context);
        String textToWrite = text==null?"--":text;
        textView.setText(textToWrite);

        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, (int)(2 * (float)fontSize));
        Typeface typeface = ResourcesCompat.getFont(context, R.font.ubermovetextsemibold);
        textView.setTypeface(typeface);
        textView.setPadding(0,5,0,0);
        final Rect boundsText = new Rect();
        int width = (int)(57.0f * 0.85 * 2);
        int height = (int)(95.0f * 0.85 * 2);

        final Bitmap.Config conf = Bitmap.Config.ARGB_8888;
        final Bitmap bmpText = Bitmap.createBitmap(width, height, conf);

        final Paint paint = textView.getPaint();
        paint.getTextBounds(textToWrite, 0, textView.length(), boundsText);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setColor(Color.WHITE);

        final Canvas canvasText = new Canvas(bmpText);
//amnmarker

        Drawable shape = context.getResources().getDrawable(R.drawable.marker_newpink);
        shape.setBounds(0, 0, bmpText.getWidth(), bmpText.getHeight());
        shape.draw(canvasText);
        if(text!=null){
            String minsText = context.getString(R.string.min).toUpperCase();
            try{
                minsText = Math.round(Double.parseDouble(text)) > 1 ? context.getString(R.string.mins).toUpperCase() : context.getString(R.string.min).toUpperCase();
            } catch (Exception e){
                e.printStackTrace();
            }
            int extraMargin = text.equalsIgnoreCase("-") ? (int)(50f*2):0;
            canvasText.drawText(minsText, canvasText.getWidth() / 2, (int)(23f*2) + boundsText.height() + extraMargin, paint);
            canvasText.drawText(textToWrite, canvasText.getWidth() / 2, (20f*2), paint);

        }else{
            canvasText.drawText(textToWrite, canvasText.getWidth() / 2, (23f*2), paint);

        }
        return bmpText;
    }

    private Bitmap createStoreMarker(String time) {
        View markerLayout = getLayoutInflater().inflate(R.layout.store_marker_layout, null);
        ImageView markerImage = (ImageView) markerLayout.findViewById(R.id.marker_image);
        TextView markerRating = (TextView) markerLayout.findViewById(R.id.marker_text);
        markerImage.setImageResource(R.drawable.marker_newpink);
        markerRating.setText(time);
        markerLayout.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        markerLayout.layout(0, 0, markerLayout.getMeasuredWidth(), markerLayout.getMeasuredHeight());
        final Bitmap bitmap = Bitmap.createBitmap(markerLayout.getMeasuredWidth(), markerLayout.getMeasuredHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        markerLayout.draw(canvas);
        return bitmap;
    }
    private Bitmap getArriveTextBitmapSvg(final Context context, String text, final int fontSize) {
        View markerLayout = getLayoutInflater().inflate(R.layout.arrived_marker_layout, null);
        ImageView markerImage = (ImageView) markerLayout.findViewById(R.id.marker_image);
        TextView markerRating = (TextView) markerLayout.findViewById(R.id.marker_text);
        markerImage.setImageResource(R.drawable.ic_arrived_marker);
        markerRating.setText(text);
        markerLayout.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        markerLayout.layout(0, 0, markerLayout.getMeasuredWidth(), markerLayout.getMeasuredHeight());
        final Bitmap bitmap = Bitmap.createBitmap(markerLayout.getMeasuredWidth(), markerLayout.getMeasuredHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        markerLayout.draw(canvas);
        return bitmap;
    }

    public Bitmap getArriveTextBitmap(final Context context, String text, final int fontSize) {
// ic_centre_pin_big
        final TextView textView = new TextView(context);
        String textToWrite = text==null?"--":text;
        textView.setText(textToWrite);
        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, (int)(2 * (float)fontSize));
        Typeface typeface = ResourcesCompat.getFont(context, R.font.ubermovetextsemibold);
        //textView.setGravity(Gravity.CENTER | Gravity.CENTER);
        textView.setTypeface(typeface);
        final Rect boundsText = new Rect();
        int width = (int)(220.0f * 0.85 * 2);
        int height = (int)(100.0f * 0.85 * 2);

        final Bitmap.Config conf = Bitmap.Config.ARGB_8888;
        final Bitmap bmpText = Bitmap.createBitmap(width, height, conf);

        final Paint paint = textView.getPaint();
        paint.getTextBounds(textToWrite, 0, textView.length(), boundsText);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.FILL);


        final Canvas canvasText = new Canvas(bmpText);
        Drawable shape = context.getResources().getDrawable(R.drawable.arrived_marker_ic);
        shape.setBounds(0, 0, bmpText.getWidth(), bmpText.getHeight());
        shape.draw(canvasText);
        if(text!=null){
            canvasText.drawText(textToWrite, canvasText.getWidth() / 2, (25f*2), paint);
        }else{
            canvasText.drawText(textToWrite, canvasText.getWidth() / 2, (25f*2), paint);

        }
        return bmpText;
    }

    public void changeConfirmButtonName(String name) {
        buttonConfirmRequest.setText(getResources().getString(R.string.select) + " " + name);
        llPaymentDialog.setVisibility(View.VISIBLE);
        llamount.setVisibility(View.VISIBLE);
        updateDriverMarker();
    }

    public void showBottomSheetDialog(Region mRegionObj,String currency) {

        bottomSheetDialog = new BottomSheetDialog(this);
        bottomSheetDialog.setContentView(R.layout.offer_fare_bottom_sheet_dialog_layout);
        bottomSheetDialog.setCancelable(false);
        bottomSheetDialog.getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|
                        WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);

        TextView btnBack=bottomSheetDialog.findViewById(R.id.btnBack);
        TextView buttonConfirmRequest=bottomSheetDialog.findViewById(R.id.buttonConfirmRequest);
        TextView tvLoading=bottomSheetDialog.findViewById(R.id.tvLoading);
        TextView tvCurrency=bottomSheetDialog.findViewById(R.id.tvCurrency);
        TextView lblRecemeded=bottomSheetDialog.findViewById(R.id.lblRecemeded);
        TextView lblOfferReason=bottomSheetDialog.findViewById(R.id.lblOfferReason);
        LinearLayout llOfferPrice=bottomSheetDialog.findViewById(R.id.llOfferPrice);
        EditText etOfferPrice=bottomSheetDialog.findViewById(R.id.etOfferPrice);
        etOfferPrice.requestFocus();

        bottomSheetDialog.show();
        bottomSheetDialog.getBehavior().setDraggable(false);
        bottomSheetDialog.getBehavior().setMaxHeight(600*3);
        isOfferFareShow = true;
        Gson gson = new GsonBuilder().create();
        BiddingText biddingText  = gson.fromJson(Preferences.get(mContext, Preferences.BID_MESAGE), new TypeToken<BiddingText>() {
        }.getType());

        lblRecemeded.setText(biddingText.getRecommendedFare().getTitle());
        lblOfferReason.setText(biddingText.getRecommendedFare().getDesc());

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                com.inride.android.Utils.Utils.showSoftKeyboard(HomeActivity.this,etOfferPrice);
            }
        },200);
        tvCurrency.setText(currency);
        etOfferPrice.setText(mRegionObj.getMinFare()+"");
        etOfferPrice.requestFocus();
        etOfferPrice.setSelection(etOfferPrice.getText().length());

        llOfferPrice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                com.inride.android.Utils.Utils.showSoftKeyboard(HomeActivity.this,etOfferPrice);
                etOfferPrice.requestFocus();
            }
        });

        KeyboardVisibilityEvent.setEventListener(this, new KeyboardVisibilityEventListener() {

            @Override
            public void onVisibilityChanged(boolean isOpen) {

                if (isOpen){

                }
                else{
                    bottomSheetDialog.dismiss();
                }
            }
        });
        ImageView cancel_button=bottomSheetDialog.findViewById(R.id.cancel_button);
        cancel_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // try {
                InputMethodManager imm = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(btnBack.getWindowToken(), InputMethodManager.RESULT_UNCHANGED_SHOWN);
                if (gofromfindDriver == 1){
                    gofromfindDriver = 0;
                    behaviorInitial.setState(BottomSheetBehavior.STATE_COLLAPSED);
                    bottomSheetDialog.dismiss();
                    isOfferFareShow = false;
                }else{
                    bottomSheetDialog.dismiss();
                    isOfferFareShow = false;
                    slidingLayoutConfirm.setVisibility(View.VISIBLE);
                    whereToLayout.setVisibility(View.VISIBLE);
                    imgCurrentLocation.setVisibility(View.VISIBLE);
                    google_logo.setVisibility(View.VISIBLE);
                }
            }
        });

        buttonConfirmRequest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!etOfferPrice.getText().toString().equals("")){
                    buttonConfirmRequest.setVisibility(View.GONE);
                    tvLoading.setVisibility(View.VISIBLE);
                    gofromfindDriver =0;
                    double enteredFare = Double.parseDouble(etOfferPrice.getText().toString());
                    if(mRegionObj.getMinFare() <= enteredFare){

                        if(mRegionObj.getMaxFare() <= enteredFare){
                            Log.e("1","1");
                            // com.inride.android.Utils.Utils.hideSoftKeyboard(HomeActivity.this,etOfferPrice);
                            lblRecemeded.setText(biddingText.getMaxFareError().getTitle());
                            lblOfferReason.setText(biddingText.getMaxFareError().getDesc());
                            lblRecemeded.setTextColor(getResources().getColor(R.color.red_new));

                            buttonConfirmRequest.setVisibility(View.VISIBLE);
                            tvLoading.setVisibility(View.GONE);

                        }else{
                            Log.e("1","1");
                            com.inride.android.Utils.Utils.hideSoftKeyboard(HomeActivity.this,etOfferPrice);
                            etOfferPrice.clearFocus();

                            //call aman
                            if(mRegionObj != null){

                                int cancelTime = mRegionObj.getCancel_threshold_time();
                                int cancelAmount = mRegionObj.getCancellation_charges();
                                if (cancelTime==0){
                                    Preferences.save(mContext,Preferences.CANCELATION_TIME, "0");
                                    Preferences.save(mContext,Preferences.CANCELATION_AMOUNT, "0");
                                }else{
                                    Preferences.save(mContext,Preferences.CANCELATION_TIME, ""+cancelTime);
                                    Preferences.save(mContext,Preferences.CANCELATION_AMOUNT, ""+cancelAmount);
                                }



                            }


                            callApiStartBid(mRegionObj,enteredFare,buttonConfirmRequest,tvLoading);
                            //openFareErrorAndRequest(mRegionObj,currency);
                            lblRecemeded.setText(biddingText.getRecommendedFare().getTitle());
                            lblOfferReason.setText(biddingText.getRecommendedFare().getDesc());

                            lblRecemeded.setTextColor(getResources().getColor(R.color.enter_code));
                            lblOfferReason.setTextColor(getResources().getColor(R.color.enter_code));
                        }

                    }else{

                        lblRecemeded.setText(biddingText.getMinFareError().getTitle()+" "+mCurrency+""+mRegionObj.getFare());
                        lblRecemeded.setTextColor(getResources().getColor(R.color.red_new));

                        SpannableStringBuilder builder = new SpannableStringBuilder();

                        String greyColor = biddingText.getMinFareError().getDesc();
                        SpannableString redSpannable= new SpannableString(greyColor);
                        redSpannable.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.enter_code)), 0, greyColor.length(), 0);
                        builder.append(redSpannable);

                        String pinkNew = " "+mCurrency+""+mRegionObj.getMinFare();
                        SpannableString whiteSpannable= new SpannableString(pinkNew);
                        whiteSpannable.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.pink_new)), 0, pinkNew.length(), 0);
                        builder.append(whiteSpannable);

                        lblOfferReason.setText(builder, TextView.BufferType.SPANNABLE);

                        buttonConfirmRequest.setVisibility(View.VISIBLE);
                        tvLoading.setVisibility(View.GONE);

                        Log.e("12","12");
                        //openFareErrorAndRequest(mRegionObj,currency);
                    }
                    slidingLayoutConfirm.setVisibility(View.VISIBLE);
                    whereToLayout.setVisibility(View.VISIBLE);
                    imgCurrentLocation.setVisibility(View.VISIBLE);
                    google_logo.setVisibility(View.VISIBLE);
                }
            }
        });

    }
    /* public void openOfferFareDialog(Region mRegionObj,String currency){
         //slidingLayoutConfirm.setVisibility(View.INVISIBLE);
         //   whereToLayout.setVisibility(View.INVISIBLE);
         //   imgCurrentLocation.setVisibility(View.INVISIBLE);
         //dialogOffer = new Dialog(mContext, R.style.Theme_Dialog_close);
 //aman working
         dialogOffer = new Dialog(mContext, R.style.Theme_Dialog) {
             @Override
             public boolean onTouchEvent(MotionEvent event) {
                 // Tap anywhere to close dialog.
                 Rect dialogBounds = new Rect();
                 getWindow().getDecorView().getHitRect(dialogBounds);
                 if (!dialogBounds.contains((int) event.getX(),
                         (int) event.getY())) {
                     // You have clicked the grey area
                     InputMethodManager inputMethodManager = (InputMethodManager) mContext
                             .getSystemService(mContext.INPUT_METHOD_SERVICE);
                     inputMethodManager.hideSoftInputFromWindow(dialogOffer
                             .getCurrentFocus().getWindowToken(), 0);
                     dialogOffer.dismiss();
                     // stop activity closing
                 } else {
                     InputMethodManager inputMethodManager = (InputMethodManager) mContext
                             .getSystemService(mContext.INPUT_METHOD_SERVICE);
                     inputMethodManager.hideSoftInputFromWindow(dialogOffer
                             .getCurrentFocus().getWindowToken(), 0);
                     dialogOffer.dismiss();
                 }

                 return true;
             }
         };


         WindowManager.LayoutParams params = getWindow().getAttributes();
         params.width = WindowManager.LayoutParams.MATCH_PARENT;
         params.height = WindowManager.LayoutParams.MATCH_PARENT;
         params.gravity = Gravity.CENTER;
         getWindow().setAttributes(params);

         getWindow().setFlags(WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH, WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH);

         dialogOffer.setCancelable(false);
         dialogOffer.setCanceledOnTouchOutside(false);

         dialogOffer.setContentView(R.layout.offer_fare_dialog_layout);
         TextView btnBack=dialogOffer.findViewById(R.id.btnBack);
         TextView buttonConfirmRequest=dialogOffer.findViewById(R.id.buttonConfirmRequest);
         TextView tvLoading=dialogOffer.findViewById(R.id.tvLoading);
         TextView tvCurrency=dialogOffer.findViewById(R.id.tvCurrency);
         TextView lblRecemeded=dialogOffer.findViewById(R.id.lblRecemeded);
         TextView lblOfferReason=dialogOffer.findViewById(R.id.lblOfferReason);
         LinearLayout llOfferPrice=dialogOffer.findViewById(R.id.llOfferPrice);
         // dialogOffer.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

         Gson gson = new GsonBuilder().create();
         BiddingText biddingText  = gson.fromJson(Preferences.get(mContext, Preferences.BID_MESAGE), new TypeToken<BiddingText>() {
         }.getType());

         lblRecemeded.setText(biddingText.getRecommendedFare().getTitle());
         lblOfferReason.setText(biddingText.getRecommendedFare().getDesc());

         EditText etOfferPrice=dialogOffer.findViewById(R.id.etOfferPrice);
         new Handler().postDelayed(new Runnable() {
             @Override
             public void run() {
                 com.inride.android.Utils.Utils.showSoftKeyboard(HomeActivity.this,etOfferPrice);
             }
         },200);
         tvCurrency.setText(currency);
         etOfferPrice.setText(mRegionObj.getMinFare()+"");
         etOfferPrice.requestFocus();

         llOfferPrice.setOnClickListener(new View.OnClickListener() {
             @Override
             public void onClick(View view) {
                 com.inride.android.Utils.Utils.showSoftKeyboard(HomeActivity.this,etOfferPrice);
                 etOfferPrice.requestFocus();
             }
         });

         btnBack.setOnClickListener(new View.OnClickListener() {
             @Override
             public void onClick(View view) {
                 // try {
                 InputMethodManager imm = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
                 imm.hideSoftInputFromWindow(btnBack.getWindowToken(), InputMethodManager.RESULT_UNCHANGED_SHOWN);

                 // }catch (Exception e){

                 // }
                 final Handler handler = new Handler(Looper.getMainLooper());
                 handler.postDelayed(new Runnable() {
                     @Override
                     public void run() {
                         if (gofromfindDriver == 1){
                             gofromfindDriver = 0;
                             behaviorInitial.setState(BottomSheetBehavior.STATE_COLLAPSED);
                             dialogOffer.dismiss();
                             isOfferFareShow = false;
                         }else{
                             dialogOffer.dismiss();
                             isOfferFareShow = false;
                             slidingLayoutConfirm.setVisibility(View.VISIBLE);
                             whereToLayout.setVisibility(View.VISIBLE);
                             imgCurrentLocation.setVisibility(View.VISIBLE);
                         }



                     }
                 }, 600);


             }
         });

         buttonConfirmRequest.setOnClickListener(new View.OnClickListener() {
             @Override
             public void onClick(View view) {
                 if(!etOfferPrice.getText().toString().equals("")){
                     buttonConfirmRequest.setVisibility(View.GONE);
                     tvLoading.setVisibility(View.VISIBLE);
                     gofromfindDriver =0;
                     double enteredFare = Double.parseDouble(etOfferPrice.getText().toString());
                     if(mRegionObj.getMinFare() <= enteredFare){

                         if(mRegionObj.getMaxFare() <= enteredFare){
                             Log.e("1","1");
                             com.inride.android.Utils.Utils.hideSoftKeyboard(HomeActivity.this,etOfferPrice);
                             lblRecemeded.setText(biddingText.getMaxFareError().getTitle());
                             lblOfferReason.setText(biddingText.getMaxFareError().getDesc());
                             lblRecemeded.setTextColor(getResources().getColor(R.color.red_new));

                             buttonConfirmRequest.setVisibility(View.VISIBLE);
                             tvLoading.setVisibility(View.GONE);

                         }else{
                             Log.e("1","1");
                             com.inride.android.Utils.Utils.hideSoftKeyboard(HomeActivity.this,etOfferPrice);
                             etOfferPrice.clearFocus();


                             callApiStartBid(mRegionObj,enteredFare,buttonConfirmRequest,tvLoading);
                             //openFareErrorAndRequest(mRegionObj,currency);
                             lblRecemeded.setText(biddingText.getRecommendedFare().getTitle());
                             lblOfferReason.setText(biddingText.getRecommendedFare().getDesc());

                             lblRecemeded.setTextColor(getResources().getColor(R.color.enter_code));
                             lblOfferReason.setTextColor(getResources().getColor(R.color.enter_code));
                         }

                     }else{

                         lblRecemeded.setText(biddingText.getMinFareError().getTitle()+" "+mCurrency+""+mRegionObj.getFare());
                         lblRecemeded.setTextColor(getResources().getColor(R.color.red_new));

                         SpannableStringBuilder builder = new SpannableStringBuilder();

                         String greyColor = biddingText.getMinFareError().getDesc();
                         SpannableString redSpannable= new SpannableString(greyColor);
                         redSpannable.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.enter_code)), 0, greyColor.length(), 0);
                         builder.append(redSpannable);

                         String pinkNew = " "+mCurrency+""+mRegionObj.getMinFare();
                         SpannableString whiteSpannable= new SpannableString(pinkNew);
                         whiteSpannable.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.pink_new)), 0, pinkNew.length(), 0);
                         builder.append(whiteSpannable);

                         lblOfferReason.setText(builder, TextView.BufferType.SPANNABLE);

                         buttonConfirmRequest.setVisibility(View.VISIBLE);
                         tvLoading.setVisibility(View.GONE);

                         Log.e("12","12");
                         //openFareErrorAndRequest(mRegionObj,currency);
                     }
                     slidingLayoutConfirm.setVisibility(View.VISIBLE);
                     whereToLayout.setVisibility(View.VISIBLE);
                     imgCurrentLocation.setVisibility(View.VISIBLE);
                 }
             }
         });


         dialogOffer.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
         dialogOffer.show();
         isOfferFareShow = true;
     }
 */
    private void callApiStartBid(Region mRegionObj,Double enteredAmount,TextView buttonConfirmRequest,TextView tvLoading) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

                HashMap<String, String> params = new HashMap<>();
                params.put("client_id", "EEBUOvQq7RRJBxJm");
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
                params.put("drop_location_address", Preferences.get(mContext,Preferences.KEY_DESTINATION_NAME) + "");
                params.put("ride_distance", mRegionObj.getRideDistance()+"");
                params.put("latitude", sourceLatitude + "");
                params.put("op_drop_latitude", destinationLatitude + "");
                params.put("pickup_location_address", Preferences.get(mContext,Preferences.KEY_SOURCE_NAME) + "");
                params.put("promo_to_apply", "-1");
                params.put("ride_time", "20");
                params.put("op_drop_longitude", destinationLongitude + "");
                params.put("longitude", sourceLongitude + "");
                params.put("region_id", mRegionObj.getRegionId() + "");
                params.put("customer_vat", mRegionObj.getVehicleTax() + "");
                params.put("fare", enteredAmount + "");
                params.put("current_latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE) + "");
                params.put("current_longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE) + "");

                new HomeUtil().putDefaultParams(params);
                Log.i("FindADriver-Prams", "" + new JSONObject(params));

                Call<JsonObject> resultCall = apiInterface.startBid(params);
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        buttonConfirmRequest.setVisibility(View.VISIBLE);
                        tvLoading.setVisibility(View.GONE);
                        try {
                            JSONObject jObj = new JSONObject(response.body().toString());
                            if(jObj.getInt("flag") == 200){
                                //dialogOffer.dismiss();

                                JSONObject mJSonObj = jObj.getJSONObject("data");
                                sessionId = mJSonObj.getInt("session_id");

                                Intent i = new Intent(mContext,StartBidActivity.class);
                                i.putExtra("isFromFindDriver", true);
                                i.putExtra("sessionId", sessionId);
                                i.putExtra("drop_location_address", Preferences.get(mContext,Preferences.KEY_DESTINATION_NAME) + "");
                                i.putExtra("ride_distance", mRegionObj.getRideDistance()+"");
                                i.putExtra("latitude", sourceLatitude);
                                i.putExtra("op_drop_latitude", destinationLatitude);
                                i.putExtra("pickup_location_address", Preferences.get(mContext,Preferences.KEY_SOURCE_NAME) + "");
                                i.putExtra("promo_to_apply", "-1");
                                i.putExtra("ride_time", mRegionObj.getRideTime()+"");
                                i.putExtra("driver_eta_time", mRegionObj.getNearestDriverEta()+"");
                                i.putExtra("op_drop_longitude", destinationLongitude);
                                i.putExtra("longitude", sourceLongitude );
                                i.putExtra("maxFare", ((double) mRegionObj.getMaxFare()) );
                                i.putExtra("minFare", ((double) mRegionObj.getMinFare()) );
                                i.putExtra("enteredAmount", enteredAmount );
                                i.putExtra("fare_interval", mRegionObj.getFareInterval() );
                                i.putExtra("currency", mCurrency);
                                i.putExtra("region_id", mRegionObj.getRegionId());
                                startActivity(i);
                                bottomSheetDialog.dismiss();
                                Toast.makeText(mContext, "Request has been sent", Toast.LENGTH_SHORT).show();
                            }

                            else if(jObj.getInt("flag")==ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    jObj.getInt("flag")==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                                com.inride.android.Utils.Utils.logoutUser(mContext, HomeActivity.this);
                            }
                            else if(jObj.getInt("flag")== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
                                if (!isDialodShow()){
                                    somethingWentWrongDialog();
                                }

                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        buttonConfirmRequest.setVisibility(View.VISIBLE);
                        tvLoading.setVisibility(View.GONE);
                        t.printStackTrace();
                        if (!isDialodShow()){
                            somethingWentWrongDialog();
                        }

                    }
                });
            } catch (Exception e) {
                buttonConfirmRequest.setVisibility(View.VISIBLE);
                tvLoading.setVisibility(View.GONE);
                e.printStackTrace();
                if (!isDialodShow()){
                    somethingWentWrongDialog();
                }

            }
        }
    }


    /////////************** Place Picker ******************//////////////

    private void callGetCityApiOnSetOnMap(Double selectedLat,Double selectLong) {
        selectedLatSetOnMap = selectedLat;
        selectedLongSetOnMap = selectLong;
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

                HashMap<String, String> params = new HashMap<>();
                params.put("client_id", "EEBUOvQq7RRJBxJm");
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
                if(isPickUp){
                    params.put("to_lat", selectedLat + "");
                    params.put("to_long", selectLong+"");
                }else{
                    params.put("to_lat", Preferences.get(mContext,Preferences.KEY_SOURCE_LAT) + "");
                    params.put("to_long", Preferences.get(mContext,Preferences.KEY_SOURCE_LONG) +"");
                    params.put("from_lat", selectedLat + "");
                    params.put("from_long", selectLong + "");
                }

                params.put("current_latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE) + "");
                params.put("current_longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE) + "");
                if(isPickUp){
                    params.put("pickup_changed", "YES");
                    params.put("drop_changed", "NO");
                }else{
                    params.put("pickup_changed", "NO");
                    params.put("drop_changed", "YES");
                }

                new HomeUtil().putDefaultParams(params);
                Log.i("GetCity-Okhttp--Prams", "" + new JSONObject(params));

                Call<GetCurrenCityModel> resultCall = apiInterface.getCurrentCity(params);
                resultCall.enqueue(new Callback<GetCurrenCityModel>() {
                    @Override
                    public void onResponse(Call<GetCurrenCityModel> call, Response<GetCurrenCityModel> response) {

                        Gson gson = new Gson();
                        String successResponse = gson.toJson(response.body());
                        if(response.body().getFlag() == 143){
                            selectedPlaceSetOnMap = response.body().getToAddressName();
                            llDataFounOnSetOnMap.setVisibility(View.VISIBLE);
                            llNoLocationOnSetOnMap.setVisibility(View.GONE);
                            if(isPickUp){
                                markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_source));
                                String[] addressTitle = response.body().getToAddressName().split(",");
                                tvPlaceNameOnSetOnMap.setText(addressTitle[0]);
                                tvPlaceAddressOnSetOnMap.setText(response.body().getToAddressName());
                            }else{
                                markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_destination));
                                tvPlaceNameOnSetOnMap.setText(response.body().getFromAddressName());
                                tvPlaceAddressOnSetOnMap.setText(response.body().getFromAddressName());
                            }
                        }else if(response.body().getFlag() == 151){
                            if(isPickUp) {
                                markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_source_notavailable));
                            }
                            else{
                                markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_destination));
                            }
                            llDataFounOnSetOnMap.setVisibility(View.GONE);
                            llNoLocationOnSetOnMap.setVisibility(View.VISIBLE);
                            // tvNoPlaceFoundTitle.setText(getString(R.string.bee_not_available));
                            tvNoPlaceFoundTitle.setText(response.body().getMsg());
                            tvNoPlaceFoundSubTitle.setText(response.body().getDescription());
                        }else if(response.body().getFlag() == 152){
                            if(isPickUp) {
                                markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_source_notavailable));
                            }else{
                                markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_destination_notavailable));

                            }
                            llDataFounOnSetOnMap.setVisibility(View.GONE);
                            llNoLocationOnSetOnMap.setVisibility(View.VISIBLE);
                            tvNoPlaceFoundTitle.setText(response.body().getMsg());
                            tvNoPlaceFoundSubTitle.setText(response.body().getDescription());
                        }
                        else if(response.body().getFlag()== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                response.body().getFlag()==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                            com.inride.android.Utils.Utils.logoutUser(mContext, HomeActivity.this);

                        }
                        else if(response.body().getFlag()==ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
                            if (!isDialodShow()){
                                somethingWentWrongDialog();
                            }

                        }

                    }

                    @Override
                    public void onFailure(Call<GetCurrenCityModel> call, Throwable t) {
                        t.printStackTrace();
                        if (!isDialodShow()){
                            somethingWentWrongDialog();
                        }

                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public Marker addSetOnMapMarker( LatLng latLng) {
        MarkerOptions poolMarkerOptionStart = new MarkerOptions();
        poolMarkerOptionStart.title("Pickup location");
        poolMarkerOptionStart.position(latLng);
        poolMarkerOptionStart.zIndex(2.0f);
        poolMarkerOptionStart.icon(BitmapDescriptorFactory.fromResource(R.drawable.source_marker_marker));

        return mMap.addMarker(poolMarkerOptionStart);
    }

    public void openSourcePickerFroFindDriverScreen() {
        isFromMarkerClick = true;
        isPickUp = true;
        manageState = ApiResponseFlags.OPEN_PLACE_SOURCE_MAPMARKER; // Open Set on Map click on source
        /*clearCustomerMarkers();
        if(pathToDropLocationPolyline!= null){
            pathToDropLocationPolyline.remove();
        }*/
        if(markersCustomers != null && markersCustomers.size()>0){
            markersCustomers.get(0).setVisible(false);
            markersCustomers.get(1).setVisible(false);
        }
        if(pathToDropLocationPolyline!= null){
            pathToDropLocationPolyline.setVisible(false);
        }
        Log.e("MapPadding","9");
        mMap.setPadding(0, 0, 0, 0);

        whereToLayout.setVisibility(View.GONE);
        menuImgView.setVisibility(View.GONE);
        imgCurrentLocation.setVisibility(View.GONE);
        google_logo.setVisibility(View.GONE);
        txt_main_heading.setVisibility(View.GONE);
        relativeFindDriver.setVisibility(View.GONE);
        llPlacePickerMain.setVisibility(View.VISIBLE);
        markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_source));

        LatLng currentLocation = new LatLng(sourceLatitude, sourceLongitude);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 12));
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 17.0f), 1000, null);
            }
        },1000);

        btnConfirmDestinationOnSetOnMap.setText(getString(R.string.confirm_location));
    }

    public void openDestinationPickerFroFindDriverScreen() {
        isFromMarkerClick = true;
        isPickUp = false;
        manageState = ApiResponseFlags.OPEN_PLACE_DEST_MAPMARKER;; // Open Set on Map click on destination

        if(markersCustomers != null && markersCustomers.size()>0){
            markersCustomers.get(0).setVisible(false);
            markersCustomers.get(1).setVisible(false);
        }
        if(pathToDropLocationPolyline!= null){
            pathToDropLocationPolyline.setVisible(false);
        }

        Log.e("MapPadding","10");
        mMap.setPadding(0, 0, 0, 0);

        Log.e("longtitude",destinationLatitude+"");
        whereToLayout.setVisibility(View.GONE);
        imgCurrentLocation.setVisibility(View.GONE);
        google_logo.setVisibility(View.GONE);
        menuImgView.setVisibility(View.GONE);
        txt_main_heading.setVisibility(View.GONE);
        relativeFindDriver.setVisibility(View.GONE);
        llPlacePickerMain.setVisibility(View.VISIBLE);
        LatLng currentLocation = new LatLng(destinationLatitude, destinationLongitude);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 12));
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 17.0f), 1000, null);
            }
        },1000);
        markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_destination));
        btnConfirmDestinationOnSetOnMap.setText(getString(R.string.confirm_destination));
    }

    @Override
    public boolean onMarkerClick(@NonNull Marker marker) {

        if(markersCustomers != null && markersCustomers.size()>0 && markersCustomers.get(0).equals(marker)){
            openSourcePickerFroFindDriverScreen();
        }else if(markersCustomers != null && markersCustomers.size()>0 && markersCustomers.get(1).equals(marker)){
            openDestinationPickerFroFindDriverScreen();
        }
        return false;
    }

    public Float getRotation(LatLng start, LatLng end) {
        Double latDifference = abs(start.latitude - end.latitude);
        Double lngDifference = abs(start.longitude - end.longitude);
        float rotation = -1F;
        if(start.latitude < end.latitude && start.longitude < end.longitude){
            rotation = (float) Math.toDegrees(atan(lngDifference / latDifference));
        }
        if(start.latitude >= end.latitude && start.longitude < end.longitude) {
            rotation = (float) (90 - Math.toDegrees(atan(lngDifference / latDifference)) + 90);
        }
        if(start.latitude >= end.latitude && start.longitude >= end.longitude)  {
            rotation = (float) (Math.toDegrees(atan(lngDifference / latDifference)) + 180);
        }
        if(start.latitude < end.latitude && start.longitude >= end.longitude) {
            rotation =
                    (float) (90 - Math.toDegrees(atan(lngDifference / latDifference)) + 270);
        }
        return rotation;
    }

}