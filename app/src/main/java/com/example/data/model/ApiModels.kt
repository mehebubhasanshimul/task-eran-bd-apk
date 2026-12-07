package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class DeviceInfoPayload(
    val model: String,
    val brand: String,
    val manufacturer: String,
    val androidVersion: String,
    val sdkInt: Int,
    val appVersion: String,
    val networkType: String,
    val timestamp: String,
)

@JsonClass(generateAdapter = true)
data class LoginRequest(
    val email: String,
    val password: String,
    val deviceInfo: DeviceInfoPayload,
)

@JsonClass(generateAdapter = true)
data class RegisterRequest(
    val email: String,
    val password: String,
    val fullName: String,
    val phone: String?,
    val deviceInfo: DeviceInfoPayload,
)

@JsonClass(generateAdapter = true)
data class DeviceAlertRequest(
    val deviceInfo: DeviceInfoPayload,
)

@JsonClass(generateAdapter = true)
data class GoogleLoginRequest(
    val idToken: String,
    val deviceInfo: DeviceInfoPayload,
)

@JsonClass(generateAdapter = true)
data class RewardedAdResponse(
    val success: Boolean = false,
    val rewardBdt: Double = 0.0,
    val rewardPoints: Int = 0,
    val message: String? = null,
    val stats: DashboardStatsDto? = null,
    val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class UserDto(
    val id: String = "",
    val email: String = "",
    val fullName: String = "",
    val full_name: String? = null,
    val phone: String = "",
    val role: String = "OPERATOR",
)

@JsonClass(generateAdapter = true)
data class DashboardStatsDto(
    val balanceBdt: Double = 0.0,
    val points: Int = 0,
    val completedCount: Int = 0,
    val pendingCount: Int = 0,
    val todayEarnedBdt: Double = 0.0,
    val totalWithdrawnBdt: Double = 0.0,
)

@JsonClass(generateAdapter = true)
data class AuthResponse(
    val success: Boolean = false,
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val access_token: String? = null,
    val refresh_token: String? = null,
    val deviceAlertSent: Boolean? = null,
    val user: UserDto? = null,
    val stats: DashboardStatsDto? = null,
    val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class DeviceAlertResponse(
    val success: Boolean = false,
    val alertSent: Boolean = false,
    val ipAddress: String? = null,
    val timestamp: String? = null,
    val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class DashboardResponse(
    val success: Boolean = false,
    val user: UserDto? = null,
    val stats: DashboardStatsDto? = null,
    val serverTime: String? = null,
    val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class TaskDto(
    val id: String,
    val title: String,
    val description: String,
    val type: String,
    val rewardBdt: Double,
    val rewardPoints: Int,
    val durationSeconds: Int,
    val cooldownMinutes: Int = 60,
    val userStatus: String = "AVAILABLE",
    val activeCompletionId: String? = null,
)

@JsonClass(generateAdapter = true)
data class TasksResponse(
    val success: Boolean = false,
    val tasks: List<TaskDto> = emptyList(),
    val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class StartTaskRequest(
    val taskId: String,
)

@JsonClass(generateAdapter = true)
data class StartTaskResponse(
    val success: Boolean = false,
    val completionId: String? = null,
    val startedAt: String? = null,
    val durationSeconds: Int = 15,
    val pendingCount: Int? = null,
    val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class CompleteTaskRequest(
    val taskId: String,
    val completionId: String,
)

@JsonClass(generateAdapter = true)
data class CompleteTaskResponse(
    val success: Boolean = false,
    val rewardBdt: Double = 0.0,
    val rewardPoints: Int = 0,
    val message: String? = null,
    val stats: DashboardStatsDto? = null,
    val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class WithdrawalDto(
    val id: String,
    val method: String,
    val walletNumber: String,
    val amountBdt: Double,
    val status: String,
    val createdAt: String,
)

@JsonClass(generateAdapter = true)
data class WithdrawalsResponse(
    val success: Boolean = false,
    val withdrawals: List<WithdrawalDto> = emptyList(),
    val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class CreateWithdrawalRequest(
    val method: String,
    val walletNumber: String,
    val amountBdt: Double,
)

@JsonClass(generateAdapter = true)
data class CreateWithdrawalResponse(
    val success: Boolean = false,
    val telegramAlertSent: Boolean = false,
    val updatedBalanceBdt: Double = 0.0,
    val message: String? = null,
    val withdrawal: WithdrawalDto? = null,
    val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class HealthResponse(
    val ok: Boolean = false,
    val service: String? = null,
    val poweredBy: String? = null,
    val developer: String? = null,
    val timestamp: String? = null,
)

@JsonClass(generateAdapter = true)
data class ApiErrorResponse(
    val success: Boolean = false,
    val error: String? = null,
)