package com.example.financeapp.data.repository

import com.example.financeapp.domain.model.Transaction
import com.example.financeapp.domain.model.TransactionType
import com.example.financeapp.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.math.BigDecimal
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class FakeTransactionRepository : TransactionRepository {

    val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
    private val transactions = MutableStateFlow(
        listOf(
            Transaction(
                1,
                "Salário",
                BigDecimal("2500.0"),
                LocalDateTime.parse("10/12/2025 10:00", formatter),
                TransactionType.INCOME
            ),
            Transaction(
                2,
                "Supermercado",
                BigDecimal("125.51"),
                LocalDateTime.parse("11/12/2025 21:30", formatter),
                TransactionType.EXPENSE
            ),
            Transaction(
                3,
                "Supermercado1",
                BigDecimal("15.21"),
                LocalDateTime.parse("20/12/2025 10:31", formatter),
                TransactionType.EXPENSE
            ),
            Transaction(
                4,
                "Supermercado2",
                BigDecimal("12.1"),
                LocalDateTime.parse("22/12/2025 11:20", formatter),
                TransactionType.EXPENSE
            )
        )
    )

    override fun getTransactions() = transactions.asStateFlow()

    override suspend fun insertTransaction(transaction: Transaction) {
        transactions.value = transactions.value + transaction
    }

    override suspend fun deleteTransacrion(id: Long) {
        transactions.value = transactions.value.filter { it.id != id }
    }

    override suspend fun updateTransacrion(transaction: Transaction) {
        transactions.value = transactions.value.map {
            if (it.id == transaction.id) transaction else it
        }
    }
}