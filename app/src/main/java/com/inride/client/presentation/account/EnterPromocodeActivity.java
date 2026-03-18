package com.inride.client.presentation.account;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import java.util.HashMap;

import com.google.android.material.textfield.TextInputEditText;
import com.inride.client.core.util.HomeUtil;
import com.inride.client.domain.models.PromocodeResponse;
import com.inride.client.R;
import com.inride.client.core.util.Utils;
import com.inride.client.core.base.BaseActivity;
import com.inride.client.core.common.Preferences;
import com.inride.client.core.receiver.MyReceiver;
import com.inride.client.core.network.retrofit.ApiClient;
import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.core.network.retrofit.ApiResponseFlags;
import com.inride.client.core.network.retrofit.Constants;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EnterPromocodeActivity extends BaseActivity {
    RelativeLayout imageViewBack;
   // EditText etPromocode;
    TextInputEditText etPromocode;
    TextView tvWeSent;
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
        setContentView(R.layout.activity_enter_code);
        mReciever = new MyReceiver(this);
        broadcastIntent();
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.promo_code));

        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        pdLoading = (ProgressBar) findViewById(R.id.pdLoading);
        imageViewBack = findViewById(R.id.rr_backView);
        btn_verify = findViewById(R.id.btn_verify);
        etPromocode = findViewById(R.id.etPromocode);
        imgCross = findViewById(R.id.imgCross);
        relEmail = findViewById(R.id.relEmail);

        tvWeSent = findViewById(R.id.tvWeSent);
        String userEmail =  Preferences.get(this, Preferences.USER_EMAIL);

        imgCross.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                etPromocode.setText("");
            }
        });

        etPromocode.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String promocode= etPromocode.getText().toString();
                if(promocode.equals("")){
                    tvWeSent.setText(R.string.please_enter_code);
                    tvWeSent.setTextColor(Color.parseColor("#E00000"));

                    relEmail.setBackground(ContextCompat.getDrawable(EnterPromocodeActivity.this, R.drawable.bg_edittext_border_color_red) );
                }else{
                    tvWeSent.setText(R.string.the_promocode_applied);
                    tvWeSent.setTextColor(Color.parseColor("#818391"));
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


        etPromocode.requestFocus();

        imageViewBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Utils.hideKeyboard(EnterPromocodeActivity.this);
                onBackPressed();
            }
        });

        etPromocode.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    // code to execute when EditText loses focus
                    relEmail.setBackground(ContextCompat.getDrawable(EnterPromocodeActivity.this, R.drawable.bg_edittext_border_color) );
                }else {
                    relEmail.setBackground(ContextCompat.getDrawable(EnterPromocodeActivity.this, R.drawable.bg_menu_item_color_f7_r) );

                }
            }
        });
        btn_verify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String promocode= etPromocode.getText().toString();
                if(promocode.equals("")){
                    tvWeSent.setText(R.string.please_enter_code);
                    tvWeSent.setTextColor(Color.parseColor("#E00000"));
                    relEmail.setBackground(ContextCompat.getDrawable(EnterPromocodeActivity.this, R.drawable.bg_edittext_border_color_red) );
                }else{
                    relEmail.setBackground(ContextCompat.getDrawable(EnterPromocodeActivity.this, R.drawable.bg_edittext_border_color) );
                    callEnterPromoCode(etPromocode);
                }
            }
        });
    }

    public void callEnterPromoCode(EditText promoCodeEdtText){
        HashMap hashMap=new HashMap();
        hashMap.put(Constants.KEY_ACCESS_TOKEN, Preferences.get(mContext,Preferences.ACCESS_TOKEN));
        hashMap.put("code", promoCodeEdtText.getText().toString());
        new HomeUtil().putDefaultParams(hashMap);

        Call<PromocodeResponse> call=apiInterface.enterCode(hashMap);
        call.enqueue(new Callback<PromocodeResponse>() {
            @Override
            public void onResponse(Call<PromocodeResponse> call, Response<PromocodeResponse> response) {

                int flag = response.body().getFlag();
                if(flag== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                        flag==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){

                    com.inride.client.core.util.Utils.logoutUser(mContext, EnterPromocodeActivity.this);
                }else{
                    Log.d("promoresponse",response.message());

                    if (response.body().getMessage().equals("referrals.code_unvalid")){
                        tvWeSent.setText("Invalid Promo code");
                        tvWeSent.setTextColor(Color.parseColor("#E00000"));
                        relEmail.setBackground(ContextCompat.getDrawable(EnterPromocodeActivity.this, R.drawable.bg_edittext_border_color_red) );

                    }else{
                        tvWeSent.setText(response.body().getMessage());
                        tvWeSent.setTextColor(Color.parseColor("#818391"));
                    }
                    Utils.hideKeyboard(EnterPromocodeActivity.this);
                }


            }

            @Override
            public void onFailure(Call<PromocodeResponse> call, Throwable t) {
                Log.d("promoresponse",t.getMessage());
                Toast.makeText(EnterPromocodeActivity.this, getString(R.string.some_error_occured), Toast.LENGTH_SHORT).show();
            }
        });
    }

}