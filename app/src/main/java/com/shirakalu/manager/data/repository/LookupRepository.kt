package com.shirakalu.manager.data.repository

import com.shirakalu.manager.data.local.dao.AssetDao
import com.shirakalu.manager.data.local.dao.ExpenseCategoryDao
import com.shirakalu.manager.data.local.dao.LookupValueDao
import com.shirakalu.manager.data.local.dao.SeasonDao
import com.shirakalu.manager.data.local.entity.LookupValueEntity
import com.shirakalu.manager.data.local.entity.toEntity
import com.shirakalu.manager.data.local.entity.toModel
import com.shirakalu.manager.data.network.ApiService
import com.shirakalu.manager.data.network.ConnectivityMonitor
import com.shirakalu.manager.data.network.model.Asset
import com.shirakalu.manager.data.network.model.ExpenseCategory
import com.shirakalu.manager.data.network.model.Season
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Single source of truth for all lookup / reference data.
 *
 * Read path  — Room Flows; data is available instantly even when offline.
 * Write path — [refresh] pulls from the API and atomically replaces each local cache.
 *
 * Lookup value types served via [getByType]:
 *   "payment_method"   — Cash / M-Pesa / Bank Transfer
 *   "rate_type"        — Per hour / Per day / Per km
 *   "produce_category" — Crops / Livestock / Eggs / Dairy / Honey / Other
 *   "repair_status"    — Pending / In Progress / Completed
 */
class LookupRepository(
    private val categoryDao: ExpenseCategoryDao,
    private val seasonDao: SeasonDao,
    private val assetDao: AssetDao,
    private val lookupValueDao: LookupValueDao,
    private val api: ApiService,
    private val connectivity: ConnectivityMonitor,
) {
    // ── Reference data flows ──────────────────────────────────────────────────

    val categories: Flow<List<ExpenseCategory>> =
        categoryDao.getAll().map { list -> list.map { it.toModel() } }

    val seasons: Flow<List<Season>> =
        seasonDao.getAll().map { list -> list.map { it.toModel() } }

    val assets: Flow<List<Asset>> =
        assetDao.getAll().map { list -> list.map { it.toModel() } }

    // ── Dropdown lookup flows ─────────────────────────────────────────────────

    /**
     * Returns a [Flow] of (value, label) pairs for the given lookup [type].
     * Backed by Room — emits immediately from the local cache.
     * The cache is populated from [DEFAULT_LOOKUPS] at DB creation and stays
     * in sync with the server after each [refresh] call.
     */
    fun getByType(type: String): Flow<List<Pair<String, String>>> =
        lookupValueDao.getByType(type).map { list -> list.map { it.value to it.label } }

    // ── Remote sync ───────────────────────────────────────────────────────────

    /** Pull fresh data from the server and replace all local caches atomically. */
    suspend fun refresh() {
        if (!connectivity.isOnline.value) return
        try {
            val cats     = api.getCategories()
            val seas     = api.getSeasons()
            val asts     = api.getAssets()
            val lookups  = api.getLookupValues()   // Map<type, List<LookupOption>>

            categoryDao.replaceAll(cats.map { it.toEntity() })
            seasonDao.replaceAll(seas.map { it.toEntity() })
            assetDao.replaceAll(asts.map { it.toEntity() })

            // Replace each lookup type independently so a missing type in the response
            // doesn't accidentally wipe a type that's still valid.
            for ((type, options) in lookups) {
                val entities = options.mapIndexed { idx, opt ->
                    LookupValueEntity(type = type, value = opt.value, label = opt.label, sortOrder = idx)
                }
                lookupValueDao.replaceByType(type, entities)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Stale cache is acceptable — silently absorb network / server errors
        }
    }
}
