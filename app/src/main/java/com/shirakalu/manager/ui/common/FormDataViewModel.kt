package com.shirakalu.manager.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shirakalu.manager.data.network.ApiService
import com.shirakalu.manager.data.network.model.Asset
import com.shirakalu.manager.data.network.model.ExpenseCategory
import com.shirakalu.manager.data.network.model.Season
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FormData(
    val categories: List<ExpenseCategory> = emptyList(),
    val seasons: List<Season> = emptyList(),
    val assets: List<Asset> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null,
)

class FormDataViewModel(private val api: ApiService) : ViewModel() {

    private val _data = MutableStateFlow(FormData())
    val data = _data.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _data.value = FormData(loading = true)
            try {
                val categories = async { api.getCategories() }
                val seasons     = async { api.getSeasons() }
                val assets      = async { api.getAssets() }
                _data.value = FormData(
                    categories = categories.await(),
                    seasons    = seasons.await(),
                    assets     = assets.await(),
                    loading    = false,
                )
            } catch (e: Exception) {
                _data.value = FormData(loading = false, error = e.message)
            }
        }
    }
}
