package com.shirakalu.manager.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.shirakalu.manager.data.local.entity.LookupValueEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LookupValueDao {

    @Query("SELECT * FROM lookup_values WHERE type = :type ORDER BY sortOrder ASC, label ASC")
    fun getByType(type: String): Flow<List<LookupValueEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<LookupValueEntity>)

    @Query("DELETE FROM lookup_values WHERE type = :type")
    suspend fun deleteByType(type: String)

    @Transaction
    suspend fun replaceByType(type: String, items: List<LookupValueEntity>) {
        deleteByType(type)
        insertAll(items)
    }
}
