package com.example.financeapp.domain

enum class TransactionType {
    INCOME,
    EXPENSE,
}

data class Transaction(
    val id: Long = 0,
    val amount: Int,
    val type: TransactionType,
    val description: String,
) {
    init {
        require(amount > 0)
    }

    val signedAmount: Long
        get() = when (type) {
            TransactionType.INCOME -> amount.toLong()
            TransactionType.EXPENSE -> -amount.toLong()
        }
}
