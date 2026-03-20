package com.inride.client.core.network.retrofit;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

import androidx.annotation.RequiresApi;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.ConnectionPool;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.inride.client.BuildConfig;
import com.inride.client.core.util.MyApplication;
import com.inride.client.core.network.AuthInterceptor;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Singleton-based API client. OkHttpClient instances are created once
 * and reused so that TCP connections, TLS sessions, and the connection
 * pool are shared across all API calls — dramatically reducing latency.
 */
public class ApiClient extends Application {

    // ── Cached singletons ──
    private static volatile OkHttpClient sMainClient;
    private static volatile OkHttpClient sOperatorClient;
    private static volatile OkHttpClient sGoogleClient;
    private static volatile OkHttpClient sOpenStreetClient;
    private static volatile OkHttpClient sLightClient;

    private static volatile Retrofit sRetrofit;
    private static volatile Retrofit sRetrofit2;
    private static volatile Retrofit sRetrofitOpenStreet;
    private static volatile Retrofit sRetrofitOpenStreetPolyline;
    private static volatile Retrofit sRetrofitGoogleMap;

    // Track BASE_URL used to build sRetrofit so we can rebuild on change
    private static volatile String sRetrofitBaseUrl = "";

    private static final Gson sGson = new GsonBuilder().setLenient().create();

    // Shared connection pool: 10 idle connections, 5 min keep-alive
    private static final ConnectionPool sConnectionPool =
            new ConnectionPool(10, 5, TimeUnit.MINUTES);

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

    // ═══════════════════════════════════════════════════════════════
    //  Shared logging interceptor (reusable)
    // ═══════════════════════════════════════════════════════════════

    private static HttpLoggingInterceptor createLoggingInterceptor() {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        interceptor.setLevel(BuildConfig.DEBUG
                ? HttpLoggingInterceptor.Level.BODY
                : HttpLoggingInterceptor.Level.NONE);
        return interceptor;
    }

    // ═══════════════════════════════════════════════════════════════
    //  Main API client (30 s timeouts)
    // ═══════════════════════════════════════════════════════════════

    /**
     * Path-rewriting interceptor: reads Constants.BASE_URL at each request
     * and prepends its path to the endpoint path.
     * e.g. BASE_URL = ".../engagement/" + endpoint "/v8/..." → ".../engagement/v8/..."
     */
    private static okhttp3.Interceptor createBasePathInterceptor() {
        return chain -> {
            okhttp3.Request original = chain.request();
            String currentBaseUrl = Constants.BASE_URL;
            if (currentBaseUrl != null && !currentBaseUrl.isEmpty()) {
                try {
                    okhttp3.HttpUrl newBaseUrl = okhttp3.HttpUrl.parse(currentBaseUrl);
                    if (newBaseUrl != null) {
                        String basePath = newBaseUrl.encodedPath();
                        if (basePath.endsWith("/")) {
                            basePath = basePath.substring(0, basePath.length() - 1);
                        }
                        String originalPath = original.url().encodedPath();
                        String finalPath;
                        if (basePath.length() > 0 && !basePath.equals("/")) {
                            finalPath = basePath + originalPath;
                        } else {
                            finalPath = originalPath;
                        }
                        okhttp3.HttpUrl newUrl = original.url().newBuilder()
                                .scheme(newBaseUrl.scheme())
                                .host(newBaseUrl.host())
                                .port(newBaseUrl.port())
                                .encodedPath(finalPath)
                                .build();
                        okhttp3.Request newRequest = original.newBuilder().url(newUrl).build();
                        return chain.proceed(newRequest);
                    }
                } catch (Exception e) {
                    android.util.Log.e("ApiClient", "Invalid BASE_URL: " + currentBaseUrl, e);
                }
            }
            return chain.proceed(original);
        };
    }

    private static OkHttpClient getMainOkHttpClient() {
        if (sMainClient == null) {
            synchronized (ApiClient.class) {
                if (sMainClient == null) {
                    OkHttpClient.Builder builder = new OkHttpClient.Builder()
                            .connectionPool(sConnectionPool)
                            .addInterceptor(createLoggingInterceptor())
                            .addInterceptor(new AuthInterceptor(MyApplication.getInstance()))
                            .addInterceptor(createBasePathInterceptor())
                            .readTimeout(15, TimeUnit.SECONDS)
                            .connectTimeout(10, TimeUnit.SECONDS)
                            .writeTimeout(10, TimeUnit.SECONDS);

                    // Debug-only interceptors
                    if (BuildConfig.DEBUG) {
                        builder.addInterceptor(chain -> {
                            okhttp3.Request request = chain.request();
                            android.util.Log.d("FULL_API_URL", request.url().toString());
                            return chain.proceed(request);
                        });
                    }

                    sMainClient = builder.build();
                }
            }
        }
        return sMainClient;
    }

    public static Retrofit getClient() {
        String currentBase = Constants.BASE_URL;
        // Rebuild only if BASE_URL changed (e.g. Remote Config update)
        if (sRetrofit == null || !currentBase.equals(sRetrofitBaseUrl)) {
            synchronized (ApiClient.class) {
                if (sRetrofit == null || !currentBase.equals(sRetrofitBaseUrl)) {
                    sRetrofit = new Retrofit.Builder()
                            .baseUrl(currentBase)
                            .addConverterFactory(GsonConverterFactory.create(sGson))
                            .client(getMainOkHttpClient())
                            .build();
                    sRetrofitBaseUrl = currentBase;
                }
            }
        }
        return sRetrofit;
    }

    // ═══════════════════════════════════════════════════════════════
    //  Operator client (fast 8 s timeouts)
    // ═══════════════════════════════════════════════════════════════

    private static OkHttpClient getOperatorOkHttpClient() {
        if (sOperatorClient == null) {
            synchronized (ApiClient.class) {
                if (sOperatorClient == null) {
                    OkHttpClient.Builder builder = new OkHttpClient.Builder()
                            .connectionPool(sConnectionPool)
                            .addInterceptor(createLoggingInterceptor())
                            .addInterceptor(new AuthInterceptor(MyApplication.getInstance()))
                            .addInterceptor(createBasePathInterceptor())
                            .readTimeout(8, TimeUnit.SECONDS)
                            .connectTimeout(8, TimeUnit.SECONDS)
                            .writeTimeout(8, TimeUnit.SECONDS);

                    if (BuildConfig.DEBUG) {
                        builder.addInterceptor(chain -> {
                            android.util.Log.d("FULL_API_URL", chain.request().url().toString());
                            return chain.proceed(chain.request());
                        });
                    }

                    sOperatorClient = builder.build();
                }
            }
        }
        return sOperatorClient;
    }

    public static Retrofit getOperatiorClient() {
        // Shares same base URL as main client
        return new Retrofit.Builder()
                .baseUrl(Constants.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create(sGson))
                .client(getOperatorOkHttpClient())
                .build();
    }

    // ═══════════════════════════════════════════════════════════════
    //  Google client (20 s read, 15 s connect)
    // ═══════════════════════════════════════════════════════════════

    private static OkHttpClient getGoogleOkHttpClient() {
        if (sGoogleClient == null) {
            synchronized (ApiClient.class) {
                if (sGoogleClient == null) {
                    OkHttpClient.Builder builder = new OkHttpClient.Builder()
                            .connectionPool(sConnectionPool)
                            .addInterceptor(createLoggingInterceptor())
                            .addInterceptor(new AuthInterceptor(MyApplication.getInstance()))
                            .addInterceptor(createBasePathInterceptor())
                            .readTimeout(20, TimeUnit.SECONDS)
                            .connectTimeout(15, TimeUnit.SECONDS)
                            .writeTimeout(15, TimeUnit.SECONDS);

                    if (BuildConfig.DEBUG) {
                        builder.addInterceptor(chain -> {
                            android.util.Log.d("FULL_API_URL", chain.request().url().toString());
                            return chain.proceed(chain.request());
                        });
                    }

                    sGoogleClient = builder.build();
                }
            }
        }
        return sGoogleClient;
    }

    public static Retrofit getGoogleClient() {
        return new Retrofit.Builder()
                .baseUrl(Constants.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create(sGson))
                .client(getGoogleOkHttpClient())
                .build();
    }

    // ═══════════════════════════════════════════════════════════════
    //  OpenStreet clients (shared lightweight OkHttpClient, no auth)
    // ═══════════════════════════════════════════════════════════════

    private static OkHttpClient getLightOkHttpClient() {
        if (sLightClient == null) {
            synchronized (ApiClient.class) {
                if (sLightClient == null) {
                    OkHttpClient.Builder builder = new OkHttpClient.Builder()
                            .connectionPool(sConnectionPool)
                            .addInterceptor(createLoggingInterceptor())
                            .readTimeout(20, TimeUnit.SECONDS)
                            .connectTimeout(15, TimeUnit.SECONDS)
                            .writeTimeout(15, TimeUnit.SECONDS);

                    if (BuildConfig.DEBUG) {
                        builder.addInterceptor(chain -> {
                            android.util.Log.d("FULL_API_URL", chain.request().url().toString());
                            return chain.proceed(chain.request());
                        });
                    }

                    sLightClient = builder.build();
                }
            }
        }
        return sLightClient;
    }

    public static Retrofit getOpenStreetClient() {
        if (sRetrofitOpenStreet == null) {
            synchronized (ApiClient.class) {
                if (sRetrofitOpenStreet == null) {
                    sRetrofitOpenStreet = new Retrofit.Builder()
                            .baseUrl(Constants.OPEN_STREET_URL)
                            .addConverterFactory(GsonConverterFactory.create())
                            .client(getLightOkHttpClient())
                            .build();
                }
            }
        }
        return sRetrofitOpenStreet;
    }

    public static Retrofit getOpenStreetPolylineClient() {
        if (sRetrofitOpenStreetPolyline == null) {
            synchronized (ApiClient.class) {
                if (sRetrofitOpenStreetPolyline == null) {
                    sRetrofitOpenStreetPolyline = new Retrofit.Builder()
                            .baseUrl(Constants.OPEN_STREET_POLYLINE_URL)
                            .addConverterFactory(GsonConverterFactory.create())
                            .client(getLightOkHttpClient())
                            .build();
                }
            }
        }
        return sRetrofitOpenStreetPolyline;
    }

    public static Retrofit getGoogleMapClient() {
        if (sRetrofitGoogleMap == null) {
            synchronized (ApiClient.class) {
                if (sRetrofitGoogleMap == null) {
                    sRetrofitGoogleMap = new Retrofit.Builder()
                            .baseUrl(Constants.GOOGLE_MAP_URL)
                            .addConverterFactory(GsonConverterFactory.create())
                            .client(getLightOkHttpClient())
                            .build();
                }
            }
        }
        return sRetrofitGoogleMap;
    }

    public static Retrofit getRetrofit2() {
        if (sRetrofit2 == null) {
            synchronized (ApiClient.class) {
                if (sRetrofit2 == null) {
                    sRetrofit2 = new Retrofit.Builder()
                            .baseUrl(Constants.DEVSMP_URL)
                            .addConverterFactory(GsonConverterFactory.create())
                            .client(getLightOkHttpClient())
                            .build();
                }
            }
        }
        return sRetrofit2;
    }

    // ═══════════════════════════════════════════════════════════════
    //  Notification channels
    // ═══════════════════════════════════════════════════════════════

    @RequiresApi(api = Build.VERSION_CODES.O)
    private List<NotificationChannel> createChannels() {
        List<NotificationChannel> channels = new ArrayList<>();
        NotificationChannel generalChannel = new NotificationChannel(
                Constants.GENERAL_NOTIFICATION_ID,
                Constants.GENERAL_NOTIFICATION_NAME,
                NotificationManager.IMPORTANCE_DEFAULT);
        channels.add(generalChannel);
        return channels;
    }
}
