package com.shirakalu.manager.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.shirakalu.manager.data.local.entity.AssetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AssetDao {

    @Query("SELECT * FROM assets ORDER BY name ASC")
    fun getAll(): Flow<List<AssetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<AssetEntity>)

    @Query("DELETE FROM assets")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(items: List<AssetEntity>) {
        deleteAll()
        insertAll(items)
    }
}
