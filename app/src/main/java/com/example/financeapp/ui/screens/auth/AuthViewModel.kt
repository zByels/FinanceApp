package com.example.financeapp.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeapp.data.datastore.UserPreferencesRepository
import com.example.financeapp.data.datastore.UserSession
import com.example.financeapp.data.repository.FinanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

 data class AuthUiState(
    val session: UserSession? = null,
    val loading: Boolean = true,
    val error: String? = null
)

class AuthViewModel(
    private val repository: FinanceRepository,
    private val preferences: UserPreferencesRepository
) : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            preferences.session.collect { session ->
                _state.value = _state.value.copy(session = session, loading = false)
            }
        }
    }

    fun login(username: String, password: String) = authenticate {
        repository.login(username, password)
    }

    fun register(name: String, username: String, password: String) = authenticate {
        repository.register(name, username, password)
    }

    private fun authenticate(action: suspend () -> com.example.financeapp.data.remote.dto.UserDto) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            try {
                preferences.saveSession(action())
            } catch (exception: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = exception.message ?: "Não foi possível conectar ao servidor."
                )
            }
        }
    }

    fun dismissError() { _state.value = _state.value.copy(error = null) }

    fun logout() {
        viewModelScope.launch { preferences.clearSession() }
    }
}
