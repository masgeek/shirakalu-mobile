package com.shirakalu.manager.data.repository

import com.google.gson.Gson
import com.shirakalu.manager.data.local.dao.PendingOperationDao
import com.shirakalu.manager.data.local.entity.PendingOperationEntity
import com.shirakalu.manager.data.network.ApiService
import com.shirakalu.manager.data.network.ConnectivityMonitor
import com.shirakalu.manager.data.network.model.CreateExpenseRequest
import com.shirakalu.manager.data.network.model.CreateIncomeRequest
import com.shirakalu.manager.data.network.model.CreateProduceSaleRequest
import com.shirakalu.manager.data.network.model.CreateRepairRequest
import kotlinx.coroutines.CancellationException

/** Result of a user-initiated write operation. */
sealed interface SaveResult {
    /** Record was submitted to the server successfully. */
    data object Saved : SaveResult

    /** Device is offline (or server returned an error) — record queued for later sync. */
    data object Queued : SaveResult
}

private const val MAX_RETRIES = 3

/**
 * Handles all user-initiated write operations (expense, income, produce sale, repair).
 *
 * Online  — submits directly to the API; on any network or server error falls back to queuing.
 * Offline — serialises the request as JSON and persists it in the [pending_operations] table.
 *
 * [SyncManager] calls [processOperation] for each queued row once connectivity is restored.
 */
class OperationRepository(
    private val pendingDao: PendingOperationDao,
    private val api: ApiService,
    private val gson: Gson,
    private val connectivity: ConnectivityMonitor,
) {
    suspend fun createExpense(req: CreateExpenseRequest): SaveResult =
        submit("EXPENSE", req)

    suspend fun createIncome(req: CreateIncomeRequest): SaveResult =
        submit("INCOME", req)

    suspend fun createProduceSale(req: CreateProduceSaleRequest): SaveResult =
        submit("PRODUCE", req)

    suspend fun createRepair(req: CreateRepairRequest): SaveResult =
        submit("REPAIR", req)

    // ── Internal ──────────────────────────────────────────────────────────────

    private suspend fun <T> submit(type: String, req: T): SaveResult {
        val payload = gson.toJson(req)
        return if (connectivity.isOnline.value) {
            try {
                dispatch(type, payload)
                SaveResult.Saved
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Server/network error — queue so the user doesn't lose the entry
                enqueue(type, payload)
                SaveResult.Queued
            }
        } else {
            enqueue(type, payload)
            SaveResult.Queued
        }
    }

    private suspend fun dispatch(type: String, payload: String) {
        when (type) {
            "EXPENSE" -> api.createExpense(gson.fromJson(payload, CreateExpenseRequest::class.java))
            "INCOME"  -> api.createIncome(gson.fromJson(payload, CreateIncomeRequest::class.java))
            "PRODUCE" -> api.createProduceSale(gson.fromJson(payload, CreateProduceSaleRequest::class.java))
            "REPAIR"  -> api.createRepair(gson.fromJson(payload, CreateRepairRequest::class.java))
        }
    }

    private suspend fun enqueue(type: String, payload: String) {
        pendingDao.insert(PendingOperationEntity(type = type, payload = payload))
    }

    /**
     * Attempts to flush one queued operation to the server.
     * Called sequentially by [SyncManager] during a sync pass.
     *
     * On success  — deletes the row.
     * On failure  — increments [retryCount]; marks FAILED after [MAX_RETRIES].
     */
    suspend fun processOperation(op: PendingOperationEntity): Boolean {
        return try {
            dispatch(op.type, op.payload)
            pendingDao.delete(op)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            if (op.retryCount >= MAX_RETRIES) {
                pendingDao.update(op.copy(status = "FAILED"))
            } else {
                pendingDao.update(op.copy(retryCount = op.retryCount + 1))
            }
            false
        }
    }
}
