package com.example.data.repository

import android.content.Context
import com.example.data.local.SessionManager
import com.example.data.local.UserSession
import com.example.data.model.CompleteTaskRequest
import com.example.data.model.CompleteTaskResponse
import com.example.data.model.CreateWithdrawalRequest
import com.example.data.model.CreateWithdrawalResponse
import com.example.data.model.DashboardResponse
import com.example.data.model.DeviceAlertRequest
import com.example.data.model.GoogleLoginRequest
import com.example.data.model.LoginRequest
import com.example.data.model.RegisterRequest
import com.example.data.model.RewardedAdResponse
import com.example.data.model.StartTaskRequest
import com.example.data.model.StartTaskResponse
import com.example.data.model.TaskDto
import com.example.data.model.WithdrawalDto
import com.example.data.remote.NetworkClient
import com.example.data.remote.TaskEarningApiService
import com.example.util.DeviceTelemetryProvider
import kotlinx.coroutines.flow.Flow
import java.io.IOException

sealed class AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>()
    data class Error(val message: String, val isUnauthorized: Boolean = false) : AppResult<Nothing>()
}

class TaskEarningRepository(
    private val context: Context,
    private val sessionManager: SessionManager,
    private val api: TaskEarningApiService = NetworkClient.apiService,
) {

    val sessionFlow: Flow<UserSession?> = sessionManager.sessionFlow

    suspend fun login(email: String, password: String): AppResult<UserSession> {
        return try {
            val deviceInfo = DeviceTelemetryProvider.collect(context)
            val response = api.login(
                LoginRequest(
                    email = email.trim(),
                    password = password,
                    deviceInfo = deviceInfo,
                )
            )
            if (response.isSuccessful) {
                val body = response.body()
                val token = (body?.accessToken ?: body?.access_token)?.takeIf { it.isNotBlank() }
                val refresh = (body?.refreshToken ?: body?.refresh_token).orEmpty()
                if (token != null && body?.user != null) {
                    sessionManager.saveSession(
                        accessToken = token,
                        refreshToken = refresh,
                        user = body.user,
                    )
                    AppResult.Success(
                        UserSession(
                            accessToken = token,
                            refreshToken = refresh,
                            user = body.user,
                        )
                    )
                } else {
                    AppResult.Error(body?.error ?: "Login failed. Empty token from backend.")
                }
            } else {
                AppResult.Error(NetworkClient.parseError(response))
            }
        } catch (e: IOException) {
            AppResult.Error("Network unreachable. Verify internet connection to backend.")
        } catch (e: Exception) {
            AppResult.Error(e.localizedMessage ?: "Unexpected login error.")
        }
    }

    suspend fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String,
    ): AppResult<UserSession> {
        return try {
            val deviceInfo = DeviceTelemetryProvider.collect(context)
            val response = api.register(
                RegisterRequest(
                    email = email.trim(),
                    password = password,
                    fullName = fullName.trim(),
                    phone = phone.trim().ifBlank { null },
                    deviceInfo = deviceInfo,
                )
            )
            if (response.isSuccessful) {
                val body = response.body()
                val token = (body?.accessToken ?: body?.access_token)?.takeIf { it.isNotBlank() }
                val refresh = (body?.refreshToken ?: body?.refresh_token).orEmpty()
                if (token != null && body?.user != null) {
                    sessionManager.saveSession(
                        accessToken = token,
                        refreshToken = refresh,
                        user = body.user,
                    )
                    AppResult.Success(
                        UserSession(
                            accessToken = token,
                            refreshToken = refresh,
                            user = body.user,
                        )
                    )
                } else {
                    AppResult.Error(body?.error ?: "Registration failed.")
                }
            } else {
                AppResult.Error(NetworkClient.parseError(response))
            }
        } catch (e: IOException) {
            AppResult.Error("Network unreachable. Could not reach registration server.")
        } catch (e: Exception) {
            AppResult.Error(e.localizedMessage ?: "Unexpected registration error.")
        }
    }

    suspend fun googleLogin(idToken: String): AppResult<UserSession> {
        return try {
            val deviceInfo = DeviceTelemetryProvider.collect(context)
            val response = api.googleLogin(
                GoogleLoginRequest(
                    idToken = idToken,
                    deviceInfo = deviceInfo,
                )
            )
            if (response.isSuccessful) {
                val body = response.body()
                val token = (body?.accessToken ?: body?.access_token)?.takeIf { it.isNotBlank() }
                val refresh = (body?.refreshToken ?: body?.refresh_token).orEmpty()
                if (token != null && body?.user != null) {
                    sessionManager.saveSession(
                        accessToken = token,
                        refreshToken = refresh,
                        user = body.user,
                    )
                    AppResult.Success(
                        UserSession(
                            accessToken = token,
                            refreshToken = refresh,
                            user = body.user,
                        )
                    )
                } else {
                    AppResult.Error(body?.error ?: "Google sign-in failed. Empty token from backend.")
                }
            } else {
                AppResult.Error(NetworkClient.parseError(response))
            }
        } catch (e: IOException) {
            AppResult.Error("Network unreachable. Verify internet connection to backend.")
        } catch (e: Exception) {
            AppResult.Error(e.localizedMessage ?: "Unexpected Google sign-in error.")
        }
    }

    suspend fun claimRewardedAd(): AppResult<RewardedAdResponse> {
        val token = sessionManager.getAccessToken()
            ?: return AppResult.Error("Authentication required.", isUnauthorized = true)
        return try {
            val response = api.claimRewardedAd("Bearer $token")
            if (response.isSuccessful && response.body()?.success == true) {
                AppResult.Success(response.body()!!)
            } else {
                AppResult.Error(NetworkClient.parseError(response), response.code() == 401)
            }
        } catch (e: IOException) {
            AppResult.Error("Connection lost while crediting rewarded ad.")
        } catch (e: Exception) {
            AppResult.Error(e.localizedMessage ?: "Rewarded ad credit failed.")
        }
    }

    suspend fun sendDeviceSessionAlert(): AppResult<String> {
        val token = sessionManager.getAccessToken()
            ?: return AppResult.Error("No active session token.", isUnauthorized = true)
        return try {
            val deviceInfo = DeviceTelemetryProvider.collect(context)
            val response = api.sendDeviceAlert("Bearer $token", DeviceAlertRequest(deviceInfo))
            if (response.isSuccessful && response.body()?.success == true) {
                AppResult.Success(response.body()?.ipAddress ?: "Verified")
            } else {
                AppResult.Error(NetworkClient.parseError(response), response.code() == 401)
            }
        } catch (e: IOException) {
            AppResult.Error("Network unreachable while sending device telemetry.")
        } catch (e: Exception) {
            AppResult.Error(e.localizedMessage ?: "Device alert failed.")
        }
    }

    suspend fun fetchDashboard(): AppResult<DashboardResponse> {
        val token = sessionManager.getAccessToken()
            ?: return AppResult.Error("Authentication required.", isUnauthorized = true)
        return try {
            val response = api.getDashboard("Bearer $token")
            if (response.isSuccessful && response.body()?.success == true) {
                val body = response.body()!!
                body.user?.let { sessionManager.updateUser(it) }
                AppResult.Success(body)
            } else {
                AppResult.Error(NetworkClient.parseError(response), response.code() == 401)
            }
        } catch (e: IOException) {
            AppResult.Error("Offline: Unable to sync live dashboard from backend.")
        } catch (e: Exception) {
            AppResult.Error(e.localizedMessage ?: "Dashboard sync failed.")
        }
    }

    suspend fun fetchTasks(): AppResult<List<TaskDto>> {
        val token = sessionManager.getAccessToken()
            ?: return AppResult.Error("Authentication required.", isUnauthorized = true)
        return try {
            val response = api.getTasks("Bearer $token")
            if (response.isSuccessful && response.body()?.success == true) {
                AppResult.Success(response.body()!!.tasks)
            } else {
                AppResult.Error(NetworkClient.parseError(response), response.code() == 401)
            }
        } catch (e: IOException) {
            AppResult.Error("Unable to load tasks. Check your internet connection.")
        } catch (e: Exception) {
            AppResult.Error(e.localizedMessage ?: "Failed to load tasks.")
        }
    }

    suspend fun startTask(taskId: String): AppResult<StartTaskResponse> {
        val token = sessionManager.getAccessToken()
            ?: return AppResult.Error("Authentication required.", isUnauthorized = true)
        return try {
            val response = api.startTask("Bearer $token", StartTaskRequest(taskId))
            if (response.isSuccessful && response.body()?.success == true) {
                AppResult.Success(response.body()!!)
            } else {
                AppResult.Error(NetworkClient.parseError(response), response.code() == 401)
            }
        } catch (e: IOException) {
            AppResult.Error("Connection lost while starting mission.")
        } catch (e: Exception) {
            AppResult.Error(e.localizedMessage ?: "Unable to start mission.")
        }
    }

    suspend fun completeTask(taskId: String, completionId: String): AppResult<CompleteTaskResponse> {
        val token = sessionManager.getAccessToken()
            ?: return AppResult.Error("Authentication required.", isUnauthorized = true)
        return try {
            val response = api.completeTask(
                "Bearer $token",
                CompleteTaskRequest(taskId = taskId, completionId = completionId)
            )
            if (response.isSuccessful && response.body()?.success == true) {
                AppResult.Success(response.body()!!)
            } else {
                AppResult.Error(NetworkClient.parseError(response), response.code() == 401)
            }
        } catch (e: IOException) {
            AppResult.Error("Connection lost during backend reward verification.")
        } catch (e: Exception) {
            AppResult.Error(e.localizedMessage ?: "Verification failed.")
        }
    }

    suspend fun fetchWithdrawals(): AppResult<List<WithdrawalDto>> {
        val token = sessionManager.getAccessToken()
            ?: return AppResult.Error("Authentication required.", isUnauthorized = true)
        return try {
            val response = api.getWithdrawals("Bearer $token")
            if (response.isSuccessful && response.body()?.success == true) {
                AppResult.Success(response.body()!!.withdrawals)
            } else {
                AppResult.Error(NetworkClient.parseError(response), response.code() == 401)
            }
        } catch (e: IOException) {
            AppResult.Error("Unable to sync withdrawal ledger.")
        } catch (e: Exception) {
            AppResult.Error(e.localizedMessage ?: "Failed to load withdrawals.")
        }
    }

    suspend fun submitWithdrawal(
        method: String,
        walletNumber: String,
        amountBdt: Double,
    ): AppResult<CreateWithdrawalResponse> {
        val token = sessionManager.getAccessToken()
            ?: return AppResult.Error("Authentication required.", isUnauthorized = true)
        return try {
            val response = api.createWithdrawal(
                "Bearer $token",
                CreateWithdrawalRequest(
                    method = method,
                    walletNumber = walletNumber.trim(),
                    amountBdt = amountBdt,
                )
            )
            if (response.isSuccessful && response.body()?.success == true) {
                AppResult.Success(response.body()!!)
            } else {
                AppResult.Error(NetworkClient.parseError(response), response.code() == 401)
            }
        } catch (e: IOException) {
            AppResult.Error("Network error while dispatching withdrawal to backend.")
        } catch (e: Exception) {
            AppResult.Error(e.localizedMessage ?: "Withdrawal submission failed.")
        }
    }

    suspend fun checkServerHealth(): Boolean {
        return try {
            val response = api.checkHealth()
            response.isSuccessful && response.body()?.ok == true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun logout() {
        sessionManager.clearSession()
    }
}