package com.inride.client.presentation.hyper.activity;

import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.ServiceConnection;
import android.net.Uri;
import android.os.Bundle;
import android.os.IBinder;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import kotlin.Pair;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.inride.client.presentation.hyper.common.Constants;
import com.inride.client.R;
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
    private String checkoutId;
    private IProviderBinder providerBinder;
    private com.inride.client.presentation.composables.ScreenBridge.PaymentCardScreenState paymentState;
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

        Pair<android.view.View, com.inride.client.presentation.composables.ScreenBridge.PaymentCardScreenState> screenResult =
            com.inride.client.presentation.composables.ScreenBridge.createPaymentCardScreen(this,
                new com.inride.client.presentation.composables.ScreenBridge.PaymentCardCallback() {
                    @Override
                    public void onPay(String cardHolder, String cardNumber, String expMonth, String expYear, String cvv) {
                        processPayment(cardHolder, cardNumber, expMonth, expYear, cvv);
                    }
                    @Override
                    public void onBack() {
                        performBackPressed();
                    }
                    @Override
                    public void onExpInfoClick() {
                        showExpDatetDialog();
                    }
                    @Override
                    public void onCvvInfoClick() {
                        showCVVCode();
                    }
                });
        setContentView(screenResult.getFirst());
        paymentState = screenResult.getSecond();
    }
    public void performBackPressed() {
        finish();
        overridePendingTransition(R.anim.left_in, R.anim.left_out);
    }
    private void showExpDatetDialog() {
        com.inride.client.presentation.composables.DialogBridge.showCardInstructionDialog(this);
    }

    private void showCVVCode() {
        com.inride.client.presentation.composables.DialogBridge.showCvvDialog(this);
    }

    private void processPayment(String cardHolder, String cardNumber, String expMonth, String expYear, String cvv) {
        int month = Integer.parseInt(expMonth);
        int year = Integer.parseInt(expYear);
        int currentYear = Integer.parseInt(String.valueOf(java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)).substring(2));

        if (cardHolder.equals("0")) {
            Toast.makeText(CustomUIActivity.this, getString(R.string.please_enter_card_holder_name), Toast.LENGTH_SHORT).show();
        }
        else if (cardNumber.equals("0") || cardNumber.length() != 16) {
            Toast.makeText(CustomUIActivity.this, getString(R.string.please_enter_valid_card), Toast.LENGTH_SHORT).show();
        } else if (month > 12 || month == 0) {
            Toast.makeText(CustomUIActivity.this, getString(R.string.please_enter_valid_month), Toast.LENGTH_SHORT).show();
        } else if (year < currentYear) {
            Toast.makeText(CustomUIActivity.this, getString(R.string.please_enter_valid_year), Toast.LENGTH_SHORT).show();
        } else if (cvv.equals("0") || cvv.length() != 3) {
            Toast.makeText(CustomUIActivity.this, getString(R.string.please_enter_valid_cvv), Toast.LENGTH_SHORT).show();
        }
        else {
            if (providerBinder != null) {
                requestCheckoutId(getString(R.string.checkout_ui_callback_scheme),"1236543","10","SAR");
            }
        }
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
        String cardHolder = paymentState.getCardHolder();
        String cardNumber = paymentState.getCardNumber();
        String cardExpiryMonth = paymentState.getExpMonth();
        String cardExpiryYear = paymentState.getExpYear();
        String cardCVV = paymentState.getCvv();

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
