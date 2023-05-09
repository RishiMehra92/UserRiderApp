package com.inride.android.activity.Signup;

import android.app.DatePickerDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;

import com.inride.android.HomeUtil;
import com.inride.android.Models.verifyOTP.VerifyOTPResponse;
import com.inride.android.R;
import com.inride.android.Utils.MyApplication;
import com.inride.android.Utils.Utils;
import com.inride.android.activity.BaseActivity;
import com.inride.android.common.Preferences;
import com.inride.android.receiver.MyReceiver;
import com.inride.android.retrofit.ApiClient;
import com.inride.android.retrofit.ApiInterface;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SignupActivity extends BaseActivity {
    EditText etOnboardingName,etOnboardingEmail,etReferralCode;
    Spinner spinnerGender;
    EditText etDOB;
    String DOB_DATE_FORMAT = "yyyy-MM-dd";
    private int selectedGenderPosition = 0;
    private Calendar calendar = Calendar.getInstance();
    public static final String AUTOS_CLIENT_ID = "EEBUOvQq7RRJBxJm";
    private ApiInterface apiInterface;
    ProgressBar pdLoading;
    ImageView imageViewBack;

    Context mContext = this;
    TextView tvToolbarTitle;
    Button bPromoSubmit;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.layout_splash_onboarding);
        mReciever = new MyReceiver(this);
        broadcastIntent();
        apiInterface = ApiClient.getClient().create(ApiInterface.class);

        calendar = Calendar.getInstance();
        init();
    }

    private void init(){
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.what_name));
        pdLoading = findViewById(R.id.pdLoading);
        bPromoSubmit = (Button) findViewById(R.id.bPromoSubmit);
        etOnboardingName = (EditText) findViewById(R.id.etOnboardingName);
        etOnboardingEmail = (EditText) findViewById(R.id.etOnboardingEmail);
        etReferralCode = (EditText) findViewById(R.id.etReferralCode);
        etDOB = (EditText) findViewById(R.id.etDOB);

        spinnerGender = findViewById(R.id.spinnerGender);
        imageViewBack = findViewById(R.id.imageViewBack);
        imageViewBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        ArrayList<Gender> genders = new ArrayList<>();
        genders.add(new Gender(0, getString(R.string.select_gender)));
        genders.add(new Gender(1, getString(R.string.male)));
        genders.add(new Gender(2, getString(R.string.female)));
        genders.add(new Gender(3, getString(R.string.prefer_not_say)));
        ArrayAdapter<Gender> adapter = new GenderDropdownAdapter(this, android.R.layout.simple_spinner_dropdown_item, genders, selectedGenderPosition);
        spinnerGender.setAdapter(adapter);

        spinnerGender.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                selectedGenderPosition = i;
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });


        etDOB.setOnClickListener(view -> openDatePicker());


        bPromoSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {

                    String first = etOnboardingName.getText().toString().trim();
//							String last = etOnboardingLastName.getText().toString().trim();
                    String email = etOnboardingEmail.getText().toString().trim();
                    if( TextUtils.isEmpty(first)){
                        Toast.makeText(SignupActivity.this, getString(R.string.please_enter_name), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if( TextUtils.isEmpty(email)){
                        Toast.makeText(SignupActivity.this, getString(R.string.please_enter_email), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String name = first /*+ " " + last*/;
                    name = name.trim();
                    String referralCode = etReferralCode.getText().toString().trim();
                    if(!TextUtils.isEmpty(email) && !Utils.isEmailValid(email)){
                        Toast.makeText(SignupActivity.this, getString(R.string.invalid_email_error), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if( spinnerGender.getSelectedItemPosition() == 0){
                        Toast.makeText(SignupActivity.this, getString(R.string.please_select_your_gender), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if( TextUtils.isEmpty(etDOB.getText().toString().trim())){
                        Toast.makeText(SignupActivity.this, getString(R.string.please_select_your_dob), Toast.LENGTH_SHORT).show();
                        return;
                    }


                    callApisignUp( name, email, referralCode);
                    Utils.hideSoftKeyboard(SignupActivity.this, etOnboardingName);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

    }


    private void openDatePicker(){
        DatePickerDialog.OnDateSetListener onDateSetListener = (datePicker, year, monthOfYear, dayOfMonth) -> {
            if(calendar != null){
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, monthOfYear);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                etDOB.setText(new SimpleDateFormat(DOB_DATE_FORMAT, Locale.ENGLISH).format(calendar.getTime()));
            }
        };

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, R.style.DatePickerDialogTheme, onDateSetListener,
                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.getDatePicker().setMaxDate(calendar.getTimeInMillis());
        datePickerDialog.getDatePicker().setMinDate((long) (System.currentTimeMillis() - (3.154e+12)));
        datePickerDialog.show();

    }

    private void callApisignUp(final String updatedName, final String updatedEmail,
                               final String referralCode) {
        if(MyApplication.getInstance().isOnline()){

            pdLoading.setVisibility(View.VISIBLE);
            bPromoSubmit.setVisibility(View.GONE);

            try {
                // DialogPopup.showLoadingDialog(loginMobileActivity, getString(R.string.loading));
                HashMap<String, String> params = new HashMap<>();

                params.put("client_id", AUTOS_CLIENT_ID);
                params.put("access_token", Preferences.get(SignupActivity.this,Preferences.ACCESS_TOKEN));
                params.put("is_access_token_new", "1");
                params.put("signup_onboarding", "1");
                if(!TextUtils.isEmpty(updatedName)) {
                    params.put("updated_user_name", updatedName);
                }
                if(!TextUtils.isEmpty(updatedEmail)) {
                    params.put("updated_user_email", updatedEmail);
                }
                if(!TextUtils.isEmpty(referralCode)) {
                    params.put("referral_code", referralCode);
                }
                if(spinnerGender.getSelectedItemPosition() > 0){
                    params.put("gender", String.valueOf(((Gender)spinnerGender.getSelectedItem()).getType()));
                }
                if(!TextUtils.isEmpty(etDOB.getText().toString().trim())){
                    params.put("date_of_birth", etDOB.getText().toString().trim());
                }



                new HomeUtil().putDefaultParams(params);
                Log.i("Shubham", "check_profile_signup : SplashNewActivity params = " + params.toString());


                Log.i("SplashNewActivity", "generateLoginOtp param=" + new JSONObject(params));
                Call<VerifyOTPResponse> resultCall = apiInterface.callSignUpApi(params);
                resultCall.enqueue(new Callback<VerifyOTPResponse>() {
                    @Override
                    public void onResponse(Call<VerifyOTPResponse> call, Response<VerifyOTPResponse> response) {
                        pdLoading.setVisibility(View.GONE);
                        bPromoSubmit.setVisibility(View.VISIBLE);



                    }
                    @Override
                    public void onFailure(Call<VerifyOTPResponse> call, Throwable t) {
                        pdLoading.setVisibility(View.GONE);
                        bPromoSubmit.setVisibility(View.VISIBLE);
                        Toast.makeText(mContext,  getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        } else
        {
            pdLoading.setVisibility(View.GONE);
            bPromoSubmit.setVisibility(View.VISIBLE);
        }
    }




}