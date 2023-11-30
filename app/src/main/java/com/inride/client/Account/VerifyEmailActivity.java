package com.inride.client.Account;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.IntentFilter;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;

import java.util.HashMap;

import com.inride.client.LocaleHelper;
import com.inride.client.Models.LogouResponse;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.Utils.Utils;
import com.inride.client.activity.BaseActivity;
import com.inride.client.common.Preferences;
import com.inride.client.receiver.MyReceiver;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VerifyEmailActivity extends BaseActivity {
    RelativeLayout imageViewBack;
    RelativeLayout llNoRegionFound;
    TextInputEditText et_Email;
    TextView tvWeSent,tvdontReceived,tc_sendAgain;
    LinearLayout ll_verifiedMail_View;
    TextView btn_verify;
    String CurrentMail="";
    private ApiInterface apiInterface;
    ProgressBar pdLoading;
    RelativeLayout relEmail;
    TextView tvToolbarTitle;

    ImageView imgCross;
    Context mContext = this;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_verify_email);
        mReciever = new MyReceiver(this);
        broadcastIntent();
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.your_email));

        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        pdLoading = (ProgressBar) findViewById(R.id.pdLoading);
        imageViewBack = findViewById(R.id.rr_backView);
        btn_verify = findViewById(R.id.btn_verify);
        et_Email = findViewById(R.id.et_Email);
        imgCross = findViewById(R.id.imgCross);
        relEmail = findViewById(R.id.relEmail);
        llNoRegionFound = findViewById(R.id.llNoRegionFound);

        tvWeSent = findViewById(R.id.tvWeSent);
        tvdontReceived = findViewById(R.id.tvdontReceived);
        tc_sendAgain = findViewById(R.id.tc_sendAgain);
        ll_verifiedMail_View = findViewById(R.id.ll_verifiedMail_View);
        String userEmail =  Preferences.get(this, Preferences.USER_EMAIL);

        imgCross.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                et_Email.setText("");
            }
        });
        if(!userEmail.equalsIgnoreCase("")) {
            et_Email.setText(userEmail);
            CurrentMail = userEmail;
            int as = Integer.parseInt(Preferences.get(this,Preferences.EmailVerify));
            if (as==1){
                tvWeSent.setVisibility(View.GONE);
                ll_verifiedMail_View.setVisibility(View.VISIBLE);
            }else{
                tvWeSent.setVisibility(View.VISIBLE);
                ll_verifiedMail_View.setVisibility(View.GONE);
            }
        }

        et_Email.requestFocus();

        et_Email.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(CurrentMail.equals(String.valueOf(s))) {

                    int as =   Integer.parseInt(Preferences.get(VerifyEmailActivity.this,Preferences.EmailVerify));
                    if (as==1){
                        ll_verifiedMail_View.setVisibility(View.VISIBLE);
                        btn_verify.setVisibility(View.GONE);
                        tvWeSent.setVisibility(View.GONE);
                    }
                    else{
                        ll_verifiedMail_View.setVisibility(View.GONE);
                        btn_verify.setVisibility(View.GONE);
                    }
                }
                else{
                    boolean isMail = isValidEmail(s.toString());
                    if (isMail){
                        ll_verifiedMail_View.setVisibility(View.GONE);
                        btn_verify.setVisibility(View.VISIBLE);
                        tvWeSent.setText(R.string.verify_email_message);
                        tvWeSent.setVisibility(View.VISIBLE);
                        tvdontReceived.setVisibility(View.GONE);
                        tc_sendAgain.setVisibility(View.GONE);
                        relEmail.setBackground(ContextCompat.getDrawable(VerifyEmailActivity.this, R.drawable.bg_edittext_border_color) );
                    }else{
                        ll_verifiedMail_View.setVisibility(View.GONE);
                        btn_verify.setVisibility(View.GONE);
                        tvWeSent.setText(R.string.please_enter_valid_email_id);
                        tvWeSent.setVisibility(View.VISIBLE);
                        tvdontReceived.setVisibility(View.GONE);
                        tc_sendAgain.setVisibility(View.GONE);
                        relEmail.setBackground(ContextCompat.getDrawable(VerifyEmailActivity.this, R.drawable.bg_edittext_border_color_red) );
                    }

                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                if(s.toString().equals("")){
                    imgCross.setVisibility(View.GONE);
                }else{
                    imgCross.setVisibility(View.VISIBLE);
                }

            }
        });
        ll_verifiedMail_View.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // sendVerifyEmail(VerifyEmailActivity.this);
            }
        });

        imageViewBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Utils.hideKeyboard(VerifyEmailActivity.this);
                onBackPressed();
            }
        });

        et_Email.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    // code to execute when EditText loses focus
                    relEmail.setBackground(ContextCompat.getDrawable(VerifyEmailActivity.this, R.drawable.bg_edittext_border_color) );
                }else {
                    relEmail.setBackground(ContextCompat.getDrawable(VerifyEmailActivity.this, R.drawable.bg_menu_item_color_f7_r) );

                }
            }
        });
        btn_verify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String mailID= et_Email.getText().toString();
                boolean isMail = isValidEmail(mailID);
                if (isMail){
                    sendVerifyEmail(VerifyEmailActivity.this,mailID,"0");
                    relEmail.setBackground(ContextCompat.getDrawable(VerifyEmailActivity.this, R.drawable.bg_edittext_border_color) );
                }else{
                    tvWeSent.setText(R.string.please_enter_valid_email_id);
                    tvdontReceived.setVisibility(View.GONE);
                    tc_sendAgain.setVisibility(View.GONE);
                    relEmail.setBackground(ContextCompat.getDrawable(VerifyEmailActivity.this, R.drawable.bg_edittext_border_color_red) );

                }
            }
        });  tc_sendAgain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String mailID= et_Email.getText().toString();
                boolean isMail = isValidEmail(mailID);
                if (isMail){
                    sendVerifyEmail(VerifyEmailActivity.this,mailID,"1");
                    relEmail.setBackground(ContextCompat.getDrawable(VerifyEmailActivity.this, R.drawable.bg_edittext_border_color) );
                }else{
                    tvWeSent.setText(R.string.please_enter_valid_email_id);
                    tvdontReceived.setVisibility(View.GONE);
                    tc_sendAgain.setVisibility(View.GONE);
                    relEmail.setBackground(ContextCompat.getDrawable(VerifyEmailActivity.this, R.drawable.bg_edittext_border_color_red) );

                }
            }
        });
    }
    public static boolean isValidEmail(CharSequence target) {
        return (!TextUtils.isEmpty(target) && Patterns.EMAIL_ADDRESS.matcher(target).matches());
    }
    public void sendVerifyEmail(final Activity activity, String mailID,String type) {

        if (MyApplication.getInstance().isOnline()) {
            try {
                String access_token =    Preferences.get(activity, Preferences.ACCESS_TOKEN);
                String locale = LocaleHelper.getLanguage(MyApplication.getInstance());
                pdLoading.setVisibility(View.VISIBLE);
                Utils.hideKeyboard(activity);
                HashMap<String, String> params = new HashMap<>();
                params.put("access_token", access_token);
                params.put("email", mailID);
                params.put("locale", locale);
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");
                //   Log.i("OTPparams", "" + new JSONObject(params));
                Call<LogouResponse> resultCall = apiInterface.sendVerifyEmail(params);
                resultCall.enqueue(new Callback<LogouResponse>() {
                    @Override
                    public void onResponse(Call<LogouResponse> call, Response<LogouResponse> response) {
                        pdLoading.setVisibility(View.GONE);
                        Gson gson = new Gson();
                        String successResponse = gson.toJson(response.body());
                        Log.i("Verifyparams", "" + successResponse);
                        if (response.isSuccessful()) {
                            tvWeSent.setText(R.string.verify_email_message_success);
                            tvWeSent.setVisibility(View.VISIBLE);
                            ll_verifiedMail_View.setVisibility(View.GONE);
                            btn_verify.setVisibility(View.GONE);
                            Preferences.save(VerifyEmailActivity.this, Preferences.EmailVerify,"0");

                            tvdontReceived.setVisibility(View.VISIBLE);
                            tc_sendAgain.setVisibility(View.VISIBLE);

                            if (type.equalsIgnoreCase("1")){
                                if (llNoRegionFound.getVisibility()!=View.VISIBLE){
                                    llNoRegionFound.setVisibility(View.VISIBLE);
                                    llNoRegionFound.postDelayed(new Runnable() {
                                        public void run() {
                                            llNoRegionFound.setVisibility(View.GONE);
                                        }
                                    }, 3000);

                                }
                            }

                        }else{
                            Toast.makeText(activity,  "Error while we sent the email", Toast.LENGTH_SHORT).show();

                        }
                    }
                    @Override
                    public void onFailure(Call<LogouResponse> call, Throwable t) {
                        pdLoading.setVisibility(View.GONE);
                        Toast.makeText(activity, getString(R.string.we_are_unable_to_process_your_request), Toast.LENGTH_SHORT).show();

                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(activity, "Exception", Toast.LENGTH_SHORT).show();

            }
        }

    }

}