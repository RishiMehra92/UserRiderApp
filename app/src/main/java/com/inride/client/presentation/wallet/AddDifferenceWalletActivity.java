package com.inride.client.presentation.wallet;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.BitmapFactory;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.os.Handler;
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

import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.content.ContextCompat;

import com.google.gson.JsonObject;
import com.inride.client.core.util.HomeUtil;
import com.inride.client.R;
import com.inride.client.core.util.MyApplication;
import com.inride.client.core.base.BaseActivity;
import com.inride.client.core.common.Preferences;
import com.inride.client.core.common.Utils;
import com.inride.client.core.network.retrofit.ApiClient;
import com.inride.client.core.network.retrofit.ApiInterface;
import com.inride.client.core.network.retrofit.ApiResponseFlags;

import org.json.JSONObject;

import java.util.HashMap;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddDifferenceWalletActivity extends BaseActivity {

    RelativeLayout rr_backView;
    Context mContext = this;
    private ApiInterface apiInterface;
    ProgressBar pdLoading;
    TextView tvToolbarTitle,buttonRecharge,txt_currency;
    EditText et_AmountAdd;
    private BroadcastReceiver mReciever = null;
    boolean isCardPay = true;
    String amountAdd = "";
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    @Override
    protected void onResume() {
        super.onResume();
        //HomeActivity.checkForAccessTokenChange(this);
    }

    RelativeLayout rlPhone;
    ImageView iv_flag;
    TextView tvCountryCode;
    EditText editTextPhoneNumberNew;
    ImageView iv_cancel;

    RelativeLayout rr_cardPay;
    RelativeLayout rr_stcPay;
    ImageView imgCardPay;
    ImageView imgStcPay;
    AppCompatTextView tvError,tvErrorEnterAmount;
    ScrollView scrollviewPay;
     RelativeLayout rr_next;
     String rideDistance,sourceLatitude,sourceLongitude,destinationLatitude,destinationLongitude,regionId;
     String vehicleTax,customerBaseFare,fare,biddingStructure,nearestDriverEta,maxFare,minFare;
     String mCurrency,fareInterval;
     int appliedPromo = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.recharge_wallet_layout);
        broadcastIntent();


        rideDistance = getIntent().getStringExtra("rideDistance");
        sourceLatitude = getIntent().getStringExtra("sourceLatitude");
        sourceLongitude = getIntent().getStringExtra("sourceLongitude");
        destinationLatitude = getIntent().getStringExtra("destinationLatitude");
        destinationLongitude = getIntent().getStringExtra("destinationLongitude");
        regionId = getIntent().getStringExtra("regionId");
        vehicleTax = getIntent().getStringExtra("vehicleTax");
        customerBaseFare = getIntent().getStringExtra("customerBaseFare");
        fare = getIntent().getStringExtra("fare");
        biddingStructure = getIntent().getStringExtra("biddingStructure");
        nearestDriverEta = getIntent().getStringExtra("nearestDriverEta");
        maxFare = getIntent().getStringExtra("maxFare");
        minFare = getIntent().getStringExtra("minFare");
        mCurrency = getIntent().getStringExtra("mCurrency");
        fareInterval = getIntent().getStringExtra("fareInterval");
        appliedPromo = getIntent().getIntExtra("appliedPromo",0);



        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        scrollviewPay =   findViewById(R.id.scrollviewPay);
        tvToolbarTitle.setText(mContext.getString(R.string.add_funds));
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        rr_backView =  findViewById(R.id.rr_backView);
        buttonRecharge =  findViewById(R.id.buttonRecharge);
        et_AmountAdd =  findViewById(R.id.et_payAmount);
        et_AmountAdd.setEnabled(false);
        et_AmountAdd.setKeyListener(null);

        txt_currency =  findViewById(R.id.txt_currency);
        tvErrorEnterAmount =  findViewById(R.id.tvErrorEnterAmount);
        rr_next =  findViewById(R.id.rr_next);

        pdLoading = (ProgressBar) findViewById(R.id.pdLoading);


        rlPhone=findViewById(R.id.rlPhoneNume);
        iv_flag=findViewById(R.id.iv_flag);
        tvCountryCode=findViewById(R.id.tvCountryCode);
        editTextPhoneNumberNew=findViewById(R.id.editTextPhoneNumberNewStc);
        iv_cancel=findViewById(R.id.iv_cancel);
        rr_cardPay=findViewById(R.id.rr_cardPay);
        rr_stcPay=findViewById(R.id.rr_stcPay);
        imgCardPay=findViewById(R.id.imgCardPay);
        imgStcPay=findViewById(R.id.imgStcPay);
        tvError=findViewById(R.id.tvError);
        tvErrorEnterAmount.setText(mContext.getString(R.string.wallet_balance_low));
        tvErrorEnterAmount.setVisibility(View.VISIBLE);

        rr_backView.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                Utils.hideKeyboard(AddDifferenceWalletActivity.this);
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        finish();
                    }
                },700);

            }
        });

        et_AmountAdd.requestFocus();
        txt_currency.setText(Preferences.get(mContext,Preferences.CURRENCY));

        init();

        if(getIntent().getStringExtra("amountAdd") != null){
            et_AmountAdd.setText(getIntent().getStringExtra("amountAdd"));
        }
    }

    private void init(){

        if(!Preferences.get(mContext,Preferences.COUNTRY_FLAG).equals("")){
            String img = Preferences.get(mContext,Preferences.COUNTRY_FLAG);
            byte[] imageAsBytes = Base64.decode(img.getBytes(), Base64.DEFAULT);
            iv_flag.setImageBitmap(BitmapFactory.decodeByteArray(imageAsBytes, 0, imageAsBytes.length));
            tvCountryCode.setText(Preferences.get(mContext,Preferences.COUNTRY_CODE));

        }
        if(isCardPay){
            imgCardPay.setImageResource(R.drawable.ic_selected_radio);
            imgStcPay.setImageResource(R.drawable.ic_radio_button);
        }
        else{
            imgStcPay.setImageResource(R.drawable.ic_selected_radio);
            imgCardPay.setImageResource(R.drawable.ic_radio_button);
        }

        rr_next.setClickable(true);
        rr_next.setEnabled(true);
        rr_next.setBackgroundResource(R.drawable.button_capsule);


        editTextPhoneNumberNew.addTextChangedListener(new PhoneNumberFormattingTextWatcher() {

            private boolean backspacingFlag = false;
            //we need to block the :afterTextChanges method to be called again after we just replaced the EditText text
            private boolean editedFlag = false;
            //we need to mark the cursor position and restore it after the edition
            private int cursorComplement;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                //we store the cursor local relative to the end of the string in the EditText before the edition
                cursorComplement = s.length()-editTextPhoneNumberNew.getSelectionStart();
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
                        editTextPhoneNumberNew.setText(ans);
                        //we deliver the cursor to its original position relative to the end of the string
                        editTextPhoneNumberNew.setSelection(editTextPhoneNumberNew.getText().length()-cursorComplement);

                        //we end at the most simple case, when just one character mask is needed
                        //example: 99999 <- 3+ digits already typed
                        // masked: (999) 99
                    } else if (phone.length() >= 3 && !backspacingFlag) {
                        editedFlag = true;
                        String ans = "(" +phone.substring(0, 3) + ") " + phone.substring(3);
                        editTextPhoneNumberNew.setText(ans);
                        editTextPhoneNumberNew.setSelection(editTextPhoneNumberNew.getText().length()-cursorComplement);
                    }
                    // We just edited the field, ignoring this cicle of the watcher and getting ready for the next
                } else {
                    editedFlag = false;
                }



                if(s.toString().length()>1){
                    tvError.setVisibility(View.INVISIBLE);
                    rlPhone.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color) );
                }


                if (s.length()>0){
                    iv_cancel.setVisibility(View.VISIBLE);
                }else{
                    iv_cancel.setVisibility(View.GONE);
                }

            }
        });

        rr_cardPay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isCardPay = true;
                imgCardPay.setImageResource(R.drawable.ic_selected_radio);
                imgStcPay.setImageResource(R.drawable.ic_radio_button);
                rlPhone.setVisibility(View.GONE);
            }
        });

        rr_stcPay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isCardPay = false;
                imgStcPay.setImageResource(R.drawable.ic_selected_radio);
                imgCardPay.setImageResource(R.drawable.ic_radio_button);
                rlPhone.setVisibility(View.VISIBLE);
                editTextPhoneNumberNew.requestFocus();
                Utils.showKeyboard(AddDifferenceWalletActivity.this, editTextPhoneNumberNew);
                String mNumber =  Preferences.get(mContext, Preferences.USER_MOBILE);
                editTextPhoneNumberNew.setText(mNumber);
                editTextPhoneNumberNew.setSelection(editTextPhoneNumberNew.getText().length());


            }
        });

        iv_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                editTextPhoneNumberNew.getText().clear();
                iv_cancel.setVisibility(View.GONE);

            }
        });

        rr_next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {



                if (!isCardPay){
                    String mobNumber  = editTextPhoneNumberNew.getText().toString();
                    String phoneNumber  =  mobNumber.replaceAll("[^0-9]", "");

                    if(et_AmountAdd.getText().toString().equals("")||et_AmountAdd.getText().toString().equals("0")){
                        tvErrorEnterAmount.setVisibility(View.VISIBLE);
                        et_AmountAdd.requestFocus();
                        Utils.showKeyboard(AddDifferenceWalletActivity.this, et_AmountAdd);
                        scrollviewPay.smoothScrollTo(et_AmountAdd.getScrollX(),et_AmountAdd.getScrollY());
                    }

                    else if ("".equalsIgnoreCase(phoneNumber)) {
                        editTextPhoneNumberNew.requestFocus();
                        tvError.setVisibility(View.VISIBLE);
                        Utils.showKeyboard(AddDifferenceWalletActivity.this, editTextPhoneNumberNew);
                        scrollviewPay.fullScroll(ScrollView.FOCUS_DOWN);
                        rlPhone.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color_red) );
                    } else if (phoneNumber.length()>9) {
                        editTextPhoneNumberNew.requestFocus();
                        Utils.showKeyboard(AddDifferenceWalletActivity.this, editTextPhoneNumberNew);

                        tvError.setVisibility(View.VISIBLE);
                        scrollviewPay.fullScroll(ScrollView.FOCUS_DOWN);

                        rlPhone.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color_red) );
                    }
                    else if (phoneNumber.length()<9) {
                        editTextPhoneNumberNew.requestFocus();
                        tvError.setVisibility(View.VISIBLE);
                        Utils.showKeyboard(AddDifferenceWalletActivity.this, editTextPhoneNumberNew);
                        scrollviewPay.fullScroll(ScrollView.FOCUS_DOWN);

                        rlPhone.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_edittext_border_color_red) );
                    }
                    else{
                        boolean onlyDigits = com.inride.client.core.util.Utils.checkIfOnlyDigits(phoneNumber);
                        if (onlyDigits) {
                            phoneNumber = com.inride.client.core.util.Utils.retrievePhoneNumberTenChars(phoneNumber, Preferences.get(mContext,Preferences.COUNTRY_CODE));
                            if (!com.inride.client.core.util.Utils.validPhoneNumber(phoneNumber)) {
                                editTextPhoneNumberNew.requestFocus();
                                // editTextPhoneNumber.setError(getResources().getString(R.string.invalid_phone_error));
                            } else {
                                String  phoneNumberOnly = phoneNumber;
                                phoneNumber = Preferences.get(mContext,Preferences.COUNTRY_CODE) + phoneNumber;
                                String amount = et_AmountAdd.getText().toString();
                                Log.e("User Detail","stc pay mobile - "+phoneNumber+" -amoun- "+amount);
                                callApiGetTransactionID(amount,phoneNumber);
                            }
                        }
                    }
                }else {
                    if(et_AmountAdd.getText().toString().equals("")||et_AmountAdd.getText().toString().equals("0")){
                        tvErrorEnterAmount.setVisibility(View.VISIBLE);
                        et_AmountAdd.requestFocus();
                        Utils.showKeyboard(AddDifferenceWalletActivity.this, et_AmountAdd);
                        scrollviewPay.smoothScrollTo(et_AmountAdd.getScrollX(),et_AmountAdd.getScrollY());

                    }else{

                        hideKeyboard(AddDifferenceWalletActivity.this);
                        String amount = et_AmountAdd.getText().toString();
                        String phoneNumber = Preferences.get(mContext,Preferences.USER_PHONE);
                        Log.e("User Detail","card mobile - "+phoneNumber+" -amoun- "+amount);
                        callApiGetTransactionID(amount,phoneNumber);

                    }
                }
                /*Intent in = new Intent(RechargeWalletActivity.this, PayActivity.class);
                in.putExtra("isCard",isCardPay);
                startActivity(in);*/
                //  openCardDialog();
              /*  Intent in = new Intent(mContext, CustomUIActivity.class);
                startActivity(in);*/
            }
        });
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

    private void callApiGetTransactionID(String amt,String mob) {
        if (MyApplication.getInstance().isOnline()) {
            try {
                pdLoading.setVisibility(View.VISIBLE);
                buttonRecharge.setText("");
                buttonRecharge.setEnabled(false);
                buttonRecharge.setClickable(false);
                ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

                HashMap<String, String> params = new HashMap<>();
                params.put("client_id", "EEBUOvQq7RRJBxJm");
                params.put("access_token", Preferences.get(mContext, Preferences.ACCESS_TOKEN));
                params.put("amount", amt + "");
                params.put("paymentFor",  "Testing");
                params.put("latitude", Preferences.get(mContext,Preferences.KEY_LATITUDE) + "");
                params.put("longitude", Preferences.get(mContext,Preferences.KEY_LONGITUDE) + "");
                params.put("operator_token", "249469694e7e17f335cf23e203dd64ba");

                new HomeUtil().putDefaultParams(params);
                Log.i("FindADriver-Prams", "" + new JSONObject(params));

                Call<JsonObject> resultCall = apiInterface.getTransactionID(params);
                resultCall.enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                        try {
                            JSONObject jObj = new JSONObject(response.body().toString());
                            if(jObj.getInt("flag") == 200){
                                //dialogOffer.dismiss();
                                JSONObject mJSonObj = jObj.getJSONObject("data");

                                if (mJSonObj.has("tnx_id")){
                                    int   tnx_id = mJSonObj.getInt("tnx_id");
                                    Intent in = new Intent(AddDifferenceWalletActivity.this, PayActivity.class);
                                    in.putExtra("isCard",isCardPay);
                                    in.putExtra("tnx_id",tnx_id);
                                    in.putExtra("amount",amt);
                                    in.putExtra("mobile",mob);
                                    in.putExtra("isFromDifference",true);

                                    in.putExtra("rideDistance",rideDistance);
                                    in.putExtra("sourceLatitude",sourceLatitude);
                                    in.putExtra("sourceLongitude",sourceLongitude);
                                    in.putExtra("destinationLatitude",destinationLatitude);
                                    in.putExtra("destinationLongitude",destinationLongitude);
                                    in.putExtra("regionId",regionId);
                                    in.putExtra("vehicleTax",vehicleTax);
                                    in.putExtra("customerBaseFare",customerBaseFare);
                                    in.putExtra("fare",fare);
                                    in.putExtra("biddingStructure",biddingStructure);
                                    in.putExtra("nearestDriverEta",nearestDriverEta);
                                    in.putExtra("maxFare",maxFare);
                                    in.putExtra("minFare",minFare);
                                    in.putExtra("mCurrency",mCurrency);
                                    in.putExtra("fareInterval",fareInterval);
                                    in.putExtra("appliedPromo",appliedPromo);

                                    startActivity(in);
                                    finish();
                                }

                            }

                            else if(jObj.getInt("flag")== ApiResponseFlags.SESSIONEXPIRED401.getOrdinal() ||
                                    jObj.getInt("flag")==ApiResponseFlags.SESSION_EXPIRED101.getOrdinal()	){
                                pdLoading.setVisibility(View.GONE);
                                buttonRecharge.setText(getString(R.string.pay));
                                buttonRecharge.setEnabled(true);
                                buttonRecharge.setClickable(true);
                                com.inride.client.core.util.Utils.logoutUser(mContext, AddDifferenceWalletActivity.this);
                            }
                            else if(jObj.getInt("flag")== ApiResponseFlags.AUTH_LOGIN_FAILURE.getOrdinal()){
                                if (!isDialodShow()){
                                    pdLoading.setVisibility(View.GONE);
                                    buttonRecharge.setText(getString(R.string.pay));
                                    buttonRecharge.setEnabled(true);
                                    buttonRecharge.setClickable(true);
                                    somethingWentWrongDialog();
                                }
                            }
                        } catch (Exception e) {
                            pdLoading.setVisibility(View.GONE);
                            buttonRecharge.setText(getString(R.string.pay));
                            buttonRecharge.setEnabled(true);
                            buttonRecharge.setClickable(true);

                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        t.printStackTrace();
                        pdLoading.setVisibility(View.GONE);
                        buttonRecharge.setText(getString(R.string.pay));
                        buttonRecharge.setEnabled(true);
                        buttonRecharge.setClickable(true);
                        if (!isDialodShow()){
                            somethingWentWrongDialog();
                        }

                    }
                });
            } catch (Exception e) {
                pdLoading.setVisibility(View.GONE);
                buttonRecharge.setText(getString(R.string.pay));
                buttonRecharge.setEnabled(true);
                buttonRecharge.setClickable(true);
                e.printStackTrace();
                if (!isDialodShow()){
                    somethingWentWrongDialog();
                }

            }
        }
    }


}
