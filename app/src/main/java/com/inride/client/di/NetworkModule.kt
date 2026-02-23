package com.inride.client.di

 import com.google.gson.GsonBuilder
import com.inride.client.BuildConfig
import com.inride.client.data.remote.ApiServiceNew
import com.inride.client.data.remote.GoogleMapsApiService
import com.inride.client.data.remote.OpenStreetApiService
import com.inride.client.data.remote.PolylineApiService
import com.inride.client.retrofit.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton

/**
 * Qualifier to distinguish the NEW Retrofit instance from the old one.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class NewRetrofit

/**
 * Qualifier for the OpenStreetMap Nominatim Retrofit instance.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OpenStreetRetrofit

/**
 * Qualifier for the Google Maps Platform Retrofit instance.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class GoogleMapsRetrofit

/**
 * Qualifier for the OpenStreetMap Polyline/Routing Retrofit instance.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class PolylineRetrofit

/**
 * Hilt module providing NEW network dependencies.
 * The old ApiClient / Retrofit remain completely UNTOUCHED.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /**
     * Placeholder used at Retrofit creation time. The dynamic base URL
     * interceptor below rewrites every request to use the current
     * [Constants.BASE_URL], which is updated at runtime via Firebase
     * Remote Config / SharedPreferences.
     */
    private const val PLACEHOLDER_BASE_URL = "http://localhost/"

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            // Dynamic base URL interceptor: rewrites every request to
            // the current Constants.BASE_URL so that runtime changes
            // (from Remote Config) are always picked up.
            .addInterceptor { chain ->
                val original = chain.request()
                val currentBaseUrl = Constants.BASE_URL
                if (!currentBaseUrl.isNullOrEmpty()) {
                    val newBaseUrl = currentBaseUrl.toHttpUrl()
                    val newUrl = original.url.newBuilder()
                        .scheme(newBaseUrl.scheme)
                        .host(newBaseUrl.host)
                        .port(newBaseUrl.port)
                        .build()
                    val newRequest = original.newBuilder().url(newUrl).build()
                    android.util.Log.d("NEW_API_URL", newRequest.url.toString())
                    chain.proceed(newRequest)
                } else {
                    android.util.Log.w("NEW_API_URL", "BASE_URL is empty, proceeding with original URL")
                    chain.proceed(original)
                }
            }
            .readTimeout(30, TimeUnit.SECONDS)
            .connectTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    @NewRetrofit
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        val gson = GsonBuilder()
            .setLenient()
            .create()

        // Uses a placeholder URL — the dynamic base URL interceptor in
        // OkHttpClient rewrites every request to Constants.BASE_URL.
        return Retrofit.Builder()
            .baseUrl(PLACEHOLDER_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .client(okHttpClient)
            .build()
    }

    @Provides
    @Singleton
    fun provideApiServiceNew(@NewRetrofit retrofit: Retrofit): ApiServiceNew {
        return retrofit.create(ApiServiceNew::class.java)
    }

    // ─────────────────────────────────────────────────────────────
    // OpenStreetMap Nominatim (separate base URL, no dynamic rewrite)
    // ─────────────────────────────────────────────────────────────

    private const val OPEN_STREET_BASE_URL = "https://nominatim.openstreetmap.org/"

    @Provides
    @Singleton
    @OpenStreetRetrofit
    fun provideOpenStreetRetrofit(): Retrofit {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .readTimeout(20, TimeUnit.SECONDS)
            .connectTimeout(20, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(OPEN_STREET_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
    }

    @Provides
    @Singleton
    fun provideOpenStreetApiService(@OpenStreetRetrofit retrofit: Retrofit): OpenStreetApiService {
        return retrofit.create(OpenStreetApiService::class.java)
    }

    // ─────────────────────────────────────────────────────────────
    // Google Maps Platform (separate base URL, no dynamic rewrite)
    // ─────────────────────────────────────────────────────────────

    private const val GOOGLE_MAPS_BASE_URL = "https://maps.googleapis.com/"

    @Provides
    @Singleton
    @GoogleMapsRetrofit
    fun provideGoogleMapsRetrofit(): Retrofit {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .readTimeout(20, TimeUnit.SECONDS)
            .connectTimeout(20, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(GOOGLE_MAPS_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
    }

    @Provides
    @Singleton
    fun provideGoogleMapsApiService(@GoogleMapsRetrofit retrofit: Retrofit): GoogleMapsApiService {
        return retrofit.create(GoogleMapsApiService::class.java)
    }

    // ─────────────────────────────────────────────────────────────
    // OpenStreetMap Polyline/Routing (separate base URL, no dynamic rewrite)
    // ─────────────────────────────────────────────────────────────

    private const val POLYLINE_BASE_URL = "https://routing.openstreetmap.de/"

    @Provides
    @Singleton
    @PolylineRetrofit
    fun providePolylineRetrofit(): Retrofit {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .readTimeout(20, TimeUnit.SECONDS)
            .connectTimeout(20, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(POLYLINE_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
    }

    @Provides
    @Singleton
    fun providePolylineApiService(@PolylineRetrofit retrofit: Retrofit): PolylineApiService {
        return retrofit.create(PolylineApiService::class.java)
    }
}
