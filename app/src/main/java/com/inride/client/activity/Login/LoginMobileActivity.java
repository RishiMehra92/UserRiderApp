package com.inride.client.activity.Login;

import static android.Manifest.permission.ACCESS_COARSE_LOCATION;
import static android.Manifest.permission.ACCESS_FINE_LOCATION;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.telephony.PhoneNumberFormattingTextWatcher;
import android.text.Editable;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.PendingResult;
import com.google.android.gms.common.api.ResultCallback;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResult;
import com.google.android.gms.location.LocationSettingsStatusCodes;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.inride.client.HomeUtil;
import com.inride.client.Models.IPCountryCheckModel;
import com.inride.client.Models.LoginResponse;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.Utils.Utils;
import com.inride.client.activity.BaseActivity;
import com.inride.client.activity.SelectCountryActivity;
import com.inride.client.common.Preferences;
import com.inride.client.location.SingleShotLocationProvider;
import com.inride.client.picker.Country;
import com.inride.client.picker.OnCountryPickerListener;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.retrofit.ApiResponseFlags;
import com.inride.client.retrofit.Constants;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginMobileActivity extends BaseActivity implements OnCountryPickerListener {
    RelativeLayout  btnPhoneLogin;
    private EditText editTextPhoneNumber;
    private TextView tvCountryCode,txt_continue;
    ProgressBar pdLoading_view;
    private ImageView ivFlag,iv_cancel;
    LinearLayout rlCountryCode;
  //  private CountryPicker countryPicker;
    private ApiInterface apiInterface;
    LottieAnimationView pdLoading;
    protected LocationManager locationManager;
    private ArrayList permissionsToRequest;
    private ArrayList permissionsRejected = new ArrayList();
    private ArrayList permissions = new ArrayList();
    private final static int ALL_PERMISSIONS_RESULT = 101;
    Context mContext = this;
    RelativeLayout rlPhone;
    TextView tvError,tv_we_will_send_sms;
    TextView tvToolbarTitle;
    RelativeLayout imageViewBack;

    String fromScreen = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login2);


        MyApplication.getInstance().setmActivity(LoginMobileActivity.this);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);

        permissions.add(ACCESS_FINE_LOCATION);
        permissions.add(ACCESS_COARSE_LOCATION);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        permissionsToRequest = findUnAskedPermissions(permissions);
        //get the permissions we have asked for before but are not granted..
        //we will store this in a global list to access later.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (permissionsToRequest.size() > 0)
                requestPermissions((String[]) permissionsToRequest.toArray(new String[permissionsToRequest.size()]), ALL_PERMISSIONS_RESULT);
        }

        init();
        clickEvent();

        /*countryPicker = new CountryPicker.Builder().with(this)
                        .listener(this)
                        .build();*/
       // Country countryData = Utils.getCountry(this);


        if(!Preferences.get(mContext,Preferences.COUNTRY_FLAG).equals("")){
            String img = Preferences.get(mContext,Preferences.COUNTRY_FLAG);
            byte[] imageAsBytes = Base64.decode(img.getBytes(), Base64.DEFAULT);
            ivFlag.setImageBitmap(BitmapFactory.decodeByteArray(imageAsBytes, 0, imageAsBytes.length));
            tvCountryCode.setText(Preferences.get(mContext,Preferences.COUNTRY_CODE));

        }else {

            ivFlag.setImageDrawable(mContext.getDrawable(com.mukesh.countrypicker.R.drawable.flag_sa));
            tvCountryCode.setText("+966");

            try{
                // Bitmap bm = BitmapFactory.decodeResource(getResources(), ivFlag.);
                Bitmap bm=((BitmapDrawable)ivFlag.getDrawable()).getBitmap();
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bm.compress(Bitmap.CompressFormat.PNG, 100, baos); //bm is the bitmap object
                byte[] b = baos.toByteArray();
                String img_flag = Base64.encodeToString(b, Base64.DEFAULT);
                Preferences.save(mContext, Preferences.COUNTRY_FLAG,img_flag);
                Preferences.save(mContext, Preferences.COUNTRY_CODE,"+966");
            }catch (Exception e){
                e.printStackTrace();
            }

            checkCountry();
        }


       /* if(countryData != null) {
            tvCountryCode.setText(countryData.getDialCode());
            ivFlag.setImageResource(countryData.getFlag());
        }*//*else {
            Country countryDatas = Utils.getCountryLocale(this);
            if(countryDatas != null) {
                tvCountryCode.setText(countryData.getDialCode());
                ivFlag.setImageResource(countryData.getFlag());
            }
        }*/
        fetchCurrentLatLong();

    }



    private void checkCountry() {
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                Call<IPCountryCheckModel> resultCall = apiInterface.getCountry("http://ip-api.com/json");
                resultCall.enqueue(new Callback<IPCountryCheckModel>() {
                    @Override
                    public void onResponse(Call<IPCountryCheckModel> call, Response<IPCountryCheckModel> response) {
                        if(response.body().getStatus().equals("success")){

                            List<com.mukesh.countrypicker.Country> countries =    com.mukesh.countrypicker.Country.getAllCountries();

                            if(countries != null && countries.size()>0){
                                for (int i=0;i<countries.size();i++){
                                    if(countries.get(i).getName().equalsIgnoreCase(response.body().getCountry())){

                                        ivFlag.setImageDrawable(mContext.getDrawable(countries.get(i).getFlag()));
                                        tvCountryCode.setText(countries.get(i).getDialCode());

                                       // Bitmap bm = BitmapFactory.decodeResource(getResources(), ivFlag.);
                                        Bitmap bm=((BitmapDrawable)ivFlag.getDrawable()).getBitmap();
                                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                        bm.compress(Bitmap.CompressFormat.PNG, 100, baos); //bm is the bitmap object
                                        byte[] b = baos.toByteArray();
                                        String img_flag = Base64.encodeToString(b, Base64.DEFAULT);

                                        Preferences.save(mContext, Preferences.COUNTRY_FLAG,img_flag);
                                        Preferences.save(mContext, Preferences.COUNTRY_CODE,countries.get(i).getDialCode());

                                    }
                                }
                            }

                        }
                    }

                    @Override
                    public void onFailure(Call<IPCountryCheckModel> call, Throwable t) {

                    }
                });
            } catch (Exception e) {

            }
        }
    }


    private void init(){
        tvToolbarTitle =  findViewById(R.id.tvToolbarTitle);

        tvError =  findViewById(R.id.tvError);
        tv_we_will_send_sms =  findViewById(R.id.tv_we_will_send_sms);
        rlPhone =  findViewById(R.id.rlPhone);
        btnPhoneLogin =  findViewById(R.id.btnPhoneLogin);
        txt_continue =  findViewById(R.id.txt_continue);
        pdLoading_view =  findViewById(R.id.pdLoading_view);
        editTextPhoneNumber =   findViewById(R.id.editTextPhoneNumberNew);
        editTextPhoneNumber.requestFocus();
        tvCountryCode = (TextView) findViewById(R.id.tvCountryCode);
        rlCountryCode = (LinearLayout) findViewById(R.id.rlCountryCode);
        ivFlag = (ImageView) findViewById(R.id.iv_flag);
        iv_cancel = (ImageView) findViewById(R.id.iv_cancel);
        pdLoading =   findViewById(R.id.pdLoading);
        imageViewBack = findViewById(R.id.rr_backView);

        if(!Preferences.get(mContext,Preferences.USER_MOBILE).equals("")){
            editTextPhoneNumber.setText(""+Preferences.get(mContext,Preferences.USER_MOBILE));
            editTextPhoneNumber.setSelection(editTextPhoneNumber.getText().length());
        }

        imageViewBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });


        iv_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                editTextPhoneNumber.getText().clear();
                iv_cancel.setVisibility(View.GONE);

            }
        });

        if (getIntent()!=null){
              fromScreen = getIntent().getStringExtra("From");
              if (fromScreen!=null){
                  if (fromScreen.equalsIgnoreCase(mContext.getString(R.string.send_credits))){
                      tvToolbarTitle.setText(fromScreen);
                      tv_we_will_send_sms.setText("");
                      editTextPhoneNumber.setText("");

                  }else if (fromScreen.equalsIgnoreCase(mContext.getString(R.string.request_credits))){
                      tvToolbarTitle.setText(fromScreen);
                      tv_we_will_send_sms.setText("");
                      editTextPhoneNumber.setText("");
                  }else{
                      tvToolbarTitle.setText(mContext.getString(R.string.enter_your_number));
                  }
              }else{
                  tvToolbarTitle.setText(mContext.getString(R.string.enter_your_number));
              }
        }else {
            tvToolbarTitle.setText(mContext.getString(R.string.enter_your_number));
        }





        editTextPhoneNumber.addTextChangedListener(new PhoneNumberFormattingTextWatcher() {

            private boolean backspacingFlag = false;
            //we need to block the :afterTextChanges method to be called again after we just replaced the EditText text
            private boolean editedFlag = false;
            //we need to mark the cursor position and restore it after the edition
            private int cursorComplement;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                //we store the cursor local relative to the end of the string in the EditText before the edition
                cursorComplement = s.length()-editTextPhoneNumber.getSelectionStart();
                //we check if the user ir inputing or erasing a character
                if (count > after) {
                    backspacingFlag = true;
                } else {
                    backspacingFlag = false;
                }

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {


                String string = s.toString();
                //what matters are the phone digits beneath the mask, so we always work with a raw string with only digits
                String phone = string.replaceAll("[^\\d]", "");

                //if the text was just edited, :afterTextChanged is called another time... so we need to verify the flag of edition
                //if the flag is false, this is a original user-typed entry. so we go on and do some magic
                if (!editedFlag) {

                    //we start verifying the worst case, many characters mask need to be added
                    //example: 999999999 <- 6+ digits already typed
                    // masked: (999) 999-999
                    if (phone.length() >= 6 && !backspacingFlag) {
                        //we will edit. next call on this textWatcher will be ignored
                        editedFlag = true;
                        //here is the core. we substring the raw digits and add the mask as convenient
                        String ans = "(" + phone.substring(0, 3) + ") " + phone.substring(3,6) + "-" + phone.substring(6);
                        editTextPhoneNumber.setText(ans);
                        //we deliver the cursor to its original position relative to the end of the string
                        editTextPhoneNumber.setSelection(editTextPhoneNumber.getText().length()-cursorComplement);

                        //we end at the most simple case, when just one character mask is needed
                        //example: 99999 <- 3+ digits already typed
                        // masked: (999) 99
                    } else if (phone.length() >= 3 && !backspacingFlag) {
                        editedFlag = true;
                        String ans = "(" +phone.substring(0, 3) + ") " + phone.substring(3);
                        editTextPhoneNumber.setText(ans);
                        editTextPhoneNumber.setSelection(editTextPhoneNumber.getText().length()-cursorComplement);
                    }
                    // We just edited the field, ignoring this cicle of the watcher and getting ready for the next
                } else {
                    editedFlag = false;
                }



                if(s.toString().length()>1){
                    tvError.setVisibility(View.GONE);
                    rlPhone.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color) );
                }


                if (s.length()>0){
                    iv_cancel.setVisibility(View.VISIBLE);
                }else{
                    iv_cancel.setVisibility(View.GONE);
                }





            }
        });

    }
    private void clickEvent(){

        rlCountryCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // countryPicker.showDialog(getSupportFragmentManager());

                Intent intent = new Intent(LoginMobileActivity.this, SelectCountryActivity.class);
                startActivityForResult(intent,100);
            }
        });


        btnPhoneLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               /* Intent i = new Intent(LoginMobileActivity.this, OTPConfirmScreen.class);
                startActivity(i);*/


                Utils.hideSoftKeyboard(LoginMobileActivity.this, editTextPhoneNumber);
                //   String phoneNumber = editTextPhoneNumber.getText().toString().trim();

                String mobNumber  = editTextPhoneNumber.getText().toString();
                String phoneNumber  =  mobNumber.replaceAll("[^0-9]", "");

                if(TextUtils.isEmpty(getCountryCodeSelected())){
                    Toast.makeText(LoginMobileActivity.this, getString(R.string.please_select_country_code), Toast.LENGTH_SHORT).show();

                }
                if ("".equalsIgnoreCase(phoneNumber)) {
                    editTextPhoneNumber.requestFocus();
                    tvError.setVisibility(View.VISIBLE);
                    rlPhone.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color_red) );
                } else if (phoneNumber.length()>10) {
                    editTextPhoneNumber.requestFocus();
                    tvError.setVisibility(View.VISIBLE);
                    rlPhone.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color_red) );
                }
                else if (phoneNumber.length()<9) {
                    editTextPhoneNumber.requestFocus();
                    tvError.setVisibility(View.VISIBLE);
                    rlPhone.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color_red) );
                }
                else{
                    boolean onlyDigits = Utils.checkIfOnlyDigits(phoneNumber);
                    if (onlyDigits) {

                        phoneNumber = Utils.retrievePhoneNumberTenChars(phoneNumber, getCountryCodeSelected());
                        if (!Utils.validPhoneNumber(phoneNumber)) {
                            editTextPhoneNumber.requestFocus();
                            // editTextPhoneNumber.setError(getResources().getString(R.string.invalid_phone_error));
                        } else {
                            String  phoneNumberOnly = phoneNumber;
                            if (phoneNumber.length() > 0 && phoneNumber.charAt(0) == '0') {
                                // Remove the first character
                                phoneNumber = phoneNumber.substring(1);
                            }
                            phoneNumber = getCountryCodeSelected() + phoneNumber;


                            if (fromScreen!=null){
                                if (fromScreen.equalsIgnoreCase(mContext.getString(R.string.send_credits))){
                                    Preferences.save(mContext, Preferences.CreditUserName, phoneNumber);
                                    Preferences.save(mContext, Preferences.CreditUserNumber, phoneNumber);
                                    finish();

                                }else if (fromScreen.equalsIgnoreCase(mContext.getString(R.string.request_credits))){
                                    Preferences.save(mContext, Preferences.CreditUserName, phoneNumber);
                                    Preferences.save(mContext, Preferences.CreditUserNumber, phoneNumber);
                                    finish();
                                } else  {

                                    apiGenerateLoginOtp(LoginMobileActivity.this, phoneNumber, getCountryCodeSelected(),phoneNumberOnly,mobNumber);

                                }
                            }else{
                                apiGenerateLoginOtp(LoginMobileActivity.this, phoneNumber, getCountryCodeSelected(),phoneNumberOnly,mobNumber);
                            }




                        }


                    }
                }
            }


        });
    }
    private String getCountryCodeSelected(){
        return tvCountryCode.getText().toString();
    }


    private void apiGenerateLoginOtp(LoginMobileActivity loginMobileActivity, String phoneNumber, String countryCodeSelected,String phoneNumberOnly,String mobNumber) {
        if(MyApplication.getInstance().isOnline()){

            try {
                // DialogPopup.showLoadingDialog(loginMobileActivity, getString(R.string.loading));
                HashMap<String, String> params = new HashMap<>();
                //  pdLoading.setVisibility(View.VISIBLE);

                pdLoading_view.setVisibility(View.VISIBLE);
                txt_continue.setVisibility(View.GONE);
                btnPhoneLogin.setClickable(false);



                String lat =  Preferences.get(this, Preferences.KEY_LATITUDE);
                String longt =   Preferences.get(this, Preferences.KEY_LONGITUDE);

                params.put("phone_no", phoneNumber);
                params.put(Constants.KEY_COUNTRY_CODE, countryCodeSelected);
                params.put("device_name", MyApplication.getInstance().deviceName());
                params.put("os_version", MyApplication.getInstance().osVersion());
                params.put("country", MyApplication.getInstance().country());
                params.put("latitude", "" +lat);
                params.put("longitude", "" +longt);
                params.put("login_type", "0");
                new HomeUtil().putDefaultParams(params);


                Log.i("SplashNewActivity", "generateLoginOtp param=" + new JSONObject(params));
                Call<LoginResponse> resultCall = apiInterface.generateLoginOtp(params);
                resultCall.enqueue(new Callback<LoginResponse>() {
                    @Override
                    public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                        //pdLoading.setVisibility(View.GONE);

                        if (response.code() == 500 || response.code() == 502) {
                            somethingWentWrongDialog();
                        }else{

                            if (ApiResponseFlags.ACTION_COMPLETE.getOrdinal() == response.body().getFlag()) {
                                Intent intent = new Intent(LoginMobileActivity.this, OTPConfirmScreen.class);
                                intent.putExtra("signup_by", "email");
                                intent.putExtra("email", phoneNumber);
                                intent.putExtra("phoneOnly", phoneNumberOnly);
                                intent.putExtra(Constants.KEY_COUNTRY_CODE, countryCodeSelected);
                                intent.putExtra("show_timer", 1);
                                intent.putExtra("otp_length", String.valueOf(4));
                                intent.putExtra("mobNumber", mobNumber);
                                startActivity(intent);
                                Preferences.save(mContext, Preferences.USER_MOBILE, ""+mobNumber);

                            }
                            else if(response.body().getFlag()==ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                                somethingWentWrongDialog();
                            }
                            else{
                                editTextPhoneNumber.requestFocus();
                                editTextPhoneNumber.setError(getResources().getString(R.string.invalid_phone_error));

                                pdLoading_view.setVisibility(View.GONE);
                                txt_continue.setVisibility(View.VISIBLE);
                                btnPhoneLogin.setClickable(true);

                            }
                        }
                    }
                    @Override
                    public void onFailure(Call<LoginResponse> call, Throwable t) {
                        t.printStackTrace();
                        pdLoading.setVisibility(View.GONE);
                        Toast.makeText(loginMobileActivity,  loginMobileActivity.getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();


                        pdLoading_view.setVisibility(View.GONE);
                        txt_continue.setVisibility(View.VISIBLE);
                        btnPhoneLogin.setClickable(true);
                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
                pdLoading_view.setVisibility(View.GONE);
                txt_continue.setVisibility(View.VISIBLE);
                btnPhoneLogin.setClickable(true);
            }
        }
    }

    @Override
    public void onSelectCountry(Country country) {
        tvCountryCode.setText(country.getDialCode());
        ivFlag.setImageResource(country.getFlag());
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
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case ALL_PERMISSIONS_RESULT:
                for (Object perms : permissionsToRequest) {
                    if (!hasPermission((String) perms)) {
                        permissionsRejected.add(perms);
                    }
                }

                if (permissionsRejected.size() > 0) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        if (shouldShowRequestPermissionRationale((String) permissionsRejected.get(0))) {
                            showMessageOKCancel("These permissions are mandatory for the application. Please allow access.",
                                    new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                                requestPermissions((String[]) permissionsRejected.toArray(new String[permissionsRejected.size()]), ALL_PERMISSIONS_RESULT);
                                            }
                                        }
                                    });
                            return;
                        }
                    }
                }else{
                    fetchCurrentLatLong();
                }

                break;
        }
    }

    private void showMessageOKCancel(String message, DialogInterface.OnClickListener okListener) {
        new AlertDialog.Builder(mContext)
                .setMessage(message)
                .setPositiveButton("OK", okListener)
                .setNegativeButton("Cancel", null)
                .create()
                .show();
    }

    public void fetchCurrentLatLong() {

        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            displayLocationSettingsRequest(this);
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {

                SingleShotLocationProvider.requestSingleUpdate(mContext,
                        new SingleShotLocationProvider.LocationCallback() {
                            @Override public void onNewLocationAvailable(SingleShotLocationProvider.GPSCoordinates location) {
                                Log.d("Location", "my location is " + location.toString());
                                handleLocation(location);
                            }
                        });
            }
            // execute when Gps_provider is enable
            else if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {

                SingleShotLocationProvider.requestSingleUpdate(mContext,
                        new SingleShotLocationProvider.LocationCallback() {
                            @Override public void onNewLocationAvailable(SingleShotLocationProvider.GPSCoordinates location) {
                                Log.d("Location", "my location is " + location.toString());
                                handleLocation(location);
                            }
                        });

            }  else {
                Toast.makeText(this, "Please enable GPS for better result", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void displayLocationSettingsRequest(Context context) {
        GoogleApiClient googleApiClient = new GoogleApiClient.Builder(context)
                .addApi(LocationServices.API).build();
        googleApiClient.connect();
        LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(10000);
        locationRequest.setFastestInterval(10000 / 2);
        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder().addLocationRequest(locationRequest);
        builder.setAlwaysShow(true);
        PendingResult<LocationSettingsResult> result = LocationServices.SettingsApi.checkLocationSettings(googleApiClient, builder.build());
        result.setResultCallback(new ResultCallback<LocationSettingsResult>() {
            @Override
            public void onResult(LocationSettingsResult result) {
                final Status status = result.getStatus();
                switch (status.getStatusCode()) {
                    case LocationSettingsStatusCodes.SUCCESS:
                        Log.i("SHUBHAM", "All location settings are satisfied.");
                        break;
                    case LocationSettingsStatusCodes.RESOLUTION_REQUIRED:
                        Log.i("SHUBHAM", "Location settings are not satisfied. Show the user a dialog to upgrade location settings ");
                        try {
                            // Show the dialog by calling startResolutionForResult(), and check the result
                            // in onActivityResult().
                            status.startResolutionForResult(LoginMobileActivity.this, 101);
                        } catch (IntentSender.SendIntentException e) {
                            Log.i("SHUBHAM", "PendingIntent unable to execute request.");
                        }
                        break;
                    case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:
                        Log.i("SHUBHAM", "Location settings are inadequate, and cannot be fixed here. Dialog not created.");
                        break;
                }
            }
        });
    }

    private void handleLocation(SingleShotLocationProvider.GPSCoordinates  location){
        Log.e("--","lll"+location.latitude);
        if (location != null) {
            Preferences.save(this, Preferences.KEY_LATITUDE, String.valueOf(location.latitude));
            Preferences.save(this, Preferences.KEY_LONGITUDE, String.valueOf(location.longitude));

        }else{
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            fetchCurrentLatLong();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == 101){
            fetchCurrentLatLong();
        }

        if(requestCode == 100){
            if (data!=null){
                String returnValue = data.getStringExtra("countryCode");
                int  flag = data.getIntExtra("flag",0);
                ivFlag.setImageResource(flag);
                tvCountryCode.setText(returnValue);
                getCountryCodeSelected();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        pdLoading_view.setVisibility(View.GONE);
        txt_continue.setVisibility(View.VISIBLE);
        btnPhoneLogin.setClickable(true);
    }
}