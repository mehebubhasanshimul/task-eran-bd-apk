package com.example.data.remote

import com.example.BuildConfig
import com.example.data.model.ApiErrorResponse
import com.example.data.model.AuthResponse
import com.example.data.model.CompleteTaskRequest
import com.example.data.model.CompleteTaskResponse
import com.example.data.model.CreateWithdrawalRequest
import com.example.data.model.CreateWithdrawalResponse
import com.example.data.model.DashboardResponse
import com.example.data.model.DeviceAlertRequest
import com.example.data.model.DeviceAlertResponse
import com.example.data.model.HealthResponse
import com.example.data.model.GoogleLoginRequest
import com.example.data.model.LoginRequest
import com.example.data.model.RegisterRequest
import com.example.data.model.RewardedAdResponse
import com.example.data.model.StartTaskRequest
import com.example.data.model.StartTaskResponse
import com.example.data.model.TasksResponse
import com.example.data.model.WithdrawalsResponse
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

interface TaskEarningApiService {

    @GET("api/health")
    suspend fun checkHealth(): Response<HealthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("api/auth/google")
    suspend fun googleLogin(@Body request: GoogleLoginRequest): Response<AuthResponse>

    @POST("api/ads/reward")
    suspend fun claimRewardedAd(
        @Header("Authorization") bearerToken: String,
    ): Response<RewardedAdResponse>

    @POST("api/auth/device-alert")
    suspend fun sendDeviceAlert(
        @Header("Authorization") bearerToken: String,
        @Body request: DeviceAlertRequest,
    ): Response<DeviceAlertResponse>

    @GET("api/user/dashboard")
    suspend fun getDashboard(
        @Header("Authorization") bearerToken: String,
    ): Response<DashboardResponse>

    @GET("api/tasks")
    suspend fun getTasks(
        @Header("Authorization") bearerToken: String,
    ): Response<TasksResponse>

    @POST("api/tasks/start")
    suspend fun startTask(
        @Header("Authorization") bearerToken: String,
        @Body request: StartTaskRequest,
    ): Response<StartTaskResponse>

    @POST("api/tasks/complete")
    suspend fun completeTask(
        @Header("Authorization") bearerToken: String,
        @Body request: CompleteTaskRequest,
    ): Response<CompleteTaskResponse>

    @GET("api/withdrawals")
    suspend fun getWithdrawals(
        @Header("Authorization") bearerToken: String,
    ): Response<WithdrawalsResponse>

    @POST("api/withdrawals")
    suspend fun createWithdrawal(
        @Header("Authorization") bearerToken: String,
        @Body request: CreateWithdrawalRequest,
    ): Response<CreateWithdrawalResponse>
}

object NetworkClient {
    const val BASE_URL = "https://task-eran-bd-backend.vercel.app/"

    val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient by lazy {
        val builder = OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)

        if (BuildConfig.DEBUG) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            builder.addInterceptor(logging)
        }
        builder.build()
    }

    val apiService: TaskEarningApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(TaskEarningApiService::class.java)
    }

    fun parseError(response: Response<*>): String {
        val rawBody = try {
            response.errorBody()?.string()
        } catch (_: Exception) {
            null
        }
        if (!rawBody.isNullOrBlank()) {
            try {
                val adapter = moshi.adapter(ApiErrorResponse::class.java)
                val parsed = adapter.fromJson(rawBody)
                if (!parsed?.error.isNullOrBlank()) {
                    return parsed?.error!!
                }
            } catch (_: Exception) {
                // Fall through to HTTP code message
            }
        }
        return when (response.code()) {
            401 -> "Session expired or unauthorized. Please sign in again."
            403 -> "Access denied by server security policy."
            404 -> "API endpoint not found on backend (HTTP 404)."
            429 -> "Rate limit or cooldown active. Please wait and retry."
            in 500..599 -> "Backend server error (HTTP ${response.code()}). Check Vercel logs."
            else -> "Request failed (HTTP ${response.code()})."
        }
    }
}
