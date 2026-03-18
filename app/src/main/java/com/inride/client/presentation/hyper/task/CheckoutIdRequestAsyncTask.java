package com.inride.client.presentation.hyper.task;

import android.os.AsyncTask;
import android.util.JsonReader;
import android.util.Log;

import com.inride.client.presentation.hyper.common.Constants;

import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;


/**
 * Represents an async task to request a checkout id from the server.
 */
public class CheckoutIdRequestAsyncTask extends AsyncTask<String, Void, String> {

    private CheckoutIdRequestListener listener;

    public CheckoutIdRequestAsyncTask(CheckoutIdRequestListener listener) {
        this.listener = listener;
    }

    @Override
    protected String doInBackground(String... params) {
        if (params.length != 2) {
            return null;
        }

        String amount = params[0];
        String currency = params[1];

        return requestCheckoutId(amount, currency);
    }

    @Override
    protected void onPostExecute(String checkoutId) {
        if (listener != null) {
            listener.onCheckoutIdReceived(checkoutId);
        }
    }

    private String requestCheckoutId(String amount,
                                     String currency) {

        String urlString = "https://eu-test.oppwa.com/v1/checkouts?entityId=8ac7a4c9855189310185534163f700c3" +
                "&amount=" + amount +
                "&currency=" + currency +
                "&paymentType=DB"
                /* store notificationUrl on your server to change it any time without updating the app */
                ;
        URL url;
        HttpURLConnection connection = null;
        String checkoutId = null;

        try {
            url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(Constants.CONNECTION_TIMEOUT);
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Authorization","Bearer OGFjN2E0Yzk4NTUxODkzMTAxODU1MzQwZmQ3YzAwYmZ8cmZycmQ1cllwZQ==");

            JsonReader reader = new JsonReader(
                    new InputStreamReader(connection.getInputStream(), "UTF-8"));

            reader.beginObject();
            while (reader.hasNext()) {
                if (reader.nextName().equals("id")) {
                    checkoutId = reader.nextString();
                    break;
                }
                else {
                    reader.skipValue();
                }
            }

            reader.endObject();
            reader.close();

            Log.d(Constants.LOG_TAG, "Checkout ID: " + checkoutId);
        } catch (Exception e) {
            Log.e(Constants.LOG_TAG, "Error: ", e);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }

        return checkoutId;
    }
}