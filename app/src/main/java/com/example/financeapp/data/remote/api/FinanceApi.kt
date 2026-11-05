package com.example.financeapp.data.remote.api

import com.example.financeapp.data.remote.dto.*
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface FinanceApi {
    @POST("login.php")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("register.php")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @GET("transactions.php")
    suspend fun getTransactions(@Query("userId") userId: Long): List<TransactionDto>

    @POST("insert_transaction.php")
    suspend fun insertTransaction(@Body transaction: TransactionDto): ApiResponse

    @POST("update_transaction.php")
    suspend fun updateTransaction(@Body transaction: TransactionDto): ApiResponse

    @POST("delete_transaction.php")
    suspend fun deleteTransaction(@Body body: Map<String, Long>): ApiResponse

    @GET("categories.php")
    suspend fun getCategories(@Query("userId") userId: Long): List<CategoryDto>

    @POST("categories.php")
    suspend fun createCategory(@Body category: CategoryDto): ApiResponse

    @PUT("categories.php")
    suspend fun updateCategory(@Body category: CategoryDto): ApiResponse

    @DELETE("categories.php")
    suspend fun deleteCategory(@Query("id") id: Long, @Query("userId") userId: Long): ApiResponse

    @GET("accounts.php")
    suspend fun getAccounts(@Query("userId") userId: Long): List<AccountDto>

    @POST("accounts.php")
    suspend fun createAccount(@Body account: AccountDto): ApiResponse

    @PUT("accounts.php")
    suspend fun updateAccount(@Body account: AccountDto): ApiResponse

    @DELETE("accounts.php")
    suspend fun deleteAccount(@Query("id") id: Long, @Query("userId") userId: Long): ApiResponse
}
