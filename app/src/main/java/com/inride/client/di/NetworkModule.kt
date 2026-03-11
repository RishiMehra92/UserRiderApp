package com.inride.client.di

 import com.google.gson.GsonBuilder
import android.content.Context
import com.inride.client.BuildConfig
import com.inride.client.core.network.AuthInterceptor
import com.inride.client.data.remote.ApiServiceNew
import com.inride.client.data.remote.GoogleMapsApiService
import com.inride.client.data.remote.OpenStreetApiService
import com.inride.client.data.remote.PolylineApiService
import com.inride.client.retrofit.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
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

    @Provides
    @Singleton
    fun provideOkHttpClient(@ApplicationContext context: Context): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(AuthInterceptor(context))
            // Dynamic base URL interceptor: rewrites every request to
            // the current Constants.BASE_URL so that runtime changes
            // (from Remote Config) are always picked up.
            .addInterceptor { chain ->
                val original = chain.request()
                val currentBaseUrl = Constants.BASE_URL
                if (!currentBaseUrl.isNullOrEmpty()) {
                    try {
                        val newBaseUrl = currentBaseUrl.toHttpUrl()
                        val newUrl = original.url.newBuilder()
                            .scheme(newBaseUrl.scheme)
                            .host(newBaseUrl.host)
                            .port(newBaseUrl.port)
                            .build()
                        val newRequest = original.newBuilder().url(newUrl).build()
                        android.util.Log.d("NEW_API_URL", newRequest.url.toString())
                        chain.proceed(newRequest)
                    } catch (e: IllegalArgumentException) {
                        android.util.Log.e("NEW_API_URL", "Invalid BASE_URL: $currentBaseUrl", e)
                        chain.proceed(original)
                    }
                } else {
                    android.util.Log.w("NEW_API_URL", "BASE_URL is empty, skipping request")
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

        // Use current BASE_URL if available, otherwise fall back to
        // LIVE_BASE_URL. The dynamic interceptor above rewrites every
        // request to the current Constants.BASE_URL at call time.
        val baseUrl = Constants.BASE_URL.takeUnless { it.isNullOrEmpty() }
            ?: Constants.LIVE_BASE_URL

        return Retrofit.Builder()
            .baseUrl(baseUrl)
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
