package com.inride.client.core.network

import android.content.Context
import com.inride.client.core.common.Preferences
import okhttp3.FormBody
import okhttp3.Interceptor
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.Response
import okio.Buffer
import com.google.gson.Gson
import com.google.gson.JsonObject

/**
 * Global OkHttp Interceptor that ensures the active app locale is always sent
 * in the request body (for POST/PUT/DELETE FormBody, Multipart, and JSON) and
 * as a query parameter for GET requests.
 */
class LocaleInterceptor(private val context: Context) : Interceptor {

    private val gson = Gson()

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val host = originalRequest.url.host

        // Skip adding locale to third-party endpoints (e.g. OpenStreetMap, Google Maps)
        val isThirdParty = host.contains("openstreetmap", ignoreCase = true) ||
                           host.contains("google", ignoreCase = true) ||
                           host.contains("googleapis", ignoreCase = true)

        if (isThirdParty) {
            return chain.proceed(originalRequest)
        }

        val locale = Preferences.get(context, Preferences.KEY_APP_LOCALE).takeIf { it.isNotEmpty() }
            ?: Preferences.get(context, Preferences.KEY_LANGUAGE).takeIf { it.isNotEmpty() }
            ?: "en"

        android.util.Log.d(
            "LOCALE_FLOW",
            "event=api_params\n" +
            "api_name=${originalRequest.url.encodedPath}\n" +
            "locale_sent=$locale\n" +
            "source=APP_SELECTED_LOCALE"
        )

        var request = originalRequest

        // 1. For GET requests, ensure "locale" is present in the query parameters
        if (request.method == "GET") {
            val url = request.url
            if (url.queryParameter("locale") == null) {
                val newUrl = url.newBuilder()
                    .addQueryParameter("locale", locale)
                    .build()
                request = request.newBuilder().url(newUrl).build()
            }
            return chain.proceed(request)
        }

        // 2. For POST/PUT/DELETE requests, inject "locale" into the request body
        if (request.method == "POST" || request.method == "PUT" || request.method == "DELETE") {
            val body = request.body
            if (body != null) {
                try {
                    when (body) {
                        is FormBody -> {
                            val newFormBuilder = FormBody.Builder()
                            var localeAlreadyExists = false
                            for (i in 0 until body.size) {
                                val name = body.name(i)
                                val value = body.value(i)
                                if (name == "locale") {
                                    localeAlreadyExists = true
                                    newFormBuilder.add(name, locale)
                                } else {
                                    newFormBuilder.add(name, value)
                                }
                            }
                            if (!localeAlreadyExists) {
                                newFormBuilder.add("locale", locale)
                            }
                            request = request.newBuilder()
                                .method(request.method, newFormBuilder.build())
                                .build()
                        }
                        is MultipartBody -> {
                            val newMultipartBuilder = MultipartBody.Builder()
                                .setType(body.type)
                            for (part in body.parts) {
                                newMultipartBuilder.addPart(part)
                            }
                            newMultipartBuilder.addFormDataPart("locale", locale)
                            request = request.newBuilder()
                                .method(request.method, newMultipartBuilder.build())
                                .build()
                        }
                        else -> {
                            val contentType = body.contentType()
                            if (contentType != null && contentType.subtype.contains("json", ignoreCase = true)) {
                                val buffer = Buffer()
                                body.writeTo(buffer)
                                val originalJsonStr = buffer.readUtf8()

                                val jsonObject = try {
                                    gson.fromJson(originalJsonStr, JsonObject::class.java) ?: JsonObject()
                                } catch (_: Exception) {
                                    JsonObject()
                                }

                                jsonObject.addProperty("locale", locale)
                                val newJsonStr = gson.toJson(jsonObject)

                                val newBody = RequestBody.create(contentType, newJsonStr)
                                request = request.newBuilder()
                                    .method(request.method, newBody)
                                    .build()
                            }
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            } else {
                // If there is no body, but it is a POST/PUT/DELETE request, we can add an empty FormBody with locale
                try {
                    val newBody = FormBody.Builder().add("locale", locale).build()
                    request = request.newBuilder()
                        .method(request.method, newBody)
                        .build()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        return chain.proceed(request)
    }
}
