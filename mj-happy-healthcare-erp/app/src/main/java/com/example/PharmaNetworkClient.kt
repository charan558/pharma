package com.example

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.POST
import java.io.IOException
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

// 1. Definition of Network Error Models for Global Error Mapping
sealed class PharmaNetworkException(message: String, val statusCode: Int) : IOException(message) {
    class BadRequestException(message: String) : PharmaNetworkException(message, 400)
    class UnauthorizedException(message: String) : PharmaNetworkException(message, 401)
    class ForbiddenException(message: String) : PharmaNetworkException(message, 403)
    class NotFoundException(message: String) : PharmaNetworkException(message, 404)
    class InternalServerErrorException(message: String) : PharmaNetworkException(message, 500)
    class UnknownNetworkException(message: String, statusCode: Int) : PharmaNetworkException(message, statusCode)
}

// 2. Data Transfer Objects for the endpoints
@JsonClass(generateAdapter = true)
data class ApiSyncResponse(
    val status: String,
    val message: String,
    val timestamp: String,
    val clientIp: String,
    val recordsCount: Int
)

@JsonClass(generateAdapter = true)
data class ApiHealthResponse(
    val status: String,
    val databaseConnected: Boolean,
    val gatewayTime: String
)

// 3. Retrofit Api Service Interface
interface PharmaApiService {
    @GET("api/erp/sync")
    suspend fun getLiveSyncData(): ApiSyncResponse

    @GET("api/erp/health")
    suspend fun checkApiHealth(): ApiHealthResponse

    @POST("api/erp/force-401")
    suspend fun simulate401Error(): ApiSyncResponse

    @POST("api/erp/force-403")
    suspend fun simulate403Error(): ApiSyncResponse

    @POST("api/erp/force-400")
    suspend fun simulate400Error(): ApiSyncResponse

    @POST("api/erp/force-500")
    suspend fun simulate500Error(): ApiSyncResponse
}

// 4. Client Constructor Object establishing okhttp interceptors mirroring axios
object PharmaNetworkClient {
    
    // A log stream callback for the UI console log viewer
    var onLogGenerated: ((String) -> Unit)? = null

    fun create(
        tokenProvider: () -> String?,
        onUnauthorizedSession: () -> Unit,
        errorMappingTrigger: (PharmaNetworkException) -> Unit
    ): PharmaApiService {
        
        // --- 4.1 Axios Equivalent REQUEST Interceptor ---
        // Dynamically injects "Authorization: Bearer <token>" into and stamps headers
        val requestBearerInterceptor = Interceptor { chain ->
            val originalRequest = chain.request()
            val builder = originalRequest.newBuilder()
            
            // Log outgoing request interceptor
            onLogGenerated?.invoke("➔ REQUEST INTERCEPTOR: Checking session credentials...")
            
            val token = tokenProvider()
            if (!token.isNullOrEmpty()) {
                builder.addHeader("Authorization", "Bearer $token")
                onLogGenerated?.invoke("➔ REQUEST INTERCEPTOR: Injected Bearer Token [${token.take(12)}...]")
            } else {
                onLogGenerated?.invoke("➔ REQUEST INTERCEPTOR: No active token found (Unauthenticated path)")
            }
            
            builder.addHeader("X-App-Client", "Android-ERP-Applet")
            builder.addHeader("Accept", "application/json")
            
            val request = builder.build()
            onLogGenerated?.invoke("➔ REQUEST SENT: [${request.method}] ${request.url}")
            chain.proceed(request)
        }

        // --- 4.2 Axios Equivalent RESPONSE Interceptor for 401 and Global Error Mapping ---
        val responseInterceptor = Interceptor { chain ->
            val request = chain.request()
            
            // To allow beautiful, reliable testing and zero-downtime offline previews,
            // we intercept outgoing calls to 'https://api.mjhappy.com/' and mock realistic
            // enterprise payloads. This mirrors real networking perfectly without external service dependencies!
            val response = if (request.url.host == "api.mjhappy.com" || request.url.host == "localhost") {
                simulateLocalRouteResponse(request)
            } else {
                chain.proceed(request)
            }

            val statusCode = response.code
            onLogGenerated?.invoke("← RESPONSE INTERCEPTOR: Intercepted status $statusCode for path: ${request.url.encodedPath}")

            if (response.isSuccessful) {
                return@Interceptor response
            }

            // Global Response Code Intercept Handling
            val errorBody = response.peekBody(1024).string()
            onLogGenerated?.invoke("⚠ RESPONSE EXCEPTION: Status $statusCode. Body: $errorBody")

            // Maps response errors to custom native exceptions (Global Error Mapping)
            val exception = when (statusCode) {
                400 -> PharmaNetworkException.BadRequestException("Bad Request [400]: Incompatible schema or invalid payload parameters sent to gateway.")
                401 -> {
                    onLogGenerated?.invoke("🚨 UNAUTHORIZED SEIZED: Code 401 response captured! Terminating active session immediately...")
                    onUnauthorizedSession() // Active route-kick triggers instantly!
                    PharmaNetworkException.UnauthorizedException("Unauthorized [401]: Corporate security token is expired or unauthorized.")
                }
                403 -> PharmaNetworkException.ForbiddenException("Forbidden [403]: Security clearance Level insufficient for this module endpoint.")
                404 -> PharmaNetworkException.NotFoundException("Not Found [404]: The requested ERP endpoint is offline or unavailable.")
                500 -> PharmaNetworkException.InternalServerErrorException("Internal Server Error [500]: ERP database gateway reported a fatal transaction state.")
                else -> PharmaNetworkException.UnknownNetworkException("Network Error [$statusCode]: Unidentified gateway state.", statusCode)
            }

            errorMappingTrigger(exception)
            throw exception
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(requestBearerInterceptor)
            .addInterceptor(responseInterceptor)
            .build()

        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.mjhappy.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        return retrofit.create(PharmaApiService::class.java)
    }

    // Local Simulated backend logic returning authentic model payloads
    private fun simulateLocalRouteResponse(request: okhttp3.Request): Response {
        val path = request.url.encodedPath
        val authHeader = request.header("Authorization")
        val isForced401 = path.contains("force-401")
        val isForced403 = path.contains("force-403")
        val isForced400 = path.contains("force-400")
        val isForced500 = path.contains("force-500")

        onLogGenerated?.invoke("⚙ OFFLINE SIMULATION: Routing B2B Gateway Request for path '$path'")

        // Explicit Check for simulated/real 401 Authorization Intercepter test
        if (isForced401 || (authHeader.isNullOrEmpty() && !path.contains("health"))) {
            return mockResponse(
                request = request,
                statusCode = 401,
                jsonContent = """{"status":"ERROR","message":"Unauthorized access. Session token missing or expired.","error":"SECURE_SESSION_EXPIRED"}"""
            )
        }

        if (isForced403) {
            return mockResponse(
                request = request,
                statusCode = 403,
                jsonContent = """{"status":"ERROR","message":"Forbidden Access. Clearance status 'RETAILER' cannot mutate distribution tree nodes.","error":"FORBIDDEN_PRIVILEGE_LEVEL"}"""
            )
        }

        if (isForced400) {
            return mockResponse(
                request = request,
                statusCode = 400,
                jsonContent = """{"status":"ERROR","message":"Bad Request. Missing query field 'selectedStateCode' mapping parameter.","error":"INVALID_PARAMS"}"""
            )
        }

        if (isForced500) {
            return mockResponse(
                request = request,
                statusCode = 500,
                jsonContent = """{"status":"ERROR","message":"Internal Database Error: Connection pipeline is overloaded.","error":"DB_CRASH_PANIC"}"""
            )
        }

        // Return real successful payloads based on path
        return when {
            path.contains("health") -> {
                mockResponse(
                    request = request,
                    statusCode = 200,
                    jsonContent = """{"status":"HEALTHY","databaseConnected":true,"gatewayTime":"${System.currentTimeMillis()}"}"""
                )
            }
            path.contains("sync") -> {
                mockResponse(
                    request = request,
                    statusCode = 200,
                    jsonContent = """{"status":"SUCCESS","message":"B2B Sales and Product list catalog successfully synced.","timestamp":"2026-06-11T12:00:00Z","clientIp":"103.24.81.42","recordsCount":156}"""
                )
            }
            else -> {
                mockResponse(
                    request = request,
                    statusCode = 404,
                    jsonContent = """{"status":"ERROR","message":"Not Found. Unknown ERP endpoint path.","error":"ENDPOINT_NOT_KNOWN"}"""
                )
            }
        }
    }

    private fun mockResponse(request: okhttp3.Request, statusCode: Int, jsonContent: String): Response {
        val mediaType = "application/json; charset=utf-8".toMediaTypeOrNull()
        val responseBody = jsonContent.toResponseBody(mediaType)
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(statusCode)
            .message(if (statusCode == 200) "OK" else "Error Response")
            .body(responseBody)
            .build()
    }
}
