package com.inride.client.retrofit;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;


import androidx.annotation.RequiresApi;

import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.grapesnberries.curllogger.CurlLoggerInterceptor;
import com.inride.client.BuildConfig;
import com.inride.client.R;
import com.inride.client.Utils.MyApplication;
import com.inride.client.Utils.SSLHelper;
import com.inride.client.common.Preferences;
import com.inride.client.core.network.AuthInterceptor;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient extends Application {

    private static Retrofit retrofit = null;
    private static Retrofit retrofit2 = null;
    private static Retrofit retrofitOpenStreet = null;
    private static Retrofit retrofitOpenStreetPolyline = null;
    private static Retrofit retrofitGoogleMap = null;
    private static ApiClient instance;

    @Override
    public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            createChannels();
        }
    }
    public static synchronized ApiClient getInstance() {
        return instance;
    }

    public static Retrofit getClient() {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        if (BuildConfig.DEBUG) {
            interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        } else {
            interceptor.setLevel(HttpLoggingInterceptor.Level.NONE);
        }

        /*SSLContext sslContext = null;
        try {
            sslContext = SSLHelper.getSSLContext(MyApplication.getInstance().getmActivity(), R.raw.inride);
        } catch (Exception e) {
            e.printStackTrace();
        }*/


        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(interceptor)
                .addInterceptor(chain -> {
                    okhttp3.Request request = chain.request();
                    String url = request.url().toString();
                    android.util.Log.d("FULL_API_URL", url);
                    return chain.proceed(request);
                })
                //.sslSocketFactory(sslContext.getSocketFactory(), systemDefaultTrustManager())
                .addInterceptor(new CurlLoggerInterceptor())
                .addInterceptor(new AuthInterceptor(MyApplication.getInstance()))
                .readTimeout(30, TimeUnit.SECONDS)
                .connectTimeout(30, TimeUnit.SECONDS).build();

        Gson gson = new GsonBuilder()
                .setLenient()
                .create();



        retrofit = new Retrofit.Builder()
                .baseUrl(Constants.BASE_URL)
                // .baseUrl("http://15.184.5.248:5013/")
                //.baseUrl("https://engagement-test.inrideapp.com/")
                .addConverterFactory(GsonConverterFactory.create(gson))
                .client(client)
                .build();
        return retrofit;
    }

    public static Retrofit getOperatiorClient() {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        if (BuildConfig.DEBUG) {
            interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        } else {
            interceptor.setLevel(HttpLoggingInterceptor.Level.NONE);
        }

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(interceptor)
                .addInterceptor(chain -> {
                    okhttp3.Request request = chain.request();
                    String url = request.url().toString();
                    android.util.Log.d("FULL_API_URL", url);
                    return chain.proceed(request);
                })
                .addInterceptor(new CurlLoggerInterceptor())
                .addInterceptor(new AuthInterceptor(MyApplication.getInstance()))
                .readTimeout(8, TimeUnit.SECONDS)
                .connectTimeout(8, TimeUnit.SECONDS).build();

        Gson gson = new GsonBuilder()
                .setLenient()
                .create();

        retrofit = new Retrofit.Builder()
                .baseUrl(Constants.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .client(client)
                .build();
        return retrofit;
    }

    public static Retrofit getGoogleClient() {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        if (BuildConfig.DEBUG) {
            interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        } else {
            interceptor.setLevel(HttpLoggingInterceptor.Level.NONE);
        }

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(interceptor)
                .addInterceptor(chain -> {
                    okhttp3.Request request = chain.request();
                    String url = request.url().toString();
                    android.util.Log.d("FULL_API_URL", url);
                    return chain.proceed(request);
                })
                .addInterceptor(new CurlLoggerInterceptor())
                .addInterceptor(new AuthInterceptor(MyApplication.getInstance()))
                .readTimeout(20, TimeUnit.SECONDS)
                .connectTimeout(30, TimeUnit.SECONDS).build();

        retrofit = new Retrofit.Builder()
                .baseUrl(Constants.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .build();
        return retrofit;
    }

    public static Retrofit getOpenStreetClient() {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        if (BuildConfig.DEBUG) {
            interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        } else {
            interceptor.setLevel(HttpLoggingInterceptor.Level.NONE);
        }

        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(interceptor)
                .addInterceptor(chain -> {
                    okhttp3.Request request = chain.request();
                    String url = request.url().toString();
                    android.util.Log.d("FULL_API_URL", url);
                    return chain.proceed(request);
                })
                .addInterceptor(new CurlLoggerInterceptor())

                .readTimeout(20, TimeUnit.SECONDS)
                .connectTimeout(20, TimeUnit.SECONDS).build();

        retrofitOpenStreet = new Retrofit.Builder()
                .baseUrl(Constants.OPEN_STREET_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .build();
        return retrofitOpenStreet;
    }

    public static Retrofit getOpenStreetPolylineClient() {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        if (BuildConfig.DEBUG) {
            interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        } else {
            interceptor.setLevel(HttpLoggingInterceptor.Level.NONE);
        }

        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(interceptor)
                .addInterceptor(chain -> {
                    okhttp3.Request request = chain.request();
                    String url = request.url().toString();
                    android.util.Log.d("FULL_API_URL", url);
                    return chain.proceed(request);
                })
                .addInterceptor(new CurlLoggerInterceptor()).build();

        retrofitOpenStreetPolyline = new Retrofit.Builder()
                .baseUrl(Constants.OPEN_STREET_POLYLINE_URL)
                .addConverterFactory(GsonConverterFactory.create())

                .client(client)
                .build();
        return retrofitOpenStreetPolyline;
    }

    public static Retrofit getGoogleMapClient() {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        if (BuildConfig.DEBUG) {
            interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        } else {
            interceptor.setLevel(HttpLoggingInterceptor.Level.NONE);
        }

        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(interceptor).build();

        retrofitGoogleMap = new Retrofit.Builder()
                .baseUrl(Constants.GOOGLE_MAP_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .build();
        return retrofitGoogleMap;
    }

    public static Retrofit getRetrofit2() {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        if (BuildConfig.DEBUG) {
            interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        } else {
            interceptor.setLevel(HttpLoggingInterceptor.Level.NONE);
        }

        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(interceptor).build();

        retrofit2 = new Retrofit.Builder()
                .baseUrl(Constants.DEVSMP_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .build();
        return retrofit2;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private List<NotificationChannel> createChannels() {

        List<NotificationChannel> channels = new ArrayList<>();
        NotificationChannel generalChannel = new NotificationChannel(Constants.GENERAL_NOTIFICATION_ID, Constants.GENERAL_NOTIFICATION_NAME, NotificationManager.IMPORTANCE_DEFAULT);
        channels.add(generalChannel);
        return channels;
    }



    private static SSLContext createCertificate(InputStream trustedCertificateIS) throws CertificateException, IOException, KeyStoreException, KeyManagementException, NoSuchAlgorithmException{

        CertificateFactory cf = CertificateFactory.getInstance("X.509");
        Certificate ca;
        try {
            ca = cf.generateCertificate(trustedCertificateIS);
        } finally {
            trustedCertificateIS.close();
        }

        // creating a KeyStore containing our trusted CAs
        String keyStoreType = KeyStore.getDefaultType();
        KeyStore keyStore = KeyStore.getInstance(keyStoreType);
        keyStore.load(null, null);
        keyStore.setCertificateEntry("ca", ca);

        // creating a TrustManager that trusts the CAs in our KeyStore
        String tmfAlgorithm = TrustManagerFactory.getDefaultAlgorithm();
        TrustManagerFactory tmf = TrustManagerFactory.getInstance(tmfAlgorithm);
        tmf.init(keyStore);

        // creating an SSLSocketFactory that uses our TrustManager
        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, tmf.getTrustManagers(), null);
        return sslContext;

    }

    private static X509TrustManager systemDefaultTrustManager() {
        try {
            TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            trustManagerFactory.init((KeyStore) null);
            TrustManager[] trustManagers = trustManagerFactory.getTrustManagers();
            if (trustManagers.length != 1 || !(trustManagers[0] instanceof X509TrustManager)) {
                throw new IllegalStateException("Unexpected default trust managers:" + Arrays.toString(trustManagers));
            }
            return (X509TrustManager) trustManagers[0];
        } catch (GeneralSecurityException e) {
            throw new AssertionError(); // The system has no TLS. Just give up.
        }

    }

}