package com.example.mobileadvapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileadvapp.utils.NetworkSimulator
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

data class AsyncUiState(
    val progress: Int = 0,
    val userName: String? = null,
    val error: String? = null,
    val isCancelled: Boolean = false
)

class AsyncViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AsyncUiState())
    val uiState: StateFlow<AsyncUiState> = _uiState.asStateFlow()

    private var fetchJob: Job? = null

    fun startDataFetch(failAt: Int? = null) {
        fetchJob?.cancel()
        _uiState.value = AsyncUiState()

        fetchJob = viewModelScope.launch {
            combine(
                NetworkSimulator.fetchRealtimeData(failAt).onStart { emit(0) },
                NetworkSimulator.fetchUserProfile()
                    .map<String, String?> { it }
                    .onStart { emit(null) }
            ) { progress, name ->
                AsyncUiState(progress = progress, userName = name)
            }
                .catch { e ->
                    if (e !is IllegalStateException) throw e
                    emit(_uiState.value.copy(error = e.message ?: "Terjadi kesalahan"))
                }
                .collect { _uiState.value = it }
        }
    }

    fun cancelDataFetch() {
        val job = fetchJob ?: return
        if (!job.isActive) return

        job.cancel()
        _uiState.value = _uiState.value.copy(isCancelled = true)
    }
}