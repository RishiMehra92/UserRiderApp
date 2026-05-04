package com.inride.client.core.di

import android.content.Context
import com.google.gson.GsonBuilder
import com.inride.client.BuildConfig
import com.inride.client.core.common.Preferences
import com.inride.client.core.network.AuthInterceptor
import com.inride.client.core.network.CurlInterceptor
import com.inride.client.core.network.LocationValidationInterceptor
import com.inride.client.core.network.retrofit.ApiInterface
import com.inride.client.data.remote.GoogleMapsApiService
import com.inride.client.data.remote.OpenStreetApiService
import com.inride.client.data.remote.PolylineApiService
import com.inride.client.core.network.retrofit.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.ConnectionPool
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OpenStreetRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class GoogleMapsRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class PolylineRetrofit

/**
 * Hilt module providing network dependencies.
 *
 * BASE_URL comes from Firebase Remote Config (set in Splash).
 * ApiServiceNew is NOT a Singleton — Retrofit rebuilds automatically
 * when Constants.BASE_URL changes, same as legacy ApiClient.client.
 * No static/placeholder URLs.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private val connectionPool = ConnectionPool(10, 5, TimeUnit.MINUTES)
    private val gson = GsonBuilder().setLenient().create()

    // Cache: rebuild Retrofit only when BASE_URL actually changes
    @Volatile private var cachedBaseUrl: String = ""
    @Volatile private var cachedApiService: ApiInterface? = null

    // -----------------------------------------------------------------
    // OkHttpClient (Singleton — reuses TCP/TLS connections)
    // -----------------------------------------------------------------

    @Provides
    @Singleton
    fun provideOkHttpClient(@ApplicationContext context: Context): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG)
                HttpLoggingInterceptor.Level.BODY
            else
                HttpLoggingInterceptor.Level.NONE
        }

        val builder = OkHttpClient.Builder()
            .connectionPool(connectionPool)
            .addInterceptor(loggingInterceptor)
            .addInterceptor(AuthInterceptor(context))
            .addInterceptor(LocationValidationInterceptor())
            // Dynamic base URL interceptor — rewrites scheme, host, port AND path prefix.
            // Needed because ApiServiceNew endpoints use absolute paths ("/v8/general/...")
            // and Retrofit drops the base URL path for absolute endpoints.
            // e.g. BASE_URL = "https://api.inride-admin.com/engagement/"
            //      endpoint = "/v8/general/operater-settings"
            //      Without interceptor: https://api.inride-admin.com/v8/general/operater-settings (WRONG)
            //      With interceptor:    https://api.inride-admin.com/engagement/v8/general/operater-settings (CORRECT)
            .addInterceptor { chain ->
                val original = chain.request()
                val currentBaseUrl = Constants.BASE_URL
                if (!currentBaseUrl.isNullOrEmpty()) {
                    try {
                        val newBaseUrl = currentBaseUrl.toHttpUrl()
                        // Skip rewriting for @Url requests targeting external hosts
                        // (e.g. ORS polyline, Google Directions, SelfServer)
                        if (original.url.host != newBaseUrl.host) {
                            return@addInterceptor chain.proceed(original)
                        }
                        val basePath = newBaseUrl.encodedPath.trimEnd('/')
                        val originalPath = original.url.encodedPath

                        val finalPath = if (basePath.isNotEmpty() && basePath != "/") {
                            if (originalPath.startsWith("$basePath/") || originalPath == basePath) {
                                originalPath
                            } else {
                                basePath + originalPath
                            }
                        } else {
                            originalPath
                        }

                        val newUrl = original.url.newBuilder()
                            .scheme(newBaseUrl.scheme)
                            .host(newBaseUrl.host)
                            .port(newBaseUrl.port)
                            .encodedPath(finalPath)
                            .build()
                        val newRequest = original.newBuilder().url(newUrl).build()
                        if (BuildConfig.DEBUG) {
                            com.inride.client.core.util.AppLogger.create(NetworkModule::class.java).d("NEW_API_URL: ${newRequest.url}")
                        }
                        chain.proceed(newRequest)
                    } catch (e: IllegalArgumentException) {
                        com.inride.client.core.util.AppLogger.create(NetworkModule::class.java).e("Invalid BASE_URL: $currentBaseUrl", e)
                        chain.proceed(original)
                    }
                } else {
                    chain.proceed(original)
                }
            }
            .readTimeout(15, TimeUnit.SECONDS)
            .connectTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(CurlInterceptor())
                }
            }

        return builder.build()
    }

    // -----------------------------------------------------------------
    // ApiServiceNew — NOT Singleton.
    // Rebuilds Retrofit from Constants.BASE_URL (set by Splash via
    // Remote Config). Caches to avoid unnecessary rebuilds.
    // Same pattern as legacy ApiClient.client.
    // -----------------------------------------------------------------

    @Provides
    fun provideApiServiceNew(
        @ApplicationContext context: Context,
        okHttpClient: OkHttpClient
    ): ApiInterface {
        // Strictly follow Constants.BASE_URL as the single source of truth.
        // Restoration from Preferences is now handled in MyApplication.onCreate()
        // and updates from Remote Config in SplashScreenActivity.
        val currentUrl = Constants.BASE_URL.takeUnless { it.isNullOrEmpty() }
            ?: Constants.LIVE_BASE_URL.takeUnless { it.isNullOrEmpty() }
            ?: "https://api.inride.com/"

        // Return cached if BASE_URL hasn't changed
        if (currentUrl == cachedBaseUrl) {
            cachedApiService?.let { return it }
        }

        // BASE_URL changed or first call — rebuild Retrofit
        synchronized(NetworkModule) {
            if (currentUrl == cachedBaseUrl && cachedApiService != null) {
                return cachedApiService!!
            }
            val retrofit = Retrofit.Builder()
                .baseUrl(currentUrl)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .client(okHttpClient)
                .build()
            val service = retrofit.create(ApiInterface::class.java)
            cachedApiService = service
            cachedBaseUrl = currentUrl
            return service
        }
    }

    // -----------------------------------------------------------------
    // Lightweight client for OpenStreet / Google / Polyline
    // -----------------------------------------------------------------

    private fun buildLightClient(): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectionPool(connectionPool)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", "InRide-Android-Client")
                    .build()
                chain.proceed(request)
            }
            .addInterceptor(LocationValidationInterceptor())
            .readTimeout(15, TimeUnit.SECONDS)
            .connectTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)

        if (BuildConfig.DEBUG) {
            builder.addInterceptor(CurlInterceptor())
            builder.addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
        }

        return builder.build()
    }

    // -- OpenStreetMap Nominatim --

    @Provides
    @Singleton
    @OpenStreetRetrofit
    fun provideOpenStreetRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://nominatim.openstreetmap.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .client(buildLightClient())
            .build()
    }

    @Provides
    @Singleton
    fun provideOpenStreetApiService(@OpenStreetRetrofit retrofit: Retrofit): OpenStreetApiService {
        return retrofit.create(OpenStreetApiService::class.java)
    }

    // -- Google Maps Platform --

    @Provides
    @Singleton
    @GoogleMapsRetrofit
    fun provideGoogleMapsRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://maps.googleapis.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .client(buildLightClient())
            .build()
    }

    @Provides
    @Singleton
    fun provideGoogleMapsApiService(@GoogleMapsRetrofit retrofit: Retrofit): GoogleMapsApiService {
        return retrofit.create(GoogleMapsApiService::class.java)
    }

    // -- OpenStreetMap Polyline/Routing --

    @Provides
    @Singleton
    @PolylineRetrofit
    fun providePolylineRetrofit(): Retrofit {
        val baseUrl = Constants.POLYLINE_URL.takeIf { it.isNotBlank() }
            ?: Constants.OPEN_STREET_POLYLINE_URL
        return Retrofit.Builder()
            .baseUrl(Constants.ensureTrailingSlash(baseUrl))
            .addConverterFactory(GsonConverterFactory.create())
            .client(buildLightClient())
            .build()
    }

    @Provides
    @Singleton
    fun providePolylineApiService(@PolylineRetrofit retrofit: Retrofit): PolylineApiService {
        return retrofit.create(PolylineApiService::class.java)
    }
}
