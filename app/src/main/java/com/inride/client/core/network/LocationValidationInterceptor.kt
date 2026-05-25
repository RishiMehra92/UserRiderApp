package com.inride.client.core.network

import com.google.gson.JsonElement
import com.google.gson.JsonParser
import com.inride.client.core.util.AppLogger
import com.inride.client.core.util.LocationGuard
import okhttp3.FormBody
import okhttp3.Interceptor
import okhttp3.MediaType
import okhttp3.Response
import okio.Buffer
import java.io.IOException
import java.net.URLDecoder

class LocationValidationInterceptor : Interceptor {
    private val logger = AppLogger.create<LocationValidationInterceptor>()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        // Whitelist public auth/settings endpoints to allow the login flow to proceed
        // even if GPS coordinates haven't resolved yet.
        val isWhitelisted = path.contains("/v8/general/operater-settings") ||
                path.contains("generate_login_otp") ||
                path.contains("login_using_access_token") ||
                path.contains("verify_otp") ||
                path.contains("customer/login")

        if (isWhitelisted) {
            return chain.proceed(request)
        }
        val invalidField = findInvalidLocationField(request)
        if (invalidField != null) {
            val message = "Blocked API call due to invalid coordinates: $invalidField url=${request.url}"
            logger.w(message)
            com.inride.client.core.util.LogRepository.addLog("ERROR", "LocationValidationInterceptor", message)
            throw IOException(message)
        }
        return chain.proceed(request)
    }

    private fun findInvalidLocationField(request: okhttp3.Request): String? {
        request.url.queryParameterNames.forEach { key ->
            val value = request.url.queryParameter(key)
            validateCoordinateEntry(key, value)?.let { return it }
        }

        val body = request.body ?: return null

        if (body is FormBody) {
            for (index in 0 until body.size) {
                validateCoordinateEntry(body.name(index), body.value(index))?.let { return it }
            }
            return null
        }

        if (body.isOneShot()) return null

        val rawBody = try {
            val buffer = Buffer()
            body.writeTo(buffer)
            buffer.readUtf8()
        } catch (_: Exception) {
            return null
        }

        if (rawBody.isBlank()) return null

        if (isJsonBody(body.contentType())) {
            return validateJsonBody(rawBody)
        }

        if (isFormEncodedBody(body.contentType())) {
            return validateFormEncodedBody(rawBody)
        }

        return null
    }

    private fun isJsonBody(contentType: MediaType?): Boolean {
        return contentType?.subtype?.contains("json", ignoreCase = true) == true
    }

    private fun isFormEncodedBody(contentType: MediaType?): Boolean {
        return contentType?.subtype?.contains("x-www-form-urlencoded", ignoreCase = true) == true
    }

    private fun validateFormEncodedBody(rawBody: String): String? {
        return rawBody
            .split("&")
            .asSequence()
            .mapNotNull { pair ->
                val split = pair.split("=", limit = 2)
                val key = split.getOrNull(0)?.let { URLDecoder.decode(it, Charsets.UTF_8.name()) }
                val value = split.getOrNull(1)?.let { URLDecoder.decode(it, Charsets.UTF_8.name()) }
                key to value
            }
            .mapNotNull { (key, value) -> validateCoordinateEntry(key, value) }
            .firstOrNull()
    }

    private fun validateJsonBody(rawBody: String): String? {
        return try {
            validateJsonElement(null, JsonParser.parseString(rawBody))
        } catch (_: Exception) {
            null
        }
    }

    private fun validateJsonElement(key: String?, element: JsonElement): String? {
        return when {
            element.isJsonObject -> {
                element.asJsonObject.entrySet().asSequence()
                    .mapNotNull { (childKey, childValue) -> validateJsonElement(childKey, childValue) }
                    .firstOrNull()
            }

            element.isJsonArray -> {
                element.asJsonArray.asSequence()
                    .mapNotNull { child -> validateJsonElement(key, child) }
                    .firstOrNull()
            }

            element.isJsonPrimitive -> {
                validateCoordinateEntry(key, element.asJsonPrimitive.asString)
            }

            else -> null
        }
    }

    private fun validateCoordinateEntry(key: String?, value: String?): String? {
        val normalizedKey = key?.trim()?.lowercase() ?: return null
        val normalizedValue = value?.trim()

        return when {
            isLatitudeKey(normalizedKey) && !LocationGuard.isValidLatitude(normalizedValue) ->
                "$key=$value"

            isLongitudeKey(normalizedKey) && !LocationGuard.isValidLongitude(normalizedValue) ->
                "$key=$value"

            else -> null
        }
    }

    private fun isLatitudeKey(key: String): Boolean {
        return key == "lat" ||
            key.endsWith("latitude") ||
            key.endsWith("_lat")
    }

    private fun isLongitudeKey(key: String): Boolean {
        return key == "lng" ||
            key == "lon" ||
            key.endsWith("longitude") ||
            key.endsWith("_lng") ||
            key.endsWith("_lon")
    }
}
