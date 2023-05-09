package com.inride.android.Wallet;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.inride.android.R;
import com.inride.android.Utils.MyApplication;
import com.inride.android.Wallet.Transaction.Tmodel.Datum;
import com.inride.android.Wallet.Transaction.Tmodel.RequestTransactionHistoryModel;
import com.inride.android.Wallet.Transaction.Tmodel.TransactionModel;
import com.inride.android.Wallet.Transaction.WalletTransactionsAdapter;
import com.inride.android.activity.BaseActivity;
import com.inride.android.common.Preferences;
import com.inride.android.receiver.MyReceiver;
import com.inride.android.retrofit.ApiClient;
import com.inride.android.retrofit.ApiInterface;
import com.inride.android.retrofit.ApiResponseFlags;

import java.util.ArrayList;
import java.util.Calendar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddCardsActivity extends BaseActivity {

    RelativeLayout rr_backView;
    Context mContext = this;
    private ApiInterface apiInterface;
    ProgressBar pdLoading;
    String cardNumber = "0";
    String cardMonth = "0";
    String cardYear = "0";
    String cardCVV = "0";
    TextView tvToolbarTitle,buttonPay;
    ImageView img_expInfo,img_cvv;
    EditText et_cardNumber,et_expMonth,et_expYear,et_cvv;
    private BroadcastReceiver mReciever = null;
    public void broadcastIntent() {
        registerReceiver(mReciever, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }
    @Override
    protected void onResume() {
        super.onResume();
        //HomeActivity.checkForAccessTokenChange(this);
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.add_card_layout);

        broadcastIntent();
        tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        tvToolbarTitle.setText(mContext.getString(R.string.add_card));
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        rr_backView =  findViewById(R.id.rr_backView);
        et_cardNumber =  findViewById(R.id.et_cardNumber);
        et_expMonth =  findViewById(R.id.et_expMonth);
        buttonPay =  findViewById(R.id.buttonPay);
        et_expYear =  findViewById(R.id.et_expYear);
        et_cvv =  findViewById(R.id.et_cvv);
        img_expInfo =  findViewById(R.id.img_expInfo);
        img_cvv =  findViewById(R.id.img_cvv);
        pdLoading = (ProgressBar) findViewById(R.id.pdLoading);
        rr_backView.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                finish();
            }
        });

        init();

        img_expInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showExpDatetDialog();
            }
        }); img_cvv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showCVVCode();
            }
        });
    }

    private void init(){
        et_cardNumber.addTextChangedListener(new TextWatcher() {

            @Override
            public void afterTextChanged(Editable s) {

            }

            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                if(s.length() != 0){
                    cardNumber = String.valueOf(s);
                    String first = String.valueOf(s.charAt(0));

                    if (first.equals("4")){
                        et_cardNumber.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_visa, 0);
                    }else if(first.equals("5")){
                        et_cardNumber.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_master, 0);

                    }else{
                        et_cardNumber.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_debitcard, 0);
                    }
                }else{
                    cardNumber = "0";
                    et_cardNumber.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_debitcard, 0);
                }

            }
        });
        et_expMonth.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                if(s.length() != 0){

                }
            }
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
                if(s.length() != 0){

                }
            }
            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                if(s.length() != 0){
                    cardMonth = String.valueOf(s);
                    int month =Integer.parseInt(String.valueOf(s));

                    if (s.length()==2){
                        et_expYear.requestFocus();
                    }
                }else{
                    cardMonth = "0";
                }
            }
        });
        et_expYear.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {}
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
            }
            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                if(s.length() != 0){
                    cardYear = String.valueOf(s);
                    if (s.length()==2){
                        et_cvv.requestFocus();
                    }
                }else{
                    cardYear = "0";
                    et_expMonth.requestFocus();
                }
            }
        });
        et_cvv.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {}
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
            }
            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                if(s.length() != 0){
                    cardCVV = String.valueOf(s);

                }else{
                    cardCVV = "0";
                    et_expYear.requestFocus();

                }
            }
        });

        buttonPay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int month =Integer.parseInt(String.valueOf(cardMonth));
                int year =Integer.parseInt(String.valueOf(cardYear));
                // int currentYear = Calendar.getInstance().get(Calendar.YEAR);
                int currentYear = Integer.parseInt(String.valueOf(Calendar.getInstance().get(Calendar.YEAR)).substring(2));
                if (cardNumber.equals("0") || cardNumber.length()!=16){
                    Toast.makeText(mContext, "Please enter valid card", Toast.LENGTH_SHORT).show();
                }else if (month>12 || month==0){
                    Toast.makeText(mContext, "Please enter valid month", Toast.LENGTH_SHORT).show();
                }else if (year<currentYear){
                    Toast.makeText(mContext, "Please enter valid year", Toast.LENGTH_SHORT).show();
                }else if (cardCVV.equals("0") || cardCVV.length()!=3){
                    Toast.makeText(mContext, "Please enter valid CVV", Toast.LENGTH_SHORT).show();
                }
                else{
                    Toast.makeText(mContext, "Done", Toast.LENGTH_SHORT).show();
                }

            }
        });
    }
    public void performBackPressed() {
        finish();
        overridePendingTransition(R.anim.left_in, R.anim.left_out);
    }

    @Override
    public void onBackPressed() {
        performBackPressed();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }


    private void showExpDatetDialog() {
        final BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        bottomSheetDialog.setContentView(R.layout.card_instruction_dialog);
        TextView buttonGotit = bottomSheetDialog.findViewById(R.id.buttonGotit);
        bottomSheetDialog.show();
        bottomSheetDialog.setCanceledOnTouchOutside(false);
        bottomSheetDialog.setCancelable(false);
        buttonGotit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                bottomSheetDialog.dismiss();
            }
        });
    }

    private void showCVVCode() {
        final BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        bottomSheetDialog.setContentView(R.layout.card_cvv_dialog);
        TextView buttonGotit = bottomSheetDialog.findViewById(R.id.button_cvvGotit);
        bottomSheetDialog.show();
        bottomSheetDialog.setCanceledOnTouchOutside(false);
        bottomSheetDialog.setCancelable(false);

        buttonGotit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                bottomSheetDialog.dismiss();
            }
        });
    }



}
