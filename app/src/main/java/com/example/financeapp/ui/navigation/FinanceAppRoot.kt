package com.example.financeapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import com.example.financeapp.ui.screens.auth.AuthScreen
import com.example.financeapp.ui.screens.auth.AuthViewModel
import com.example.financeapp.ui.screens.catalog.FinanceViewModel
import com.example.financeapp.ui.screens.settings.SettingsViewModel
import com.example.financeapp.ui.theme.FinanceAppTheme
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun FinanceAppRoot(
    authViewModel: AuthViewModel = koinViewModel(),
    settingsViewModel: SettingsViewModel = koinViewModel()
) {
    val auth by authViewModel.state.collectAsState()
    val settings by settingsViewModel.settings.collectAsState()

    FinanceAppTheme(darkTheme = settings.darkTheme, dynamicColor = false) {
        when {
            auth.loading && auth.session == null -> LoadingScreen()
            auth.session == null -> AuthScreen(
                state = auth,
                onLogin = authViewModel::login,
                onRegister = authViewModel::register,
                onDismissError = authViewModel::dismissError
            )
            else -> {
                val session = auth.session!!
                val financeViewModel: FinanceViewModel = koinViewModel(
                    key = "finance-${session.id}",
                    parameters = { parametersOf(session.id) }
                )
                FinanceNavigation(
                    sessionName = settings.displayName.ifBlank { session.name },
                    financeViewModel = financeViewModel,
                    settingsViewModel = settingsViewModel,
                    onLogout = authViewModel::logout
                )
            }
        }
    }
}
