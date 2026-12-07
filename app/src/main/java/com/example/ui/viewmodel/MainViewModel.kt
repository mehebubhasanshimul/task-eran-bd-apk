package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SessionManager
import com.example.data.local.UserSession
import com.example.data.model.DashboardStatsDto
import com.example.data.model.DeviceInfoPayload
import com.example.data.model.TaskDto
import com.example.data.model.UserDto
import com.example.data.model.WithdrawalDto
import com.example.data.repository.AppResult
import com.example.data.repository.TaskEarningRepository
import com.example.util.DeviceTelemetryProvider
import com.example.util.SettingsManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ActiveTaskRun(
    val task: TaskDto,
    val completionId: String,
    val totalSeconds: Int,
    val remainingSeconds: Int,
    val isVerifying: Boolean = false,
) {
    val progress: Float
        get() = if (totalSeconds <= 0) 1f else {
            ((totalSeconds - remainingSeconds).toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
        }
    val readyToClaim: Boolean
        get() = remainingSeconds <= 0
}

data class MainUiState(
    val isSessionLoading: Boolean = true,
    val session: UserSession? = null,
    val user: UserDto? = null,
    val stats: DashboardStatsDto = DashboardStatsDto(),
    val tasks: List<TaskDto> = emptyList(),
    val withdrawals: List<WithdrawalDto> = emptyList(),
    val deviceInfo: DeviceInfoPayload? = null,
    val isBackendOnline: Boolean? = null,
    val isRefreshing: Boolean = false,
    val isAuthBusy: Boolean = false,
    val isGoogleBusy: Boolean = false,
    val isRewardedAdBusy: Boolean = false,
    val authError: String? = null,
    val bannerMessage: String? = null,
    val bannerIsError: Boolean = false,
    val activeTaskRun: ActiveTaskRun? = null,
    val startingTaskId: String? = null,
    val isSubmittingWithdrawal: Boolean = false,
    val lastDeviceAlertStatus: String = "Pending auth check",
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application.applicationContext)
    private val repository = TaskEarningRepository(application.applicationContext, sessionManager)
    private val settingsManager = SettingsManager(application.applicationContext)

    /** Current UI language ("bn" / "en") from Settings — drives LocalAppStrings. */
    val language: StateFlow<String> = settingsManager.language

    /** True = cyber dark theme, false = white light theme. */
    val isDarkTheme: StateFlow<Boolean> = settingsManager.isDarkTheme

    fun setLanguage(code: String) {
        settingsManager.setLanguage(code)
    }

    fun setDarkTheme(dark: Boolean) {
        settingsManager.setDarkTheme(dark)
    }

    /** Local best score of one game (fun only — never real balance). */
    fun gameBestScore(gameId: String): Int = settingsManager.getBestScore(gameId)

    fun saveGameBestScore(gameId: String, score: Int) {
        settingsManager.saveBestScore(gameId, score)
    }

    private val _uiState = MutableStateFlow(
        MainUiState(deviceInfo = DeviceTelemetryProvider.collect(application.applicationContext))
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var initialSessionAlertSent = false

    init {
        observeSession()
        checkBackendHealth()
    }

    private fun observeSession() {
        viewModelScope.launch {
            repository.sessionFlow.collect { session ->
                _uiState.update {
                    it.copy(
                        isSessionLoading = false,
                        session = session,
                        user = session?.user ?: it.user,
                    )
                }
                if (session != null) {
                    refreshAllData()
                    if (!initialSessionAlertSent) {
                        initialSessionAlertSent = true
                        dispatchLaunchDeviceAlert()
                    }
                } else {
                    initialSessionAlertSent = false
                    timerJob?.cancel()
                    _uiState.update {
                        it.copy(
                            user = null,
                            stats = DashboardStatsDto(),
                            tasks = emptyList(),
                            withdrawals = emptyList(),
                            activeTaskRun = null,
                        )
                    }
                }
            }
        }
    }

    fun checkBackendHealth() {
        viewModelScope.launch {
            val online = repository.checkServerHealth()
            _uiState.update { it.copy(isBackendOnline = online) }
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || !email.contains("@")) {
            _uiState.update { it.copy(authError = "Enter a valid email address.") }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(authError = "Password must be at least 6 characters.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authError = null) }
            when (val res = repository.login(email, password)) {
                is AppResult.Success -> {
                    initialSessionAlertSent = true
                    _uiState.update {
                        it.copy(
                            isAuthBusy = false,
                            authError = null,
                            session = res.data,
                            user = res.data.user,
                            lastDeviceAlertStatus = "Login telemetry alert sent to Telegram via backend",
                            bannerMessage = "Authenticated! Welcome back, ${res.data.user.fullName}.",
                            bannerIsError = false,
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isAuthBusy = false, authError = res.message)
                    }
                }
            }
        }
    }

    fun register(fullName: String, email: String, phone: String, password: String) {
        if (fullName.trim().length < 2) {
            _uiState.update { it.copy(authError = "Enter your full operator name.") }
            return
        }
        if (email.isBlank() || !email.contains("@")) {
            _uiState.update { it.copy(authError = "Enter a valid email address.") }
            return
        }
        if (phone.isNotBlank() && !Regex("^01[3-9]\\d{8}$").matches(phone.trim())) {
            _uiState.update { it.copy(authError = "Phone must match BD format (01XXXXXXXXX).") }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(authError = "Password must be at least 6 characters.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthBusy = true, authError = null) }
            when (val res = repository.register(fullName, email, phone, password)) {
                is AppResult.Success -> {
                    initialSessionAlertSent = true
                    _uiState.update {
                        it.copy(
                            isAuthBusy = false,
                            authError = null,
                            session = res.data,
                            user = res.data.user,
                            lastDeviceAlertStatus = "Registration device alert sent to Telegram via backend",
                            bannerMessage = "Operator ID initialized for ${res.data.user.fullName}.",
                            bannerIsError = false,
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isAuthBusy = false, authError = res.message)
                    }
                }
            }
        }
    }

    fun clearAuthError() {
        _uiState.update { it.copy(authError = null) }
    }

    fun showAuthError(message: String) {
        _uiState.update { it.copy(authError = message, isGoogleBusy = false, isAuthBusy = false) }
    }

    /** Called with the Google ID token from Credential Manager. */
    fun googleLogin(idToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isGoogleBusy = true, isAuthBusy = true, authError = null) }
            when (val res = repository.googleLogin(idToken)) {
                is AppResult.Success -> {
                    initialSessionAlertSent = true
                    _uiState.update {
                        it.copy(
                            isGoogleBusy = false,
                            isAuthBusy = false,
                            authError = null,
                            session = res.data,
                            user = res.data.user,
                            lastDeviceAlertStatus = "Google login telemetry alert sent to Telegram via backend",
                            bannerMessage = "Google দিয়ে লগইন হয়েছে! স্বাগতম, ${res.data.user.fullName}।",
                            bannerIsError = false,
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isGoogleBusy = false, isAuthBusy = false, authError = res.message)
                    }
                }
            }
        }
    }

    /** Called after AdMob reports the user earned a rewarded ad. */
    fun claimRewardedAd() {
        if (_uiState.value.isRewardedAdBusy) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRewardedAdBusy = true, bannerMessage = null) }
            when (val res = repository.claimRewardedAd()) {
                is AppResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            isRewardedAdBusy = false,
                            stats = res.data.stats ?: state.stats,
                            bannerMessage = res.data.message
                                ?: "অ্যাড দেখা হয়েছে! +৳${"%.2f".format(res.data.rewardBdt)} BDT ও +${res.data.rewardPoints} PTS জমা হয়েছে।",
                            bannerIsError = false,
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isRewardedAdBusy = false) }
                    if (res.isUnauthorized) repository.logout() else showErrorBanner(res.message)
                }
            }
        }
    }

    fun onRewardedAdFailed(message: String) {
        showErrorBanner(message)
    }

    fun dismissBanner() {
        _uiState.update { it.copy(bannerMessage = null) }
    }

    private fun dispatchLaunchDeviceAlert() {
        viewModelScope.launch {
            when (val res = repository.sendDeviceSessionAlert()) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            deviceInfo = DeviceTelemetryProvider.collect(getApplication()),
                            lastDeviceAlertStatus = "Session verified (${res.data}) • Telegram Alert Active",
                        )
                    }
                }
                is AppResult.Error -> {
                    if (res.isUnauthorized) {
                        repository.logout()
                    } else {
                        _uiState.update {
                            it.copy(lastDeviceAlertStatus = "Telemetry sync warning: ${res.message}")
                        }
                    }
                }
            }
        }
    }

    fun refreshAllData() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isRefreshing = true,
                    deviceInfo = DeviceTelemetryProvider.collect(getApplication()),
                )
            }

            when (val dash = repository.fetchDashboard()) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            user = dash.data.user ?: it.user,
                            stats = dash.data.stats ?: it.stats,
                            isBackendOnline = true,
                        )
                    }
                }
                is AppResult.Error -> {
                    if (dash.isUnauthorized) {
                        repository.logout()
                        _uiState.update {
                            it.copy(
                                isRefreshing = false,
                                authError = dash.message,
                            )
                        }
                        return@launch
                    } else {
                        showErrorBanner(dash.message)
                    }
                }
            }

            when (val tasksRes = repository.fetchTasks()) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(tasks = tasksRes.data) }
                }
                is AppResult.Error -> {
                    if (!tasksRes.isUnauthorized) showErrorBanner(tasksRes.message)
                }
            }

            when (val wRes = repository.fetchWithdrawals()) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(withdrawals = wRes.data) }
                }
                is AppResult.Error -> {
                    if (!wRes.isUnauthorized) showErrorBanner(wRes.message)
                }
            }

            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    fun startTask(task: TaskDto) {
        if (_uiState.value.activeTaskRun != null) {
            showErrorBanner("Finish your active mission timer before starting another.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(startingTaskId = task.id, bannerMessage = null) }
            when (val res = repository.startTask(task.id)) {
                is AppResult.Success -> {
                    val completionId = res.data.completionId.orEmpty()
                    val duration = res.data.durationSeconds.coerceAtLeast(3)
                    _uiState.update { state ->
                        state.copy(
                            startingTaskId = null,
                            stats = res.data.pendingCount?.let {
                                state.stats.copy(pendingCount = it)
                            } ?: state.stats,
                            activeTaskRun = ActiveTaskRun(
                                task = task,
                                completionId = completionId,
                                totalSeconds = duration,
                                remainingSeconds = duration,
                            ),
                        )
                    }
                    startCountdownTimer(duration)
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(startingTaskId = null) }
                    if (res.isUnauthorized) repository.logout() else showErrorBanner(res.message)
                }
            }
        }
    }

    private fun startCountdownTimer(totalSeconds: Int) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var remaining = totalSeconds
            while (remaining > 0) {
                delay(1000L)
                remaining -= 1
                _uiState.update { state ->
                    val current = state.activeTaskRun ?: return@update state
                    state.copy(activeTaskRun = current.copy(remainingSeconds = remaining))
                }
            }
        }
    }

    fun verifyAndCompleteActiveTask() {
        val active = _uiState.value.activeTaskRun ?: return
        if (!active.readyToClaim || active.isVerifying) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(activeTaskRun = active.copy(isVerifying = true))
            }
            when (val res = repository.completeTask(active.task.id, active.completionId)) {
                is AppResult.Success -> {
                    timerJob?.cancel()
                    _uiState.update { state ->
                        state.copy(
                            activeTaskRun = null,
                            stats = res.data.stats ?: state.stats,
                            bannerMessage = res.data.message
                                ?: "Verified! +${active.task.rewardBdt} BDT credited.",
                            bannerIsError = false,
                        )
                    }
                    refreshTasksOnly()
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(activeTaskRun = active.copy(isVerifying = false))
                    }
                    if (res.isUnauthorized) repository.logout() else showErrorBanner(res.message)
                }
            }
        }
    }

    fun cancelActiveTaskView() {
        timerJob?.cancel()
        _uiState.update { it.copy(activeTaskRun = null) }
    }

    private suspend fun refreshTasksOnly() {
        when (val tasksRes = repository.fetchTasks()) {
            is AppResult.Success -> _uiState.update { it.copy(tasks = tasksRes.data) }
            is AppResult.Error -> Unit
        }
    }

    fun submitWithdrawal(method: String, walletNumber: String, amountText: String) {
        val cleanWallet = walletNumber.trim()
        if (method != "bKash" && method != "Nagad") {
            showErrorBanner("Select either bKash or Nagad.")
            return
        }
        if (!Regex("^01[3-9]\\d{8}$").matches(cleanWallet)) {
            showErrorBanner("Enter a valid 11-digit BD number (01XXXXXXXXX).")
            return
        }
        val amount = amountText.trim().toDoubleOrNull()
        if (amount == null || amount < 50.0) {
            showErrorBanner("Minimum withdrawal amount is 50.00 BDT.")
            return
        }
        if (amount > _uiState.value.stats.balanceBdt) {
            showErrorBanner(
                "Insufficient balance. Available: ${"%.2f".format(_uiState.value.stats.balanceBdt)} BDT."
            )
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingWithdrawal = true, bannerMessage = null) }
            when (val res = repository.submitWithdrawal(method, cleanWallet, amount)) {
                is AppResult.Success -> {
                    val newItem = res.data.withdrawal
                    _uiState.update { state ->
                        state.copy(
                            isSubmittingWithdrawal = false,
                            stats = state.stats.copy(
                                balanceBdt = res.data.updatedBalanceBdt,
                                pendingCount = state.stats.pendingCount + 1,
                                totalWithdrawnBdt = state.stats.totalWithdrawnBdt + amount,
                            ),
                            withdrawals = if (newItem != null) {
                                listOf(newItem) + state.withdrawals
                            } else {
                                state.withdrawals
                            },
                            bannerMessage = res.data.message
                                ?: "$method withdrawal request sent to Cyber Team Help.",
                            bannerIsError = false,
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSubmittingWithdrawal = false) }
                    if (res.isUnauthorized) repository.logout() else showErrorBanner(res.message)
                }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            timerJob?.cancel()
            repository.logout()
        }
    }

    private fun showErrorBanner(message: String) {
        _uiState.update {
            it.copy(
                bannerMessage = message,
                bannerIsError = true,
            )
        }
    }
}
