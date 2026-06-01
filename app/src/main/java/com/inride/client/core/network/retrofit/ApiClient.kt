package com.inride.client.core.network.retrofit

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.grapesnberries.curllogger.CurlLoggerInterceptor
import com.inride.client.core.util.AppLogger
import androidx.annotation.RequiresApi
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.inride.client.BuildConfig
import com.inride.client.core.network.AuthInterceptor
import com.inride.client.core.network.LocaleInterceptor
import com.inride.client.core.network.LocationValidationInterceptor
import com.inride.client.core.util.MyApplication.Companion.getInstance
import okhttp3.ConnectionPool
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import kotlin.concurrent.Volatile

/**
 * Singleton-based API client. OkHttpClient instances are created once
 * and reused so that TCP connections, TLS sessions, and the connection
 * pool are shared across all API calls — dramatically reducing latency.
 */
class ApiClient : Application() {
    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            createChannels()
        }
    }

    // ═══════════════════════════════════════════════════════════════
    //  Notification channels
    // ═══════════════════════════════════════════════════════════════
    @RequiresApi(api = Build.VERSION_CODES.O)
    private fun createChannels(): MutableList<NotificationChannel?> {
        val channels: MutableList<NotificationChannel?> = ArrayList<NotificationChannel?>()
        val generalChannel = NotificationChannel(
            Constants.GENERAL_NOTIFICATION_ID,
            Constants.GENERAL_NOTIFICATION_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        )
        channels.add(generalChannel)
        return channels
    }

    companion object {
        private val logger = AppLogger.create<ApiClient>()
        // ── Cached singletons ──
        @Volatile
        private var sMainClient: OkHttpClient? = null

        @Volatile
        private var sOperatorClient: OkHttpClient? = null

        @Volatile
        private var sGoogleClient: OkHttpClient? = null

        @Volatile
        private var sOpenStreetClient: OkHttpClient? = null

        @Volatile
        private var sLightClient: OkHttpClient? = null

        @Volatile
        private var sRetrofit: Retrofit? = null

        @Volatile
        private var sRetrofit2: Retrofit? = null

        @Volatile
        private var sRetrofitOpenStreet: Retrofit? = null

        @Volatile
        private var sRetrofitOpenStreetPolyline: Retrofit? = null

        @Volatile
        private var sRetrofitGoogleMap: Retrofit? = null

        // Track BASE_URL used to build sRetrofit so we can rebuild on change
        @Volatile
        private var sRetrofitBaseUrl = ""

        private val sGson: Gson = GsonBuilder().setLenient().create()

        // Shared connection pool: 10 idle connections, 5 min keep-alive
        private val sConnectionPool = ConnectionPool(10, 5, TimeUnit.MINUTES)

        @get:Synchronized
        val instance: ApiClient? = null

        // ═══════════════════════════════════════════════════════════════
        //  Shared logging interceptor (reusable)
        // ═══════════════════════════════════════════════════════════════
        private fun createLoggingInterceptor(): HttpLoggingInterceptor {
            val interceptor = HttpLoggingInterceptor()
           // interceptor.setLevel(if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE)
            interceptor.setLevel(  HttpLoggingInterceptor.Level.BODY)
            return interceptor
        }

        /**
         * Returns a valid HTTP(S) base URL for Retrofit, with trailing slash.
         * Fallback order:
         * 1) in-memory [Constants.BASE_URL]
         * 2) persisted [Preferences.REMOTE_BASE_URL]
         * 3) hardcoded [Constants.LIVE_BASE_URL]
         */
        private fun resolveSafeBaseUrl(): String {
            val appContext = getInstance().applicationContext
            val inMemory = Constants.BASE_URL.trim()
            val persisted = com.inride.client.core.common.Preferences.get(
                appContext,
                com.inride.client.core.common.Preferences.REMOTE_BASE_URL
            ).trim()

            val candidate = when {
                inMemory.isNotBlank() -> inMemory
                persisted.isNotBlank() -> persisted
                else -> Constants.LIVE_BASE_URL
            }

            val normalized = Constants.ensureTrailingSlash(candidate)
            val parsed = normalized.toHttpUrlOrNull()
            if (parsed == null || (parsed.scheme != "http" && parsed.scheme != "https")) {
                val fallback = Constants.ensureTrailingSlash(Constants.LIVE_BASE_URL)
                logger.e("Invalid BASE_URL '$normalized'. Falling back to '$fallback'")
                Constants.updateBaseUrl(appContext, fallback)
                return fallback
            }

            if (Constants.BASE_URL != normalized) {
                Constants.updateBaseUrl(appContext, normalized)
            }
            return normalized
        }

        // ═══════════════════════════════════════════════════════════════
        //  Main API client (30 s timeouts)
        // ═══════════════════════════════════════════════════════════════
        /**
         * Path-rewriting interceptor: reads Constants.BASE_URL at each request
         * and prepends its path to the endpoint path.
         * e.g. BASE_URL = ".../engagement/" + endpoint "/v8/..." → ".../engagement/v8/..."
         */
        private fun createBasePathInterceptor(): Interceptor {
            return Interceptor { chain: Interceptor.Chain? ->
                val original = chain!!.request()
                val originalUrl = original.url.toString()
                val currentBaseUrl = Constants.BASE_URL
                if (!currentBaseUrl.isNullOrEmpty()) {
                    try {
                        val newBaseUrl = currentBaseUrl.toHttpUrlOrNull()
                        if (newBaseUrl != null) {
                            val host = original.url.host
                            val isInternalHost = host.contains("inride", ignoreCase = true) || 
                                                 host.contains("nextgrow", ignoreCase = true) || 
                                                 host.contains("bee-ride", ignoreCase = true) ||
                                                 host == newBaseUrl.host
                            
                            if (isInternalHost) {
                                val pathOrig = original.url.encodedPath
                                var path = pathOrig

                                // Safety check: Collapse any doubled /engagement/ segments
                                if (path.contains("/engagement/engagement/")) {
                                    path = path.replace("/engagement/engagement/", "/engagement/")
                                }

                                val newUrl = original.url.newBuilder()
                                    .scheme(newBaseUrl.scheme)
                                    .host(newBaseUrl.host)
                                    .port(newBaseUrl.port)
                                    .encodedPath(path)
                                    .build()

                                return@Interceptor chain.proceed(original.newBuilder().url(newUrl).build())
                            }
                        }
                    } catch (e: Exception) {
                        logger.e("Intercept error", e)
                    }
                }
                chain.proceed(original)
            }
        }

        private val mainOkHttpClient: OkHttpClient?
            get() {
                if (sMainClient == null) {
                    synchronized(ApiClient::class.java) {
                        if (sMainClient == null) {
                            val builder: OkHttpClient.Builder =
                                OkHttpClient.Builder()
                                    .connectionPool(sConnectionPool)
                                    .addInterceptor(createLoggingInterceptor())
                                    .addInterceptor(AuthInterceptor(getInstance()))
                                    .addInterceptor(LocaleInterceptor(getInstance()))
                                    .addInterceptor(LocationValidationInterceptor())
                                    .addInterceptor(createBasePathInterceptor())
                                    .readTimeout(15, TimeUnit.SECONDS)
                                    .connectTimeout(10, TimeUnit.SECONDS)
                                    .writeTimeout(10, TimeUnit.SECONDS)

                            // Debug-only interceptors
                            if (BuildConfig.DEBUG) {
                                builder.addInterceptor(CurlLoggerInterceptor())
                                builder.addInterceptor(Interceptor { chain: Interceptor.Chain? ->
                                    val request = chain!!.request()
                                    logger.d("FULL_API_URL: ${request.url}")
                                    chain.proceed(request)
                                })
                            }

                            sMainClient = builder.build()
                        }
                    }
                }
                return sMainClient
            }

        @JvmStatic
        val client: Retrofit
            get() {
                val currentBase = resolveSafeBaseUrl()
                // Rebuild only if BASE_URL changed (e.g. Remote Config update)
                if (sRetrofit == null || currentBase != sRetrofitBaseUrl) {
                    synchronized(ApiClient::class.java) {
                        if (sRetrofit == null || currentBase != sRetrofitBaseUrl) {
                            sRetrofit = Retrofit.Builder()
                                .baseUrl(currentBase)
                                .addConverterFactory(GsonConverterFactory.create(sGson))
                                .client(mainOkHttpClient)
                                .build()
                            sRetrofitBaseUrl = currentBase
                        }
                    }
                }
                return sRetrofit!!
            }

        private val operatorOkHttpClient: OkHttpClient?
            // ═══════════════════════════════════════════════════════════════
            get() {
                if (sOperatorClient == null) {
                    synchronized(ApiClient::class.java) {
                        if (sOperatorClient == null) {
                            val builder: OkHttpClient.Builder =
                                OkHttpClient.Builder()
                                    .connectionPool(sConnectionPool)
                                    .addInterceptor(createLoggingInterceptor())
                                    .addInterceptor(AuthInterceptor(getInstance()))
                                    .addInterceptor(LocaleInterceptor(getInstance()))
                                    .addInterceptor(LocationValidationInterceptor())
                                    .addInterceptor(createBasePathInterceptor())
                                    .readTimeout(8, TimeUnit.SECONDS)
                                    .connectTimeout(8, TimeUnit.SECONDS)
                                    .writeTimeout(8, TimeUnit.SECONDS)

                            if (BuildConfig.DEBUG) {
                                builder.addInterceptor(CurlLoggerInterceptor())
                                builder.addInterceptor(Interceptor { chain: Interceptor.Chain? ->
                                    logger.d("FULL_API_URL: ${chain!!.request().url}")
                                    chain.proceed(chain.request())
                                })
                            }

                            sOperatorClient = builder.build()
                        }
                    }
                }
                return sOperatorClient
            }

        val operatiorClient: Retrofit
            get() =// Shares same base URL as main client
                Retrofit.Builder()
                    .baseUrl(Constants.BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create(sGson))
                    .client(operatorOkHttpClient)
                    .build()

        private val googleOkHttpClient: OkHttpClient?
            // ═══════════════════════════════════════════════════════════════
            get() {
                if (sGoogleClient == null) {
                    synchronized(ApiClient::class.java) {
                        if (sGoogleClient == null) {
                            val builder: OkHttpClient.Builder =
                                OkHttpClient.Builder()
                                    .connectionPool(sConnectionPool)
                                    .addInterceptor(createLoggingInterceptor())
                                    .addInterceptor(AuthInterceptor(getInstance()))
                                    .addInterceptor(LocaleInterceptor(getInstance()))
                                    .addInterceptor(LocationValidationInterceptor())
                                    .addInterceptor(createBasePathInterceptor())
                                    .readTimeout(20, TimeUnit.SECONDS)
                                    .connectTimeout(15, TimeUnit.SECONDS)
                                    .writeTimeout(15, TimeUnit.SECONDS)

                            if (BuildConfig.DEBUG) {
                                builder.addInterceptor(CurlLoggerInterceptor())
                                builder.addInterceptor(Interceptor { chain: Interceptor.Chain? ->
                                    logger.d("FULL_API_URL: ${chain!!.request().url}")
                                    chain.proceed(chain.request())
                                })
                            }

                            sGoogleClient = builder.build()
                        }
                    }
                }
                return sGoogleClient
            }

        val googleClient: Retrofit
            get() = Retrofit.Builder()
                .baseUrl(Constants.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create(sGson))
                .client(googleOkHttpClient)
                .build()

        private val lightOkHttpClient: OkHttpClient?
            // ═══════════════════════════════════════════════════════════════
            get() {
                if (sLightClient == null) {
                    synchronized(ApiClient::class.java) {
                        if (sLightClient == null) {
                            val builder: OkHttpClient.Builder =
                                OkHttpClient.Builder()
                                    .connectionPool(sConnectionPool)
                                    .addInterceptor(createLoggingInterceptor())
                                    .addInterceptor { chain ->
                                        val req = chain.request()
                                        val host = req.url.host
                                        val requestBuilder = req.newBuilder()

                                        // Public Nominatim requires an identifying User-Agent.
                                        if (host.contains("nominatim.openstreetmap.org", ignoreCase = true)) {
                                            requestBuilder
                                                .header("User-Agent", "InRideCustomerAndroid/1.0 (info@in-ride.com)")
                                                .header("Referer", "https://in-ride.com")
                                        }

                                        chain.proceed(requestBuilder.build())
                                    }
                                    .addInterceptor(LocaleInterceptor(getInstance()))
                                    .addInterceptor(LocationValidationInterceptor())
                                    .readTimeout(20, TimeUnit.SECONDS)
                                    .connectTimeout(15, TimeUnit.SECONDS)
                                    .writeTimeout(15, TimeUnit.SECONDS)

                            if (BuildConfig.DEBUG) {
                                builder.addInterceptor(CurlLoggerInterceptor())
                                builder.addInterceptor(Interceptor { chain: Interceptor.Chain? ->
                                    logger.d("FULL_API_URL: ${chain!!.request().url}")
                                    chain.proceed(chain.request())
                                })
                            }

                            sLightClient = builder.build()
                        }
                    }
                }
                return sLightClient
            }

        val openStreetClient: Retrofit
            get() {
                if (sRetrofitOpenStreet == null) {
                    synchronized(ApiClient::class.java) {
                        if (sRetrofitOpenStreet == null) {
                            sRetrofitOpenStreet = Retrofit.Builder()
                                .baseUrl(Constants.OPEN_STREET_URL)
                                .addConverterFactory(GsonConverterFactory.create())
                                .client(lightOkHttpClient)
                                .build()
                        }
                    }
                }
                return sRetrofitOpenStreet!!
            }

        /**
         * Polyline Retrofit client — uses dynamic [Constants.POLYLINE_URL] from remote config.
         * Rebuilds if the URL has changed since the last build; otherwise returns the cached instance.
         * Falls back to [Constants.OPEN_STREET_POLYLINE_URL] if POLYLINE_URL is blank.
         */
        private var sPolylineBaseUrl: String? = null

        val openStreetPolylineClient: Retrofit
            get() {
                val currentUrl = Constants.POLYLINE_URL.takeIf { it.isNotBlank() }
                    ?: Constants.OPEN_STREET_POLYLINE_URL
                val safeUrl = Constants.ensureTrailingSlash(currentUrl)

                if (sRetrofitOpenStreetPolyline == null || sPolylineBaseUrl != safeUrl) {
                    synchronized(ApiClient::class.java) {
                        if (sRetrofitOpenStreetPolyline == null || sPolylineBaseUrl != safeUrl) {
                            sRetrofitOpenStreetPolyline = Retrofit.Builder()
                                .baseUrl(safeUrl)
                                .addConverterFactory(GsonConverterFactory.create())
                                .client(lightOkHttpClient)
                                .build()
                            sPolylineBaseUrl = safeUrl
                        }
                    }
                }
                return sRetrofitOpenStreetPolyline!!
            }

        val googleMapClient: Retrofit
            get() {
                if (sRetrofitGoogleMap == null) {
                    synchronized(ApiClient::class.java) {
                        if (sRetrofitGoogleMap == null) {
                            sRetrofitGoogleMap = Retrofit.Builder()
                                .baseUrl(Constants.GOOGLE_MAP_URL)
                                .addConverterFactory(GsonConverterFactory.create())
                                .client(lightOkHttpClient)
                                .build()
                        }
                    }
                }
                return sRetrofitGoogleMap!!
            }

        val retrofit2: Retrofit
            get() {
                if (sRetrofit2 == null) {
                    synchronized(ApiClient::class.java) {
                        if (sRetrofit2 == null) {
                            sRetrofit2 = Retrofit.Builder()
                                .baseUrl(Constants.DEVSMP_URL)
                                .addConverterFactory(GsonConverterFactory.create())
                                .client(lightOkHttpClient)
                                .build()
                        }
                    }
                }
                return sRetrofit2!!
            }
    }
}
