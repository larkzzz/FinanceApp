package com.example.financeapp.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionTest {

    @Test
    fun balanceUsesLongArithmetic() {
        val transactions = listOf(
            Transaction(
                amount = Int.MAX_VALUE,
                type = TransactionType.INCOME,
                description = "Первый доход",
            ),
            Transaction(
                amount = Int.MAX_VALUE,
                type = TransactionType.INCOME,
                description = "Второй доход",
            ),
            Transaction(
                amount = 1,
                type = TransactionType.EXPENSE,
                description = "Расход",
            ),
        )

        val balance = transactions.sumOf(Transaction::signedAmount)

        assertEquals(4_294_967_293L, balance)
    }
}
