package com.example.financeapp.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.financeDataStore by preferencesDataStore(name = "finance_preferences")

data class UserSession(val id: Long, val name: String, val username: String)
data class AppSettings(
    val darkTheme: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val sortOrder: String = "recentes",
    val displayName: String = ""
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val userId = longPreferencesKey("user_id")
        val userName = stringPreferencesKey("user_name")
        val username = stringPreferencesKey("username")
        val darkTheme = booleanPreferencesKey("dark_theme")
        val notifications = booleanPreferencesKey("notifications_enabled")
        val sortOrder = stringPreferencesKey("sort_order")
        val displayName = stringPreferencesKey("display_name")
    }

    val session: Flow<UserSession?> = context.financeDataStore.data.map { prefs ->
        val id = prefs[Keys.userId] ?: return@map null
        UserSession(id, prefs[Keys.userName].orEmpty(), prefs[Keys.username].orEmpty())
    }

    val settings: Flow<AppSettings> = context.financeDataStore.data.map { prefs ->
        AppSettings(
            darkTheme = prefs[Keys.darkTheme] ?: false,
            notificationsEnabled = prefs[Keys.notifications] ?: true,
            sortOrder = prefs[Keys.sortOrder] ?: "recentes",
            displayName = prefs[Keys.displayName].orEmpty()
        )
    }

    suspend fun saveSession(user: com.example.financeapp.data.remote.dto.UserDto) {
        context.financeDataStore.edit { prefs ->
            prefs[Keys.userId] = user.id
            prefs[Keys.userName] = user.name
            prefs[Keys.username] = user.username
            prefs[Keys.displayName] = user.name
        }
    }

    suspend fun clearSession() {
        context.financeDataStore.edit { prefs ->
            prefs.remove(Keys.userId)
            prefs.remove(Keys.userName)
            prefs.remove(Keys.username)
        }
    }

    suspend fun updateSettings(settings: AppSettings) {
        context.financeDataStore.edit { prefs ->
            prefs[Keys.darkTheme] = settings.darkTheme
            prefs[Keys.notifications] = settings.notificationsEnabled
            prefs[Keys.sortOrder] = settings.sortOrder
            prefs[Keys.displayName] = settings.displayName
        }
    }
}
