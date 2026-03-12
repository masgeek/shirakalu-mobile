package com.shirakalu.manager.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a write operation (expense / income / produce sale / repair) that has not yet
 * been submitted to the backend — either because the device was offline, or because the server
 * returned an error and the operation is scheduled for retry.
 *
 * [type]       — one of: EXPENSE | INCOME | PRODUCE | REPAIR
 * [payload]    — Gson-serialised request object (CreateExpenseRequest, etc.)
 * [retryCount] — incremented on each failed flush attempt; capped at MAX_RETRIES
 * [status]     — PENDING (waiting to be sent) or FAILED (exceeded retry limit)
 */
@Entity(tableName = "pending_operations")
data class PendingOperationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val payload: String,
    val createdAt: Long = System.currentTimeMillis(),
    val retryCount: Int = 0,
    val status: String = "PENDING",
)
