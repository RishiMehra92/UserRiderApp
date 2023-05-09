package com.inride.android.activity;

import static android.Manifest.permission.ACCESS_COARSE_LOCATION;
import static android.Manifest.permission.ACCESS_FINE_LOCATION;

import androidx.annotation.Nullable;
import androidx.coordinatorlayout.widget.CoordinatorLayout;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;


import android.Manifest;
import android.animation.ValueAnimator;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Point;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.StrictMode;
import android.provider.Settings;
import android.text.TextUtils;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.DragEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.github.florent37.singledateandtimepicker.SingleDateAndTimePicker;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.Projection;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MapStyleOptions;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.inride.android.Models.driveNearby.AnimationCarUtils;
import com.inride.android.Models.driveNearby.MapUtils;
import com.inride.android.Models.driveNearby.NearDriverModel;
import com.inride.android.database.AndroidDatabaseManager;
import com.inride.android.locationservuce.ForegroundLocationService;
import com.makeramen.roundedimageview.RoundedImageView;
import com.squareup.picasso.Picasso;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import com.inride.android.Account.AccountActivity;
import com.inride.android.HomeUtil;
import com.inride.android.Models.CategoryModel;
import com.inride.android.Models.fetchaddress.FetchAddress;
import com.inride.android.Models.fetchaddress.Recent;
import com.inride.android.Models.fetchaddress.SavedAddress;
import com.inride.android.Models.hometab.Datum;
import com.inride.android.Models.hometab.HomeTabListModel;
import com.inride.android.Models.hometab.MessageEvent;
import com.inride.android.Models.settingModel.SettingResponse;
import com.inride.android.Models.settingModel.SideMenu;
import com.inride.android.NewSchedule.ScheduleSearchPickupPlaceActivity;
import com.inride.android.Promotion.PromotionActivity;
import com.inride.android.R;
import com.inride.android.RideHistory.RideTransactionsActivity;
import com.inride.android.TicketActivity;
import com.inride.android.Utils.MyApplication;
import com.inride.android.Wallet.WalletBalanceActivity;
import com.inride.android.activity.placepicker.PlacePicker;
import com.inride.android.adapters.GoogleMapAutocompleteAdapter;
import com.inride.android.adapters.MenuListAdapter;
import com.inride.android.adapters.ViewPagerAdapter;
import com.inride.android.common.MapStateListener;
import com.inride.android.common.Preferences;
import com.inride.android.common.TopSheetBehavior;
import com.inride.android.common.TouchableMapFragment;
import com.inride.android.common.Utils;

import com.inride.android.home.placepicker.MapType;
import com.inride.android.location.IBaseLocationListener;
import com.inride.android.receiver.MyReceiver;
import com.inride.android.responseModel.autocompleteResponse.PlacesAutocompleteResponse;
import com.inride.android.responseModel.autocompleteResponse.Prediction;
import com.inride.android.responseModel.finddriver.FindADriverResponse;
import com.inride.android.retrofit.ApiClient;
import com.inride.android.retrofit.ApiInterface;

import kotlin.jvm.internal.Intrinsics;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends BaseActivity implements OnMapReadyCallback, DrawerLayout.DrawerListener,IBaseLocationListener {

    protected LocationManager locationManager;
    private ArrayList permissionsToRequest;
    private ArrayList permissionsRejected = new ArrayList();
    private ArrayList permissions = new ArrayList();
    private final static int ALL_PERMISSIONS_RESULT = 101;
    Context mContext = this;
    private GoogleMap mMap;
    TouchableMapFragment mapTouchFragment;

    double currentLatitude = 0.0;
    double currentLongitude = 0.0;
    ConstraintLayout slidingLayoutInital,topBarAnimation;
    BottomSheetBehavior behaviorInitial;
    TopSheetBehavior topBehaviour;
    CoordinatorLayout initialLayout;
    TextView cancelTxtView;
    LinearLayout llSearchView, ll_schedule;;
    LinearLayout imgSetOnMapDestination,imgSetOnMapSource;
    ImageView imageViewSearchGPSIcon,imageViewSearchInital;
    TabLayout tabLayout;
    TabLayout tabsInside;
    List<com.inride.android.Models.driveNearby.Datum > mMarkerList = new ArrayList<>();

    RelativeLayout relDestinationWhereTo,relSourceWhereTo,llWhereTo;
    EditText editTextSearchDestInitial,editTextSearchInitial;
    int screenHeight = 0;
    double bottomSheetOffset = 0.0;
    RelativeLayout imageViewBackSearch;
    private boolean isBottomSheetSlide = true;
    private boolean isBackButtonPress = false;
    private boolean isPickUp = true;
    LinearLayout linearRecentView,llTabs;
    private boolean isScheduleON = false;
    private boolean isBackPress = false;
    TextView txt_TextUserName;
    ImageView imgCloseDestination,imgCloseSource;
    RecyclerView recyclerAutoCompleteSearch;
    RecyclerView recyclerMenuList;
    TextView textViewTitleWhere;
    List<com.inride.android.Models.settingModel.DefaultCity> mDefaultCityList = new ArrayList<>();
    List<SideMenu> mUserMenu = new ArrayList<>();
    ImageView imgCurrentLocation;
    Menu navigationMenu;
    ViewPager viewPager;
    ViewPager viewPagerInside;
    RoundedImageView RIUserImage;
    RelativeLayout rr_becomeDriverView;
    RelativeLayout rlAddressDest;
    String scheduleDateTime="";
    ConstraintLayout bottomDatePicker;
    TextView buttonScheduleTime;
    TextView txt_newScheduleView,txt_scheduleTimeView;
    LinearLayout inner;
    List<CategoryModel> categoryModelList;
    CategoryModel categoryModel;
    DrawerLayout drawerLayout;

    ViewPagerAdapter viewPagerAdapter;
    ViewPagerAdapter viewPagerAdapterInside;
    List<Datum> homeTabListModel = new ArrayList<>();
    private FusedLocationProviderClient fusedLocationClient;

    SupportMapFragment mapFragment;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }

    Boolean isOpenWhereTo = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if(!Preferences.get(mContext,Preferences.LAST_SESSION_DATA).equals("")) {
            Intent i  = new Intent(mContext,StartBidActivity.class);
            startActivity(i);
        }
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        screenHeight = displayMetrics.heightPixels;
        setContentView(R.layout.activity_home);

        StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();

        StrictMode.setThreadPolicy(policy);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        tabLayout=(TabLayout) findViewById(R.id.tabs);
        tabsInside=(TabLayout) findViewById(R.id.tabsInside);
        viewPager = (ViewPager) findViewById(R.id.viewPager);
        viewPagerInside = (ViewPager) findViewById(R.id.viewPagerInside);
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


        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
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
        });

        viewPagerInside.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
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
        });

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

        // Stop Service if start
        Intent stopForground = new Intent(mContext, ForegroundLocationService.class);
        stopService(stopForground);


        if(Preferences.get(mContext,Preferences.KEY_LAST_SYNC_DATE).equals("")){
            SimpleDateFormat timeStampFormat = new SimpleDateFormat("dd/MM/yyyy");
            Date myDate = new Date();
            String currentDate = timeStampFormat.format(myDate);
            Preferences.save(mContext,Preferences.KEY_LAST_SYNC_DATE,currentDate);
            Log.d("rajuuuuu",currentDate);
            callFetchAddress("1");
        }else{
            try{
                String lastDate =  Preferences.get(mContext,Preferences.KEY_LAST_SYNC_DATE);
                Log.d("rajuuuuu11",Preferences.get(mContext,Preferences.KEY_LAST_SYNC_DATE));

                Date myDate = new Date();
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                String currentDate = sdf.format(myDate);
                Log.d("rajuuuuu22",currentDate);
                if (currentDate.equals(lastDate) ) {
                    Log.d("rajuuuuu","111");
                }else{
                    Log.d("rajuuuuu","2222");
                    Preferences.save(mContext,Preferences.KEY_LAST_SYNC_DATE,currentDate);
                    Log.d("rajuuuuu",currentDate);
                    callFetchAddress("2");
                }
            }catch (Exception e){
                e.printStackTrace();
            }
        }



        rlAddressDest = (RelativeLayout) findViewById(R.id.rlAddressDest);
        initCategoryData();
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

        if(!Preferences.get(mContext,Preferences.KEY_LATITUDE).equals("")){
            currentLatitude = Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE));
            currentLongitude= Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE));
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
        imgCurrentLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showCurrentLocationAndCenter();
            }
        });


        drawerLayout=findViewById(R.id.drawerLayout);
        findViewById(R.id.menuImgView).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });

        findViewById(R.id.menuImgViewForNoInternet).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });
        drawerLayout.setDrawerListener(this);
        NavigationView navigationView= findViewById(R.id.navigationView);
        navigationView.setItemIconTintList(null);


        float offset = .15f * getResources().getDisplayMetrics().widthPixels ;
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
        cancelTxtView = findViewById(R.id.cancelTxtView);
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


        mapTouchFragment =  (TouchableMapFragment) getSupportFragmentManager().findFragmentById(R.id.googleMap);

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
        bottomDatePicker = findViewById(R.id.BottomDatePicker);

        ll_schedule = findViewById(R.id.ll_schedule);

        buttonScheduleTime = findViewById(R.id.buttonScheduleTime);
        txt_newScheduleView = findViewById(R.id.txt_newScheduleView);
        txt_scheduleTimeView = findViewById(R.id.txt_scheduleTimeView);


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
        initialLayout = findViewById(R.id.initialLayout);


        topBehaviour = TopSheetBehavior.from(topBarAnimation);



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

        /*llSetOnMapSource.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isPickUp){
                    setOnMapSourceClick();
                }else{
                    setOnMapDestinationClick();
                }
            }
        });*/



        editTextSearchDestInitial.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if(!s.toString().equals("")){
                    topBehaviour.setState(TopSheetBehavior.STATE_EXPANDED);
                    if(!s.toString().equals("")){
                        imgCloseDestination.setVisibility(View.VISIBLE);

                        if(s.toString().length()>3){
                            llSearchView.setVisibility(View.VISIBLE);
                            linearRecentView.setVisibility(View.GONE);
                            if(s.toString().length() %2 ==0){
                                callGoogleMapAutoCompleteApi(s.toString(),"destination");
                            }
                        }
                    }else{
                        imgCloseDestination.setVisibility(View.GONE);
                        llSearchView.setVisibility(View.GONE);
                        linearRecentView.setVisibility(View.VISIBLE);
                        setvisibilityRecentList();
                    }
                }else{
                    imgCloseDestination.setVisibility(View.GONE);
                    imgCloseDestination.setVisibility(View.GONE);
                    llSearchView.setVisibility(View.GONE);
                    linearRecentView.setVisibility(View.VISIBLE);
                    setvisibilityRecentList();
                }
            }
        });

        editTextSearchDestInitial.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean b) {
                if(!isBackButtonPress){
                    isPickUp = false;
                    textViewTitleWhere.setText(mContext.getString(R.string.assigning_state_edit_text_hint));

                    //relDestinationWhereTo.setBackground(getDrawable(R.drawable.bg_grey_corner));
                    relSourceWhereTo.setBackground(getDrawable(R.drawable.bg_grey_corner));
                    relDestinationWhereTo.setBackground(getDrawable(R.drawable.bg_menu_item_color_black));

                    Log.d("huhhhhhhhh","kkdsfdsfds");

                    EventBus.getDefault().post(new MessageEvent("DESTINATION"));

                    imgSetOnMapDestination.setVisibility(View.VISIBLE);
                    imgSetOnMapSource.setVisibility(View.GONE);
                    llSearchView.setVisibility(View.GONE);
                    linearRecentView.setVisibility(View.VISIBLE);
                    imageViewSearchGPSIcon.setImageResource(R.drawable.ic_source_front);
                    imageViewSearchInital.setImageResource(R.drawable.ic_search_black);

                    Log.e("setLocation","1-"+editTextSearchInitial.getText().toString());
                    if(editTextSearchInitial.getText().toString().equals("")){
                        editTextSearchInitial.setText("Current Location");
                    }else{
                        if(editTextSearchInitial.getText().toString().equals(Preferences.get(mContext,Preferences.KEY_CURRENT_LOCATION))){
                            editTextSearchInitial.setText("Current Location");
                        }else if(editTextSearchInitial.getText().toString().equals("Current Location")){
                            editTextSearchInitial.setText("Current Location");
                        }else{
                            Log.e("setLocation","1");
                        }
                    }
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
                if(!s.toString().equals("")){
                    //topBehaviour.setState(TopSheetBehavior.STATE_EXPANDED);
                    if(!s.toString().equals("") && !s.toString().equals("Current Location") ){
                        imgCloseSource.setVisibility(View.VISIBLE);
                        if(s.toString().length()>3){
                            llSearchView.setVisibility(View.VISIBLE);
                            linearRecentView.setVisibility(View.GONE);

                            if(s.toString().length() %2 ==0) {
                                callGoogleMapAutoCompleteApi(s.toString(),"source");
                            }
                        }
                    }else{
                        imgCloseSource.setVisibility(View.GONE);
                        llSearchView.setVisibility(View.GONE);
                        linearRecentView.setVisibility(View.VISIBLE);
                        setvisibilityRecentList();
                    }
                }else{
                    imgCloseSource.setVisibility(View.GONE);
                    llSearchView.setVisibility(View.GONE);
                    linearRecentView.setVisibility(View.VISIBLE);
                    setvisibilityRecentList();
                }
            }
        });

        editTextSearchInitial.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean b) {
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

                Log.e("setLocation-5-",editTextSearchInitial.getText().toString());
                if(editTextSearchInitial.getText().toString().equals("")){
                    editTextSearchInitial.setText("");
                }else{
                    if(editTextSearchInitial.getText().toString().equals("Current Location")){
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
            if (!isScheduleON){
                try {
                    isPickUp = false;
                    isBottomSheetSlide = true;
                    behaviorInitial.setState(BottomSheetBehavior.STATE_EXPANDED);
                    editTextSearchDestInitial.setText("");

                    new Handler().post(new Runnable() {
                        @Override
                        public void run() {
                            Log.e("AmanRajhans","llWhereTo");
                            topBehaviour.setPeekHeight((int) topBarAnimation.getMeasuredHeight());
                            topBarAnimation.requestLayout();
                        }
                    });
                } catch (Exception e12) {
                    e12.printStackTrace();
                }
            }
            else{
                Intent i = new Intent(mContext, ScheduleSearchPickupPlaceActivity.class);
                i.putExtra("ScheduleTime",txt_scheduleTimeView.getText().toString());
                startActivity(i);
                overridePendingTransition(R.anim.slide_in_bottom, R.anim.slide_out_bottom);
            }
        });


        behaviorInitial.setDraggable(true);
        slidingLayoutInital.setOnDragListener(new View.OnDragListener() {
            @Override
            public boolean onDrag(View view, DragEvent dragEvent) {
                Log.e("Aman--", "dragEvent+ " +dragEvent);
                return false;
            }
        });

        topBehaviour.setTopSheetCallback(new TopSheetBehavior.TopSheetCallback() {
            @Override
            public void onStateChanged(@NonNull View bottomSheet, int newState) {
                Log.d("SHUBHAMNEWS-topBehaviour",newState+"");
            }

            @Override
            public void onSlide(@NonNull View bottomSheet, float slideOffset) {

            }
        });


        if(getIntent().getBooleanExtra("isFromRatingScreen",false)){
            try {
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        behaviorInitial.setState(BottomSheetBehavior.STATE_COLLAPSED);
                        topBehaviour.setState(TopSheetBehavior.STATE_COLLAPSED);
                    }
                },100);
            } catch (Exception e12) {
                e12.printStackTrace();
            }
        }


        behaviorInitial.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override
            public void onStateChanged(@NonNull View bottomSheet, int newState) {

                Log.d("SHUBHAMNEWS",newState+"");
                if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
                    behaviorInitial.setDraggable(true);
                    //behaviorInitial.setAllowUserDragging(true);
                    isBottomSheetSlide = true;
                    slidingLayoutInital.animate().alpha(1f).setDuration(100);
                    linearRecentView.setVisibility(View.GONE);
                    llSearchView.setVisibility(View.GONE);
                    if(topBehaviour.getState() == TopSheetBehavior.STATE_EXPANDED){
                        topBehaviour.setState(TopSheetBehavior.STATE_COLLAPSED);
                    }
                    topBarAnimation.setAlpha(1);
                    Utils.hideSoftKeyboard(HomeActivity.this,editTextSearchDestInitial);
                }
                else if (newState == BottomSheetBehavior.STATE_EXPANDED) {
                    behaviorInitial.setDraggable(false);
                    // linearRecentView.setVisibility(View.VISIBLE);
                    isBottomSheetSlide = false;
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            Utils.showKeyboard(HomeActivity.this,editTextSearchDestInitial);
                        }
                    },300);
                }
            }

            @Override
            public void onSlide(@NonNull View bottomSheet, float slideOffset) {
                int[] locationOnScreen = new int[2];
                bottomSheet.getLocationOnScreen(locationOnScreen);
                double newvalueWHere = 1.0 - (slideOffset);
                double newvalue = 1.0 - (slideOffset+0.2);
                double newvalueForWhere = 1.0 - (slideOffset+0.7);

                bottomSheetOffset = slideOffset;
                Log.d(
                        "slideOffset",
                        slideOffset+"-"+isBottomSheetSlide
                );

                if(slideOffset > 0.8 ){
                    if(isBottomSheetSlide) {
                        Log.e("setLocation","2-"+editTextSearchInitial.getText().toString());

                        if(editTextSearchInitial.getText().toString().equals("")){
                            editTextSearchInitial.setText("Current Location");
                        }else{
                            if(editTextSearchInitial.getText().toString().equals(Preferences.get(mContext,Preferences.KEY_CURRENT_LOCATION))){
                                editTextSearchInitial.setText("Current Location");
                            }else if(editTextSearchInitial.getText().toString().equals("Current Location")){
                                editTextSearchInitial.setText("Current Location");
                            }else{
                                Log.e("setLocation","2");
                                editTextSearchInitial.setText(Preferences.get(mContext,Preferences.KEY_CURRENT_LOCATION));
                            }
                        }

                         Log.d("PRAAAA","22222");
                        //behaviorInitial.setDraggable(false);
                        linearRecentView.setVisibility(View.VISIBLE);
                        llSearchView.setVisibility(View.GONE);
                        setvisibilityRecentList();
                        editTextSearchDestInitial.requestFocus();
                        //behaviorInitial.setState(BottomSheetBehavior.STATE_EXPANDED);
                        //textViewRecentAddresses.setTextColor(getResources().getColor(R.color.greennew));
                        behaviorInitial.setDraggable(false);
                        llWhereTo.setAlpha(0.f);
                    }
                }else if(slideOffset > 0.7){
                    llWhereTo.setAlpha(0f);
                }else if(slideOffset > 0.6){
                    llWhereTo.setAlpha(0.1f);
                }
                else if(slideOffset > 0.5){
                    llWhereTo.setAlpha(0.3f);
                }
                else if(slideOffset > 0.4){
                    llWhereTo.setAlpha(0.5f);
                    Log.d( "SHUBHAMM0002 0.4","0.4" );
                    llSearchView.setAlpha(0);
                    linearRecentView.setAlpha(0);
                    isBottomSheetSlide = true;
                    //llTabs.animate().alpha(0f).setDuration(700);
                }
                else if(slideOffset > 0.2){

                    Log.d( "SHUBHAMM0002","0.2" );

                    llSearchView.setAlpha(0);
                    linearRecentView.setAlpha(0);
                    //llTabs.animate().alpha(0f).setDuration(700);
                }
                else if(slideOffset == 0.0){
                    Log.d( "SHUBHAMM0002","0.0" );
                    //slidingLayoutInital.animate().alpha(1f).setDuration(100);
                    llWhereTo.animate().alpha(1f).setDuration(700);
                    linearRecentView.setVisibility(View.GONE);
                    llSearchView.setVisibility(View.GONE);
                    editTextSearchDestInitial.clearFocus();
                    //llTabs.animate().alpha(1f).setDuration(700);

                    Utils.hideKeyboard(HomeActivity.this);
                    Log.d("AMANA",topBehaviour.getState()+"");

                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if(bottomSheetOffset == 0.0 && topBehaviour.getPeekHeight() > 0){
                                Log.e("AmanRajhans","bottomSheetOffset");
                                Log.e("Aman new fnction ", String.valueOf(topBehaviour.getPeekHeight() ));
                                topBehaviour.setPeekHeight((int) 0);
                                topBehaviour.setState(TopSheetBehavior.STATE_COLLAPSED);
                            }
                        }
                    },500);
                }else{
                    // llTabs.animate().alpha((float) newvalue).setDuration(700);
                    // recyclerRecentHome.animate().alpha((float) newvalue).setDuration(700);
                    //rlAddressDest.animate().alpha((float) newvalueWHere ).setDuration(700);
                }

                if(isBottomSheetSlide) {

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            int mVal = topBarAnimation.getMeasuredHeight() - (locationOnScreen[1]);
                            double calcualtePerce = (screenHeight / 100.0f) * 22;
                            double mValWithPlus = mVal + calcualtePerce;

//                            Log.e("Amanann FINAL+cl_pickup_drop", String.valueOf(topBehaviour.getPeekHeight()));
//                            Log.e("HomeBehaviour FINAL+locationOnScreen", String.valueOf(locationOnScreen[1]));
//                            Log.e("HomeBehaviour FINAL+mVal", String.valueOf(mVal));
//                            Log.e("HomeBehaviour FINAL+calcualtePerce", String.valueOf(calcualtePerce));
//                            Log.e("HomeBehaviour FINALPEEK+mValWithPlus", String.valueOf(mValWithPlus));
//                            Log.e("HomeBehaviour FINALPEEK+slidingLayoutInital", String.valueOf(slidingLayoutInital.getMeasuredHeight()));


                            //Log.e("Aman HomeBehaviour mValWithPlus", String.valueOf(mValWithPlus));
                            if (mValWithPlus > topBarAnimation.getMeasuredHeight()) {
                                Log.e("Aman HomeBehaviour INNFSSFNN", String.valueOf(mVal));
                                //Log.e("AmanRajhans","IF");
                                topBehaviour.setPeekHeight((int) topBarAnimation.getMeasuredHeight());
                            } else {
                                Log.e("Aman HomeBehaviour OUTRTRTR", String.valueOf(mValWithPlus));
                                // Log.e("AmanRajhans","ELse");
                                // Log.e("AmanCC HomeBehaviour bottomSheetOffset", String.valueOf(bottomSheetOffset));
                                topBehaviour.setPeekHeight((int) mValWithPlus);

                                new Handler().postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        if(bottomSheetOffset == 0.0 && topBehaviour.getPeekHeight() > 0){
                                            //  Log.e("AmanRajhans","postDelayed");
                                            //  Log.e("Aman new fnction ", String.valueOf(topBehaviour.getPeekHeight() ));
                                            topBehaviour.setPeekHeight((int) 0);
                                            topBehaviour.setState(TopSheetBehavior.STATE_COLLAPSED);
                                        }
                                    }
                                },500);
                            }

                            topBarAnimation.requestLayout();
                            bottomSheet.requestLayout();
                        }
                    });

                }
            }
        });


        imageViewBackSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isBackPress){

                }else{
                    isBackPress = true;
                    onBackPressed();
                }
            }
        });


        //new Date picker and set 2 hours later time
        Date currentdate = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(currentdate);
        calendar.add(Calendar.HOUR, 2);
        Date currentDate = calendar.getTime();
        final SingleDateAndTimePicker singleDateAndTimePicker = findViewById(R.id.single_day_picker);

        singleDateAndTimePicker.setDefaultDate(currentDate);
        SingleDateAndTimePicker.OnDateChangedListener changeListener = (displayed, date) ->
                display(displayed, String.valueOf(date));

        singleDateAndTimePicker.addOnDateChangedListener(changeListener);

        //Schedule ride by aman
        ll_schedule.setOnClickListener(v -> {
            Intent i = new Intent(mContext, AndroidDatabaseManager.class);
            startActivity(i);
            bottomDatePicker.setVisibility(View.VISIBLE);
            slidingLayoutInital.setVisibility(View.GONE);
        });

        cancelTxtView.setOnClickListener(v -> {
            scheduleDateTime = "";
            bottomDatePicker.setVisibility(View.GONE);
            slidingLayoutInital.setVisibility(View.VISIBLE);
            txt_newScheduleView.setVisibility(View.VISIBLE);
            txt_scheduleTimeView.setVisibility(View.GONE);
        });

        buttonScheduleTime.setOnClickListener(v -> {

            if (!scheduleDateTime.equalsIgnoreCase("")){
                bottomDatePicker.setVisibility(View.GONE);
                //txt_scheduleTimeView.setVisibility(View.VISIBLE);
                slidingLayoutInital.setVisibility(View.VISIBLE);
                Intent i = new Intent(mContext, ScheduleSearchPickupPlaceActivity.class);
                i.putExtra("ScheduleTime",scheduleDateTime);
                startActivity(i);
                overridePendingTransition(R.anim.slide_in_bottom, R.anim.slide_out_bottom);
                scheduleDateTime = "";
            }
        });

    }
    public void initCategoryData(){
        categoryModelList=new ArrayList<>();
        categoryModelList.add(new CategoryModel("Suggestions"));
        categoryModelList.add(new CategoryModel("Mall"));
        categoryModelList.add(new CategoryModel("Attractions"));
        categoryModelList.add(new CategoryModel("Airport"));
        categoryModelList.add(new CategoryModel("newCategory"));
    }
    private void display(String toDisplay,String date) {
        //Toast.makeText(this, toDisplay, Toast.LENGTH_SHORT).show();
        scheduleDateTime = toDisplay;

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


    public void setUpTopAndBottomBehaviourPeekHght(){


        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                int totalHght = slidingLayoutInital.getMeasuredHeight();
                int totalPeekHeight = behaviorInitial.getPeekHeight();
                int finalDefaultHgt = totalHght - totalPeekHeight;

                int mVal =  topBarAnimation.getMeasuredHeight() - finalDefaultHgt;
                double calcualtePerce = (screenHeight / 100.0f) * 22;
                double mValWithPlus = mVal + calcualtePerce;
                Log.d("MMMMMM", mValWithPlus+"");
                topBehaviour.setPeekHeight((int) 0);

                behaviorInitial.setPeekHeight((int) totalPeekHeight);

                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        behaviorInitial.setState(BottomSheetBehavior.STATE_COLLAPSED);
                        topBehaviour.setState(TopSheetBehavior.STATE_COLLAPSED);
                    }
                },100);


                topBarAnimation.requestLayout();
            }
        },100);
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

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        // Add a marker in Sydney and move the camera

        if(!Preferences.get(mContext,Preferences.KEY_LATITUDE).equals("")){
            currentLatitude = Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE));
            currentLongitude= Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE));
        }
        LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);

        mMap.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style_json));

        mMap.moveCamera(CameraUpdateFactory.newLatLng(currentLocation));


        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16.0f));
        mMap.setMyLocationEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(false);
        Preferences.save(mContext,Preferences.KEY_SOURCE_LAT,currentLatitude+"");
        Preferences.save(mContext,Preferences.KEY_SOURCE_LONG,currentLongitude+"");
        callApiFindDriverNearMe();
        callGetSetting();

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                updateTabAddress();
            }
        },500);


        new MapStateListener(mMap, mapTouchFragment, this) {
            @Override
            public void onMapTouched() {
                // Map touched
                if(bottomDatePicker.getVisibility() == View.VISIBLE){
                    scheduleDateTime = "";
                    bottomDatePicker.setVisibility(View.GONE);
                    slidingLayoutInital.setVisibility(View.VISIBLE);
                    txt_newScheduleView.setVisibility(View.VISIBLE);
                    txt_scheduleTimeView.setVisibility(View.GONE);
                }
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
                    imgCurrentLocation.setVisibility(View.VISIBLE);
                }else{
                    imgCurrentLocation.setVisibility(View.INVISIBLE);
                }
            }
        };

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
                        callApiFindDriverNearMe();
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
                            if (response.body().getFlag() ==200) {

                                Bitmap bmp = BitmapFactory.decodeResource(mContext.getResources(),
                                        R.drawable.ic_car_marker);
                                //Bitmap smallMarker =  BitmapFactory.decodeResource(mContext.getResources(),
                                //        R.drawable.ic_car_marker);
                                //   mapFragment.getMapAsync(HomeActivity.this);
                                if (mMarkerList!= null && mMarkerList.size() == 0) {
                                    mMarkerList = response.body().getData();
                                    for (int i = 0; i < response.body().getData().size(); i++) {
                                        try {
                                            URL url = new URL(mMarkerList.get(i).getHistory_icon());
                                            bmp = BitmapFactory.decodeStream(url.openConnection().getInputStream());

                                            //int height = 110;
                                            //int width = 110;
                                            //smallMarker = Bitmap.createScaledBitmap(bmp, width, height, false);

                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }
                                        mMarkerList.get(i).setMarker(addCarMarkerAndGet(new LatLng(response.body().getData().get(i).getLatitude(),
                                                response.body().getData().get(i).getLongitude())));
                                        mMarkerList.get(i).getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(bmp));
                                    }
                                }
                                else{
                                    for (int i = 0; i < mMarkerList.size(); i++) {

                                        LatLng pastLatLng = new LatLng(mMarkerList.get(i).getLatitude(),
                                                mMarkerList.get(i).getLongitude());

                                        for (int j = 0; j < response.body().getData().size(); j++) {
                                            if(mMarkerList.get(i).getDriverId() == mMarkerList.get(j).getDriverId()){
                                                //Log.e("CarMoveee","chall");
                                                LatLng newLatLng = new LatLng( response.body().getData().get(j).getLatitude(),
                                                        response.body().getData().get(j).getLongitude());
                                                updateBusLocation(pastLatLng, newLatLng,mMarkerList.get(i).getMarker());
                                            }
                                        }
                                    }
                                }
                            }else if (response.body().getFlag() ==603) {
                                logoutUser();
                                cancelFindDriverETATime();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onFailure(Call<NearDriverModel> call, Throwable t) {
                        t.printStackTrace();
                        Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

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

    private final void updateBusLocation(final LatLng pastLatLng, final LatLng newLatLng, final Marker marker) {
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
    public final float getRotation(@NotNull LatLng start, @NotNull LatLng end) {
        Intrinsics.checkNotNullParameter(start, "start");
        Intrinsics.checkNotNullParameter(end, "end");
        double latDifference = Math.abs(start.latitude - end.latitude);
        double lngDifference = Math.abs(start.longitude - end.longitude);
        float rotation = -1.0F;
        if (start.latitude < end.latitude && start.longitude < end.longitude) {
            rotation = (float)Math.toDegrees(Math.atan(lngDifference / latDifference));
        } else if (start.latitude >= end.latitude && start.longitude < end.longitude) {
            rotation = (float)((double)90 - Math.toDegrees(Math.atan(lngDifference / latDifference)) + (double)90);
        } else if (start.latitude >= end.latitude && start.longitude >= end.longitude) {
            rotation = (float)(Math.toDegrees(Math.atan(lngDifference / latDifference)) + (double)180);
        } else if (start.latitude < end.latitude && start.longitude >= end.longitude) {
            rotation = (float)((double)90 - Math.toDegrees(Math.atan(lngDifference / latDifference)) + (double)270);
        }

        return rotation;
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

    public boolean onNavigationItemSelected(MenuItem item) {
        // Handle navigation view item clicks here.
        int id = item.getItemId();

        if (id == R.id.offers) {
            drawerLayout.closeDrawers();
            startActivity(new Intent(HomeActivity.this, PromotionActivity.class));
            overridePendingTransition(R.anim.right_in, R.anim.right_out);
        }
        if (id == R.id.my_rides) {
            drawerLayout.closeDrawers();
            Intent in = new Intent(HomeActivity.this, RideTransactionsActivity.class);
            in.putExtra("Type", "1");
            startActivity(in);
            overridePendingTransition(R.anim.right_in, R.anim.right_out);
        } if (id == R.id.wallet) {
            drawerLayout.closeDrawers();
            startActivity(new Intent(HomeActivity.this, WalletBalanceActivity.class));
            overridePendingTransition(R.anim.right_in, R.anim.right_out);
        }
        if (id == R.id.call_support) {
            drawerLayout.closeDrawers();
            String supportNumber =  Preferences.get(mContext, Preferences.CusetomerSupportNumber);
            Utils.openCallIntent(this,supportNumber);
        } if (id == R.id.ticket) {
            drawerLayout.closeDrawers();
            startActivity(new Intent(HomeActivity.this, TicketActivity.class));
            overridePendingTransition(R.anim.right_in, R.anim.right_out);
        }
        return false;
    }



    @Override
    protected void onResume() {
        super.onResume();
        callApiOpenStreetGeoCode();
        setProfileData();
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
              //  updateTabAddress();
            }
        });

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
                Log.i("FindADriver-Prams", "" + new JSONObject(params));

                Call<FetchAddress> resultCall = apiInterface.fetchUserAddressNew(params);
                resultCall.enqueue(new Callback<FetchAddress>() {
                    @Override
                    public void onResponse(Call<FetchAddress> call, Response<FetchAddress> response) {
                        try{
                            if(response.code() == 401 ){
                                logoutUser();
                            }else{
                                if(response.body().getFlag() == 200){
                                    // Clear home tab list
                                    homeTabListModel.clear();
                                    Preferences.save(mContext, Preferences.KEY_HOME_TAB_LIST, "");
                                    setupRecentLocationOnHome(response.body().getData().getSavedAddress(),response.body().getData().getRecent());
                                }else if(response.body().getFlag()==401){
                                    logoutUser();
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
                        Toast.makeText(mContext,   getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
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
            mSavedAddressModel.setTypeName("Saved");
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
            recentSearchModel.setTypeName("Recent");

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
                            if(response.code() == 401 ){
                                logoutUser();
                            }else{
                                if(response.body().getFlag() == 200){
                                    // Add home tab list
                                    homeTabListModel.addAll(response.body().getData());

                                    if(homeTabListModel != null && homeTabListModel.size()>0){
                                        for (int i = 0;i<homeTabListModel.size();i++){
                                            List<com.inride.android.Models.hometab.List> mHomeTabInside =  homeTabListModel.get(i).getList();
                                            com.inride.android.Models.hometab.List mTabList = new com.inride.android.Models.hometab.List();
                                            mTabList.setAddressName("Current Location");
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
                                    viewPagerAdapter = new ViewPagerAdapter(mContext,getSupportFragmentManager(),
                                            FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                                            homeTabListModel.size(),homeTabListModel,"1");

                                    for (int i = 0; i < viewPagerAdapter.getCount(); i++) {
                                        tabLayout.addTab(tabLayout.newTab().setText(homeTabListModel.get(i).getTypeName()));
                                    }
                                    tabLayout.setTabGravity(TabLayout.GRAVITY_FILL);
                                    viewPager.setAdapter(viewPagerAdapter);

                                    viewPagerAdapterInside = new ViewPagerAdapter(mContext,getSupportFragmentManager(),
                                            FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                                            homeTabListModel.size(),homeTabListModel,"2");

                                    for (int i = 0; i < viewPagerAdapterInside.getCount(); i++) {
                                        tabsInside.addTab(tabsInside.newTab().setText(homeTabListModel.get(i).getTypeName()));
                                    }
                                    tabsInside.setTabGravity(TabLayout.GRAVITY_FILL);
                                    viewPagerInside.setAdapter(viewPagerAdapterInside);


                                }else if(response.body().getFlag()==401){
                                    logoutUser();
                                }
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                    @Override
                    public void onFailure(Call<HomeTabListModel> call, Throwable t) {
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

                                mUserMenu = response.body().getData().getSideMenus();
                                if(mUserMenu != null && mUserMenu.size()>0) {
                                    MenuListAdapter menuListAdapter = new MenuListAdapter(mUserMenu,mContext,drawerLayout);
                                    recyclerMenuList.setAdapter(menuListAdapter);
                                }
                                Preferences.save(mContext,Preferences.CURRENCY,response.body().getData().getCityData().getCurrency());

                                Gson gson = new Gson();
                                String bidMessage = gson.toJson(response.body().getData().getBiddingText());
                                Preferences.save(mContext,Preferences.BID_MESAGE, bidMessage);

                                String cancellationReason = gson.toJson(response.body().getData().getCancellation());
                                Preferences.save(mContext,Preferences.CANCELATION_REASON, cancellationReason);

                                if(response.body().getData().getCityData() != null
                                        && response.body().getData().getCityData().getDefaultCities()!= null
                                        && response.body().getData().getCityData().getDefaultCities().size()>0
                                ){
                                    mDefaultCityList =  response.body().getData().getCityData().getDefaultCities();
                                }

                            }else if(response.body().getFlag()==401){
                                logoutUser();
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                    @Override
                    public void onFailure(Call<SettingResponse> call, Throwable t) {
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

    private void callGoogleMapAutoCompleteApi(String searchKey,String sourceType) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                String lat =  Preferences.get(this, Preferences.KEY_LATITUDE);
                String longt =   Preferences.get(this, Preferences.KEY_LONGITUDE);
                String langugage =   Preferences.get(this, Preferences.KEY_LANGUAGE);
                String googleMapKey =   Preferences.get(this, Preferences.KEY_GOOGLE_MAP_KEY);
                ApiInterface apiInterface = ApiClient.getGoogleMapClient().create(ApiInterface.class);

                String location = lat+","+longt;

                Call<JsonObject> resultCall = apiInterface.getAutoCompleteApi(searchKey,location,"100",langugage,googleMapKey);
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
                        Toast.makeText(mContext,   getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void setOnMapSourceClick(){
        Utils.hideKeyboard(HomeActivity.this);
        isPickUp = true;
        Intent intent = new PlacePicker.IntentBuilder()
                .setLatLong(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE)), Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE)))
                .showLatLong(true)
                .setIsSoruce(1)
                .setMapType(MapType.NORMAL)
                .build(HomeActivity.this);
        startActivityForResult(intent,2022);

    }

    public void setOnMapDestinationClick(){
        Utils.hideKeyboard(HomeActivity.this);
        isPickUp = false;
        Preferences.save(mContext,Preferences.KEY_SOURCE_NAME,editTextSearchInitial.getText().toString());
        Intent intent = new PlacePicker.IntentBuilder()
                .setLatLong(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE)), Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE)))
                .showLatLong(true)
                .setIsSoruce(2)
                .setMapType(MapType.NORMAL)
                .build(HomeActivity.this);
        startActivityForResult(intent,2022);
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

                    AlertDialog.Builder builder = new AlertDialog.Builder(mContext,AlertDialog.THEME_DEVICE_DEFAULT_LIGHT);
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
                    alertDialog.show();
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
            editTextSearchDestInitial.requestFocus();
        }else{
            editTextSearchDestInitial.setText(source);
            Utils.hideKeyboard(HomeActivity.this);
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
        if(behaviorInitial.getState() == BottomSheetBehavior.STATE_EXPANDED||topBehaviour.getState() == TopSheetBehavior.STATE_EXPANDED){
            backFromSearchToInitial();
        }
        else{
            super.onBackPressed();
        }
    }

    private void callApiOpenStreetGeoCode( ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                String lat =  Preferences.get(this, Preferences.KEY_LATITUDE);
                String longt =   Preferences.get(this, Preferences.KEY_LONGITUDE);
                ApiInterface apiInterface = ApiClient.getOpenStreetClient().create(ApiInterface.class);

                Call<JsonObject> resultCall = apiInterface.geoCodeNew("json",lat,longt);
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

                Call<JsonObject> resultCall = apiInterface.geoCodeNew("json",lat,longt);
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try{
                            JSONObject mObj = new JSONObject(response.body().toString());
                            String splitName[] = mObj.getString("display_name").split(",");
                            Preferences.save(mContext,Preferences.KEY_CURRENT_LOCATION,splitName[0]);
                            editTextSearchInitial.setText("Current Location");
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


    public void showLocation() {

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

                    callCurrentLocation();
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


    public int getFinalHeight(){
        LinearLayout ggg = findViewById(R.id.ggg);
        if(behaviorInitial.getState() == BottomSheetBehavior.STATE_EXPANDED){
            Log.e("ggg Heightttt",slidingLayoutInital.getHeight()+"");
            Log.e("ggg screenHeight",behaviorInitial.getPeekHeight()+"");
            Log.e("ggg ggg",ggg.getMeasuredHeight()+"");

            int jjj = convertPxToDp(topBarAnimation.getHeight());
            Log.e("ggg jjj",jjj+"");
            return jjj;

//            TextView valueTV = new TextView(this);
//            valueTV.setText("hallo hallo");
//            valueTV.setBackgroundColor(mContext.getColor(R.color.red_status));
//            valueTV.setLayoutParams(new ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, jjj));
//            slidingLayoutInital.addView(valueTV);
        }

        return 0;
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

            if(viewPagerAdapter == null){
                viewPagerAdapter = new ViewPagerAdapter(mContext,getSupportFragmentManager(),
                        FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                        homeTabListModel.size(),homeTabListModel,"1");

                for (int i = 0; i < viewPagerAdapter.getCount(); i++) {
                    tabLayout.addTab(tabLayout.newTab().setText(homeTabListModel.get(i).getTypeName()));
                }
                tabLayout.setTabGravity(TabLayout.GRAVITY_FILL);
                viewPager.setAdapter(viewPagerAdapter);
                viewPager.setOffscreenPageLimit(homeTabListModel.size());

            }else{

                viewPager.setSaveFromParentEnabled(false);
                viewPagerAdapter = null;
                tabLayout.removeAllTabs();

                viewPagerAdapter = new ViewPagerAdapter(mContext,getSupportFragmentManager(),
                        FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                        homeTabListModel.size(),homeTabListModel,"1");


                for (int i = 0; i < viewPagerAdapter.getCount(); i++) {
                    tabLayout.addTab(tabLayout.newTab().setText(homeTabListModel.get(i).getTypeName()));
                }
                viewPager.setAdapter(viewPagerAdapter);
                viewPager.setOffscreenPageLimit(homeTabListModel.size());

            }


            if(viewPagerAdapterInside == null){

                viewPagerAdapterInside = new ViewPagerAdapter(mContext,getSupportFragmentManager(),
                        FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                        homeTabListModel.size(),homeTabListModel,"2");

                for (int i = 0; i < viewPagerAdapterInside.getCount(); i++) {
                    tabsInside.addTab(tabsInside.newTab().setText(homeTabListModel.get(i).getTypeName()));
                }
                tabsInside.setTabGravity(TabLayout.GRAVITY_FILL);
                viewPagerInside.setAdapter(viewPagerAdapterInside);
                viewPagerInside.setOffscreenPageLimit(homeTabListModel.size());


            }else{

                viewPagerInside.setSaveFromParentEnabled(false);
                viewPagerAdapterInside = null;
                tabsInside.removeAllTabs();

                viewPagerAdapterInside = new ViewPagerAdapter(mContext,getSupportFragmentManager(),
                        FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT,
                        homeTabListModel.size(),homeTabListModel,"2");


                for (int i = 0; i < viewPagerAdapterInside.getCount(); i++) {
                    tabsInside.addTab(tabsInside.newTab().setText(homeTabListModel.get(i).getTypeName()));
                }
                viewPagerInside.setAdapter(viewPagerAdapterInside);
                viewPagerInside.setOffscreenPageLimit(homeTabListModel.size());
            }
        }
    }

    public void openWhereTo(){
        /*new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                isPickUp = false;
                isBottomSheetSlide = true;
                behaviorInitial.setState(BottomSheetBehavior.STATE_EXPANDED);
                topBehaviour.setPeekHeight((int) topBarAnimation.getMeasuredHeight());
                topBarAnimation.requestLayout();
                Utils.showKeyboard(HomeActivity.this,editTextSearchDestInitial);
            }
        },500);*/

    }

}