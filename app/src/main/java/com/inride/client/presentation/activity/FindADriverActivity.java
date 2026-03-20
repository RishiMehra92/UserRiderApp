//package com.inride.client.presentation.activity;
//
//import android.animation.ValueAnimator;
//import android.app.Dialog;
//import android.content.Context;
//import android.content.Intent;
//import android.graphics.Bitmap;
//import android.graphics.BitmapFactory;
//import android.graphics.Canvas;
//import android.graphics.Color;
//import android.graphics.Paint;
//import android.graphics.Rect;
//import android.graphics.Typeface;
//import android.graphics.drawable.Drawable;
//import android.location.Location;
//import android.os.Bundle;
//import android.os.Handler;
//import android.text.SpannableString;
//import android.text.SpannableStringBuilder;
//import android.text.style.ForegroundColorSpan;
//import android.util.DisplayMetrics;
//import android.util.Log;
//import android.util.TypedValue;
//import android.view.Gravity;
//import android.view.MotionEvent;
//import android.view.View;
//import android.view.WindowManager;
//import android.view.animation.TranslateAnimation;
//import android.view.inputmethod.InputMethodManager;
//import android.widget.EditText;
//import android.widget.ImageView;
//import android.widget.LinearLayout;
//import android.widget.RelativeLayout;
//import android.widget.TextView;
//import android.widget.Toast;
//
//import androidx.annotation.NonNull;
//import androidx.annotation.Nullable;
//import androidx.constraintlayout.widget.ConstraintLayout;
//import androidx.core.content.ContextCompat;
//import androidx.core.content.res.ResourcesCompat;
//import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.facebook.shimmer.Shimmer;
//import com.facebook.shimmer.ShimmerFrameLayout;
//import com.google.android.gms.maps.CameraUpdateFactory;
//import com.google.android.gms.maps.GoogleMap;
//import com.google.android.gms.maps.OnMapReadyCallback;
//import com.google.android.gms.maps.SupportMapFragment;
//import com.google.android.gms.maps.model.BitmapDescriptor;
//import com.google.android.gms.maps.model.BitmapDescriptorFactory;
//import com.google.android.gms.maps.model.LatLng;
//import com.google.android.gms.maps.model.LatLngBounds;
//import com.google.android.gms.maps.model.MapStyleOptions;
//import com.google.android.gms.maps.model.Marker;
//import com.google.android.gms.maps.model.MarkerOptions;
//import com.google.android.gms.maps.model.Polyline;
//import com.google.android.gms.maps.model.PolylineOptions;
//import com.google.android.material.bottomsheet.BottomSheetBehavior;
//import com.google.gson.Gson;
//import com.google.gson.GsonBuilder;
//import com.google.gson.JsonObject;
//
//import org.jetbrains.annotations.NotNull;
//import org.json.JSONArray;
//import org.json.JSONObject;
//
//import java.net.URL;
//import java.text.SimpleDateFormat;
//import java.util.ArrayList;
//import java.util.Calendar;
//import java.util.Date;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Locale;
//import java.util.Timer;
//import java.util.TimerTask;
//
//import com.google.gson.reflect.TypeToken;
//import com.inride.client.core.util.HomeUtil;
//import com.inride.client.core.util.LocaleHelper;
//import com.inride.client.domain.models.PromocodeResponse;
//import com.inride.client.domain.models.driveNearby.AnimationCarUtils;
//import com.inride.client.domain.models.driveNearby.MapUtils;
//import com.inride.client.domain.models.regionfare.Driver;
//import com.inride.client.domain.models.regionfare.Region;
//import com.inride.client.domain.models.regionfare.RegionFareModel;
//import com.inride.client.domain.models.settingModel.BiddingText;
//import com.inride.client.R;
//import com.inride.client.core.util.ASSL;
//import com.inride.client.core.util.MyApplication;
//import com.inride.client.core.util.Utils;
//import com.inride.client.presentation.wallet.WalletBalanceActivity;
//import com.inride.client.presentation.placepicker.legacy.PlacePicker;
//import com.inride.client.presentation.adapters.VehiclesRegionAdapter;
//import com.inride.client.core.common.Preferences;
//import com.inride.client.home.placepicker.MapType;
//import com.inride.client.presentation.dialog.BottomSheetNoRegionDialog;
//import com.inride.client.core.network.retrofit.ApiClient;
//import com.inride.client.core.network.retrofit.ApiInterface;
//import com.inride.client.core.network.retrofit.Constants;
//
//import kotlin.jvm.internal.Intrinsics;
//import retrofit2.Call;
//import retrofit2.Callback;
//import retrofit2.Response;
//
//public class FindADriverActivity extends BaseActivity implements OnMapReadyCallback {
//    Marker  dropLocationMarker;
//    Context mContext = this;
//    private GoogleMap mMap;
//    double sourceLatitude = 0.0;
//    double destinationLatitude = 0.0;
//    double sourceLongitude = 0.0;
//    double destinationLongitude = 0.0;
//    int screenHeight = 0;
//    String destinationName = "";
//    String sourceName = "";
//    ApiInterface apiInterface;
//    int sessionId = 0;
//
//
//    PolylineOptions pathToDropLocationPolylineOptions;
//    Polyline pathToDropLocationPolyline;
//    String selected_date,mCurrency;
//    TextView selectedDateTxtv;
//    RecyclerView recyclerViewVehicle;
//    TextView buttonConfirmRequest, tvBeePayment, textViewOffersConfirm,btnConfirmRequestDisabled;
//    RelativeLayout llNoRegionFound, relBottomConfirm, relativeLayoutSearchContainerNew;
//    TextView tvNoRegionTitle, tvNoRegionSubTitle;
//    VehiclesRegionAdapter vehiclesRegionAdapter;
//    private ArrayList<com.inride.client.domain.models.regionfare.Region> Oldregions = new ArrayList<>();
//    ConstraintLayout slidingLayoutConfirm;
//    BottomSheetBehavior behaviorConfirm;
//    TextView textViewDestSearchNew;
//    RelativeLayout imgDestinationBack,imgDestinationRight;
//    LinearLayout llPaymentDialog;
//    LinearLayout llamount;
//    View vvCouponCodeConfirm;
//    RelativeLayout relativeCouponCode;
//    TextView tvCouponCode;
//    SupportMapFragment mapFragment;
//    ArrayList<Driver> mDriverList = new ArrayList<>();
//    Dialog dialogOffer;
//    ImageView imgDimmer;
//    ShimmerFrameLayout shimmerLayout;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        //rounded_dialog_pink_filled
//        DisplayMetrics displayMetrics = new DisplayMetrics();
//        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
//        screenHeight = displayMetrics.heightPixels;
//        setContentView(R.layout.activity_find_driver);
//
//
//
//        fetcurrentLocation();
//        imgDimmer = findViewById(R.id.imgDimmer);
//        tvCouponCode = findViewById(R.id.tvCouponCode);
//        vvCouponCodeConfirm = findViewById(R.id.vvCouponCodeConfirm);
//        relativeCouponCode = findViewById(R.id.relativeLayoutPoolInfoBarConfirm);
//        imgDestinationBack = findViewById(R.id.imgDestinationBack);
//        imgDestinationRight = findViewById(R.id.imgDestinationRight);
//        slidingLayoutConfirm = findViewById(R.id.slidingLayoutConfirm);
//        llNoRegionFound = findViewById(R.id.llNoRegionFound);
//        tvNoRegionTitle = findViewById(R.id.tvNoRegionTitle);
//        relBottomConfirm = findViewById(R.id.relBottomConfirm);
//        buttonConfirmRequest = findViewById(R.id.buttonConfirmRequest);
//        btnConfirmRequestDisabled = findViewById(R.id.btnConfirmRequestDisabled);
//        relativeLayoutSearchContainerNew = findViewById(R.id.relativeLayoutSearchContainerNew);
//        tvNoRegionSubTitle = findViewById(R.id.tvNoRegionSubTitle);
//        textViewDestSearchNew = findViewById(R.id.textViewDestSearchNew);
//        recyclerViewVehicle = findViewById(R.id.recyclerViewVehicle);
//        LinearLayoutManager mLayoutManager = new LinearLayoutManager(getApplicationContext());
//        recyclerViewVehicle.setLayoutManager(mLayoutManager);
//        behaviorConfirm = BottomSheetBehavior.from(slidingLayoutConfirm);
//        tvBeePayment = findViewById(R.id.tvBeePayment);
//        textViewOffersConfirm = findViewById(R.id.textViewOffersConfirm);
//        llPaymentDialog = findViewById(R.id.llPaymentDialog);
//        llamount = findViewById(R.id.llamount);
//        selectedDateTxtv=findViewById(R.id.selected_date);
//        mapFragment = (SupportMapFragment) getSupportFragmentManager()
//                .findFragmentById(R.id.googleMap);
//        mapFragment.getMapAsync(this);
//        shimmerLayout =  findViewById(R.id.shimmer_view_container);
//        shimmerLayout.setShimmer(new Shimmer.AlphaHighlightBuilder().setDuration(2000L).build());
//        behaviorConfirm.setPeekHeight(400*3);
//
//        behaviorConfirm.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
//            @Override
//            public void onStateChanged(@NonNull View bottomSheet, int newState) {
//
//            }
//
//            @Override
//            public void onSlide(@NonNull View bottomSheet, float slideOffset) {
//                 imgDimmer.setAlpha(slideOffset);
//            }
//        });
//
//
//        sourceLatitude = Double.parseDouble(Preferences.get(this, Preferences.KEY_SOURCE_LAT));
//        sourceLongitude = Double.parseDouble(Preferences.get(this, Preferences.KEY_SOURCE_LONG));
//        destinationLatitude = Double.parseDouble(Preferences.get(this, Preferences.KEY_DESTINATION_LAT));
//        destinationLongitude = Double.parseDouble(Preferences.get(this, Preferences.KEY_DESTINATION_LONG));
//        destinationName = Preferences.get(this, Preferences.KEY_DESTINATION_NAME);
//        sourceName = Preferences.get(this, Preferences.KEY_SOURCE_NAME);
//
//        textViewDestSearchNew.setText(destinationName);
//
//        imgDestinationBack.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                finish();
//            }
//        });
//
//        buttonConfirmRequest.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                // Note that this is not the Android LatLng
//                //setConfirmPickupScreenOpen();
//                openOfferFareDialog(vehiclesRegionAdapter.getSelectedRegion(),mCurrency);
//            }
//        });
//
//        imgDestinationRight.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                finish();
//            }
//        });
//
//
//        llPaymentDialog.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//               Intent i = new Intent(mContext, WalletBalanceActivity.class);
//               i.putExtra("isFromWhereTo",true);
//               startActivity(i);
//            }
//        });
//        textViewOffersConfirm.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view)
//            {
//                EditText promoCodeEdtText;
//                TextView activatecodeTv;
//                Dialog dialog = new Dialog(mContext);
//                dialog.setContentView(R.layout.discount_layout);
//                dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
//                promoCodeEdtText=dialog.findViewById(R.id.promoCodeEdtTxt);
//                activatecodeTv=dialog.findViewById(R.id.activateCodeTv);
//                promoCodeEdtText.requestFocus();
//                dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
//                Utils.showSoftKeyboard(FindADriverActivity.this,promoCodeEdtText);
//                dialog.show();
//                activatecodeTv.setOnClickListener(new View.OnClickListener() {
//                    @Override
//                    public void onClick(View view) {
//                        HashMap hashMap=new HashMap();
//                        hashMap.put(Constants.KEY_ACCESS_TOKEN, Preferences.get(FindADriverActivity.this,Preferences.ACCESS_TOKEN));
//                        hashMap.put("code", promoCodeEdtText.getText());
//                        new HomeUtil().putDefaultParams(hashMap);
//                        apiInterface= ApiClient.getClient().create(ApiInterface.class);
//                        Call <PromocodeResponse> call=apiInterface.enterCode(hashMap);
//                        call.enqueue(new Callback<PromocodeResponse>() {
//                            @Override
//                            public void onResponse(Call<PromocodeResponse> call, Response<PromocodeResponse> response) {
//                                Log.d("promoresponse",response.message());
//                                dialog.dismiss();
//                            }
//
//                            @Override
//                            public void onFailure(Call<PromocodeResponse> call, Throwable t) {
//                                Log.d("promoresponse",t.getMessage());
//                                dialog.dismiss();
//                            }
//                        });
//                    }
//                });
//
//            }
//        });
//        selected_date=Preferences.get(mContext,Preferences.SELECTED_DATE);
//        selectedDateTxtv.setText(selected_date);
//    }
//
//    public void slidingUpAnimation(RelativeLayout rel) {
//        rel.setVisibility(View.VISIBLE);
//        TranslateAnimation animate = new TranslateAnimation(
//                0,                 // fromXDelta
//                0,                 // toXDelta
//                rel.getHeight(),  // fromYDelta
//                0);                // toYDelta
//        animate.setDuration(500);
//        animate.setFillAfter(true);
//        rel.startAnimation(animate);
//    }
//
//    public void slidingAnimation() {
//        TranslateAnimation animate = new TranslateAnimation(
//                0,                 // fromXDelta
//                0,                 // toXDelta
//                0,                 // fromYDelta
//                relBottomConfirm.getHeight()); // toYDelta
//        animate.setDuration(500);
//        animate.setFillAfter(true);
//        relBottomConfirm.startAnimation(animate);
//
//    }
//
//    public void setConfirmPickupScreenOpen() {
//
//        Utils.hideKeyboard(this);
//        com.inride.client.domain.models.regionfare.Region selectedRegion = vehiclesRegionAdapter.getSelectedRegion();
//        if (selectedRegion.getNearestDriverEta() != null &&  selectedRegion.getNearestDriverEta() != 0) {
//            checkRegionAndShowMessage(selectedRegion.getRegionName(), false);
//            Intent intent = new PlacePicker.IntentBuilder()
//                    .setLatLong(sourceLatitude, sourceLongitude)
//                    .showLatLong(true)
//                    .setIsSoruce(1)
//                    .setMapType(MapType.NORMAL)
//                    .setETA(vehiclesRegionAdapter.getSelectedRegion().getRideTime()+" min")
//                    .setRegionId(vehiclesRegionAdapter.getSelectedRegion().getRegionId() + "")
//                    .setVehicleType(vehiclesRegionAdapter.getSelectedRegion().getVehicleType() + "")
//                    .setNewFareText(vehiclesRegionAdapter.getSelectedRegion().getFare() + "")
//                    .setVehicleTax(vehiclesRegionAdapter.getSelectedRegion().getVehicleTax() + "")
//                    .setVehicleTax(vehiclesRegionAdapter.getSelectedRegion().getVehicleTax() + "")
//                    .buildConfirm(FindADriverActivity.this);
//            startActivity(intent);
//
//        } else {
//            checkRegionAndShowMessage(selectedRegion.getRegionName(), true);
//        }
//    }
//
//
//    @Override
//    public void onMapReady(GoogleMap googleMap) {
//        mMap = googleMap;
//        mMap.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, R.raw.map_style));
//        mMap.setMyLocationEnabled(true);
//        mMap.getUiSettings().setMyLocationButtonEnabled(false);
//        mMap.getUiSettings().setCompassEnabled(false);
//        mMap.getUiSettings().setRotateGesturesEnabled(false);
//
//        double currentLatitude = 0.0;
//        double currentLongitude = 0.0;
//        currentLatitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LATITUDE));
//        currentLongitude = Double.parseDouble(Preferences.get(mContext, Preferences.KEY_LONGITUDE));
//        LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
//        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 12));
//
//        runOnUiThread(new Runnable() {
//            @Override
//            public void run() {
//                callApiOpenStreetPolyline();
//                callApiGetRegionFare();
//            }
//        });
//
//
//        mMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
//            @Override
//            public boolean onMarkerClick(Marker marker) {
//                String name= marker.getTitle();
//                if (name.equals("Check pickup location")){
//                    setOnMapSourceClick();
//                }else if (name.equals("End")){
//                    setOnMapDestinationClick();
//                }
//
//                return false;
//            }
//        });
//
//    }
//
//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//        if (resultCode == RESULT_OK && requestCode == 2022){
//            Double latitude = data.getDoubleExtra("sourceLatitude",Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE)));
//            Double longitude = data.getDoubleExtra("sourceLongitude",Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE)));
//            String fullAddress = data.getStringExtra("fullAddress");
//
//            Preferences.save(mContext,Preferences.KEY_SOURCE_LAT,latitude+"");
//            Preferences.save(mContext,Preferences.KEY_SOURCE_LONG,longitude+"");
//            Preferences.save(mContext,Preferences.KEY_SOURCE_NAME,fullAddress+"");
//
//            sourceLatitude = Double.parseDouble(Preferences.get(this, Preferences.KEY_SOURCE_LAT));
//            sourceLongitude = Double.parseDouble(Preferences.get(this, Preferences.KEY_SOURCE_LONG));
//            destinationLatitude = Double.parseDouble(Preferences.get(this, Preferences.KEY_DESTINATION_LAT));
//            destinationLongitude = Double.parseDouble(Preferences.get(this, Preferences.KEY_DESTINATION_LONG));
//            destinationName = Preferences.get(this, Preferences.KEY_DESTINATION_NAME);
//            sourceName = Preferences.get(this, Preferences.KEY_SOURCE_NAME);
//
//            textViewDestSearchNew.setText(destinationName);
//            finish();
//            overridePendingTransition(0, 0);
//            startActivity(getIntent());
//            overridePendingTransition(0, 0);
//
//           /* callApiOpenStreetPolyline();
//            mapFragment.getMapAsync(this);
//            callApiFindDriver();*/
//
//
//
//        }
//    }
//
//    public void setOnMapSourceClick(){
//
//        Intent intent = new PlacePicker.IntentBuilder()
//                .setLatLong(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE)), Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE)))
//                .showLatLong(true)
//                .setIsSoruce(1)
//                .setMapType(MapType.NORMAL)
//                .build(FindADriverActivity.this);
//        startActivityForResult(intent,2022);
//
//    }
//
//    public void setOnMapDestinationClick(){
//
//        Preferences.save(mContext,Preferences.KEY_SOURCE_NAME,sourceName);
//        Intent intent = new PlacePicker.IntentBuilder()
//                .setLatLong(Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LATITUDE)), Double.parseDouble(Preferences.get(mContext,Preferences.KEY_LONGITUDE)))
//                .showLatLong(true)
//                .setIsSoruce(2)
//                .setMapType(MapType.NORMAL)
//                .build(FindADriverActivity.this);
//        startActivityForResult(intent,2022);
//    }
//
//
//    public Bitmap resizeBitmap(String drawableName,int width, int height){
//        Bitmap imageBitmap = BitmapFactory.decodeResource(getResources(),getResources().getIdentifier(drawableName, "drawable", getPackageName()));
//        return Bitmap.createScaledBitmap(imageBitmap, width, height, false);
//    }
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
//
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
//    public void changeConfirmButtonName(String name) {
//        buttonConfirmRequest.setText(getResources().getString(R.string.select) + " " + name);
//        llPaymentDialog.setVisibility(View.VISIBLE);
//        llamount.setVisibility(View.VISIBLE);
//        updateDriverMarker();
//
//        //AnimationUtils.loadAnimation()
//    }
//
//
//    public void checkRegionAndShowMessage(String name, Boolean isVisible) {
////        if (isVisible) {
////            llNoRegionFound.setVisibility(View.VISIBLE);
////            String title = name + " cars are busy now";
////            String subtitle = "Lets try to select another options.";
////            tvNoRegionTitle.setText(title);
////            tvNoRegionSubTitle.setText(subtitle);
////            llNoRegionFound.postDelayed(new Runnable() {
////                public void run() {
////                    llNoRegionFound.setVisibility(View.GONE);
////                }
////            }, 5000);
////        } else {
////            llNoRegionFound.setVisibility(View.GONE);
////        }
//
//        if (isVisible) {
//            llNoRegionFound.setVisibility(View.VISIBLE);
//            String title = name + " "+getString(R.string.cars_busy);
//            String subtitle = "Try to select options to find nearby driver.";
//            tvNoRegionTitle.setText(title);
//            tvNoRegionSubTitle.setText(subtitle);
//            llNoRegionFound.postDelayed(new Runnable() {
//                public void run() {
//                    llNoRegionFound.setVisibility(View.GONE);
//                }
//            }, 5000);
//        } else {
//            llNoRegionFound.setVisibility(View.GONE);
//        }
//    }
//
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
//                    Intent intent = new Intent(mContext, SessionExpiredActivityNew.class);
//                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
//                    mContext.startActivity(intent);
//                    finish();
//                    overridePendingTransition(
//                            R.anim.left_in,
//                            R.anim.left_out);
//
//                  /*  AlertDialog.Builder builder = new AlertDialog.Builder(mContext, AlertDialog.THEME_DEVICE_DEFAULT_LIGHT);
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
//    @Override
//    public void onStart() {
//        super.onStart();
//        findDriverETATimerStart();
//    }
//
//    @Override
//    public void onStop() {
//        super.onStop();
//        cancelFindDriverETATime();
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
//                        callApiFindDriver();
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
//    }
//
//    private final Marker addCarMarkerAndGet(LatLng latLng) {
//        BitmapDescriptor var10000 = BitmapDescriptorFactory.fromBitmap(MapUtils.INSTANCE.getCarBitmap((Context)this));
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
//    private final void updateBusLocation(final LatLng pastLatLng, final LatLng newLatLng, final Marker marker,String type) {
//        float[] dist = new float[1];
//        Location.distanceBetween(pastLatLng.latitude, pastLatLng.longitude, newLatLng.latitude, newLatLng.longitude, dist);
//        if ((dist[0] < 50) ) {
//            return;
//        }
//        Log.d("MAPS", "Distance" + dist[0]);
//        ValueAnimator valueAnimator = AnimationCarUtils.INSTANCE.carAnimator();
//        valueAnimator.addUpdateListener((ValueAnimator.AnimatorUpdateListener)(new ValueAnimator.AnimatorUpdateListener() {
//            public final void onAnimationUpdate(ValueAnimator va) {
//                if (newLatLng != null && pastLatLng != null) {
//                    float multiplier = va.getAnimatedFraction();
//                    LatLng nextLocation = new LatLng((double)multiplier * newLatLng.latitude + (1 - multiplier) * pastLatLng.latitude, multiplier * newLatLng.longitude + (1 - multiplier) * pastLatLng.longitude);
//                    marker.setPosition(nextLocation);
//                    float rotation = getRotation(pastLatLng, nextLocation);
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
//    public final float getRotation(@NotNull LatLng start, @NotNull LatLng end) {
//        Intrinsics.checkNotNullParameter(start, "start");
//        Intrinsics.checkNotNullParameter(end, "end");
//        double latDifference = Math.abs(start.latitude - end.latitude);
//        double lngDifference = Math.abs(start.longitude - end.longitude);
//        float rotation = -1.0F;
//        if (start.latitude < end.latitude && start.longitude < end.longitude) {
//            rotation = (float)Math.toDegrees(Math.atan(lngDifference / latDifference));
//        } else if (start.latitude >= end.latitude && start.longitude < end.longitude) {
//            rotation = (float)((double)90 - Math.toDegrees(Math.atan(lngDifference / latDifference)) + (double)90);
//        } else if (start.latitude >= end.latitude && start.longitude >= end.longitude) {
//            rotation = (float)(Math.toDegrees(Math.atan(lngDifference / latDifference)) + (double)180);
//        } else if (start.latitude < end.latitude && start.longitude >= end.longitude) {
//            rotation = (float)((double)90 - Math.toDegrees(Math.atan(lngDifference / latDifference)) + (double)270);
//        }
//
//        return rotation;
//    }
//
//    private void callApiGetRegionFare() {
//
//        if (MyApplication.getInstance().isOnline()) {
//            shimmerLayout.setVisibility(View.VISIBLE);
//
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("drop_location_address", destinationName + "");
//                params.put("ride_distance", "0");
//                params.put("latitude", sourceLatitude + "");
//                params.put("op_drop_latitude", destinationLatitude + "");
//                params.put("pickup_location_address", sourceName);
//                params.put("promo_to_apply", "-1");
//                params.put("ride_time", "0");
//                params.put("op_drop_longitude", destinationLongitude + "");
//                params.put("longitude", sourceLongitude + "");
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-Prams", "" + new JSONObject(params));
//
//                Call<RegionFareModel> resultCall = apiInterface.getRegionFare(params);
//                resultCall.enqueue(new Callback<RegionFareModel>() {
//                    @Override
//                    public void onResponse(Call<RegionFareModel> call, Response<RegionFareModel> response) {
//                        try {
//                            if (response.body().getFlag() == 200) {
//                                Gson gson = new Gson();
//                                String successResponse = gson.toJson(response.body());
//                                mCurrency = response.body().getCurrency();
//                                recyclerViewVehicle.setVisibility(View.VISIBLE);
//
//                                for (int i = 0; i < response.body().getRegions().size(); i++) {
//                                    Oldregions.add(i,response.body().getRegions().get(i));
//                                }
//
//                            /*    vehiclesRegionAdapter = new VehiclesRegionAdapter(mContext,
//                                        (ArrayList<com.inride.android.Models.regionfare.Region>) response.body().getRegions(),
//                                        response.body().getCurrency(),behaviorConfirm,Oldregions);*/
//
//
//                                recyclerViewVehicle.setAdapter(vehiclesRegionAdapter);
//                                shimmerLayout.stopShimmer();
//                                shimmerLayout.setVisibility(View.GONE);
//                                btnConfirmRequestDisabled.setVisibility(View.GONE);
//                                buttonConfirmRequest.setVisibility(View.VISIBLE);
//
//                                changeTimeInMarkerRegion(response.body().getRegions(),0);
//
//                               /* Bitmap bmp = BitmapFactory.decodeResource(mContext.getResources(),
//                                        R.drawable.ic_car_marker);*/
//                                Bitmap bmp = null;
//
//                                if (mDriverList!= null && mDriverList.size() == 0) {
//                                    mDriverList = (ArrayList<Driver>) response.body().getDrivers();
//                                    for (int i = 0; i < mDriverList.size(); i++) {
//                                        try {
//                                            URL url = new URL(mDriverList.get(i).getHistoryIcon());
//                                            bmp = BitmapFactory.decodeStream(url.openConnection().getInputStream());
//                                        } catch (Exception e) {
//                                            e.printStackTrace();
//                                        }
//                                        mDriverList.get(i).setMarker(addCarMarkerAndGet(new LatLng(response.body().getDrivers().get(i).getLatitude(),
//                                                response.body().getDrivers().get(i).getLongitude())));
//                                        mDriverList.get(i).getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(bmp));
//                                    }
//                                }
//                            } else if (response.body().getFlag() == 401) {
//                                logoutUser();
//                            }
//
//
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<RegionFareModel> call, Throwable t) {
//                        t.printStackTrace();
//                        Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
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
//    public Marker addCustomerPointB(GoogleMap map, LatLng latLng,String time) {
//        MarkerOptions poolMarkerOptionEnd = new MarkerOptions();
//        poolMarkerOptionEnd.title("End");
//        poolMarkerOptionEnd.position(latLng);
//        poolMarkerOptionEnd.zIndex(2.0f);
//        // poolMarkerOptionEnd.icon(BitmapDescriptorFactory.fromBitmap(resizeBitmap("arrived_marker_ic",100,150)));
//        poolMarkerOptionEnd.icon(BitmapDescriptorFactory.fromBitmap(
//                getArriveTextBitmap(
//                        FindADriverActivity.this, "Arrived by "+time, 15)));
//
//        return map.addMarker(poolMarkerOptionEnd);
//    }
//
//    public Marker addCustomerPointA(GoogleMap map, LatLng latLng,String time) {
//        MarkerOptions poolMarkerOptionStart = new MarkerOptions();
//        poolMarkerOptionStart.title("Pickup location");
//        poolMarkerOptionStart.position(latLng);
//        poolMarkerOptionStart.zIndex(2.0f);
//        poolMarkerOptionStart.icon(BitmapDescriptorFactory.fromBitmap(getTextBitmap(FindADriverActivity.this, time, 12)));
//
//        return map.addMarker(poolMarkerOptionStart);
//    }
//
//    private void callApiOpenStreetPolyline() {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getOpenStreetPolylineClient().create(ApiInterface.class);
//               String local = LocaleHelper.getLanguage(MyApplication.getInstance());
//                Call<JsonObject> resultCall = apiInterface.createPolyLine(sourceLongitude + "", sourceLatitude + "",
//                        destinationLongitude + "", destinationLatitude + "",
//                        "false", "polyline", "true");
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//                            if(response.code() == 400){
//                                JSONObject mObj = new JSONObject(response.errorBody().string());
//                                if(mObj.getString("code").equals("NoRoute")){
//                                    BottomSheetNoRegionDialog bottomSheetNoRegionDialog = new BottomSheetNoRegionDialog(mContext,FindADriverActivity.this);
//                                    bottomSheetNoRegionDialog.setCancelable(false);
//                                    bottomSheetNoRegionDialog.show(getSupportFragmentManager(), "ModalBottomSheet");
//                                }else{
//                                    Toast.makeText(mContext, response.errorBody().string(), Toast.LENGTH_SHORT).show();
//                                }
//                            }else{
//                                JSONObject mObj = new JSONObject(response.body().toString());
//                                if(mObj.getString("code").equals("NoRoute")){
//                                    Toast.makeText(mContext, mObj.getString("message"), Toast.LENGTH_SHORT).show();
//                                }else{
//                                    JSONArray mArray = mObj.getJSONArray("routes");
//                                    JSONObject routes = mArray.getJSONObject(0);
//
//                                    List<LatLng> mLatLongListForPolyline = Utils.getLatLngListFromOSM(response.body().toString());
//                                    if (mLatLongListForPolyline.size() > 0) {
//                                        runOnUiThread(new Runnable() {
//
//                                            @Override
//                                            public void run() {
//
//                                                try {
//                                                    if(pathToDropLocationPolyline != null){
//                                                        pathToDropLocationPolyline.remove();
//                                                    }
//                                                    pathToDropLocationPolylineOptions = new PolylineOptions();
//
//                                                    pathToDropLocationPolylineOptions.color(ContextCompat.getColor(mContext, R.color.dark_blue))
//                                                            .geodesic(true).zIndex(0);
//
//                                                    pathToDropLocationPolylineOptions.width(10);
//
//                                                    for (int z = 0; z < mLatLongListForPolyline.size(); z++) {
//                                                        pathToDropLocationPolylineOptions.add(mLatLongListForPolyline.get(z));
//                                                    }
//
//                                                    if (pathToDropLocationPolyline != null) {
//                                                        pathToDropLocationPolyline.remove();
//                                                    }
//                                                    pathToDropLocationPolyline = mMap.addPolyline(pathToDropLocationPolylineOptions);
//
//                                                        LatLngBounds.Builder builder = new LatLngBounds.Builder();
//                                                        builder.include(mLatLongListForPolyline.get(0)).include(mLatLongListForPolyline.get(mLatLongListForPolyline.size() - 1));
//
//                                                        int bottom = 350;
//                                                        mMap.setPadding(150, 290, 150, bottom);
//                                                        Log.e("Google-Animater", "11");
//                                                        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 150), 300, null);
//
//                                                } catch (Exception e) {
//                                                    e.printStackTrace();
//                                                }
//
//                                            }
//                                        });
//                                    }
//                                }
//                            }
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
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
//
//    private void callApiFindDriver() {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("drop_location_address", destinationName + "");
//                params.put("ride_distance", "0");
//                params.put("latitude", sourceLatitude + "");
//                params.put("op_drop_latitude", destinationLatitude + "");
//                params.put("pickup_location_address", sourceName);
//                params.put("promo_to_apply", "-1");
//                params.put("ride_time", "0");
//                params.put("op_drop_longitude", destinationLongitude + "");
//                params.put("longitude", sourceLongitude + "");
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-Prams", "" + new JSONObject(params));
//
//                Call<RegionFareModel> resultCall = apiInterface.getRegionFare(params);
//                resultCall.enqueue(new Callback<RegionFareModel>() {
//                    @Override
//                    public void onResponse(Call<RegionFareModel> call, Response<RegionFareModel> response) {
//                        try {
//                            if (response.body().getFlag() == 200) {
//                                mDriverList = (ArrayList<Driver>) response.body().getDrivers();
//                                updateDriverMarker();
//                                changeTimeInMarkerRegion(response.body().getRegions(),0);
//                            } else if (response.body().getFlag() == 401) {
//                                logoutUser();
//                            }
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<RegionFareModel> call, Throwable t) {
//                        t.printStackTrace();
//                        Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
//
//                    }
//                });
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    public void changeTimeInMarkerRegion(List<Region> regions,int pos){
//        LatLng currentLocationz = new LatLng(sourceLatitude, sourceLongitude);
//        LatLng destLoc = new LatLng(destinationLatitude, destinationLongitude);
//        int timeToReachCustomer = 0;
//        int timeToReachDestination = 0;
//        if(regions!= null && regions.size()>0){
//            for (int i=0;i<regions.size();i++){
//                if(i == pos){
//                    timeToReachCustomer = regions.get(i).getNearestDriverEta();
//                    timeToReachDestination = regions.get(i).getRideTime();
//                    break;
//                }
//            }
//            addCustomerMarker(addCustomerPointA(mMap,currentLocationz,""+timeToReachCustomer));
//
//            Calendar currentTimeNow = Calendar.getInstance();
//            System.out.println("Current time now : " + currentTimeNow.getTime());
//            currentTimeNow.add(Calendar.MINUTE, (timeToReachCustomer+timeToReachDestination) );
//            Date tenMinsFromNow = currentTimeNow.getTime();
//
//            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm", Locale.getDefault());
//            String currentDateandTime = sdf.format(tenMinsFromNow);
//
//            addCustomerMarker(addCustomerPointB(mMap,destLoc,currentDateandTime));
//        }else{
//            addCustomerMarker(addCustomerPointA(mMap,currentLocationz,"NA"));
//            addCustomerMarker(addCustomerPointB(mMap,destLoc,"NA"));
//        }
//
//    }
//
//    public void updateDriverMarker(){
//        if(vehiclesRegionAdapter != null){
//            com.inride.client.domain.models.regionfare.Region selectedRegion = vehiclesRegionAdapter.getSelectedRegion();
//          /*  Bitmap bmp = BitmapFactory.decodeResource(mContext.getResources(),
//                    R.drawable.ic_car_marker);*/
//            Bitmap bmp = null;
//
//            if(mDriverList.size()>0 && selectedRegion.getRegionName() != null){
//                for (int i = 0; i < mDriverList.size(); i++) {
//
//                    LatLng pastLatLng = new LatLng(mDriverList.get(i).getLatitude(),
//                            mDriverList.get(i).getLongitude());
//
//                    try {
//                        URL url = new URL(mDriverList.get(i).getHistoryIcon());
//                        bmp = BitmapFactory.decodeStream(url.openConnection().getInputStream());
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
//                    mDriverList.get(i).setMarker(addCarMarkerAndGet(pastLatLng));
//                    mDriverList.get(i).getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(bmp));
//
//                    if(selectedRegion != null && selectedRegion.getVehicleType() == mDriverList.get(i).getVehicleType()){
//                        for (int j = 0; j < mDriverList.size(); j++) {
//                            if(mDriverList.get(i).getDriverId() == mDriverList.get(j).getDriverId()){
//                               // Log.e("CarMoveee","chall");
//                                LatLng newLatLng = new LatLng( mDriverList.get(j).getLatitude(),
//                                        mDriverList.get(j).getLongitude());
//
//                                updateBusLocation(pastLatLng, newLatLng,mDriverList.get(i).getMarker(),"UPDATE");
//                            }
//                        }
//                    }else{
//                        mDriverList.get(i).getMarker().remove();
//                    }
//                }
//            }else{
//                for (int i = 0; i < mDriverList.size(); i++) {
//
//                    try {
//                        URL url = new URL(mDriverList.get(i).getHistoryIcon());
//                        bmp = BitmapFactory.decodeStream(url.openConnection().getInputStream());
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }
//                    mDriverList.get(i).setMarker(addCarMarkerAndGet(new LatLng(mDriverList.get(i).getLatitude(),
//                            mDriverList.get(i).getLongitude())));
//                    mDriverList.get(i).getMarker().setIcon(BitmapDescriptorFactory.fromBitmap(bmp));
//
//                    LatLng pastLatLng = new LatLng(mDriverList.get(i).getLatitude(),
//                            mDriverList.get(i).getLongitude());
//
//                    mDriverList.get(i).setMarker(addCarMarkerAndGet(pastLatLng));
//
//                    for (int j = 0; j < mDriverList.size(); j++) {
//                        if(mDriverList.get(i).getDriverId() == mDriverList.get(j).getDriverId()){
//                            //Log.e("CarMoveee","chall");
//                            LatLng newLatLng = new LatLng( mDriverList.get(j).getLatitude(),
//                                    mDriverList.get(j).getLongitude());
//
//                            updateBusLocation(pastLatLng, newLatLng,mDriverList.get(i).getMarker(),"ADD");
//                        }
//                    }
//                }
//            }
//        }
//    }
//
//    @Override
//    public boolean onTouchEvent(MotionEvent ev)
//    {
//        if(MotionEvent.ACTION_DOWN == ev.getAction())
//        {
//            Rect dialogBounds = new Rect();
//            getWindow().getDecorView().getHitRect(dialogBounds);
//            if (!dialogBounds.contains((int) ev.getX(), (int) ev.getY())) {
//                return false; // stop activity closing
//            }
//        }
//        // Touch events inside are fine.
//        return super.onTouchEvent(ev);
//    }
//
//    public void openOfferFareDialog(Region mRegionObj,String currency){
//        //dialogOffer = new Dialog(mContext, R.style.Theme_Dialog_close);
//
//        dialogOffer = new Dialog(mContext, R.style.Theme_Dialog) {
//            @Override
//            public boolean onTouchEvent(MotionEvent event) {
//                // Tap anywhere to close dialog.
//                Rect dialogBounds = new Rect();
//                getWindow().getDecorView().getHitRect(dialogBounds);
//                if (!dialogBounds.contains((int) event.getX(),
//                        (int) event.getY())) {
//                     // You have clicked the grey area
//                    InputMethodManager inputMethodManager = (InputMethodManager) mContext
//                            .getSystemService(mContext.INPUT_METHOD_SERVICE);
//                    inputMethodManager.hideSoftInputFromWindow(dialogOffer
//                            .getCurrentFocus().getWindowToken(), 0);
//                    dialogOffer.dismiss();
//                    // stop activity closing
//                } else {
//                     InputMethodManager inputMethodManager = (InputMethodManager) mContext
//                            .getSystemService(mContext.INPUT_METHOD_SERVICE);
//                    inputMethodManager.hideSoftInputFromWindow(dialogOffer
//                            .getCurrentFocus().getWindowToken(), 0);
//                    dialogOffer.dismiss();
//                }
//
//                return true;
//            }
//        };
//
//
//         WindowManager.LayoutParams params = getWindow().getAttributes();
//        params.width = WindowManager.LayoutParams.MATCH_PARENT;
//        params.height = WindowManager.LayoutParams.MATCH_PARENT;
//        params.gravity = Gravity.CENTER;
//        getWindow().setAttributes(params);
//        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE );
//        getWindow().setFlags(WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH, WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH);
//
//
//        dialogOffer.setCancelable(true);
//        dialogOffer.setCanceledOnTouchOutside(true);
//
//        dialogOffer.setContentView(R.layout.offer_fare_dialog_layout);
//        TextView btnBack=dialogOffer.findViewById(R.id.btnBack);
//        TextView buttonConfirmRequest=dialogOffer.findViewById(R.id.buttonConfirmRequest);
//        TextView tvLoading=dialogOffer.findViewById(R.id.tvLoading);
//        TextView tvCurrency=dialogOffer.findViewById(R.id.tvCurrency);
//        TextView lblRecemeded=dialogOffer.findViewById(R.id.lblRecemeded);
//        TextView lblOfferReason=dialogOffer.findViewById(R.id.lblOfferReason);
//        LinearLayout llOfferPrice=dialogOffer.findViewById(R.id.llOfferPrice);
//
//        Gson gson = new GsonBuilder().create();
//        BiddingText biddingText  = gson.fromJson(Preferences.get(mContext, Preferences.BID_MESAGE), new TypeToken<BiddingText>() {
//        }.getType());
//
//        lblRecemeded.setText(biddingText.getRecommendedFare().getTitle());
//        lblOfferReason.setText(biddingText.getRecommendedFare().getDesc());
//
//        EditText etOfferPrice=dialogOffer.findViewById(R.id.etOfferPrice);
//        new Handler().postDelayed(new Runnable() {
//            @Override
//            public void run() {
//                Utils.showSoftKeyboard(FindADriverActivity.this,etOfferPrice);
//            }
//        },200);
//        tvCurrency.setText(currency);
//        etOfferPrice.setText(mRegionObj.getMinFare()+"");
//        etOfferPrice.requestFocus();
//
//        llOfferPrice.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                Utils.showSoftKeyboard(FindADriverActivity.this,etOfferPrice);
//                etOfferPrice.requestFocus();
//            }
//        });
//
//        btnBack.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                dialogOffer.dismiss();
//            }
//        });
//
//        buttonConfirmRequest.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if(!etOfferPrice.getText().toString().equals("")){
//                    buttonConfirmRequest.setVisibility(View.GONE);
//                    tvLoading.setVisibility(View.VISIBLE);
//
//                    double enteredFare = Double.parseDouble(etOfferPrice.getText().toString());
//                    if(mRegionObj.getMinFare() <= enteredFare){
//
//                        if(mRegionObj.getMaxFare() <= enteredFare){
//                            Log.e("1","1");
//                            Utils.hideSoftKeyboard(FindADriverActivity.this,etOfferPrice);
//                            lblRecemeded.setText(biddingText.getMaxFareError().getTitle());
//                            lblOfferReason.setText(biddingText.getMaxFareError().getDesc());
//                            lblRecemeded.setTextColor(getColor(R.color.red_new));
//
//                            buttonConfirmRequest.setVisibility(View.VISIBLE);
//                            tvLoading.setVisibility(View.GONE);
//
//                        }else{
//                            Log.e("1","1");
//                            Utils.hideSoftKeyboard(FindADriverActivity.this,etOfferPrice);
//                            etOfferPrice.clearFocus();
//
//                            callApiStartBid(mRegionObj,enteredFare,buttonConfirmRequest,tvLoading);
//                            //openFareErrorAndRequest(mRegionObj,currency);
//                            lblRecemeded.setText(biddingText.getRecommendedFare().getTitle());
//                            lblOfferReason.setText(biddingText.getRecommendedFare().getDesc());
//
//                            lblRecemeded.setTextColor(getColor(R.color.enter_code));
//                            lblOfferReason.setTextColor(getColor(R.color.enter_code));
//                        }
//
//                    }else{
//
//                        lblRecemeded.setText(biddingText.getMinFareError().getTitle()+" "+mCurrency+""+mRegionObj.getFare());
//                        lblRecemeded.setTextColor(getColor(R.color.red_new));
//
//                        SpannableStringBuilder builder = new SpannableStringBuilder();
//
//                        String greyColor = biddingText.getMinFareError().getDesc();
//                        SpannableString redSpannable= new SpannableString(greyColor);
//                        redSpannable.setSpan(new ForegroundColorSpan(getColor(R.color.enter_code)), 0, greyColor.length(), 0);
//                        builder.append(redSpannable);
//
//                        String pinkNew = " "+mCurrency+""+mRegionObj.getMinFare();
//                        SpannableString whiteSpannable= new SpannableString(pinkNew);
//                        whiteSpannable.setSpan(new ForegroundColorSpan(getColor(R.color.dark_blue)), 0, pinkNew.length(), 0);
//                        builder.append(whiteSpannable);
//
//                        lblOfferReason.setText(builder, TextView.BufferType.SPANNABLE);
//
//                        buttonConfirmRequest.setVisibility(View.VISIBLE);
//                        tvLoading.setVisibility(View.GONE);
//
//                        Log.e("12","12");
//                        //openFareErrorAndRequest(mRegionObj,currency);
//                    }
//                }
//            }
//        });
//
//
//        dialogOffer.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
//        dialogOffer.show();
//    }
//
//
//    private void callApiStartBid(Region mRegionObj,Double enteredAmount,TextView buttonConfirmRequest,TextView tvLoading) {
//        if (MyApplication.getInstance().isOnline()) {
//            try {
//                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
//
//                HashMap<String, String> params = new HashMap<>();
//                params.put("client_id", "EEBUOvQq7RRJBxJm");
//                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
//                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
//                params.put("drop_location_address", destinationName + "");
//                params.put("ride_distance", mRegionObj.getRideDistance()+"");
//                params.put("latitude", sourceLatitude + "");
//                params.put("op_drop_latitude", destinationLatitude + "");
//                params.put("pickup_location_address", sourceName);
//                params.put("promo_to_apply", "-1");
//                params.put("ride_time", "20");
//                params.put("op_drop_longitude", destinationLongitude + "");
//                params.put("longitude", sourceLongitude + "");
//                params.put("region_id", mRegionObj.getRegionId() + "");
//                params.put("customer_vat", mRegionObj.getVehicleTax() + "");
//                params.put("fare", enteredAmount + "");
//                params.put("current_latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE) + "");
//                params.put("current_longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE) + "");
//                params.put("payment_preference", Preferences.get(mContext,Preferences.KEY_PAYMENT_PREFERENCE) + "");
//
//                new HomeUtil().putDefaultParams(params);
//                Log.i("FindADriver-Prams", "" + new JSONObject(params));
//
//                Call<JsonObject> resultCall = apiInterface.startBid(params);
//                resultCall.enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        buttonConfirmRequest.setVisibility(View.VISIBLE);
//                        tvLoading.setVisibility(View.GONE);
//                        try {
//                            JSONObject jObj = new JSONObject(response.body().toString());
//                            if(jObj.getInt("flag") == 200){
//                                dialogOffer.dismiss();
//                                JSONObject mJSonObj = jObj.getJSONObject("data");
//                                sessionId = mJSonObj.getInt("session_id");
//
//                                Intent i = new Intent(mContext,StartBidActivity.class);
//                                i.putExtra("isFromFindDriver", true);
//                                i.putExtra("sessionId", sessionId);
//                                i.putExtra("drop_location_address", destinationName + "");
//                                i.putExtra("ride_distance", mRegionObj.getRideDistance()+"");
//                                i.putExtra("latitude", sourceLatitude);
//                                i.putExtra("op_drop_latitude", destinationLatitude);
//                                i.putExtra("pickup_location_address", sourceName);
//                                i.putExtra("promo_to_apply", "-1");
//                                i.putExtra("ride_time", mRegionObj.getRideTime()+"");
//                                i.putExtra("op_drop_longitude", destinationLongitude);
//                                i.putExtra("longitude", sourceLongitude );
//                                i.putExtra("maxFare", ((double) mRegionObj.getMaxFare()) );
//                                i.putExtra("minFare", ((double) mRegionObj.getMinFare()) );
//                                i.putExtra("enteredAmount", enteredAmount );
//                                i.putExtra("fare_interval", mRegionObj.getFareInterval() );
//                                i.putExtra("currency", mCurrency);
//                                i.putExtra("region_id", mRegionObj.getRegionId());
//                                startActivity(i);
//                                Toast.makeText(mContext, "Request has been sent", Toast.LENGTH_SHORT).show();
//                            }else  if(jObj.getInt("flag") == 603){
//                                logoutUser();
//                            }
//                        } catch (Exception e) {
//                            e.printStackTrace();
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        buttonConfirmRequest.setVisibility(View.VISIBLE);
//                        tvLoading.setVisibility(View.GONE);
//                        t.printStackTrace();
//                        Toast.makeText(mContext, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();
//
//                    }
//                });
//            } catch (Exception e) {
//                buttonConfirmRequest.setVisibility(View.VISIBLE);
//                tvLoading.setVisibility(View.GONE);
//                e.printStackTrace();
//            }
//        }
//    }
//
//
//}