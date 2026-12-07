package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.UserDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "task_earning_bd_session"
)

data class UserSession(
    val accessToken: String,
    val refreshToken: String,
    val user: UserDto,
)

class SessionManager(private val context: Context) {

    private object Keys {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val USER_ID = stringPreferencesKey("user_id")
        val EMAIL = stringPreferencesKey("email")
        val FULL_NAME = stringPreferencesKey("full_name")
        val PHONE = stringPreferencesKey("phone")
        val ROLE = stringPreferencesKey("role")
    }

    val sessionFlow: Flow<UserSession?> = context.sessionDataStore.data.map { prefs ->
        val token = prefs[Keys.ACCESS_TOKEN]
        val userId = prefs[Keys.USER_ID]
        val email = prefs[Keys.EMAIL]
        if (token.isNullOrBlank() || userId.isNullOrBlank() || email.isNullOrBlank()) {
            null
        } else {
            UserSession(
                accessToken = token,
                refreshToken = prefs[Keys.REFRESH_TOKEN].orEmpty(),
                user = UserDto(
                    id = userId,
                    email = email,
                    fullName = prefs[Keys.FULL_NAME] ?: "Operator",
                    phone = prefs[Keys.PHONE].orEmpty(),
                    role = prefs[Keys.ROLE] ?: "OPERATOR",
                ),
            )
        }
    }

    suspend fun getAccessToken(): String? = sessionFlow.first()?.accessToken

    suspend fun saveSession(
        accessToken: String,
        refreshToken: String,
        user: UserDto,
    ) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.ACCESS_TOKEN] = accessToken
            prefs[Keys.REFRESH_TOKEN] = refreshToken
            prefs[Keys.USER_ID] = user.id
            prefs[Keys.EMAIL] = user.email
            prefs[Keys.FULL_NAME] = user.fullName
            prefs[Keys.PHONE] = user.phone
            prefs[Keys.ROLE] = user.role
        }
    }

    suspend fun updateUser(user: UserDto) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.USER_ID] = user.id
            prefs[Keys.EMAIL] = user.email
            prefs[Keys.FULL_NAME] = user.fullName
            prefs[Keys.PHONE] = user.phone
            prefs[Keys.ROLE] = user.role
        }
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { it.clear() }
    }
}
