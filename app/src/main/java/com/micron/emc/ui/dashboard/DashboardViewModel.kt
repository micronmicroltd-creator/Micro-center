package com.micron.emc.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val isMonitoring: Boolean = true,
    val ramUsage: Float = 0.33f,
    val storageUsage: Float = 0.16f,
    val batteryLevel: Int = 96,
    val networkStatus: String = "Wi-Fi",
    val lastChecked: String = "เมื่อสักครู่"
)

class DashboardViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        startSimulation()
    }

    private fun startSimulation() {
        viewModelScope.launch {
            while (isActive) {
                delay(5_000)
                _uiState.update { state ->
                    if (state.isMonitoring) {
                        state.copy(
                            ramUsage = (20..50).random() / 100f,
                            storageUsage = 0.162f,
                            lastChecked = "เมื่อสักครู่"
                        )
                    } else {
                        state
                    }
                }
            }
        }
    }

    fun toggleMonitoring() {
        _uiState.update { state -> state.copy(isMonitoring = !state.isMonitoring) }
    }
}
