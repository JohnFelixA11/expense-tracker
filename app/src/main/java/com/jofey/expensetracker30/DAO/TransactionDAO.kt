package com.jofey.expensetracker30.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.jofey.expensetracker30.Entity.TransactionEntity

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<TransactionEntity>)

    @Query("SELECT EXISTS(SELECT 1 FROM transactions WHERE smsId = :smsId)")
    suspend fun existsBySmsId(smsId: Long): Boolean

    @Query("SELECT * FROM transactions ORDER BY txnDateMillis DESC")
    fun observeAll(): kotlinx.coroutines.flow.Flow<List<TransactionEntity>>
}
