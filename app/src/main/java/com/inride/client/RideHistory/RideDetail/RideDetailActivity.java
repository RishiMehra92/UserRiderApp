package com.inride.client.RideHistory.RideDetail;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.inride.client.Models.ridedetails.Payment;
import com.inride.client.Utils.Utils;
import com.inride.client.Wallet.Transaction.Tmodel.RequestTransactionHistoryModel;
import com.inride.client.activity.HomeActivity;
import com.inride.client.activity.SessionExpiredActivity;
import com.inride.client.activity.SupportChatActivity;
import com.inride.client.retrofit.ApiResponseFlags;
import com.makeramen.roundedimageview.RoundedImageView;
import com.squareup.picasso.Picasso;

import org.json.JSONObject;

import java.io.File;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.inride.client.HomeUtil;
import com.inride.client.Models.ridedetails.RideHistoryDetails;
import com.inride.client.R;
import com.inride.client.RideIssueSupport.SupportRideIssuesActivity;
import com.inride.client.Utils.MyApplication;
import com.inride.client.activity.BaseActivity;
import com.inride.client.common.Preferences;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.retrofit.Constants;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RideDetailActivity extends BaseActivity {
    GoogleMap mapLite;
    RoundedImageView img_ViewProfileImage;
    TextView  textViewEndRideDriverName;
    TextView  textViewPayAmount;
    TextView   textViewDetailsValue;
    TextView buttonneedHelp;
    TextView tvPickup2,textPickupTime,tvDropLoc,textDropTime;
    LottieAnimationView pdLoading;
    private ApiInterface apiInterface;
    String engagementID,status,invoiceURL;
    LinearLayout ll_PaymentModeView;
    SupportMapFragment mMap;
    RelativeLayout rr_main;
    RelativeLayout rr_backView;
    RelativeLayout rr_menu;
    Context mContext = this;
    RecyclerView rr_payment_structure;
    PaymentTypeAdapter adapter;
    LinearLayout llInvoice;
    TextView btnBookAgain;
    Double sourceLatitude,sourceLongitude;
    Double dropLatitude, dropLongitude;
    int ticket_status = -1;

    ArrayList<Payment> paymentTypeList = new ArrayList<>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_ride_detail);
        llInvoice =  findViewById(R.id.llInvoice);
        btnBookAgain =  findViewById(R.id.btnBookAgain);
        img_ViewProfileImage =  findViewById(R.id.img_ViewProfileImage);
        textViewEndRideDriverName = (TextView) findViewById(R.id.textViewEndRideDriverName);
        textViewDetailsValue = (TextView)  findViewById(R.id.textViewDetailsValue);
        textViewPayAmount = findViewById(R.id.textViewPayAmount);
        buttonneedHelp =  findViewById(R.id.buttonneedHelp);
        tvPickup2 = (TextView) findViewById(R.id.tvPickup2);
        textPickupTime = (TextView) findViewById(R.id.textPickupTime);
        tvDropLoc = (TextView) findViewById(R.id.tvDropLoc);
        textDropTime = (TextView) findViewById(R.id.textDropTime);
        ll_PaymentModeView = (LinearLayout) findViewById(R.id.ll_PaymentModeView);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        pdLoading = (LottieAnimationView)  findViewById(R.id.pdLoading);
        rr_main = (RelativeLayout)  findViewById(R.id.rr_main);
        rr_backView =   findViewById(R.id.rr_backView);
        rr_menu =   findViewById(R.id.rr_menu);
        rr_payment_structure =   findViewById(R.id.rr_payment_structure);
        rr_menu.setVisibility(View.VISIBLE);

        Intent in = getIntent();
        engagementID = String.valueOf(in.getIntExtra("E_id",0));
        status = String.valueOf(in.getStringExtra("status"));
         if(status.equals("3")){

            llInvoice.setVisibility(View.VISIBLE);
        }else{
            llInvoice.setVisibility(View.GONE);
        }

        TextView btnInvoice = findViewById(R.id.btnInvoice);
        btnInvoice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(invoiceURL != null){

                    /*int currentapiVersion = Build.VERSION.SDK_INT;
                    // if current version is M or greater than M
                    if(currentapiVersion >= Build.VERSION_CODES.TIRAMISU){
                        String[] permissionsArray = {
                                Manifest.permission.READ_MEDIA_IMAGES,
                                Manifest.permission.READ_MEDIA_VIDEO};

                        if (Utils.hasPermissions(mContext, permissionsArray)) {
                            createPDFAndDownload();
                        } else {
                            Toast.makeText(mContext, getResources().getString(R.string.grant_permission), Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent();
                            intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                            Uri uri = Uri.fromParts("package", getPackageName(), null);
                            intent.setData(uri);
                            startActivity(intent);
                        }
                    }else{
                        String[] permissionsArray = { Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE};

                        if (Utils.hasPermissions(mContext, permissionsArray)) {
                            createPDFAndDownload();
                        } else {
                            Toast.makeText(mContext, getResources().getString(R.string.grant_permission), Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent();
                            intent.setAction(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                            Uri uri = Uri.fromParts("package", getPackageName(), null);
                            intent.setData(uri);
                            startActivity(intent);
                        }
                    }*/
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW);
                    browserIntent.setData(Uri.parse(invoiceURL));
                    startActivity(browserIntent);
                }
            }
        });


        mMap = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapLite);

        mMap.getMapAsync(new OnMapReadyCallback() {
            @Override
            public void onMapReady(GoogleMap googleMap) {
                mapLite = googleMap;
                if (mapLite != null) {
                    mapLite.getUiSettings().setAllGesturesEnabled(false);
                    mapLite.getUiSettings().setZoomControlsEnabled(false);
                    mapLite.getUiSettings().setTiltGesturesEnabled(false);
                    mapLite.getUiSettings().setMyLocationButtonEnabled(false);
                    mapLite.setMapType(GoogleMap.MAP_TYPE_NORMAL);

                    mapLite.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
                        @Override
                        public boolean onMarkerClick(Marker marker) {
                            return true;
                        }
                    });

						/*if (Utils.compareDouble(Data.latitude, 0) == 0 && Utils.compareDouble(Data.longitude, 0) == 0) {

							mapLite.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(30.7500, 76.7800), 15));
						} else {
							mapLite.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(Data.latitude, Data.longitude), 15));
						}*/
                }
            }
        });
        rr_main.setVisibility(View.GONE);
        getRideSummaryAPI();

        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        buttonneedHelp.setClickable(false);
        buttonneedHelp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(ticket_status != -1){
                    Intent in = new Intent(mContext, SupportChatActivity.class);
                    in.putExtra("engagementID",engagementID+"");
                    in.putExtra("ticket_status",ticket_status);
                    startActivity(in);
                }else{
                    Intent in = new Intent(mContext, SupportRideIssuesActivity.class);
                    in.putExtra("E_id",engagementID);
                    in.putExtra("status",status);
                    in.putExtra("ticket_status",ticket_status);
                    startActivity(in);
                }

            }
        });

        btnBookAgain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent i = new Intent(mContext, HomeActivity.class);
                i.putExtra("isFromBookAgain",true);
                i.putExtra("dropLatitude",dropLatitude);
                i.putExtra("dropLongitude",dropLongitude);
                startActivity(i);
            }
        });
        rr_menu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // create an instance of the snackbar
                final Snackbar snackbar = Snackbar.make(view, "", Snackbar.LENGTH_LONG);
                // inflate the custom_snackbar_view created previously
                View customSnackView = getLayoutInflater().inflate(R.layout.snackbar_layout_send_recet, null);
                // set the background of the default snackbar as transparent
                snackbar.getView().setBackgroundColor(Color.TRANSPARENT);
                // now change the layout of the snackbar
                Snackbar.SnackbarLayout snackbarLayout = (Snackbar.SnackbarLayout) snackbar.getView();
                // set padding of the all corners as 0
                snackbarLayout.setPadding(0, 0, 0, 0);
                // register the button from the custom_snackbar_view layout file
                RelativeLayout sendRecet = customSnackView.findViewById(R.id.buttonSnackBar);

                // now handle the same button with onClickListener
                sendRecet.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        snackbar.dismiss();

                         secontSnackbar(v);
                    }
                });

                // add the custom snack bar layout to snackbar layout
                snackbarLayout.addView(customSnackView, 0);

                snackbar.show();
            }
        });
    }
    private void secontSnackbar(View v){
        final Snackbar snackbar = Snackbar.make(v, "", Snackbar.LENGTH_LONG);
        View customSnackView = getLayoutInflater().inflate(R.layout.confirm_snackbar, null);
        snackbar.getView().setBackgroundColor(Color.TRANSPARENT);
        Snackbar.SnackbarLayout snackbarLayout = (Snackbar.SnackbarLayout) snackbar.getView();
        snackbarLayout.setPadding(0, 0, 0, 0);
        //  RelativeLayout sendRecet = customSnackView.findViewById(R.id.buttonSnackBar);
                      /*  sendRecet.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                sendEmailInvoice(v);
                                snackbar.dismiss();
                            }
                        });*/
        snackbarLayout.addView(customSnackView, 0);
        snackbar.show();
    }

    public void getRideSummaryAPI() {
        if (MyApplication.getInstance().isOnline()) {
            String access_token =    Preferences.get(this, Preferences.ACCESS_TOKEN);
            pdLoading.setVisibility(View.VISIBLE);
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
                    pdLoading.setVisibility(View.GONE);
                    buttonneedHelp.setClickable(true);
                    Gson gson = new Gson();
                    String successResponse = gson.toJson(response.body());
                    Log.i("OTPparams", "" + successResponse);
                    try {
                        //  JSONObject jObj = new JSONObject(successResponse);
                        int flag =  response.body().getFlag();

                        if (response.code()==200){

                            rr_main.setVisibility(View.VISIBLE);

                            Gson gzson = new Gson();
                            String json = gzson.toJson(response.body().getData());



                            Preferences.save(RideDetailActivity.this, Preferences.RIDE_DETAIL_RESPONSE, json);

                            String d_image = response.body().getData().getDriver_image();
                            String driverName = response.body().getData().getDriver_name();
                            String ride_amount = String.valueOf(response.body().getData().getAmount());
                            String pickupAdd =  response.body().getData().getPickupAddress();
                            String pickupTime =  response.body().getData().getPickup_time()+"";
                            String pickuplat = String.valueOf(response.body().getData().getPickupLatitude());
                            String pickuplong = String.valueOf(response.body().getData().getPickupLongitude());
                            String dropAdd =  response.body().getData().getDropAddress();
                            String dropTime =  response.body().getData().getDrop_time()+"";
                            invoiceURL = response.body().getData().getInvoice_url();

                            if(response.body().getData().getLast_message_on() != null){
                                ticket_status = response.body().getData().getTicket_status();
                            }
                            if(ticket_status == -1){
                                buttonneedHelp.setText(mContext.getString(R.string.need_help));
                            }else{
                                buttonneedHelp.setText(mContext.getString(R.string.chat_with_us));
                            }

                            double droplat =  response.body().getData().getDropLatitude() ;
                            double droplong =  response.body().getData().getDropLongitude() ;
                            boolean rideCancelled = false;
                            if (droplat==0 && droplong==0) {
                                rideCancelled = true;
                            }
                            else {
                                rideCancelled = false;
                            }
                            if (d_image!=null){
                                Picasso.get()
                                        .load(d_image)
                                        .into(img_ViewProfileImage);
                            }

                            if (response.body().getData().getPaymentList().size()>0){
                                paymentTypeList = (ArrayList<Payment>) response.body().getData().getPaymentList();
                                rr_payment_structure.setHasFixedSize(true);
                                rr_payment_structure.setLayoutManager(new LinearLayoutManager(mContext));
                                adapter = new PaymentTypeAdapter(paymentTypeList,mContext,response.body().getData().getCurrency());
                                rr_payment_structure.setAdapter(adapter);
                                rr_payment_structure.setNestedScrollingEnabled(false);
                            }


                            tvPickup2.setText(pickupAdd);
                            tvDropLoc.setText(dropAdd);
                            textViewDetailsValue = (TextView)  findViewById(R.id.textViewDetailsValue);
                            //buttonneedHelp =  findViewById(R.id.buttonneedHelp);
                            textPickupTime = (TextView) findViewById(R.id.textPickupTime);
                            textDropTime = (TextView) findViewById(R.id.textDropTime);
                            DecimalFormat decimalFormat = new DecimalFormat("#.##");
                            DecimalFormat decimalFormatNoDecimal = new DecimalFormat("#");
                            if (rideCancelled){
                                textViewDetailsValue.setVisibility(View.VISIBLE);
                                //ll_PaymentModeView.setVisibility(View.GONE);
                                textViewEndRideDriverName.setText(getString(R.string.ride_cancelled));
                                textViewDetailsValue.setText(response.body().getData().getDateV2());

                                textPickupTime.setVisibility(View.INVISIBLE);
                                textDropTime.setVisibility(View.GONE);

                                textViewPayAmount.setText(response.body().getData().getCurrency()+""+ride_amount);

                            }
                            else {
                                textViewEndRideDriverName.setText(getString(R.string.ride_with)+" "+driverName );
                                textViewDetailsValue.setVisibility(View.VISIBLE);
                                //ll_PaymentModeView.setVisibility(View.VISIBLE);
                                textViewDetailsValue.setText(response.body().getData().getDateV2());
                                tvDropLoc.setVisibility(View.VISIBLE);
                                textPickupTime.setText(pickupTime);
                                textDropTime.setText(dropTime);
                                textViewPayAmount.setText(response.body().getData().getCurrency()+""+ride_amount);



                            }

                            sourceLatitude = response.body().getData().getPickupLatitude();
                            sourceLongitude = response.body().getData().getPickupLongitude();
                            if(response.body().getData().getDropLatitude() != 0.0){
                                dropLatitude = response.body().getData().getDropLatitude();
                                dropLongitude = response.body().getData().getDropLongitude();
                            }else{
                                dropLatitude = response.body().getData().getOp_drop_latitude();
                                dropLongitude = response.body().getData().getOp_drop_longitude();
                            }

                            Preferences.save(mContext, Preferences.KEY_DESTINATION_NAME,response.body().getData().getDropAddress());
                            Preferences.save(mContext, Preferences.KEY_SOURCE_NAME,response.body().getData().getPickupAddress());


                            LatLng PickupLatLOng = new LatLng(response.body().getData().getPickupLatitude(), response.body().getData().getPickupLongitude());
                            LatLng DropLatLOng = new LatLng(response.body().getData().getDropLatitude(), response.body().getData().getDropLongitude());
                            mapLite.addMarker(
                                    new MarkerOptions()
                                            .position(PickupLatLOng)
                                            .icon(getBitmapFromVector(getApplicationContext(), R.drawable.ic_ride_complete_source)));
                            // mapLite.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(PickupLatLOng.latitude, PickupLatLOng.longitude), 20f));
                            LatLngBounds.Builder builder = new LatLngBounds.Builder();
                            builder.include(PickupLatLOng);
                            if (response.body().getData().getDropLatitude()>0){
                                mapLite.addMarker(
                                        new MarkerOptions()
                                                .position(DropLatLOng)
                                                .icon(getBitmapFromVector(getApplicationContext(), R.drawable.ic_ride_complete_destination)));
                                //  mapLite.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(DropLatLOng.latitude, DropLatLOng.longitude), 20f));
                                builder.include(DropLatLOng);
                            }
                            LatLngBounds bounds = builder.build();
                            CameraUpdate cu = CameraUpdateFactory.newLatLngBounds(bounds, 100, 100, 5 );
                            //  mapLite.animateCamera(cu);
                            mapLite.moveCamera(cu);
                        }else if(response.code() == 401){
                            logoutUser();
                        }else if(response.code() == 101){
                            logoutUser();
                        }
                        else if(response.code()== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                            somethingWentWrongDialog();
                        }
                        else {
                            rr_main.setVisibility(View.GONE);
                            Toast.makeText(RideDetailActivity.this, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();                        }

                    } catch (Exception exception) {
                        exception.printStackTrace();
                        rr_main.setVisibility(View.GONE);

                    }

                }
                @Override
                public void onFailure(Call<RideHistoryDetails> call, Throwable t) {
                    t.printStackTrace();
                    buttonneedHelp.setClickable(true);
                    pdLoading.setVisibility(View.GONE);

                    somethingWentWrongDialog();
                    rr_main.setVisibility(View.GONE);
                }
            });

        }
    }

    public   String getDistanceUnit(String distanceUnit){
        if(TextUtils.isEmpty(distanceUnit)){
            return  RideDetailActivity.this.getString(R.string.km);
        } else {
            return distanceUnit;
        }
    }
    public static BitmapDescriptor getBitmapFromVector(@NonNull Context context, @DrawableRes int vectorResourceId) {

        Drawable vectorDrawable = ContextCompat.getDrawable(context, vectorResourceId);
        Bitmap bitmap = Bitmap.createBitmap(50,
                50, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        vectorDrawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        vectorDrawable.draw(canvas);

        return BitmapDescriptorFactory.fromBitmap(bitmap);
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

                   /* AlertDialog.Builder builder = new AlertDialog.Builder(mContext,AlertDialog.THEME_DEVICE_DEFAULT_LIGHT);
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

    public void createPDFAndDownload(){
        WebView webView = new WebView(this);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.loadUrl(invoiceURL);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                File downloadsFolder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                File file = new File(downloadsFolder, "Invoice_" + System.currentTimeMillis() + ".pdf");

                CustomPrintDocumentAdapter adapter = new CustomPrintDocumentAdapter(webView, file, new CustomPrintDocumentAdapter.Listener() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(getApplicationContext(), "Invoice Saved Successfully!", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onFailure(Exception e) {
                        Toast.makeText(getApplicationContext(), "Failed to Save Invoice: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });

                PrintManager printManager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
                printManager.print("invoice", adapter, new PrintAttributes.Builder().build());
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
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
                                if(ticket_status == -1){
                                    buttonneedHelp.setText(mContext.getString(R.string.need_help));
                                }else{
                                    buttonneedHelp.setText(mContext.getString(R.string.chat_with_us));
                                }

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