package com.inride.android.Hyper.activity;

import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.ServiceConnection;
import android.net.Uri;
import android.os.Bundle;
import android.os.IBinder;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.textfield.TextInputEditText;
import com.inride.android.Account.EditAccountActivity;
import com.inride.android.Hyper.common.Constants;
import com.inride.android.R;
import com.oppwa.mobile.connect.exception.PaymentError;
import com.oppwa.mobile.connect.exception.PaymentException;
import com.oppwa.mobile.connect.payment.BrandsValidation;
import com.oppwa.mobile.connect.payment.CheckoutInfo;
import com.oppwa.mobile.connect.payment.ImagesRequest;
import com.oppwa.mobile.connect.payment.PaymentParams;
import com.oppwa.mobile.connect.payment.card.CardPaymentParams;
import com.oppwa.mobile.connect.provider.Connect;
import com.oppwa.mobile.connect.provider.ITransactionListener;
import com.oppwa.mobile.connect.provider.Transaction;
import com.oppwa.mobile.connect.provider.TransactionType;
import com.oppwa.mobile.connect.service.ConnectService;
import com.oppwa.mobile.connect.service.IProviderBinder;

import java.util.Calendar;


/**
 * Represents an activity for show the integration of mobile sdk and custom UI.
 */
public class CustomUIActivity extends BasePaymentActivity implements ITransactionListener {
    EditText et_cardHolder,et_cardNumber,et_expMonth,et_expYear,et_cvv;
    String cardHolderName = "0";
    String cardNumber = "0";
    String cardMonth = "0";
    String cardYear = "0";
    String cardCVV = "0";
    TextView buttonPay;

    ImageView img_expInfo,img_cvv;
    private String checkoutId;
    RelativeLayout rr_backView;
    private IProviderBinder providerBinder;
    private ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            /* we have a connection to the service */
            providerBinder = (IProviderBinder) service;
            providerBinder.addTransactionListener(CustomUIActivity.this);

            try {
                providerBinder.initializeProvider(Connect.ProviderMode.TEST);
            } catch (PaymentException ee) {
                showErrorDialog(ee.getMessage());
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            providerBinder = null;
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_custom_ui);


        TextView tvToolbarTitle =   findViewById(R.id.tvToolbarTitle);
        //tvToolbarTitle.setText(getString(R.string.add_cash));
        tvToolbarTitle.setText("Add Fund");
        et_cardHolder =  findViewById(R.id.et_cardHolder);
        et_cardNumber =  findViewById(R.id.et_cardNumber);
        et_expMonth =  findViewById(R.id.et_expMonth);
        buttonPay =  findViewById(R.id.buttonPay);
        et_expYear =  findViewById(R.id.et_expYear);
        et_cvv =  findViewById(R.id.et_cvv);
        rr_backView = findViewById(R.id.rr_backView);
        img_expInfo =  findViewById(R.id.img_expInfo);
        img_cvv =  findViewById(R.id.img_cvv);
        initViews();
        rr_backView.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                performBackPressed();
            }
        });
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
    public void performBackPressed() {
        finish();
        overridePendingTransition(R.anim.left_in, R.anim.left_out);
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
    @Override
    protected void onStart() {
        super.onStart();

        Intent intent = new Intent(this, ConnectService.class);

        startService(intent);
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
    }

    @Override
    protected void onStop() {
        super.onStop();

        unbindService(serviceConnection);
        stopService(new Intent(this, ConnectService.class));
    }

    private void initViews() {



        et_cardHolder.addTextChangedListener(new TextWatcher() {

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
                    cardHolderName = String.valueOf(s);
                }else{
                    cardHolderName = "0";
                }

            }
        });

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


        et_cardHolder.setText(Constants.Config.CARD_HOLDER_NAME);
        et_cardNumber.setText(Constants.Config.CARD_NUMBER);
        et_expMonth.setText(Constants.Config.CARD_EXPIRY_MONTH);
        et_expYear.setText(Constants.Config.CARD_EXPIRY_YEAR);
        et_cvv.setText(Constants.Config.CARD_CVV);

        buttonPay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                int month =Integer.parseInt(String.valueOf(cardMonth));
                int year =Integer.parseInt(String.valueOf(cardYear));
                // int currentYear = Calendar.getInstance().get(Calendar.YEAR);
                int currentYear = Integer.parseInt(String.valueOf(Calendar.getInstance().get(Calendar.YEAR)).substring(2));
                if (cardHolderName.equals("0")){
                    Toast.makeText(CustomUIActivity.this, "Please enter card holder name", Toast.LENGTH_SHORT).show();

                }
               else if (cardNumber.equals("0") || cardNumber.length()!=16){
                    Toast.makeText(CustomUIActivity.this, "Please enter valid card", Toast.LENGTH_SHORT).show();
                }else if (month>12 || month==0){
                    Toast.makeText(CustomUIActivity.this, "Please enter valid month", Toast.LENGTH_SHORT).show();
                }else if (year<currentYear){
                    Toast.makeText(CustomUIActivity.this, "Please enter valid year", Toast.LENGTH_SHORT).show();
                }else if (cardCVV.equals("0") || cardCVV.length()!=3){
                    Toast.makeText(CustomUIActivity.this, "Please enter valid CVV", Toast.LENGTH_SHORT).show();
                }
                else{
                    if (providerBinder != null ) {
                        requestCheckoutId(getString(R.string.checkout_ui_callback_scheme),"1236543","10","SAR");

                    }
                }



            }
        });
    }

   /* private boolean checkFields() {
        if (cardHolderEditText.getText().length() == 0 ||
                cardNumberEditText.getText().length() == 0 ||
                cardExpiryMonthEditText.getText().length() == 0 ||
                cardExpiryYearEditText.getText().length() == 0 ||
                cardCvvEditText.getText().length() == 0) {
            showAlertDialog(R.string.error_empty_fields);

            return false;
        }

        return true;
    }*/

    @Override
    public void onCheckoutIdReceived(String checkoutId) {
        super.onCheckoutIdReceived(checkoutId);

        if (checkoutId != null) {
            this.checkoutId = checkoutId;

            requestCheckoutInfo(checkoutId);
        }
    }

    private void requestCheckoutInfo(String checkoutId) {
        if (providerBinder != null) {
            try {
                providerBinder.requestCheckoutInfo(checkoutId);
                showProgressDialog(R.string.progress_message_checkout_info);
            } catch (PaymentException e) {
                showAlertDialog(e.getMessage());
            }
        }
    }

    private void pay(String checkoutId) {
        try {
            PaymentParams paymentParams = createPaymentParams(checkoutId);
            paymentParams.setShopperResultUrl(getString(R.string.custom_ui_callback_scheme) + "://callback");
            Transaction transaction = new Transaction(paymentParams);

            providerBinder.submitTransaction(transaction);
            showProgressDialog(R.string.progress_message_processing_payment);
        } catch (PaymentException e) {
            showErrorDialog(e.getError());
        }
    }

    private PaymentParams createPaymentParams(String checkoutId) throws PaymentException {
        String cardHolder = et_cardHolder.getText().toString();
        String cardNumber = et_cardNumber.getText().toString();
        String cardExpiryMonth = et_expMonth.getText().toString();
        String cardExpiryYear = et_expYear.getText().toString();
        String cardCVV = et_cvv.getText().toString();

        return new CardPaymentParams(
                checkoutId,
                Constants.Config.CARD_BRAND,
                cardNumber,
                cardHolder,
                cardExpiryMonth,
                "20" + cardExpiryYear,
                cardCVV
        );
    }

    @Override
    public void brandsValidationRequestSucceeded(BrandsValidation brandsValidation) {

    }

    @Override
    public void brandsValidationRequestFailed(PaymentError paymentError) {

    }

    @Override
    public void imagesRequestSucceeded(ImagesRequest imagesRequest) {

    }

    @Override
    public void imagesRequestFailed() {

    }

    @Override
    public void paymentConfigRequestSucceeded(final CheckoutInfo checkoutInfo) {
        hideProgressDialog();

        if (checkoutInfo == null) {
            showErrorDialog(getString(R.string.error_message));

            return;
        }

        /* Get the resource path from checkout info to request the payment status later. */
        resourcePath = checkoutInfo.getResourcePath();

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                showConfirmationDialog(
                        String.valueOf(checkoutInfo.getAmount()),
                        checkoutInfo.getCurrencyCode()
                );
            }
        });
    }

    private void showConfirmationDialog(String amount, String currency) {
        new AlertDialog.Builder(this, R.style.AppCompatAlertDialogStyle)
                .setMessage(String.format(getString(R.string.message_payment_confirmation), amount, currency))
                .setPositiveButton(R.string.button_ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        pay(checkoutId);
                    }
                })
                .setNegativeButton(R.string.button_cancel, null)
                .setCancelable(false)
                .show();
    }

    @Override
    public void paymentConfigRequestFailed(PaymentError paymentError) {
        hideProgressDialog();
        showErrorDialog(paymentError);
    }

    @Override
    public void transactionCompleted(Transaction transaction) {
        hideProgressDialog();

        if (transaction == null) {
            showErrorDialog(getString(R.string.error_message));

            return;
        }

        if (transaction.getTransactionType() == TransactionType.SYNC) {
            /* check the status of synchronous transaction */
            requestPaymentStatus(resourcePath);
        } else {
            /* wait for the callback in the onNewIntent() */
            showProgressDialog(R.string.progress_message_please_wait);
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(transaction.getRedirectUrl())));
        }
    }

    @Override
    public void transactionFailed(Transaction transaction, PaymentError paymentError) {
        hideProgressDialog();
        showErrorDialog(paymentError);
    }

    private void showErrorDialog(final String message) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                showAlertDialog(message);
            }
        });
    }

    private void showErrorDialog(PaymentError paymentError) {
        showErrorDialog(paymentError.getErrorMessage());
    }
}
