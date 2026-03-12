package com.shirakalu.manager.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shirakalu.manager.data.network.model.Asset
import com.shirakalu.manager.data.network.model.ExpenseCategory
import com.shirakalu.manager.data.network.model.Season
import com.shirakalu.manager.data.repository.LookupRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FormData(
    val categories: List<ExpenseCategory> = emptyList(),
    val seasons: List<Season> = emptyList(),
    val assets: List<Asset> = emptyList(),
    // Dropdown options sourced from the database (value to display label)
    val paymentMethods: List<Pair<String, String>> = emptyList(),
    val rateTypes: List<Pair<String, String>> = emptyList(),
    val produceCategories: List<Pair<String, String>> = emptyList(),
    val repairStatuses: List<Pair<String, String>> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null,
)

// Internal grouping type — avoids needing a Quadruple
private data class LookupGroup(
    val paymentMethods: List<Pair<String, String>>,
    val rateTypes: List<Pair<String, String>>,
    val produceCategories: List<Pair<String, String>>,
    val repairStatuses: List<Pair<String, String>>,
)

/**
 * Shared ViewModel for all data-entry screens.
 *
 * Reads all data from Room via [LookupRepository] — screens get data immediately,
 * even offline. Reference data (categories / seasons / assets) and dropdown options
 * (payment methods, rate types, etc.) are all served from the local cache.
 *
 * [refresh] triggers a background sync with the server; called on init and can be
 * triggered again by a pull-to-refresh gesture.
 */
class FormDataViewModel(private val repo: LookupRepository) : ViewModel() {

    val data: StateFlow<FormData> = combine(
        // Group 1: entity reference data
        combine(repo.categories, repo.seasons, repo.assets) { cats, seas, asts ->
            Triple(cats, seas, asts)
        },
        // Group 2: dropdown lookup values
        combine(
            repo.getByType("payment_method"),
            repo.getByType("rate_type"),
            repo.getByType("produce_category"),
            repo.getByType("repair_status"),
        ) { pm, rt, pc, rs ->
            LookupGroup(pm, rt, pc, rs)
        },
    ) { (cats, seas, asts), lookups ->
        FormData(
            categories      = cats,
            seasons         = seas,
            assets          = asts,
            paymentMethods  = lookups.paymentMethods,
            rateTypes       = lookups.rateTypes,
            produceCategories = lookups.produceCategories,
            repairStatuses  = lookups.repairStatuses,
            loading         = false,
        )
    }.stateIn(
        scope        = viewModelScope,
        started      = SharingStarted.Eagerly,
        initialValue = FormData(loading = true),
    )

    init { refresh() }

    fun refresh() {
        viewModelScope.launch { repo.refresh() }
    }
}
