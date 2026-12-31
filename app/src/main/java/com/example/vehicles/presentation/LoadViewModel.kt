package com.example.vehicles.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vehicles.domain.VehicleError
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class UiState<T>(val data: T? = null, val isLoading: Boolean = false, val error: String? = null)

/** Shared by both screens: load, refresh, and keep old data if a refresh fails. */
class LoadViewModel<T>(private val fetch: suspend () -> T) : ViewModel() {
    private val _state = MutableStateFlow(UiState<T>())
    val state: StateFlow<UiState<T>> = _state.asStateFlow()
    private var job: Job? = null

    init { refresh() }

    fun refresh() {
        if (job?.isActive == true) return
        job = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val data = fetch()
                _state.value = UiState(data = data)
            } catch (e: VehicleError) {
                _state.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }
}
