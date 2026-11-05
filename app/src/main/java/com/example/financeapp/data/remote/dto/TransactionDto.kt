package com.example.financeapp.data.remote.dto

/** DTO usado na comunicação com a API PHP. */
data class TransactionDto(
    val id: Long = 0,
    val userId: Long = 0,
    val categoryId: Long? = null,
    val accountId: Long? = null,
    val description: String,
    val amount: Double,
    val date: String,
    val type: String
)

data class LoginRequest(val username: String, val password: String)
data class RegisterRequest(val name: String, val username: String, val password: String)
data class UserDto(val id: Long, val name: String, val username: String)
data class AuthResponse(val success: Boolean, val message: String? = null, val user: UserDto? = null)
data class ApiResponse(val success: Boolean, val message: String? = null, val id: Long? = null)

data class CategoryDto(
    val id: Long = 0,
    val userId: Long,
    val name: String,
    val color: String = "#64748B"
)

data class AccountDto(
    val id: Long = 0,
    val userId: Long,
    val name: String,
    val type: String = "Corrente",
    val balance: Double = 0.0
)
