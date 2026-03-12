package com.shirakalu.manager.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.shirakalu.manager.data.local.entity.ExpenseCategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseCategoryDao {

    @Query("SELECT * FROM expense_categories ORDER BY name ASC")
    fun getAll(): Flow<List<ExpenseCategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ExpenseCategoryEntity>)

    @Query("DELETE FROM expense_categories")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(items: List<ExpenseCategoryEntity>) {
        deleteAll()
        insertAll(items)
    }
}
