package com.shirakalu.manager.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.shirakalu.manager.data.local.entity.SeasonEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SeasonDao {

    @Query("SELECT * FROM seasons ORDER BY name ASC")
    fun getAll(): Flow<List<SeasonEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SeasonEntity>)

    @Query("DELETE FROM seasons")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(items: List<SeasonEntity>) {
        deleteAll()
        insertAll(items)
    }
}
