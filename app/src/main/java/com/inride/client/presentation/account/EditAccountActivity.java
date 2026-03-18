package com.inride.client.presentation.account;
import android.Manifest;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Rect;
import android.media.MediaScannerConnection;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.canhub.cropper.CropImageContract;
import com.canhub.cropper.CropImageContractOptions;
import com.canhub.cropper.CropImageOptions;
import com.canhub.cropper.CropImageView;
import com.google.android.material.textfield.TextInputEditText;
 import com.inride.client.BuildConfig;
import com.inride.client.core.util.LocaleHelper;
import com.inride.client.presentation.activity.SessionExpiredActivity;
import com.inride.client.presentation.activity.Signup.Gender;
import com.inride.client.presentation.activity.Signup.GenderDropdownAdapter;
import com.inride.client.core.network.retrofit.ApiResponseFlags;
import com.squareup.picasso.Picasso;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Objects;
import java.util.UUID;

import com.inride.client.core.util.HomeUtil;
import com.inride.client.domain.models.LogouResponse;
import com.inride.client.domain.models.verifyOTP.VerifyOTPResponse;
import com.inride.client.R;
import com.inride.client.core.util.MyApplication;
import com.inride.client.core.util.Utils;
import com.inride.client.core.base.BaseActivity;
import com.inride.client.core.common.Preferences;
import com.inride.client.core.receiver.MyReceiver;
import com.inride.client.core.network.retrofit.ApiClient;
import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.core.network.retrofit.Constants;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditAccountActivity extends BaseActivity  {
    TextView tvMsg,btnDone;
    ImageView img_ViewProfileImage;
    public static boolean updateMenuBar ;
    RelativeLayout rr_nameView;
    TextInputEditText it_userName,it_mobile;
    Context mContext = this;
    private ApiInterface apiInterface;
    ProgressBar pdLoading,pdLoadingDone;
    int selectedGenderValue = 0;
    ImageView imgCross;
    RelativeLayout rr_backView;
    Spinner spinnerGender;
    TextView tvToolbarTitle;
    private BroadcastReceiver mReciever = null;
    File mPhotoFile = null;
    Uri photoTakenUri;

    private static final String[] permissionsArray = {Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE};


    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }

    RelativeLayout rlGender;
    private int selectedGenderPosition = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_edit_account);
        mReciever = new MyReceiver(this);
        broadcastIntent();
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.edit_profile));
        btnDone = findViewById(R.id.btnDone);
        imgCross = findViewById(R.id.imgCross);
        rr_backView = findViewById(R.id.rr_backView);
        rr_nameView = findViewById(R.id.rr_nameView);
        tvMsg = findViewById(R.id.tvMsg);
        rlGender =   findViewById(R.id.rlGender);
        pdLoading = (ProgressBar) findViewById(R.id.pdLoading);
        pdLoadingDone = (ProgressBar) findViewById(R.id.pdLoadingDone);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        it_userName = (TextInputEditText) findViewById(R.id.it_userName);
        it_mobile = (TextInputEditText) findViewById(R.id.it_mobile);
        it_mobile.setText(Preferences.get(mContext,Preferences.USER_PHONE));
        spinnerGender =   findViewById(R.id.spinnerGender);
        img_ViewProfileImage = (ImageView) findViewById(R.id.img_ViewProfileImage);


       /* String[] genderAvailble = { getString(R.string.male),getString(R.string.female), getString(R.string.prefer_not_say)};
        ArrayAdapter ad  = new ArrayAdapter( mContext, android.R.layout.simple_spinner_item, genderAvailble);
        ad.setDropDownViewResource( android.R.layout.simple_spinner_dropdown_item);
        spinnerGender.setAdapter(ad);*/




        ArrayList<Gender> genders = new ArrayList<>();
        genders.add(new Gender(0, getString(R.string.select_gender)));
        genders.add(new Gender(1, getString(R.string.male)));
        genders.add(new Gender(2, getString(R.string.female)));
        genders.add(new Gender(3, getString(R.string.prefer_not_say)));
        ArrayAdapter<Gender> adapter = new GenderDropdownAdapter(this, R.layout.simple_spinner, genders, selectedGenderPosition);
        spinnerGender.setAdapter(adapter);

        selectedGenderPosition  =    Preferences.getInt(mContext, Preferences.KEY_GENDER);
        spinnerGender.setSelection(selectedGenderPosition,true);
        adapter.notifyDataSetChanged();


        spinnerGender.setOnTouchListener(new View.OnTouchListener(){

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                rlGender.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color) );

                return false;
            }

        });
        spinnerGender.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {


            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                selectedGenderPosition = i;
                rlGender.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color) );
                btnDone.setVisibility(View.VISIBLE);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {}
        });

        /*spinnerGender.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                selectedGenderValue = i+1;
                ((TextView) view).setTextColor(Color.BLACK);
                ((TextView) view).setText(genderAvailble[i]);
                btnDone.setVisibility(View.VISIBLE);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });*/


        imgCross.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                it_userName.setText("");
                imgCross.setVisibility(View.GONE);
            }
        });


//        it_gender.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                BottomSheetGenderDialog bottomSheetGenderDialog = BottomSheetGenderDialog.newInstance(EditAccountActivity.this,mContext, EditAccountActivity.this);
//                bottomSheetGenderDialog.setCancelable(true);
//                bottomSheetGenderDialog.show(getSupportFragmentManager(), "ModalBottomSheet");
//            }
//        });

        String userName =    Preferences.get(mContext, Preferences.USER_NAME);
        String userImage =    Preferences.get(mContext, Preferences.USER_IMAGE);
        String userEmail =    Preferences.get(mContext, Preferences.USER_EMAIL);


        if (!userName.equalsIgnoreCase("")){
            it_userName.setText(userName);
        }
        else{
            it_userName.setText("");
        }
        if (!userImage.equalsIgnoreCase("")){
            Picasso.get()
                    .load(userImage)
                    .error(R.drawable.ic_driver)
                    .placeholder(R.drawable.ic_driver)
                    .into(img_ViewProfileImage);
        }

        it_userName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence s, int i, int i1, int i2) {
                if(userName.equals(String.valueOf(s))) {
                    btnDone.setVisibility(View.GONE);
                }else{
                    btnDone.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                if(s.toString().equals("")){
                    imgCross.setVisibility(View.GONE);
                    rr_nameView.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color_red) );

                }else{
                    rr_nameView.setBackgroundDrawable(ContextCompat.getDrawable(EditAccountActivity.this, R.drawable.bg_edittext_border_color) );
                    imgCross.setVisibility(View.VISIBLE);
                }
            }
        });

        it_userName.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    imgCross.setVisibility(View.VISIBLE);
                    // code to execute when EditText loses focus
                    rr_nameView.setBackgroundDrawable(ContextCompat.getDrawable(EditAccountActivity.this, R.drawable.bg_edittext_border_color) );
                    rlGender.setBackgroundDrawable(ContextCompat.getDrawable(EditAccountActivity.this, R.drawable.bg_menu_item_color_f7_r) );
                }else {
                    imgCross.setVisibility(View.GONE);
                    rr_nameView.setBackgroundDrawable(ContextCompat.getDrawable(EditAccountActivity.this, R.drawable.bg_menu_item_color_f7_r) );
                }
            }
        });

        btnDone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(it_userName.getText().toString().equals("")){
                    rr_nameView.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color_red) );
                }
                if( spinnerGender.getSelectedItemPosition() == 0){
                    rlGender.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color_red) );
                    return;
                }
                else{
                    callApiUpdateUserInfo();
                }
            }
        });


        rr_backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Utils.hideKeyboard(EditAccountActivity.this);
                onBackPressed();
            }
        });
        img_ViewProfileImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int currentapiVersion = Build.VERSION.SDK_INT;
                // if current version is M or greater than M
                if(currentapiVersion >= Build.VERSION_CODES.TIRAMISU){
                    String[] permissionsArray = {Manifest.permission.CAMERA};

                    if (Utils.hasPermissions(mContext, permissionsArray)) {
                        callCropCamera();
                    } else {
                        ActivityCompat.requestPermissions(EditAccountActivity.this,
                                new String[]{Manifest.permission.CAMERA},
                                1010);
                    }
                }else{
                    if (Utils.hasPermissions(mContext, permissionsArray)) {
                        callCropCamera();
                    } else {
                        ActivityCompat.requestPermissions(EditAccountActivity.this,
                                permissionsArray,
                                1010);
                    }
                }
            }
        });
    }

    public void callCropCamera() {
        AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
        builder.setTitle(mContext.getString(R.string.lbl_set_profile_photo));

        // add a list
        String[] animals = {mContext.getString(R.string.lbl_take_camera_picture), mContext.getString(R.string.lbl_choose_from_gallery)};
        builder.setItems(animals, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                switch (which) {
                    case 0:
                        takePhoto();
                        break;
                    case 1:
                        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                        startForResultFromGallery.launch(intent);
                        break;
                }
            }
        });
        // create and show the alert dialog
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void takePhoto() {
        String uuid = UUID.randomUUID().toString();
        File outputDir = getCacheDir();
        try {
            mPhotoFile = File.createTempFile(uuid, ".jpg", outputDir);
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
        try {
            photoTakenUri = FileProvider.getUriForFile(Objects.requireNonNull(
                            getApplicationContext()),
                    BuildConfig.APPLICATION_ID + ".provider", mPhotoFile);
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return;
        }

        takeAPhoto.launch(photoTakenUri);
    }

    ActivityResultLauncher<Uri> takeAPhoto = registerForActivityResult(
            new ActivityResultContracts.TakePicture(), result ->
            {
                if (!result)
                    return;
                cropImageIntent(photoTakenUri);
            });

    private ActivityResultLauncher startForResultFromGallery = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
        @Override
        public void onActivityResult(ActivityResult result) {
            if (result.getResultCode() == Activity.RESULT_OK) {
                try {
                    if (result.getData() != null) {
                        Uri selectedImageUri = result.getData().getData();
                        cropImageIntent(selectedImageUri);
                    }
                } catch (Exception exception) {
                    Log.d("TAG", "" + exception.getLocalizedMessage());
                }
            }
        }
    });

    private void cropImageIntent(Uri selectedImageUri) {

        CropImageContractOptions options = new CropImageContractOptions(selectedImageUri, new CropImageOptions());
        cropImage.launch(options);
    }


    private final ActivityResultLauncher<CropImageContractOptions> cropImage =
            registerForActivityResult(new CropImageContract(), new ActivityResultCallback<CropImageView.CropResult>() {
                @Override
                public void onActivityResult(CropImageView.CropResult result) {
                    if (result.isSuccessful()) {
                        try {
                            Uri selectedImageUri = result.getUriContent();
                            Bitmap bitmap = BitmapFactory.decodeStream(getBaseContext().getContentResolver().openInputStream(selectedImageUri));
                            img_ViewProfileImage.setImageBitmap(bitmap);
                            saveImage(bitmap);
//                            HashMap<String, String> params = new HashMap<>();
//                            params.put("updated_user_image", ImageUtil.convert(bitmap));
//                            updateUserProfileImage(params);
                        } catch (FileNotFoundException e) {
                            e.printStackTrace();
                        }
                    }
                }
            });

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        rlGender.setBackgroundDrawable(ContextCompat.getDrawable(EditAccountActivity.this, R.drawable.bg_menu_item_color_f7_r) );

        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            View view = getCurrentFocus();
            if (view != null && view instanceof EditText) {
                Rect r = new Rect();
                view.getGlobalVisibleRect(r);
                int rawX = (int)ev.getRawX();
                int rawY = (int)ev.getRawY();
                if (!r.contains(rawX, rawY)) {
                    view.clearFocus();
                    hideKeyboard(view);
                }
            }

        }



        return super.dispatchTouchEvent(ev);
    }

    public void hideKeyboard(View view) {
        InputMethodManager inputMethodManager =(InputMethodManager)getSystemService(Activity.INPUT_METHOD_SERVICE);
        inputMethodManager.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }


    public String saveImage(Bitmap myBitmap) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        myBitmap.compress(Bitmap.CompressFormat.JPEG, 30, bytes);
        //   File wallpaperDirectory = new File(
        //           Environment.getExternalStorageDirectory() + IMAGE_DIRECTORY);
        File wallpaperDirectory = new File(mContext.getExternalFilesDir(null).getAbsolutePath());

        if (!wallpaperDirectory.exists()) {
            wallpaperDirectory.mkdirs();
        }

        try {
            File f = new File(wallpaperDirectory, Calendar.getInstance()
                    .getTimeInMillis() + ".jpg");
            f.createNewFile();
            FileOutputStream fo = new FileOutputStream(f);
            fo.write(bytes.toByteArray());
            MediaScannerConnection.scanFile(mContext,
                    new String[]{f.getPath()},
                    new String[]{"image/jpeg"}, null);
            fo.close();

            updateUserProfileImage(f);

            return f.getAbsolutePath();
        } catch (IOException e1) {
            e1.printStackTrace();
        }
        return "";
    }


    private void callApiUpdateUserInfo() {
        Utils.hideKeyboard(this);
        pdLoadingDone.setVisibility(View.VISIBLE);
        btnDone.setVisibility(View.GONE);
        if (MyApplication.getInstance().isOnline()) {
            try {
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

                HashMap<String, String> params = new HashMap<>();
                params.put("client_id", "EEBUOvQq7RRJBxJm");
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
                params.put("user_name", it_userName.getText().toString().trim());
                params.put("gender", selectedGenderPosition+"");

                new HomeUtil().putDefaultParams(params);
                Log.i("UddateUser-Prams", "" + new JSONObject(params));

                Call<VerifyOTPResponse> resultCall = apiInterface.callSignUpApi(params);
                resultCall.enqueue(new Callback<VerifyOTPResponse>() {
                    @Override
                    public void onResponse(Call<VerifyOTPResponse> call, Response<VerifyOTPResponse> response) {

                        pdLoadingDone.setVisibility(View.GONE);
                        btnDone.setVisibility(View.VISIBLE);

                        try {
                            if (response.body().getFlag() == 200) {
                                Preferences.save(mContext,Preferences.USER_NAME,it_userName.getText().toString().trim());
                                Preferences.saveInt(mContext,Preferences.KEY_GENDER, selectedGenderPosition);
                                finish();

                            }  else if(response.body().getFlag()== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    response.body().getFlag()==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                                com.inride.client.core.util.Utils.logoutUser(mContext, EditAccountActivity.this);

                            }
                            else if(response.body().getFlag()==ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){

                                somethingWentWrongDialog();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onFailure(Call<VerifyOTPResponse> call, Throwable t) {
                        pdLoadingDone.setVisibility(View.GONE);
                        btnDone.setVisibility(View.VISIBLE);
                        t.printStackTrace();
                        somethingWentWrongDialog();
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }






    private void updateUserProfileImage(File mFlie){
        HashMap<String, RequestBody> params = new HashMap<String, RequestBody>();
        RequestBody clientID = RequestBody.create(MediaType.parse("text/plain"), Constants.AUTOS_CLIENT_ID);


        params.put(Constants.KEY_CLIENT_ID,clientID);

        if (MyApplication.getInstance().isOnline()) {
            try {
                String access_token =    Preferences.get(mContext, Preferences.ACCESS_TOKEN);
                pdLoading.setVisibility(View.VISIBLE);
                String local = LocaleHelper.getLanguage(MyApplication.getInstance());
                Utils.hideKeyboard(EditAccountActivity.this);
                String operator_token = "249469694e7e17f335cf23e203dd64ba";

                RequestBody access_token_req = RequestBody.create(MediaType.parse("text/plain"), access_token);
                RequestBody local_req = RequestBody.create(MediaType.parse("text/plain"), local);
                RequestBody operator_token_req = RequestBody.create(MediaType.parse("text/plain"), operator_token);

                params.put("access_token", access_token_req);
                params.put("locale", local_req);
                params.put("operator_token", operator_token_req);

                RequestBody imgBody = RequestBody.create(MediaType.parse("updated_user_image/*"),mFlie);
                MultipartBody.Part part = MultipartBody.Part.createFormData("updated_user_image", mFlie.getName(), imgBody);


                //   Log.i("OTPparams", "" + new JSONObject(params));
                Call<LogouResponse> resultCall = apiInterface.updateUserProfile(params,part);
                resultCall.enqueue(new Callback<LogouResponse>() {
                    @Override
                    public void onResponse(Call<LogouResponse> call, Response<LogouResponse> response) {
                        pdLoading.setVisibility(View.GONE);


                        if( response.code() == 401){
                            com.inride.client.core.util.Utils.logoutUser(mContext, EditAccountActivity.this);
                        }else if( response.code() == 200){
                            int flag = response.body().getFlag();
                            if(flag== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                                com.inride.client.core.util.Utils.logoutUser(mContext, EditAccountActivity.this);

                            } else if(response.body().getFlag()==ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
                                somethingWentWrongDialog();
                            }else{
                                Toast.makeText(mContext, "Profile pic has been updated", Toast.LENGTH_SHORT).show();
                                finish();
                            }
                        }else{
                            somethingWentWrongDialog();
                        }
                    }
                    @Override
                    public void onFailure(Call<LogouResponse> call, Throwable t) {
                        pdLoading.setVisibility(View.GONE);
                        somethingWentWrongDialog();
                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(mContext, "Exception", Toast.LENGTH_SHORT).show();

            }
        }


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
}