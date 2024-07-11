package com.inride.client.Wallet;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.BitmapFactory;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.telephony.PhoneNumberFormattingTextWatcher;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.content.ContextCompat;

import com.google.gson.JsonObject;
import com.inride.client.HomeUtil;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.activity.BaseActivity;
import com.inride.client.common.Preferences;
import com.inride.client.common.Utils;
import com.inride.client.retrofit.ApiClient;
import com.inride.client.retrofit.ApiInterface;
import com.inride.client.retrofit.ApiResponseFlags;

import org.json.JSONObject;

import java.util.HashMap;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SendCreditActivity extends BaseActivity {

    RelativeLayout rr_backView;
    Context mContext = this;
    private ApiInterface apiInterface;
    ProgressBar pdLoading;
    TextView tvToolbarTitle,buttonRecharge,txt_currency;
    EditText et_AmountAdd;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    @Override
    protected void onResume() {
        super.onResume();
        //HomeActivity.checkForAccessTokenChange(this);
    }

    RelativeLayout rlPhone;
    AppCompatTextView  tvErrorEnterAmount;
    ScrollView scrollviewPay;
    int minRecharge = 0;
    RelativeLayout rr_next,rr_addNotes,rr_viewNotes;
EditText et_Notes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.recharge_send_credit_layout);
        broadcastIntent();
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        scrollviewPay =   findViewById(R.id.scrollviewPay);
        tvToolbarTitle.setText("Send Credits");
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        rr_backView =  findViewById(R.id.rr_backView);
        buttonRecharge =  findViewById(R.id.buttonRecharge);
        et_AmountAdd =  findViewById(R.id.et_payAmount);
        txt_currency =  findViewById(R.id.txt_currency);
        tvErrorEnterAmount =  findViewById(R.id.tvErrorEnterAmount);
        rr_next =  findViewById(R.id.rr_next);
        rr_addNotes =  findViewById(R.id.rr_addNotes);
        rr_viewNotes =  findViewById(R.id.rr_viewNotes);
        et_Notes =  findViewById(R.id.et_Notes);
        pdLoading = (ProgressBar) findViewById(R.id.pdLoading);
        minRecharge =   1;
        rlPhone=findViewById(R.id.rlPhone);


        rr_backView.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                finish();
            }
        });

        et_AmountAdd.requestFocus();
        txt_currency.setText(Preferences.get(mContext,Preferences.CURRENCY));

        init();
        rr_addNotes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent in = new Intent(SendCreditActivity.this, AddNotesActivity.class);
                startActivityForResult(in, 101);
            }
        }); rr_viewNotes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent in = new Intent(SendCreditActivity.this, AddNotesActivity.class);
                startActivityForResult(in, 101);
            }
        });


    }

    private void init(){

        et_AmountAdd.addTextChangedListener(new TextWatcher() {

            @Override
            public void afterTextChanged(Editable s) {}

            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                if(s.length() >0){
                    int value = Integer.parseInt(s.toString());
                    if (value < minRecharge) {
                        rr_next.setClickable(false);
                        rr_next.setEnabled(false);
                        rr_next.setBackgroundResource(R.drawable.button_light_capsule);
                        tvErrorEnterAmount.setVisibility(View.VISIBLE);
                        tvErrorEnterAmount.setText("Invalid Amount ,Please enter an amount equal to or above the minimum recharge value of "+ minRecharge +" "+Preferences.get(mContext,Preferences.CURRENCY)+".");
                    }else{
                        rr_next.setClickable(true);
                        rr_next.setEnabled(true);
                        rr_next.setBackgroundResource(R.drawable.button_capsule);
                        tvErrorEnterAmount.setVisibility(View.INVISIBLE);
                    }
                }else{
                    rr_next.setClickable(false);
                    rr_next.setEnabled(false);
                    rr_next.setBackgroundResource(R.drawable.button_light_capsule);
                    tvErrorEnterAmount.setVisibility(View.INVISIBLE);
                }
            }
        });


        rr_next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 101) {
            if (data!=null){
                String result=data.getStringExtra("result");
                if (result!=null){
                    if (!result.equalsIgnoreCase("")){
                        Toast.makeText(mContext, ""+result, Toast.LENGTH_SHORT).show();
                        rr_addNotes.setVisibility(View.GONE);
                        rr_viewNotes.setVisibility(View.VISIBLE);
                        et_Notes.setText(result);
                    }
                }
            }else {

            }
        }
    }



    public void performBackPressed() {
        finish();
        overridePendingTransition(R.anim.left_in, R.anim.left_out);
    }
    public   void hideKeyboard(Activity activity){
        View view = activity.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        performBackPressed();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

}
