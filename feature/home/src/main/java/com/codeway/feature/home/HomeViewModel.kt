package com.codeway.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val imageUrl: String? = null
)

data class HomeUiState(
    val items: List<HomeItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isRefreshing: Boolean = false
)

sealed interface HomeEvent {
    data object Refresh : HomeEvent
    data object Retry : HomeEvent
    data class ItemClicked(val item: HomeItem) : HomeEvent
}

@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadItems()
    }

    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.Refresh -> refresh()
            is HomeEvent.Retry -> loadItems()
            is HomeEvent.ItemClicked -> {
                // TODO: Navigate to detail
            }
        }
    }

    private fun loadItems() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            // TODO: Replace with actual UseCase call
            // Demo data for archetype
            kotlinx.coroutines.delay(1000)
            val demoItems = List(10) { index ->
                HomeItem(
                    id = "$index",
                    title = "Elemento ${index + 1}",
                    subtitle = "Descripción del elemento ${index + 1}",
                    imageUrl = null
                )
            }
            _uiState.update { it.copy(items = demoItems, isLoading = false) }
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            kotlinx.coroutines.delay(1000)
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }
}
