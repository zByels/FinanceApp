package com.example.financeapp.data.repository

import com.example.financeapp.data.remote.api.FinanceApi
import com.example.financeapp.data.remote.dto.*
import com.google.gson.JsonParser
import retrofit2.HttpException

class FinanceRepository(private val api: FinanceApi) {
    suspend fun login(username: String, password: String): UserDto {
        val response = request { api.login(LoginRequest(username.trim(), password)) }
        if (!response.success || response.user == null) {
            throw IllegalStateException(response.message ?: "Usuário ou senha inválidos.")
        }
        return response.user
    }

    suspend fun register(name: String, username: String, password: String): UserDto {
        val response = request { api.register(RegisterRequest(name.trim(), username.trim(), password)) }
        if (!response.success || response.user == null) {
            throw IllegalStateException(response.message ?: "Não foi possível criar a conta.")
        }
        return response.user
    }

    suspend fun transactions(userId: Long) = request { api.getTransactions(userId) }
    suspend fun saveTransaction(item: TransactionDto) {
        val response = request {
            if (item.id == 0L) api.insertTransaction(item) else api.updateTransaction(item)
        }
        if (!response.success) throw IllegalStateException(response.message ?: "Falha ao salvar transação.")
    }
    suspend fun deleteTransaction(id: Long, userId: Long) {
        val response = request { api.deleteTransaction(mapOf("id" to id, "userId" to userId)) }
        if (!response.success) throw IllegalStateException(response.message ?: "Falha ao excluir transação.")
    }

    suspend fun categories(userId: Long) = request { api.getCategories(userId) }
    suspend fun saveCategory(item: CategoryDto) {
        val response = request {
            if (item.id == 0L) api.createCategory(item) else api.updateCategory(item)
        }
        if (!response.success) throw IllegalStateException(response.message ?: "Falha ao salvar categoria.")
    }
    suspend fun deleteCategory(id: Long, userId: Long) {
        val response = request { api.deleteCategory(id, userId) }
        if (!response.success) throw IllegalStateException(response.message ?: "Falha ao excluir categoria.")
    }

    suspend fun accounts(userId: Long) = request { api.getAccounts(userId) }
    suspend fun saveAccount(item: AccountDto) {
        val response = request {
            if (item.id == 0L) api.createAccount(item) else api.updateAccount(item)
        }
        if (!response.success) throw IllegalStateException(response.message ?: "Falha ao salvar conta.")
    }
    suspend fun deleteAccount(id: Long, userId: Long) {
        val response = request { api.deleteAccount(id, userId) }
        if (!response.success) throw IllegalStateException(response.message ?: "Falha ao excluir conta.")
    }

    private suspend fun <T> request(action: suspend () -> T): T {
        try {
            return action()
        } catch (error: HttpException) {
            val message = runCatching {
                JsonParser.parseString(error.response()?.errorBody()?.string().orEmpty())
                    .asJsonObject.get("message")?.asString
            }.getOrNull()
            throw IllegalStateException(message ?: "Erro HTTP ${error.code()} ao comunicar com a API.", error)
        }
    }
}
