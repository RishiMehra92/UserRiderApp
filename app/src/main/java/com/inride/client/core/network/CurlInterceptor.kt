package com.inride.client.core.network

import com.inride.client.BuildConfig
import com.inride.client.core.util.AppLogger
import com.inride.client.core.util.LogRepository
import okhttp3.Interceptor
import okhttp3.MultipartBody
import okhttp3.Request
import okhttp3.Response
import okio.Buffer
import java.io.IOException
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets

/**
 * An OkHttp interceptor that logs the CURL command for every outgoing request.
 * Useful for debugging and testing APIs manually in terminal or Postman.
 */
class CurlInterceptor : Interceptor {

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        
        val apiName = request.url.pathSegments.lastOrNull() ?: "api"
        val path = request.url.encodedPath
        
        val isLoginEndpoint = path.contains("generate_login_otp") || 
                              path.contains("login_using_access_token") || 
                              path.contains("verify_otp") || 
                              path.contains("customer/login")

        val curl = toCurl(request)
        
        if (BuildConfig.DEBUG || isLoginEndpoint) {
            LogRepository.addLog("DEBUG", "CurlInterceptor", "CURL_LOG_$apiName: \n$curl\n")
        }

        if (BuildConfig.DEBUG) {
            AppLogger.create(CurlInterceptor::class.java).d("CURL_LOG_$apiName: \n$curl\n")
        }

        return chain.proceed(request)
    }

    private fun toCurl(request: Request): String {
        val method = request.method
        val url = request.url.toString()
        val builder = StringBuilder("curl -X $method ")

        val headers = request.headers
        for (i in 0 until headers.size) {
            val name = headers.name(i)
            val value = headers.value(i)
            
            // Skip Content-Type for MultipartBody as curl -F sets it automatically with the correct boundary
            if (name.equals("Content-Type", ignoreCase = true) && request.body is MultipartBody) {
                continue
            }
            
            builder.append("-H \"$name: $value\" ")
        }

        request.body?.let { body ->
            if (body is MultipartBody) {
                for (part in body.parts) {
                    val contentDisposition = part.headers?.get("Content-Disposition")
                    if (contentDisposition != null) {
                        // Extract part name
                        val nameMatch = Regex("name=\"([^\"]+)\"").find(contentDisposition)
                        val name = nameMatch?.groupValues?.get(1) ?: "part"
                        
                        // Extract filename if exists
                        val filenameMatch = Regex("filename=\"([^\"]+)\"").find(contentDisposition)
                        if (filenameMatch != null) {
                            val filename = filenameMatch.groupValues[1]
                            builder.append("-F \"$name=@$filename\" ")
                        } else {
                            // Normal form field
                            val buffer = Buffer()
                            part.body.writeTo(buffer)
                            builder.append("-F \"$name=${buffer.readUtf8()}\" ")
                        }
                    }
                }
            } else {
                val buffer = Buffer()
                body.writeTo(buffer)
                val charset: Charset = body.contentType()?.charset(StandardCharsets.UTF_8) ?: StandardCharsets.UTF_8
                val bodyString = buffer.readString(charset)
                if (bodyString.isNotEmpty()) {
                    // Escape double quotes for shell compatibility
                    val escapedBody = bodyString.replace("\"", "\\\"")
                    builder.append("-d \"$escapedBody\" ")
                }
            }
        }

        builder.append("\"$url\"")

        return builder.toString()
    }
}
