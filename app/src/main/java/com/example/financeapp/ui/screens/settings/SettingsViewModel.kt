package com.example.financeapp.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeapp.data.datastore.AppSettings
import com.example.financeapp.data.datastore.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val preferences: UserPreferencesRepository) : ViewModel() {
    val settings = preferences.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    fun setDarkTheme(value: Boolean) = update { copy(darkTheme = value) }
    fun setNotifications(value: Boolean) = update { copy(notificationsEnabled = value) }
    fun setSortOrder(value: String) = update { copy(sortOrder = value) }
    fun setDisplayName(value: String) = update { copy(displayName = value) }

    private fun update(transform: AppSettings.() -> AppSettings) {
        viewModelScope.launch { preferences.updateSettings(transform(settings.value)) }
    }
}
