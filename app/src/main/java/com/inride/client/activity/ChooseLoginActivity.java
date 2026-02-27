package com.inride.client.activity;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Spannable;
import android.text.SpannableStringBuilder;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.app.ActivityCompat;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.common.reflect.TypeToken;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.inride.client.presentation.auth.login.LoginMobileActivityNew;
import com.inride.client.retrofit.ApiResponseFlags;
import com.inride.client.retrofit.Constants;
import com.squareup.picasso.Picasso;

import org.json.JSONObject;

import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
 import com.inride.client.common.Preferences;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class ChooseLoginActivity extends BaseActivity {

    private TextView btnMobileNumber;
    TextView termsofUse;
    String url = "http://www.bee-ride.com/";
    Context mContext = this;
    ImageView image_setup;
    ShimmerFrameLayout shimmerImage;
    TextView tvComfort,tvSTerms;
    TextView tvSetUpProfile;
    ImageView image_sample;
    FirebaseFirestore firebaseFirestore;

    List<String> baseUrls = new ArrayList<>();


    private boolean defaultRetried = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_choose_login);
        MyApplication.getInstance().setmActivity(ChooseLoginActivity.this);
        firebaseFirestore = FirebaseFirestore.getInstance();

        tvComfort = findViewById(R.id.tvComfort);
        tvSTerms = findViewById(R.id.tvSTerms);
        tvSetUpProfile = findViewById(R.id.tvSetUpProfile);
        btnMobileNumber = findViewById(R.id.btnMobileNumber);
        shimmerImage =   findViewById(R.id.shimmerImage);
        shimmerImage.startShimmer();
        termsofUse=findViewById(R.id.terms_of_use);
        image_sample=findViewById(R.id.image_sample);
        image_setup=findViewById(R.id.image_setup);
        termsofUse.setPaintFlags(termsofUse.getPaintFlags() |   Paint.UNDERLINE_TEXT_FLAG);
        btnMobileNumber.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                if (ActivityCompat.checkSelfPermission(ChooseLoginActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(ChooseLoginActivity.this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    // TODO: Consider calling
                    //    ActivityCompat#requestPermissions
                    // here to request the missing permissions, and then overriding
                    //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                    //                                          int[] grantResults)
                    // to handle the case where the user grants the permission. See the documentation
                    // for ActivityCompat#requestPermissions for more details.
                    requiredPermission();

                    /*if (permissionsRejected.size() > 0) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            if (shouldShowRequestPermissionRationale((String) permissionsRejected.get(0))) {
                                requiredPermission();
                            *//*showMessageOKCancel("These permissions are mandatory for the application. Please allow access.",
                                    new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                                requestPermissions((String[]) permissionsRejected.toArray(new String[permissionsRejected.size()]), ALL_PERMISSIONS_RESULT);
                                            }
                                        }
                                    });
                            return;*//*
                            }
                        }
                    } else {

                        showLocation();
                        //fetchCurrentLatLong();
                    }*/

                }else {
                    Intent i = new Intent(ChooseLoginActivity.this, LoginMobileActivityNew.class);
                    startActivity(i);
                }


            }
        });


        String tt = getString(R.string.if_you_are_creating_a_);
        tvSTerms.setText(addClickablePartTextViewResizable(tt,getString(R.string.terms_conditions)));

        tvSTerms.setClickable(true);
        tvSTerms.setMovementMethod(LinkMovementMethod.getInstance());
        tvSTerms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(ChooseLoginActivity.this, TermaConditionActivity.class);
                i.putExtra("Heading" ,"Terms");
                startActivity(i);
            }
        });

        Picasso.get()
                .load(R.drawable.chooselogin)
                .error(R.drawable.chooselogin)
                .into(image_setup);

        callDynamicImage();

        //    tvSTerms.setText(Html.fromHtml(getString(R.string.msg)));



    }

    private void requiredPermission() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_user_logout);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        TextView btnBack = dialog.findViewById(R.id.btnBack);
        TextView lblCancelRequest = dialog.findViewById(R.id.lblCancelRequest);
        TextView tvCancelRequestMessage = dialog.findViewById(R.id.tvCancelRequestMessage);
        lblCancelRequest.setText(R.string.use_your_location);
        tvCancelRequestMessage.setText(R.string.location_desc);
        btnBack.setText(getString(R.string.cancel));
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                finish();
            }
        });

        TextView brnCancel = dialog.findViewById(R.id.brnCancel);
        brnCancel.setText(getString(R.string.settings));
        brnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                Uri uri = Uri.fromParts("package", getPackageName(), null);
                intent.setData(uri);
                startActivity(intent);
               /* if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    requestPermissions((String[]) permissionsRejected.toArray(new String[permissionsRejected.size()]), ALL_PERMISSIONS_RESULT);
                }*/
            }
        });

        dialog.show();
    }

    private SpannableStringBuilder addClickablePartTextViewResizable(final String str, final String spanableText) {
        SpannableStringBuilder ssb = new SpannableStringBuilder(str);
        if (str.contains(spanableText)) {
            ssb.setSpan(new ClickableSpan() {
                @Override
                public void onClick(View widget) {
                    Intent i = new Intent(ChooseLoginActivity.this, TermaConditionActivity.class);
                    i.putExtra("Heading" ,"Terms");
                    startActivity(i);
                }
            }, 42, 60, 0);

            ssb.setSpan(new ClickableSpan() {
                @Override
                public void onClick(View widget) {
                    Intent i = new Intent(ChooseLoginActivity.this, TermaConditionActivity.class);
                    i.putExtra("Heading" ,"Policy");
                    startActivity(i);
                }
            }, 66, 80, 0);


            ssb.setSpan(new ForegroundColorSpan(context.getResources().getColor(R.color.colorAccent)),
                    str.indexOf(spanableText), str.indexOf(spanableText) + spanableText.length(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return ssb;
    }



    private int getWindowHeight() {
        // Calculate window height for fullscreen use
        DisplayMetrics displayMetrics = new DisplayMetrics();
        ((Activity) getApplicationContext()).getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        return displayMetrics.heightPixels;
    }



    public void callDynamicImage( ) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                String lang =Preferences.get(mContext, Preferences.KEY_LANGUAGE);

                ApiInterface apiInterface = ApiClient.getOperatiorClient().create(ApiInterface.class);
                Call<JsonObject> resultCall = apiInterface.getOperatingSetting(lang,Preferences.get(mContext,Preferences.KEY_LATITUDE),Preferences.get(mContext,Preferences.KEY_LONGITUDE));
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        resetRetryState();
                        shimmerImage.setVisibility(View.GONE);
                        try{
                            JSONObject jObj = new JSONObject(response.body().toString());
                            Gson gson = new Gson();
                            String successResponse = gson.toJson(response.body());


                            if(jObj.getInt("flag") == 143){
                                JSONObject mData = jObj.getJSONObject("data");
                                if(mData.has("operatorData")) {
                                    JSONObject mDataoperatorData = mData.getJSONObject("operatorData");
                                }
                                if(mData.has("operatorParam")) {
                                    JSONObject mDataOperatorParam = mData.getJSONObject("operatorParam");

                                    tvComfort.setText(mDataOperatorParam.getString("comments"));
                                    tvSetUpProfile.setText(mDataOperatorParam.getString("label"));
                                }
                            }else  if(jObj.getInt("flag")== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    jObj.getInt("flag")==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                                com.inride.client.Utils.Utils.logoutUser(mContext, ChooseLoginActivity.this);
                            }
                            else if(jObj.getInt("flag")== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                                if (!isDialodShow()){
                                    somethingWentWrongDialog();
                                }
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        shimmerImage.setVisibility(View.GONE);

                        Log.e("Okhttp","Change URL=="+Constants.BASE_URL);

                        Log.e("NetworkUtils","ip=="+ Preferences.get(mContext,Preferences.KEY_IP_ADDRESS));

                      /*  HashMap<String, String> params = new HashMap<String, String>();
                        params.put("deviceModel",MyApplication.getInstance().deviceName());
                        params.put("connectionType",  MyApplication.getInstance().getNetworkType(mContext));
                        if(MyApplication.getInstance().getNetworkType(mContext).equalsIgnoreCase("Wi-Fi")){
                            params.put("isWifi", "true" );
                            params.put("isMobileData", "false");
                        }else{
                            params.put("isWifi", "false" );
                            params.put("isMobileData", "true" );
                        }

                        params.put("systemVersion", MyApplication.getInstance().osVersion());
                        params.put("region", Constants.BASE_URL+"v8/general/operater-settings?device_type=0");
                        params.put("city", "");
                        params.put("isp", Preferences.get(mContext,Preferences.KEY_IP_ADDRESS));
                        params.put("ssid", "");
                        params.put("uniqueId", System.currentTimeMillis()+"");
                        params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE));
                        params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE));
                        Log.i("Akter--", "NetworkInformation param=" + new JSONObject(params)+"");
                        Log.i("SHUBHAM--", "NetworkInformation param=" +MyApplication.REF_SMART_APPLICATION.getSocketRequestManager().isSocketConnected()    );
*/
                      /*  if(!Constants.BASE_URL.equalsIgnoreCase("https://launch.move-ksa.com/")){
                            firebaseFirestore.collection("deviceData") // Replace with your collection name
                                    .add(params) // This will create a new document with an auto-generated ID
                                    .addOnSuccessListener(documentReference -> {
                                        // Handle success
                                        Log.d("Firestore", "DocumentSnapshot added with ID: " + documentReference.getId());
                                    })
                                    .addOnFailureListener(e -> {
                                        // Handle failure
                                        Log.w("Firestore", "Error adding document", e);
                                    });
                        }
*/

                       // MyApplication.REF_SMART_APPLICATION.getSocketRequestManager().emitSocketEvent_NetworkInfo("sendDeviceInfo",new JSONObject(params));

/*
                        if(Constants.BASE_URL.equalsIgnoreCase(Constants.BASE_URL_DEFAULT)){
                            Preferences.save(mContext,Preferences.REMOTE_BASE_URL,Constants.BASE_URL1);
                            Constants.BASE_URL = Preferences.get(mContext,Preferences.REMOTE_BASE_URL);
                            callDynamicImage();
                        }else if(Constants.BASE_URL.equalsIgnoreCase(Constants.BASE_URL1)){
                            Preferences.save(mContext,Preferences.REMOTE_BASE_URL,Constants.BASE_URL2);
                            Constants.BASE_URL = Preferences.get(mContext,Preferences.REMOTE_BASE_URL);
                             callDynamicImage();
                        }else if(Constants.BASE_URL.equalsIgnoreCase(Constants.BASE_URL2)){
                            Preferences.save(mContext,Preferences.REMOTE_BASE_URL,Constants.BASE_URL3);
                            Constants.BASE_URL = Preferences.get(mContext,Preferences.REMOTE_BASE_URL);
                            callDynamicImage();
                        }else if(Constants.BASE_URL.equalsIgnoreCase(Constants.BASE_URL3)){
                            Picasso.get()
                                    .load(R.drawable.chooselogin)
                                    .error(R.drawable.chooselogin)
                                    .into(image_setup);
                            t.printStackTrace();
                            tryAgainDialog();

                        }*/

                        onImageApiFailure(t);
                    }
                });
            }
            catch (Exception e) {
                Picasso.get()
                        .load(R.drawable.chooselogin)
                        .error(R.drawable.chooselogin)
                        .into(image_setup);
                shimmerImage.setVisibility(View.GONE);
                e.printStackTrace();
            }
        } else
        {
            Picasso.get()
                    .load(R.drawable.chooselogin)
                    .error(R.drawable.chooselogin)
                    .into(image_setup);
            shimmerImage.setVisibility(View.GONE);
        }
    }
    private void onImageApiFailure(Throwable t) {
        String json = Preferences.get(mContext, Preferences.BASE_URL_LIST);

        if (json != null && !json.isEmpty()) {
            Type type = new TypeToken<List<String>>() {}.getType();
            baseUrls = new Gson().fromJson(json, type);
        }
        //CASE 1: No dynamic URLs
        if (baseUrls.isEmpty()) {

            if (!defaultRetried) {

                defaultRetried = true;
                switchBaseUrl(Constants.BASE_URL_LAST);
                callDynamicImage();
                return;
            }

            // Directly show default image
            showDefaultImage(t);
            return;
        }else {

            // CASE 2: Dynamic URLs available
            if (!defaultRetried) {
                String currentUrl = Constants.BASE_URL;
                int currentIndex = baseUrls.indexOf(currentUrl);

                int nextIndex;

                //  Current URL not in list → start from FIRST

                boolean isFreshRetry =
                        currentIndex == -1
                                || currentUrl.equals(Constants.BASE_URL_LAST);

                if (isFreshRetry) {
                    nextIndex = 0;
                } else {
                    nextIndex = currentIndex + 1;
                }
                //  Try next dynamic URL
                if (nextIndex < baseUrls.size()) {
                    switchBaseUrl(baseUrls.get(nextIndex));
                    callDynamicImage();
                    return;
                }
            }
        }
        //  CASE 3: All dynamic URLs failed
        // Try hard-coded default ONCE

        if (!defaultRetried) {

            defaultRetried = true;
            switchBaseUrl(Constants.BASE_URL_LAST);
            callDynamicImage();
            return;
        }
        // CASE 4: Everything failed
        resetRetryState();
        showDefaultImage(t);
    }
    private void switchBaseUrl(String url) {
        Preferences.save(mContext, Preferences.REMOTE_BASE_URL, url);
        Constants.BASE_URL = url;
    }

    private void resetRetryState() {
        defaultRetried = false;
    }
    private void showDefaultImage(Throwable t) {

        try {
            Picasso.get()
                    .load(R.drawable.chooselogin)
                    .error(R.drawable.chooselogin)
                    .into(image_setup);
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (t != null) {
            t.printStackTrace();
        }

        tryAgainDialog();
    }
    public void tryAgainDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_user_account_delete);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        TextView btnBack = dialog.findViewById(R.id.btnBack);
        btnBack.setVisibility(View.GONE);
        TextView lblCancelRequest = dialog.findViewById(R.id.lblCancelRequest);
        TextView tvCancelRequestMessage = dialog.findViewById(R.id.tvCancelRequestMessage);
        btnBack.setText("Close");
        lblCancelRequest.setText(R.string.something_went_wrong);
        tvCancelRequestMessage.setText(R.string.unable_to_connect_server);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        TextView brnCancel = dialog.findViewById(R.id.brnCancel);
        brnCancel.setText(getString(R.string.try_again));
        brnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                Intent i = new Intent(mContext, SplashScreenActivity.class);
                startActivity(i);
                finish();
            }
        });
        dialog.show();
    }






}