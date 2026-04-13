//package com.inride.client.presentation.activity;
//
//import static android.Manifest.permission.ACCESS_COARSE_LOCATION;
//import static android.Manifest.permission.ACCESS_FINE_LOCATION;
//import static com.inride.client.core.util.Utils.decodePoly;
//import static com.inride.client.core.util.Utils.extractLatLngFromSelfServer;
//import static com.inride.client.core.util.Utils.makeURL;
//import static com.inride.client.core.util.Utils.makeURLForSelf;
//import static com.inride.client.core.fcm.NotificationConstant.KEY_FLAG;
//
//import android.Manifest;
//import android.animation.Animator;
//import android.animation.ObjectAnimator;
//import android.animation.ValueAnimator;
//import android.annotation.SuppressLint;
//import android.app.Activity;
//import android.app.Dialog;
//import android.app.Notification;
//import android.app.NotificationManager;
//import android.app.PendingIntent;
//import android.content.ActivityNotFoundException;
//import android.content.BroadcastReceiver;
//import android.content.Context;
//import android.content.Intent;
//import android.content.IntentFilter;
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
//import android.net.ConnectivityManager;
//import android.net.Uri;
//import android.os.Build;
//import android.os.Bundle;
//import android.os.Handler;
//import android.os.StrictMode;
//import android.os.SystemClock;
//import android.provider.Settings;
//import android.text.Editable;
//import android.text.TextUtils;
//import android.text.TextWatcher;
//import android.transition.AutoTransition;
//import android.transition.TransitionManager;
//import android.util.DisplayMetrics;
//import android.util.Log;
//import android.util.TypedValue;
//import android.view.DragEvent;
//import android.view.Menu;
//import android.view.MotionEvent;
//import android.view.View;
//import android.view.Window;
//import android.view.WindowManager;
//import android.view.animation.BounceInterpolator;
//import android.view.animation.Interpolator;
//import android.view.inputmethod.InputMethodManager;
//import android.widget.EditText;
//import android.widget.FrameLayout;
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
//import androidx.annotation.RequiresPermission;
//import androidx.constraintlayout.widget.ConstraintLayout;
//import androidx.coordinatorlayout.widget.CoordinatorLayout;
//import androidx.core.app.ActivityCompat;
//import androidx.core.app.NotificationCompat;
//import androidx.core.content.ContextCompat;
//import androidx.core.content.res.ResourcesCompat;
//import androidx.core.view.GravityCompat;
//import androidx.drawerlayout.widget.DrawerLayout;
//import androidx.fragment.app.FragmentStatePagerAdapter;
//import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//import androidx.viewpager2.widget.ViewPager2;
//
//import com.airbnb.lottie.LottieAnimationView;
//import com.facebook.shimmer.Shimmer;
//import com.facebook.shimmer.ShimmerFrameLayout;
//import com.github.florent37.singledateandtimepicker.SingleDateAndTimePicker;
//import com.google.android.gms.common.api.Status;
//import com.google.android.gms.location.FusedLocationProviderClient;
//import com.google.android.gms.location.LocationCallback;
//import com.google.android.gms.location.LocationRequest;
//import com.google.android.gms.location.LocationResult;
//import com.google.android.gms.location.LocationServices;
//import com.google.android.gms.maps.CameraUpdateFactory;
//import com.google.android.gms.maps.GoogleMap;
//import com.google.android.gms.maps.OnMapReadyCallback;
//import com.google.android.gms.maps.SupportMapFragment;
//import com.google.android.gms.maps.model.BitmapDescriptor;
//import com.google.android.gms.maps.model.BitmapDescriptorFactory;
//import com.google.android.gms.maps.model.Dash;
//import com.google.android.gms.maps.model.Gap;
//import com.google.android.gms.maps.model.LatLng;
//import com.google.android.gms.maps.model.LatLngBounds;
//import com.google.android.gms.maps.model.MapStyleOptions;
//import com.google.android.gms.maps.model.Marker;
//import com.google.android.gms.maps.model.MarkerOptions;
//import com.google.android.gms.maps.model.PatternItem;
//import com.google.android.gms.maps.model.Polyline;
//import com.google.android.gms.maps.model.PolylineOptions;
//import com.google.android.libraries.places.api.model.Place;
//import com.google.android.libraries.places.widget.AutocompleteSupportFragment;
//import com.google.android.libraries.places.widget.listener.PlaceSelectionListener;
//import com.google.android.material.bottomsheet.BottomSheetBehavior;
//import com.google.android.material.bottomsheet.BottomSheetDialog;
//import com.google.android.material.navigation.NavigationView;
//import com.google.android.material.tabs.TabLayout;
//import com.google.gson.Gson;
//import com.google.gson.GsonBuilder;
//import com.google.gson.JsonArray;
//import com.google.gson.JsonObject;
//import com.google.gson.reflect.TypeToken;
//import com.google.maps.android.SphericalUtil;
//import com.inride.client.core.util.HomeUtil;
//import com.inride.client.core.util.LocaleHelper;
//import com.inride.client.domain.models.EngagementStatus;
//import com.inride.client.domain.models.RideResponse.LastEngagementInfo;
//import com.inride.client.domain.models.RideResponse.LastRide;
//import com.inride.client.domain.models.RideResponse.RideStatusResponse;
//import com.inride.client.domain.models.driveNearby.AnimationCarUtils;
//import com.inride.client.domain.models.driveNearby.MapUtils;
//import com.inride.client.domain.models.fetchaddress.FetchAddress;
//import com.inride.client.domain.models.fetchaddress.Recent;
//import com.inride.client.domain.models.fetchaddress.SavedAddress;
//import com.inride.client.domain.models.hometab.Datum;
//import com.inride.client.domain.models.hometab.HomeTabListModel;
//import com.inride.client.domain.models.hometab.MessageEvent;
//import com.inride.client.domain.models.isInRide.IsInRideModel;
//import com.inride.client.domain.models.regionfare.Driver;
//import com.inride.client.domain.models.regionfare.Region;
//import com.inride.client.domain.models.regionfare.RegionFareModel;
//import com.inride.client.domain.models.searchSelf.SelfServerSearchModel;
//import com.inride.client.domain.models.settingModel.CityHourlyRate;
//import com.inride.client.domain.models.settingModel.Data;
//import com.inride.client.domain.models.settingModel.RegionImage;
//import com.inride.client.domain.models.settingModel.SettingResponse;
//import com.inride.client.domain.models.settingModel.SideMenu;
//import com.inride.client.domain.models.verifyOTP.MapPriority;
//import com.inride.client.domain.models.verifyOTP.PromoSetting;
//import com.inride.client.domain.models.verifyOTP.ReverseApiPriority;
//import com.inride.client.presentation.schedule.ScheduleNewModel;
//import com.inride.client.R;
//import com.inride.client.core.util.ASSL;
//import com.inride.client.core.util.AppKillService;
//import com.inride.client.core.util.DateOperations;
//import com.inride.client.core.util.EncryptionUtils;
//import com.inride.client.core.util.MyApplication;
//import com.inride.client.presentation.adapters.GoogleMapAutocompleteAdapter;
//import com.inride.client.presentation.adapters.MenuListAdapter;
//import com.inride.client.presentation.adapters.SelfSearchAutocompleteAdapter;
//import com.inride.client.presentation.adapters.VehiclesRegionAdapter;
//import com.inride.client.presentation.adapters.VehiclesSecondRegionAdapter;
//import com.inride.client.presentation.adapters.ViewPager2Adapter;
//import com.inride.client.core.common.MapStateListener;
//import com.inride.client.core.common.Preferences;
//import com.inride.client.core.common.TopSheetBehavior;
//import com.inride.client.core.common.TouchableMapFragment;
//import com.inride.client.core.util.Utils;
//import com.inride.client.core.common.WhereToKeyboardMode;
//import com.inride.client.core.common.ZoomIcon;
//import com.inride.client.databinding.ActivityHomeBinding;
//import com.inride.client.core.fcm.GCMIntentService;
//import com.inride.client.core.fcm.NotificationConstant;
//import com.inride.client.core.location.IBaseLocationListener;
//import com.inride.client.presentation.account.AccountActivity;
//import com.inride.client.presentation.auth.login.ChooseLoginActivity;
//import com.inride.client.presentation.home.HomeActivity;
//import com.inride.client.presentation.home.HomeActivity;
//import com.inride.client.presentation.promotion.PromotionActivity;
//import com.inride.client.presentation.ridehistory.RideTransactionsActivity;
//import com.inride.client.presentation.wallet.AddDifferenceWalletActivity;
//import com.inride.client.presentation.wallet.WalletBalanceActivity;
//import com.inride.client.core.receiver.MyReceiver;
//import com.inride.client.data.remote.response.autocompleteResponse.PlacesAutocompleteResponse;
//import com.inride.client.data.remote.response.autocompleteResponse.Prediction;
//import com.inride.client.data.remote.response.driverLook.DriverLookUpModel;
//import com.inride.client.core.network.retrofit.ApiClient;
//import com.inride.client.core.network.retrofit.ApiInterface;
//import com.inride.client.core.network.retrofit.ApiResponseFlags;
//import com.inride.client.core.network.retrofit.Constants;
//import com.inride.client.core.network.socket.CustomerRequestSocket;
//import com.makeramen.roundedimageview.RoundedImageView;
//import com.squareup.picasso.Picasso;
//
//import org.greenrobot.eventbus.EventBus;
//import org.greenrobot.eventbus.Subscribe;
//import org.greenrobot.eventbus.ThreadMode;
//import org.json.JSONArray;
//import org.json.JSONObject;
//
//import java.lang.reflect.Type;
//import java.text.ParseException;
//import java.text.SimpleDateFormat;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.Calendar;
//import java.util.Date;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Locale;
//import java.util.Objects;
//import java.util.TimeZone;
//import java.util.Timer;
//import java.util.TimerTask;
//
//import kotlin.jvm.internal.Intrinsics;
//import retrofit2.Call;
//import retrofit2.Callback;
//import retrofit2.Response;
//
//class HomeActivityOld extends BaseActivity implements OnMapReadyCallback,
//        DrawerLayout.DrawerListener, IBaseLocationListener, GoogleMap.OnMarkerClickListener {
//    private ActivityHomeBinding binding;
//    ShimmerFrameLayout shimmer_view_home;
//    protected LocationManager locationManager;
//    private ArrayList permissionsToRequest;
//    private ArrayList permissions = new ArrayList();
//    private final static int ALL_PERMISSIONS_RESULT = 101;
//    Context mContext = this;
//    private GoogleMap mMap;
//    int previousZoomLevel = 16;
//    TouchableMapFragment mapTouchFragment;
//    boolean isFromMarkerClick = false;
//
//    double currentLatitude = 0.0;
//    double currentLongitude = 0.0;
//    boolean isOfferFareShow = false;
//    ConstraintLayout slidingLayoutInital, topBarAnimation;
//    public static BottomSheetBehavior behaviorInitial;
//    TopSheetBehavior topBehaviour;
//    RelativeLayout rr_whereTOBackground;
//    CoordinatorLayout whereToLayout;
//    TextView cancelTxtView;
//    LinearLayout llSearchView, ll_schedule, ll_finddriver_scheduleride;
//    boolean singleClickScheduleRIde = true;
//    LinearLayout imgSetOnMapDestination, imgSetOnMapSource;
//    ImageView imageViewSearchGPSIcon, imageViewSearchInital;
//    TabLayout tabLayout;
//    TabLayout tabsInside;
//    LatLng pastLatLngRide, newLatLngRide;
//    LatLngBounds.Builder builder;
//    View vvLineinitial12;
//    TextView tvLogs;
//    ScrollView scView;
//    RelativeLayout relDestinationWhereTo, relSourceWhereTo, llWhereTo;
//    TextView textScheduleTimeDate, txt_main_heading;
//    EditText editTextSearchDestInitial, editTextSearchInitial;
//    LinearLayout ll_instagram, ll_twitter, ll_facebook;
//    int screenHeight = 0;
//    double bottomSheetOffset = 0.0;
//    RelativeLayout imageViewBackSearch;
//    private boolean isBottomSheetSlide = true;
//    private boolean isBackButtonPress = false;
//    private boolean isPickUp = true;
//    LinearLayout linearRecentView, llTabs;
//    private boolean isScheduleON = false;
//    private boolean isFromDriver = false;
//    private boolean isBackPress = false;
//    TextView txt_TextUserName;
//    ImageView imgCloseDestination, imgCloseSource;
//    RecyclerView recyclerAutoCompleteSearch;
//    RecyclerView recyclerMenuList;
//    TextView textViewTitleWhere;
//    List<SideMenu> mUserMenu = new ArrayList<>();
//    List<RegionImage> regionImages = new ArrayList<>();
//    List<SideMenu> newMenu = new ArrayList<>();
//    ImageView imgCurrentLocation, google_logo;
//
//    int bottomCurrentLocation = 0;
//    int bottomGoogleLogo = 0;
//
//    Menu navigationMenu;
//    ViewPager2 viewPager;
//    ViewPager2 viewPagerInside;
//    RoundedImageView RIUserImage;
//    RelativeLayout rr_becomeDriverView;
//    String scheduleDateTime = "";
//    String scheduleDateTimeFormate = "";
//    LinearLayout ll_hourly_ride;
//    LinearLayout ll_hourly_back;
//    TextView tvRideDetail;
//
//    TextView buttonScheduleTime;
//    TextView txt_newScheduleView, txt_scheduleTimeView, txtfindDriverScheduleTime;
//    LinearLayout inner, ll_now_findD_schedule;
//    DrawerLayout drawerLayout;
//    ImageView menuImgView, menuImgViewForNoInternet;
//    int gofromfindDriver = 0;
//    boolean isSingleclick;
//    //  ViewPagerAdapter viewPagerAdapter;
//    ViewPager2Adapter viewPagerAdapter;
//    ViewPager2Adapter viewPagerAdapterInside;
//    List<Datum> homeTabListModel = new ArrayList<>();
//    private FusedLocationProviderClient fusedLocationClient;
//
//    SupportMapFragment mapFragment;
//    private BroadcastReceiver mReciever = null;
//
//    public void broadcastIntent() {
//        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
//    }
//
//    public static WhereToKeyboardMode whereToKeyboardMode;
//
//    // Find a Driver
//    boolean isToLong = false;
//    double sourceLatitude = 0.0;
//    double destinationLatitude = 0.0;
//    double sourceLongitude = 0.0;
//    double destinationLongitude = 0.0;
//    String rideTime = "";
//    String rideDistance = "";
//    boolean fromDriver = false;
//    boolean isPromoVisible = false;
//
//    RelativeLayout relativeFindDriver;
//    PolylineOptions pathToDropLocationPolylineOptions;
//    Polyline pathToDropLocationPolyline;
//    String selected_date, mCurrency;
//    TextView selectedDateTxtv;
//    RecyclerView recyclerViewVehicle;
//    RecyclerView recyclerViewVehicleSecond;
//    TextView buttonConfirmRequest, buttonConfirmSchedule, tvBeePayment, textViewOffersConfirm, btnConfirmRequestDisabled;
//    RelativeLayout llNoRegionFound, relBottomConfirm;
//    TextView tvNoRegionTitle;
//    VehiclesRegionAdapter vehiclesRegionAdapter;
//    VehiclesSecondRegionAdapter vehiclesSecondRegionAdapter;
//    private ArrayList<Region> Oldregions = new ArrayList<>();
//    private ArrayList<Region> regions = new ArrayList<>();
//    private ArrayList<Region> Secondregions = new ArrayList<>();
//
//
//    private ArrayList<CityHourlyRate> regionHourlyRate = new ArrayList<>();
//
//
//    ConstraintLayout slidingLayoutConfirm, slidingLayoutBottomConfirm;
//    BottomSheetBehavior behaviorConfirm;
//    boolean isupDonw = false;
//    BottomSheetBehavior behaviorConfirmButton;
//    TextView textViewDestSearchNew;
//    RelativeLayout imgDestinationBack, imgDestinationRight;
//    LinearLayout llPaymentDialog;
//    LinearLayout llPromoCode;
//    View vvCouponCodeConfirm;
//    TextView tvCouponCode;
//    ArrayList<Driver> mDriverList = new ArrayList<>();
//    Dialog dialogOffer;
//    BottomSheetDialog bottomSheetDialog;
//
//    //Cashback view
//    RelativeLayout llCashBack;
//    RelativeLayout swipe_layout;
//    TextView txt_description, txt_cashbackTitle, txt_ride_left;
//    RelativeLayout relPromoCodeView;
//
//    RelativeLayout swipe_layout_driver;
//    RelativeLayout llCashBackDriver, rr_backimg_driver;
//    TextView txt_cashbackTitle_driver, txt_description_driver, txt_ride_left_driver;
//    ImageView img_back_driver;
//
//
//    BottomSheetDialog SchedulebottomSheetDialog;
//    BottomSheetDialog ConfirmSchedulebottomSheetDialog;
//    Dialog dialogSchedule;
//    ImageView imgDimmer;
//    ShimmerFrameLayout shimmerLayout;
//    ShimmerFrameLayout shimmer_view_container_car_list;
//    ShimmerFrameLayout shimmer_view_container_two;
//    RelativeLayout rr_paymentView;
//    int sessionId = 0;
//    LinearLayout llWhereSourceForBottom, llWhereDestinationForBottom;
//    ImageView imgCollepseSheet;
//    LinearLayout llConfirmScreen;
//
//    // Place Picker Layout
//    ConstraintLayout llPlacePickerMain;
//    AutocompleteSupportFragment placeAutocomplete;
//    ConstraintLayout shimmer_view_dialogFindDriverConfirm, shimmer_view_dialog;
//    FrameLayout no_regionDriver_info_layout;
//    FrameLayout info_layout;
//    TextView tvNodriver_Title;
//    TextView btnChangeRegion;
//    TextView tvPlaceNameOnSetOnMap, tvPlaceAddressOnSetOnMapText;
//    TextView btnConfirmDestinationOnSetOnMap;
//    TextView btnConfirmNoRegionOnSetOnMap;
//    RelativeLayout llDataFounOnSetOnMap, llNoLocationOnSetOnMap;
//    RelativeLayout rr_blur_toolbar, llRideCancelledStatus;
//    ImageView btnMyLocationOnSetOnMap;
//    RelativeLayout btnBackOnSetOnMap;
//    TextView tvNoPlaceFoundTitle, tvNoPlaceFoundSubTitle;
//    ImageView markerSadowImageView, markerImage;
//    Double selectedLatSetOnMap = 0.0;
//    Double selectedLongSetOnMap = 0.0;
//    String selectedPlaceSetOnMap = "";
//    RelativeLayout RR_Loader;
//    ApiResponseFlags manageState = ApiResponseFlags.HOME_INITIAL;
//    int appliedPromo = 0;
//    TextView tvEnterCode;
//
//    TextView btnApplyPromoCodeTop;
//    TextView tvCouponCodeDesc, tvCouponCodeTitle;
//    ImageView imgPromoIcon;
//
//    String paymentPrereference = "";
//    TextView textViewPaymentModeValueConfirm;
//
//    String isRideCancelByUser = "";
//
//    boolean isErrorShow = true;
//
//    public int getStatusBarHeight() {
//        int result = 0;
//        int resourceId = getResources().getIdentifier("status_bar_height", "dimen", "android");
//        if (resourceId > 0) {
//            result = getResources().getDimensionPixelSize(resourceId);
//        }
//        return result;
//    }
//
//    LottieAnimationView firework_new;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//// Start the service
//        startService(new Intent(this, AppKillService.class));
//        if (!Preferences.get(mContext, Preferences.LAST_SESSION_DATA).equals("")) {
//            Intent i = new Intent(mContext, StartBidActivity.class);
//            startActivity(i);
//        }
//        DisplayMetrics displayMetrics = new DisplayMetrics();
//        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
//        screenHeight = displayMetrics.heightPixels;
//
//
//        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
//        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
//        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
//        //getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
//        getWindow().setStatusBarColor(Color.WHITE);
//        getWindow().setNavigationBarColor(Color.WHITE);
//
//
//        binding = ActivityHomeBinding.inflate(getLayoutInflater());
//        setContentView(binding.getRoot());
//
//        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
//
//        StrictMode.setThreadPolicy(policy);
//
//        if (Preferences.get(mContext, Preferences.KEY_PAYMENT_PREFERENCE).equals("")) {
//            Preferences.save(mContext, Preferences.KEY_PAYMENT_PREFERENCE, "1");
//            paymentPrereference = "1";
//        } else {
//            paymentPrereference = Preferences.get(mContext, Preferences.KEY_PAYMENT_PREFERENCE);
//        }
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
//                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
//            }
//        }
//
//        LocationRequest mLocationRequest = LocationRequest.create();
//        mLocationRequest.setInterval(6000);
//        mLocationRequest.setFastestInterval(5000);
//        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
//        LocationCallback mLocationCallback = new LocationCallback() {
//            @Override
//            public void onLocationResult(LocationResult locationResult) {
//                if (locationResult == null) {
//                    return;
//                }
//                for (Location location : locationResult.getLocations()) {
//                    if (location != null) {
//
//                        if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
//                            currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
//                            currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
//                        }
//                        LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
//
//                        clearCurrentLocationMarker();
//                        if (mMap != null) {
//                            // addCurrentLocationList(addCurrentLocationMarker(mMap,currentLocation));
//                        }
//                    }
//                }
//            }
//        };
//
//        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
//        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
//            // TODO: Consider calling
//            //    ActivityCompat#requestPermissions
//            // here to request the missing permissions, and then overriding
//            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
//            //                                          int[] grantResults)
//            // to handle the case where the user grants the permission. See the documentation
//            // for ActivityCompat#requestPermissions for more details.
//            return;
//        }
//        fusedLocationClient.requestLocationUpdates(mLocationRequest, mLocationCallback, null);
//
//        tabLayout = binding.includeHomeInitial.tabs;
//        tabsInside = binding.includeHomeInitial.tabsInside;
//        viewPager = binding.includeHomeInitial.viewPager;
//        viewPagerInside = binding.includeHomeInitial.viewPagerInside;
//        linearRecentView = binding.includeHomeInitial.linearRecentView;
//        llTabs = binding.includeHomeInitial.llTabs;
//
//        tabLayout.setOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
//            @Override
//            public void onTabSelected(TabLayout.Tab tab) {
//                viewPager.setCurrentItem(tab.getPosition());
//                tabLayout.getTabAt(tab.getPosition()).select();
//            }
//
//            @Override
//            public void onTabUnselected(TabLayout.Tab tab) {
//
//            }
//
//            @Override
//            public void onTabReselected(TabLayout.Tab tab) {
//
//            }
//        });
//        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
//            @Override
//            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
//                super.onPageScrolled(position, positionOffset, positionOffsetPixels);
//            }
//
//            @Override
//            public void onPageSelected(int position) {
//                super.onPageSelected(position);
//                viewPager.setCurrentItem(position);
//                tabLayout.getTabAt(position).select();
//                Log.e("Selected_Page", String.valueOf(position));
//            }
//
//            @Override
//            public void onPageScrollStateChanged(int state) {
//                super.onPageScrollStateChanged(state);
//            }
//        });
//
//
//        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
//            @Override
//            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
//                super.onPageScrolled(position, positionOffset, positionOffsetPixels);
//            }
//
//            @Override
//            public void onPageSelected(int position) {
//                super.onPageSelected(position);
//                viewPagerInside.setCurrentItem(position);
//                tabsInside.getTabAt(position).select();
//                Log.e("Selected_Page", String.valueOf(position));
//            }
//
//            @Override
//            public void onPageScrollStateChanged(int state) {
//                super.onPageScrollStateChanged(state);
//            }
//        });
//
//
//        tabsInside.setOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
//            @Override
//            public void onTabSelected(TabLayout.Tab tab) {
//                viewPagerInside.setCurrentItem(tab.getPosition());
//                tabsInside.getTabAt(tab.getPosition()).select();
//            }
//
//            @Override
//            public void onTabUnselected(TabLayout.Tab tab) {
//
//            }
//
//            @Override
//            public void onTabReselected(TabLayout.Tab tab) {
//
//            }
//        });
//
//        if (getIntent().getBooleanExtra("isFromSignup", false)) {
//            if (this.getIntent().getExtras() != null && this.getIntent().getExtras().containsKey("referralCode")) {
//                String referralCode = getIntent().getStringExtra("referralCode");
//                if (!referralCode.equalsIgnoreCase("")) {
//                    String title = getIntent().getStringExtra("referralTitle");
//                    String description = getIntent().getStringExtra("referralDescription");
//                    referralDialog(title, description);
//                }
//            }
//        }
//        // Stop Service if start
//
//        if (Preferences.get(mContext, Preferences.KEY_LAST_SYNC_TIME).equals("")) {
//            ShowMarketingPopup();
//        } else {
////            String lastTimeDiff = Preferences.get(mContext, Preferences.KEY_LAST_SYNC_TIME);
////            long timeDiff = getTimeDiffForMarketing(lastTimeDiff);
////            long dayDiff = getDayDiffForMarketing(lastTimeDiff);
////            if (dayDiff>0){
////                ShowMarketingPopup();
////            }else if (timeDiff>=2){
////                ShowMarketingPopup();
////            }
//            if (!Preferences.getBool(mContext, Preferences.KEY_DISPLAY_POPUP_IMAGE)) {
//                Preferences.saveBool(mContext, Preferences.KEY_DISPLAY_POPUP_IMAGE, true);
//                ShowMarketingPopup();
//            }
//        }
//
//        if (Preferences.get(mContext, Preferences.KEY_LAST_SYNC_DATE).equals("")) {
//            callFetchAddress("1");
//        } else {
//            try {
//                String lastDate = Preferences.get(mContext, Preferences.KEY_LAST_SYNC_DATE);
//                Log.d("rajuuuuu11", Preferences.get(mContext, Preferences.KEY_LAST_SYNC_DATE));
//
//                Date myDate = new Date();
//                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
//                String currentDate = sdf.format(myDate);
//                Log.d("rajuuuuu22", currentDate);
//                if (currentDate.equals(lastDate)) {
//                    Log.d("rajuuuuu", "111");
//                } else {
//                    Log.d("rajuuuuu", "2222");
//                    Preferences.save(mContext, Preferences.KEY_LAST_SYNC_DATE, currentDate);
//                    Log.d("rajuuuuu", currentDate);
//                    callFetchAddress("2");
//                }
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//
//        mReciever = new MyReceiver(this);
//        broadcastIntent();
//
//
//        if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
//            currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
//            currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
//        }
//
//        permissions.add(ACCESS_FINE_LOCATION);
//        permissions.add(ACCESS_COARSE_LOCATION);
//        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
//        permissionsToRequest = findUnAskedPermissions(permissions);
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//            if (permissionsToRequest.size() > 0)
//                requestPermissions((String[]) permissionsToRequest.toArray(new String[permissionsToRequest.size()]), ALL_PERMISSIONS_RESULT);
//        }
//
//        mapFragment = (SupportMapFragment) getSupportFragmentManager()
//                .findFragmentById(R.id.googleMap);
//        mapFragment.getMapAsync(this);
//
//        imgCurrentLocation = binding.includeMapIcon.imgCurrentLocation;
//        google_logo = binding.includeMapIcon.googleLogo;
//
//        RelativeLayout.LayoutParams defaultParamsCurrent =
//                (RelativeLayout.LayoutParams) imgCurrentLocation.getLayoutParams();
//
//        bottomCurrentLocation = defaultParamsCurrent.bottomMargin;
//
//        RelativeLayout.LayoutParams defaultParamsGoogle =
//                (RelativeLayout.LayoutParams) google_logo.getLayoutParams();
//
//        bottomGoogleLogo = defaultParamsGoogle.bottomMargin;
//
//
//        drawerLayout = binding.drawerLayout;
//        menuImgView = binding.menuImgView;
//        firework_new = binding.includeFindDriver.fireworkNew;
//        menuImgView.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                drawerLayout.openDrawer(GravityCompat.START);
//            }
//        });
//
//        menuImgViewForNoInternet = binding.menuImgViewForNoInternet;
//        menuImgViewForNoInternet.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                drawerLayout.openDrawer(GravityCompat.START);
//            }
//        });
//        drawerLayout.setDrawerListener(this);
//        NavigationView navigationView = binding.navigationView;
//        navigationView.setItemIconTintList(null);
//
//        float offset = .15f * getResources().getDisplayMetrics().widthPixels;
//        float width = getResources().getDisplayMetrics().widthPixels - offset;
//        DrawerLayout.LayoutParams params = (DrawerLayout.LayoutParams) navigationView.getLayoutParams();
//        params.width = (int) width;
//        navigationView.setLayoutParams(params);
//        navigationMenu = navigationView.getMenu();
//        //final MenuItem navigationFirstMenuItem = navigationMenu.getItem(0);
//
//        RIUserImage = binding.includeNavHeader.navImageProfile;
//        rr_becomeDriverView = binding.rrBecomeDriverView;
//        ConstraintLayout profile_headerView = binding.includeNavHeader.profileHeaderView;
//        txt_TextUserName = binding.includeNavHeader.txtTextUserName;
//
//        txt_TextUserName.setText("Guest");
//
//        mapTouchFragment = (TouchableMapFragment) getSupportFragmentManager().findFragmentById(R.id.googleMap);
//
//        textViewTitleWhere = binding.includeHomeInitial.textViewTitleWhere;
//        relSourceWhereTo = binding.includeHomeInitial.relSourceWhereTo;
//        imgSetOnMapSource = binding.includeHomeInitial.imgSetOnMapSource;
//        imageViewSearchInital = binding.includeHomeInitial.imageViewSearchInital;
//        imageViewSearchGPSIcon = binding.includeHomeInitial.imageViewSearchGPSIcon;
//        imgSetOnMapDestination = binding.includeHomeInitial.imgSetOnMapDestination;
//        imgCloseSource = binding.includeHomeInitial.imgCloseSource;
//        imgCloseDestination = binding.includeHomeInitial.imgCloseDestination;
//        imageViewBackSearch = binding.includeHomeInitial.imageViewBackSearch;
//        editTextSearchDestInitial = binding.includeHomeInitial.editTextSearchDestInitial;
//        editTextSearchInitial = binding.includeHomeInitial.editTextSearchInitial;
//        llWhereTo = binding.includeHomeInitial.llWhereTo;
//        vvLineinitial12 = binding.includeHomeInitial.vvLineinitial12;
//        txt_main_heading = binding.txtMainHeading;
//        textScheduleTimeDate = binding.includeHomeInitial.textScheduleTimeDate;
//        RR_Loader = binding.includeFindDriver.RRLoader;
//        tvEnterCode = binding.includeFindDriver.tvEnterCode;
//        textViewPaymentModeValueConfirm = binding.includeFindDriver.textViewPaymentModeValueConfirm;
//
//        btnApplyPromoCodeTop = binding.includeFindDriver.btnApplyPromoCodeTop;
//        tvCouponCodeDesc = binding.includeFindDriver.tvCouponCodeDesc;
//        tvCouponCodeTitle = binding.includeFindDriver.tvCouponCodeTitle;
//        imgPromoIcon = binding.includeFindDriver.imgPromoIcon;
//        relPromoCodeView = binding.includeFindDriver.relPromoCodeView;
//
//        swipe_layout_driver = binding.includeFindDriver.swipeLayoutDriver;
//        llCashBackDriver = binding.includeFindDriver.llCashBackDriver;
//        txt_cashbackTitle_driver = binding.includeFindDriver.txtCashbackTitleDriver;
//        txt_description_driver = binding.includeFindDriver.txtDescriptionDriver;
//        rr_backimg_driver = binding.includeFindDriver.rrBackimgDriver;
//        txt_ride_left_driver = binding.includeFindDriver.txtRideLeftDriver;
//        img_back_driver = binding.includeFindDriver.imgBackDriver;
//        ll_hourly_ride = binding.includeFindDriver.llHourlyRide;
//        ll_hourly_back = binding.includeFindDriver.llHourlyBack;
//        tvRideDetail = binding.includeFindDriver.tvRideDetail;
//        Log.w("checkPromoAppliedStrip", "checkPromoAppliedStrip3");
//        checkPromoAppliedStrip();
//
//        ll_instagram = binding.llInstagram;
//        ll_twitter = binding.llTwitter;
//        ll_facebook = binding.llFacebook;
//
//        ll_schedule = binding.includeHomeInitial.llSchedule;
//        ll_finddriver_scheduleride = binding.includeFindDriver.llFinddriverScheduleride;
//
//        ll_now_findD_schedule = binding.includeFindDriver.llNowFindDSchedule;
//        txt_newScheduleView = binding.includeHomeInitial.txtNewScheduleView;
//        txt_scheduleTimeView = binding.includeHomeInitial.txtScheduleTimeView;
//        txtfindDriverScheduleTime = binding.includeFindDriver.txtfindDriverScheduleTime;
//
//        tvLogs = binding.tvLogs;
//        scView = binding.scView;
//        relDestinationWhereTo = binding.includeHomeInitial.relDestinationWhereTo;
//        llSearchView = binding.includeHomeInitial.llSearchView;
//        recyclerAutoCompleteSearch = binding.includeHomeInitial.recyclerAutoCompleteSearch;
//        recyclerMenuList = binding.recyclerMenuList;
//
//        LinearLayoutManager mLayoutManager2 = new LinearLayoutManager(getApplicationContext());
//        LinearLayoutManager mLayoutManager5 = new LinearLayoutManager(getApplicationContext());
//        recyclerAutoCompleteSearch.setLayoutManager(mLayoutManager2);
//        recyclerMenuList.setLayoutManager(mLayoutManager5);
//
//        topBarAnimation = binding.includeHomeInitial.topBarAnimation;
//        slidingLayoutInital = binding.includeHomeInitial.slidingLayoutInital;
//        behaviorInitial = BottomSheetBehavior.from(slidingLayoutInital);
//        inner = binding.includeHomeInitial.ggg;
//        whereToLayout = binding.includeHomeInitial.whereToLayout;
//        llWhereSourceForBottom = binding.includeHomeInitial.llWhereSourceForBottoms;
//        llWhereDestinationForBottom = binding.includeHomeInitial.llWhereDestinationForBottoms;
//        imgCollepseSheet = binding.includeHomeInitial.imgCollepseSheet;
//        llConfirmScreen = binding.includeFindDriver.llConfirmScreen;
//        rr_whereTOBackground = binding.includeHomeInitial.rrWhereTOBackground;
//        topBehaviour = TopSheetBehavior.from(topBarAnimation);
//
//        shimmer_view_home = binding.includeHomeInitial.shimmerViewHome;
//        shimmer_view_home.setShimmer(new Shimmer.AlphaHighlightBuilder().setDuration(2000L).build());
//
//        //****** Find a driver ********//
//        relativeFindDriver = binding.includeFindDriver.relativeFindDriver;
//        vvCouponCodeConfirm = binding.getRoot().findViewById(R.id.vvCouponCodeConfirm);
//        imgDestinationBack = binding.includeFindDriver.imgDestinationBack;
//        imgDestinationRight = binding.includeFindDriver.imgDestinationRight;
//        slidingLayoutConfirm = binding.includeFindDriver.slidingLayoutConfirm;
//        slidingLayoutBottomConfirm = binding.includeFindDriver.slidingLayoutBottomConfirm;
//        llNoRegionFound = binding.includeFindDriver.llNoRegionFound;
//        tvNoRegionTitle = binding.includeFindDriver.tvNoRegionTitle;
//        relBottomConfirm = binding.includeFindDriver.relBottomConfirm;
//        buttonConfirmRequest = binding.includeFindDriver.buttonConfirmRequest;
//        buttonConfirmSchedule = binding.includeFindDriver.buttonConfirmSchedule;
//        btnConfirmRequestDisabled = binding.includeFindDriver.btnConfirmRequestDisabled;
//        textViewDestSearchNew = binding.includeFindDriver.textViewDestSearchNew;
//        recyclerViewVehicle = binding.includeFindDriver.recyclerViewVehicle;
//        recyclerViewVehicleSecond = binding.includeFindDriver.recyclerViewVehicleSecond;
//        imgDimmer = binding.includeFindDriver.imgDimmer;
//        tvCouponCode = binding.getRoot().findViewById(R.id.tvCouponCode);
//        //cashback view
//        llCashBack = binding.includeHomeInitial.llCashBack;
//        swipe_layout = binding.includeHomeInitial.swipeLayout;
//        txt_cashbackTitle = binding.includeHomeInitial.txtCashbackTitle;
//        txt_description = binding.includeHomeInitial.txtDescription;
//        txt_ride_left = binding.includeHomeInitial.txtRideLeft;
//
//        LinearLayoutManager mLayoutManager = new LinearLayoutManager(getApplicationContext());
//        LinearLayoutManager mLayoutManagerSec = new LinearLayoutManager(getApplicationContext());
//        recyclerViewVehicle.setLayoutManager(mLayoutManager);
//        recyclerViewVehicleSecond.setLayoutManager(mLayoutManagerSec);
//        behaviorConfirm = BottomSheetBehavior.from(slidingLayoutConfirm);
//        behaviorConfirmButton = BottomSheetBehavior.from(slidingLayoutBottomConfirm);
//        tvBeePayment = binding.includeFindDriver.tvBeePayment;
//        textViewOffersConfirm = binding.includeFindDriver.textViewOffersConfirm;
//        llPaymentDialog = binding.includeFindDriver.llPaymentDialog;
//        llPromoCode = binding.includeFindDriver.llPromoCode;
//        selectedDateTxtv = binding.includeFindDriver.selectedDate;
//        shimmerLayout = binding.getRoot().findViewById(R.id.shimmer_view_container);
//        shimmer_view_container_two = binding.getRoot().findViewById(R.id.shimmer_view_container_two);
//        shimmer_view_container_car_list = binding.includeFindDriver.shimmerViewContainerCarList;
//        rr_paymentView = binding.includeFindDriver.rrPaymentView;
//        try {
//            shimmerLayout.setShimmer(new Shimmer.AlphaHighlightBuilder().setDuration(2000L).build());
//            shimmer_view_container_car_list.setShimmer(new Shimmer.AlphaHighlightBuilder().setDuration(2000L).build());
//            shimmer_view_container_two.setShimmer(new Shimmer.AlphaHighlightBuilder().setDuration(2000L).build());
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        // behaviorConfirm.setPeekHeight(400 * 3);
//        behaviorConfirm.setMaxHeight(600 * 3);
//        behaviorConfirmButton.setMaxHeight(300 * 3);
//
//        //****** Place Picker ********//
//
//        llPlacePickerMain = binding.includePlacePicker.llPlacePickerMain;
//        no_regionDriver_info_layout = binding.includeFindDriver.noRegionDriverInfoLayout;
//        info_layout = binding.getRoot().findViewById(R.id.info_layout);
//        tvNodriver_Title = binding.includeFindDriver.tvNodriverTitle;
//        btnChangeRegion = binding.includeFindDriver.btnChangeRegion;
//        shimmer_view_dialog = binding.getRoot().findViewById(R.id.shimmer_view_dialog);
//        shimmer_view_dialogFindDriverConfirm = binding.getRoot().findViewById(R.id.shimmer_view_dialogFindDriverConfirm);
//        tvPlaceNameOnSetOnMap = binding.includePlacePicker.tvPlaceNameOnSetOnMap;
//        tvPlaceAddressOnSetOnMapText = binding.includePlacePicker.tvPlaceAddressOnSetOnMapText;
//        btnConfirmDestinationOnSetOnMap = binding.includePlacePicker.btnConfirmDestinationOnSetOnMap;
//        btnConfirmNoRegionOnSetOnMap = binding.includePlacePicker.btnConfirmNoRegionOnSetOnMap;
//        llDataFounOnSetOnMap = binding.includePlacePicker.llDataFounOnSetOnMap;
//        llNoLocationOnSetOnMap = binding.includePlacePicker.llNoLocationOnSetOnMap;
//        btnMyLocationOnSetOnMap = binding.includePlacePicker.btnMyLocationOnSetOnMap;
//        rr_blur_toolbar = binding.rrBlurToolbar;
//
//
//        btnBackOnSetOnMap = binding.includePlacePicker.btnBackSetOnMap;
//        tvNoPlaceFoundTitle = binding.includePlacePicker.tvNoPlaceFoundTitle;
//        tvNoPlaceFoundSubTitle = binding.includePlacePicker.tvNoPlaceFoundSubTitle;
//        markerSadowImageView = binding.includePlacePicker.markerSadowImageView;
//        markerImage = binding.includePlacePicker.markerImage;
//
//        fetcurrentLocation();
//
//        if (paymentPrereference.equals("1")) {
//            textViewPaymentModeValueConfirm.setText(getString(R.string.cash_payment));
//        } else {
//            textViewPaymentModeValueConfirm.setText(getString(R.string.wallet_payment));
//        }
//
//        if (Preferences.getInt(mContext, Preferences.KEY_IS_HOURLY_RIDE) == 1) {
//            ll_hourly_ride.setVisibility(View.VISIBLE);
//        } else {
//            ll_hourly_ride.setVisibility(View.VISIBLE);
//        }
//
//        profile_headerView.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                drawerLayout.closeDrawers();
////                Intent in = new Intent(HomeActivity.this, AccountActivity.class);
////                startActivity(in);
//            }
//        });
//
//        rr_becomeDriverView.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://inride-driver.onelink.me/0wDs/1qgxifc9"));
//                startActivity(browserIntent);
//            }
//        });
//
//        ll_hourly_back.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//
//                if (isPromoVisible) {
//                    swipe_layout_driver.setVisibility(View.VISIBLE);
//                    llCashBackDriver.setVisibility(View.VISIBLE);
//                } else {
//                    Log.w("checkPromoAppliedStrip", "checkPromoAppliedStrip4");
//                    checkPromoAppliedStrip();
//                }
//
//                //callApiGetRegionFare();
//
//                ll_hourly_back.setVisibility(View.GONE);
//                ll_hourly_ride.setVisibility(View.VISIBLE);
//                ll_finddriver_scheduleride.setVisibility(View.VISIBLE);
//
//                if (regions != null) {
//                    for (int i = 0; i < regions.size(); i++) {
//                        regions.get(i).setHourly(false);
//                    }
//                }
//
//                if (Oldregions != null) {
//                    for (int i = 0; i < Oldregions.size(); i++) {
//                        Oldregions.get(i).setHourly(false);
//                    }
//                }
//
//                if (Secondregions != null) {
//                    for (int i = 0; i < Secondregions.size(); i++) {
//                        Secondregions.get(i).setHourly(false);
//                    }
//                }
//
//                vehiclesSecondRegionAdapter.notifyDataSetChanged();
//                vehiclesRegionAdapter.notifyDataSetChanged();
//
//            }
//        });
//
//        ll_hourly_ride.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if (swipe_layout.getVisibility() == View.VISIBLE) {
//                    swipe_layout_driver.setVisibility(View.GONE);
//                    llCashBackDriver.setVisibility(View.GONE);
//                }
//                relPromoCodeView.setVisibility(View.GONE);
//
//                if (vehiclesRegionAdapter != null) {
//                    ll_hourly_back.setVisibility(View.VISIBLE);
//                    ll_hourly_ride.setVisibility(View.GONE);
//                    ll_finddriver_scheduleride.setVisibility(View.GONE);
//                    if (regions != null) {
//                        for (int i = 0; i < regions.size(); i++) {
//                            regions.get(i).setHourly(true);
//                        }
//                    }
//
//                    if (Oldregions != null) {
//                        for (int i = 0; i < Oldregions.size(); i++) {
//                            Oldregions.get(i).setHourly(true);
//                        }
//                    }
//
//                    if (Secondregions != null) {
//                        for (int i = 0; i < Secondregions.size(); i++) {
//                            Secondregions.get(i).setHourly(true);
//                        }
//                    }
//
//                    vehiclesSecondRegionAdapter.notifyDataSetChanged();
//                    vehiclesRegionAdapter.notifyDataSetChanged();
//                }
//
//            }
//        });
//
//        btnApplyPromoCodeTop.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if (!Preferences.get(mContext, Preferences.KEY_PROMO_SETTING).equals("")) {
//                    Gson gsonpromo = new GsonBuilder().create();
//                    PromoSetting promoSetting = gsonpromo.fromJson(Preferences.get(mContext, Preferences.KEY_PROMO_SETTING), new TypeToken<PromoSetting>() {
//                    }.getType());
//                    appliedPromo = promoSetting.getPromo_id();
//                    showFireAnimation();
//                    callApiGetRegionFare();
//                    Log.e("dsffs", appliedPromo + "");
//                    new Handler().postDelayed(new Runnable() {
//                        @Override
//                        public void run() {
//                            relPromoCodeView.setVisibility(View.GONE);
//                            tvEnterCode.setText(mContext.getString(R.string.coupon_applied_new));
//                            setupGoogleMap(200);
//                            setupCurrentLocationButton();
//                        }
//                    }, 500);
//                }
//            }
//        });
//
//        llCashBack.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent i = new Intent(mContext, PromotionActivity.class);
//                startActivity(i);
//            }
//        });
//
//        llCashBackDriver.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent i = new Intent(mContext, PromotionActivity.class);
//                startActivity(i);
//            }
//        });
//
//        llPromoCode.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                showPromoCode();
//            }
//        });
//
//        btnMyLocationOnSetOnMap.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
//                    currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
//                    currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
//                }
//                LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
//                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f), 800, null);
//            }
//        });
//
//        no_regionDriver_info_layout.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//
//            }
//        });
//
//        llPaymentDialog.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Intent i = new Intent(mContext, WalletBalanceActivity.class);
//                i.putExtra("isFromWhereTo", true);
//                //startActivity(i);
//                startActivityForResult(i, 1011);
//            }
//        });
//
//        placeAutocomplete = (AutocompleteSupportFragment) getSupportFragmentManager().findFragmentById(R.id.place_autocomplete);
//        placeAutocomplete.setPlaceFields(
//                Arrays.asList(
//                        Place.Field.ID,
//                        Place.Field.NAME,
//                        Place.Field.LAT_LNG,
//                        Place.Field.ADDRESS,
//                        Place.Field.ADDRESS_COMPONENTS
//                )
//        );
//
//
//        placeAutocomplete.setOnPlaceSelectedListener(new PlaceSelectionListener() {
//            @Override
//            public void onError(@NonNull Status status) {
//
//            }
//
//            @Override
//            public void onPlaceSelected(@NonNull Place place) {
//                double latitude = place.getLatLng().latitude;
//                double longitude = place.getLatLng().longitude;
//                mMap.clear();
//                mMap.setOnMapLoadedCallback(new GoogleMap.OnMapLoadedCallback() {
//                    @Override
//                    public void onMapLoaded() {
//
//                        callGetCityApiOnSetOnMap(latitude, longitude);
//                        if (isPickUp)
//                            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(latitude, longitude), 17));
//                        else
//                            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(latitude, longitude), 15));
//                    }
//                });
//            }
//        });
//
//        btnConfirmDestinationOnSetOnMap.setOnClickListener(new View.OnClickListener() {
//            @RequiresPermission(allOf = {ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION})
//            @Override
//            public void onClick(View view) {
//                tvPlaceNameOnSetOnMap.setText("");
//                tvPlaceAddressOnSetOnMapText.setText("");
//
//                if (manageState == ApiResponseFlags.OPEN_PLACE_SOURCE) {
//                    llPlacePickerMain.setVisibility(View.GONE);
//                    whereToLayout.setVisibility(View.VISIBLE);
//                    Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, selectedLatSetOnMap + "");
//                    Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, selectedLongSetOnMap + "");
//                    Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, selectedPlaceSetOnMap + "");
//
//                    if (!isFromMarkerClick) {
//                        Preferences.save(context, Preferences.SELECTED_PLACE, "PLACE_CLICK");
//                        Preferences.saveInt(context, Preferences.SELECTED_PLACE_LENGTH, selectedPlaceSetOnMap.length());
//                        editTextSearchInitial.setText(selectedPlaceSetOnMap);
//
//                        editTextSearchDestInitial.requestFocus();
//                    }
//                } else if (manageState == ApiResponseFlags.OPEN_PLACE_DEST) {
//                    llPlacePickerMain.setVisibility(View.GONE);
//                    whereToLayout.setVisibility(View.VISIBLE);
//                    Preferences.save(mContext, Preferences.KEY_DESTINATION_LAT, selectedLatSetOnMap + "");
//                    Preferences.save(mContext, Preferences.KEY_DESTINATION_LONG, selectedLongSetOnMap + "");
//                    Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, selectedPlaceSetOnMap + "");
//
//                    openFindADriverScreen("OPEN_PLACE_DEST");
//                } else if (manageState == ApiResponseFlags.OPEN_PLACE_SOURCE_MAPMARKER) {
//
//                    llPlacePickerMain.setVisibility(View.GONE);
//                    relativeFindDriver.setVisibility(View.VISIBLE);
//                    menuImgView.setVisibility(View.GONE);
//                    txt_main_heading.setVisibility(View.GONE);
//                    whereToLayout.setVisibility(View.GONE);
//                    clearCustomerMarkers();
//                    if (pathToDropLocationPolyline != null) {
//                        pathToDropLocationPolyline.remove();
//                    }
//
//                    Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, selectedLatSetOnMap + "");
//                    Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, selectedLongSetOnMap + "");
//                    Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, selectedPlaceSetOnMap + "");
//
//                    if (!isFromMarkerClick) {
//                        editTextSearchInitial.setText(selectedPlaceSetOnMap);
//                    }
//                    openFindADriverScreen("OPEN_PLACE_SOURCE_MAPMARKER");
//                } else if (manageState == ApiResponseFlags.OPEN_PLACE_DEST_MAPMARKER) {
//                    llPlacePickerMain.setVisibility(View.GONE);
//                    relativeFindDriver.setVisibility(View.VISIBLE);
//                    relativeFindDriver.setEnabled(true);
//                    menuImgView.setVisibility(View.GONE);
//                    txt_main_heading.setVisibility(View.GONE);
//                    whereToLayout.setVisibility(View.GONE);
//                    clearCustomerMarkers();
//                    if (pathToDropLocationPolyline != null) {
//                        pathToDropLocationPolyline.remove();
//                    }
//                    Preferences.save(mContext, Preferences.KEY_DESTINATION_LAT, selectedLatSetOnMap + "");
//                    Preferences.save(mContext, Preferences.KEY_DESTINATION_LONG, selectedLongSetOnMap + "");
//                    Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, selectedPlaceSetOnMap + "");
//                    if (ActivityCompat.checkSelfPermission(mContext, ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(mContext, ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
//                        // TODO: Consider calling
//                        //    ActivityCompat#requestPermissions
//                        // here to request the missing permissions, and then overriding
//                        //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
//                        //                                          int[] grantResults)
//                        // to handle the case where the user grants the permission. See the documentation
//                        // for ActivityCompat#requestPermissions for more details.
//                        return;
//                    }
//                    openFindADriverScreen("OPEN_PLACE_DEST_MAPMARKER");
//                }
//            }
//        });
//
//        btnBackOnSetOnMap.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                drawerLayout.setFitsSystemWindows(true);
//
//                imgCurrentLocation.setVisibility(View.VISIBLE);
//                google_logo.setVisibility(View.VISIBLE);
//                rr_blur_toolbar.setVisibility(View.VISIBLE);
//                if (manageState == ApiResponseFlags.OPEN_PLACE_SOURCE) {
//                    llPlacePickerMain.setVisibility(View.GONE);
//                    whereToLayout.setVisibility(View.VISIBLE);
//                    menuImgView.setVisibility(View.VISIBLE);
//                    txt_main_heading.setVisibility(View.VISIBLE);
//
//
//                    if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
//                        currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
//                        currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
//                    }
//                    LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
//                    int padding = (int) (screenHeight / 100.0f) * 42;
//                    mMap.setPadding(0, 0, 150, padding);
//                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f), 800, null);
//
//                } else if (manageState == ApiResponseFlags.OPEN_PLACE_DEST) {
//                    llPlacePickerMain.setVisibility(View.GONE);
//                    whereToLayout.setVisibility(View.VISIBLE);
//                    menuImgView.setVisibility(View.VISIBLE);
//                    txt_main_heading.setVisibility(View.VISIBLE);
//
//                    if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
//                        currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
//                        currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
//                    }
//                    LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
//                    int padding = (int) (screenHeight / 100.0f) * 42;
//                    ;
//                    mMap.setPadding(0, 0, 150, padding);
//                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f), 800, null);
//
//                } else if (manageState == ApiResponseFlags.OPEN_PLACE_SOURCE_MAPMARKER) {
//                    llPlacePickerMain.setVisibility(View.GONE);
//                    relativeFindDriver.setVisibility(View.VISIBLE);
//                    relativeFindDriver.setEnabled(true);
//                    menuImgView.setVisibility(View.GONE);
//                    txt_main_heading.setVisibility(View.GONE);
//                    whereToLayout.setVisibility(View.GONE);
//                    if (markersCustomers != null && markersCustomers.size() > 0) {
//                        markersCustomers.get(0).setVisible(true);
//                        markersCustomers.get(1).setVisible(true);
//                    }
//                    if (pathToDropLocationPolyline != null) {
//                        pathToDropLocationPolyline.setVisible(true);
//                    }
//
//                    new Handler().postDelayed(new Runnable() {
//                        @Override
//                        public void run() {
//
//                            Double sourceLat = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_SOURCE_LAT));
//                            Double sourceLong = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_SOURCE_LONG));
//                            LatLng sourceLocation = new LatLng(sourceLat, sourceLong);
//
//                            Double destinationLat = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_DESTINATION_LAT));
//                            Double destinationLong = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_DESTINATION_LONG));
//                            LatLng destinationLocation = new LatLng(destinationLat, destinationLong);
//
//                            LatLngBounds.Builder builder = new LatLngBounds.Builder();
//                            builder.include(sourceLocation).include(destinationLocation);
//
//                            int bottom = (int) (screenHeight / 100.0f) * 45;
//                            ;
//                            int top = (int) (screenHeight / 100.0f) * 10;
//                            ;
//                            int padding = (int) (screenHeight / 100.0f) * 12;
//                            ;
//                            mMap.setPadding(150, top, 150, bottom);
//                            Log.e("MapPadding", "1");
//
//
//                            Log.e("Google-Animater", "11");
//                            mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), padding), 1000, null);
//                        }
//                    }, 1000);
//                } else if (manageState == ApiResponseFlags.OPEN_PLACE_DEST_MAPMARKER) {
//                    llPlacePickerMain.setVisibility(View.GONE);
//                    relativeFindDriver.setVisibility(View.VISIBLE);
//                    relativeFindDriver.setEnabled(true);
//                    menuImgView.setVisibility(View.GONE);
//                    txt_main_heading.setVisibility(View.GONE);
//                    whereToLayout.setVisibility(View.GONE);
//                    if (markersCustomers != null && markersCustomers.size() > 0) {
//                        markersCustomers.get(0).setVisible(true);
//                        markersCustomers.get(1).setVisible(true);
//                    }
//                    if (pathToDropLocationPolyline != null) {
//                        pathToDropLocationPolyline.setVisible(true);
//                    }
//
//                    new Handler().postDelayed(new Runnable() {
//                        @Override
//                        public void run() {
//
//                            Double sourceLat = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_SOURCE_LAT));
//                            Double sourceLong = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_SOURCE_LONG));
//                            LatLng sourceLocation = new LatLng(sourceLat, sourceLong);
//
//                            Double destinationLat = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_DESTINATION_LAT));
//                            Double destinationLong = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_DESTINATION_LONG));
//                            LatLng destinationLocation = new LatLng(destinationLat, destinationLong);
//
//                            LatLngBounds.Builder builder = new LatLngBounds.Builder();
//                            builder.include(sourceLocation).include(destinationLocation);
//
//                            int bottom = (int) (screenHeight / 100.0f) * 45;
//                            ;
//                            int top = (int) (screenHeight / 100.0f) * 10;
//                            ;
//                            int padding = (int) (screenHeight / 100.0f) * 12;
//                            ;
//                            mMap.setPadding(150, top, 150, bottom);
//                            Log.e("MapPadding", "2");
//
//                            Log.e("Google-Animater", "11");
//                            mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), padding), 1000, null);
//                        }
//                    }, 1000);
//                }
//            }
//        });
//
//        imgDestinationBack.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                isFromDriver = false;
//                clearCustomerMarkers();
//                rideTime = "";
//                rideDistance = "";
//                if (mDriverList != null && mDriverList.size() > 0) {
//                    mDriverList.clear();
//                }
//                Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, currentLatitude + "");
//                Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, currentLongitude + "");
//                // callCurrentLocation();
//                // callCurrentLocationFromSelfServer();
//                filterReverseGeoCodeData(false, false);
//                whereToInitialScreen();
//                regions.clear();
//                Oldregions.clear();
//                Secondregions.clear();
//                if (vehiclesRegionAdapter != null) {
//                    vehiclesSecondRegionAdapter.notifyDataSetChanged();
//                    vehiclesRegionAdapter.notifyDataSetChanged();
//                }
//                shimmerLayout.setVisibility(View.VISIBLE);
//                shimmer_view_container_car_list.setVisibility(View.VISIBLE);
//                shimmer_view_dialogFindDriverConfirm.setVisibility(View.VISIBLE);
//                mMap.clear();
//                setupCurrentLocationButton();
//            }
//        });
//        btnChangeRegion.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                rideTime = "";
//                rideDistance = "";
//                whereToInitialScreen();
//                behaviorInitial.setState(BottomSheetBehavior.STATE_EXPANDED);
//            }
//        });
//
//        imgDestinationRight.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                rideTime = "";
//                rideDistance = "";
//                whereToInitialScreen();
//                openWhereToBotoomSheet();
//
//                new Handler().postDelayed(new Runnable() {
//                    @Override
//                    public void run() {
//                        int start = editTextSearchDestInitial.getSelectionStart();
//                        int end = editTextSearchDestInitial.getSelectionEnd();
//                        if (start != end) {
//                            String selectedText = editTextSearchDestInitial.getText().toString().substring(start, end);
//                            Log.d("SelectedText", selectedText);
//                            llSearchView.setVisibility(View.GONE);
//                        }
//                    }
//                }, 1000);
//
//                fromDriver = true;
//                String destinationName = Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME);
//                editTextSearchDestInitial.setText(destinationName);
//                editTextSearchDestInitial.setSelection(editTextSearchDestInitial.getText().length());
//                editTextSearchDestInitial.selectAll();
//                //linearRecentView.setVisibility(View.VISIBLE);
//
//                regions.clear();
//                Oldregions.clear();
//                Secondregions.clear();
//                if (vehiclesRegionAdapter != null) {
//                    vehiclesSecondRegionAdapter.notifyDataSetChanged();
//                    vehiclesRegionAdapter.notifyDataSetChanged();
//                }
//
//                shimmerLayout.setVisibility(View.VISIBLE);
//                shimmer_view_container_car_list.setVisibility(View.VISIBLE);
//                shimmer_view_dialogFindDriverConfirm.setVisibility(View.VISIBLE);
//
//            }
//        });
//        buttonConfirmRequest.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                // Note that this is not the Android LatLng
//                //setConfirmPickupScreenOpen();
//                if (vehiclesRegionAdapter != null) {
//                    if (vehiclesRegionAdapter.getSelectedRegion() != null) {
//                        Log.e("Yaad", "2");
//                        Integer nearestDriverEta = vehiclesRegionAdapter.getSelectedRegion().getNearestDriverEta();
//                        if (nearestDriverEta != null && nearestDriverEta.intValue() == 0) {
//                            String title = vehiclesRegionAdapter.getSelectedRegion().getRegionName() + " " + getString(R.string.cars_busy);
//                            tvNoRegionTitle.setText(title);
//
//                            llNoRegionFound.setVisibility(View.VISIBLE);
//                            llNoRegionFound.postDelayed(new Runnable() {
//                                public void run() {
//                                    llNoRegionFound.setVisibility(View.GONE);
//                                }
//                            }, 3000);
//
//                        } else {
//                            if (vehiclesRegionAdapter.getSelectedRegion().getPromo_applied() != 0) {
//                                float walletBala = Preferences.getDouble(mContext, Preferences.WALLET_BALANCE);
//                                double farePrice = vehiclesRegionAdapter.getSelectedRegion().getAfter_promo_fare();
//
//                                if (Preferences.get(mContext, Preferences.KEY_PAYMENT_PREFERENCE).equalsIgnoreCase("2")) {
//                                    if (walletBala >= farePrice) {
//
//                                        Log.e("Yaad", "Hourly==" + vehiclesRegionAdapter.getSelectedRegion().isHourly());
//
//                                        if (vehiclesRegionAdapter.getSelectedRegion().isHourly()) {
//                                            callApiStartBidHourly(vehiclesRegionAdapter.getSelectedRegion(), buttonConfirmRequest);
//                                        } else {
//                                            callApiStartBid(vehiclesRegionAdapter.getSelectedRegion(),
//                                                    vehiclesRegionAdapter.getSelectedRegion().getAfter_promo_fare(), buttonConfirmRequest);
//                                        }
//                                    } else {
//                                        Log.e("Yaad", "Hourly22==" + vehiclesRegionAdapter.getSelectedRegion().isHourly());
//
//                                        if (vehiclesRegionAdapter.getSelectedRegion().isHourly()) {
//                                            callApiStartBidHourly(vehiclesRegionAdapter.getSelectedRegion(), buttonConfirmRequest);
//                                        } else {
//                                            double amountToBeAdd = farePrice - walletBala;
//                                            int mAmt = (int) Math.ceil(amountToBeAdd);
//                                            Intent in = new Intent(mContext, AddDifferenceWalletActivity.class);
//                                            in.putExtra("amountAdd", mAmt + "");
//
//                                            in.putExtra("rideDistance", vehiclesRegionAdapter.getSelectedRegion().getRideDistance() + "");
//                                            in.putExtra("sourceLatitude", sourceLatitude + "");
//                                            in.putExtra("sourceLongitude", sourceLongitude + "");
//                                            in.putExtra("destinationLatitude", destinationLatitude + "");
//                                            in.putExtra("destinationLongitude", destinationLongitude + "");
//                                            in.putExtra("regionId", vehiclesRegionAdapter.getSelectedRegion().getRegionId() + "");
//                                            in.putExtra("vehicleTax", vehiclesRegionAdapter.getSelectedRegion().getVehicleTax() + "");
//                                            in.putExtra("customerBaseFare", vehiclesRegionAdapter.getSelectedRegion().getFare() + "");
//                                            in.putExtra("fare", vehiclesRegionAdapter.getSelectedRegion().getAfter_promo_fare() + "");
//                                            in.putExtra("biddingStructure", vehiclesRegionAdapter.getSelectedRegion().getBidding_structure() + "");
//                                            in.putExtra("nearestDriverEta", mAmt + "");
//                                            in.putExtra("maxFare", vehiclesRegionAdapter.getSelectedRegion().getMaxFare() + "");
//                                            in.putExtra("minFare", vehiclesRegionAdapter.getSelectedRegion().getMinFare() + "");
//
//                                            in.putExtra("slot_matched", vehiclesRegionAdapter.getSelectedRegion().getMinFare() + "");
//                                            in.putExtra("slot_hour", vehiclesRegionAdapter.getSelectedRegion().getMinFare() + "");
//
//                                            in.putExtra("mCurrency", mCurrency + "");
//                                            in.putExtra("fareInterval", vehiclesRegionAdapter.getSelectedRegion().getFareInterval() + "");
//                                            in.putExtra("appliedPromo", appliedPromo);
//
//                                            startActivity(in);
//                                        }
//                                    }
//                                } else {
//                                    if (vehiclesRegionAdapter.getSelectedRegion().isHourly()) {
//                                        callApiStartBidHourly(vehiclesRegionAdapter.getSelectedRegion(), buttonConfirmRequest);
//                                    } else {
//                                        callApiStartBid(vehiclesRegionAdapter.getSelectedRegion(),
//                                                vehiclesRegionAdapter.getSelectedRegion().getAfter_promo_fare(), buttonConfirmRequest);
//                                    }
//                                }
//                            } else {
//                                Log.e("Yaad", "Hourly33==" + vehiclesRegionAdapter.getSelectedRegion().isHourly());
//
//
//                                if (vehiclesRegionAdapter.getSelectedRegion().isHourly()) {
//                                    callApiStartBidHourly(vehiclesRegionAdapter.getSelectedRegion(), buttonConfirmRequest);
//                                } else {
//                                    isOfferFareShow = true;
//                                    gofromfindDriver = 1;
//                                    llNoRegionFound.setVisibility(View.GONE);
//                                    Gson gson = new Gson();
//                                    String selectedRegionData = gson.toJson(vehiclesRegionAdapter.getSelectedRegion());
//                                    Intent i = new Intent(mContext, OfferYourFareActivity.class);
//                                    i.putExtra("latitude", sourceLatitude);
//                                    i.putExtra("longitude", sourceLongitude);
//                                    i.putExtra("op_drop_latitude", destinationLatitude);
//                                    i.putExtra("op_drop_longitude", destinationLongitude);
//                                    i.putExtra("currency", mCurrency);
//                                    i.putExtra("selectedRegionData", selectedRegionData);
//                                    startActivityForResult(i, 1001);
//                                }
//                            }
//                        }
//                    } else {
//
//                        //  if (!isOfferFareShow){
//                        isOfferFareShow = true;
//                        gofromfindDriver = 1;
//                        llNoRegionFound.setVisibility(View.GONE);
//                        Gson gson = new Gson();
//                        String selectedRegionData = gson.toJson(vehiclesRegionAdapter.getSelectedRegion());
//                        Intent i = new Intent(mContext, OfferYourFareActivity.class);
//                        i.putExtra("latitude", sourceLatitude);
//                        i.putExtra("longitude", sourceLongitude);
//                        i.putExtra("op_drop_latitude", destinationLatitude);
//                        i.putExtra("op_drop_longitude", destinationLongitude);
//                        i.putExtra("currency", mCurrency);
//                        i.putExtra("selectedRegionData", selectedRegionData);
//                        startActivityForResult(i, 1001);
//                        // }
//                    }
//                }
//            }
//        });
//        buttonConfirmSchedule.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if (vehiclesRegionAdapter != null) {
//                    callScheduleRideApi(vehiclesRegionAdapter);
//
//                }
//
//            }
//        });
//
//        imgCurrentLocation.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                //amn back
//                if (mMap != null) {
//                    if (relativeFindDriver.getVisibility() == View.VISIBLE) {
//                        int bottom = 30;
//                        if (relPromoCodeView.getVisibility() == View.VISIBLE) {
//                            bottom = (int) (screenHeight / 100.0f) * 48;
//                        } else {
//                            bottom = (int) (screenHeight / 100.0f) * 38;
//                        }
//                        int top = (int) (screenHeight / 100.0f) * 11;
//                        int padding = (int) (screenHeight / 100.0f) * 11;
//                        Log.e("MapPadding", "3");
//                        mMap.setPadding(80, top, 80, bottom);
//
//                        Log.e("Google-Animater", "12");
//                        if (mMap != null) {
//                            if (builder != null) {
//                                mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), padding), 1000, null);
//
//                            }
//                        }
//
//                    } else {
//                        showCurrentLocationAndCenter();
//                    }
//                }
//
//            }
//        });
//
//        behaviorConfirm.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
//            @Override
//            public void onStateChanged(@NonNull View bottomSheet, int newState) {
//                if (newState == BottomSheetBehavior.STATE_EXPANDED) {
//                    behaviorConfirmButton.setHideable(true);
//                    behaviorConfirmButton.setState(BottomSheetBehavior.STATE_HIDDEN);
//                    vehiclesRegionAdapter.notifyDataSetChanged();
//
//                    //fade from here
//                    recyclerViewVehicleSecond.setAlpha(0f);
//                    recyclerViewVehicle.animate().alpha(1f).start();
//
//                } else if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
//
//                    behaviorConfirmButton.setHideable(false);
//                    behaviorConfirmButton.setState(BottomSheetBehavior.STATE_EXPANDED);
//                    if (vehiclesRegionAdapter != null)
//                        vehiclesRegionAdapter.notifyDataSetChanged();
//
////fade from here
//                    recyclerViewVehicleSecond.animate().alpha(1f);
//                    recyclerViewVehicle.animate().alpha(0f).start();
//
//                }
//            }
//
//            @Override
//            public void onSlide(@NonNull View bottomSheet, float slideOffset) {
//                imgDimmer.setAlpha(slideOffset);
//                //  behaviorConfirmButton.setDraggable(true);
//                bottomSheet.requestLayout();
//                bottomSheet.invalidate();
//                if (slideOffset > 0.8) {
//                    isupDonw = true;
//                    recyclerViewVehicleSecond.setAlpha(0f);
//                    // recyclerViewVehicle.animate().alpha(1f).start();
//                    recyclerViewVehicle.animate().alpha(slideOffset).start();
//                    recyclerViewVehicleSecond.setVisibility(View.GONE);
//                    recyclerViewVehicle.setVisibility(View.VISIBLE);
//                    behaviorConfirmButton.setHideable(true);
//                    behaviorConfirmButton.setState(BottomSheetBehavior.STATE_HIDDEN);
//                } else if (slideOffset > 0.7) {
//                    isupDonw = true;
//                    recyclerViewVehicleSecond.setAlpha(0f);
//                    // recyclerViewVehicle.animate().alpha(0.3f).start();
//                    recyclerViewVehicle.animate().alpha(slideOffset).start();
//                    behaviorConfirmButton.setHideable(true);
//                    behaviorConfirmButton.setState(BottomSheetBehavior.STATE_HIDDEN);
//
//                    isupDonw = true;
//                } else if (slideOffset > 0.6) {
//                   /* llWhereTo.setVisibility(View.GONE);
//                    llWhereDestinationForBottom.setVisibility(View.VISIBLE);*/
//                    recyclerViewVehicleSecond.setAlpha(0.0f);
//                    behaviorConfirmButton.setHideable(true);
//                    behaviorConfirmButton.setState(BottomSheetBehavior.STATE_HIDDEN);
//                    //recyclerViewVehicle.animate().alpha(0.5f).start();
//                    recyclerViewVehicle.animate().alpha(slideOffset).start();
//                } else if (slideOffset > 0.5) {
//
//                    if (isupDonw) {
//
//                    } else {
//
//                    }
//
//
//                    recyclerViewVehicleSecond.setAlpha(0.0f);
//                    //  recyclerViewVehicle.animate().alpha(0.6f).start();
//                    recyclerViewVehicle.animate().alpha(slideOffset).start();
//                    behaviorConfirmButton.setHideable(true);
//                    behaviorConfirmButton.setState(BottomSheetBehavior.STATE_HIDDEN);
//                } else if (slideOffset > 0.3) {
//
//                    recyclerViewVehicleSecond.setAlpha(0.6f);
//                    //  recyclerViewVehicle.animate().alpha(0.4f).start();
//                    recyclerViewVehicle.animate().alpha(slideOffset).start();
//                    behaviorConfirmButton.setHideable(true);
//                    behaviorConfirmButton.setState(BottomSheetBehavior.STATE_HIDDEN);
//
//                } else if (slideOffset > 0.2) {
//                    recyclerViewVehicleSecond.setAlpha(0.8f);
//                    // recyclerViewVehicle.animate().alpha(0f).start();
//                    recyclerViewVehicle.animate().alpha(slideOffset).start();
//                    behaviorConfirmButton.setHideable(true);
//                    behaviorConfirmButton.setState(BottomSheetBehavior.STATE_HIDDEN);
//
//                } else if (slideOffset == 0.0) {
//                    recyclerViewVehicleSecond.animate().alpha(1f);
//                    recyclerViewVehicle.animate().alpha(slideOffset).start();
//                    // recyclerViewVehicle.animate().alpha(0f).start();
//                    recyclerViewVehicle.setVisibility(View.GONE);
//                    recyclerViewVehicleSecond.setVisibility(View.VISIBLE);
//                    behaviorConfirmButton.setHideable(false);
//                    behaviorConfirmButton.setState(BottomSheetBehavior.STATE_EXPANDED);
//                    isupDonw = false;
//                }
//
//            }
//        });
//        behaviorConfirmButton.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
//            @Override
//            public void onStateChanged(@NonNull View bottomSheet, int newState) {
//            }
//
//            @Override
//            public void onSlide(@NonNull View bottomSheet, float slideOffset) {
//
//            }
//        });
//
//        recyclerAutoCompleteSearch.setOnTouchListener((view, motionEvent) -> {
//            Utils.hideKeyboard(HomeActivity.this);
//            return false;
//        });
//
//        imgSetOnMapDestination.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                setOnMapDestinationClick();
//            }
//        });
//
//        imgSetOnMapSource.setOnClickListener(view -> setOnMapSourceClick());
//
//        editTextSearchDestInitial.addTextChangedListener(new TextWatcher() {
//            @Override
//            public void onTextChanged(CharSequence s, int start, int before, int count) {
//            }
//
//            @Override
//            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
//            }
//
//            @Override
//            public void afterTextChanged(Editable s) {
//                if (!s.toString().equals("")) {
//                    Preferences.saveBool(mContext, Preferences.KEY_IS_DEST_LOCATION_EDIT, true);
//                    topBehaviour.setState(TopSheetBehavior.STATE_EXPANDED);
//                    if (!s.toString().equals("")) {
//                        imgCloseDestination.setVisibility(View.VISIBLE);
//
//                        if (s.toString().length() > 3) {
//                            Log.e("SearchView", "Visibile");
//                            llSearchView.setVisibility(View.VISIBLE);
//                            linearRecentView.setVisibility(View.GONE);
//                            if (s.toString().length() % 2 == 0) {
//                                // TODO NEEDTOWORK
//                                // callGoogleMapAutoCompleteApi(s.toString(), "destination");
//                                filterSearchAutocompleteApi(s.toString(), "destination");
//                            }
//                        }
//                    } else {
//                        imgCloseDestination.setVisibility(View.GONE);
//                        llSearchView.setVisibility(View.GONE);
//                        //   linearRecentView.setVisibility(View.VISIBLE);
//                        //  setvisibilityRecentList();
//                    }
//                } else {
//                    imgCloseDestination.setVisibility(View.GONE);
//                    imgCloseDestination.setVisibility(View.GONE);
//                    llSearchView.setVisibility(View.GONE);
//                    //  linearRecentView.setVisibility(View.VISIBLE);
//                    // setvisibilityRecentList();
//                }
//            }
//        });
//
//        editTextSearchInitial.addTextChangedListener(new TextWatcher() {
//            @Override
//            public void onTextChanged(CharSequence s, int start, int before, int count) {
//            }
//
//            @Override
//            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
//            }
//
//            @Override
//            public void afterTextChanged(Editable s) {
//                if (!s.toString().equals("")) {
//                    //topBehaviour.setState(TopSheetBehavior.STATE_EXPANDED);
//
//                    if (!s.toString().equals("") && !s.toString().equals(getString(R.string.current_location))) {
//
//                        Log.e("SELECTED_PLACE_editTextSearchInitial", editTextSearchInitial.getText().length() + "");
//                        Log.e("SELECTED_PLACE", Preferences.get(context, Preferences.SELECTED_PLACE) + "");
//                        Log.e("SELECTED_PLACE_LEN", Preferences.getInt(context, Preferences.SELECTED_PLACE_LENGTH) + "");
//                        if (!Preferences.get(context, Preferences.SELECTED_PLACE).equals("") ||
//                                Preferences.get(context, Preferences.SELECTED_PLACE).equals("PLACE_CLICK")) {
//
//                            if (editTextSearchInitial.getText().length() != Preferences.getInt(mContext, Preferences.SELECTED_PLACE_LENGTH)) {
//                                Preferences.save(context, Preferences.SELECTED_PLACE, "SEARCHING");
//                                Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, currentLatitude + "");
//                                Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, currentLongitude + "");
//                            }
//                        } else {
//                            Preferences.save(context, Preferences.SELECTED_PLACE, "SEARCHING");
//                            Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, currentLatitude + "");
//                            Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, currentLongitude + "");
//                        }
//
//
//                        if (s.toString().length() > 3) {
//                            Log.e("SearchView", "Visibile2");
//                            if (editTextSearchInitial.getText().length() != Preferences.getInt(mContext, Preferences.SELECTED_PLACE_LENGTH)) {
//                                llSearchView.setVisibility(View.VISIBLE);
//                                linearRecentView.setVisibility(View.GONE);
//
//                                if (s.toString().length() % 2 == 0) {
//                                    // callGoogleMapAutoCompleteApi(s.toString(), "source");
//                                    filterSearchAutocompleteApi(s.toString(), "source");
//                                }
//                            }
//                        }
//
//                        Preferences.saveBool(mContext, Preferences.KEY_IS_SOURCE_LOCATION_EDIT, true);
//                        imgCloseSource.setVisibility(View.VISIBLE);
//                    } else {
//                        imgCloseSource.setVisibility(View.GONE);
//                    }
//                } else {
//                    imgCloseSource.setVisibility(View.GONE);
//                    llSearchView.setVisibility(View.GONE);
//                }
//            }
//        });
//
//
//        editTextSearchDestInitial.setOnFocusChangeListener(new View.OnFocusChangeListener() {
//            @Override
//            public void onFocusChange(View view, boolean b) {
//
//                if (b) {
//                    if (isScheduleON) {
//                        textScheduleTimeDate.setText(scheduleDateTime);
//                    } else {
//                        textScheduleTimeDate.setText(getString(R.string.assigning_state_edit_text_hint));
//
//                    }
//
//                }
//
//                if (!isBackButtonPress) {
//                    isPickUp = false;
//                    textViewTitleWhere.setText(mContext.getString(R.string.assigning_state_edit_text_hint));
//
//                    //relDestinationWhereTo.setBackground(getDrawable(R.drawable.bg_grey_corner));
//                    relSourceWhereTo.setBackground(getDrawable(R.drawable.bg_grey_corner));
//                    relDestinationWhereTo.setBackground(getDrawable(R.drawable.bg_menu_item_color_black));
//
//                    Log.e("setLocation", "D-1" + Preferences.get(mContext, Preferences.SELECTED_PLACE));
//
//                    EventBus.getDefault().post(new MessageEvent("DESTINATION"));
//
//                    imgSetOnMapDestination.setVisibility(View.VISIBLE);
//                    imgSetOnMapSource.setVisibility(View.GONE);
//                    imageViewSearchGPSIcon.setImageResource(R.drawable.ic_source_front);
//                    imageViewSearchInital.setImageResource(R.drawable.ic_search_black);
//
//                    Log.e("setLocation", "D-2-" + editTextSearchInitial.getText().toString());
//                    if (editTextSearchInitial.getText().toString().equals("")) {
//                        editTextSearchInitial.setText(getString(R.string.current_location));
//                    } else {
//                        if (editTextSearchInitial.getText().toString().equals(Preferences.get(mContext, Preferences.KEY_CURRENT_LOCATION))) {
//                            editTextSearchInitial.setText(getString(R.string.current_location));
//                        } else if (editTextSearchInitial.getText().toString().equals(getString(R.string.current_location))) {
//                            editTextSearchInitial.setText(getString(R.string.current_location));
//                        } else {
//                            new Handler().postDelayed(new Runnable() {
//                                @Override
//                                public void run() {
//                                    if (Preferences.get(mContext, Preferences.SELECTED_PLACE).equals("SEARCHING")) {
//                                        editTextSearchInitial.setText(getString(R.string.current_location));
//                                    }
//                                }
//                            }, 500);
//                        }
//                    }
//                }
//            }
//        });
//
////AmanFocus
//        editTextSearchInitial.setOnFocusChangeListener(new View.OnFocusChangeListener() {
//            @Override
//            public void onFocusChange(View view, boolean b) {
//                if (b) {
//
//                    if (isScheduleON) {
//                        textScheduleTimeDate.setText(scheduleDateTime);
//                    } else {
//                        textScheduleTimeDate.setText(getString(R.string.set_pickup_location));
//
//                    }
//
//
//                }
//                EventBus.getDefault().post(new MessageEvent("PICKUPPPP"));
//                isPickUp = true;
//                textViewTitleWhere.setText(mContext.getString(R.string.set_pickup_location));
//                //relSourceWhereTo.setBackground(getDrawable(R.drawable.bg_grey_corner));
//                relDestinationWhereTo.setBackground(getDrawable(R.drawable.bg_grey_corner));
//                relSourceWhereTo.setBackground(getDrawable(R.drawable.bg_menu_item_color_black));
//
//                imgSetOnMapDestination.setVisibility(View.GONE);
//                imgSetOnMapSource.setVisibility(View.VISIBLE);
//                imageViewSearchGPSIcon.setImageResource(R.drawable.ic_search_black);
//                imageViewSearchInital.setImageResource(R.drawable.ic_destination_front);
//
//                // Hide bottom search list when focus change
//                new Handler().postDelayed(new Runnable() {
//                    @Override
//                    public void run() {
//                        editTextSearchDestInitial.setText("");
//                        //editTextSearchDestInitial.clearFocus();
//                        llSearchView.setVisibility(View.GONE);
//                    }
//                }, 500);
//
//                //llSearchView.setVisibility(View.GONE);
//                if (editTextSearchInitial.getText().toString().equals("")) {
//                    editTextSearchInitial.setText("");
//                } else {
//                    if (editTextSearchInitial.getText().toString().equals(getString(R.string.current_location))) {
//                        editTextSearchInitial.setText("");
//                    }
//                }
//
//
//            }
//        });
//
//        imgCloseSource.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                editTextSearchInitial.setText("");
//            }
//        });
//
//        imgCloseDestination.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                editTextSearchDestInitial.setText("");
//            }
//        });
//
//        llWhereTo.setOnClickListener(v -> {
//
//            manageState = ApiResponseFlags.OPEN_WHERE_TO;
//            // openWhereToBotoomSheet();
//            behaviorInitial.setState(BottomSheetBehavior.STATE_EXPANDED);
//
//        });
//
//        imgCollepseSheet.setOnClickListener(new View.OnClickListener() {
//            @SuppressLint("WrongConstant")
//            @Override
//            public void onClick(View view) {
//                try {
//                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
//                    imm.hideSoftInputFromWindow(imgCollepseSheet.getWindowToken(), InputMethodManager.RESULT_UNCHANGED_SHOWN);
//
//                } catch (Exception e) {
//
//                }
//
//                if (fromDriver) {
//                    openFindADriverScreen("fromDriver");
//                } else {
//                    Preferences.save(context, Preferences.SELECTED_PLACE, "SEARCHING");
//                    Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, currentLatitude + "");
//                    Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, currentLongitude + "");
//
//                    behaviorInitial.setState(BottomSheetBehavior.STATE_COLLAPSED);
//                }
//                fromDriver = false;
//
//
//            }
//        });
//
//        behaviorInitial.setDraggable(true);
//        slidingLayoutInital.setOnDragListener(new View.OnDragListener() {
//            @Override
//            public boolean onDrag(View view, DragEvent dragEvent) {
//                Log.e("Aman--", "dragEvent+ " + dragEvent);
//                return false;
//            }
//        });
//
//        topBehaviour.setTopSheetCallback(new TopSheetBehavior.TopSheetCallback() {
//            @Override
//            public void onStateChanged(@NonNull View bottomSheet, int newState) {
//                Log.d("TopBehavioue", newState + "");
//            }
//
//            @Override
//            public void onSlide(@NonNull View bottomSheet, float slideOffset) {
//
//            }
//        });
//
//        if (getIntent().getBooleanExtra("isFromRatingScreen", false)) {
//            try {
//                new Handler().postDelayed(new Runnable() {
//                    @Override
//                    public void run() {
//                        behaviorInitial.setState(BottomSheetBehavior.STATE_COLLAPSED);
//                        topBehaviour.setState(TopSheetBehavior.STATE_COLLAPSED);
//                    }
//                }, 100);
//            } catch (Exception e12) {
//                e12.printStackTrace();
//            }
//        }
//
//        behaviorInitial.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
//            @Override
//            public void onStateChanged(@NonNull View bottomSheet, int newState) {
//
//
//                if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
//                    Log.e("BottomSheetBehavior", "STATE_COLLAPSED");
//
//                    fromDriver = false;
//                    TransitionManager.beginDelayedTransition(llWhereTo, new AutoTransition());
//                    llWhereTo.animate().alpha(1.0f).start();
//                    llWhereDestinationForBottom.animate().alpha(0.0f).start();
//                    llWhereSourceForBottom.animate().alpha(0.0f).start();
//                    imgCollepseSheet.animate().alpha(0.0f).start();
//                    textScheduleTimeDate.animate().alpha(0.0f).start();
//                    Utils.hideKeyboard(HomeActivity.this);
//                    llWhereTo.setVisibility(View.VISIBLE);
//                    vvLineinitial12.setVisibility(View.VISIBLE);
//                    //  imgCurrentLocation.setVisibility(View.VISIBLE);
//                    llWhereSourceForBottom.setVisibility(View.GONE);
//                    llWhereDestinationForBottom.setVisibility(View.GONE);
//                    editTextSearchDestInitial.clearFocus();
//                    editTextSearchDestInitial.setText("");
//                    if (isScheduleON) {
//                        textScheduleTimeDate.setText(scheduleDateTime);
//                    } else {
//                        textScheduleTimeDate.setText(getString(R.string.assigning_state_edit_text_hint));
//
//                    }
//                    TransitionManager.beginDelayedTransition(llWhereDestinationForBottom, new AutoTransition());
//                    TransitionManager.beginDelayedTransition(llWhereSourceForBottom, new AutoTransition());
//                } else if (newState == BottomSheetBehavior.STATE_EXPANDED) {
//                    Log.e("BottomSheetBehavior", "STATE_EXPANDED");
//
//                    TransitionManager.beginDelayedTransition(llWhereTo, new AutoTransition());
//                    TransitionManager.beginDelayedTransition(llWhereDestinationForBottom, new AutoTransition());
//                    TransitionManager.beginDelayedTransition(llWhereSourceForBottom, new AutoTransition());
//
//                    llWhereTo.animate().alpha(0.0f).start();
//                    llWhereDestinationForBottom.animate().alpha(1.0f).start();
//                    llWhereSourceForBottom.animate().alpha(1.0f).start();
//                    imgCollepseSheet.animate().alpha(1.0f).start();
//                    textScheduleTimeDate.animate().alpha(1.0f).start();
//
//                    llWhereTo.setVisibility(View.GONE);
//                    vvLineinitial12.setVisibility(View.GONE);
//                    llWhereSourceForBottom.setVisibility(View.VISIBLE);
//                    llWhereDestinationForBottom.setVisibility(View.VISIBLE);
//                    editTextSearchDestInitial.requestFocus();
//                    Utils.showKeyboard(HomeActivity.this, editTextSearchDestInitial);
//                }
//            }
//
//            @SuppressLint("WrongConstant")
//            @Override
//            public void onSlide(@NonNull View bottomSheet, float slideOffset) {
//
//                if (slideOffset > 0.8) {
//                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.plan_rounded_dialog));
//                } else if (slideOffset > 0.7) {
//                    llWhereTo.setAlpha(0f);
//                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.plan_rounded_dialog));
//                    llWhereDestinationForBottom.animate().alpha(1f).start();
//                    llWhereSourceForBottom.animate().alpha(1f).start();
//                    imgCollepseSheet.animate().alpha(1f).start();
//                    textScheduleTimeDate.animate().alpha(1f).start();
//
//                } else if (slideOffset > 0.6) {
//                    llWhereTo.setVisibility(View.GONE);
//                    vvLineinitial12.setVisibility(View.GONE);
//                    llWhereDestinationForBottom.setVisibility(View.VISIBLE);
//                    llWhereSourceForBottom.setVisibility(View.VISIBLE);
//                    imgCollepseSheet.setVisibility(View.VISIBLE);
//                    textScheduleTimeDate.setVisibility(View.VISIBLE);
//                    try {
//                        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
//                        imm.hideSoftInputFromWindow(imgCollepseSheet.getWindowToken(), InputMethodManager.RESULT_UNCHANGED_SHOWN);
//
//                    } catch (Exception e) {
//
//                    }
//                    llWhereTo.setAlpha(0.3f);
//                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.rounded_dialog));
//                    llWhereDestinationForBottom.animate().alpha(0.5f).start();
//                    llWhereSourceForBottom.animate().alpha(0.5f).start();
//                    imgCollepseSheet.animate().alpha(0.5f).start();
//                    textScheduleTimeDate.animate().alpha(0.5f).start();
//                } else if (slideOffset > 0.5) {
//                    llWhereTo.setAlpha(0.5f);
//                    llWhereDestinationForBottom.animate().alpha(0.5f).start();
//                    llWhereSourceForBottom.animate().alpha(0.5f).start();
//                    imgCollepseSheet.animate().alpha(0.5f).start();
//                    textScheduleTimeDate.animate().alpha(0.5f).start();
//                } else if (slideOffset > 0.4) {
//                    llWhereTo.setAlpha(0.7f);
//                    llWhereDestinationForBottom.animate().alpha(0.4f).start();
//                    llWhereSourceForBottom.animate().alpha(0.4f).start();
//                    imgCollepseSheet.animate().alpha(0.4f).start();
//                    textScheduleTimeDate.animate().alpha(0.4f).start();
//                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.rounded_dialog));
//
//                } else if (slideOffset > 0.2) {
//                    llWhereTo.setAlpha(1f);
//                    llWhereDestinationForBottom.animate().alpha(0.2f).start();
//                    llWhereSourceForBottom.animate().alpha(0.2f).start();
//                    imgCollepseSheet.animate().alpha(0.2f).start();
//                    textScheduleTimeDate.animate().alpha(0.2f).start();
//                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.rounded_dialog));
//                } else if (slideOffset == 0.0) {
//                    llWhereTo.animate().alpha(1f);
//                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.rounded_dialog));
//                    llWhereDestinationForBottom.animate().alpha(0f).start();
//                    llWhereSourceForBottom.animate().alpha(0f).start();
//                    imgCollepseSheet.animate().alpha(0f).start();
//                    textScheduleTimeDate.animate().alpha(0f).start();
//                    fromDriver = false;
//                }
//            }
//        });
//
//        behaviorInitial.removeBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
//            @Override
//            public void onStateChanged(@NonNull View bottomSheet, int newState) {
//
//
//                if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
//                    TransitionManager.beginDelayedTransition(llWhereTo, new AutoTransition());
//                    llWhereTo.animate().alpha(1.0f).start();
//                    llWhereDestinationForBottom.animate().alpha(0.0f).start();
//                    llWhereSourceForBottom.animate().alpha(0.0f).start();
//                    imgCollepseSheet.animate().alpha(0.0f).start();
//                    textScheduleTimeDate.animate().alpha(0.0f).start();
//                    Utils.hideKeyboard(HomeActivity.this);
//                    llWhereTo.setVisibility(View.VISIBLE);
//                    llWhereSourceForBottom.setVisibility(View.GONE);
//                    llWhereDestinationForBottom.setVisibility(View.GONE);
//                    editTextSearchDestInitial.clearFocus();
//                    Log.e("editTextSearchDestInitial2 KeyboardFocus", "clear");
//                    editTextSearchDestInitial.setText("");
//
//                    TransitionManager.beginDelayedTransition(llWhereDestinationForBottom, new AutoTransition());
//                    TransitionManager.beginDelayedTransition(llWhereSourceForBottom, new AutoTransition());
//                } else if (newState == BottomSheetBehavior.STATE_EXPANDED) {
//                    TransitionManager.beginDelayedTransition(llWhereTo, new AutoTransition());
//                    TransitionManager.beginDelayedTransition(llWhereDestinationForBottom, new AutoTransition());
//                    TransitionManager.beginDelayedTransition(llWhereSourceForBottom, new AutoTransition());
//
//                    llWhereTo.animate().alpha(0.0f).start();
//                    llWhereDestinationForBottom.animate().alpha(1.0f).start();
//                    llWhereSourceForBottom.animate().alpha(1.0f).start();
//                    imgCollepseSheet.animate().alpha(1.0f).start();
//                    textScheduleTimeDate.animate().alpha(1.0f).start();
//
//                    llWhereTo.setVisibility(View.GONE);
//                    llWhereSourceForBottom.setVisibility(View.VISIBLE);
//                    llWhereDestinationForBottom.setVisibility(View.VISIBLE);
//                    editTextSearchDestInitial.requestFocus();
//                    Utils.showKeyboard(HomeActivity.this, editTextSearchDestInitial);
//
//
//                }
//
//
//            }
//
//            @Override
//            public void onSlide(@NonNull View bottomSheet, float slideOffset) {
//
//
//                if (slideOffset > 0.8) {
//                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.plan_rounded_dialog));
//                } else if (slideOffset > 0.7) {
//                    llWhereTo.setAlpha(0f);
//                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.plan_rounded_dialog));
//                    llWhereDestinationForBottom.animate().alpha(1f).start();
//                    llWhereSourceForBottom.animate().alpha(1f).start();
//                    imgCollepseSheet.animate().alpha(1f).start();
//                    textScheduleTimeDate.animate().alpha(1f).start();
//
//                } else if (slideOffset > 0.6) {
//                    llWhereTo.setVisibility(View.GONE);
//                    llWhereDestinationForBottom.setVisibility(View.VISIBLE);
//                    llWhereSourceForBottom.setVisibility(View.VISIBLE);
//                    imgCollepseSheet.setVisibility(View.VISIBLE);
//                    textScheduleTimeDate.setVisibility(View.VISIBLE);
//
//                    llWhereTo.setAlpha(0.3f);
//                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.rounded_dialog));
//                    llWhereDestinationForBottom.animate().alpha(0.5f).start();
//                    llWhereSourceForBottom.animate().alpha(0.5f).start();
//                    imgCollepseSheet.animate().alpha(0.5f).start();
//                    textScheduleTimeDate.animate().alpha(0.5f).start();
//                } else if (slideOffset > 0.5) {
//                    llWhereTo.setAlpha(0.5f);
//                    llWhereDestinationForBottom.animate().alpha(0.5f).start();
//                    llWhereSourceForBottom.animate().alpha(0.5f).start();
//                    imgCollepseSheet.animate().alpha(0.5f).start();
//                    textScheduleTimeDate.animate().alpha(0.5f).start();
//                } else if (slideOffset > 0.4) {
//                    llWhereTo.setAlpha(0.7f);
//                    llWhereDestinationForBottom.animate().alpha(0.4f).start();
//                    llWhereSourceForBottom.animate().alpha(0.4f).start();
//                    imgCollepseSheet.animate().alpha(0.4f).start();
//                    textScheduleTimeDate.animate().alpha(0.4f).start();
//                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.rounded_dialog));
//
//                } else if (slideOffset > 0.2) {
//                    llWhereTo.setAlpha(1f);
//                    llWhereDestinationForBottom.animate().alpha(0.2f).start();
//                    llWhereSourceForBottom.animate().alpha(0.2f).start();
//                    imgCollepseSheet.animate().alpha(0.2f).start();
//                    textScheduleTimeDate.animate().alpha(0.2f).start();
//                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.rounded_dialog));
//                } else if (slideOffset == 0.0) {
//                    llWhereTo.animate().alpha(1f);
//                    rr_whereTOBackground.setBackground(getDrawable(R.drawable.rounded_dialog));
//                    llWhereDestinationForBottom.animate().alpha(0f).start();
//                    llWhereSourceForBottom.animate().alpha(0f).start();
//                    imgCollepseSheet.animate().alpha(0f).start();
//                    textScheduleTimeDate.animate().alpha(0f).start();
//                }
//            }
//        });
//
//        imageViewBackSearch.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if (isBackPress) {
//
//                } else {
//                    isBackPress = true;
//                    onBackPressed();
//                }
//            }
//        });
//
//        //aman schedule
//        ll_schedule.setOnClickListener(v -> {
//            /*Intent i = new Intent(mContext, AndroidDatabaseManager.class);
//            startActivity(i);*/
//            if (singleClickScheduleRIde) {
//                singleClickScheduleRIde = false;
//                openScheduleDialog();
//            }
//
//
//        });
//        ll_finddriver_scheduleride.setOnClickListener(v -> {
//            if (singleClickScheduleRIde) {
//                singleClickScheduleRIde = false;
//                openScheduleDialogFromFindDriver();
//            }
//
//        });
//
//        callHandler();
//
//        ll_instagram.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Uri uri = Uri.parse(Constants.instagram);
//                Intent likeIng = new Intent(Intent.ACTION_VIEW, uri);
//                likeIng.setPackage("com.instagram.android");
//                try {
//                    startActivity(likeIng);
//                } catch (ActivityNotFoundException e) {
//                    startActivity(new Intent(Intent.ACTION_VIEW,
//                            Uri.parse(Constants.instagram)));
//                }
//            }
//        });
//        //  ll_twitter= binding.llTwitter;
//        ll_facebook.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                openFacebookPage();
//            }
//        });
//
//        ll_twitter.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                openTwitterProfile();
//            }
//        });
//
//        llRideCancelledStatus = binding.includeFindDriver.relativeFindDriver;
//        //Ride Cancel
//        isRideCancelByUser = getIntent().getStringExtra("RideCancel");
//        if (isRideCancelByUser != null && !isRideCancelByUser.equalsIgnoreCase("")) {
//            openFindADriverScreen("isRideCancelByUser");
//            llRideCancelledStatus.setVisibility(View.VISIBLE);
//            llRideCancelledStatus.postDelayed(new Runnable() {
//                public void run() {
//                    llRideCancelledStatus.setVisibility(View.GONE);
//
//                }
//            }, 3000);
//        }
//    }
//
//    public void openTwitterProfile() {
//        String twitterUsername = Constants.twitter;
//        try {
//            // Try opening in Twitter/X app first
//            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("twitter://user?screen_name=" + twitterUsername));
//            context.startActivity(intent);
//        } catch (ActivityNotFoundException e) {
//            // Twitter app not installed, open in browser
//            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(twitterUsername));
//            context.startActivity(intent);
//        }
//    }
//
//    public void openFacebookPage() {
//        String facebookUrl = Constants.facebook_link;
//        try {
//            // Try opening in Facebook app first
//            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("fb://facewebmodal/f?href=" + facebookUrl));
//            context.startActivity(intent);
//        } catch (ActivityNotFoundException e) {
//            // Facebook app not installed or can't handle intent, open in browser
//            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(facebookUrl));
//            context.startActivity(intent);
//        }
//    }
//
//    public boolean isAppInstalled(Context context, String packageName) {
//        PackageManager pm = context.getPackageManager();
//        try {
//            pm.getPackageInfo(packageName, PackageManager.GET_ACTIVITIES);
//            return true;
//        } catch (PackageManager.NameNotFoundException e) {
//            return false;
//        }
//    }
//
//
//    //aman time
//    public long getTimeDiffForMarketing(String scheduleDate) {
//        SimpleDateFormat currentdate = new SimpleDateFormat("yyyy-mm-dd'T'HH:mm a", Locale.getDefault());
//        String cdate = currentdate.format(new Date());
//        String start_date = cdate;
//        String end_date = scheduleDate;
//
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-mm-dd'T'HH:mm a");
//        try {
//            Date d1 = sdf.parse(start_date);
//            Date d2 = sdf.parse(end_date);
//            long difference_In_Time
//                    = d2.getTime() - d1.getTime();
//            // Calculate time difference in
//            // seconds, minutes, hours, years,
//            // and days
//            long difference_In_Minutes = (difference_In_Time / (1000 * 60)) % 60;
//            long difference_In_Hours = (difference_In_Time / (1000 * 60 * 60)) % 24;
//            long difference_In_Years = (difference_In_Time / (1000l * 60 * 60 * 24 * 365));
//            long difference_In_Days = (difference_In_Time / (1000 * 60 * 60 * 24)) % 365;
//            return difference_In_Hours;
//        } catch (ParseException e) {
//            e.printStackTrace();
//        }
//        return 0;
//    }
//
//    public long getDayDiffForMarketing(String scheduleDate) {
//        SimpleDateFormat currentdate = new SimpleDateFormat("yyyy-mm-dd'T'HH:mm a", Locale.getDefault());
//        String cdate = currentdate.format(new Date());
//        String start_date = cdate;
//        String end_date = scheduleDate;
//
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-mm-dd'T'HH:mm a");
//        try {
//            Date d1 = sdf.parse(start_date);
//            Date d2 = sdf.parse(end_date);
//            long difference_In_Time
//                    = d2.getTime() - d1.getTime();
//            // Calculate time difference in
//            // seconds, minutes, hours, years,
//            // and days
//            long difference_In_Minutes = (difference_In_Time / (1000 * 60)) % 60;
//            long difference_In_Hours = (difference_In_Time / (1000 * 60 * 60)) % 24;
//            long difference_In_Years = (difference_In_Time / (1000l * 60 * 60 * 24 * 365));
//            long difference_In_Days = (difference_In_Time / (1000 * 60 * 60 * 24)) % 365;
//            return difference_In_Days;
//        } catch (ParseException e) {
//            e.printStackTrace();
//        }
//        return 0;
//    }
//
//    public void ShowMarketingPopup() {
//
//        SimpleDateFormat currentdate = new SimpleDateFormat("yyyy-mm-dd'T'HH:mm a", Locale.getDefault());
//        String cdate = currentdate.format(new Date());
//        Preferences.save(mContext, Preferences.KEY_LAST_SYNC_TIME, cdate);
//
//        if (!Preferences.get(mContext, Preferences.POPUP_URL).equals("") &&
//                !Preferences.getBool(this, Preferences.IS_POPUP_DISPLAYED)) {
//
//            Preferences.saveBool(this, Preferences.IS_POPUP_DISPLAYED, false);
//            Dialog dialog = new Dialog(mContext, android.R.style.Theme_Translucent_NoTitleBar);
//            dialog.setContentView(R.layout.popup_from_api);
//            //dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
//            ImageView imagefromAPi = dialog.findViewById(R.id.iv_image);
//            ImageView imgBack = dialog.findViewById(R.id.imgBack);
//            //   RoundedImageView nav_imageProfile = dialog.binding.includeNavHeader.navImageProfile;
//            RelativeLayout relativePp = dialog.findViewById(R.id.relativePp);
//
//            //RelativeLayout relative_Popup=dialog.findViewById(R.id.relative_Popup);
//            relativePp.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View view) {
//                    String url = Preferences.get(mContext, Preferences.GOTO_URL);
//
//                    if (!url.equalsIgnoreCase("")) {
//                        try {
//                            Intent intent = new Intent(Intent.ACTION_VIEW);
//                            intent.setData(Uri.parse(url));
//                            startActivity(intent);
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//
//                        new Handler().postDelayed(new Runnable() {
//                            @Override
//                            public void run() {
//                                dialog.dismiss();
//                            }
//                        }, 600);
//
//
//                    } else {
//                        dialog.dismiss();
//                    }
//
//                }
//            });
//
//            Log.e("POPUP_URL", Preferences.get(mContext, Preferences.POPUP_URL));
//
//            Picasso.get().load(Preferences.get(mContext, Preferences.POPUP_URL)).into(imagefromAPi);
//            //   Picasso.get().load(Preferences.get(mContext, Preferences.POPUP_URL)).into(nav_imageProfile);
//            dialog.show();
//        }
//    }
//
//    public void openScheduleDialog() {
//        SchedulebottomSheetDialog = new BottomSheetDialog(this);
//        SchedulebottomSheetDialog.setContentView(R.layout.schedule_dialog_layout);
//        SchedulebottomSheetDialog.setCancelable(false);
//        //new Date picker and set 2 hours later time
//        Date currentdate = new Date();
//        Calendar calendar = Calendar.getInstance();
//        calendar.setTime(currentdate);
//        calendar.add(Calendar.HOUR, 2);
//        Date currentDate = calendar.getTime();
//        final SingleDateAndTimePicker singleDateAndTimePicker = SchedulebottomSheetDialog.findViewById(R.id.single_day_picker);
//        singleDateAndTimePicker.setCustomLocale(Locale.forLanguageTag("EN"));
//        singleDateAndTimePicker.setDefaultDate(currentDate);
//        singleDateAndTimePicker.setMinDate(currentDate);
//
//
//        SingleDateAndTimePicker.OnDateChangedListener changeListener = (displayed, date) -> display(date);
//
//        singleDateAndTimePicker.addOnDateChangedListener(changeListener);
//
//
//        buttonScheduleTime = SchedulebottomSheetDialog.findViewById(R.id.buttonScheduleTime);
//        cancelTxtView = SchedulebottomSheetDialog.findViewById(R.id.cancelTxtView);
//        if (isScheduleON) {
//            cancelTxtView.setText(getString(R.string.set_current_date));
//        } else {
//            cancelTxtView.setText(getString(R.string.cancel));
//
//        }
//
//        cancelTxtView.setOnClickListener(v -> {
//            isScheduleON = false;
//            scheduleDateTime = "";
//            scheduleDateTimeFormate = "";
//            SchedulebottomSheetDialog.dismiss();
//
//            slidingLayoutInital.setVisibility(View.VISIBLE);
//            txt_newScheduleView.setVisibility(View.VISIBLE);
//            txt_scheduleTimeView.setVisibility(View.GONE);
//            singleClickScheduleRIde = true;
//        });
//
//        buttonScheduleTime.setOnClickListener(v -> {
//
//            if (!scheduleDateTime.equalsIgnoreCase("")) {
//                try {
//                    Log.e("scheduleDateTime===", scheduleDateTime);
//                    String outputFormat = "yyyy-MM-dd HH:mm:ss";
//                    // Parse input date
//                    SimpleDateFormat inputFormatter = new SimpleDateFormat("EEE dd MMM H:mm", Locale.ENGLISH);
//                    Date date = inputFormatter.parse(scheduleDateTime);
//                    // Get the current year
//                    int currentYear = Calendar.getInstance().get(Calendar.YEAR);
//                    // Set the current year to the parsed date
//                    Calendar ScheduleCalendar = Calendar.getInstance();
//                    ScheduleCalendar.setTime(date);
//                    ScheduleCalendar.set(Calendar.YEAR, currentYear);
//                    date = ScheduleCalendar.getTime();
//
//                    // Format the date to the desired output format
//                    SimpleDateFormat outputFormatter = new SimpleDateFormat(outputFormat, Locale.ENGLISH);
//                    String outputDate = outputFormatter.format(date);
//
//                    scheduleDateTimeFormate = outputDate;
//                    Log.i("Current Date+", scheduleDateTimeFormate);
//
//                } catch (ParseException e) {
//                    e.printStackTrace();
//                }
//                txt_newScheduleView.setVisibility(View.GONE);
//                txt_scheduleTimeView.setVisibility(View.VISIBLE);
//                txt_scheduleTimeView.setText(scheduleDateTime);
//                isScheduleON = true;
//                SchedulebottomSheetDialog.dismiss();
//                slidingLayoutInital.setVisibility(View.VISIBLE);
//                singleClickScheduleRIde = true;
//                long xtimeDifference = getCurretDateAndTimeForRide(scheduleDateTime);
//               /* long timeDifference = getCurretDateAndTimeForRide(scheduleDateTime);
//                if (timeDifference>=2){
//                    txt_newScheduleView.setVisibility(View.GONE);
//                    txt_scheduleTimeView.setVisibility(View.VISIBLE);
//                    txt_scheduleTimeView.setText(scheduleDateTime);
//                    isScheduleON = true;
//                    dialogSchedule.dismiss();
//                    slidingLayoutInital.setVisibility(View.VISIBLE);
//                    long xtimeDifference = getCurretDateAndTimeForRide(scheduleDateTime);
//                }else{
//
//                }*/
//
//                /* Intent i = new Intent(mContext, ScheduleSearchPickupPlaceActivity.class);
//                i.putExtra("ScheduleTime", scheduleDateTime);
//                startActivity(i);
//                overridePendingTransition(R.anim.slide_in_bottom, R.anim.slide_out_bottom);*/
//            }
//        });
//        SchedulebottomSheetDialog.show();
//    }
//
//
//    public void openScheduleDialogFromFindDriver() {
//        SchedulebottomSheetDialog = new BottomSheetDialog(this);
//        SchedulebottomSheetDialog.setContentView(R.layout.schedule_dialog_layout);
//        SchedulebottomSheetDialog.setCancelable(false);
//        SchedulebottomSheetDialog.getWindow().setSoftInputMode(
//                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE |
//                        WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
//        SchedulebottomSheetDialog.getBehavior().setDraggable(false);
//        SchedulebottomSheetDialog.getBehavior().setMaxHeight(600 * 3);
//
//
//        //new Date picker and set 2 hours later time
//        Date currentdate = new Date();
//        Calendar calendar = Calendar.getInstance();
//        calendar.setTime(currentdate);
//        calendar.add(Calendar.HOUR, 2);
//        Date currentDateWith2Hour = calendar.getTime();
//        final SingleDateAndTimePicker singleDateAndTimePicker = SchedulebottomSheetDialog.findViewById(R.id.single_day_picker);
//        singleDateAndTimePicker.setDefaultDate(currentDateWith2Hour);
//        singleDateAndTimePicker.setMinDate(currentDateWith2Hour);
//        singleDateAndTimePicker.setCustomLocale(Locale.ENGLISH);
//        SingleDateAndTimePicker.OnDateChangedListener changeListener = (displayed, date) -> display(date);
//
//        singleDateAndTimePicker.addOnDateChangedListener(changeListener);
//        buttonScheduleTime = SchedulebottomSheetDialog.findViewById(R.id.buttonScheduleTime);
//        cancelTxtView = SchedulebottomSheetDialog.findViewById(R.id.cancelTxtView);
//        if (isScheduleON) {
//            cancelTxtView.setText(getString(R.string.set_current_date));
//        } else {
//            cancelTxtView.setText(getString(R.string.cancel));
//
//        }
//
//        cancelTxtView.setOnClickListener(v -> {
//            isScheduleON = false;
//            singleClickScheduleRIde = true;
//            scheduleDateTime = "";
//            scheduleDateTimeFormate = "";
//            txt_newScheduleView.setVisibility(View.VISIBLE);
//            txt_scheduleTimeView.setVisibility(View.GONE);
//            SchedulebottomSheetDialog.dismiss();
//            ll_now_findD_schedule.setVisibility(View.VISIBLE);
//            txtfindDriverScheduleTime.setVisibility(View.GONE);
//            callApiGetRegionFareFromSchedule();
//        });
//
//        buttonScheduleTime.setOnClickListener(v -> {
//
//            if (!scheduleDateTime.equalsIgnoreCase("")) {
//
//                try {
//                    String outputFormat = "yyyy-MM-dd HH:mm:ss";
//                    // Parse input date
//                    SimpleDateFormat inputFormatter = new SimpleDateFormat("EEE dd MMM h:mm a", Locale.ENGLISH);
//                    Date date = inputFormatter.parse(scheduleDateTime);
//                    // Get the current year
//                    int currentYear = Calendar.getInstance().get(Calendar.YEAR);
//                    // Set the current year to the parsed date
//                    Calendar ScheduleCalendar = Calendar.getInstance();
//                    ScheduleCalendar.setTime(date);
//                    ScheduleCalendar.set(Calendar.YEAR, currentYear);
//                    date = ScheduleCalendar.getTime();
//
//                    // Format the date to the desired output format
//                    SimpleDateFormat outputFormatter = new SimpleDateFormat(outputFormat, Locale.ENGLISH);
//                    String outputDate = outputFormatter.format(date);
//
//                    scheduleDateTimeFormate = outputDate;
//                    Log.i("Current Date+", scheduleDateTimeFormate);
//
//                } catch (ParseException e) {
//                    e.printStackTrace();
//                }
//
//
//                ll_now_findD_schedule.setVisibility(View.GONE);
//                txtfindDriverScheduleTime.setVisibility(View.VISIBLE);
//                txtfindDriverScheduleTime.setText(scheduleDateTime);
//                isScheduleON = true;
//                SchedulebottomSheetDialog.dismiss();
//                long xtimeDifference = getCurretDateAndTimeForRide(scheduleDateTime);
//                singleClickScheduleRIde = true;
//                callApiGetRegionFareFromSchedule();
//               /* long timeDifference = getCurretDateAndTimeForRide(scheduleDateTime);
//                if (timeDifference>=2){
//                    txt_newScheduleView.setVisibility(View.GONE);
//                    txt_scheduleTimeView.setVisibility(View.VISIBLE);
//                    txt_scheduleTimeView.setText(scheduleDateTime);
//                    isScheduleON = true;
//                    dialogSchedule.dismiss();
//                    slidingLayoutInital.setVisibility(View.VISIBLE);
//                    long xtimeDifference = getCurretDateAndTimeForRide(scheduleDateTime);
//                }else{
//
//                }*/
//
//                /* Intent i = new Intent(mContext, ScheduleSearchPickupPlaceActivity.class);
//                i.putExtra("ScheduleTime", scheduleDateTime);
//                startActivity(i);
//                overridePendingTransition(R.anim.slide_in_bottom, R.anim.slide_out_bottom);*/
//            }
//        });
//        SchedulebottomSheetDialog.show();
//    }
//
//    //new Schedule aman
//    public void ConfirmScheduleDialog(Response<ScheduleNewModel> response) {
//        RR_Loader.setVisibility(View.GONE);
//        buttonConfirmSchedule.setClickable(true);
//        buttonConfirmSchedule.setEnabled(true);
//        ConfirmSchedulebottomSheetDialog = new BottomSheetDialog(this);
//        ConfirmSchedulebottomSheetDialog.setContentView(R.layout.confirm_schedule_dialog_layout);
//        ConfirmSchedulebottomSheetDialog.setCancelable(false);
//        TextView buttonManaegRide = ConfirmSchedulebottomSheetDialog.findViewById(R.id.buttonManaegRide);
//        TextView ok = ConfirmSchedulebottomSheetDialog.findViewById(R.id.ok);
//        TextView txt_scheduleTime = ConfirmSchedulebottomSheetDialog.findViewById(R.id.txt_scheduleTime);
//        TextView tvPickup2 = ConfirmSchedulebottomSheetDialog.findViewById(R.id.tvPickup2);
//        TextView tvDropLoc = ConfirmSchedulebottomSheetDialog.findViewById(R.id.tvDropLoc);
//        txt_scheduleTime.setText(scheduleDateTime);
//        tvPickup2.setText(response.body().getData().getPickupLocationAddress());
//        tvDropLoc.setText(response.body().getData().getDropLocationAddress());
//
//
//        ok.setOnClickListener(v -> {
//            ConfirmSchedulebottomSheetDialog.dismiss();
//            isScheduleON = false;
//            scheduleDateTime = "";
//            scheduleDateTimeFormate = "";
//            txt_newScheduleView.setVisibility(View.VISIBLE);
//            txt_scheduleTimeView.setVisibility(View.GONE);
//            imgDestinationBack.performClick();
//           /* isScheduleON = false;
//            scheduleDateTime = "";
//            SchedulebottomSheetDialog.dismiss();
//
//            slidingLayoutInital.setVisibility(View.VISIBLE);
//            txt_newScheduleView.setVisibility(View.VISIBLE);
//            txt_scheduleTimeView.setVisibility(View.GONE);*/
//        });
//
//        buttonManaegRide.setOnClickListener(v -> {
//            scheduleDateTime = "";
//            scheduleDateTimeFormate = "";
//            txt_newScheduleView.setVisibility(View.VISIBLE);
//            txt_scheduleTimeView.setVisibility(View.GONE);
//            imgDestinationBack.performClick();
//            ConfirmSchedulebottomSheetDialog.dismiss();
//            Intent in = new Intent(context, RideTransactionsActivity.class);
//            in.putExtra("type", "2");
//            startActivity(in);
//
//        });
//        ConfirmSchedulebottomSheetDialog.show();
//    }
//
//    public void gotoOfferFareActivity(Region mRegionFromFare) {
//        Gson gson = new Gson();
//        String selectedRegionData = gson.toJson(mRegionFromFare);
//
//        Intent i = new Intent(mContext, OfferYourFareActivity.class);
//        i.putExtra("latitude", sourceLatitude);
//        i.putExtra("longitude", sourceLongitude);
//        i.putExtra("op_drop_latitude", destinationLatitude);
//        i.putExtra("op_drop_longitude", destinationLongitude);
//        i.putExtra("currency", mCurrency);
//        i.putExtra("selectedRegionData", selectedRegionData);
//        startActivityForResult(i, 1001);
//    }
//
//    public long getCurretDateAndTimeForRide(String scheduleDate) {
//        SimpleDateFormat currentdate = new SimpleDateFormat("yyyy-MM-dd HH:mm a", Locale.getDefault());
//        String cdate = currentdate.format(new Date());
//        String start_date = getFormattedCurrentDateTime(cdate);
//        String end_date = getFormattedDateTime(scheduleDate);
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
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
//            long difference_In_Days = (difference_In_Time / (1000 * 60 * 60 * 24)) % 365;
//
//            // Print the date difference in
//            // years, in days, in hours, in
//            // minutes, and in seconds
//            return difference_In_Hours;
//        } catch (ParseException e) {
//            e.printStackTrace();
//        }
//        return 0;
//    }
//
//
//    private static String getFormattedDateTime(String scheduleDateTime) {
//        String date = DateOperations.parseDateChange(scheduleDateTime);
//        return DateOperations.addCalendarFieldValueToDateTime(date, 0, Calendar.HOUR);
//    }
//
//    private static String getFormattedCurrentDateTime(String scheduleDateTime) {
//        String date = DateOperations.CurrentDateChange(scheduleDateTime);
//        return DateOperations.addCalendarFieldValueToDateTime(date, 0, Calendar.HOUR);
//    }
//
//
//    //aman
//    @Override
//    public boolean dispatchTouchEvent(MotionEvent ev) {
//        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
//            View view = getCurrentFocus();
//            if (view != null && view instanceof EditText) {
//                Rect r = new Rect();
//                view.getGlobalVisibleRect(r);
//                int rawX = (int) ev.getRawX();
//                int rawY = (int) ev.getRawY();
//                if (!r.contains(rawX, rawY)) {
//                    //view.clearFocus();
//                    Log.e("view KeyboardFocus", "clear");
//                    //hideKeyboard(view);
//                }
//            }
//
//            if (behaviorConfirm.getState() == BottomSheetBehavior.STATE_EXPANDED) {
//
//                Rect outRect = new Rect();
//                slidingLayoutConfirm.getGlobalVisibleRect(outRect);
//
//                if (!outRect.contains((int) ev.getRawX(), (int) ev.getRawY()))
//                    behaviorConfirm.setState(BottomSheetBehavior.STATE_COLLAPSED);
//            }
//
//        }
//        return super.dispatchTouchEvent(ev);
//    }
//
//    public void hideKeyboard(View view) {
//        InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);
//        inputMethodManager.hideSoftInputFromWindow(view.getWindowToken(), 0);
//    }
//
//    private void callHandler() {
//        new Handler().postDelayed(new Runnable() {
//            @Override
//            public void run() {
//                showLocation(false);
//                callHandler();
//            }
//        }, 5000);
//    }
//
//    private void display(Date date) {
//        // Toast.makeText(this, toDisplay, Toast.LENGTH_SHORT).show();
//
//        SimpleDateFormat sdf = new SimpleDateFormat("EEE dd MMM H:mm a", Locale.ENGLISH);
//        scheduleDateTime = sdf.format(date);
//        //  scheduleDateTime = toDisplay;
//    }
//
//
//    private void referralDialog(String title, String description) {
//        final Dialog dialog = new Dialog(this);
//        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
//        dialog.setCancelable(false);
//        dialog.setContentView(R.layout.dialog_user_changelocation);
//        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
//        TextView txt_referrelTitle = dialog.findViewById(R.id.lblCancelRequest);
//        TextView txt_referrelDesc = dialog.findViewById(R.id.tvCancelRequestMessage);
//        txt_referrelTitle.setText(title);
//        txt_referrelDesc.setText(description);
//
//        TextView btnBack = dialog.findViewById(R.id.btnBack);
//        btnBack.setVisibility(View.GONE);
//        btnBack.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                dialog.dismiss();
//
//            }
//        });
//
//        TextView brnOK = dialog.findViewById(R.id.brnOK);
//
//        brnOK.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                dialog.dismiss();
//            }
//        });
//
//        dialog.show();
//
//    }
//
//    public void backFromSearchToInitial() {
//        try {
//            setUpTopAndBottomBehaviourPeekHght();
//            new Handler().postDelayed(new Runnable() {
//                @Override
//                public void run() {
//                    llSearchView.setVisibility(View.GONE);
//                    linearRecentView.setVisibility(View.GONE);
//                }
//            }, 100);
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//    }
//
//
//    public void setUpTopAndBottomBehaviourPeekHght() {
//
//        new Handler().postDelayed(new Runnable() {
//            @Override
//            public void run() {
//                int totalHght = slidingLayoutInital.getMeasuredHeight();
//                int totalPeekHeight = behaviorInitial.getPeekHeight();
//                int finalDefaultHgt = totalHght - totalPeekHeight;
//
//                int mVal = topBarAnimation.getMeasuredHeight() - finalDefaultHgt;
//                double calcualtePerce = (screenHeight / 100.0f) * 22;
//                double mValWithPlus = mVal + calcualtePerce;
//                Log.d("MMMMMM", mValWithPlus + "");
//                topBehaviour.setPeekHeight((int) 0);
//
//                behaviorInitial.setPeekHeight((int) totalPeekHeight);
//
//                new Handler().postDelayed(new Runnable() {
//                    @Override
//                    public void run() {
//                        behaviorInitial.setState(BottomSheetBehavior.STATE_COLLAPSED);
//                        topBehaviour.setState(TopSheetBehavior.STATE_COLLAPSED);
//                    }
//                }, 100);
//
//
//                topBarAnimation.requestLayout();
//            }
//        }, 100);
//    }
//
//    private ArrayList findUnAskedPermissions(ArrayList wanted) {
//        ArrayList result = new ArrayList();
//
//        for (Object perm : wanted) {
//            if (!hasPermission((String) perm)) {
//                result.add(perm);
//            }
//        }
//
//        return result;
//    }
//
//    private boolean hasPermission(String permission) {
//        if (canMakeSmores()) {
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//                return (checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED);
//            }
//        }
//        return true;
//    }
//
//    private boolean canMakeSmores() {
//        return (Build.VERSION.SDK_INT > Build.VERSION_CODES.LOLLIPOP_MR1);
//    }
//
//    // Open Find a Driver Layout
//    @RequiresPermission(allOf = {ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION})
//    public void openFindADriverScreen(String isFrom) {
//
//        relPromoCodeView.setVisibility(View.GONE);
//        //checkPromoAppliedStrip();
//
//        isFromDriver = true;
//        if (isScheduleON) {
//            ll_now_findD_schedule.setVisibility(View.GONE);
//            txtfindDriverScheduleTime.setVisibility(View.VISIBLE);
//            txtfindDriverScheduleTime.setText(scheduleDateTime);
//        } else {
//            ll_now_findD_schedule.setVisibility(View.VISIBLE);
//            txtfindDriverScheduleTime.setText("");
//            txtfindDriverScheduleTime.setVisibility(View.GONE);
//        }
//
//        if (Preferences.getInt(mContext, Preferences.KEY_IS_HOURLY_RIDE) == 1) {
//            ll_hourly_ride.setVisibility(View.VISIBLE);
//            tvRideDetail.setVisibility(View.GONE);
//        } else {
//            ll_hourly_ride.setVisibility(View.GONE);
//            tvRideDetail.setVisibility(View.GONE); // Need to be visible
//        }
//
//
//        ll_hourly_back.setVisibility(View.GONE);
//        ll_finddriver_scheduleride.setVisibility(View.VISIBLE);
//        regions.clear();
//        Oldregions.clear();
//        Secondregions.clear();
//
//        if (mDriverList.size() > 0) {
//            for (int i = 0; i < mDriverList.size(); i++) {
//                if (mDriverList != null && mDriverList.get(i).getMarker() != null) {
//                    mDriverList.get(i).getMarker().remove();
//                }
//            }
//        }
//        mDriverList.clear();
//        if (isRideCancelByUser != null && !isRideCancelByUser.equalsIgnoreCase("")) {
//
//        } else {
//            mMap.clear();
//            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
//                // TODO: Consider calling
//                //    ActivityCompat#requestPermissions
//                // here to request the missing permissions, and then overriding
//                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
//                //                                          int[] grantResults)
//                // to handle the case where the user grants the permission. See the documentation
//                // for ActivityCompat#requestPermissions for more details.
//                return;
//            }
//            mMap.setMyLocationEnabled(false);
//        }
//
//        if (vehiclesRegionAdapter != null) {
//            vehiclesSecondRegionAdapter.notifyDataSetChanged();
//            vehiclesRegionAdapter.notifyDataSetChanged();
//        }
//
//        whereToLayout.setVisibility(View.GONE);
//        menuImgView.setVisibility(View.GONE);
//        txt_main_heading.setVisibility(View.GONE);
//        menuImgViewForNoInternet.setVisibility(View.GONE);
//        relativeFindDriver.setVisibility(View.VISIBLE);
//
//        if (isFrom.equalsIgnoreCase("BOOK_AGAIN")) {
//            sourceLatitude = Double.parseDouble(Preferences.get(this, Preferences.KEY_SOURCE_LAT));
//            sourceLongitude = Double.parseDouble(Preferences.get(this, Preferences.KEY_SOURCE_LONG));
//            destinationLatitude = getIntent().getDoubleExtra("dropLatitude", Double.parseDouble(Preferences.get(this, Preferences.KEY_SOURCE_LAT)));
//            destinationLongitude = getIntent().getDoubleExtra("dropLongitude", Double.parseDouble(Preferences.get(this, Preferences.KEY_SOURCE_LONG)));
//            Log.e("BOOKAGAIN-sourceLatitude", sourceLatitude + "");
//            Log.e("BOOKAGAIN-sourceLongitude", sourceLongitude + "");
//            Log.e("BOOKAGAIN-destinationLatitude", destinationLatitude + "");
//            Log.e("BOOKAGAIN-destinationLongitude", destinationLongitude + "");
//
//        } else {
//            sourceLatitude = Double.parseDouble(Preferences.get(this, Preferences.KEY_SOURCE_LAT));
//            sourceLongitude = Double.parseDouble(Preferences.get(this, Preferences.KEY_SOURCE_LONG));
//            destinationLatitude = Double.parseDouble(Preferences.get(this, Preferences.KEY_DESTINATION_LAT));
//            destinationLongitude = Double.parseDouble(Preferences.get(this, Preferences.KEY_DESTINATION_LONG));
//        }
//
//        String destinationName = Preferences.get(this, Preferences.KEY_DESTINATION_NAME);
//        String sourceName = Preferences.get(this, Preferences.KEY_SOURCE_NAME);
//        if (isFrom.equalsIgnoreCase("HOMEADAPTER")) {
//            textViewDestSearchNew.setText(Preferences.get(this, Preferences.KEY_DESTINATION_NAME_DISPLAY));
//        } else {
//            textViewDestSearchNew.setText(destinationName);
//        }
//
//        if (relativeFindDriver.getVisibility() == View.VISIBLE) {
//            callApiGetRegionFare();
//        }
//
//        setupGoogleMap(800);
//
//        new Handler().postDelayed(new Runnable() {
//            @Override
//            public void run() {
//                if (relativeFindDriver.getVisibility() == View.VISIBLE) {
//                    filterPolylineData();
//                }
//            }
//        }, 1500);
//
//        behaviorInitial.setState(BottomSheetBehavior.STATE_COLLAPSED);
//    }
//
//    public void setupCurrentLocationButton() {
//        if (whereToLayout.getVisibility() == View.VISIBLE) {
//
//            RelativeLayout.LayoutParams paramsGoogleImage = (RelativeLayout.LayoutParams) google_logo.getLayoutParams();
//            int updatedBottomMarginGoogle = bottomGoogleLogo;
//
//            paramsGoogleImage.setMargins(
//                    paramsGoogleImage.leftMargin,
//                    paramsGoogleImage.topMargin,
//                    paramsGoogleImage.rightMargin,
//                    updatedBottomMarginGoogle
//            );
//
//            google_logo.setLayoutParams(paramsGoogleImage);
//
//            RelativeLayout.LayoutParams params =
//                    (RelativeLayout.LayoutParams) imgCurrentLocation.getLayoutParams();
//
//            params.bottomMargin = bottomCurrentLocation;
//            imgCurrentLocation.setLayoutParams(params);
//        } else {
//            int marginPect = 5;
//            if (relPromoCodeView.getVisibility() == View.VISIBLE) {
//                marginPect = (int) (screenHeight / 100.0f) * 60;
//                Log.e("relPromoCodeView1", marginPect + "");
//            } else {
//                marginPect = (int) (screenHeight / 100.0f) * 55;
//                Log.e("relPromoCodeView2", marginPect + "");
//            }
//
//            RelativeLayout.LayoutParams paramsGoogleImage = (RelativeLayout.LayoutParams) google_logo.getLayoutParams();
//            int updatedBottomMarginGoogle = marginPect;
//
//            paramsGoogleImage.setMargins(
//                    paramsGoogleImage.leftMargin,
//                    paramsGoogleImage.topMargin,
//                    paramsGoogleImage.rightMargin,
//                    updatedBottomMarginGoogle
//            );
//
//            google_logo.setLayoutParams(paramsGoogleImage);
//            RelativeLayout.LayoutParams params =
//                    (RelativeLayout.LayoutParams) imgCurrentLocation.getLayoutParams();
//
//            params.bottomMargin = marginPect;
//            imgCurrentLocation.setLayoutParams(params);
//        }
//
//    }
//
//    public void setupGoogleMap(int durationMS) {
//        int bottom = 30;
//        int top = (int) (screenHeight / 100.0f) * 11;
//        if (relPromoCodeView.getVisibility() == View.VISIBLE) {
//            bottom = (int) (screenHeight / 100.0f) * 52;
//            Log.e("sdfdssdfds1", bottom + "");
//        } else {
//            bottom = (int) (screenHeight / 100.0f) * 40;
//            Log.e("sdfdssdfds2", bottom + "");
//        }
//
//        LatLng sourceLocation = new LatLng(sourceLatitude, sourceLongitude);
//        LatLng destinationLocation = new LatLng(destinationLatitude, destinationLongitude);
//
//        LatLngBounds.Builder builder = new LatLngBounds.Builder();
//        builder.include(sourceLocation).include(destinationLocation);
//
//        int padding = (int) (screenHeight / 100.0f) * 11;
//        if (mMap != null) {
//            mMap.setPadding(60, top, 60, bottom);
//            mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), padding), durationMS, null);
//        }
//    }
//
//    private void filterPolylineData() {
//        Gson gson = new Gson();
//        String mapSequenceData = Preferences.get(mContext, Preferences.KEY_MAP_SEQUANCE);
//        if (!mapSequenceData.equalsIgnoreCase("")) {
//            //  String jsonResponse = "[{\"priorityOrder\": 2,\"mapName\": \"OPENSTREET\",\"info\": {\"URL\": \"https://nominatim.openstreetmap.org/reverse?\",\"paramList\": [\"lat\",\"lon\"]}},{\"priorityOrder\": 1,\"mapName\": \"SELFSERVER\",\"info\": {\"URL\": \"http://maps.in-ride.com:8080/ors/v2/directions/driving-car?\",\"paramList\": [\"start\",\"end\"]}},{\"priorityOrder\": 3,\"mapName\": \"GOOGLE\",\"info\": {\"URL\": \"https://maps.googleapis.com/maps/api/geocode/json?\",\"paramList\": [\"latlng\",\"key\"]}}]";
//            Type mapPriorityListType = new TypeToken<ArrayList<MapPriority>>() {
//            }.getType();
//            ArrayList<MapPriority> mapPolylineList = gson.fromJson(mapSequenceData, mapPriorityListType);
//            ArrayList<MapPriority> modify = gson.fromJson(mapSequenceData, mapPriorityListType);
//            for (int i = 0; i < mapPolylineList.size(); i++) {
//                int priorityOrder = mapPolylineList.get(i).getPriorityOrder();
//                modify.set(priorityOrder - 1, mapPolylineList.get(i));
//            }
//            int linePosition = 0;
//
//            if (modify.size() > 0) {
//                String mapName = mapPolylineList.get(0).getMapName();
//                if (mapName.equalsIgnoreCase("GOOGLE")) {
//                    //aman line
//                    String google_key = Preferences.get(mContext, Preferences.KEY_GOOGLE_MAP_KEY);
//                    String urlTopass = makeURL(google_key, sourceLatitude, sourceLongitude, destinationLatitude, destinationLongitude);
//                    callGoogleDirection(urlTopass, linePosition, modify);
//                    Log.e("GoogleAPIURL", "-" + urlTopass);
//                } else if (mapName.equalsIgnoreCase("OPENSTREET")) {
//                    callApiOpenStreetPolyline(linePosition, modify);
//                } else if (mapName.equalsIgnoreCase("SELFSERVER")) {
//                    //Self_URL
//                    String selfServerUrl = mapPolylineList.get(0).getInfo().getUrl();
//                    String urlTopass = makeURLForSelf(selfServerUrl, sourceLatitude, sourceLongitude, destinationLatitude, destinationLongitude);
//                    callSelfDirection(urlTopass, linePosition, modify);
//                    Log.e("SelfAPIURL", "-" + urlTopass);
//                }
//            }
//        }
//    }
//
//    private void callPolylineAterFail(int linePosition, ArrayList<MapPriority> modify) {
//        int updatePosition = linePosition + 1;
//        if (updatePosition >= modify.size()) {
//            System.out.println("Position is greater than the list size.");
//        } else {
//            String mapName = modify.get(updatePosition).getMapName();
//            if (mapName.equalsIgnoreCase("GOOGLE")) {
//                String google_key = Preferences.get(mContext, Preferences.KEY_GOOGLE_MAP_KEY);
//                String urlTopass = makeURL(google_key, sourceLatitude, sourceLongitude, destinationLatitude, destinationLongitude);
//                callGoogleDirection(urlTopass, updatePosition, modify);
//                Log.e("GoogleAPIURL", "-" + urlTopass);
//            } else if (mapName.equalsIgnoreCase("OPENSTREET")) {
//                callApiOpenStreetPolyline(updatePosition, modify);
//            } else if (mapName.equalsIgnoreCase("SELFSERVER")) {
//                //Self_URL
//                String selfServerUrl = modify.get(updatePosition).getInfo().getUrl();
//                String urlTopass = makeURLForSelf(selfServerUrl, sourceLatitude, sourceLongitude, destinationLatitude, destinationLongitude);
//                callSelfDirection(urlTopass, updatePosition, modify);
//                Log.e("SelfAPIURL", "-" + urlTopass);
//            }
//        }
//    }
//
//    private void openWhereToBotoomSheet() {
//        try {
//            no_regionDriver_info_layout.setVisibility(View.GONE);
//            isPickUp = false;
//            isBottomSheetSlide = true;
//            behaviorInitial.setState(BottomSheetBehavior.STATE_EXPANDED);
//            editTextSearchDestInitial.setText("");
//
//            new Handler().post(new Runnable() {
//                @Override
//                public void run() {
//                    Log.e("AmanRajhans", "llWhereTo");
//                    topBehaviour.setPeekHeight((int) topBarAnimation.getMeasuredHeight());
//                    topBarAnimation.requestLayout();
//                }
//            });
//        } catch (Exception e12) {
//            e12.printStackTrace();
//        }
//    }
//
//    public void whereToInitialScreen() {
//        //amnchange
//        fromDriver = false;
//        appliedPromo = 0;
//        whereToLayout.setVisibility(View.VISIBLE);
//        menuImgView.setVisibility(View.VISIBLE);
//        txt_main_heading.setVisibility(View.VISIBLE);
//        relativeFindDriver.setVisibility(View.GONE);
//        no_regionDriver_info_layout.setVisibility(View.GONE);
//        rr_blur_toolbar.setVisibility(View.VISIBLE);
//
//        if (pathToDropLocationPolyline != null) {
//            pathToDropLocationPolyline.remove();
//        }
//        clearCustomerMarkers();
//        mMap.clear();
//
//        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
//            // TODO: Consider calling
//            //    ActivityCompat#requestPermissions
//            // here to request the missing permissions, and then overriding
//            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
//            //                                          int[] grantResults)
//            // to handle the case where the user grants the permission. See the documentation
//            // for ActivityCompat#requestPermissions for more details.
//            return;
//        }
//        mMap.setMyLocationEnabled(true);
//
//        if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
//            currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
//            currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
//        }
//        LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
//        mMap.moveCamera(CameraUpdateFactory.newLatLng(currentLocation));
//        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f), 800, null);
//
//        /*new Handler().postDelayed(new Runnable() {
//            @Override
//            public void run() {
//                if (pathToDropLocationPolyline != null) {
//                    pathToDropLocationPolyline.remove();
//                }
//                mMap.clear();
//                clearCustomerMarkers();
//                mMap.setMyLocationEnabled(true);
//
//                if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
//                    currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
//                    currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
//                }
//                LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
//                mMap.moveCamera(CameraUpdateFactory.newLatLng(currentLocation));
//                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 14.0f), 800, null);
//            }
//        },800);*/
//
//    }
//
//    // Open Place Picket Layout
//    public void openPlacePicker() {
//        showLocation(false);
//        whereToLayout.setVisibility(View.GONE);
//        menuImgView.setVisibility(View.GONE);
//        txt_main_heading.setVisibility(View.GONE);
//        llPlacePickerMain.setVisibility(View.VISIBLE);
//
//        if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
//            currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
//            currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
//        }
//        LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
//        if (isPickUp) {
//            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16));
//            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 17.0f), 800, null);
//            markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_source));
//            btnConfirmDestinationOnSetOnMap.setText(getString(R.string.confirm_location));
//            btnConfirmNoRegionOnSetOnMap.setText(getString(R.string.confirm_location));
//        } else {
//            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 18));
//            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 15.0f), 800, null);
//
//            markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_destination));
//            btnConfirmDestinationOnSetOnMap.setText(getString(R.string.confirm_destination));
//            btnConfirmNoRegionOnSetOnMap.setText(getString(R.string.confirm_destination));
//
//        }
//    }
//
//    public void setOnMapSourceClick() {
//        Log.e("MapPadding", "4");
//        mMap.setPadding(0, 0, 0, 0);
//
//        if (pathToDropLocationPolyline != null) {
//            pathToDropLocationPolyline.remove();
//        }
//        clearCustomerMarkers();
//        isFromMarkerClick = false;
//        imgCurrentLocation.setVisibility(View.GONE);
//        google_logo.setVisibility(View.GONE);
//        rr_blur_toolbar.setVisibility(View.GONE);
//        manageState = ApiResponseFlags.OPEN_PLACE_SOURCE;
//        ; // Open Set on Map click on source
//        Utils.hideKeyboard(HomeActivity.this);
//        isPickUp = true;
//        openPlacePicker();
//    }
//
//    public void setOnMapDestinationClick() {
//        Log.e("MapPadding", "5");
//        mMap.setPadding(0, 0, 0, 0);
//
//
//        if (pathToDropLocationPolyline != null) {
//            pathToDropLocationPolyline.remove();
//        }
//        clearCustomerMarkers();
//        isFromMarkerClick = false;
//        //drawerLayout.setFitsSystemWindows(false);
//        imgCurrentLocation.setVisibility(View.GONE);
//        google_logo.setVisibility(View.GONE);
//        rr_blur_toolbar.setVisibility(View.GONE);
//        manageState = ApiResponseFlags.OPEN_PLACE_DEST; // Open Set on Map click on destination
//        Utils.hideKeyboard(HomeActivity.this);
//        isPickUp = false;
//        openPlacePicker();
//    }
//
//    @Override
//    public void onMapReady(GoogleMap googleMap) {
//        mMap = googleMap;
//        Log.e("screenHeight==", screenHeight + "");
//        int padding = (int) (screenHeight / 100.0f) * 42;
//        mMap.setPadding(0, 0, 0, padding);
//        mMap.setOnMarkerClickListener(this);
//
//        // Add a marker in Sydney and move the camera
//        mMap.getUiSettings().setMapToolbarEnabled(false);
//
//        if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
//            currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
//            currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
//        }
//        LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
//
//        clearCurrentLocationMarker();
//        //addCurrentLocationList(addCurrentLocationMarker(mMap,currentLocation));
//
//        mMap.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style));
//        //mMap.moveCamera(CameraUpdateFactory.newLatLng(currentLocation));
//
//        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f), 900, null);
//
//        mMap.getUiSettings().setMyLocationButtonEnabled(false);
//        mMap.getUiSettings().setCompassEnabled(false);
//        mMap.getUiSettings().setRotateGesturesEnabled(false);
//
//        mMap.getUiSettings().setScrollGesturesEnabled(false);
//        mMap.getUiSettings().setScrollGesturesEnabledDuringRotateOrZoom(false);
//
//        Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, currentLatitude + "");
//        Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, currentLongitude + "");
//        callGetSetting();
//        callApiWhereToNearMe();
//
//
//        new Handler().postDelayed(new Runnable() {
//            @Override
//            public void run() {
//                updateTabAddress();
//            }
//        }, 500);
//
//
//        new MapStateListener(mMap, mapTouchFragment, this) {
//            @Override
//            public void onMapTouched() {
//
//            }
//
//            @Override
//            public void onMapReleased() {
//                // Map released
//            }
//
//            @Override
//            public void onMapUnsettled() {
//                // Map unsettled
//            }
//
//            @Override
//            public void onMapSettled() {
//                // Map settled
//
//                float dis = Utils.distanceFrom_in_Km(currentLatitude, currentLongitude, mMap.getCameraPosition().target.latitude, mMap.getCameraPosition().target.longitude);
//                Log.e("cameramoveeee", "testset" + dis);
//                if (dis > 200) {
//                    // imgCurrentLocation.setVisibility(View.VISIBLE);
//                } else {
//                    //  imgCurrentLocation.setVisibility(View.INVISIBLE);
//                }
//            }
//        };
//
//        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
//            return;
//        }
//        mMap.setMyLocationEnabled(true);
//
//        mMap.setOnCameraMoveListener(new GoogleMap.OnCameraMoveListener() {
//            @Override
//            public void onCameraMove() {
//                if (llPlacePickerMain.getVisibility() == View.VISIBLE) {
//                    markerSadowImageView.setVisibility(View.VISIBLE);
//                }
//            }
//        });
//
//        mMap.setOnCameraMoveListener(new GoogleMap.OnCameraMoveListener() {
//            @Override
//            public void onCameraMove() {
//                int zoomLevel = (int) mMap.getCameraPosition().zoom;
//                if (previousZoomLevel != (int) mMap.getCameraPosition().zoom) {
//                    mMap.getUiSettings().setScrollGesturesEnabled(false);
//                    mMap.getUiSettings().setScrollGesturesEnabledDuringRotateOrZoom(false);
//                }
//                previousZoomLevel = (int) mMap.getCameraPosition().zoom;
//            }
//        });
//
//        mMap.setOnCameraIdleListener(new GoogleMap.OnCameraIdleListener() {
//            @Override
//            public void onCameraIdle() {
//                mMap.getUiSettings().setScrollGesturesEnabled(true);
//                mMap.getUiSettings().setScrollGesturesEnabledDuringRotateOrZoom(true);
//
//                int zoomLevel = (int) mMap.getCameraPosition().zoom;
//                Log.e("shubham-zoomLevel-onCameraIdle", zoomLevel + "");
//
//                if (mDriverList != null && mDriverList.size() > 0) {
//
//                    if (relativeFindDriver.getVisibility() == View.VISIBLE &&
//                            vehiclesRegionAdapter != null && vehiclesRegionAdapter.getSelectedRegion() != null) {
//                        for (int i = 0; i < mDriverList.size(); i++) {
//                            if (mDriverList.get(i).getMarker() != null) {
//                                mDriverList.get(i).getMarker().setVisible(false);
//                                mDriverList.get(i).getMarker().setAlpha(0);
//                                mDriverList.get(i).setMarker(addCarMarkerAndGet(new LatLng(mDriverList.get(i).getLatitude(),
//                                        mDriverList.get(i).getLongitude())));
//                                if (Objects.equals(vehiclesRegionAdapter.getSelectedRegion().getVehicleType(), mDriverList.get(i).getVehicleType())) {
//                                    ZoomIcon.setIconAsPerZoomLevelCategory("1", mContext, zoomLevel, mDriverList.get(i), pastLatLngRide, newLatLngRide);
//                                } else {
//                                    mDriverList.get(i).getMarker().setVisible(false);
//                                    mDriverList.get(i).getMarker().setAlpha(0);
//                                }
//                            }
//                        }
//                    } else {
//                        Log.e("mDriverList--", mDriverList.size() + "");
//                        if (mDriverList != null) {
//                            for (int i = 0; i < mDriverList.size(); i++) {
//                                if (mDriverList.get(i).getMarker() != null) {
////                                    mDriverList.get(i).getMarker().setVisible(false);
////                                    mDriverList.get(i).setMarker(addCarMarkerAndGet(new LatLng(mDriverList.get(i).getLatitude(),
////                                            mDriverList.get(i).getLongitude())));
//                                    ZoomIcon.setIconAsPerZoomLevel(mContext, zoomLevel, mDriverList.get(i), pastLatLngRide, newLatLngRide);
//                                }
//                            }
//                        }
//                    }
//                }
//
//                if (llPlacePickerMain.getVisibility() == View.VISIBLE) {
//                    markerSadowImageView.setVisibility(View.GONE);
//                    LatLng latLng = mMap.getCameraPosition().target;
//
//                    callGetCityApiOnSetOnMap(latLng.latitude, latLng.longitude);
//                    // Utils.vibration(mContext);
//                }
//            }
//        });
//
//        if (getIntent().getBooleanExtra("isFromBookAgain", false)) {
//            openFindADriverScreen("BOOK_AGAIN");
//        }
//    }
//
//
//    private void setMarkerBounce(final Marker marker) {
//        final Handler handler = new Handler();
//        final long startTime = SystemClock.uptimeMillis();
//        final long duration = 2000;
//        final Interpolator interpolator = new BounceInterpolator();
//        handler.post(new Runnable() {
//            @Override
//            public void run() {
//                long elapsed = SystemClock.uptimeMillis() - startTime;
//                float t = Math.max(1 - interpolator.getInterpolation((float) elapsed / duration), 0);
//                marker.setAnchor(0.5f, 1.0f + t);
//
//                if (t > 0.0) {
//                    handler.postDelayed(this, 16);
//                } else {
//                    setMarkerBounce(marker);
//                }
//            }
//        });
//    }
//
//    Timer findDriverETATimer;
//    TimerTask findDriverETATimerTaskETA;
//
//    public void findDriverETATimerStart() {
//        //  cancelFindDriverETATime();
//        try {
//            findDriverETATimer = new Timer();
//            findDriverETATimerTaskETA = new TimerTask() {
//                @Override
//                public void run() {
//                    try {
//                        if (rideTime.equals("")) {
//                            runOnUiThread(new Runnable() {
//                                @Override
//                                public void run() {
//                                    callApiWhereToDriverLookUpLoop();
//                                }
//                            });
//                        } else {
//                            if (llPlacePickerMain.getVisibility() != View.VISIBLE) {
//                                callGetDriverLookUpLoop();
//                            }
//                        }
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
//                }
//            };
//            findDriverETATimer.scheduleAtFixedRate(findDriverETATimerTaskETA, 10000, 10000);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    public void cancelFindDriverETATime() {
//        try {
//            if (findDriverETATimerTaskETA != null) {
//                findDriverETATimerTaskETA.cancel();
//                findDriverETATimerTaskETA = null;
//            }
//            if (findDriverETATimer != null) {
//                findDriverETATimer.cancel();
//                findDriverETATimer.purge();
//                findDriverETATimer = null;
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        cancelDriveStatusETATime();
//    }
//
//
//    private final Marker addCarMarkerAndGet(LatLng latLng) {
//        BitmapDescriptor var10000 = BitmapDescriptorFactory.fromBitmap(MapUtils.INSTANCE.getCarBitmap((Context) this));
//        Intrinsics.checkNotNullExpressionValue(var10000, "BitmapDescriptorFactory.…Utils.getCarBitmap(this))");
//        BitmapDescriptor bitmapDescriptor = var10000;
//        GoogleMap var3 = this.mMap;
//        if (var3 == null) {
//            Intrinsics.throwUninitializedPropertyAccessException("googleMap");
//        }
//
//        return var3.addMarker((new MarkerOptions()).position(latLng).flat(true).icon(bitmapDescriptor));
//    }
//
//    private void updateBusLocation(String type, final LatLng pastLatLng, final LatLng newLatLng, final Marker marker) {
//        tvLogs.append("Type---" + type);
//        float[] dist = new float[1];
//        Location.distanceBetween(pastLatLng.latitude, pastLatLng.longitude, newLatLng.latitude, newLatLng.longitude, dist);
//        if ((dist[0] < 50)) {
//            return;
//        }
//        Log.d("MAPS", "Distance" + dist[0]);
//        ValueAnimator valueAnimator = AnimationCarUtils.INSTANCE.carAnimator();
//        valueAnimator.addUpdateListener((ValueAnimator.AnimatorUpdateListener) (new ValueAnimator.AnimatorUpdateListener() {
//            public final void onAnimationUpdate(ValueAnimator va) {
//                if (newLatLng != null && pastLatLng != null) {
//                    float multiplier = va.getAnimatedFraction();
//                    LatLng nextLocation = new LatLng((double) multiplier * newLatLng.latitude + (1 - multiplier) * pastLatLng.latitude, multiplier * newLatLng.longitude + (1 - multiplier) * pastLatLng.longitude);
//                    marker.setPosition(nextLocation);
//                    float rotation = ZoomIcon.getRotation(pastLatLng, nextLocation);
//                    if (!Float.isNaN(rotation)) {
//                        marker.setRotation(rotation);
//                    }
//                    marker.setAnchor(0.5F, 0.5F);
//                    marker.showInfoWindow();
//                }
//            }
//        }));
//        valueAnimator.start();
//
//    }
//
//
//    public void setProfileData() {
//        String userName = Preferences.get(HomeActivity.this, Preferences.USER_NAME);
//        String userImage = Preferences.get(HomeActivity.this, Preferences.USER_IMAGE);
//
//        if (!TextUtils.isEmpty(userName)) {
//            if (txt_TextUserName != null) {
//                txt_TextUserName.setVisibility(View.VISIBLE);
//                txt_TextUserName.setText(userName);
//            }
//        } else {
//            txt_TextUserName.setVisibility(View.GONE);
//        }
//        if (!"".equalsIgnoreCase(userImage) && userImage != null) {
//            Picasso.get()
//                    .load(userImage)
//                    .error(R.drawable.ic_driver)
//                    .placeholder(R.drawable.ic_driver)
//                    .into(RIUserImage);
//        } else {
//            RIUserImage.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_driver));
//        }
//    }
//
//
//    @Override
//    protected void onResume() {
//        super.onResume();
//        showLocation(false);
//        Preferences.get(mContext, Preferences.KEY_Reverse_SEQUANCE);
//        filterReverseGeoCodeData(true, false);
//        getWalletBalance();
//        setProfileData();
//    }
//
//    public void callFetchAddress(String type) {
//        Log.e("testestest", type);
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("latitude", Preferences.get(mContext, Preferences.KEY_LATITUDE));
//                params.put("longitude", Preferences.get(mContext, Preferences.KEY_LONGITUDE));
//                new HomeUtil().putDefaultParams(params);
//                Log.i("CallFetchAddeess-Req", "" + new JSONObject(params));
//
//                Call<FetchAddress> resultCall = apiInterface.fetchUserAddressNew(params);
//                resultCall.enqueue(new Callback<FetchAddress>() {
//                    @Override
//                    public void onResponse(Call<FetchAddress> call, Response<FetchAddress> response) {
//                        try {
//                            Log.i("CallFetchAddeess-Res", "" + response.body().toString());
//                            if (response.body().getFlag() == 401 || response.body().getFlag() == 101) {
//                                logoutUser();
//                            } else {
//                                if (response.body().getFlag() == 200) {
//
//                                    SimpleDateFormat timeStampFormat = new SimpleDateFormat("dd/MM/yyyy");
//                                    Date myDate = new Date();
//                                    String currentDate = timeStampFormat.format(myDate);
//                                    Preferences.save(mContext, Preferences.KEY_LAST_SYNC_DATE, currentDate);
//                                    Log.d("rajuuuuu", currentDate);
//
//
//                                    // Clear home tab list
//                                    homeTabListModel.clear();
//                                    Preferences.save(mContext, Preferences.KEY_HOME_TAB_LIST, "");
//                                    setupRecentLocationOnHome(response.body().getData().getSavedAddress(), response.body().getData().getRecent());
//                                } else if (response.body().getFlag() == 401) {
//                                    logoutUser();
//                                } else if (response.body().getFlag() == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
//
//                                    if (!isDialodShow()) {
//                                        somethingWentWrongDialog();
//                                    }
//
//                                } else {
//                                    callHomeTabList();
//                                }
//                            }
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<FetchAddress> call, Throwable t) {
//                        t.printStackTrace();
//                        if (!isDialodShow()) {
//                            somethingWentWrongDialog();
//                        }
//
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//
//    public void setupRecentLocationOnHome(List<SavedAddress> mSavedAddress, List<Recent> mRecentUsed) {
//        ArrayList<Datum> mHomeRecentArray = new ArrayList<>();
//
//        if (mSavedAddress.size() > 0) {
//            Datum mSavedAddressModel = new Datum();
//            mSavedAddressModel.setTypeId(-2);
//            mSavedAddressModel.setTypeName(getString(R.string.saved));
//            ArrayList<com.inride.client.domain.models.hometab.List> mHomeList = new ArrayList<>();
//
//            for (int i = 0; i < mSavedAddress.size(); i++) {
//                com.inride.client.domain.models.hometab.List mList = new com.inride.client.domain.models.hometab.List();
//                mList.setAddressDes(mSavedAddress.get(i).getInstr());
//                mList.setAddressName(mSavedAddress.get(i).getAddr());
//                mList.setLatitude(mSavedAddress.get(i).getLat());
//                mList.setLongitude(mSavedAddress.get(i).getLng());
//                mList.setAddressID(mSavedAddress.get(i).getId());
//                mList.setFavorite(true);
//                mHomeList.add(mList);
//            }
//            mSavedAddressModel.setList(mHomeList);
//            homeTabListModel.add(0, mSavedAddressModel);
//
//        }
//
//        if (mRecentUsed.size() > 0) {
//            Datum recentSearchModel = new Datum();
//            recentSearchModel.setTypeId(-1);
//            recentSearchModel.setTypeName(getString(R.string.recent));
//
//            ArrayList<com.inride.client.domain.models.hometab.List> mHomeList = new ArrayList<>();
//            for (int i = 0; i < mRecentUsed.size(); i++) {
//                com.inride.client.domain.models.hometab.List mList = new com.inride.client.domain.models.hometab.List();
//                mList.setAddressDes(mRecentUsed.get(i).getInstr());
//                mList.setAddressName(mRecentUsed.get(i).getAddr());
//                mList.setLatitude(mRecentUsed.get(i).getLat());
//                mList.setLongitude(mRecentUsed.get(i).getLng());
//                mList.setAddressID(mRecentUsed.get(i).getId());
//                mHomeList.add(mList);
//            }
//
//            recentSearchModel.setList(mHomeList);
//            if (mSavedAddress.size() == 0) {
//                homeTabListModel.add(0, recentSearchModel);
//            } else {
//                homeTabListModel.add(1, recentSearchModel);
//            }
//
//        }
//        callHomeTabList();
//
//    }
//
//    public void callHomeTabList() {
//        shimmer_view_home.startShimmer();
//        shimmer_view_home.setVisibility(View.VISIBLE);
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("latitude", Preferences.get(mContext, Preferences.KEY_LATITUDE));
//                params.put("longitude", Preferences.get(mContext, Preferences.KEY_LONGITUDE));
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-Prams", "" + new JSONObject(params));
//
//                Call<HomeTabListModel> resultCall = apiInterface.callHomeTabListCallback(params);
//                resultCall.enqueue(new Callback<HomeTabListModel>() {
//                    @Override
//                    public void onResponse(Call<HomeTabListModel> call, Response<HomeTabListModel> response) {
//                        try {
//                            if (response.code() == 401 || response.code() == 401) {
//                                logoutUser();
//                            } else {
//                                if (response.body().getFlag() == 200) {
//                                    // Add home tab list
//                                    shimmer_view_home.stopShimmer();
//                                    shimmer_view_home.setVisibility(View.GONE);
//                                    homeTabListModel.addAll(response.body().getData());
//
//                                    if (homeTabListModel != null && homeTabListModel.size() > 0) {
//                                        for (int i = 0; i < homeTabListModel.size(); i++) {
//                                            List<com.inride.client.domain.models.hometab.List> mHomeTabInside = homeTabListModel.get(i).getList();
//                                            com.inride.client.domain.models.hometab.List mTabList = new com.inride.client.domain.models.hometab.List();
//                                            mTabList.setAddressName(getString(R.string.current_location));
//                                            mTabList.setAddressDes("Set your current location");
//                                            mHomeTabInside.add(0, mTabList);
//
//                                            com.inride.client.domain.models.hometab.List mTabList1 = new com.inride.client.domain.models.hometab.List();
//                                            mTabList1.setAddressName("Set On Map");
//                                            mTabList1.setAddressDes("Set location on map");
//                                            mHomeTabInside.add(1, mTabList1);
//
////                                            for (int j=0;j<homeTabListModel.get(i).getList().size();j++){
////                                                homeTabListModel.get(i).setList(homeTabListModel.get(i).getList());
////                                            }
//                                        }
//                                    }
//                                    Gson gson = new GsonBuilder().create();
//                                    String myJson = gson.toJson(homeTabListModel);
//                                    Preferences.save(mContext, Preferences.KEY_HOME_TAB_LIST, myJson);
//
//                                    // tabLayout.setupWithViewPager(viewPager);
//                                    viewPagerAdapter = new ViewPager2Adapter(mContext, getSupportFragmentManager(),
//                                            FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
//                                            homeTabListModel.size(), homeTabListModel, "1", getLifecycle());
//
//                                    for (int i = 0; i < viewPagerAdapter.getItemCount(); i++) {
//                                        tabLayout.addTab(tabLayout.newTab().setText(homeTabListModel.get(i).getTypeName()));
//                                    }
//
//                                    tabLayout.setTabGravity(TabLayout.GRAVITY_FILL);
//                                    viewPager.setAdapter(viewPagerAdapter);
//
//                                    viewPagerAdapterInside = new ViewPager2Adapter(mContext, getSupportFragmentManager(),
//                                            FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
//                                            homeTabListModel.size(), homeTabListModel, "2", getLifecycle());
//
//                                    for (int i = 0; i < viewPagerAdapterInside.getItemCount(); i++) {
//                                        tabsInside.addTab(tabsInside.newTab().setText(homeTabListModel.get(i).getTypeName()));
//                                    }
//                                    tabsInside.setTabGravity(TabLayout.GRAVITY_FILL);
//                                    viewPagerInside.setAdapter(viewPagerAdapterInside);
//
//
//                                } else if (response.body().getFlag() == 401) {
//                                    logoutUser();
//                                } else if (response.body().getFlag() == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
//
//                                    if (!isDialodShow()) {
//                                        somethingWentWrongDialog();
//                                    }
//
//                                }
//                            }
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<HomeTabListModel> call, Throwable t) {
//                        t.printStackTrace();
//                        if (!isDialodShow()) {
//                            somethingWentWrongDialog();
//                        }
//
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    public void callGetSetting() {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//                HashMap<String, String> params = new HashMap<>();
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("latitude", Preferences.get(mContext, Preferences.KEY_LATITUDE));
//                params.put("longitude", Preferences.get(mContext, Preferences.KEY_LONGITUDE));
//                new HomeUtil().putDefaultParams(params);
//                Log.i("callGetSetting-params", "" + new JSONObject(params));
//
//                Call<SettingResponse> resultCall = apiInterface.getSettingCallback(params);
//                resultCall.enqueue(new Callback<SettingResponse>() {
//                    @Override
//                    public void onResponse(Call<SettingResponse> call, Response<SettingResponse> response) {
//                        try {
//                            if (response.body().getFlag() == 200) {
//
//                                Gson gson2 = new Gson();
//                                if (Preferences.get(mContext, Preferences.ENCRYPTION_URLS).contains("get_settings")) {
//                                    String decryptedData = EncryptionUtils.decrypt(response.body().getEncryptData());
//                                    Data settingResponse = gson2.fromJson(decryptedData, Data.class);
//                                    Log.e("EVIPP===", decryptedData + "");
//                                    //decryptedDataGetCurrentUserStatus(mDataResponse);
//                                    response.body().setData(settingResponse);
//                                }
//
//
//                                Preferences.save(mContext, Preferences.KEY_GOOGLE_MAP_KEY, response.body().getData().getMapKey());
//
//
//                                Gson g_son = new GsonBuilder().create();
//                                String myJson = g_son.toJson(response.body());
//                                Log.i("RegionCarResponse", "" + myJson);
////amanmenu
//                                newMenu.clear();
//                                mUserMenu = response.body().getData().getSideMenus();
//                                regionImages = response.body().getData().getRegionImages();
//
//                                Log.i("RegionCarResponse", "" + mUserMenu.size() + "");
//
//                                String last_message = "";
//                                String un_read_message_count = "";
//                                if (response.body().getData().getLast_message() != null) {
//                                    last_message = response.body().getData().getLast_message();
//                                }
//                                if (response.body().getData().getUn_read_message_count() != null) {
//                                    un_read_message_count = response.body().getData().getUn_read_message_count();
//                                }
//
//                                Preferences.save(mContext, Preferences.LAST_MESSAGE, last_message);
//
//
//                                if (mUserMenu != null && mUserMenu.size() > 0) {
//                                    for (int i = 0; i < mUserMenu.size(); i++) {
//                                        String menuTag = mUserMenu.get(i).getTag();
//                                        if (!menuTag.equals("call_support")) {
//                                            newMenu.add(mUserMenu.get(i));
//                                        }
//                                        newMenu.get(i).setNotificationShow(false);
//                                        if (menuTag.equals("tickets")) {
//                                            if (!un_read_message_count.equalsIgnoreCase("") && !un_read_message_count.equalsIgnoreCase("0")) {
//                                                newMenu.get(i).setNotificationShow(true);
//                                            }
//                                        }
//                                    }
//                                    MenuListAdapter menuListAdapter = new MenuListAdapter(newMenu, mContext, drawerLayout);
//                                    recyclerMenuList.setAdapter(menuListAdapter);
//                                }
//                                Preferences.save(mContext, Preferences.CURRENCY, response.body().getData().getCityData().getCurrency());
//                                Preferences.save(mContext, Preferences.SharingUrl, response.body().getData().getSharingUrl());
//
//                                Gson gson = new Gson();
//                                String bidMessage = gson.toJson(response.body().getData().getBiddingText());
//                                Preferences.save(mContext, Preferences.BID_MESAGE, bidMessage);
//                                String cancellationReason = gson.toJson(response.body().getData().getCancellation());
//                                Preferences.save(mContext, Preferences.CANCELATION_REASON, cancellationReason);
//
//
//                                regionHourlyRate = (ArrayList<CityHourlyRate>) response.body().getData().getCityHourlyRateList();
//                                Gson gsonList = new GsonBuilder().create();
//                                String hourlyRateList = gsonList.toJson(response.body().getData().getCityHourlyRateList());
//                                Preferences.save(mContext, Preferences.HOURLY_LIST, hourlyRateList);
//
//
//                                if (response.body().getData().getCityData() != null) {
//                                    Preferences.save(mContext, Preferences.CusetomerSupportNumber, response.body().getData().getCityData().getCustomer_support_number());
//                                    Preferences.save(mContext, Preferences.Support_Chat, response.body().getData().getCityData().getWhatApp_chat_number());
//                                    try {
//                                        JSONObject jObj = new JSONObject(response.body().getData().getCityData().getSocial_links());
//                                        String support_email = jObj.getString("support_email");
//                                        Preferences.save(mContext, Preferences.Support_Email, support_email);
//                                    } catch (Exception e) {
//                                        e.printStackTrace();
//                                    }
//                                }
//
//                            } else if (response.body().getFlag() == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                    response.body().getFlag() == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()) {
//
//                                com.inride.client.core.util.Utils.logoutUser(mContext, HomeActivity.this);
//                            } else if (response.body().getFlag() == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
//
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
//                    public void onFailure(Call<SettingResponse> call, Throwable t) {
//                        t.printStackTrace();
//                        if (!isDialodShow()) {
//                            somethingWentWrongDialog();
//                        }
//
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//
//    }
//
//    private void callGoogleMapAutoCompleteApi(String searchKey, String sourceType) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                String lat = Preferences.get(this, Preferences.KEY_LATITUDE);
//                String longt = Preferences.get(this, Preferences.KEY_LONGITUDE);
//                String langugage = Preferences.get(this, Preferences.KEY_LANGUAGE);
//                String googleMapKey = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY);
//                ApiInterface apiInterface = ApiClient.getGoogleMapClient().create(ApiInterface.class);
//
//                String location = lat + "," + longt;
//                String local = LocaleHelper.getLanguage(MyApplication.getInstance());
//
//                Call<JsonObject> resultCall = apiInterface.getAutoCompleteApi(searchKey, location, "100", langugage, googleMapKey, local);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//                            JSONObject mObj = new JSONObject(response.body().toString());
//                            Gson g_son = new GsonBuilder().create();
//                            String myJson = g_son.toJson(mObj.toString());
//                            Log.i("SearchResponse", "" + myJson);
//                            PlacesAutocompleteResponse placesAutocompleteResponse =
//                                    new GsonBuilder().create().fromJson(mObj.toString(), PlacesAutocompleteResponse.class);
//
//                            GoogleMapAutocompleteAdapter googleMapAutocompleteAdapter = new GoogleMapAutocompleteAdapter(mContext,
//                                    (ArrayList<Prediction>) placesAutocompleteResponse.getPredictions(), sourceType);
//                            recyclerAutoCompleteSearch.setAdapter(googleMapAutocompleteAdapter);
//
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        t.printStackTrace();
//
//                        if (!isDialodShow()) {
//                            somethingWentWrongDialog();
//                        }
//                        // Toast.makeText(mContext,   getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
//
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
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
//                }
//            });
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    public void setSourceTextFromAdapter(String source, String sourceType) {
//        if (sourceType.equals("source")) {
//            //Preferences.save(mContext,Preferences.KEY_CURRENT_LOCATION,source);
//            Log.e("setLocation", "3");
//            editTextSearchInitial.setText(source);
//
//            Log.e("", "3");
//            editTextSearchDestInitial.requestFocus();
//        } else {
//            editTextSearchDestInitial.setText(source);
//            Utils.hideKeyboard(HomeActivity.this);
//            //       behaviorInitial.setState(BottomSheetBehavior.STATE_COLLAPSED);
//        }
//    }
//
//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
//        Log.e("resultCode", resultCode + "==" + requestCode);
//        super.onActivityResult(requestCode, resultCode, data);
//        if (resultCode == RESULT_OK && requestCode == 2022) {
//            Double latitude = data.getDoubleExtra("sourceLatitude", Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE)));
//            Double longitude = data.getDoubleExtra("sourceLongitude", Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE)));
//            String fullAddress = data.getStringExtra("fullAddress");
//
//            Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, latitude + "");
//            Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, longitude + "");
//            Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, fullAddress + "");
//            Log.e("setLocation", "4");
//            editTextSearchInitial.setText(fullAddress);
//            editTextSearchDestInitial.requestFocus();
//
//        } else if (resultCode != 0 && requestCode == 1001) {
//            tvNoRegionTitle.setText(data.getStringExtra("msg"));
//            llNoRegionFound.setVisibility(View.VISIBLE);
//            llNoRegionFound.postDelayed(new Runnable() {
//                public void run() {
//                    llNoRegionFound.setVisibility(View.GONE);
//                }
//            }, 3000);
//        } else if (resultCode != 0 && requestCode == 1011) {
//            paymentPrereference = data.getStringExtra("paymentPreference");
//            Preferences.save(mContext, Preferences.KEY_PAYMENT_PREFERENCE, paymentPrereference);
//            if (paymentPrereference.equals("1")) {
//                textViewPaymentModeValueConfirm.setText(getString(R.string.cash_payment));
//            } else {
//                textViewPaymentModeValueConfirm.setText(getString(R.string.wallet_payment));
//            }
//        }
//    }
//
//    @Override
//    public void onBackPressed() {
//
//        if (isOfferFareShow) {
//            //dialogOffer.dismiss();
//            if (bottomSheetDialog != null) {
//                bottomSheetDialog.dismiss();
//
//            }
//            isOfferFareShow = false;
//        }
//        if (relativeFindDriver.getVisibility() == View.VISIBLE) {
//            isFromDriver = false;
//            clearCustomerMarkers();
//
//            rideTime = "";
//            rideDistance = "";
//            // For avoiding double car image for single location
//            if (mDriverList != null && mDriverList.size() > 0) {
//                mDriverList.clear();
//            }
//
//            whereToInitialScreen();
//            behaviorInitial.setState(BottomSheetBehavior.STATE_COLLAPSED);
//            Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, currentLatitude + "");
//            Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, currentLongitude + "");
//            //callCurrentLocation();
//            //callCurrentLocationFromSelfServer();
//            filterReverseGeoCodeData(false, false);
//
//        } else {
//            isBackButtonPress = true;
//            new Handler().postDelayed(new Runnable() {
//                @Override
//                public void run() {
//                    isBackPress = false;
//                    isBackButtonPress = false;
//                }
//            }, 300);
//            Utils.hideKeyboard(HomeActivity.this);
//            editTextSearchDestInitial.clearFocus();
//
//            if (llPlacePickerMain.getVisibility() == View.VISIBLE) {
//                imgCurrentLocation.setVisibility(View.GONE);
//                google_logo.setVisibility(View.GONE);
//
//                int padding = (int) (screenHeight / 100.0f) * 40;
//                mMap.setPadding(0, 0, 0, padding);
//
//            } else {
//                imgCurrentLocation.setVisibility(View.VISIBLE);
//                google_logo.setVisibility(View.VISIBLE);
//            }
//
//            Log.e("editTextSearchDestInitial3 KeyboardFocus", "clear");
//            if (behaviorInitial.getState() == BottomSheetBehavior.STATE_EXPANDED || topBehaviour.getState() == TopSheetBehavior.STATE_EXPANDED) {
//                backFromSearchToInitial();
//            } else {
//                super.onBackPressed();
//            }
//        }
//    }
//
//
//    private void filterReverseGeoCodeData(boolean fromOnResume, boolean isFromSetOnMap) {
//        if (isFromSetOnMap) {
//            shimmer_view_dialog.setVisibility(View.VISIBLE);
//        }
//        Gson gson = new Gson();
//        String geoCodeSequenceData = Preferences.get(mContext, Preferences.KEY_Reverse_SEQUANCE);
//        if (!geoCodeSequenceData.equalsIgnoreCase("")) {
//            Type reversePriorityListType = new TypeToken<ArrayList<ReverseApiPriority>>() {
//            }.getType();
//            // ArrayList<ReverseApiPriority> mapPolylineList = gson.fromJson(geoCodeSequenceData, reversePriorityListType);
//            ArrayList<ReverseApiPriority> modify = gson.fromJson(geoCodeSequenceData, reversePriorityListType);
//
//            int linePosition = 0;
//            if (modify.size() > 0) {
//                String mapName = modify.get(0).getMapName();
//                if (mapName.equalsIgnoreCase("OPENSTREET")) {
//                    Log.e("GeoCodeAPI", "OPENSTREET");
//                    callApiOpenStreetGeoCode(linePosition, fromOnResume, modify, isFromSetOnMap);
//                } else if (mapName.equalsIgnoreCase("GOOGLE")) {
//                    Log.e("GeoCodeAPI", "GoogleAPI-Home");
//                    callGoogleGeoCodeApi(linePosition, fromOnResume, modify, isFromSetOnMap);
//                } else if (mapName.equalsIgnoreCase("SELFSERVER")) {
//                    callApiOpenStreetGeoCodeSelfServer(linePosition, fromOnResume, modify, isFromSetOnMap);
//                    Log.e("GeoCodeAPI", "SELFAPI");
//                }
//            }
//        }
//    }
//
//    private void callGoogleGeoCodeApi(int position, boolean isFromResume, ArrayList<ReverseApiPriority> modify, boolean isFromSetOnMap) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                String lat = "";
//                String longt = "";
//                if (isFromSetOnMap) {
//                    lat = selectedLatSetOnMap.toString();
//                    longt = selectedLongSetOnMap.toString();
//                } else {
//                    lat = Preferences.get(this, Preferences.KEY_LATITUDE);
//                    longt = Preferences.get(this, Preferences.KEY_LONGITUDE);
//                }
//
//                String googleMapKey = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY);
//                ApiInterface apiInterface = ApiClient.getGoogleMapClient().create(ApiInterface.class);
//
//                String location = lat + "," + longt;
//                String local = LocaleHelper.getLanguage(MyApplication.getInstance());
//
//                Call<JsonObject> resultCall = apiInterface.GeoCodeApi(location, googleMapKey);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//                            JSONObject mObj = new JSONObject(response.body().toString());
//                            JSONArray jsonArrayResult = mObj.getJSONArray("results");
//                            if (jsonArrayResult.length() > 0) {
//                                JSONObject jsonObject = jsonArrayResult.getJSONObject(0);
//
//                                if (isFromResume) {
//                                    String splitName = jsonObject.getString("formatted_address");
//                                    Preferences.save(mContext, Preferences.KEY_CURRENT_LOCATION, splitName);
//                                    Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, jsonObject.getString("formatted_address"));
//                                } else {
//                                    if (isFromSetOnMap) {
//                                        String splitName = jsonObject.getString("formatted_address");
//
//                                        shimmer_view_dialog.setVisibility(View.GONE);
//                                        llDataFounOnSetOnMap.setVisibility(View.VISIBLE);
//                                        llNoLocationOnSetOnMap.setVisibility(View.GONE);
//                                        if (isPickUp) {
//                                            markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_source));
//                                            tvPlaceNameOnSetOnMap.setText(mContext.getString(R.string.conf_pickup_loc));
//                                            tvPlaceAddressOnSetOnMapText.setText(mContext.getString(R.string.pick_uploc));
//                                            selectedPlaceSetOnMap = splitName;
//                                            Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, splitName);
//
//
//                                        } else {
//                                            markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_destination));
//                                            tvPlaceNameOnSetOnMap.setText(mContext.getString(R.string.cnf_drop));
//                                            tvPlaceAddressOnSetOnMapText.setText(mContext.getString(R.string.destination));
//                                            selectedPlaceSetOnMap = splitName;
//                                            Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, splitName);
//
//                                        }
//
//                                    } else {
//                                        String splitName = jsonObject.getString("formatted_address");
//                                        Preferences.save(mContext, Preferences.KEY_CURRENT_LOCATION, splitName);
//                                        editTextSearchInitial.setText(getString(R.string.current_location));
//                                        editTextSearchDestInitial.requestFocus();
//                                    }
//                                }
//                            }
//
//
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                            callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap);
//                        }
//
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap);
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//                callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap);
//            }
//        }
//    }
//
//    private void callApiOpenStreetGeoCode(int position, boolean isFromResume, ArrayList<ReverseApiPriority> modify, boolean isFromSetOnMap) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                String lat = "";
//                String longt = "";
//                if (isFromSetOnMap) {
//                    lat = selectedLatSetOnMap.toString();
//                    longt = selectedLongSetOnMap.toString();
//                } else {
//                    lat = Preferences.get(this, Preferences.KEY_LATITUDE);
//                    longt = Preferences.get(this, Preferences.KEY_LONGITUDE);
//                }
//                ApiInterface apiInterface = ApiClient.getOpenStreetClient().create(ApiInterface.class);
//                String local = LocaleHelper.getLanguage(MyApplication.getInstance());
//
//                Call<JsonObject> resultCall = apiInterface.geoCodeNew("json", lat, longt, local);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//                            JSONObject mObj = new JSONObject(response.body().toString());
//
//                            Log.e("DISPLAYNAME===", mObj.getString("display_name"));
//
//                            if (isFromResume) {
//                                String splitName = mObj.getString("display_name");
//                                Preferences.save(mContext, Preferences.KEY_CURRENT_LOCATION, splitName);
//                                Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, mObj.getString("display_name"));
//                            } else {
//                                if (isFromSetOnMap) {
//                                    String splitName = mObj.getString("display_name");
//
//                                    shimmer_view_dialog.setVisibility(View.GONE);
//                                    llDataFounOnSetOnMap.setVisibility(View.VISIBLE);
//                                    llNoLocationOnSetOnMap.setVisibility(View.GONE);
//
//                                    if (isPickUp) {
//                                        markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_source));
//                                        tvPlaceNameOnSetOnMap.setText(splitName);
//                                        tvPlaceAddressOnSetOnMapText.setText(mContext.getString(R.string.pick_uploc));
//                                        selectedPlaceSetOnMap = splitName;
//                                        Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, splitName);
//
//
//                                        Preferences.save(mContext, Preferences.KEY_SOURCE_NAME_SHORT, "");
//                                        // Short Name
//                                        String nameOnly = mObj.getString("name");
//                                        String suburbOrNeighbour = "";
//                                        JSONObject addressObj = mObj.optJSONObject("address"); // get nested address
//                                        if (addressObj != null) {
//                                            String road = addressObj.optString("road", "");
//                                            String neighbourhood = addressObj.optString("neighbourhood", "");
//                                            String suburb = addressObj.optString("suburb", "");
//                                            String state = addressObj.optString("state", "");
//
//                                            // Example usage
//                                            Log.d("LOCATION", "Road: " + road);
//                                            Log.d("LOCATION", "Suburb: " + suburb);
//                                            Log.d("LOCATION", "neighbourhood: " + neighbourhood);
//                                            Log.d("LOCATION", "State: " + state);
//
//                                            if (road.equalsIgnoreCase("")) {
//                                                road = nameOnly;
//                                            }
//
//                                            if (suburb.equalsIgnoreCase("")) {
//                                                suburbOrNeighbour = neighbourhood;
//                                            } else if (neighbourhood.equalsIgnoreCase("")) {
//                                                suburbOrNeighbour = suburb;
//                                            }
//
//                                            if (suburbOrNeighbour.equalsIgnoreCase("")) {
//                                                Preferences.save(mContext, Preferences.KEY_SOURCE_NAME_SHORT, splitName);
//                                            } else {
//                                                String locationSummary = road + ", " + suburbOrNeighbour + ", " + state;
//                                                Preferences.save(mContext, Preferences.KEY_SOURCE_NAME_SHORT, locationSummary);
//                                            }
//                                        } else {
//                                            Log.e("LOCATION", "No address object in response");
//                                            Preferences.save(mContext, Preferences.KEY_SOURCE_NAME_SHORT, splitName);
//                                        }
//
//
//                                    } else {
//                                        markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_destination));
//                                        tvPlaceNameOnSetOnMap.setText(splitName);
//                                        tvPlaceAddressOnSetOnMapText.setText(mContext.getString(R.string.destination));
//                                        selectedPlaceSetOnMap = splitName;
//                                        textViewDestSearchNew.setText(splitName);
//                                        Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, splitName);
//
//                                        Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME_SHORT, "");
//                                        // Short Name
//                                        String nameOnly = mObj.getString("name");
//                                        String suburbOrNeighbour = "";
//                                        JSONObject addressObj = mObj.optJSONObject("address"); // get nested address
//                                        if (addressObj != null) {
//                                            String road = addressObj.optString("road", "");
//                                            String neighbourhood = addressObj.optString("neighbourhood", "");
//                                            String suburb = addressObj.optString("suburb", "");
//                                            String state = addressObj.optString("state", "");
//
//                                            // Example usage
//                                            Log.d("LOCATION", "Road: " + road);
//                                            Log.d("LOCATION", "Suburb: " + suburb);
//                                            Log.d("LOCATION", "neighbourhood: " + neighbourhood);
//                                            Log.d("LOCATION", "State: " + state);
//
//                                            if (road.equalsIgnoreCase("")) {
//                                                road = nameOnly;
//                                            }
//
//                                            if (suburb.equalsIgnoreCase("")) {
//                                                suburbOrNeighbour = neighbourhood;
//                                            } else if (neighbourhood.equalsIgnoreCase("")) {
//                                                suburbOrNeighbour = suburb;
//                                            }
//
//                                            if (suburbOrNeighbour.equalsIgnoreCase("")) {
//                                                Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME_SHORT, splitName);
//                                            } else {
//                                                String locationSummary = road + ", " + suburbOrNeighbour + ", " + state;
//                                                Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME_SHORT, locationSummary);
//                                            }
//                                        } else {
//                                            Log.e("LOCATION", "No address object in response");
//                                            Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME_SHORT, splitName);
//                                        }
//                                    }
//
//                                } else {
//                                    String splitName = mObj.getString("display_name");
//                                    Preferences.save(mContext, Preferences.KEY_CURRENT_LOCATION, splitName);
//                                    editTextSearchInitial.setText(getString(R.string.current_location));
//                                    editTextSearchDestInitial.requestFocus();
//                                }
//                            }
//
//                            // callApiFindDriver();
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                            callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap);
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        t.printStackTrace();
//                        callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap);
//                    }
//                });
//            } catch (Exception e) {
//                callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap);
//                e.printStackTrace();
//            }
//        }
//    }
//
//    private void callGeoCodeAterFail(int linePosition, boolean isFromResume, ArrayList<ReverseApiPriority> modify, boolean isFromSetOnMap) {
//        int updatePosition = linePosition + 1;
//        if (updatePosition >= modify.size()) {
//            System.out.println("Position is greater than the list size.");
//        } else {
//            String mapName = modify.get(updatePosition).getMapName();
//            if (mapName.equalsIgnoreCase("OPENSTREET")) {
//                Log.e("GeoCodeAPI", "OPENSTREET");
//                callApiOpenStreetGeoCode(updatePosition, isFromResume, modify, isFromSetOnMap);
//            } else if (mapName.equalsIgnoreCase("GOOGLE")) {
//                Log.e("GeoCodeAPI", "GoogleAPI-Home2");
//                callGoogleGeoCodeApi(linePosition, isFromResume, modify, isFromSetOnMap);
//            } else if (mapName.equalsIgnoreCase("SELFSERVER")) {
//                callApiOpenStreetGeoCodeSelfServer(updatePosition, isFromResume, modify, isFromSetOnMap);
//                Log.e("GeoCodeAPI", "SELFAPI");
//            }
//        }
//    }
//
//    private void callApiOpenStreetGeoCodeSelfServer(int position, boolean isFromResume, ArrayList<ReverseApiPriority> modify, boolean isFromSetOnMap) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                String lat = Preferences.get(this, Preferences.KEY_LATITUDE);
//                String longt = Preferences.get(this, Preferences.KEY_LONGITUDE);
//                String local = LocaleHelper.getLanguage(MyApplication.getInstance());
//                ApiInterface apiInterface = ApiClient.getOpenStreetClient().create(ApiInterface.class);
//
//                String urlForSelf = "http://157.175.112.169/nominatim/reverse.php?lat=" + lat + "&lon=" + longt + "&zoom=18&format=jsonv2&accept-language=" + local;
//                Call<JsonObject> resultCall = apiInterface.getGoogleDirection(urlForSelf);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//
//
//                            JSONObject mObj = new JSONObject(response.body().toString());
//                            if (mObj.has("error")) {
//                                callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap);
//                            } else {
//                                if (isFromResume) {
//                                    String splitName = mObj.getString("display_name");
//                                    Preferences.save(mContext, Preferences.KEY_CURRENT_LOCATION, splitName);
//                                    Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, mObj.getString("display_name"));
//                                } else {
//                                    if (isFromSetOnMap) {
//                                        String splitName = mObj.getString("display_name");
//
//                                        shimmer_view_dialog.setVisibility(View.GONE);
//                                        llDataFounOnSetOnMap.setVisibility(View.VISIBLE);
//                                        llNoLocationOnSetOnMap.setVisibility(View.GONE);
//                                        if (isPickUp) {
//                                            markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_source));
//                                            tvPlaceNameOnSetOnMap.setText(splitName);
//                                            tvPlaceAddressOnSetOnMapText.setText(mContext.getString(R.string.pick_uploc));
//                                            selectedPlaceSetOnMap = splitName;
//                                            Preferences.save(mContext, Preferences.KEY_SOURCE_NAME, splitName);
//
//                                        } else {
//                                            markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_destination));
//                                            tvPlaceNameOnSetOnMap.setText(splitName);
//                                            tvPlaceAddressOnSetOnMapText.setText(mContext.getString(R.string.destination));
//                                            selectedPlaceSetOnMap = splitName;
//                                            Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME, splitName);
//                                            textViewDestSearchNew.setText(splitName);
//                                        }
//
//                                    } else {
//                                        String splitName = mObj.getString("display_name");
//                                        Preferences.save(mContext, Preferences.KEY_CURRENT_LOCATION, splitName);
//                                        editTextSearchInitial.setText(getString(R.string.current_location));
//                                        editTextSearchDestInitial.requestFocus();
//                                    }
//                                }
//
//
//                            }
//
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                            callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap);
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        t.printStackTrace();
//                        callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap);
//                    }
//                });
//            } catch (Exception e) {
//                callGeoCodeAterFail(position, isFromResume, modify, isFromSetOnMap);
//                e.printStackTrace();
//            }
//        }
//    }
//
//    private void callCurrentLocation() {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                String lat = Preferences.get(this, Preferences.KEY_LATITUDE);
//                String longt = Preferences.get(this, Preferences.KEY_LONGITUDE);
//                ApiInterface apiInterface = ApiClient.getOpenStreetClient().create(ApiInterface.class);
//                String local = LocaleHelper.getLanguage(MyApplication.getInstance());
//
//                Call<JsonObject> resultCall = apiInterface.geoCodeNew("json", lat, longt, local);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//                            JSONObject mObj = new JSONObject(response.body().toString());
//                            String splitName[] = mObj.getString("display_name").split(",");
//                            Preferences.save(mContext, Preferences.KEY_CURRENT_LOCATION, splitName[0]);
//                            editTextSearchInitial.setText(getString(R.string.current_location));
//                            editTextSearchDestInitial.requestFocus();
//
//
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    private void callCurrentLocationFromSelfServer() {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                String lat = Preferences.get(this, Preferences.KEY_LATITUDE);
//                String longt = Preferences.get(this, Preferences.KEY_LONGITUDE);
//                String local = LocaleHelper.getLanguage(MyApplication.getInstance());
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//                String urlForSelf = "http://157.175.112.169/nominatim/reverse.php?lat=" + lat +
//                        "&lon=" + longt + "&zoom=18&format=jsonv2&accept-language=" + local;
//                Call<JsonObject> resultCall = apiInterface.getGoogleDirection(urlForSelf);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//                            JSONObject mObj = new JSONObject(response.body().toString());
//                            String splitName[] = mObj.getString("display_name").split(",");
//                            Preferences.save(mContext, Preferences.KEY_CURRENT_LOCATION, splitName[0]);
//                            editTextSearchInitial.setText(getString(R.string.current_location));
//                            editTextSearchDestInitial.requestFocus();
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    public void showLocation(Boolean isApiCall) {
//
//        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
//            return;
//        }
//        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
//            if (location != null) {
//                if (location.getLongitude() != 0.0) {
//                    Preferences.save(this, Preferences.KEY_LATITUDE, String.valueOf(location.getLatitude()));
//                    Preferences.save(this, Preferences.KEY_LONGITUDE, String.valueOf(location.getLongitude()));
//                    if (isApiCall) {
//                        //callCurrentLocation();
//                        //callCurrentLocationFromSelfServer();
//                        filterReverseGeoCodeData(false, false);
//                    }
//
//                    if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
//                        currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
//                        currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
//                    }
//                    LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
//
//                    clearCurrentLocationMarker();
//                    // addCurrentLocationList(addCurrentLocationMarker(mMap,currentLocation));
//
//                } else {
//                    Toast.makeText(mContext, "Unable to fetch your location", Toast.LENGTH_SHORT).show();
//                }
//            } else {
//                locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
//                if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
//                    Criteria criteria = new Criteria();
//                    criteria.setAccuracy(Criteria.ACCURACY_COARSE);
//                    if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
//                        return;
//                    }
//                    locationManager.requestSingleUpdate(criteria, this, null);
//                } else if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
//                    Criteria criteria = new Criteria();
//                    criteria.setAccuracy(Criteria.ACCURACY_COARSE);
//                    locationManager.requestSingleUpdate(criteria, this, null);
//                } else {
//                    Toast.makeText(this, "Please enable GPS", Toast.LENGTH_SHORT).show();
//                    startActivityForResult(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS), 155);
//                }
//            }
//        });
//    }
//
//    public void showCurrentLocationAndCenter() {
//
//        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
//            return;
//        }
//        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
//            if (location != null) {
//                if (location.getLongitude() != 0.0) {
//                    currentLatitude = location.getLatitude();
//                    currentLongitude = location.getLongitude();
//                    Preferences.save(this, Preferences.KEY_LATITUDE, String.valueOf(location.getLatitude()));
//                    Preferences.save(this, Preferences.KEY_LONGITUDE, String.valueOf(location.getLongitude()));
//
//                    LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
//                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f), 900, null);
//                    //mapFragment.getMapAsync(this);
//                } else {
//                    Toast.makeText(mContext, "Unable to fetch your location", Toast.LENGTH_SHORT).show();
//                }
//            } else {
//                locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
//                if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
//                    Criteria criteria = new Criteria();
//                    criteria.setAccuracy(Criteria.ACCURACY_COARSE);
//                    if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
//                        return;
//                    }
//                    locationManager.requestSingleUpdate(criteria, this, null);
//                } else if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
//                    Criteria criteria = new Criteria();
//                    criteria.setAccuracy(Criteria.ACCURACY_COARSE);
//                    locationManager.requestSingleUpdate(criteria, this, null);
//                } else {
//                    Toast.makeText(this, "Please enable GPS", Toast.LENGTH_SHORT).show();
//                    startActivityForResult(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS), 155);
//                }
//            }
//        });
//    }
//
//    @Override
//    public void onLocationChanged(Location location) {
//        Log.e("--", "lll" + location.getLatitude());
//        if (location != null) {
//            Preferences.save(this, Preferences.KEY_LATITUDE, String.valueOf(location.getLatitude()));
//            Preferences.save(this, Preferences.KEY_LONGITUDE, String.valueOf(location.getLongitude()));
//            //mapFragment.getMapAsync(this);
//            //callCurrentLocation();
//            // callCurrentLocationFromSelfServer();
//            filterReverseGeoCodeData(false, false);
//
//            if (!Preferences.get(mContext, Preferences.KEY_LATITUDE).equals("")) {
//                currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
//                currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
//            }
//            LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
//
//            clearCurrentLocationMarker();
//            // addCurrentLocationList(addCurrentLocationMarker(mMap,currentLocation));
//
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
//    }
//
//
//    @Override
//    public void onDrawerSlide(@NonNull View drawerView, float slideOffset) {
//
//    }
//
//    @Override
//    public void onDrawerOpened(@NonNull View drawerView) {
//        getWindow().setNavigationBarColor(Color.WHITE);
//    }
//
//    @Override
//    public void onDrawerClosed(@NonNull View drawerView) {
//        //getWindow().setNavigationBarColor(Color.GREEN);
//    }
//
//    @Override
//    public void onDrawerStateChanged(int newState) {
//
//    }
//
//    public boolean getCurrentEditFocus() {
//        return isPickUp;
//    }
//
//    @Override
//    public void onStart() {
//        super.onStart();
//        EventBus.getDefault().register(this);
//        findDriverETATimerStart();
//        String blackListApi = Preferences.get(mContext, Preferences.KEY_BLACKLIST_API);
//        if (blackListApi.contains("isIn_ride")) {
//            checkDriveStatusTimerStart();
//        }
//    }
//
//    @Override
//    public void onStop() {
//        super.onStop();
//        EventBus.getDefault().unregister(this);
//        cancelFindDriverETATime();
//    }
//
//    private void displayNotification(Context context, String title, String message) {
//        Log.v("SHUBHAMmessage111", "Inn" + MyApplication.appMinimized);
//
//        try {
//            long when = System.currentTimeMillis();
//
//            NotificationManager notificationManager = GCMIntentService.getNotificationManager(this, NotificationConstant.NOTIF_CHANNEL_DEFAULT);
//
//            Intent notificationIntent;
//            if (!Preferences.get(context, Preferences.ACCESS_TOKEN).equals("")) {
//                notificationIntent = new Intent();
//            } else {
//                notificationIntent = new Intent(context, ChooseLoginActivity.class);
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
//            if (Build.VERSION.SDK_INT >= 16) {
//                builder.setPriority(Notification.COLOR_DEFAULT);
//            }
//            Log.i("NTS_NEW", "GCMIntentService : notificationManager :3");
//            Notification notification = builder.build();
//            //hideSmallIcon(notification);
//
//            Log.v("SHUBHAMmessage111", "Inn" + MyApplication.appMinimized);
//            if (MyApplication.appMinimized) {
//                if (notificationManager != null) {
//                    Log.v("SHUBHAMmessage111", "20902090");
//                    notificationManager.notify(2090, notification);
//                }
//            } else {
//                Log.v("SHUBHAMmessage1110", "Inn" + MyApplication.appActivity);
//
//                if (MyApplication.appActivity.equals("com.inride.client.presentation.arriving.ArrvingDriverActivity")) {
//
//                } else {
//                    Log.v("SHUBHAMmessage2222", "Inn");
//                    if (notificationManager != null) {
//                        notificationManager.notify(101, notification);
//                    }
//                }
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//
//    @Subscribe(threadMode = ThreadMode.MAIN)
//    public void onEvent(CustomerRequestSocket data) {
//        Log.e("DheerajJi-HomeSocket", "" + data.getMessage());
//        try {
//            JSONObject jObj = new JSONObject(data.getMessage());
//            if (jObj.has(KEY_FLAG) && jObj.getInt(KEY_FLAG) == 21) {
//                String title = jObj.optString("title", getResources().getString(R.string.app_name));
//                String message1 = jObj.optString("message", "");
//                displayNotification(mContext, title, message1);
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    public void updateTabAddress() {
//        if (!Preferences.get(mContext, Preferences.KEY_HOME_TAB_LIST).equals("")) {
//            Gson gson = new GsonBuilder().create();
//            homeTabListModel = gson.fromJson(Preferences.get(mContext, Preferences.KEY_HOME_TAB_LIST), new TypeToken<List<Datum>>() {
//            }.getType());
//            shimmer_view_home.setVisibility(View.GONE);
//
//            if (viewPagerAdapter == null) {
//                viewPagerAdapter = new ViewPager2Adapter(mContext, getSupportFragmentManager(),
//                        FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
//                        homeTabListModel.size(), homeTabListModel, "1", getLifecycle());
//
//                for (int i = 0; i < viewPagerAdapter.getItemCount(); i++) {
//                    tabLayout.addTab(tabLayout.newTab().setText(homeTabListModel.get(i).getTypeName()));
//                }
//                tabLayout.setTabGravity(TabLayout.GRAVITY_FILL);
//                viewPager.setAdapter(viewPagerAdapter);
//                if (homeTabListModel.size() > 0) {
//                    viewPager.setOffscreenPageLimit(homeTabListModel.size());
//                }
//
//            } else {
//
//                viewPager.setSaveFromParentEnabled(false);
//                viewPagerAdapter = null;
//                tabLayout.removeAllTabs();
//
//                viewPagerAdapter = new ViewPager2Adapter(mContext, getSupportFragmentManager(),
//                        FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
//                        homeTabListModel.size(), homeTabListModel, "1", getLifecycle());
//
//
//                for (int i = 0; i < viewPagerAdapter.getItemCount(); i++) {
//                    tabLayout.addTab(tabLayout.newTab().setText(homeTabListModel.get(i).getTypeName()));
//                }
//                viewPager.setAdapter(viewPagerAdapter);
//                viewPager.setOffscreenPageLimit(homeTabListModel.size());
//
//            }
//
//
//            if (viewPagerAdapterInside == null) {
//
//                viewPagerAdapterInside = new ViewPager2Adapter(mContext, getSupportFragmentManager(),
//                        FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
//                        homeTabListModel.size(), homeTabListModel, "2", getLifecycle());
//
//                for (int i = 0; i < viewPagerAdapterInside.getItemCount(); i++) {
//                    tabsInside.addTab(tabsInside.newTab().setText(homeTabListModel.get(i).getTypeName()));
//                }
//                tabsInside.setTabGravity(TabLayout.GRAVITY_FILL);
//                viewPagerInside.setAdapter(viewPagerAdapterInside);
//                viewPagerInside.setOffscreenPageLimit(homeTabListModel.size());
//
//
//            } else {
//
//                viewPagerInside.setSaveFromParentEnabled(false);
//                viewPagerAdapterInside = null;
//                tabsInside.removeAllTabs();
//
//                viewPagerAdapterInside = new ViewPager2Adapter(mContext, getSupportFragmentManager(),
//                        FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
//                        homeTabListModel.size(), homeTabListModel, "2", getLifecycle());
//
//
//                for (int i = 0; i < viewPagerAdapterInside.getItemCount(); i++) {
//                    tabsInside.addTab(tabsInside.newTab().setText(homeTabListModel.get(i).getTypeName()));
//                }
//                viewPagerInside.setAdapter(viewPagerAdapterInside);
//                viewPagerInside.setOffscreenPageLimit(homeTabListModel.size());
//            }
//        }
//    }
//
//
//    /// //////************** Find a Driver ******************//////////////
//
//    private void callApiOpenStreetPolyline(int linePosition, ArrayList<MapPriority> modify) {
//        Log.e("callApiOpenStreetPolyline", "callApiOpenStreetPolyline");
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getOpenStreetPolylineClient().create(ApiInterface.class);
//                String local = LocaleHelper.getLanguage(MyApplication.getInstance());
//                Log.e("ForPolyLine", "Open street");
//                Call<JsonObject> resultCall = apiInterface.createPolyLine(sourceLongitude + "", sourceLatitude + "",
//                        destinationLongitude + "", destinationLatitude + "",
//                        "false", "polyline", "true");
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//
//                            if (isFromDriver) {
//                                if (!isToLong) {
//                                    if (response.code() == 400) {
//                                        JSONObject mObj = new JSONObject(response.errorBody().string());
//                                        if (mObj.getString("code").equals("NoRoute")) {
//                                            // BottomSheetNoRegionDialog bottomSheetNoRegionDialog = new BottomSheetNoRegionDialog(mContext, HomeActivity.this);
//                                            // bottomSheetNoRegionDialog.setCancelable(false);
//                                            //  bottomSheetNoRegionDialog.show(getSupportFragmentManager(), "ModalBottomSheet");
//                                        } else {
//                                            Toast.makeText(mContext, response.errorBody().string(), Toast.LENGTH_SHORT).show();
//                                        }
//                                        //for polyline
//                                        callPolylineAterFail(linePosition, modify);
//                                    } else {
//                                        JSONObject mObj = new JSONObject(response.body().toString());
//                                        if (mObj.getString("code").equals("NoRoute")) {
//                                            Toast.makeText(mContext, mObj.getString("message"), Toast.LENGTH_SHORT).show();
//                                            //for polyline
//                                            callPolylineAterFail(linePosition, modify);
//                                        } else {
//                                            JSONArray mArray = mObj.getJSONArray("routes");
//                                            JSONObject routes = mArray.getJSONObject(0);
//
//                                            List<LatLng> mLatLongListForPolyline = com.inride.client.core.util.Utils.getLatLngListFromOSM(response.body().toString());
//                                            if (mLatLongListForPolyline.size() > 0) {
//                                                runOnUiThread(new Runnable() {
//
//                                                    @Override
//                                                    public void run() {
//
//                                                        try {
//                                                            if (pathToDropLocationPolyline != null) {
//                                                                pathToDropLocationPolyline.remove();
//                                                            }
//                                                            pathToDropLocationPolylineOptions = new PolylineOptions();
//
//                                                            pathToDropLocationPolylineOptions.color(ContextCompat.getColor(mContext, R.color.dark_blue))
//                                                                    .geodesic(true).zIndex(0);
//
//                                                            pathToDropLocationPolylineOptions.width(10);
//
//                                                            for (int z = 0; z < mLatLongListForPolyline.size(); z++) {
//                                                                pathToDropLocationPolylineOptions.add(mLatLongListForPolyline.get(z));
//                                                            }
//
//                                                            if (pathToDropLocationPolyline != null) {
//                                                                pathToDropLocationPolyline.remove();
//                                                            }
//                                                            pathToDropLocationPolyline = mMap.addPolyline(pathToDropLocationPolylineOptions);
//
//                                                            builder = new LatLngBounds.Builder();
//                                                            builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
//
//                                                            setupGoogleMap(800);
//
//                                                        } catch (Exception e) {
//                                                            callPolylineAterFail(linePosition, modify);
//                                                            e.printStackTrace();
//                                                        }
//                                                    }
//                                                });
//                                            } else {
//                                                //for polyline
//                                                callPolylineAterFail(linePosition, modify);
//                                            }
//                                        }
//                                    }
//                                }
//                            }
//
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                            //for polyline
//                            callPolylineAterFail(linePosition, modify);
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        callPolylineAterFail(linePosition, modify);
//                        if (t.getMessage().toLowerCase().contains("failed to connect")) {
//                            Toast.makeText(mContext, getString(R.string.some_error_occured), Toast.LENGTH_SHORT).show();
//                        } else {
//                            Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
//
//                        }
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//                callPolylineAterFail(linePosition, modify);
//            }
//        }
//    }
//
//    private void callSelfDirection(String url, int linePosition, ArrayList<MapPriority> modify) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//                Call<JsonObject> resultCall = apiInterface.getGoogleDirection(url);
//                Log.e("ForPolyLine", "Self Server");
//
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//                            Gson gsons = new Gson();
//                            String successResponses = gsons.toJson(response.body());
//                            Log.e("SelfServer", successResponses);
//                            if (isFromDriver) {
//                                if (!isToLong) {
//                                    if (response.code() == 400) {
//                                        //for polyline
//                                        callPolylineAterFail(linePosition, modify);
//                                    } else if (response.code() == 200) {
//
//                                        try {
//                                            JSONObject jsonObject = new JSONObject(response.body().toString());
//                                            if (jsonObject.has("features")) {
//                                                JSONArray featuresArray = jsonObject.getJSONArray("features");
//                                                if (featuresArray.length() > 0) {
//
//                                                    List<LatLng> mLatLongListForPolyline = extractLatLngFromSelfServer(response.body().toString());
//
//                                                    if (mLatLongListForPolyline.size() > 0) {
//                                                        runOnUiThread(new Runnable() {
//
//                                                            @Override
//                                                            public void run() {
//
//                                                                try {
//                                                                    if (pathToDropLocationPolyline != null) {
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
//                                                                    pathToDropLocationPolyline = mMap.addPolyline(pathToDropLocationPolylineOptions);
//
//                                                                    builder = new LatLngBounds.Builder();
//                                                                    builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
//
//                                                                    setupGoogleMap(800);
//
//                                                                } catch (Exception e) {
//                                                                    e.printStackTrace();
//                                                                }
//                                                            }
//                                                        });
//                                                    } else {
//                                                        //for polyline
//                                                        callPolylineAterFail(linePosition, modify);
//                                                    }
//
//                                                } else {
//                                                    //for polyline
//                                                    callPolylineAterFail(linePosition, modify);
//                                                }
//                                            } else {
//                                                //for polyline
//                                                callPolylineAterFail(linePosition, modify);
//                                            }
//                                        } catch (Exception e) {
//                                            e.printStackTrace();
//                                            //for polyline
//                                            callPolylineAterFail(linePosition, modify);
//                                        }
//                                    } else {
//                                        //for polyline
//                                        callPolylineAterFail(linePosition, modify);
//                                    }
//                                }
//                            }
//
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                            //for polyline
//                            callPolylineAterFail(linePosition, modify);
//                        }
//
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        t.printStackTrace();
//                        Log.e("Fail_poliline", "Fail");
//                        callPolylineAterFail(linePosition, modify);
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//                Log.e("Fail_poliline", "Fail");
//                callPolylineAterFail(linePosition, modify);
//            }
//        }
//    }
//
//    private void callGoogleDirection(String url, int linePosition, ArrayList<MapPriority> modify) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//                Log.e("ForPolyLine", "Google");
//                Call<JsonObject> resultCall = apiInterface.getGoogleDirection(url);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//
//                            if (isFromDriver) {
//                                if (!isToLong) {
//                                    if (response.code() == 400) {
//                                        JSONObject mObj = new JSONObject(response.errorBody().string());
//                                        if (mObj.getString("code").equals("NoRoute")) {
//                                            // BottomSheetNoRegionDialog bottomSheetNoRegionDialog = new BottomSheetNoRegionDialog(mContext, HomeActivity.this);
//                                            // bottomSheetNoRegionDialog.setCancelable(false);
//                                            //  bottomSheetNoRegionDialog.show(getSupportFragmentManager(), "ModalBottomSheet");
//                                        } else {
//                                            Toast.makeText(mContext, response.errorBody().string(), Toast.LENGTH_SHORT).show();
//                                        }
//                                        //for polyline
//                                        callPolylineAterFail(linePosition, modify);
//                                    } else {
//                                        try {
//                                            // Tranform the string into a json object
//                                            final JSONObject json = new JSONObject(response.body().toString());
//                                            JSONArray routeArray = json.getJSONArray("routes");
//                                            if (routeArray.length() > 0) {
//
//
//                                                JSONObject routes = routeArray.getJSONObject(0);
//
//                                                JSONObject overviewPolylines = routes
//                                                        .getJSONObject("overview_polyline");
//                                                String encodedString = overviewPolylines.getString("points");
//                                                // List<LatLng> list = decodePoly(encodedString);
//                                                List<LatLng> mLatLongListForPolyline = decodePoly(encodedString);
//                                                if (mLatLongListForPolyline.size() > 0) {
//                                                    runOnUiThread(new Runnable() {
//
//                                                        @Override
//                                                        public void run() {
//
//                                                            try {
//                                                                if (pathToDropLocationPolyline != null) {
//                                                                    pathToDropLocationPolyline.remove();
//                                                                }
//                                                                pathToDropLocationPolylineOptions = new PolylineOptions();
//
//                                                                pathToDropLocationPolylineOptions.color(ContextCompat.getColor(mContext, R.color.dark_blue))
//                                                                        .geodesic(true).zIndex(0);
//
//                                                                pathToDropLocationPolylineOptions.width(10);
//
//                                                                for (int z = 0; z < mLatLongListForPolyline.size(); z++) {
//                                                                    pathToDropLocationPolylineOptions.add(mLatLongListForPolyline.get(z));
//                                                                }
//
//                                                                if (pathToDropLocationPolyline != null) {
//                                                                    pathToDropLocationPolyline.remove();
//                                                                }
//                                                                pathToDropLocationPolyline = mMap.addPolyline(pathToDropLocationPolylineOptions);
//
//                                                                builder = new LatLngBounds.Builder();
//                                                                builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
//
//                                                                setupGoogleMap(800);
//
//                                                            } catch (Exception e) {
//                                                                e.printStackTrace();
//                                                                //for polyline
//                                                                callPolylineAterFail(linePosition, modify);
//                                                            }
//                                                        }
//                                                    });
//                                                } else {
//                                                    //for polyline
//                                                    callPolylineAterFail(linePosition, modify);
//                                                }
//                                            } else {
//                                                callPolylineAterFail(linePosition, modify);
//                                            }
//
//
//                                        } catch (Exception e) {
//                                            e.printStackTrace();
//                                            //for polyline
//                                            callPolylineAterFail(linePosition, modify);
//                                        }
//                                    }
//                                }
//                            }
//
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                            callPolylineAterFail(linePosition, modify);
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        //for polyline
//                        callPolylineAterFail(linePosition, modify);
//                    }
//                });
//            } catch (Exception e) {
//                callPolylineAterFail(linePosition, modify);
//            }
//        }
//    }
//
//
//    private void showCurvedPolyline(LatLng p1, LatLng p2, double k) {
//        //Calculate distance and heading between two points
//        double d = SphericalUtil.computeDistanceBetween(p1, p2);
//        double h = SphericalUtil.computeHeading(p1, p2);
//
//        //Midpoint position
//        LatLng p = SphericalUtil.computeOffset(p1, d * 0.5, h);
//
//        //Apply some mathematics to calculate position of the circle center
//        double x = (1 - k * k) * d * 0.5 / (2 * k);
//        double r = (1 + k * k) * d * 0.5 / (2 * k);
//
//        LatLng c = SphericalUtil.computeOffset(p, x, h + 90.0);
//
//        //Polyline options
//        PolylineOptions options = new PolylineOptions();
//        List<PatternItem> pattern = Arrays.<PatternItem>asList(new Dash(1), new Gap(0));
//
//        //Calculate heading between circle center and two points
//        double h1 = SphericalUtil.computeHeading(c, p1);
//        double h2 = SphericalUtil.computeHeading(c, p2);
//
//        //Calculate positions of points on circle border and add them to polyline options
//        int numpoints = 100;
//        double step = (h2 - h1) / numpoints;
//
//        for (int i = 0; i < numpoints; i++) {
//            LatLng pi = SphericalUtil.computeOffset(c, r, h1 + i * step);
//            options.add(pi);
//        }
//        mMap.clear();
//        //Draw polyline
//        addCustomerPointNoneA(mMap, p1);
//        addCustomerPointNoneB(mMap, p2);
//        LatLngBounds.Builder builder = new LatLngBounds.Builder();
//        builder.include(p1).include(p2);
//        //builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
//        //  Log.i("polyLineAman", "" + mLatLongListForPolyline.get(0));
//        int bottom = 650;
//        Log.e("MapPadding", "8");
//        mMap.setPadding(150, 150, 150, bottom);
//
//
//        Log.e("Google-Animater", "11");
//        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 80), 300, null);
//        mMap.addPolyline(options.width(10).color(getColor(R.color.dark_blue)).geodesic(false).pattern(pattern));
////aman poly
//    }
//
//    public String ConvertInUtc(String dateTime) {
//
//        String inputDateString = dateTime;
//        // Define input and output date formats
//        SimpleDateFormat inputDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
//        SimpleDateFormat outputDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ENGLISH);
//        outputDateFormat.setTimeZone(TimeZone.getTimeZone("UTC")); // Set output timezone to UTC
//
//        try {
//            // Parse input string to Date
//            Date date = inputDateFormat.parse(inputDateString);
//
//            // Format date to output format
//            String outputDateString = outputDateFormat.format(date);
//
//            System.out.println("Input Date: " + inputDateString);
//            System.out.println("Output Date: " + outputDateString);
//            return outputDateString;
//        } catch (ParseException e) {
//            e.printStackTrace();
//        }
//        return "";
//    }
//
//
//    private void callScheduleRideApi(VehiclesRegionAdapter vehiclesRegionAdapter) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                RR_Loader.setVisibility(View.VISIBLE);
//                buttonConfirmSchedule.setClickable(false);
//                buttonConfirmSchedule.setEnabled(false);
//                Log.i("scheduleDateTime", "" + scheduleDateTimeFormate);
//
//                String utcScheduleDateTime = ConvertInUtc(scheduleDateTimeFormate);
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("drop_location_address", Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + "");
//                params.put("latitude", sourceLatitude + "");
//                params.put("op_drop_latitude", destinationLatitude + "");
//                params.put("pickup_location_address", Preferences.get(mContext, Preferences.KEY_SOURCE_NAME));
//                params.put("promo_to_apply", "-1");
//                params.put("pickup_time", utcScheduleDateTime);
//                params.put("op_drop_longitude", destinationLongitude + "");
//                params.put("longitude", sourceLongitude + "");
//                params.put("region_id", vehiclesRegionAdapter.getSelectedRegion().getRegionId() + "");
//                params.put("preferred_payment_mode", "1");
//                params.put("ride_distance", "" + vehiclesRegionAdapter.getSelectedRegion().getRideDistance());
//                params.put("vehicle_type", "" + vehiclesRegionAdapter.getSelectedRegion().getVehicleType());
//                params.put("fare", "" + vehiclesRegionAdapter.getSelectedRegion().getFare());
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-ScheduleRide", "" + new JSONObject(params));
//
//                Call<ScheduleNewModel> resultCall = apiInterface.scheduleNewRideCallback(params);
//                resultCall.enqueue(new Callback<ScheduleNewModel>() {
//                    @Override
//                    public void onResponse(Call<ScheduleNewModel> call, Response<ScheduleNewModel> response) {
//                        Gson gson = new Gson();
//                        String selectedRegionData = gson.toJson(response.body());
//                        Log.i("INsretSchedule-Response", "" + selectedRegionData);
//                        if (response.body().getFlag() == 143) {
//                            isScheduleON = false;
//                            ConfirmScheduleDialog(response);
//                        } else if (response.body().getFlag() == 103) {
//                            errorDialog("Fail", response.body().getError());
//                        } else if (response.body().getFlag() == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                response.body().getFlag() == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()) {
//
//                            com.inride.client.core.util.Utils.logoutUser(mContext, HomeActivity.this);
//                            cancelFindDriverETATime();
//                        } else if (response.body().getFlag() == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
//                            RR_Loader.setVisibility(View.GONE);
//                            buttonConfirmSchedule.setClickable(true);
//                            buttonConfirmSchedule.setEnabled(true);
//
//                            if (!isDialodShow()) {
//                                somethingWentWrongDialog();
//                            }
//                        } else {
//                            RR_Loader.setVisibility(View.GONE);
//                            buttonConfirmSchedule.setClickable(true);
//                            buttonConfirmSchedule.setEnabled(true);
//                            if (!isDialodShow()) {
//                                somethingWentWrongDialog();
//                            }
//
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<ScheduleNewModel> call, Throwable t) {
//                        RR_Loader.setVisibility(View.GONE);
//                        buttonConfirmSchedule.setClickable(true);
//                        buttonConfirmSchedule.setEnabled(true);
//                        t.printStackTrace();
//                        if (!isDialodShow()) {
//                            somethingWentWrongDialog();
//                        }
//
//                    }
//                });
//            } catch (Exception e) {
//                Constants.BASE_URL = Preferences.get(mContext, Preferences.REMOTE_BASE_URL);
//                e.printStackTrace();
//            }
//        }
//    }
//
//    private void callApiWhereToNearMe() {
//        Log.w("IMRAN", "callApiWhereToNearMeaa");
//        mMap.clear();
//        clearCustomerMarkers();
//
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("drop_location_address", Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + "");
//                params.put("ride_distance", "0");
//                params.put("latitude", currentLatitude + "");
//                params.put("op_drop_latitude", currentLatitude + "");
//                params.put("pickup_location_address", Preferences.get(mContext, Preferences.KEY_SOURCE_NAME));
//                params.put("promo_to_apply", "-1");
//                params.put("ride_time", "0");
//                params.put("requestType", "SEARCH");
//                params.put("op_drop_longitude", currentLongitude + "");
//                params.put("longitude", currentLongitude + "");
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-callApiWhereToNearMe", "" + new JSONObject(params));
//
//                Call<RegionFareModel> resultCall = apiInterface.getRegionFareCallback(params);
//                resultCall.enqueue(new Callback<RegionFareModel>() {
//                    @Override
//                    public void onResponse(Call<RegionFareModel> call, Response<RegionFareModel> response) {
//                        if (!isFromDriver) {
//                            try {
//                                if (response.body().getFlag() == 200) {
//                                    int zoomLevel = (int) mMap.getCameraPosition().zoom;
//                                    if (response.body().getCashback() != null) {
//                                        if (response.body().getCashback().getTitle() != null) {
//                                            swipe_layout.setVisibility(View.VISIBLE);
//                                            llCashBack.setVisibility(View.VISIBLE);
//
//                                            RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) imgCurrentLocation.getLayoutParams();
//                                            int updatedBottomMargin = params.bottomMargin + 200;
//
//                                            params.setMargins(
//                                                    params.leftMargin,
//                                                    params.topMargin,
//                                                    params.rightMargin,
//                                                    updatedBottomMargin
//                                            );
//
//                                            imgCurrentLocation.setLayoutParams(params);
//
//                                            RelativeLayout.LayoutParams paramsGoogleImage = (RelativeLayout.LayoutParams) google_logo.getLayoutParams();
//                                            int updatedBottomMarginGoogle = paramsGoogleImage.bottomMargin + 250;
//
//                                            paramsGoogleImage.setMargins(
//                                                    paramsGoogleImage.leftMargin,
//                                                    paramsGoogleImage.topMargin,
//                                                    paramsGoogleImage.rightMargin,
//                                                    updatedBottomMarginGoogle
//                                            );
//
//
//                                            google_logo.setLayoutParams(paramsGoogleImage);
//
//
//                                            txt_cashbackTitle.setText(response.body().getCashback().getTitle());
//                                            txt_description.setText(response.body().getCashback().getSubDesc());
//
//                                            if (response.body().getCashback().getCashbackeyList().size() > 0) {
//                                                for (int i = 0; i < response.body().getCashback().getCashbackeyList().size(); i++) {
//                                                    if (response.body().getCashback().getCashbackeyList().get(i).getKey().equals("Ride Left")) {
//                                                        txt_ride_left.setText(response.body().getCashback().getCashbackeyList().get(i).getValues());
//                                                    }
//                                                }
//                                            }
//
//                                        } else {
//                                            swipe_layout.setVisibility(View.GONE);
//                                            llCashBack.setVisibility(View.GONE);
//                                            txt_cashbackTitle.setText("");
//                                            txt_description.setText("");
//                                            txt_ride_left.setText("");
//                                        }
//                                    } else {
//                                        Log.w("checkPromoAppliedStrip", "checkPromoAppliedStrip1");
//
//                                        checkPromoAppliedStrip();
//                                        swipe_layout.setVisibility(View.GONE);
//                                        llCashBack.setVisibility(View.GONE);
//                                        txt_cashbackTitle.setText("");
//                                        txt_description.setText("");
//                                        txt_ride_left.setText("");
//                                    }
//
//
//                                    if (mDriverList != null && mDriverList.size() == 0) {
//                                        ArrayList<Driver> mDriverListTemp = (ArrayList<Driver>) response.body().getDrivers();
//                                        for (int i = 0; i < mDriverListTemp.size(); i++) {
//                                            if (mDriverListTemp.get(i).getVehicleType() == mDriverListTemp.get(0).getVehicleType()) {
//                                                mDriverList.add(mDriverListTemp.get(i));
//                                                mDriverList.get(i).setMarker(addCarMarkerAndGet(new LatLng(response.body().getDrivers().get(i).getLatitude(),
//                                                        response.body().getDrivers().get(i).getLongitude())));
//                                                ZoomIcon.setIconAsPerZoomLevelCategory("2", mContext, zoomLevel, mDriverList.get(i), null, null);
//                                            }
//                                        }
//                                    } else {
//                                        Log.e("callApiFindDriverNearMe", "" + mDriverList.size());
//                                        for (int i = 0; i < mDriverList.size(); i++) {
//                                            for (int j = 0; j < response.body().getDrivers().size(); j++) {
//                                                if (Objects.equals(mDriverList.get(i).getDriverId(), response.body().getDrivers().get(j).getDriverId())) {
//                                                    //Log.e("CarMoveee","chall");
//                                                    pastLatLngRide = new LatLng(mDriverList.get(i).getLatitude(),
//                                                            mDriverList.get(i).getLongitude());
//
//                                                    SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
//                                                    String currentDateandTime = sdf.format(new Date());
//
//                                                    //append the new text to the bottom of the TextView
//                                                    tvLogs.append(currentDateandTime + " ~ pastLatLng = " + mDriverList.get(i).getLatitude() + "," +
//                                                            mDriverList.get(i).getLongitude() + "\n**********************\n");
//
//
//                                                    newLatLngRide = new LatLng(response.body().getDrivers().get(j).getLatitude(),
//                                                            response.body().getDrivers().get(j).getLongitude());
//                                                    updateBusLocation("3", pastLatLngRide, newLatLngRide, mDriverList.get(i).getMarker());
//                                                    mDriverList.get(i).setLatitude(response.body().getDrivers().get(j).getLatitude());
//                                                    mDriverList.get(i).setLongitude(response.body().getDrivers().get(j).getLongitude());
//                                                }
//                                            }
//                                        }
//                                    }
//                                } else if (response.body().getFlag() == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                        response.body().getFlag() == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()) {
//
//                                    com.inride.client.core.util.Utils.logoutUser(mContext, HomeActivity.this);
//                                    cancelFindDriverETATime();
//                                } else if (response.body().getFlag() == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
//                                    if (!isDialodShow()) {
//                                        somethingWentWrongDialog();
//                                    }
//
//                                }
//                            } catch (Exception e) {
//                                e.printStackTrace();
//                            }
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<RegionFareModel> call, Throwable t) {
//                        Constants.BASE_URL = Preferences.get(mContext, Preferences.REMOTE_BASE_URL);
//                        t.printStackTrace();
//                        if (!isDialodShow()) {
//                            somethingWentWrongDialog();
//                        }
//
//                    }
//                });
//            } catch (Exception e) {
//                Constants.BASE_URL = Preferences.get(mContext, Preferences.REMOTE_BASE_URL);
//                e.printStackTrace();
//            }
//        }
//    }
//
//    private void callApiWhereToDriverLookUpLoop() {
//        //mMap.clear();
//        clearCustomerMarkers();
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("drop_location_address", Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + "");
//                params.put("ride_distance", "0");
//                params.put("latitude", currentLatitude + "");
//                params.put("op_drop_latitude", currentLatitude + "");
//                params.put("pickup_location_address", Preferences.get(mContext, Preferences.KEY_SOURCE_NAME));
//                params.put("promo_to_apply", "-1");
//                params.put("ride_time", "0");
//                params.put("requestType", "LOOP");
//                params.put("op_drop_longitude", currentLongitude + "");
//                params.put("longitude", currentLongitude + "");
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-callApiWhereToNearMeLoop", "" + new JSONObject(params));
//
//                Call<DriverLookUpModel> resultCall = apiInterface.getDriverLookUpCallback(params);
//                resultCall.enqueue(new Callback<DriverLookUpModel>() {
//                    @Override
//                    public void onResponse(Call<DriverLookUpModel> call, Response<DriverLookUpModel> response) {
//                        if (!isFromDriver) {
//                            int zoomLevel = (int) mMap.getCameraPosition().zoom;
//
//                            try {
//                                if (response.body().getFlag() == 200) {
//
//                                    if (mDriverList != null && mDriverList.size() == 0) {
//
//                                        if (response.body().getData().getDrivers().size() > 0) {
//                                            for (int i = 0; i < response.body().getData().getDrivers().size(); i++) {
//                                                Driver mRegionDriver = new Driver();
//                                                mRegionDriver.setBearing(response.body().getData().getDrivers().get(i).getBearing());
//                                                mRegionDriver.setDriverId(response.body().getData().getDrivers().get(i).getDriverId());
//                                                mRegionDriver.setDistance(response.body().getData().getDrivers().get(i).getDistance());
//                                                mRegionDriver.setRegion_id(response.body().getData().getDrivers().get(i).getRegionId());
//                                                mRegionDriver.setHistoryIcon(response.body().getData().getDrivers().get(i).getHistoryIcon());
//                                                mRegionDriver.setLatitude(response.body().getData().getDrivers().get(i).getLatitude());
//                                                mRegionDriver.setLongitude(response.body().getData().getDrivers().get(i).getLongitude());
//                                                mRegionDriver.setVehicleType(response.body().getData().getDrivers().get(i).getVehicleType());
//                                                mDriverList.add(mRegionDriver);
//                                            }
//                                        }
//
//
//                                        for (int i = 0; i < mDriverList.size(); i++) {
//                                            if (mDriverList.get(i).getVehicleType() == mDriverList.get(0).getVehicleType()) {
//                                                mDriverList.get(i).setMarker(addCarMarkerAndGet(new LatLng(mDriverList.get(i).getLatitude(),
//                                                        mDriverList.get(i).getLongitude())));
//                                                ZoomIcon.setIconAsPerZoomLevelCategory("3", mContext, zoomLevel, mDriverList.get(i), null, null);
//                                            }
//                                        }
//                                    } else {
//
//                                        ArrayList<Driver> mCurrentList = new ArrayList<>();
//                                        mCurrentList.clear();
//
//                                        if (response.body().getData().getDrivers().size() > 0) {
//                                            for (int i = 0; i < response.body().getData().getDrivers().size(); i++) {
//
//                                                if (response.body().getData().getDrivers().get(i).getVehicleType() == response.body().getData().getDrivers().get(0).getVehicleType()) {
//
//                                                    Driver mRegionDriver = new Driver();
//                                                    mRegionDriver.setBearing(response.body().getData().getDrivers().get(i).getBearing());
//                                                    mRegionDriver.setDriverId(response.body().getData().getDrivers().get(i).getDriverId());
//                                                    mRegionDriver.setDistance(response.body().getData().getDrivers().get(i).getDistance());
//                                                    mRegionDriver.setRegion_id(response.body().getData().getDrivers().get(i).getRegionId());
//                                                    mRegionDriver.setHistoryIcon(response.body().getData().getDrivers().get(i).getHistoryIcon());
//                                                    mRegionDriver.setLatitude(response.body().getData().getDrivers().get(i).getLatitude());
//                                                    mRegionDriver.setLongitude(response.body().getData().getDrivers().get(i).getLongitude());
//                                                    mRegionDriver.setVehicleType(response.body().getData().getDrivers().get(i).getVehicleType());
//
//                                                    mRegionDriver.setMarker(addCarMarkerAndGet(new LatLng(response.body().getData().getDrivers().get(i).getLatitude(),
//                                                            response.body().getData().getDrivers().get(i).getLongitude())));
//                                                    mRegionDriver.getMarker().setVisible(false);
//                                                    mRegionDriver.getMarker().setAlpha(0);
//                                                    mCurrentList.add(mRegionDriver);
//
//                                                }
//                                            }
//                                        }
//
//
//                                        // Remove current marker
//                                        for (int i = 0; i < mDriverList.size(); i++) {
//                                            Boolean isAvailable = false;
//                                            for (int j = 0; j < mCurrentList.size(); j++) {
//                                                if (Objects.equals(mDriverList.get(i).getDriverId(), mCurrentList.get(j).getDriverId())) {
//                                                    isAvailable = true;
//
//                                                    pastLatLngRide = new LatLng(mDriverList.get(i).getLatitude(),
//                                                            mDriverList.get(i).getLongitude());
//
//                                                    newLatLngRide = new LatLng(mCurrentList.get(j).getLatitude(),
//                                                            mCurrentList.get(j).getLongitude());
//                                                    updateBusLocation("3", pastLatLngRide, newLatLngRide, mDriverList.get(i).getMarker());
//                                                    mDriverList.get(i).setLatitude(mCurrentList.get(j).getLatitude());
//                                                    mDriverList.get(i).setLongitude(mCurrentList.get(j).getLongitude());
//
//                                                }
//                                            }
//                                            if (isAvailable) {
//                                                Log.e("Priyanshu", "1");
//                                                mDriverList.get(i).getMarker().setVisible(true);
//                                                mDriverList.get(i).getMarker().setAlpha(1);
//                                            } else {
//                                                Log.e("Priyanshu", "2");
//                                                Animator animator = ObjectAnimator.ofFloat(mDriverList.get(i).getMarker(), "alpha", 1f, 0f);
//                                                int finalI = i;
//                                                animator.addListener(new Animator.AnimatorListener() {
//                                                    @Override
//                                                    public void onAnimationEnd(Animator animator) {
//                                                        if (mDriverList.get(finalI).getMarker() != null) {
//                                                            mDriverList.get(finalI).getMarker().setVisible(false);
//                                                            mDriverList.get(finalI).getMarker().setAlpha(0);
//                                                        }
//                                                    }
//
//                                                    @Override
//                                                    public void onAnimationStart(Animator animator) {
//                                                    }
//
//                                                    @Override
//                                                    public void onAnimationCancel(Animator animator) {
//                                                    }
//
//                                                    @Override
//                                                    public void onAnimationRepeat(Animator animator) {
//                                                    }
//                                                });
//                                                animator.setDuration(500).start();
//                                            }
//                                        }
//
//                                        // Add New Marker
//                                        for (int i = 0; i < mCurrentList.size(); i++) {
//                                            Boolean isAvailable = false;
//                                            for (int j = 0; j < mDriverList.size(); j++) {
//                                                if (Objects.equals(mDriverList.get(j).getDriverId(), mCurrentList.get(i).getDriverId())) {
//                                                    isAvailable = true;
//                                                }
//                                            }
//                                            if (!isAvailable) {
//                                                Log.e("Priyanshu", "3");
//                                                mDriverList.add(mCurrentList.get(i));
//                                                ObjectAnimator.ofFloat(mCurrentList.get(i).getMarker(), "alpha", 0f, 1f);
//
//                                            }
//                                        }
//                                    }
//
//                                } else if (response.body().getFlag() == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                        response.body().getFlag() == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()) {
//
//                                    com.inride.client.core.util.Utils.logoutUser(mContext, HomeActivity.this);
//                                    cancelFindDriverETATime();
//                                } else if (response.body().getFlag() == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
//                                    if (!isDialodShow()) {
//                                        somethingWentWrongDialog();
//                                    }
//
//                                }
//                            } catch (Exception e) {
//                                e.printStackTrace();
//                            }
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<DriverLookUpModel> call, Throwable t) {
//                        Constants.BASE_URL = Preferences.get(mContext, Preferences.REMOTE_BASE_URL);
//                        Log.e("AithFailure", "500");
//                        t.printStackTrace();
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    private void callApiGetRegionFare() {
//        //mMap.clear();
//        //clearCustomerMarkers();
//        isPromoVisible = false;
//        if (MyApplication.getInstance().isOnline()) {
//            shimmerLayout.setVisibility(View.VISIBLE);
//            shimmer_view_container_car_list.setVisibility(View.VISIBLE);
//            shimmer_view_container_car_list.startShimmer();
//            shimmer_view_container_two.startShimmer();
//            shimmer_view_dialogFindDriverConfirm.setVisibility(View.VISIBLE);
//            recyclerViewVehicle.setVisibility(View.GONE);
//            recyclerViewVehicleSecond.setVisibility(View.GONE);
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("ride_distance", "0");
//
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("drop_location_address", Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + "");
//                params.put("latitude", sourceLatitude + "");
//                params.put("op_drop_latitude", destinationLatitude + "");
//                params.put("pickup_location_address", Preferences.get(mContext, Preferences.KEY_SOURCE_NAME));
//                params.put("op_drop_longitude", destinationLongitude + "");
//                params.put("longitude", sourceLongitude + "");
//
//                params.put("ride_time", "0");
//                params.put("requestType", "SEARCH");
//
//                if (isScheduleON) {
//                    params.put("start_date", scheduleDateTimeFormate);
//                    params.put("promo_to_apply", "-1");
//                    params.put("promo_applied", "0");
//                } else {
//                    if (appliedPromo != 0) {
//                        params.put("promo_to_apply", appliedPromo + "");
//                        params.put("promo_applied", "1");
//                    } else {
//                        params.put("promo_to_apply", "-1");
//                        params.put("promo_applied", "0");
//                    }
//                }
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-callApiGetRegionFare", "" + new JSONObject(params));
//
//                Call<RegionFareModel> resultCall = apiInterface.getRegionFareCallback(params);
//                resultCall.enqueue(new Callback<RegionFareModel>() {
//                    @Override
//                    public void onResponse(Call<RegionFareModel> call, Response<RegionFareModel> response) {
//                        Gson gson = new Gson();
//                        String selectedRegionData = gson.toJson(response.body());
//                        Log.i("FindADriver-Response", "" + selectedRegionData);
//
//                        if (isFromDriver) {
//                            shimmerLayout.stopShimmer();
//                            shimmer_view_container_car_list.stopShimmer();
//                            shimmer_view_container_two.stopShimmer();
//
//                            shimmerLayout.setVisibility(View.GONE);
//                            shimmer_view_container_car_list.setVisibility(View.GONE);
//                            shimmer_view_dialogFindDriverConfirm.setVisibility(View.GONE);
//                            Gson gsons = new Gson();
//                            String successResponses = gsons.toJson(response.body());
//                            Log.i("ResionFare", successResponses);
//
//                            //AmanShimmer
//                            try {
//                                if (response.body().getFlag() == 200) {
//                                    imgCurrentLocation.setVisibility(View.VISIBLE);
//                                    google_logo.setVisibility(View.VISIBLE);
//                                    // Gson gson = new Gson();
//                                    //String successResponse = gson.toJson(response.body());
//                                    rideTime = response.body().getCustomerrideTime() + "";
//                                    rideDistance = response.body().getCustomerRideDistance() + "";
//                                    mCurrency = response.body().getCurrency();
//                                    recyclerViewVehicle.setVisibility(View.GONE);
//                                    recyclerViewVehicleSecond.setVisibility(View.VISIBLE);
//                                    rr_paymentView.setVisibility(View.VISIBLE);
//
//                                    if (response.body().getCashback() != null) {
//                                        if (response.body().getCashback().getTitle() != null) {
//                                            isPromoVisible = true;
//                                            swipe_layout_driver.setVisibility(View.VISIBLE);
//                                            llCashBackDriver.setVisibility(View.VISIBLE);
//
//                                            txt_cashbackTitle_driver.setText(response.body().getCashback().getTitle());
//                                            txt_description_driver.setText(response.body().getCashback().getSubDesc());
//
//                                            if (response.body().getCashback().getCashbackeyList().size() > 0) {
//                                                for (int i = 0; i < response.body().getCashback().getCashbackeyList().size(); i++) {
//                                                    if (response.body().getCashback().getCashbackeyList().get(i).getKey().equals("Ride Left")) {
//                                                        txt_ride_left_driver.setText(response.body().getCashback().getCashbackeyList().get(i).getValues());
//                                                    }
//                                                }
//                                            }
//
//                                        } else {
//                                            swipe_layout_driver.setVisibility(View.GONE);
//                                            llCashBackDriver.setVisibility(View.GONE);
//                                            txt_cashbackTitle_driver.setText("");
//                                            txt_description_driver.setText("");
//                                            txt_ride_left_driver.setText("");
//                                        }
//                                    } else {
//                                        swipe_layout_driver.setVisibility(View.GONE);
//                                        llCashBackDriver.setVisibility(View.GONE);
//                                        txt_cashbackTitle_driver.setText("");
//                                        txt_description_driver.setText("");
//                                        txt_ride_left_driver.setText("");
//                                    }
//
//                                    if (response.body().getRegions().size() > 0) {
//
//                                        if (regions.size() > 0) {
//                                            for (int i = 0; i < regions.size(); i++) {
//                                                int regId = regions.get(i).getRegionId();
//                                                boolean isOldSelected = regions.get(i).isSelected();
//
//                                                for (int j = 0; j < response.body().getRegions().size(); j++) {
//                                                    int id = response.body().getRegions().get(j).getRegionId();
//                                                    int rideTime = response.body().getRegions().get(j).getRideTime();
//                                                    int resionCar = response.body().getRegions().get(j).getNearestDriverEta();
//
//                                                    int maxppl = response.body().getRegions().get(j).getMaxPeople();
//                                                    int fare = response.body().getRegions().get(j).getFare();
//                                                    double fare_min = response.body().getRegions().get(j).getMinFare();
//                                                    int fare_max = response.body().getRegions().get(j).getMaxFare();
//                                                    int promo_applied = response.body().getRegions().get(j).getPromo_applied();
//                                                    double promo_fare = 0;
//                                                    if (response.body().getRegions().get(j).getAfter_promo_fare() != null) {
//                                                        promo_fare = response.body().getRegions().get(j).getAfter_promo_fare();
//                                                    }
//
//                                                    if (regId == id) {
//                                                        regions.get(i).setSelected(isOldSelected);
//                                                        regions.get(i).setRideTime(rideTime);
//                                                        regions.get(i).setMaxPeople(maxppl);
//                                                        regions.get(i).setFare(fare);
//                                                        regions.get(i).setMinFare(fare_min);
//                                                        regions.get(i).setMaxFare(fare_max);
//                                                        regions.get(i).setPromo_applied(promo_applied);
//                                                        regions.get(i).setAfter_promo_fare(promo_fare);
//
//                                                        if (resionCar == 0) {
//                                                            regions.get(i).setBusy(true);
//                                                            regions.get(i).setNearestDriverEta(resionCar);
//                                                        } else {
//                                                            regions.get(i).setBusy(false);
//                                                            regions.get(i).setNearestDriverEta(resionCar);
//                                                        }
//                                                    }
//                                                }
//                                            }
//                                            vehiclesRegionAdapter.notifyDataSetChanged();
//                                        }
//                                        if (Oldregions.size() > 0) {
//                                            for (int i = 0; i < Oldregions.size(); i++) {
//                                                int regId = Oldregions.get(i).getRegionId();
//                                                boolean isOldSelected = Oldregions.get(i).isSelected();
//                                                for (int j = 0; j < response.body().getRegions().size(); j++) {
//                                                    int id = response.body().getRegions().get(j).getRegionId();
//                                                    int rideTime = response.body().getRegions().get(j).getRideTime();
//                                                    int resionCar = response.body().getRegions().get(j).getNearestDriverEta();
//
//                                                    int maxppl = response.body().getRegions().get(j).getMaxPeople();
//                                                    int fare = response.body().getRegions().get(j).getFare();
//                                                    double fare_min = response.body().getRegions().get(j).getMinFare();
//                                                    int fare_max = response.body().getRegions().get(j).getMaxFare();
//                                                    int promo_applied = response.body().getRegions().get(j).getPromo_applied();
//                                                    double promo_fare = 0;
//                                                    if (response.body().getRegions().get(j).getAfter_promo_fare() != null) {
//                                                        promo_fare = response.body().getRegions().get(j).getAfter_promo_fare();
//                                                    }
//
//
//                                                    if (regId == id) {
//
//                                                        Oldregions.get(i).setSelected(isOldSelected);
//                                                        Oldregions.get(i).setRideTime(rideTime);
//
//                                                        Oldregions.get(i).setMaxPeople(maxppl);
//                                                        Oldregions.get(i).setFare(fare);
//                                                        Oldregions.get(i).setMinFare(fare_min);
//                                                        Oldregions.get(i).setMaxFare(fare_max);
//                                                        Oldregions.get(i).setPromo_applied(promo_applied);
//                                                        Oldregions.get(i).setAfter_promo_fare(promo_fare);
//
//
//                                                        if (resionCar == 0) {
//                                                            Oldregions.get(i).setBusy(true);
//                                                            Oldregions.get(i).setNearestDriverEta(resionCar);
//                                                        } else {
//                                                            Oldregions.get(i).setBusy(false);
//                                                            Oldregions.get(i).setNearestDriverEta(resionCar);
//                                                        }
//                                                    }
//                                                }
//                                            }
//                                            // vehiclesRegionAdapter.notifyDataSetChanged();
//                                        }
//                                        if (Secondregions.size() > 0) {
//                                            for (int i = 0; i < Secondregions.size(); i++) {
//                                                int regId = Secondregions.get(i).getRegionId();
//                                                boolean isOldSelected = Secondregions.get(i).isSelected();
//                                                for (int j = 0; j < response.body().getRegions().size(); j++) {
//                                                    int id = response.body().getRegions().get(j).getRegionId();
//                                                    int rideTime = response.body().getRegions().get(j).getRideTime();
//                                                    int resionCar = response.body().getRegions().get(j).getNearestDriverEta();
//
//
//                                                    int maxppl = response.body().getRegions().get(j).getMaxPeople();
//                                                    int fare = response.body().getRegions().get(j).getFare();
//                                                    double fare_min = response.body().getRegions().get(j).getMinFare();
//                                                    int fare_max = response.body().getRegions().get(j).getMaxFare();
//                                                    int promo_applied = response.body().getRegions().get(j).getPromo_applied();
//                                                    double promo_fare = 0;
//                                                    if (response.body().getRegions().get(j).getAfter_promo_fare() != null) {
//                                                        promo_fare = response.body().getRegions().get(j).getAfter_promo_fare();
//                                                    }
//
//
//                                                    if (regId == id) {
//
//                                                        Secondregions.get(i).setSelected(isOldSelected);
//                                                        Secondregions.get(i).setRideTime(rideTime);
//
//                                                        Secondregions.get(i).setMaxPeople(maxppl);
//                                                        Secondregions.get(i).setFare(fare);
//                                                        Secondregions.get(i).setMinFare(fare_min);
//                                                        Secondregions.get(i).setMaxFare(fare_max);
//                                                        Secondregions.get(i).setPromo_applied(promo_applied);
//                                                        Secondregions.get(i).setAfter_promo_fare(promo_fare);
//
//
//                                                        if (resionCar == 0) {
//                                                            Secondregions.get(i).setBusy(true);
//                                                            Secondregions.get(i).setNearestDriverEta(resionCar);
//                                                        } else {
//                                                            Secondregions.get(i).setBusy(false);
//                                                            Secondregions.get(i).setNearestDriverEta(resionCar);
//                                                        }
//                                                    }
//                                                }
//                                            }
//                                            vehiclesSecondRegionAdapter.notifyDataSetChanged();
//                                        }
//
//                                        if (Oldregions.size() == 0) {
//                                            for (int i = 0; i < response.body().getRegions().size(); i++) {
//                                                Oldregions.add(i, response.body().getRegions().get(i));
//                                                regions.add(i, response.body().getRegions().get(i));
//                                            }
//
//                                            for (int i = 0; i < response.body().getRegions().size(); i++) {
//                                                if (i <= 1) {
//                                                    Secondregions.add(i, response.body().getRegions().get(i));
//                                                }
//                                            }
//
//                                            vehiclesSecondRegionAdapter = new VehiclesSecondRegionAdapter(mContext, getSupportFragmentManager(),
//                                                    Secondregions,
//                                                    response.body().getCurrency(), behaviorConfirm, Oldregions, regions, isScheduleON);
//                                            vehiclesRegionAdapter = new VehiclesRegionAdapter(mContext, getSupportFragmentManager(),
//                                                    regions,
//                                                    response.body().getCurrency(), behaviorConfirm, Oldregions, Secondregions, vehiclesSecondRegionAdapter, isScheduleON);
//
//                                            recyclerViewVehicle.setAdapter(vehiclesRegionAdapter);
//                                            recyclerViewVehicleSecond.setAdapter(vehiclesSecondRegionAdapter);
//                                        }
//
//                                    }
//
//                                    btnConfirmRequestDisabled.setVisibility(View.GONE);
//                                    if (isScheduleON) {
//                                        buttonConfirmSchedule.setVisibility(View.VISIBLE);
//                                        buttonConfirmRequest.setVisibility(View.GONE);
//                                    } else {
//                                        buttonConfirmRequest.setVisibility(View.VISIBLE);
//                                        buttonConfirmSchedule.setVisibility(View.GONE);
//
//                                    }
//
//                                    changeTimeInMarkerRegion("1", response.body().getRegions(), 0);
//                                    int zoomLevel = (int) mMap.getCameraPosition().zoom;
//
//                                    Log.i("mDriverListSize", "" + mDriverList.size());
//
//
//                                    if (mDriverList != null && mDriverList.size() == 0) {
//                                        mDriverList = (ArrayList<Driver>) response.body().getDrivers();
//                                        for (int i = 0; i < mDriverList.size(); i++) {
//                                            mDriverList.get(i).setMarker(addCarMarkerAndGet(new LatLng(response.body().getDrivers().get(i).getLatitude(),
//                                                    response.body().getDrivers().get(i).getLongitude())));
//                                            ZoomIcon.setIconAsPerZoomLevelCategory("4", mContext, zoomLevel, mDriverList.get(i), null, null);
//                                        }
//                                    }
//                                } else if (response.body().getFlag() == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                        response.body().getFlag() == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()) {
//
//                                    com.inride.client.core.util.Utils.logoutUser(mContext, HomeActivity.this);
//                                    cancelFindDriverETATime();
//                                } else if (response.body().getFlag() == 204 || response.body().getFlag() == 205 || response.body().getFlag() == 206) {
//                                    isToLong = true;
//                                    no_regionDriver_info_layout.setVisibility(View.VISIBLE);
//                                    imgCurrentLocation.setVisibility(View.GONE);
//                                    tvNodriver_Title.setText(response.body().getMessage());
//                                    LatLng sydney1 = new LatLng(sourceLatitude, sourceLongitude);
//                                    LatLng sydney2 = new LatLng(destinationLatitude, destinationLongitude);
//                                    showCurvedPolyline(sydney1, sydney2, 5);
//                                } else if (response.body().getFlag() == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
//                                    if (!isDialodShow()) {
//                                        somethingWentWrongDialog();
//                                    }
//
//                                }
//                            } catch (Exception e) {
//                                e.printStackTrace();
//                            }
//
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<RegionFareModel> call, Throwable t) {
//                        shimmerLayout.stopShimmer();
//                        shimmerLayout.setVisibility(View.GONE);
//                        shimmer_view_dialogFindDriverConfirm.setVisibility(View.GONE);
//                        t.printStackTrace();
//                        if (!isDialodShow()) {
//                            somethingWentWrongDialog();
//                        }
//
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    private void callApiGetRegionFareFromSchedule() {
//        //mMap.clear();
//        //clearCustomerMarkers();
//
//        if (MyApplication.getInstance().isOnline()) {
//           /* shimmerLayout.setVisibility(View.VISIBLE);
//            shimmer_view_container_car_list.setVisibility(View.VISIBLE);
//            shimmer_view_container_car_list.startShimmer();
//            shimmer_view_container_two.startShimmer();
//            shimmer_view_dialogFindDriverConfirm.setVisibility(View.VISIBLE);
//            recyclerViewVehicle.setVisibility(View.GONE);
//            recyclerViewVehicleSecond.setVisibility(View.GONE);*/
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("drop_location_address", Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + "");
//                params.put("ride_distance", "0");
//                params.put("latitude", sourceLatitude + "");
//                params.put("op_drop_latitude", destinationLatitude + "");
//                params.put("pickup_location_address", Preferences.get(mContext, Preferences.KEY_SOURCE_NAME));
//                params.put("ride_time", "0");
//                params.put("requestType", "SEARCH");
//
//                if (isScheduleON) {
//                    params.put("start_date", scheduleDateTimeFormate);
//                    params.put("promo_to_apply", "-1");
//                    params.put("promo_applied", "0");
//                } else {
//                    if (appliedPromo != 0) {
//                        params.put("promo_to_apply", appliedPromo + "");
//                        params.put("promo_applied", "1");
//                    } else {
//                        params.put("promo_to_apply", "-1");
//                        params.put("promo_applied", "0");
//                    }
//                }
//
//                params.put("op_drop_longitude", destinationLongitude + "");
//                params.put("longitude", sourceLongitude + "");
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-callApiGetRegionFare", "" + new JSONObject(params));
//
//                Call<RegionFareModel> resultCall = apiInterface.getRegionFareCallback(params);
//                resultCall.enqueue(new Callback<RegionFareModel>() {
//                    @Override
//                    public void onResponse(Call<RegionFareModel> call, Response<RegionFareModel> response) {
//                        Gson gson = new Gson();
//                        String selectedRegionData = gson.toJson(response.body());
//                        Log.i("FindADriver-Response", "" + selectedRegionData);
//
//                        if (isFromDriver) {
//                            regions.clear();
//                            Oldregions.clear();
//                            Secondregions.clear();
//                            shimmerLayout.stopShimmer();
//                            shimmer_view_container_car_list.stopShimmer();
//                            shimmer_view_container_two.stopShimmer();
//
//                            shimmerLayout.setVisibility(View.GONE);
//                            shimmer_view_container_car_list.setVisibility(View.GONE);
//                            shimmer_view_dialogFindDriverConfirm.setVisibility(View.GONE);
//                            Gson gsons = new Gson();
//                            String successResponses = gsons.toJson(response.body());
//                            Log.i("ResionFare", successResponses);
//
//                            //AmanShimmer
//                            try {
//                                if (response.body().getFlag() == 200) {
//
//                                    if (mDriverList.size() > 0) {
//                                        for (int i = 0; i < mDriverList.size(); i++) {
//                                            mDriverList.get(i).getMarker().remove();
//                                        }
//                                    }
//                                    mDriverList.clear();
//
//
//                                    imgCurrentLocation.setVisibility(View.VISIBLE);
//                                    google_logo.setVisibility(View.VISIBLE);
//                                    // Gson gson = new Gson();
//                                    //String successResponse = gson.toJson(response.body());
//                                    rideTime = response.body().getCustomerrideTime() + "";
//                                    rideDistance = response.body().getCustomerRideDistance() + "";
//                                    mCurrency = response.body().getCurrency();
//                                    recyclerViewVehicle.setVisibility(View.GONE);
//                                    recyclerViewVehicleSecond.setVisibility(View.VISIBLE);
//                                    rr_paymentView.setVisibility(View.VISIBLE);
//
//
//                                    if (response.body().getRegions().size() > 0) {
//
//                                        if (regions.size() > 0) {
//                                            for (int i = 0; i < regions.size(); i++) {
//                                                int regId = regions.get(i).getRegionId();
//                                                boolean isOldSelected = regions.get(i).isSelected();
//
//                                                for (int j = 0; j < response.body().getRegions().size(); j++) {
//                                                    int id = response.body().getRegions().get(j).getRegionId();
//                                                    int rideTime = response.body().getRegions().get(j).getRideTime();
//                                                    int resionCar = response.body().getRegions().get(j).getNearestDriverEta();
//
//                                                    int maxppl = response.body().getRegions().get(j).getMaxPeople();
//                                                    int fare = response.body().getRegions().get(j).getFare();
//                                                    double fare_min = response.body().getRegions().get(j).getMinFare();
//                                                    int fare_max = response.body().getRegions().get(j).getMaxFare();
//                                                    int promo_applied = response.body().getRegions().get(j).getPromo_applied();
//                                                    double promo_fare = 0;
//                                                    if (response.body().getRegions().get(j).getAfter_promo_fare() != null) {
//                                                        promo_fare = response.body().getRegions().get(j).getAfter_promo_fare();
//                                                    }
//
//                                                    if (regId == id) {
//
//                                                        regions.get(i).setSelected(isOldSelected);
//                                                        regions.get(i).setRideTime(rideTime);
//                                                        regions.get(i).setMaxPeople(maxppl);
//                                                        regions.get(i).setFare(fare);
//                                                        regions.get(i).setMinFare(fare_min);
//                                                        regions.get(i).setMaxFare(fare_max);
//                                                        regions.get(i).setPromo_applied(promo_applied);
//                                                        regions.get(i).setAfter_promo_fare(promo_fare);
//
//                                                        if (resionCar == 0) {
//                                                            regions.get(i).setBusy(true);
//                                                            regions.get(i).setNearestDriverEta(resionCar);
//                                                        } else {
//                                                            regions.get(i).setBusy(false);
//                                                            regions.get(i).setNearestDriverEta(resionCar);
//                                                        }
//                                                    }
//                                                }
//                                            }
//                                            vehiclesRegionAdapter.notifyDataSetChanged();
//                                        }
//
//                                        if (Oldregions.size() > 0) {
//                                            for (int i = 0; i < Oldregions.size(); i++) {
//                                                int regId = Oldregions.get(i).getRegionId();
//                                                boolean isOldSelected = Oldregions.get(i).isSelected();
//                                                for (int j = 0; j < response.body().getRegions().size(); j++) {
//                                                    int id = response.body().getRegions().get(j).getRegionId();
//                                                    int rideTime = response.body().getRegions().get(j).getRideTime();
//                                                    int resionCar = response.body().getRegions().get(j).getNearestDriverEta();
//
//                                                    int maxppl = response.body().getRegions().get(j).getMaxPeople();
//                                                    int fare = response.body().getRegions().get(j).getFare();
//                                                    double fare_min = response.body().getRegions().get(j).getMinFare();
//                                                    int fare_max = response.body().getRegions().get(j).getMaxFare();
//                                                    int promo_applied = response.body().getRegions().get(j).getPromo_applied();
//                                                    double promo_fare = 0;
//                                                    if (response.body().getRegions().get(j).getAfter_promo_fare() != null) {
//                                                        promo_fare = response.body().getRegions().get(j).getAfter_promo_fare();
//                                                    }
//
//                                                    if (regId == id) {
//
//                                                        Oldregions.get(i).setSelected(isOldSelected);
//                                                        Oldregions.get(i).setRideTime(rideTime);
//
//                                                        Oldregions.get(i).setMaxPeople(maxppl);
//                                                        Oldregions.get(i).setFare(fare);
//                                                        Oldregions.get(i).setMinFare(fare_min);
//                                                        Oldregions.get(i).setMaxFare(fare_max);
//                                                        Oldregions.get(i).setPromo_applied(promo_applied);
//                                                        Oldregions.get(i).setAfter_promo_fare(promo_fare);
//
//
//                                                        if (resionCar == 0) {
//                                                            Oldregions.get(i).setBusy(true);
//                                                            Oldregions.get(i).setNearestDriverEta(resionCar);
//                                                        } else {
//                                                            Oldregions.get(i).setBusy(false);
//                                                            Oldregions.get(i).setNearestDriverEta(resionCar);
//                                                        }
//                                                    }
//                                                }
//                                            }
//                                            // vehiclesRegionAdapter.notifyDataSetChanged();
//                                        }
//                                        if (Secondregions.size() > 0) {
//                                            for (int i = 0; i < Secondregions.size(); i++) {
//                                                int regId = Secondregions.get(i).getRegionId();
//                                                boolean isOldSelected = Secondregions.get(i).isSelected();
//                                                for (int j = 0; j < response.body().getRegions().size(); j++) {
//                                                    int id = response.body().getRegions().get(j).getRegionId();
//                                                    int rideTime = response.body().getRegions().get(j).getRideTime();
//                                                    int resionCar = response.body().getRegions().get(j).getNearestDriverEta();
//
//
//                                                    int maxppl = response.body().getRegions().get(j).getMaxPeople();
//                                                    int fare = response.body().getRegions().get(j).getFare();
//                                                    double fare_min = response.body().getRegions().get(j).getMinFare();
//                                                    int fare_max = response.body().getRegions().get(j).getMaxFare();
//                                                    int promo_applied = response.body().getRegions().get(j).getPromo_applied();
//                                                    double promo_fare = 0;
//                                                    if (response.body().getRegions().get(j).getAfter_promo_fare() != null) {
//                                                        promo_fare = response.body().getRegions().get(j).getAfter_promo_fare();
//                                                    }
//
//                                                    if (regId == id) {
//
//                                                        Secondregions.get(i).setSelected(isOldSelected);
//                                                        Secondregions.get(i).setRideTime(rideTime);
//
//                                                        Secondregions.get(i).setMaxPeople(maxppl);
//                                                        Secondregions.get(i).setFare(fare);
//                                                        Secondregions.get(i).setMinFare(fare_min);
//                                                        Secondregions.get(i).setMaxFare(fare_max);
//                                                        Secondregions.get(i).setPromo_applied(promo_applied);
//                                                        Secondregions.get(i).setAfter_promo_fare(promo_fare);
//
//
//                                                        if (resionCar == 0) {
//                                                            Secondregions.get(i).setBusy(true);
//                                                            Secondregions.get(i).setNearestDriverEta(resionCar);
//                                                        } else {
//                                                            Secondregions.get(i).setBusy(false);
//                                                            Secondregions.get(i).setNearestDriverEta(resionCar);
//                                                        }
//                                                    }
//                                                }
//                                            }
//                                            vehiclesSecondRegionAdapter.notifyDataSetChanged();
//                                        }
//                                        if (Oldregions.size() == 0) {
//                                            for (int i = 0; i < response.body().getRegions().size(); i++) {
//
//                                                Oldregions.add(i, response.body().getRegions().get(i));
//                                                regions.add(i, response.body().getRegions().get(i));
//                                            }
//
//                                            for (int i = 0; i < response.body().getRegions().size(); i++) {
//
//                                                if (i <= 2) {
//                                                    Secondregions.add(i, response.body().getRegions().get(i));
//                                                }
//                                            }
//
//                                            vehiclesSecondRegionAdapter = new VehiclesSecondRegionAdapter(mContext, getSupportFragmentManager(),
//                                                    Secondregions,
//                                                    response.body().getCurrency(), behaviorConfirm, Oldregions, regions, isScheduleON);
//                                            vehiclesRegionAdapter = new VehiclesRegionAdapter(mContext, getSupportFragmentManager(),
//                                                    regions,
//                                                    response.body().getCurrency(), behaviorConfirm, Oldregions, Secondregions, vehiclesSecondRegionAdapter, isScheduleON);
//
//                                            recyclerViewVehicle.setAdapter(vehiclesRegionAdapter);
//                                            recyclerViewVehicleSecond.setAdapter(vehiclesSecondRegionAdapter);
//                                        }
//
//                                    }
//
//                                    btnConfirmRequestDisabled.setVisibility(View.GONE);
//                                    if (isScheduleON) {
//                                        buttonConfirmSchedule.setVisibility(View.VISIBLE);
//                                        buttonConfirmRequest.setVisibility(View.GONE);
//                                    } else {
//                                        buttonConfirmRequest.setVisibility(View.VISIBLE);
//                                        buttonConfirmSchedule.setVisibility(View.GONE);
//
//                                    }
//
//                                    changeTimeInMarkerRegion("2", response.body().getRegions(), 0);
//                                    int zoomLevel = (int) mMap.getCameraPosition().zoom;
//
//                                    Log.i("mDriverListSize", "" + mDriverList.size());
//
//
//                                    if (mDriverList != null && mDriverList.size() == 0) {
//                                        mDriverList = (ArrayList<Driver>) response.body().getDrivers();
//                                        for (int i = 0; i < mDriverList.size(); i++) {
//                                            mDriverList.get(i).setMarker(addCarMarkerAndGet(new LatLng(response.body().getDrivers().get(i).getLatitude(),
//                                                    response.body().getDrivers().get(i).getLongitude())));
//                                            ZoomIcon.setIconAsPerZoomLevelCategory("4", mContext, zoomLevel, mDriverList.get(i), null, null);
//                                        }
//                                    }
//                                } else if (response.body().getFlag() == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                        response.body().getFlag() == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()) {
//
//                                    com.inride.client.core.util.Utils.logoutUser(mContext, HomeActivity.this);
//                                    cancelFindDriverETATime();
//                                } else if (response.body().getFlag() == 204 || response.body().getFlag() == 205 || response.body().getFlag() == 206) {
//                                    isToLong = true;
//                                    no_regionDriver_info_layout.setVisibility(View.VISIBLE);
//                                    imgCurrentLocation.setVisibility(View.GONE);
//                                    tvNodriver_Title.setText(response.body().getMessage());
//                                    LatLng sydney1 = new LatLng(sourceLatitude, sourceLongitude);
//                                    LatLng sydney2 = new LatLng(destinationLatitude, destinationLongitude);
//                                    showCurvedPolyline(sydney1, sydney2, 5);
//                                } else if (response.body().getFlag() == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
//                                    if (!isDialodShow()) {
//                                        somethingWentWrongDialog();
//                                    }
//
//                                }
//                            } catch (Exception e) {
//                                e.printStackTrace();
//                            }
//
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<RegionFareModel> call, Throwable t) {
//                        shimmerLayout.stopShimmer();
//                        shimmerLayout.setVisibility(View.GONE);
//                        shimmer_view_dialogFindDriverConfirm.setVisibility(View.GONE);
//                        t.printStackTrace();
//                        if (!isDialodShow()) {
//                            somethingWentWrongDialog();
//                        }
//
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    private void callGetDriverLookUpLoop() {
//        Log.w("IMRAN", "callGetRegionFareLoop");
//
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("drop_location_address", Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + "");
//                params.put("ride_distance", rideDistance);
//                params.put("latitude", sourceLatitude + "");
//                params.put("op_drop_latitude", destinationLatitude + "");
//                params.put("pickup_location_address", Preferences.get(mContext, Preferences.KEY_SOURCE_NAME));
//                params.put("ride_time", rideTime);
//                params.put("requestType", "LOOP");
//                params.put("op_drop_longitude", destinationLongitude + "");
//                params.put("longitude", sourceLongitude + "");
//
//                if (isScheduleON) {
//                    params.put("start_date", scheduleDateTimeFormate);
//                    params.put("promo_to_apply", "-1");
//                    params.put("promo_applied", "0");
//                } else {
//                    if (appliedPromo != 0) {
//                        params.put("promo_to_apply", appliedPromo + "");
//                        params.put("promo_applied", "1");
//                    } else {
//                        params.put("promo_to_apply", "-1");
//                        params.put("promo_applied", "0");
//                    }
//                }
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-Prams-Aman", "" + new JSONObject(params));
//
//                Call<DriverLookUpModel> resultCall = apiInterface.getDriverLookUpCallback(params);
//                resultCall.enqueue(new Callback<DriverLookUpModel>() {
//                    @Override
//                    public void onResponse(Call<DriverLookUpModel> call, Response<DriverLookUpModel> response) {
//                        Gson gson = new Gson();
//                        String selectedRegionData = gson.toJson(response.body());
//                        Log.i("FindADriver-Response-Aman", "" + selectedRegionData);
//                        if (isFromDriver) {
//                            try {
//                                if (response.body().getFlag() == 200) {
//
//                                    if (response.body().getData().getActiveRegions().size() > 0) {
//                                        if (regions.size() > 0) {
//                                            for (int i = 0; i < regions.size(); i++) {
//                                                int regId = regions.get(i).getRegionId();
//                                                boolean isOldSelected = regions.get(i).isSelected();
//
//                                                for (int j = 0; j < response.body().getData().getActiveRegions().size(); j++) {
//                                                    int id = response.body().getData().getActiveRegions().get(j).getRegionId();
//                                                    int resionCar = response.body().getData().getActiveRegions().get(j).getNearestDriverEta();
//
//                                                    if (regId == id) {
//
//                                                        regions.get(i).setSelected(isOldSelected);
//                                                        if (resionCar == 0) {
//                                                            regions.get(i).setBusy(true);
//                                                            regions.get(i).setNearestDriverEta(resionCar);
//                                                        } else {
//                                                            regions.get(i).setBusy(false);
//                                                            regions.get(i).setNearestDriverEta(resionCar);
//                                                        }
//                                                    }
//                                                }
//                                            }
//                                            vehiclesRegionAdapter.notifyDataSetChanged();
//                                        }
//                                        if (Oldregions.size() > 0) {
//                                            for (int i = 0; i < Oldregions.size(); i++) {
//                                                int regId = Oldregions.get(i).getRegionId();
//                                                boolean isOldSelected = Oldregions.get(i).isSelected();
//                                                for (int j = 0; j < response.body().getData().getActiveRegions().size(); j++) {
//                                                    int id = response.body().getData().getActiveRegions().get(j).getRegionId();
//                                                    int resionCar = response.body().getData().getActiveRegions().get(j).getNearestDriverEta();
//
//                                                    if (regId == id) {
//
//                                                        Oldregions.get(i).setSelected(isOldSelected);
//                                                        if (resionCar == 0) {
//                                                            Oldregions.get(i).setBusy(true);
//                                                            Oldregions.get(i).setNearestDriverEta(resionCar);
//                                                        } else {
//                                                            Oldregions.get(i).setBusy(false);
//                                                            Oldregions.get(i).setNearestDriverEta(resionCar);
//                                                        }
//                                                    }
//                                                }
//                                            }
//                                            // vehiclesRegionAdapter.notifyDataSetChanged();
//                                        }
//                                        if (Secondregions.size() > 0) {
//                                            for (int i = 0; i < Secondregions.size(); i++) {
//                                                int regId = Secondregions.get(i).getRegionId();
//                                                boolean isOldSelected = Secondregions.get(i).isSelected();
//                                                for (int j = 0; j < response.body().getData().getActiveRegions().size(); j++) {
//                                                    int id = response.body().getData().getActiveRegions().get(j).getRegionId();
//                                                    int resionCar = response.body().getData().getActiveRegions().get(j).getNearestDriverEta();
//
//                                                    if (regId == id) {
//
//                                                        Secondregions.get(i).setSelected(isOldSelected);
//                                                        if (resionCar == 0) {
//                                                            Secondregions.get(i).setBusy(true);
//                                                            Secondregions.get(i).setNearestDriverEta(resionCar);
//                                                        } else {
//                                                            Secondregions.get(i).setBusy(false);
//                                                            Secondregions.get(i).setNearestDriverEta(resionCar);
//                                                        }
//                                                    }
//                                                }
//                                            }
//                                            vehiclesSecondRegionAdapter.notifyDataSetChanged();
//                                        }
//
//                                    } else {
//                                        if (regions != null && regions.size() > 0) {
//                                            for (int i = 0; i < regions.size(); i++) {
//                                                regions.get(i).setNearestDriverEta(0);
//                                                regions.get(i).setBusy(true);
//                                            }
//                                            if (vehiclesRegionAdapter != null) {
//                                                vehiclesRegionAdapter.notifyDataSetChanged();
//                                                vehiclesSecondRegionAdapter.notifyDataSetChanged();
//                                            }
//
//                                        }
//                                    }
//                                    btnConfirmRequestDisabled.setVisibility(View.GONE);
//                                    if (isScheduleON) {
//                                        buttonConfirmSchedule.setVisibility(View.VISIBLE);
//                                        buttonConfirmRequest.setVisibility(View.GONE);
//                                    } else {
//                                        buttonConfirmRequest.setVisibility(View.VISIBLE);
//                                        buttonConfirmSchedule.setVisibility(View.GONE);
//                                    }
//
//                                    if (pathToDropLocationPolyline != null && pathToDropLocationPolyline.isVisible()) {
//                                        Log.e("pathToDropLocationPolyline", "1");
//                                    } else {
//                                        Log.e("pathToDropLocationPolyline", "4");
//                                    }
//
//
//                                    //changeTimeInMarkerRegion(response.body().getRegions(),0);
//                                    int zoomLevel = (int) mMap.getCameraPosition().zoom;
//                                    //callApiOpenStreetPolyline();
//                                    if (mDriverList != null && mDriverList.size() == 0) {
//                                        if (response.body().getData().getDrivers().size() > 0) {
//                                            for (int i = 0; i < response.body().getData().getDrivers().size(); i++) {
//                                                Driver mRegionDriver = new Driver();
//                                                mRegionDriver.setBearing(response.body().getData().getDrivers().get(i).getBearing());
//                                                mRegionDriver.setDriverId(response.body().getData().getDrivers().get(i).getDriverId());
//                                                mRegionDriver.setDistance(response.body().getData().getDrivers().get(i).getDistance());
//                                                mRegionDriver.setRegion_id(response.body().getData().getDrivers().get(i).getRegionId());
//                                                mRegionDriver.setHistoryIcon(response.body().getData().getDrivers().get(i).getHistoryIcon());
//                                                mRegionDriver.setLatitude(response.body().getData().getDrivers().get(i).getLatitude());
//                                                mRegionDriver.setLongitude(response.body().getData().getDrivers().get(i).getLongitude());
//                                                mRegionDriver.setVehicleType(response.body().getData().getDrivers().get(i).getVehicleType());
//                                                mDriverList.add(mRegionDriver);
//                                            }
//                                        }
//
//
//                                        for (int i = 0; i < mDriverList.size(); i++) {
//                                            if (mDriverList.get(i).getVehicleType() == mDriverList.get(0).getVehicleType()) {
//                                                mDriverList.get(i).setMarker(addCarMarkerAndGet(new LatLng(mDriverList.get(i).getLatitude(),
//                                                        mDriverList.get(i).getLongitude())));
//                                                ZoomIcon.setIconAsPerZoomLevelCategory("3", mContext, zoomLevel, mDriverList.get(i), null, null);
//                                            }
//                                        }
//                                    } else {
//                                        ArrayList<Driver> mCurrentList = new ArrayList<>();
//                                        mCurrentList.clear();
//
//                                        if (response.body().getData().getDrivers().size() > 0) {
//                                            for (int i = 0; i < response.body().getData().getDrivers().size(); i++) {
//
//                                                if (response.body().getData().getDrivers().get(i).getVehicleType() == response.body().getData().getDrivers().get(0).getVehicleType()) {
//
//                                                    Driver mRegionDriver = new Driver();
//                                                    mRegionDriver.setBearing(response.body().getData().getDrivers().get(i).getBearing());
//                                                    mRegionDriver.setDriverId(response.body().getData().getDrivers().get(i).getDriverId());
//                                                    mRegionDriver.setDistance(response.body().getData().getDrivers().get(i).getDistance());
//                                                    mRegionDriver.setRegion_id(response.body().getData().getDrivers().get(i).getRegionId());
//                                                    mRegionDriver.setHistoryIcon(response.body().getData().getDrivers().get(i).getHistoryIcon());
//                                                    mRegionDriver.setLatitude(response.body().getData().getDrivers().get(i).getLatitude());
//                                                    mRegionDriver.setLongitude(response.body().getData().getDrivers().get(i).getLongitude());
//                                                    mRegionDriver.setVehicleType(response.body().getData().getDrivers().get(i).getVehicleType());
//
//                                                    mRegionDriver.setMarker(addCarMarkerAndGet(new LatLng(response.body().getData().getDrivers().get(i).getLatitude(),
//                                                            response.body().getData().getDrivers().get(i).getLongitude())));
//                                                    mRegionDriver.getMarker().setVisible(false);
//                                                    mRegionDriver.getMarker().setAlpha(0);
//                                                    mCurrentList.add(mRegionDriver);
//
//                                                }
//                                            }
//                                        }
//
//
//                                        // Remove current marker
//                                        for (int i = 0; i < mDriverList.size(); i++) {
//                                            Boolean isAvailable = false;
//                                            for (int j = 0; j < mCurrentList.size(); j++) {
//                                                if (Objects.equals(mDriverList.get(i).getDriverId(), mCurrentList.get(j).getDriverId())) {
//                                                    isAvailable = true;
//
//                                                    pastLatLngRide = new LatLng(mDriverList.get(i).getLatitude(),
//                                                            mDriverList.get(i).getLongitude());
//
//                                                    newLatLngRide = new LatLng(mCurrentList.get(j).getLatitude(),
//                                                            mCurrentList.get(j).getLongitude());
//                                                    updateBusLocation("3", pastLatLngRide, newLatLngRide, mDriverList.get(i).getMarker());
//                                                    mDriverList.get(i).setLatitude(mCurrentList.get(j).getLatitude());
//                                                    mDriverList.get(i).setLongitude(mCurrentList.get(j).getLongitude());
//
//                                                }
//                                            }
//                                            if (isAvailable) {
//                                                Log.e("Priyanshu", "1");
//                                                mDriverList.get(i).getMarker().setVisible(true);
//                                                mDriverList.get(i).getMarker().setAlpha(1);
//                                            } else {
//                                                Log.e("Priyanshu", "2");
//                                                Animator animator = ObjectAnimator.ofFloat(mDriverList.get(i).getMarker(), "alpha", 1f, 0f);
//                                                int finalI = i;
//                                                animator.addListener(new Animator.AnimatorListener() {
//                                                    @Override
//                                                    public void onAnimationEnd(Animator animator) {
//                                                        if (mDriverList.get(finalI).getMarker() != null) {
//                                                            mDriverList.get(finalI).getMarker().setVisible(false);
//                                                            mDriverList.get(finalI).getMarker().setAlpha(0);
//                                                        }
//                                                    }
//
//                                                    @Override
//                                                    public void onAnimationStart(Animator animator) {
//                                                    }
//
//                                                    @Override
//                                                    public void onAnimationCancel(Animator animator) {
//                                                    }
//
//                                                    @Override
//                                                    public void onAnimationRepeat(Animator animator) {
//                                                    }
//                                                });
//                                                animator.setDuration(500).start();
//                                            }
//                                        }
//
//                                        // Add New Marker
//                                        for (int i = 0; i < mCurrentList.size(); i++) {
//                                            Boolean isAvailable = false;
//                                            for (int j = 0; j < mDriverList.size(); j++) {
//                                                if (Objects.equals(mDriverList.get(j).getDriverId(), mCurrentList.get(i).getDriverId())) {
//                                                    isAvailable = true;
//                                                }
//                                            }
//                                            if (!isAvailable) {
//                                                Log.e("Priyanshu", "3");
//                                                mDriverList.add(mCurrentList.get(i));
//                                                ObjectAnimator.ofFloat(mCurrentList.get(i).getMarker(), "alpha", 0f, 1f);
//
//                                            }
//                                        }
//
//                                    }
//                                } else if (response.body().getFlag() == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                        response.body().getFlag() == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()) {
//
//                                    com.inride.client.core.util.Utils.logoutUser(mContext, HomeActivity.this);
//                                    cancelFindDriverETATime();
//                                } else if (response.body().getFlag() == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
//                                    Log.e("AUTHFAIL", "500");
//                                }
//                            } catch (Exception e) {
//                                e.printStackTrace();
//                            }
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<DriverLookUpModel> call, Throwable t) {
//                        Constants.BASE_URL = Preferences.get(mContext, Preferences.REMOTE_BASE_URL);
//                        t.printStackTrace();
//                        if (!isDialodShow()) {
//                            somethingWentWrongDialog();
//                        }
//
//                    }
//                });
//            } catch (Exception e) {
//                Constants.BASE_URL = Preferences.get(mContext, Preferences.REMOTE_BASE_URL);
//                e.printStackTrace();
//            }
//        }
//    }
//
//
//    private void regionFareOLD() {
//        Log.w("IMRAN", "callGetRegionFareLoop");
//
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("drop_location_address", Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + "");
//                params.put("ride_distance", rideDistance);
//                params.put("latitude", sourceLatitude + "");
//                params.put("op_drop_latitude", destinationLatitude + "");
//                params.put("pickup_location_address", Preferences.get(mContext, Preferences.KEY_SOURCE_NAME));
//                params.put("ride_time", rideTime);
//                params.put("requestType", "LOOP");
//                params.put("op_drop_longitude", destinationLongitude + "");
//                params.put("longitude", sourceLongitude + "");
//
//                if (isScheduleON) {
//                    params.put("start_date", scheduleDateTimeFormate);
//                    params.put("promo_to_apply", "-1");
//                    params.put("promo_applied", "0");
//                } else {
//                    if (appliedPromo != 0) {
//                        params.put("promo_to_apply", appliedPromo + "");
//                        params.put("promo_applied", "1");
//                    } else {
//                        params.put("promo_to_apply", "-1");
//                        params.put("promo_applied", "0");
//                    }
//                }
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-Prams-Aman", "" + new JSONObject(params));
//
//                Call<RegionFareModel> resultCall = apiInterface.getRegionFareCallback(params);
//                resultCall.enqueue(new Callback<RegionFareModel>() {
//                    @Override
//                    public void onResponse(Call<RegionFareModel> call, Response<RegionFareModel> response) {
//                        Gson gson = new Gson();
//                        String selectedRegionData = gson.toJson(response.body());
//                        Log.i("FindADriver-Response-Aman", "" + selectedRegionData);
//                        if (isFromDriver) {
//                            try {
//                                if (response.body().getFlag() == 200) {
//
//                                    if (response.body().getCashback() != null) {
//                                        if (response.body().getCashback().getTitle() != null) {
//                                            swipe_layout_driver.setVisibility(View.VISIBLE);
//                                            llCashBackDriver.setVisibility(View.VISIBLE);
//                                            txt_cashbackTitle_driver.setText(response.body().getCashback().getTitle());
//                                            txt_description_driver.setText(response.body().getCashback().getSubDesc());
//
//                                            if (response.body().getCashback().getCashbackeyList().size() > 0) {
//                                                for (int i = 0; i < response.body().getCashback().getCashbackeyList().size(); i++) {
//                                                    if (response.body().getCashback().getCashbackeyList().get(i).getKey().equals("Ride Left")) {
//                                                        txt_ride_left_driver.setText(response.body().getCashback().getCashbackeyList().get(i).getValues());
//                                                    }
//                                                }
//                                            }
//
//                                        } else {
//                                            swipe_layout_driver.setVisibility(View.GONE);
//                                            llCashBackDriver.setVisibility(View.GONE);
//                                            txt_cashbackTitle_driver.setText("");
//                                            txt_description_driver.setText("");
//                                            txt_ride_left_driver.setText("");
//                                        }
//                                    } else {
//                                        swipe_layout_driver.setVisibility(View.GONE);
//                                        llCashBackDriver.setVisibility(View.GONE);
//                                        txt_cashbackTitle_driver.setText("");
//                                        txt_description_driver.setText("");
//                                        txt_ride_left_driver.setText("");
//                                    }
//
//
//                                    if (response.body().getRegions().size() > 0) {
//                                        if (regions.size() > 0) {
//                                            for (int i = 0; i < regions.size(); i++) {
//                                                int regId = regions.get(i).getRegionId();
//                                                boolean isOldSelected = regions.get(i).isSelected();
//
//                                                for (int j = 0; j < response.body().getRegions().size(); j++) {
//                                                    int id = response.body().getRegions().get(j).getRegionId();
//                                                    int rideTime = response.body().getRegions().get(j).getRideTime();
//                                                    int resionCar = response.body().getRegions().get(j).getNearestDriverEta();
//
//
//                                                    int maxppl = response.body().getRegions().get(j).getMaxPeople();
//                                                    int fare = response.body().getRegions().get(j).getFare();
//                                                    double fare_min = response.body().getRegions().get(j).getMinFare();
//                                                    int fare_max = response.body().getRegions().get(j).getMaxFare();
//                                                    int promo_applied = response.body().getRegions().get(j).getPromo_applied();
//                                                    double promo_fare = 0;
//                                                    if (response.body().getRegions().get(j).getAfter_promo_fare() != null) {
//                                                        promo_fare = response.body().getRegions().get(j).getAfter_promo_fare();
//                                                    }
//
//
//                                                    if (regId == id) {
//
//                                                        regions.get(i).setSelected(isOldSelected);
//                                                        regions.get(i).setRideTime(rideTime);
//
//                                                        regions.get(i).setMaxPeople(maxppl);
//                                                        regions.get(i).setFare(fare);
//                                                        regions.get(i).setMinFare(fare_min);
//                                                        regions.get(i).setMaxFare(fare_max);
//                                                        regions.get(i).setPromo_applied(promo_applied);
//                                                        regions.get(i).setAfter_promo_fare(promo_fare);
//
//                                                        if (resionCar == 0) {
//                                                            regions.get(i).setBusy(true);
//                                                            regions.get(i).setNearestDriverEta(resionCar);
//                                                        } else {
//                                                            regions.get(i).setBusy(false);
//                                                            regions.get(i).setNearestDriverEta(resionCar);
//                                                        }
//                                                    }
//                                                }
//                                            }
//                                            vehiclesRegionAdapter.notifyDataSetChanged();
//                                        }
//                                        if (Oldregions.size() > 0) {
//                                            for (int i = 0; i < Oldregions.size(); i++) {
//                                                int regId = Oldregions.get(i).getRegionId();
//                                                boolean isOldSelected = Oldregions.get(i).isSelected();
//                                                for (int j = 0; j < response.body().getRegions().size(); j++) {
//                                                    int id = response.body().getRegions().get(j).getRegionId();
//                                                    int rideTime = response.body().getRegions().get(j).getRideTime();
//                                                    int resionCar = response.body().getRegions().get(j).getNearestDriverEta();
//
//
//                                                    int maxppl = response.body().getRegions().get(j).getMaxPeople();
//                                                    int fare = response.body().getRegions().get(j).getFare();
//                                                    double fare_min = response.body().getRegions().get(j).getMinFare();
//                                                    int fare_max = response.body().getRegions().get(j).getMaxFare();
//                                                    int promo_applied = response.body().getRegions().get(j).getPromo_applied();
//                                                    double promo_fare = 0;
//                                                    if (response.body().getRegions().get(j).getAfter_promo_fare() != null) {
//                                                        promo_fare = response.body().getRegions().get(j).getAfter_promo_fare();
//                                                    }
//
//                                                    if (regId == id) {
//
//                                                        Oldregions.get(i).setSelected(isOldSelected);
//                                                        Oldregions.get(i).setRideTime(rideTime);
//
//                                                        Oldregions.get(i).setMaxPeople(maxppl);
//                                                        Oldregions.get(i).setFare(fare);
//                                                        Oldregions.get(i).setMinFare(fare_min);
//                                                        Oldregions.get(i).setMaxFare(fare_max);
//                                                        Oldregions.get(i).setPromo_applied(promo_applied);
//                                                        Oldregions.get(i).setAfter_promo_fare(promo_fare);
//
//
//                                                        if (resionCar == 0) {
//                                                            Oldregions.get(i).setBusy(true);
//                                                            Oldregions.get(i).setNearestDriverEta(resionCar);
//                                                        } else {
//                                                            Oldregions.get(i).setBusy(false);
//                                                            Oldregions.get(i).setNearestDriverEta(resionCar);
//                                                        }
//                                                    }
//                                                }
//                                            }
//                                            // vehiclesRegionAdapter.notifyDataSetChanged();
//                                        }
//                                        if (Secondregions.size() > 0) {
//                                            for (int i = 0; i < Secondregions.size(); i++) {
//                                                int regId = Secondregions.get(i).getRegionId();
//                                                boolean isOldSelected = Secondregions.get(i).isSelected();
//                                                for (int j = 0; j < response.body().getRegions().size(); j++) {
//                                                    int id = response.body().getRegions().get(j).getRegionId();
//                                                    int rideTime = response.body().getRegions().get(j).getRideTime();
//                                                    int resionCar = response.body().getRegions().get(j).getNearestDriverEta();
//
//                                                    int maxppl = response.body().getRegions().get(j).getMaxPeople();
//                                                    int fare = response.body().getRegions().get(j).getFare();
//                                                    double fare_min = response.body().getRegions().get(j).getMinFare();
//                                                    int fare_max = response.body().getRegions().get(j).getMaxFare();
//                                                    int promo_applied = response.body().getRegions().get(j).getPromo_applied();
//                                                    double promo_fare = 0;
//                                                    if (response.body().getRegions().get(j).getAfter_promo_fare() != null) {
//                                                        promo_fare = response.body().getRegions().get(j).getAfter_promo_fare();
//                                                    }
//
//
//                                                    if (regId == id) {
//
//                                                        Secondregions.get(i).setSelected(isOldSelected);
//                                                        Secondregions.get(i).setRideTime(rideTime);
//                                                        Secondregions.get(i).setMaxPeople(maxppl);
//                                                        Secondregions.get(i).setFare(fare);
//                                                        Secondregions.get(i).setMinFare(fare_min);
//                                                        Secondregions.get(i).setMaxFare(fare_max);
//                                                        Secondregions.get(i).setPromo_applied(promo_applied);
//                                                        Secondregions.get(i).setAfter_promo_fare(promo_fare);
//
//                                                        if (resionCar == 0) {
//                                                            Secondregions.get(i).setBusy(true);
//                                                            Secondregions.get(i).setNearestDriverEta(resionCar);
//                                                        } else {
//                                                            Secondregions.get(i).setBusy(false);
//                                                            Secondregions.get(i).setNearestDriverEta(resionCar);
//                                                        }
//                                                    }
//                                                }
//                                            }
//                                            vehiclesSecondRegionAdapter.notifyDataSetChanged();
//                                        }
//
//                                        if (regions.size() == 0) {
//                                            for (int i = 0; i < response.body().getRegions().size(); i++) {
//                                                Oldregions.add(i, response.body().getRegions().get(i));
//                                                regions.add(i, response.body().getRegions().get(i));
//                                            }
//                                            for (int i = 0; i < response.body().getRegions().size(); i++) {
//
//                                                if (i <= 2) {
//                                                    Secondregions.add(i, response.body().getRegions().get(i));
//                                                }
//                                            }
//
//
//                                            vehiclesSecondRegionAdapter = new VehiclesSecondRegionAdapter(mContext, getSupportFragmentManager(),
//                                                    regions,
//                                                    response.body().getCurrency(), behaviorConfirm, Oldregions, regions, isScheduleON);
//
//                                            vehiclesRegionAdapter = new VehiclesRegionAdapter(mContext, getSupportFragmentManager(),
//                                                    regions,
//                                                    response.body().getCurrency(), behaviorConfirm, Oldregions, Secondregions, vehiclesSecondRegionAdapter, isScheduleON);
//
//                                            recyclerViewVehicle.setAdapter(vehiclesRegionAdapter);
//                                            recyclerViewVehicleSecond.setAdapter(vehiclesSecondRegionAdapter);
//                                        }
//
//                                    }
//
//                                    btnConfirmRequestDisabled.setVisibility(View.GONE);
//                                    if (isScheduleON) {
//                                        buttonConfirmSchedule.setVisibility(View.VISIBLE);
//                                        buttonConfirmRequest.setVisibility(View.GONE);
//                                    } else {
//                                        buttonConfirmRequest.setVisibility(View.VISIBLE);
//                                        buttonConfirmSchedule.setVisibility(View.GONE);
//                                    }
//
//                                    if (pathToDropLocationPolyline != null && pathToDropLocationPolyline.isVisible()) {
//                                        Log.e("pathToDropLocationPolyline", "1");
//                                    } else {
//                                        Log.e("pathToDropLocationPolyline", "4");
//                                    }
//
//
//                                    //changeTimeInMarkerRegion(response.body().getRegions(),0);
//                                    int zoomLevel = (int) mMap.getCameraPosition().zoom;
//                                    //callApiOpenStreetPolyline();
//                                    if (mDriverList != null && mDriverList.size() == 0) {
//                                        mDriverList = (ArrayList<Driver>) response.body().getDrivers();
//                                        for (int i = 0; i < mDriverList.size(); i++) {
//                                            mDriverList.get(i).setMarker(addCarMarkerAndGet(new LatLng(response.body().getDrivers().get(i).getLatitude(),
//                                                    response.body().getDrivers().get(i).getLongitude())));
//                                            ZoomIcon.setIconAsPerZoomLevelCategory("5", mContext, zoomLevel, mDriverList.get(i), null, null);
//                                        }
//                                    } else {
//                                        ArrayList<Driver> mCurrentList = new ArrayList<>();
//                                        mCurrentList.clear();
//                                        for (int i = 0; i < response.body().getDrivers().size(); i++) {
//                                            if (Objects.equals(vehiclesRegionAdapter.getSelectedRegion().getVehicleType(), response.body().getDrivers().get(i).getVehicleType())) {
//                                                response.body().getDrivers().get(i).setMarker(addCarMarkerAndGet(new LatLng(response.body().getDrivers().get(i).getLatitude(),
//                                                        response.body().getDrivers().get(i).getLongitude())));
//                                                response.body().getDrivers().get(i).getMarker().setVisible(false);
//                                                response.body().getDrivers().get(i).getMarker().setAlpha(0);
//
//                                                mCurrentList.add(response.body().getDrivers().get(i));
//                                            }
//                                        }
//
//                                        // Remove current marker
//                                        for (int i = 0; i < mDriverList.size(); i++) {
//                                            Boolean isAvailable = false;
//                                            if (Objects.equals(vehiclesRegionAdapter.getSelectedRegion().getVehicleType(), mDriverList.get(i).getVehicleType())) {
//                                                for (int j = 0; j < mCurrentList.size(); j++) {
//                                                    if (Objects.equals(mDriverList.get(i).getDriverId(), mCurrentList.get(j).getDriverId())) {
//                                                        isAvailable = true;
//                                                        pastLatLngRide = new LatLng(mDriverList.get(i).getLatitude(),
//                                                                mDriverList.get(i).getLongitude());
//
//                                                        newLatLngRide = new LatLng(response.body().getDrivers().get(j).getLatitude(),
//                                                                response.body().getDrivers().get(j).getLongitude());
//                                                        updateBusLocation("3", pastLatLngRide, newLatLngRide, mDriverList.get(i).getMarker());
//                                                        mDriverList.get(i).setLatitude(response.body().getDrivers().get(j).getLatitude());
//                                                        mDriverList.get(i).setLongitude(response.body().getDrivers().get(j).getLongitude());
//                                                    }
//                                                }
//                                            }
//                                            if (isAvailable) {
//                                                Log.e("Priyanshu", "1");
//                                                mDriverList.get(i).getMarker().setVisible(true);
//                                                mDriverList.get(i).getMarker().setAlpha(1);
//                                            } else {
//                                                Log.e("Priyanshu", "2");
//                                                Animator animator = ObjectAnimator.ofFloat(mDriverList.get(i).getMarker(), "alpha", 1f, 0f);
//                                                int finalI = i;
//                                                animator.addListener(new Animator.AnimatorListener() {
//                                                    @Override
//                                                    public void onAnimationEnd(Animator animator) {
//                                                        try {
//                                                            if (mDriverList.get(finalI).getMarker() != null) {
//                                                                mDriverList.get(finalI).getMarker().setVisible(false);
//                                                                mDriverList.get(finalI).getMarker().setAlpha(0);
//                                                            }
//                                                        } catch (Exception e) {
//                                                            e.printStackTrace();
//                                                        }
//                                                    }
//
//                                                    @Override
//                                                    public void onAnimationStart(Animator animator) {
//                                                    }
//
//                                                    @Override
//                                                    public void onAnimationCancel(Animator animator) {
//                                                    }
//
//                                                    @Override
//                                                    public void onAnimationRepeat(Animator animator) {
//                                                    }
//                                                });
//                                                animator.setDuration(500).start();
//                                            }
//                                        }
//
//                                        // Add New Marker
//                                        for (int i = 0; i < mCurrentList.size(); i++) {
//                                            Boolean isAvailable = false;
//                                            for (int j = 0; j < mDriverList.size(); j++) {
//                                                if (Objects.equals(vehiclesRegionAdapter.getSelectedRegion().getVehicleType(), mCurrentList.get(j).getVehicleType())) {
//                                                    isAvailable = true;
//                                                }
//                                            }
//                                            if (!isAvailable) {
//                                                Log.e("Priyanshu", "3");
//                                                mDriverList.add(mCurrentList.get(i));
//                                                ObjectAnimator.ofFloat(mCurrentList.get(i).getMarker(), "alpha", 0f, 1f);
//
//                                            }
//                                        }
//
//                                    /*Log.e("InsideLoopp","1");
//                                    for (int i = 0; i < mDriverList.size(); i++) {
//                                        if(Objects.equals(vehiclesRegionAdapter.getSelectedRegion().getVehicleType(), mDriverList.get(i).getVehicleType())){
//                                            Log.e("InsideLoopp","2");
//                                            for (int j = 0; j < response.body().getDrivers().size(); j++) {
//                                                if(Objects.equals(mDriverList.get(i).getDriverId(), response.body().getDrivers().get(j).getDriverId())){
//
//                                                    Log.e("InsideLoopp","3");
//                                                    pastLatLngRide = new LatLng(mDriverList.get(i).getLatitude(),
//                                                            mDriverList.get(i).getLongitude());
//
//                                                    newLatLngRide = new LatLng( response.body().getDrivers().get(j).getLatitude(),
//                                                            response.body().getDrivers().get(j).getLongitude());
//                                                    updateBusLocation("3",pastLatLngRide, newLatLngRide,mDriverList.get(i).getMarker());
//                                                    mDriverList.get(i).setLatitude(response.body().getDrivers().get(j).getLatitude());
//                                                    mDriverList.get(i).setLongitude(response.body().getDrivers().get(j).getLongitude());
//                                                }
//                                            }
//                                        }
//                                        else{
//                                            Log.e("Insidee Loop 4779" ,mDriverList.get(i).getVehicleType()+"");
//                                            mDriverList.get(i).getMarker().setVisible(false);
//                                            mDriverList.get(i).getMarker().setAlpha(0);
//                                        }
//                                    }*/
//                                    }
//                                } else if (response.body().getFlag() == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                        response.body().getFlag() == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()) {
//
//                                    com.inride.client.core.util.Utils.logoutUser(mContext, HomeActivity.this);
//                                    cancelFindDriverETATime();
//                                } else if (response.body().getFlag() == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
//                                    if (!isDialodShow()) {
//                                        somethingWentWrongDialog();
//                                    }
//
//                                }
//                            } catch (Exception e) {
//                                e.printStackTrace();
//                            }
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<RegionFareModel> call, Throwable t) {
//                        Constants.BASE_URL = Preferences.get(mContext, Preferences.REMOTE_BASE_URL);
//                        t.printStackTrace();
//                        if (!isDialodShow()) {
//                            somethingWentWrongDialog();
//                        }
//
//                    }
//                });
//            } catch (Exception e) {
//                Constants.BASE_URL = Preferences.get(mContext, Preferences.REMOTE_BASE_URL);
//                e.printStackTrace();
//            }
//        }
//    }
//
//
//    private void hideMarker(View v, int duration) {
//        v.animate().alpha(0f).setDuration(duration);
//    }
//
//    private void showMarker(View v, int duration) {
//        v.animate().alpha(1f).setDuration(duration);
//    }
//
//
//    public void updateDriverMarker() {
//        Log.e("dsfddsdfds", recyclerViewVehicle.getVisibility() + "");
//        Log.e("dsfddsdfds222", recyclerViewVehicleSecond.getVisibility() + "");
//        int zoomLevel = (int) mMap.getCameraPosition().zoom;
//        if (vehiclesRegionAdapter != null) {
//            Region selectedRegion = vehiclesRegionAdapter.getSelectedRegion();
//
//            if (mDriverList.size() > 0 && selectedRegion.getRegionName() != null) {
//                for (int i = 0; i < mDriverList.size(); i++) {
//                    if (selectedRegion != null && Objects.equals(selectedRegion.getVehicleType(), mDriverList.get(i).getVehicleType())) {
//                        mDriverList.get(i).setMarker(addCarMarkerAndGet(new LatLng(mDriverList.get(i).getLatitude(),
//                                mDriverList.get(i).getLongitude())));
//
//                        ZoomIcon.setIconAsPerZoomLevelCategory("6", mContext, zoomLevel, mDriverList.get(i), pastLatLngRide, newLatLngRide);
//                        // Fade In Fade Out Car Marker
//                        ObjectAnimator.ofFloat(mDriverList.get(i).getMarker(), "alpha", 0f, 1f).setDuration(500).start();
//
//                    } else {
//                        // Fade Out Car Marker
//                        Animator animator = ObjectAnimator.ofFloat(mDriverList.get(i).getMarker(), "alpha", 1f, 0f);
//                        int finalI = i;
//                        animator.addListener(new Animator.AnimatorListener() {
//                            @Override
//                            public void onAnimationEnd(Animator animator) {
//                                if (mDriverList.get(finalI).getMarker() != null) {
//                                    mDriverList.get(finalI).getMarker().remove();
//                                }
//                            }
//
//                            @Override
//                            public void onAnimationStart(Animator animator) {
//                            }
//
//                            @Override
//                            public void onAnimationCancel(Animator animator) {
//                            }
//
//                            @Override
//                            public void onAnimationRepeat(Animator animator) {
//                            }
//                        });
//                        animator.setDuration(500).start();
//
//                        //ObjectAnimator.ofFloat(mDriverList.get(i).getMarker(), "alpha", 0f, 1f).setDuration(500).start();
//                    }
//                }
//            } else {
//                for (int i = 0; i < mDriverList.size(); i++) {
//                    mDriverList.get(i).setMarker(addCarMarkerAndGet(new LatLng(mDriverList.get(i).getLatitude(),
//                            mDriverList.get(i).getLongitude())));
//
//
//                    ZoomIcon.setIconAsPerZoomLevelCategory("7", mContext, zoomLevel, mDriverList.get(i), null, null);
//                    LatLng pastLatLng = new LatLng(mDriverList.get(i).getLatitude(),
//                            mDriverList.get(i).getLongitude());
//
//                    mDriverList.get(i).setMarker(addCarMarkerAndGet(pastLatLng));
//
//                    for (int j = 0; j < mDriverList.size(); j++) {
//                        if (mDriverList.get(i).getDriverId() == mDriverList.get(j).getDriverId()) {
//                            //Log.e("CarMoveee","chall");
//                            LatLng newLatLng = new LatLng(mDriverList.get(j).getLatitude(),
//                                    mDriverList.get(j).getLongitude());
//
//                            updateBusLocation("2", pastLatLng, newLatLng, mDriverList.get(i).getMarker());
//                        }
//                    }
//                }
//            }
//        }
//    }
//
//    public void changeTimeInMarkerRegion(String type, List<Region> regions, int pos) {
//        Log.e("changeTimeInMarkerRegion", type);
//        LatLng currentLocationz = new LatLng(sourceLatitude, sourceLongitude);
//        LatLng destLoc = new LatLng(destinationLatitude, destinationLongitude);
//        int timeToReachCustomer = 0;
//        int timeToReachDestination = 0;
//        if (regions != null && regions.size() > 0) {
//            for (int i = 0; i < regions.size(); i++) {
//                if (i == pos) {
//                    timeToReachCustomer = regions.get(i).getNearestDriverEta();
//                    timeToReachDestination = regions.get(i).getRideTime();
//                    break;
//                }
//            }
//            clearCustomerMarkers();
//            if (!isScheduleON) {
//                if (regions.get(pos).getBusy()) {
//                    addCustomerMarker("1", addCustomerPointNoneA(mMap, currentLocationz));
//                    addCustomerMarker("2", addCustomerPointNoneB(mMap, destLoc));
//                } else {
//                    addCustomerMarker("3", addCustomerPointA(mMap, currentLocationz, "" + timeToReachCustomer));
//
//                    Calendar currentTimeNow = Calendar.getInstance();
//                    System.out.println("Current time now : " + currentTimeNow.getTime());
//                    currentTimeNow.add(Calendar.MINUTE, (timeToReachCustomer + timeToReachDestination));
//                    Date tenMinsFromNow = currentTimeNow.getTime();
//                    SimpleDateFormat sdf = new SimpleDateFormat("hh:mm", Locale.getDefault());
//                    String currentDateandTime = sdf.format(tenMinsFromNow);
//                    addCustomerMarker("4", addCustomerPointB(mMap, destLoc, currentDateandTime));
//                }
//            } else {
//                // new Marker aman
//                addCustomerMarker("5", addCustomerSchedulePointA(mMap, currentLocationz, "" + timeToReachCustomer));
//                Calendar currentTimeNow = Calendar.getInstance();
//                System.out.println("Current time now : " + currentTimeNow.getTime());
//                currentTimeNow.add(Calendar.MINUTE, (timeToReachCustomer + timeToReachDestination));
//                Date tenMinsFromNow = currentTimeNow.getTime();
//                SimpleDateFormat sdf = new SimpleDateFormat("hh:mm", Locale.getDefault());
//                String currentDateandTime = sdf.format(tenMinsFromNow);
//                addCustomerMarker("6", addCustomerPointB(mMap, destLoc, currentDateandTime));
//            }
//
//            //setMarkerBounce(markersCustomers.get(0));
//        } else {
//            addCustomerMarker("7", addCustomerPointA(mMap, currentLocationz, "NA"));
//            addCustomerMarker("8", addCustomerPointB(mMap, destLoc, "NA"));
//        }
//    }
//
//    public void changeMarkerRegion(List<Region> regions, int pos) {
//        LatLng currentLocationz = new LatLng(sourceLatitude, sourceLongitude);
//        LatLng destLoc = new LatLng(destinationLatitude, destinationLongitude);
//        int timeToReachCustomer = 0;
//        int timeToReachDestination = 0;
//        for (int i = 0; i < regions.size(); i++) {
//            if (i == pos) {
//                timeToReachCustomer = regions.get(i).getNearestDriverEta();
//                timeToReachDestination = regions.get(i).getRideTime();
//                break;
//            }
//        }
//        clearCustomerMarkers();
//                /*if(regions.get(pos).getBusy()){
//                    addCustomerMarker(addCustomerPointNoneA(mMap,currentLocationz));
//                    addCustomerMarker(addCustomerPointNoneB(mMap,destLoc));
//                }else{
//                    addCustomerMarker(addCustomerPointA(mMap,currentLocationz,""+timeToReachCustomer));
//                    Calendar currentTimeNow = Calendar.getInstance();
//                    System.out.println("Current time now : " + currentTimeNow.getTime());
//                    currentTimeNow.add(Calendar.MINUTE, (timeToReachCustomer+timeToReachDestination) );
//                    Date tenMinsFromNow = currentTimeNow.getTime();
//                    SimpleDateFormat sdf = new SimpleDateFormat("hh:mm", Locale.getDefault());
//                    String currentDateandTime = sdf.format(tenMinsFromNow);
//                    addCustomerMarker(addCustomerPointB(mMap,destLoc,currentDateandTime));
//                }*/
//
//    }
//
//
//    public Marker addCustomerPointB(GoogleMap map, LatLng latLng, String time) {
//        MarkerOptions poolMarkerOptionEnd = new MarkerOptions();
//        poolMarkerOptionEnd.title("End");
//        poolMarkerOptionEnd.position(latLng);
//        poolMarkerOptionEnd.zIndex(2.0f);
//        // poolMarkerOptionEnd.icon(BitmapDescriptorFactory.fromBitmap(resizeBitmap("arrived_marker_ic",100,150)));
//        poolMarkerOptionEnd.icon(BitmapDescriptorFactory.fromBitmap(
//                getArriveTextBitmapSvg(mContext, mContext.getString(R.string.arrived_by) + "" + time, 15)));
//
//        return map.addMarker(poolMarkerOptionEnd);
//    }
//
//    public Marker addCustomerSchedulePointA(GoogleMap map, LatLng latLng, String time) {
//        MarkerOptions poolMarkerOptionEnd = new MarkerOptions();
//        poolMarkerOptionEnd.title("Start");
//        poolMarkerOptionEnd.position(latLng);
//        poolMarkerOptionEnd.zIndex(2.0f);
//        // poolMarkerOptionEnd.icon(BitmapDescriptorFactory.fromBitmap(resizeBitmap("arrived_marker_ic",100,150)));
//        poolMarkerOptionEnd.icon(BitmapDescriptorFactory.fromBitmap(
//                getScheduleDateTextBitmapSvg(mContext, scheduleDateTime, 15)));
//
//        return map.addMarker(poolMarkerOptionEnd);
//    }
//
//    public Marker addCustomerPointA(GoogleMap map, LatLng latLng, String time) {
//        MarkerOptions poolMarkerOptionStart = new MarkerOptions();
//        poolMarkerOptionStart.title("Pickup location");
//        poolMarkerOptionStart.position(latLng);
//        poolMarkerOptionStart.zIndex(2.0f);
//        // poolMarkerOptionStart.icon(BitmapDescriptorFactory.fromBitmap(getTextBitmap(mContext, time, 16)));
//        poolMarkerOptionStart.icon(BitmapDescriptorFactory.fromBitmap(createStoreMarker(time)));
//        return map.addMarker(poolMarkerOptionStart);
//    }
//
//    public Marker addCustomerPointNoneA(GoogleMap map, LatLng latLng) {
//
//        MarkerOptions markerOptions = new MarkerOptions().position(latLng)
//                .title(getString(R.string.current_location))
//                .snippet("Thinking of finding some thing...")
//                .icon(bitmapDescriptorFromVector(mContext, R.drawable.ic_source_no_driver));
//
//        return map.addMarker(markerOptions);
//
//    }
//
//    public Marker addSourceSetOnMapMarker(GoogleMap map, LatLng latLng) {
//
//        MarkerOptions markerOptions = new MarkerOptions().position(latLng)
//                .icon(bitmapDescriptorFromVector(mContext, R.drawable.ic_setmap_source));
//
//        return map.addMarker(markerOptions);
//
//    }
//
//    public Marker addCurrentLocationMarker(GoogleMap map, LatLng latLng) {
//
//        Preferences.save(mContext, Preferences.KEY_SOURCE_LAT, latLng.latitude + "");
//        Preferences.save(mContext, Preferences.KEY_SOURCE_LONG, latLng.longitude + "");
//
//
//        MarkerOptions markerOptions = new MarkerOptions().position(latLng)
//                .title(getString(R.string.current_location))
//                .snippet("Current")
//                .icon(bitmapDescriptorFromVector(mContext, R.drawable.current_location_pin));
//        return map.addMarker(markerOptions);
//
//    }
//
//    private BitmapDescriptor bitmapDescriptorFromVector(Context context, int vectorResId) {
//        Drawable vectorDrawable = ContextCompat.getDrawable(context, vectorResId);
//        vectorDrawable.setBounds(0, 0, vectorDrawable.getIntrinsicWidth(), vectorDrawable.getIntrinsicHeight());
//        Bitmap bitmap = Bitmap.createBitmap(vectorDrawable.getIntrinsicWidth(), vectorDrawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
//        Canvas canvas = new Canvas(bitmap);
//        vectorDrawable.draw(canvas);
//        return BitmapDescriptorFactory.fromBitmap(bitmap);
//    }
//
//    public Marker addCustomerPointNoneB(GoogleMap map, LatLng latLng) {
//        MarkerOptions markerOptions = new MarkerOptions().position(latLng)
//                .title(getString(R.string.current_location))
//                .snippet("Thinking of finding some thing...")
//                .icon(bitmapDescriptorFromVector(mContext, R.drawable.ic_destination_no_driver));
//
//        return map.addMarker(markerOptions);
//
//    }
//
//    private ArrayList<Marker> markersCustomers = new ArrayList<>();
//
//    public void clearCustomerMarkers() {
//        for (Marker marker : markersCustomers) {
//            marker.remove();
//        }
//        markersCustomers.clear();
//    }
//
//    private void addCustomerMarker(String type, Marker marker) {
//        Log.e("MarkerAdd", "ADD---" + type);
//        markersCustomers.add(marker);
//    }
//
//    private ArrayList<Marker> markersCurrentLocation = new ArrayList<>();
//
//    private void clearCurrentLocationMarker() {
//        for (Marker marker : markersCurrentLocation) {
//            marker.remove();
//        }
//        markersCurrentLocation.clear();
//    }
//
//    private void addCurrentLocationList(Marker marker) {
//        markersCurrentLocation.add(marker);
//    }
//
//
//    public Bitmap getTextBitmap(final Context context, String text, final int fontSize) {
//// ic_centre_pin_big
//        float scale = Math.min(ASSL.Xscale(), ASSL.Yscale());
//        final TextView textView = new TextView(context);
//        String textToWrite = text == null ? "--" : text;
//        textView.setText(textToWrite);
//
//        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, (int) (2 * (float) fontSize));
//        Typeface typeface = ResourcesCompat.getFont(context, R.font.poppins_semibold);
//        textView.setTypeface(typeface);
//        textView.setPadding(0, 5, 0, 0);
//        final Rect boundsText = new Rect();
//        int width = (int) (57.0f * 0.85 * 2);
//        int height = (int) (95.0f * 0.85 * 2);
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
////amnmarker
//
//        Drawable shape = context.getResources().getDrawable(R.drawable.marker_newpink);
//        shape.setBounds(0, 0, bmpText.getWidth(), bmpText.getHeight());
//        shape.draw(canvasText);
//        if (text != null) {
//            String minsText = context.getString(R.string.min).toUpperCase();
//            try {
//                minsText = Math.round(Double.parseDouble(text)) > 1 ? context.getString(R.string.mins).toUpperCase() : context.getString(R.string.min).toUpperCase();
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//            int extraMargin = text.equalsIgnoreCase("-") ? (int) (50f * 2) : 0;
//            canvasText.drawText(minsText, canvasText.getWidth() / 2, (int) (23f * 2) + boundsText.height() + extraMargin, paint);
//            canvasText.drawText(textToWrite, canvasText.getWidth() / 2, (20f * 2), paint);
//
//        } else {
//            canvasText.drawText(textToWrite, canvasText.getWidth() / 2, (23f * 2), paint);
//
//        }
//        return bmpText;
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
//    private Bitmap getScheduleDateTextBitmapSvg(final Context context, String text, final int fontSize) {
//        View markerLayout = getLayoutInflater().inflate(R.layout.schedule_marker_layout, null);
//        ImageView markerImage = (ImageView) markerLayout.findViewById(R.id.marker_image);
//        TextView markerRating = (TextView) markerLayout.findViewById(R.id.marker_text);
//        markerImage.setImageResource(R.drawable.ic_schedule_marker);
//        markerRating.setText(text);
//        markerLayout.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
//        markerLayout.layout(0, 0, markerLayout.getMeasuredWidth(), markerLayout.getMeasuredHeight());
//        final Bitmap bitmap = Bitmap.createBitmap(markerLayout.getMeasuredWidth(), markerLayout.getMeasuredHeight(), Bitmap.Config.ARGB_8888);
//        Canvas canvas = new Canvas(bitmap);
//        markerLayout.draw(canvas);
//        return bitmap;
//    }
//
//    public Bitmap getArriveTextBitmap(final Context context, String text, final int fontSize) {
//// ic_centre_pin_big
//        final TextView textView = new TextView(context);
//        String textToWrite = text == null ? "--" : text;
//        textView.setText(textToWrite);
//        textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, (int) (2 * (float) fontSize));
//        Typeface typeface = ResourcesCompat.getFont(context, R.font.poppins_semibold);
//        //textView.setGravity(Gravity.CENTER | Gravity.CENTER);
//        textView.setTypeface(typeface);
//        final Rect boundsText = new Rect();
//        int width = (int) (220.0f * 0.85 * 2);
//        int height = (int) (100.0f * 0.85 * 2);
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
//        if (text != null) {
//            canvasText.drawText(textToWrite, canvasText.getWidth() / 2, (25f * 2), paint);
//        } else {
//            canvasText.drawText(textToWrite, canvasText.getWidth() / 2, (25f * 2), paint);
//        }
//        return bmpText;
//    }
//
//    public void changeConfirmButtonName(String name) {
//        if (!isScheduleON) {
//            buttonConfirmRequest.setText(getResources().getString(R.string.select) + " " + name);
//            llPaymentDialog.setVisibility(View.VISIBLE);
//            llPromoCode.setVisibility(View.VISIBLE);
//            Log.w("checkPromoAppliedStrip", "checkPromoAppliedStrip2");
//            checkPromoAppliedStrip();
//            setupCurrentLocationButton();
//            updateDriverMarker();
//        } else {
//
//            buttonConfirmSchedule.setText(getResources().getString(R.string.Now) + " " + name);
//            llPaymentDialog.setVisibility(View.VISIBLE);
//            llPromoCode.setVisibility(View.GONE);
//            relPromoCodeView.setVisibility(View.GONE);
//            updateDriverMarker();
//
//        }
//    }
//
//    private void checkPromoAppliedStrip() {
//        if (!Preferences.get(mContext, Preferences.KEY_PROMO_SETTING).equals("")) {
//            Gson gsonpromo = new GsonBuilder().create();
//            PromoSetting promoSetting = gsonpromo.fromJson(Preferences.get(mContext, Preferences.KEY_PROMO_SETTING), new TypeToken<PromoSetting>() {
//            }.getType());
//
//            if (promoSetting.getPromo_id() != 0) {
//
//                appliedPromo = 0;
//                relPromoCodeView.setVisibility(View.VISIBLE);
//                tvEnterCode.setText(mContext.getString(R.string.enter_code));
//                tvCouponCodeTitle.setText(promoSetting.getPromo_title());
//                tvCouponCodeDesc.setText(promoSetting.getPromo_desc());
//                if (promoSetting.getPromo_icon() != null && !promoSetting.getPromo_icon().equals("")) {
//                    Picasso.get().
//                            load(promoSetting.getPromo_icon())
//                            .placeholder(R.drawable.discount)
//                            .into(imgPromoIcon);
//                } else {
//                    Picasso.get().
//                            load(R.drawable.discount)
//                            .placeholder(R.drawable.discount)
//                            .into(imgPromoIcon);
//                }
//                tvCouponCodeDesc.setText(promoSetting.getPromo_desc());
//                setupGoogleMap(800);
//
//
//            } else {
//                relPromoCodeView.setVisibility(View.GONE);
//            }
//        }
//    }
//
//    /// //////************** Place Picker ******************//////////////
//
//    private void callGetCityApiOnSetOnMap(Double selectedLat, Double selectLong) {
//        selectedLatSetOnMap = selectedLat;
//        selectedLongSetOnMap = selectLong;
//
//        filterReverseGeoCodeData(false, true);
//
//
//    }
//
//    public Marker addSetOnMapMarker(LatLng latLng) {
//        MarkerOptions poolMarkerOptionStart = new MarkerOptions();
//        poolMarkerOptionStart.title("Pickup location");
//        poolMarkerOptionStart.position(latLng);
//        poolMarkerOptionStart.zIndex(2.0f);
//        poolMarkerOptionStart.icon(BitmapDescriptorFactory.fromResource(R.drawable.source_marker_marker));
//
//        return mMap.addMarker(poolMarkerOptionStart);
//    }
//
//    public void openSourcePickerFroFindDriverScreen() {
//
//        //addSourceSetOnMapMarker(mMap,markersCustomers.get(0).getPosition());
//        isFromMarkerClick = true;
//        isPickUp = true;
//        manageState = ApiResponseFlags.OPEN_PLACE_SOURCE_MAPMARKER; // Open Set on Map click on source
//        /*clearCustomerMarkers();
//        if(pathToDropLocationPolyline!= null){
//            pathToDropLocationPolyline.remove();
//        }*/
//        if (markersCustomers != null && markersCustomers.size() > 0) {
//            markersCustomers.get(0).setVisible(false);
//            markersCustomers.get(1).setVisible(false);
//        }
//        if (pathToDropLocationPolyline != null) {
//            pathToDropLocationPolyline.setVisible(false);
//        }
//        Log.e("MapPadding", "9");
//        mMap.setPadding(0, 0, 0, 0);
//
//        whereToLayout.setVisibility(View.GONE);
//        menuImgView.setVisibility(View.GONE);
//        imgCurrentLocation.setVisibility(View.GONE);
//        google_logo.setVisibility(View.GONE);
//        txt_main_heading.setVisibility(View.GONE);
//        relativeFindDriver.setVisibility(View.GONE);
//        llPlacePickerMain.setVisibility(View.VISIBLE);
//        markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_source));
//
//        int zoomLevel = (int) mMap.getCameraPosition().zoom;
//        LatLng currentLocation = new LatLng(sourceLatitude, sourceLongitude);
//        //mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, zoomLevel));
//        new Handler().postDelayed(new Runnable() {
//            @Override
//            public void run() {
//                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 17.0f), 500, null);
//            }
//        }, 500);
//
//        btnConfirmDestinationOnSetOnMap.setText(getString(R.string.confirm_location));
//    }
//
//    public void openDestinationPickerFroFindDriverScreen() {
//        isFromMarkerClick = true;
//        isPickUp = false;
//        manageState = ApiResponseFlags.OPEN_PLACE_DEST_MAPMARKER;
//        ; // Open Set on Map click on destination
//
//        if (markersCustomers != null && markersCustomers.size() > 0) {
//            markersCustomers.get(0).setVisible(false);
//            markersCustomers.get(1).setVisible(false);
//        }
//        if (pathToDropLocationPolyline != null) {
//            pathToDropLocationPolyline.setVisible(false);
//        }
//
//        Log.e("MapPadding", "10");
//        mMap.setPadding(0, 0, 0, 0);
//
//        Log.e("longtitude", destinationLatitude + "");
//        whereToLayout.setVisibility(View.GONE);
//        imgCurrentLocation.setVisibility(View.GONE);
//        google_logo.setVisibility(View.GONE);
//        menuImgView.setVisibility(View.GONE);
//        txt_main_heading.setVisibility(View.GONE);
//        relativeFindDriver.setVisibility(View.GONE);
//        llPlacePickerMain.setVisibility(View.VISIBLE);
//        LatLng currentLocation = new LatLng(destinationLatitude, destinationLongitude);
//        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 12));
//        new Handler().postDelayed(new Runnable() {
//            @Override
//            public void run() {
//                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 17.0f), 500, null);
//            }
//        }, 500);
//        markerImage.setImageDrawable(getResources().getDrawable(R.drawable.ic_setmap_destination));
//        btnConfirmDestinationOnSetOnMap.setText(getString(R.string.confirm_destination));
//    }
//
//    @Override
//    public boolean onMarkerClick(@NonNull Marker marker) {
//        if (markersCustomers != null && markersCustomers.size() > 0 && markersCustomers.get(0).equals(marker)) {
//            openSourcePickerFroFindDriverScreen();
//        } else if (markersCustomers != null && markersCustomers.size() > 0 && markersCustomers.get(1).equals(marker)) {
//            openDestinationPickerFroFindDriverScreen();
//        }
//        return false;
//    }
//
//
//    Timer checkDriveStatusTimer;
//    TimerTask checkDriveStatusTimerTaskETA;
//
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
//    private void callCheckStatus() {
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
//                params.put("latitude", currentLatitude + "");
//                params.put("longitude", currentLongitude + "");
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-Prams", "" + new JSONObject(params));
//
//                Call<IsInRideModel> resultCall = apiInterface.isInRideCallback(params);
//                resultCall.enqueue(new Callback<IsInRideModel>() {
//                    @Override
//                    public void onResponse(Call<IsInRideModel> call, Response<IsInRideModel> response) {
//                        try {
//                            if (response.body().getFlag() == 200) {
//                                if (response.body().getData().getIsInRide()) {
//                                    callApiLoginAccessToken();
//                                }
//                            } else if (response.body().getFlag() == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                    response.body().getFlag() == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()) {
//
//                                com.inride.client.core.util.Utils.logoutUser(mContext, HomeActivity.this);
//                                cancelFindDriverETATime();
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
//                        if (!isDialodShow()) {
//                            somethingWentWrongDialog();
//                        }
//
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
//                //   params.put("reg_wallet_type", String.valueOf(linkedWallet));
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("OTPparams", "" + new JSONObject(params));
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                Call<RideStatusResponse> resultCall = apiInterface.getUserCurrentStatusCallback(params);
//                resultCall.enqueue(new Callback<RideStatusResponse>() {
//                    @Override
//                    public void onResponse(Call<RideStatusResponse> call, Response<RideStatusResponse> response) {
//                        if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == response.body().getFlag()) {
//
//                            Gson gson = new Gson();
//                            String successResponse = gson.toJson(response.body());
//                            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, "");
//                            if (response.body().getLastEngagementInfo() != null &&
//                                    (response.body().getFlag() == 132 || response.body().getFlag() == 105)) {
//                                LastEngagementInfo lastEngagementInfo = response.body().getLastEngagementInfo().get(0);
//                                String mLastEngagmentData = gson.toJson(lastEngagementInfo);
//
//                                if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.getStatus() ||
//                                        EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.getStatus() ||
//                                        EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.getStatus() ||
//                                        EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.getStatus()) {
//                                    cancelFindDriverETATime();
//                                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, mLastEngagmentData);
//                                    Intent i = new Intent(mContext, ArrvingDriverActivity.class);
//                                    i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                                    startActivity(i);
//                                } else {
//                                    cancelFindDriverETATime();
//                                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "");
//                                    new Handler().postDelayed(() -> {
//                                        Intent intent = new Intent(mContext, HomeActivity.class);
//                                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                                        startActivity(intent);
//
//                                    }, 1000);
//                                }
//                            } else if (response.body() != null &&
//                                    response.body().getFlag() == 134) {
//
//                                cancelFindDriverETATime();
//                                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "");
//                                LastRide lastRide = response.body().getLastRide();
//                                String mLastRideData = gson.toJson(lastRide);
//                                Preferences.save(mContext, Preferences.LAST_RIDE_DATA, mLastRideData);
//
//                                ArrvingDriverActivity.cancelETATime();
//                                Intent intent = new Intent(mContext, RatingScreenActivity.class);
//                                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                                startActivity(intent);
//
//                            } else {
//                                cancelFindDriverETATime();
//                                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "");
//                                new Handler().postDelayed(() -> {
//                                    Intent intent = new Intent(mContext, HomeActivity.class);
//                                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                                    startActivity(intent);
//                                }, 1000);
//                            }
//
//                        } else if (ApiResponseFlags.ACTION_RIDE.getOrdinal() == (response.body() != null ? response.body().getFlag() : null)) {
//                            Gson gson = new Gson();
//                            if (Preferences.get(mContext, Preferences.ENCRYPTION_URLS).contains("get_current_user_status")) {
//                                String decryptedData = EncryptionUtils.decrypt(response.body().getEncryptData());
//                                RideStatusResponse mDataResponse = gson.fromJson(decryptedData, RideStatusResponse.class);
//                                Log.e("EVI===", decryptedData + "");
//                                decryptedDataGetCurrentUserStatus(mDataResponse);
//                                //response.body().setData(mDataResponse);
//                            }
//                        } else if (response.body() != null &&
//                                response.body().getFlag() == 134) {
//                            cancelFindDriverETATime();
//                            Gson gson = new Gson();
//                            Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "");
//                            LastRide lastRide = response.body().getLastRide();
//                            String mLastRideData = gson.toJson(lastRide);
//                            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, mLastRideData);
//                            ArrvingDriverActivity.cancelETATime();
//                            Intent intent = new Intent(mContext, RatingScreenActivity.class);
//                            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                            startActivity(intent);
//
//                        } else if (response.body().getFlag() == 101 || response.body().getFlag() == 401) {
//                            cancelFindDriverETATime();
//                            Toast.makeText(mContext, response.body().getError(), Toast.LENGTH_SHORT).show();
//                            Intent intent = new Intent(mContext, ChooseLoginActivity.class);
//                            intent.putExtra("no_anim", "yes");
//                            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                            mContext.startActivity(intent);
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<RideStatusResponse> call, Throwable t) {
//                        t.printStackTrace();
//                        //	Toast.makeText(mContext,  getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//
//    // Search Autocomplete
//    private void filterSearchAutocompleteApi(String searchKey, String sourceType) {
//        Gson gson = new Gson();
//        String geoCodeSequenceData = Preferences.get(mContext, Preferences.KEY_SEARCH_SEQUANCE);
//        if (!geoCodeSequenceData.equalsIgnoreCase("")) {
//            Type reversePriorityListType = new TypeToken<ArrayList<ReverseApiPriority>>() {
//            }.getType();
//            // ArrayList<ReverseApiPriority> mapPolylineList = gson.fromJson(geoCodeSequenceData, reversePriorityListType);
//            ArrayList<ReverseApiPriority> modify = gson.fromJson(geoCodeSequenceData, reversePriorityListType);
//
//            int linePosition = 0;
//            if (modify.size() > 0) {
//                String mapName = modify.get(0).getMapName();
//                String urlToCall = modify.get(0).getInfo().getUrl();
//                if (mapName.equalsIgnoreCase("ONPREMISES")) {
//                    Log.e("filterSearch", "GOOGLE");
//                    urlToCall = urlToCall + "" + searchKey;
//                    callSearchOpenPremises(linePosition, modify, urlToCall, sourceType);
//                } else if (mapName.equalsIgnoreCase("GOOGLE")) {
//                    Log.e("filterSearch", "GoogleAPI");
//                    String lat = Preferences.get(this, Preferences.KEY_LATITUDE);
//                    String longt = Preferences.get(this, Preferences.KEY_LONGITUDE);
//                    String langugage = Preferences.get(this, Preferences.KEY_LANGUAGE);
//                    String googleMapKey = Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY);
//                    String location = lat + "," + longt;
//
//                    urlToCall = urlToCall + "input=" + searchKey + "&location=" + location + "&radius=100&language=" + langugage + "&key=" + googleMapKey;
//                    callGoogleMapAutoComplete(linePosition, modify, urlToCall, sourceType);
//                } else if (mapName.equalsIgnoreCase("SELFSERVER")) {
//                    urlToCall = urlToCall + "" + searchKey;
//                    callSearchSelfServer(linePosition, modify, urlToCall, sourceType);
//                    Log.e("filterSearch", "SELFAPI");
//                }
//            }
//        }
//    }
//
//    private void callSearchOpenPremises(int position, ArrayList<ReverseApiPriority> modify,
//                                        String urlToCall, String sourceType) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//                Call<JsonArray> resultCall = apiInterface.searchAutoCompleteOpenPremisesCallback(urlToCall);
//
//                resultCall.enqueue(new Callback<JsonArray>() {
//                    @Override
//                    public void onResponse(Call<JsonArray> call, Response<JsonArray> response) {
//                        try {
//                            JSONArray jsonArray = new JSONArray(response.body().toString());
//                            ArrayList<SelfServerSearchModel> selfServerSearchList = new ArrayList<>();
//                            if (jsonArray.length() == 0) {
//
//                            } else {
//                                for (int i = 0; i < jsonArray.length(); i++) {
//                                    JSONObject jsonObject = jsonArray.getJSONObject(i);
//                                    SelfServerSearchModel selfServerSearchModel = new SelfServerSearchModel();
//                                    selfServerSearchModel.setAddress_name(jsonObject.getString("display_name"));
//                                    selfServerSearchModel.setLat(jsonObject.getString("lat"));
//                                    selfServerSearchModel.setLon(jsonObject.getString("lon"));
//                                    selfServerSearchList.add(selfServerSearchModel);
//                                }
//                            }
//                            SelfSearchAutocompleteAdapter selfSearchAutocompleteAdapter = new SelfSearchAutocompleteAdapter(mContext, selfServerSearchList, sourceType);
//                            recyclerAutoCompleteSearch.setAdapter(selfSearchAutocompleteAdapter);
//
//
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                            callSearchAfterFail(position, modify, urlToCall, sourceType);
//                        }
//
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonArray> call, Throwable t) {
//                        Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
//                        callSearchAfterFail(position, modify, urlToCall, sourceType);
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//                callSearchAfterFail(position, modify, urlToCall, sourceType);
//            }
//        }
//    }
//
//    private void callSearchSelfServer(int position, ArrayList<ReverseApiPriority> modify,
//                                      String urlToCall, String sourceType) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//                Call<JsonObject> resultCall = apiInterface.searchAutoCompleteCallback(urlToCall);
//
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//
//
//                            ArrayList<SelfServerSearchModel> selfServerSearchList = new ArrayList<>();
//                            JSONObject mObj = new JSONObject(response.body().toString());
//                            JSONArray jsonArray = mObj.getJSONArray("data");
//                            if (jsonArray.length() == 0) {
//
//                            } else {
//                                for (int i = 0; i < jsonArray.length(); i++) {
//                                    JSONObject jsonObject = jsonArray.getJSONObject(i);
//                                    SelfServerSearchModel selfServerSearchModel = new SelfServerSearchModel();
//                                    selfServerSearchModel.setAddress_name(jsonObject.getString("display_name"));
//                                    selfServerSearchModel.setLat(jsonObject.getString("lat"));
//                                    selfServerSearchModel.setLon(jsonObject.getString("lon"));
//                                    selfServerSearchList.add(selfServerSearchModel);
//                                }
//                            }
//                            SelfSearchAutocompleteAdapter selfSearchAutocompleteAdapter = new SelfSearchAutocompleteAdapter(mContext, selfServerSearchList, sourceType);
//                            recyclerAutoCompleteSearch.setAdapter(selfSearchAutocompleteAdapter);
//
//
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                            callSearchAfterFail(position, modify, urlToCall, sourceType);
//                        }
//
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        t.printStackTrace();
//                        Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
//                        callSearchAfterFail(position, modify, urlToCall, sourceType);
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//                callSearchAfterFail(position, modify, urlToCall, sourceType);
//            }
//        }
//    }
//
//    private void callSearchAfterFail(int linePosition, ArrayList<ReverseApiPriority> modify, String urlToCall, String sourceType) {
//        int updatePosition = linePosition + 1;
//        if (updatePosition >= modify.size()) {
//            System.out.println("Position is greater than the list size.");
//        } else {
//            String mapName = modify.get(updatePosition).getMapName();
//            if (mapName.equalsIgnoreCase("ONPREMISES")) {
//                Log.e("filterSearch", "ONPREMISES");
//                callSearchOpenPremises(updatePosition, modify, urlToCall, sourceType);
//            } else if (mapName.equalsIgnoreCase("GOOGLE")) {
//                Log.e("filterSearch", "GoogleAPI");
//                callGoogleMapAutoComplete(linePosition, modify, urlToCall, sourceType);
//            } else if (mapName.equalsIgnoreCase("SELFSERVER")) {
//                callSearchSelfServer(updatePosition, modify, urlToCall, sourceType);
//                Log.e("filterSearch", "SELFAPI");
//            }
//        }
//    }
//
//    private void callGoogleMapAutoComplete(int linePosition, ArrayList<ReverseApiPriority> modify, String urlToCall, String sourceType) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getGoogleMapClient().create(ApiInterface.class);
//                Call<JsonObject> resultCall = apiInterface.searchAutoCompleteCallback(urlToCall);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//                            JSONObject mObj = new JSONObject(response.body().toString());
//                            Gson g_son = new GsonBuilder().create();
//                            String myJson = g_son.toJson(mObj.toString());
//                            Log.i("SearchResponse", "" + myJson);
//                            PlacesAutocompleteResponse placesAutocompleteResponse =
//                                    new GsonBuilder().create().fromJson(mObj.toString(), PlacesAutocompleteResponse.class);
//
//                            GoogleMapAutocompleteAdapter googleMapAutocompleteAdapter = new GoogleMapAutocompleteAdapter(mContext,
//                                    (ArrayList<Prediction>) placesAutocompleteResponse.getPredictions(), sourceType);
//                            recyclerAutoCompleteSearch.setAdapter(googleMapAutocompleteAdapter);
//
//                        } catch (Exception e) {
//                            callSearchAfterFail(linePosition, modify, urlToCall, sourceType);
//                            e.printStackTrace();
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        t.printStackTrace();
//                        callSearchAfterFail(linePosition, modify, urlToCall, sourceType);
//
//                    }
//                });
//            } catch (Exception e) {
//                callSearchAfterFail(linePosition, modify, urlToCall, sourceType);
//                e.printStackTrace();
//            }
//        }
//    }
//
//    private void showPromoCode() {
//        final BottomSheetDialog bottomSheetDialogPromocode = new BottomSheetDialog(this, R.style.DialogStyle);
//        bottomSheetDialogPromocode.setContentView(R.layout.dialog_promo_code);
//        TextView btnApplyCode = bottomSheetDialogPromocode.findViewById(R.id.btnApplyCode);
//        TextView btnApplyCodeDisable = bottomSheetDialogPromocode.findViewById(R.id.btnApplyCodeDisable);
//        TextView tvError = bottomSheetDialogPromocode.findViewById(R.id.tvError);
//        ImageView imgClose = bottomSheetDialogPromocode.findViewById(R.id.imgClose);
//        EditText etPromocode = bottomSheetDialogPromocode.findViewById(R.id.etPromocode);
//        ProgressBar pdLoading = bottomSheetDialogPromocode.findViewById(R.id.pdLoading);
//
//        etPromocode.requestFocus();
//        bottomSheetDialogPromocode.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
//        bottomSheetDialogPromocode.setCanceledOnTouchOutside(false);
//        bottomSheetDialogPromocode.setCancelable(false);
//        btnApplyCode.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if (etPromocode.getText().toString().equals("")) {
//                    etPromocode.setError(mContext.getString(R.string.enter_code));
//                } else {
//                    callApiEnterPromoCode(bottomSheetDialogPromocode, tvError, pdLoading, btnApplyCode, etPromocode.getText().toString());
//                }
//            }
//        });
//        etPromocode.addTextChangedListener(new TextWatcher() {
//            @Override
//            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
//
//            }
//
//            @Override
//            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
//
//            }
//
//            @Override
//            public void afterTextChanged(Editable editable) {
//                if (editable.toString().length() > 0) {
//                    btnApplyCodeDisable.setVisibility(View.GONE);
//                    btnApplyCode.setVisibility(View.VISIBLE);
//                } else {
//                    btnApplyCodeDisable.setVisibility(View.VISIBLE);
//                    btnApplyCode.setVisibility(View.GONE);
//                }
//            }
//        });
//        imgClose.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                bottomSheetDialogPromocode.dismiss();
//            }
//        });
//        bottomSheetDialogPromocode.show();
//
//    }
//
//    private void showFireAnimation() {
//        firework_new.setVisibility(View.VISIBLE);
//        new Handler().postDelayed(new Runnable() {
//            @Override
//            public void run() {
//
//                firework_new.setVisibility(View.GONE);
//            }
//        }, 1500);
//    }
//
//    private void callApiEnterPromoCode(BottomSheetDialog bottomSheetDialog, TextView tvError, ProgressBar progressBar, TextView btnApplyCode, String mCode) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                progressBar.setVisibility(View.VISIBLE);
//                btnApplyCode.setVisibility(View.GONE);
//                tvError.setVisibility(View.GONE);
//                // DialogPopup.showLoadingDialog(activity, getString(R.string.loading));
//                HashMap<String, String> params = new HashMap<>();
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("code", mCode);
//                new HomeUtil().putDefaultParams(params);
//                Log.i("OTPparams", "" + new JSONObject(params));
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                Call<JsonObject> resultCall = apiInterface.enterPromoCode(params);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        progressBar.setVisibility(View.GONE);
//                        btnApplyCode.setVisibility(View.VISIBLE);
//
//                        try {
//                            JSONObject jObj = new JSONObject(response.body().toString());
//                            if (jObj.getInt("flag") == 200) {
//                                String message = jObj.getString("message");
//                                JSONObject jsonObject = jObj.getJSONObject("data");
//                                appliedPromo = jsonObject.getInt("applied_promo_id");
//                                tvEnterCode.setText(mContext.getString(R.string.coupon_applied_new));
//                                relPromoCodeView.setVisibility(View.GONE);
//                                tvError.setTextColor(mContext.getColor(R.color.green));
//                                tvError.setVisibility(View.VISIBLE);
//                                tvError.setText(jObj.getString("message"));
//                                bottomSheetDialog.dismiss();
//                                showFireAnimation();
//                                callApiGetRegionFare();
//                            } else if (jObj.getInt("flag") == 103) {
//                                tvError.setTextColor(mContext.getColor(R.color.red));
//                                tvError.setVisibility(View.VISIBLE);
//                                tvError.setText(jObj.getString("message"));
//                            } else if (jObj.getInt("flag") == 101 || jObj.getInt("flag") == 401) {
//                                Toast.makeText(mContext, "Session expired", Toast.LENGTH_SHORT).show();
//                                Intent intent = new Intent(mContext, ChooseLoginActivity.class);
//                                intent.putExtra("no_anim", "yes");
//                                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                                mContext.startActivity(intent);
//                            }
//                        } catch (Exception e) {
//                            Toast.makeText(mContext, getString(R.string.some_error_occured), Toast.LENGTH_SHORT).show();
//                            e.printStackTrace();
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        progressBar.setVisibility(View.GONE);
//                        btnApplyCode.setVisibility(View.VISIBLE);
//                        t.printStackTrace();
//                        //	Toast.makeText(mContext,  getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
//                    }
//                });
//            } catch (Exception e) {
//                progressBar.setVisibility(View.GONE);
//                btnApplyCode.setVisibility(View.VISIBLE);
//                e.printStackTrace();
//            }
//        }
//    }
//
//    private void callApiStartBid(Region mRegionObj, Double enteredAmount, TextView buttonConfirmRequest) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("drop_location_address", Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + "");
//                params.put("ride_distance", mRegionObj.getRideDistance() + "");
//                params.put("latitude", sourceLatitude + "");
//                params.put("op_drop_latitude", destinationLatitude + "");
//                params.put("pickup_location_address", Preferences.get(mContext, Preferences.KEY_SOURCE_NAME) + "");
//
//                if (Preferences.get(mContext, Preferences.KEY_SOURCE_NAME_SHORT).equalsIgnoreCase("")) {
//                    params.put("short_picup_address", Preferences.get(mContext, Preferences.KEY_SOURCE_NAME) + "");
//                } else {
//                    params.put("short_picup_address", Preferences.get(mContext, Preferences.KEY_SOURCE_NAME_SHORT) + "");
//                }
//
//
//                if (Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME_SHORT).equalsIgnoreCase("")) {
//                    params.put("short_drop_address", Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + "");
//                } else {
//                    params.put("short_drop_address", Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME_SHORT) + "");
//                }
//
//
//                if (appliedPromo != 0) {
//                    params.put("promo_to_apply", appliedPromo + "");
//                    params.put("promo_applied", "1");
//                } else {
//                    params.put("promo_to_apply", "-1");
//                    params.put("promo_applied", "0");
//                }
//                params.put("ride_time", "20");
//                params.put("op_drop_longitude", destinationLongitude + "");
//                params.put("longitude", sourceLongitude + "");
//                params.put("region_id", mRegionObj.getRegionId() + "");
//                params.put("customer_vat", mRegionObj.getVehicleTax() + "");
//                params.put("fare", enteredAmount + "");
//                params.put("customer_base_fare", mRegionObj.getFare() + "");
//                params.put("current_latitude", Preferences.get(mContext, Preferences.KEY_LATITUDE) + "");
//                params.put("current_longitude", Preferences.get(mContext, Preferences.KEY_LONGITUDE) + "");
//                params.put("payment_preference", Preferences.get(mContext, Preferences.KEY_PAYMENT_PREFERENCE) + "");
//                if (mRegionObj.getBidding_structure() != null && !mRegionObj.getBidding_structure().equals("")) {
//                    params.put("bidding_structure", mRegionObj.getBidding_structure() + "");
//                }
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-Prams", "" + new JSONObject(params));
//
//                Call<JsonObject> resultCall = apiInterface.startBidCallback(params);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//
//
//                        try {
//                            JSONObject jObj = new JSONObject(response.body().toString());
//                            if (jObj.getInt("flag") == 200) {
//                                //dialogOffer.dismiss();
//                                JSONObject mJSonObj = jObj.getJSONObject("data");
//                                int sessionId = mJSonObj.getInt("session_id");
//
//                                Intent i = new Intent(mContext, StartBidActivity.class);
//                                i.putExtra("isFromFindDriver", true);
//                                i.putExtra("sessionId", sessionId);
//                                i.putExtra("drop_location_address", Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + "");
//                                i.putExtra("ride_distance", mRegionObj.getRideDistance() + "");
//                                i.putExtra("latitude", sourceLatitude);
//                                i.putExtra("op_drop_latitude", destinationLatitude);
//                                i.putExtra("pickup_location_address", Preferences.get(mContext, Preferences.KEY_SOURCE_NAME) + "");
//                                i.putExtra("ride_time", mRegionObj.getRideTime() + "");
//                                i.putExtra("driver_eta_time", mRegionObj.getNearestDriverEta() + "");
//                                i.putExtra("op_drop_longitude", destinationLongitude);
//                                i.putExtra("longitude", sourceLongitude);
//                                i.putExtra("maxFare", ((double) mRegionObj.getMaxFare()));
//                                i.putExtra("minFare", ((double) mRegionObj.getMinFare()));
//                                i.putExtra("enteredAmount", enteredAmount);
//                                i.putExtra("fare_interval", mRegionObj.getFareInterval());
//                                i.putExtra("mainFare", mRegionObj.getFare() + "");
//                                i.putExtra("currency", mCurrency);
//                                i.putExtra("region_id", mRegionObj.getRegionId());
//                                if (appliedPromo != 0) {
//                                    i.putExtra("promo_to_apply", appliedPromo + "");
//                                    i.putExtra("promo_applied", "1");
//                                } else {
//                                    i.putExtra("promo_to_apply", "-1");
//                                    i.putExtra("promo_applied", "0");
//                                }
//
//                                if (mRegionObj.getBidding_structure() != null && !mRegionObj.getBidding_structure().equals("")) {
//                                    i.putExtra("bidding_structure", mRegionObj.getBidding_structure());
//                                }
//
//                                startActivity(i);
//                                // finish();
//                                // bottomSheetDialog.dismiss();
//
//                            } else if (jObj.getInt("flag") == 426) {
//                                buttonConfirmRequest.setVisibility(View.VISIBLE);
//                                Intent in = new Intent();
//                                in.putExtra("msg", jObj.getString("message") + "");
//                                setResult(1001, in);
//                                //   finish();
//                                //lowWalletDialog(jObj.getString("message"));
//                            } else if (jObj.getInt("flag") == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                    jObj.getInt("flag") == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()) {
//
//                                com.inride.client.core.util.Utils.logoutUser(mContext, HomeActivity.this);
//                            } else if (jObj.getInt("flag") == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
//                                buttonConfirmRequest.setVisibility(View.VISIBLE);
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
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        buttonConfirmRequest.setVisibility(View.VISIBLE);
//                        Constants.BASE_URL = Preferences.get(mContext, Preferences.REMOTE_BASE_URL);
//                        t.printStackTrace();
//                        if (!isDialodShow()) {
//                            somethingWentWrongDialog();
//                        }
//
//                    }
//                });
//            } catch (Exception e) {
//                buttonConfirmRequest.setVisibility(View.VISIBLE);
//                e.printStackTrace();
//                if (!isDialodShow()) {
//                    somethingWentWrongDialog();
//                }
//
//            }
//        }
//    }
//
//
//    private void callApiStartBidHourly(Region mRegionObj, TextView buttonConfirmRequest) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("drop_location_address", Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + "");
//                params.put("ride_distance", mRegionObj.getRideDistance() + "");
//                params.put("latitude", sourceLatitude + "");
//                params.put("op_drop_latitude", destinationLatitude + "");
//                params.put("pickup_location_address", Preferences.get(mContext, Preferences.KEY_SOURCE_NAME) + "");
//                params.put("promo_to_apply", "-1");
//                params.put("promo_applied", "0");
//
//                params.put("ride_time", "20");
//                params.put("op_drop_longitude", destinationLongitude + "");
//                params.put("longitude", sourceLongitude + "");
//                params.put("region_id", mRegionObj.getRegionId() + "");
//                params.put("customer_vat", mRegionObj.getVehicleTax() + "");
//                params.put("customer_base_fare", mRegionObj.getFare() + "");
//                params.put("current_latitude", Preferences.get(mContext, Preferences.KEY_LATITUDE) + "");
//                params.put("current_longitude", Preferences.get(mContext, Preferences.KEY_LONGITUDE) + "");
//                params.put("payment_preference", Preferences.get(mContext, Preferences.KEY_PAYMENT_PREFERENCE) + "");
//                if (mRegionObj.getBidding_structure() != null && !mRegionObj.getBidding_structure().equals("")) {
//                    params.put("bidding_structure", mRegionObj.getBidding_structure() + "");
//                }
//
//                params.put("fare", mRegionObj.getSlot_fare() + "");
//                params.put("slot_matched", mRegionObj.getSelected_slot_matched() + "");
//                params.put("slot_hour", mRegionObj.getSlot_hour() + "");
//
//                if (Preferences.get(mContext, Preferences.KEY_SOURCE_NAME_SHORT).equalsIgnoreCase("")) {
//                    params.put("short_picup_address", Preferences.get(mContext, Preferences.KEY_SOURCE_NAME) + "");
//                } else {
//                    params.put("short_picup_address", Preferences.get(mContext, Preferences.KEY_SOURCE_NAME_SHORT) + "");
//                }
//
//                if (Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME_SHORT).equalsIgnoreCase("")) {
//                    params.put("short_drop_address", Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + "");
//                } else {
//                    params.put("short_drop_address", Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME_SHORT) + "");
//                }
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-Prams", "" + new JSONObject(params));
//
//                Call<JsonObject> resultCall = apiInterface.startBidCallback(params);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//
//
//                        try {
//                            JSONObject jObj = new JSONObject(response.body().toString());
//                            if (jObj.getInt("flag") == 200) {
//                                //dialogOffer.dismiss();
//                                JSONObject mJSonObj = jObj.getJSONObject("data");
//                                int sessionId = mJSonObj.getInt("session_id");
//
//                                Intent i = new Intent(mContext, StartBidActivity.class);
//                                i.putExtra("isFromFindDriver", true);
//                                i.putExtra("sessionId", sessionId);
//                                i.putExtra("drop_location_address", Preferences.get(mContext, Preferences.KEY_DESTINATION_NAME) + "");
//                                i.putExtra("ride_distance", mRegionObj.getRideDistance() + "");
//                                i.putExtra("latitude", sourceLatitude);
//                                i.putExtra("op_drop_latitude", destinationLatitude);
//                                i.putExtra("pickup_location_address", Preferences.get(mContext, Preferences.KEY_SOURCE_NAME) + "");
//                                i.putExtra("ride_time", mRegionObj.getRideTime() + "");
//                                i.putExtra("driver_eta_time", mRegionObj.getNearestDriverEta() + "");
//                                i.putExtra("op_drop_longitude", destinationLongitude);
//                                i.putExtra("longitude", sourceLongitude);
//                                i.putExtra("maxFare", ((double) mRegionObj.getMaxFare()));
//                                i.putExtra("minFare", ((double) mRegionObj.getMinFare()));
//                                i.putExtra("enteredAmount", Double.parseDouble(mRegionObj.getSlot_fare()));
//                                i.putExtra("slot_matched", mRegionObj.getSelected_slot_matched());
//                                i.putExtra("slot_hour", mRegionObj.getSlot_hour());
//
//                                i.putExtra("fare_interval", mRegionObj.getFareInterval());
//                                i.putExtra("mainFare", mRegionObj.getFare() + "");
//                                i.putExtra("currency", mCurrency);
//                                i.putExtra("region_id", mRegionObj.getRegionId());
//                                i.putExtra("promo_to_apply", "-1");
//                                i.putExtra("promo_applied", "0");
//
//                                if (mRegionObj.getBidding_structure() != null && !mRegionObj.getBidding_structure().equals("")) {
//                                    i.putExtra("bidding_structure", mRegionObj.getBidding_structure());
//                                }
//
//                                startActivity(i);
//                                // finish();
//                                // bottomSheetDialog.dismiss();
//
//                            } else if (jObj.getInt("flag") == 426) {
//                                buttonConfirmRequest.setVisibility(View.VISIBLE);
//                                Intent in = new Intent();
//                                in.putExtra("msg", jObj.getString("message") + "");
//                                setResult(1001, in);
//                                //   finish();
//                                //lowWalletDialog(jObj.getString("message"));
//                            } else if (jObj.getInt("flag") == ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
//                                    jObj.getInt("flag") == ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()) {
//
//                                com.inride.client.core.util.Utils.logoutUser(mContext, HomeActivity.this);
//                            } else if (jObj.getInt("flag") == ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()) {
//                                buttonConfirmRequest.setVisibility(View.VISIBLE);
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
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        buttonConfirmRequest.setVisibility(View.VISIBLE);
//                        Constants.BASE_URL = Preferences.get(mContext, Preferences.REMOTE_BASE_URL);
//                        t.printStackTrace();
//                        if (!isDialodShow()) {
//                            somethingWentWrongDialog();
//                        }
//
//                    }
//                });
//            } catch (Exception e) {
//                buttonConfirmRequest.setVisibility(View.VISIBLE);
//                e.printStackTrace();
//                if (!isDialodShow()) {
//                    somethingWentWrongDialog();
//                }
//
//            }
//        }
//    }
//
//
//    public void decryptedDataGetCurrentUserStatus(RideStatusResponse mDataResponse) {
//        if (ApiResponseFlags.ENGAGEMENT_DATA.getOrdinal() == mDataResponse.getFlag()) {
//
//            Gson gson = new Gson();
//            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, "");
//            if (mDataResponse.getLastEngagementInfo() != null &&
//                    (mDataResponse.getFlag() == 132 || mDataResponse.getFlag() == 105)) {
//                LastEngagementInfo lastEngagementInfo = mDataResponse.getLastEngagementInfo().get(0);
//                String mLastEngagmentData = gson.toJson(lastEngagementInfo);
//
//                if (EngagementStatus.ACCEPTED.getOrdinal() == lastEngagementInfo.getStatus() ||
//                        EngagementStatus.STARTED.getOrdinal() == lastEngagementInfo.getStatus() ||
//                        EngagementStatus.RIDE_ON_RIDE.getOrdinal() == lastEngagementInfo.getStatus() ||
//                        EngagementStatus.ARRIVED.getOrdinal() == lastEngagementInfo.getStatus()) {
//                    cancelFindDriverETATime();
//                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, mLastEngagmentData);
//                    Intent i = new Intent(mContext, ArrvingDriverActivity.class);
//                    i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                    startActivity(i);
//                } else {
//                    cancelFindDriverETATime();
//                    Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "");
//                    new Handler().postDelayed(() -> {
//                        Intent intent = new Intent(mContext, HomeActivity.class);
//                        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                        startActivity(intent);
//
//                    }, 1000);
//                }
//            } else if (mDataResponse != null &&
//                    mDataResponse.getFlag() == 134) {
//
//                cancelFindDriverETATime();
//                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "");
//                LastRide lastRide = mDataResponse.getLastRide();
//                String mLastRideData = gson.toJson(lastRide);
//                Preferences.save(mContext, Preferences.LAST_RIDE_DATA, mLastRideData);
//
//                ArrvingDriverActivity.cancelETATime();
//                Intent intent = new Intent(mContext, RatingScreenActivity.class);
//                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                startActivity(intent);
//
//            } else {
//                cancelFindDriverETATime();
//                Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "");
//                new Handler().postDelayed(() -> {
//                    Intent intent = new Intent(mContext, HomeActivity.class);
//                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                    startActivity(intent);
//                }, 1000);
//            }
//
//        } else if (mDataResponse != null && mDataResponse.getFlag() == 134) {
//            cancelFindDriverETATime();
//            Gson gson = new Gson();
//            Preferences.save(mContext, Preferences.LAST_ENGAGEMENT_DATA, "");
//            LastRide lastRide = mDataResponse.getLastRide();
//            String mLastRideData = gson.toJson(lastRide);
//            Preferences.save(mContext, Preferences.LAST_RIDE_DATA, mLastRideData);
//            ArrvingDriverActivity.cancelETATime();
//            Intent intent = new Intent(mContext, RatingScreenActivity.class);
//            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//            startActivity(intent);
//
//        } else if (mDataResponse.getFlag() == 101 || mDataResponse.getFlag() == 401) {
//            cancelFindDriverETATime();
//            Toast.makeText(mContext, mDataResponse.getError(), Toast.LENGTH_SHORT).show();
//            Intent intent = new Intent(mContext, ChooseLoginActivity.class);
//            intent.putExtra("no_anim", "yes");
//            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
//            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//            mContext.startActivity(intent);
//        }
//    }
//
//
//    public void getWalletBalance() {
//        if (MyApplication.getInstance().isOnline()) {
//            ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//            String access_token = Preferences.get(mContext, Preferences.ACCESS_TOKEN);
//            HashMap<String, String> params = new HashMap<>();
//            params.put("access_token", access_token);
//            params.put("latitude", Preferences.get(mContext, Preferences.KEY_LATITUDE));
//            params.put("longitude", Preferences.get(mContext, Preferences.KEY_LONGITUDE));
//            new HomeUtil().putDefaultParams(params);
//            Call<JsonObject> resultCall = apiInterface.fetchWalletBalanceCallback(params);
//            resultCall.enqueue(new Callback<JsonObject>() {
//                @Override
//                public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                    try {
//                        JSONObject jObj = new JSONObject(response.body().toString());
//                        if (jObj != null) {
//                            int flag = jObj.optInt("flag", ApiResponseFlags.SUCCESS_FLAG.getOrdinal());
//
//                            if (flag == ApiResponseFlags.SUCCESS_FLAG.getOrdinal()) {
//                                JSONObject jObjData = jObj.getJSONObject("data");
//                                double walletBalance = jObjData.getDouble("wallet_balace");
//                                float walletBalanceFloat = (float) walletBalance;
//                                Preferences.saveFloat(mContext, Preferences.WALLET_BALANCE, walletBalanceFloat);
//                            }
//                        }
//
//                    } catch (Exception exception) {
//                        exception.printStackTrace();
//                    }
//                }
//
//                @Override
//                public void onFailure(Call<JsonObject> call, Throwable t) {
//                }
//            });
//        }
//    }
//}