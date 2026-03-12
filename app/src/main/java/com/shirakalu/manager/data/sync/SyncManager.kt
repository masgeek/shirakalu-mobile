package com.shirakalu.manager.data.sync

import com.shirakalu.manager.data.local.dao.PendingOperationDao
import com.shirakalu.manager.data.network.ConnectivityMonitor
import com.shirakalu.manager.data.repository.LookupRepository
import com.shirakalu.manager.data.repository.OperationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch

/**
 * Background service that reacts to connectivity transitions and drives synchronisation.
 *
 * On [start], it subscribes to [ConnectivityMonitor.isOnline].
 * Each time the device comes back online (leading edge only — skips the initial value)
 * it runs a full sync pass:
 *
 *   1. Drain the pending_operations queue — submit each unsent write to the API in order.
 *   2. Refresh lookup caches (categories, seasons, assets) from the server.
 *
 * The [CoroutineScope] uses a [SupervisorJob] so individual sync failures do not cancel the
 * observer, and [Dispatchers.IO] to keep all DB / network work off the main thread.
 */
class SyncManager(
    private val operationRepo: OperationRepository,
    private val lookupRepo: LookupRepository,
    private val pendingDao: PendingOperationDao,
    private val connectivity: ConnectivityMonitor,
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun start() {
        scope.launch {
            connectivity.isOnline
                .drop(1)            // skip the initial emission; we only want reconnect events
                .filter { it }      // only act when transitioning to online
                .collect { syncAll() }
        }

        // Also run a sync on startup if we are already online
        scope.launch {
            if (connectivity.isOnline.value) syncAll()
        }
    }

    /** Public so callers (e.g. a manual refresh button) can trigger a sync on demand. */
    suspend fun syncAll() {
        val pending = pendingDao.getPendingOnce()
        pending.forEach { op -> operationRepo.processOperation(op) }
        lookupRepo.refresh()
    }
}
