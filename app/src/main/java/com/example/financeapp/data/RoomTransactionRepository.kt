package com.example.financeapp.data

import android.database.sqlite.SQLiteException
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.domain.TransactionWriteException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class RoomTransactionRepository(
    private val dao: TransactionDao,
) : TransactionRepository {
    override fun observeTransactions(): Flow<List<Transaction>> = dao.observeAll().map { entities ->
        entities.map(TransactionEntity::toTransaction)
    }

    override suspend fun add(transaction: Transaction) {
        try {
            dao.insert(TransactionEntity.fromTransaction(transaction))
        } catch (error: SQLiteException) {
            throw TransactionWriteException(error)
        } catch (error: IllegalStateException) {
            throw if (error is CancellationException) error else TransactionWriteException(error)
        }
    }
}
