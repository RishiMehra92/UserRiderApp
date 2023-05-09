package com.inride.android.Hyper.task;

import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.util.JsonReader;
import android.util.Log;

import com.inride.android.Hyper.common.Constants;

import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;


/**
 * Represents an async task to request a payment status from the server.
 */
public class PaymentStatusRequestAsyncTask extends AsyncTask<String, Void, String> {

    private PaymentStatusRequestListener listener;
    private  String checkoutID;

    public PaymentStatusRequestAsyncTask(PaymentStatusRequestListener listener, String checkoutID) {
        this.listener = listener;
        this.checkoutID = checkoutID;
    }

    @Override
    protected String doInBackground(String... params) {
        if (params.length != 1) {
            return null;
        }

        String resourcePath = params[0];



        if (resourcePath != null) {
            return requestPaymentStatus(resourcePath);
        }

        return null;
    }

    @Override
    protected void onPostExecute(String paymentStatus) {
        if (listener != null) {
            if (paymentStatus == null) {
                listener.onErrorOccurred();

                return;
            }

            listener.onPaymentStatusReceived(paymentStatus);
        }
    }


    private String requestPaymentStatus(String resourcePath) {
        if (resourcePath == null) {
            return null;
        }


        URL url;
        String urlString;
        HttpURLConnection connection = null;
        String paymentStatus = null;

        try {
           /* urlString = Constants.BASE_URL + "/status?resourcePath=" +
                    URLEncoder.encode(resourcePath, "UTF-8");*/

            urlString =   "https://eu-test.oppwa.com/v1/checkouts/"+checkoutID+"/payment?"+"entityId=8ac7a4c9855189310185534163f700c3";

          //  urlString = "https://eu-test.oppwa.com" + "/"+resourcePath+"?"+"entityId=8ac7a4ca86cc24f10186d44a32790655";

            Log.d(Constants.LOG_TAG, "Status request url: " + urlString);

            url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(Constants.CONNECTION_TIMEOUT);
            connection.setRequestProperty("Authorization","Bearer OGFjN2E0Yzk4NTUxODkzMTAxODU1MzQwZmQ3YzAwYmZ8cmZycmQ1cllwZQ==");


            JsonReader jsonReader = new JsonReader(
                    new InputStreamReader(connection.getInputStream(), "UTF-8"));

            jsonReader.beginObject();

            if (connection.getResponseCode()==200){
                paymentStatus = "OK";
                return paymentStatus;
            }


         /*   while (jsonReader.hasNext()) {
                if (connection.getResponseCode()==200){
                    paymentStatus = "Success";
                    break;
                }else {
                    jsonReader.skipValue();
                }
               *//* if (jsonReader.nextName().equals("paymentResult")) {
                    paymentStatus = jsonReader.nextString();
                } else {

                }*//*
            }*/

            //jsonReader.endObject();
           // jsonReader.close();

            Log.d(Constants.LOG_TAG, "Status: " + paymentStatus);
        } catch (Exception e) {
            e.printStackTrace();
            Log.e(Constants.LOG_TAG, "Error: ", e);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }

        return paymentStatus;
    }
}
