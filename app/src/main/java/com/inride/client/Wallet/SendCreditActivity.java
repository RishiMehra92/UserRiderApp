package com.inride.client.Wallet;

import android.app.Activity;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.BitmapFactory;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.telephony.PhoneNumberFormattingTextWatcher;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.content.ContextCompat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.inride.client.HomeUtil;
import com.inride.client.Models.settingModel.SettingResponse;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.Wallet.CheckUserM.UserCheckResponse;
import com.inride.client.activity.BaseActivity;
import com.inride.client.presentation.home.HomeActivity;
import com.inride.client.adapters.MenuListAdapter;
import com.inride.client.common.Preferences;
import com.inride.client.common.Utils;
import com.inride.client.presentation.wallet.AddNotesActivityNew;
import com.inride.client.presentation.wallet.MoneyTransferSuccessActivityNew;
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
    LinearLayout rr_second;

    String contactName = "";
    String mobileNumber = "";
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    @Override
    protected void onResume() {
        super.onResume();
        //HomeActivity.checkForAccessTokenChange(this);

        contactName =  Preferences.get(mContext, Preferences.CreditUserName);
        mobileNumber = Preferences.get(mContext, Preferences.CreditUserNumber);

        if (!contactName.equalsIgnoreCase("")){
            isContactSelect = true;
            rr_second.setVisibility(View.VISIBLE);
            txtContact.setText(contactName);


            if (fromScreeen.equalsIgnoreCase(mContext.getString(R.string.send_credits))){
                buttonRecharge.setText(R.string.send_credit);
            }else if (fromScreeen.equalsIgnoreCase(mContext.getString(R.string.request_credits))){
                buttonRecharge.setText(mContext.getString(R.string.send_request));
            }

        }


    }

    RelativeLayout rlPhone;
    AppCompatTextView  tvErrorEnterAmount;
    ScrollView scrollviewPay;
    int minRecharge = 0;
    RelativeLayout rr_next,rr_addNotes,rr_viewNotes;
    TextView et_Notes;
    TextView noteText,txtContact,txtChangeContact;
    String fromScreeen = "";
    boolean isContactSelect = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.recharge_send_credit_layout);
        broadcastIntent();
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        scrollviewPay =   findViewById(R.id.scrollviewPay);

        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        rr_backView =  findViewById(R.id.rr_backView);
        buttonRecharge =  findViewById(R.id.buttonRecharge);
        et_AmountAdd =  findViewById(R.id.et_payAmount);
        txt_currency =  findViewById(R.id.txt_currency);
        tvErrorEnterAmount =  findViewById(R.id.tvErrorEnterAmount);
        rr_next =  findViewById(R.id.rr_next);
        rr_second =  findViewById(R.id.rr_second);
        rr_addNotes =  findViewById(R.id.rr_addNotes);
        rr_viewNotes =  findViewById(R.id.rr_viewNotes);
        et_Notes =  findViewById(R.id.et_Notes);
        pdLoading = (ProgressBar) findViewById(R.id.pdLoading);
        minRecharge =   1;
        rlPhone=findViewById(R.id.rlPhone);
        noteText=findViewById(R.id.noteText);
        txtContact=findViewById(R.id.txtContact);
        txtChangeContact=findViewById(R.id.txtChangeContact);
        fromScreeen = getIntent().getStringExtra("From");
        tvToolbarTitle.setText(fromScreeen);
        rr_next.setClickable(false);
        rr_next.setEnabled(false);



        Preferences.save(mContext, Preferences.CreditUserName,"");
        Preferences.save(mContext, Preferences.CreditUserNumber, "");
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
                Intent in = new Intent(SendCreditActivity.this, AddNotesActivityNew.class);
                startActivityForResult(in, 101);
            }
        }); rr_viewNotes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent in = new Intent(SendCreditActivity.this, AddNotesActivityNew.class);
                in.putExtra("getData",et_Notes.getText().toString());
                startActivityForResult(in, 101);
            }
        });

        txtChangeContact.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent in = new Intent(SendCreditActivity.this, AccessContactActivity.class);
                in.putExtra("From",fromScreeen);
                startActivity(in);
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

                if (isContactSelect){
                    if (fromScreeen.equalsIgnoreCase(mContext.getString(R.string.send_credits))){

                        checkuserForSendCredit();

                    }else if (fromScreeen.equalsIgnoreCase(mContext.getString(R.string.request_credits))){
                        checkuserForSendCredit();

                    }
                }else{
                    Intent in = new Intent(SendCreditActivity.this, AccessContactActivity.class);
                    in.putExtra("From",fromScreeen);
                    startActivity(in);

                }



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
                        rr_addNotes.setVisibility(View.GONE);
                        rr_viewNotes.setVisibility(View.VISIBLE);
                        noteText.setVisibility(View.VISIBLE);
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



    public void checkuserForSendCredit(){
        if (MyApplication.getInstance().isOnline()) {
            try {
                String finalMobilenumber = mobileNumber.replace(" ", "");

                pdLoading.setVisibility(View.VISIBLE);
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                HashMap<String, String> params = new HashMap<>();
                params.put("access_token", Preferences.get(mContext,Preferences.ACCESS_TOKEN));
                params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE));
                params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE));
                params.put("amount", ""+et_AmountAdd.getText().toString());
                params.put("paymentNots", ""+et_Notes.getText().toString());
                params.put("phoneNumber", finalMobilenumber);
                new HomeUtil().putDefaultParams(params);
                Log.i("callGetSetting-params", "" + new JSONObject(params));

                Call<UserCheckResponse> resultCall = apiInterface.checkUser(params);
                resultCall.enqueue(new Callback<UserCheckResponse>() {
                    @Override
                    public void onResponse(Call<UserCheckResponse> call, Response<UserCheckResponse> response) {
                        try{

                            Gson g_son = new GsonBuilder().create();
                            String myJson = g_son.toJson(response.body());
                            Log.i("CheckUserResponse", ""+myJson);


                            if(response.body().getFlag() == 200){

                                if (fromScreeen.equalsIgnoreCase(mContext.getString(R.string.send_credits))){

                                    sendMoneyToFriend();

                                }else if (fromScreeen.equalsIgnoreCase(mContext.getString(R.string.request_credits))){
                                    requestForMoney();

                                }







                            } else if(response.body().getFlag() == 100){
                                pdLoading.setVisibility(View.GONE);
                                if (response!=null){
                                    showIssueWhileCredit(response.body().getMessage(),"0");
                                }


                            } else if (response.body().getFlag() == 103) {
                                pdLoading.setVisibility(View.GONE);
                                if (response!=null){
                                    showIssueWhileCredit(response.body().getMessage(),"1");
                                }
                                
                            } else  if(response.body().getFlag()== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    response.body().getFlag()==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
                                pdLoading.setVisibility(View.GONE);
                                com.inride.client.Utils.Utils.logoutUser(mContext, SendCreditActivity.this);
                            }
                            else if(response.body().getFlag()== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
                                pdLoading.setVisibility(View.GONE);
                                if (!isDialodShow()){

                                    somethingWentWrongDialog();
                                }
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                            pdLoading.setVisibility(View.GONE);
                        }
                    }
                    @Override
                    public void onFailure(Call<UserCheckResponse> call, Throwable t) {
                        t.printStackTrace();
                        pdLoading.setVisibility(View.GONE);
                        if (!isDialodShow()){
                            somethingWentWrongDialog();
                        }
                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
                pdLoading.setVisibility(View.GONE);
            }
        }

    }


    public void sendMoneyToFriend(){
        if (MyApplication.getInstance().isOnline()) {
            try {

                String finalMobilenumber = mobileNumber.replace(" ", "");


                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                HashMap<String, String> params = new HashMap<>();
                params.put("access_token", Preferences.get(mContext,Preferences.ACCESS_TOKEN));
                params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE));
                params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE));
                params.put("amount", ""+et_AmountAdd.getText().toString());
                params.put("paymentNots", ""+et_Notes.getText().toString());
                params.put("phoneNumber", finalMobilenumber);
                new HomeUtil().putDefaultParams(params);
                Log.i("callGetSetting-params", "" + new JSONObject(params));

                Call<UserCheckResponse> resultCall = apiInterface.sendMoney(params);
                resultCall.enqueue(new Callback<UserCheckResponse>() {
                    @Override
                    public void onResponse(Call<UserCheckResponse> call, Response<UserCheckResponse> response) {
                        try{

                            Gson g_son = new GsonBuilder().create();
                            String myJson = g_son.toJson(response.body());
                            Log.i("CheckUserResponse", ""+myJson);

                            pdLoading.setVisibility(View.GONE);
                            if(response.body().getFlag() == 200){

                                Intent in = new Intent(mContext, MoneyTransferSuccessActivityNew.class);
                                in.putExtra("From",fromScreeen);
                                startActivity(in);
                                finish();


                            } else if(response.body().getFlag() == 100){

                                if (response!=null){
                                    showIssueWhileCredit(response.body().getMessage(),"0");
                                }


                            } else if (response.body().getFlag() == 103) {

                                if (response!=null){
                                    showIssueWhileCredit(response.body().getMessage(),"0");
                                }

                            } else  if(response.body().getFlag()== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    response.body().getFlag()==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
                                com.inride.client.Utils.Utils.logoutUser(mContext, SendCreditActivity.this);
                            }
                            else if(response.body().getFlag()== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
                                if (!isDialodShow()){
                                    somethingWentWrongDialog();
                                }
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                            pdLoading.setVisibility(View.GONE);
                        }
                    }
                    @Override
                    public void onFailure(Call<UserCheckResponse> call, Throwable t) {
                        t.printStackTrace();
                        pdLoading.setVisibility(View.GONE);
                        if (!isDialodShow()){
                            somethingWentWrongDialog();
                        }
                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
                pdLoading.setVisibility(View.GONE);
            }
        }

    }


    public void requestForMoney(){
        if (MyApplication.getInstance().isOnline()) {
            try {



                String finalMobilenumber = mobileNumber.replace(" ", "");


                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
                HashMap<String, String> params = new HashMap<>();
                params.put("access_token", Preferences.get(mContext,Preferences.ACCESS_TOKEN));
                params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE));
                params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE));
                params.put("amount", ""+et_AmountAdd.getText().toString());
                params.put("paymentNots", ""+et_Notes.getText().toString());
                params.put("phoneNumber", finalMobilenumber);
                new HomeUtil().putDefaultParams(params);
                Log.i("callGetSetting-params", "" + new JSONObject(params));
                Call<UserCheckResponse> resultCall = apiInterface.requestMoney(params);
                resultCall.enqueue(new Callback<UserCheckResponse>() {
                    @Override
                    public void onResponse(Call<UserCheckResponse> call, Response<UserCheckResponse> response) {
                        try{

                            Gson g_son = new GsonBuilder().create();
                            String myJson = g_son.toJson(response.body());
                            Log.i("RequestCheckUserResponse", ""+myJson);

                            pdLoading.setVisibility(View.GONE);
                            if(response.body().getFlag() == 200){

                                Intent in = new Intent(mContext,MoneyTransferSuccessActivityNew.class);
                                in.putExtra("From",fromScreeen);
                                startActivity(in);
                                finish();


                            } else if(response.body().getFlag() == 100){

                                if (response!=null){
                                    showIssueWhileCredit(response.body().getMessage(),"0");
                                }


                            } else if (response.body().getFlag() == 103) {

                                if (response!=null){
                                    showIssueWhileCredit(response.body().getMessage(),"0");
                                }

                            } else  if(response.body().getFlag()== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    response.body().getFlag()==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
                                com.inride.client.Utils.Utils.logoutUser(mContext, SendCreditActivity.this);
                            }
                            else if(response.body().getFlag()== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
                                if (!isDialodShow()){
                                    somethingWentWrongDialog();
                                }
                            }
                        }catch (Exception e){
                            e.printStackTrace();
                            pdLoading.setVisibility(View.GONE);
                        }
                    }
                    @Override
                    public void onFailure(Call<UserCheckResponse> call, Throwable t) {
                        t.printStackTrace();
                        pdLoading.setVisibility(View.GONE);
                        if (!isDialodShow()){
                            somethingWentWrongDialog();
                        }
                    }
                });
            }
            catch (Exception e) {
                e.printStackTrace();
                pdLoading.setVisibility(View.GONE);
            }
        }

    }






    public void showIssueWhileCredit(String msg,String typeFlag) {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.setContentView(R.layout.dialog_issue);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        TextView tvHeading = dialog.findViewById(R.id.txtHeading11);
        TextView tvMsg = dialog.findViewById(R.id.tvMsg11);
        TextView btnOk = dialog.findViewById(R.id.btnOk);
        TextView btnSendinvite = dialog.findViewById(R.id.btnSendinvite);
        tvMsg.setText(msg);
        if (typeFlag.equalsIgnoreCase("1")){
            btnSendinvite.setVisibility(View.VISIBLE);
        }else{
            btnSendinvite.setVisibility(View.GONE);
        }
        btnOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        btnSendinvite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String message =  Preferences.get(mContext, Preferences.KEY_INVITE_MESSAGE);
                Intent sendIntent = new Intent();
                sendIntent.setAction(Intent.ACTION_SEND);
                sendIntent.putExtra(Intent.EXTRA_TEXT,
                        ""+ message);
                sendIntent.setType("text/plain");
                startActivity(sendIntent);


                dialog.dismiss();
            }
        });

        // Adjust dialog window size
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
        Window window = dialog.getWindow();
        layoutParams.copyFrom(window.getAttributes());
        layoutParams.width = WindowManager.LayoutParams.MATCH_PARENT;
        // Set height to wrap content (adjust this as needed)
        layoutParams.height = WindowManager.LayoutParams.WRAP_CONTENT;
        window.setAttributes(layoutParams);
        dialog.show();
    }
    
    

}
