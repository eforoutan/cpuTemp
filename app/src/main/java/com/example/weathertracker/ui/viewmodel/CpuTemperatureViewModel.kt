package com.example.weathertracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weathertracker.data.CpuTemperatureReader
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CpuTemperatureState(
    val temperature: Float? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isMonitoring: Boolean = false
)

class CpuTemperatureViewModel : ViewModel() {
    private val _state = MutableStateFlow(CpuTemperatureState())
    val state: StateFlow<CpuTemperatureState> = _state.asStateFlow()
    
    private var monitoringJob: Job? = null
    
    init {
        startMonitoring()
    }
    
    fun startMonitoring() {
        if (_state.value.isMonitoring) return
        
        _state.value = _state.value.copy(isMonitoring = true)
        
        monitoringJob = viewModelScope.launch {
            while (true) {
                try {
                    val temp = CpuTemperatureReader.getCpuTemperature()
                    _state.value = _state.value.copy(
                        temperature = temp,
                        isLoading = false,
                        error = if (temp == null) "Unable to read CPU temperature" else null
                    )
                } catch (e: Exception) {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = "Error reading temperature: ${e.message}"
                    )
                }
                delay(1000) // Update every second
            }
        }
    }
    
    fun stopMonitoring() {
        monitoringJob?.cancel()
        _state.value = _state.value.copy(isMonitoring = false)
    }
    
    fun refresh() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                val temp = CpuTemperatureReader.getCpuTemperature()
                _state.value = _state.value.copy(
                    temperature = temp,
                    isLoading = false,
                    error = if (temp == null) "Unable to read CPU temperature" else null
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Error reading temperature: ${e.message}"
                )
            }
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        stopMonitoring()
    }
}
