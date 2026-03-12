package com.shirakalu.manager.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.shirakalu.manager.data.local.entity.PendingOperationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PendingOperationDao {

    /** Observe the queue — used by UI to show a pending-count badge if desired. */
    @Query("SELECT * FROM pending_operations WHERE status = 'PENDING' ORDER BY createdAt ASC")
    fun getPending(): Flow<List<PendingOperationEntity>>

    /** One-shot snapshot used by SyncManager to drain the queue. */
    @Query("SELECT * FROM pending_operations WHERE status = 'PENDING' ORDER BY createdAt ASC")
    suspend fun getPendingOnce(): List<PendingOperationEntity>

    /** Count of ops awaiting sync — useful for UI badges. */
    @Query("SELECT COUNT(*) FROM pending_operations WHERE status = 'PENDING'")
    fun getPendingCount(): Flow<Int>

    @Insert
    suspend fun insert(op: PendingOperationEntity): Long

    @Update
    suspend fun update(op: PendingOperationEntity)

    @Delete
    suspend fun delete(op: PendingOperationEntity)
}
