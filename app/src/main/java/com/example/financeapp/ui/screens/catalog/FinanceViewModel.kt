package com.example.financeapp.ui.screens.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeapp.data.remote.dto.AccountDto
import com.example.financeapp.data.remote.dto.CategoryDto
import com.example.financeapp.data.remote.dto.TransactionDto
import com.example.financeapp.data.repository.FinanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

 data class FinanceUiState(
    val transactions: List<TransactionDto> = emptyList(),
    val categories: List<CategoryDto> = emptyList(),
    val accounts: List<AccountDto> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
)

class FinanceViewModel(
    private val repository: FinanceRepository,
    private val userId: Long
) : ViewModel() {
    private val _state = MutableStateFlow(FinanceUiState())
    val state: StateFlow<FinanceUiState> = _state.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            try {
                val transactions = repository.transactions(userId)
                val categories = repository.categories(userId)
                val accounts = repository.accounts(userId)
                _state.value = FinanceUiState(transactions, categories, accounts)
            } catch (e: Exception) {
                _state.value = _state.value.copy(loading = false, error = e.message ?: "Erro ao carregar os dados.")
            }
        }
    }

    fun saveTransaction(id: Long, description: String, amount: Double, type: String, categoryId: Long?, accountId: Long?) {
        if (description.isBlank() || amount <= 0.0) {
            setError("Informe uma descrição e um valor maior que zero."); return
        }
        perform {
            repository.saveTransaction(
                TransactionDto(
                    id = id,
                    userId = userId,
                    categoryId = categoryId,
                    accountId = accountId,
                    description = description.trim(),
                    amount = amount,
                    date = java.time.LocalDateTime.now().withNano(0).toString(),
                    type = type
                )
            )
        }
    }

    fun deleteTransaction(id: Long) = perform { repository.deleteTransaction(id, userId) }

    fun saveCategory(id: Long, name: String, color: String = "#64748B") {
        if (name.isBlank()) { setError("Informe o nome da categoria."); return }
        perform { repository.saveCategory(CategoryDto(id, userId, name.trim(), color)) }
    }
    fun deleteCategory(id: Long) = perform { repository.deleteCategory(id, userId) }

    fun saveAccount(id: Long, name: String, type: String, balance: Double) {
        if (name.isBlank()) { setError("Informe o nome da conta."); return }
        perform { repository.saveAccount(AccountDto(id, userId, name.trim(), type, balance)) }
    }
    fun deleteAccount(id: Long) = perform { repository.deleteAccount(id, userId) }

    private fun perform(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
                refresh()
            } catch (e: Exception) {
                setError(e.message ?: "Não foi possível concluir a operação.")
            }
        }
    }

    private fun setError(message: String) { _state.value = _state.value.copy(error = message) }
    fun dismissError() { _state.value = _state.value.copy(error = null) }
}
