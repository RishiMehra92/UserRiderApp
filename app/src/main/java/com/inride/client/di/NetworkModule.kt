package com.inride.client.di

import android.content.Context
import com.google.gson.GsonBuilder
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
annotation class NewRetrofit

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
 * Performance optimisations over the legacy ApiClient:
 * - Shared [ConnectionPool] (10 idle, 5 min keep-alive) across all clients
 * - Singleton OkHttpClient / Retrofit — TCP + TLS sessions reused
 * - Reduced connect/write timeouts (15 s) to fail faster on bad networks
 * - Debug-only interceptors stripped in release builds
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /** Shared pool so all Retrofit clients reuse TCP connections. */
    private val connectionPool = ConnectionPool(10, 5, TimeUnit.MINUTES)

    // ─────────────────────────────────────────────────────────────
    // Main API
    // ─────────────────────────────────────────────────────────────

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
            .connectionPool(connectionPool)
            .addInterceptor(loggingInterceptor)
            .addInterceptor(AuthInterceptor(context))
            // Dynamic base URL interceptor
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
                        if (BuildConfig.DEBUG) {
                            android.util.Log.d("NEW_API_URL", newRequest.url.toString())
                        }
                        chain.proceed(newRequest)
                    } catch (e: IllegalArgumentException) {
                        android.util.Log.e("NEW_API_URL", "Invalid BASE_URL: $currentBaseUrl", e)
                        chain.proceed(original)
                    }
                } else {
                    chain.proceed(original)
                }
            }
            .readTimeout(30, TimeUnit.SECONDS)
            .connectTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    @NewRetrofit
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        val gson = GsonBuilder().setLenient().create()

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
    // Lightweight client shared by OpenStreet / Google / Polyline
    // (no AuthInterceptor, no dynamic base URL rewrite)
    // ─────────────────────────────────────────────────────────────

    private fun buildLightClient(): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectionPool(connectionPool)
            .readTimeout(15, TimeUnit.SECONDS)
            .connectTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)

        if (BuildConfig.DEBUG) {
            builder.addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
        }

        return builder.build()
    }

    // ── OpenStreetMap Nominatim ──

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

    // ── Google Maps Platform ──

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

    // ── OpenStreetMap Polyline/Routing ──

    @Provides
    @Singleton
    @PolylineRetrofit
    fun providePolylineRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://routing.openstreetmap.de/")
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
