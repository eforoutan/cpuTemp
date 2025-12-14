package com.example.weathertracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weathertracker.data.CityRepository
import com.example.weathertracker.data.WeatherApi
import com.example.weathertracker.data.WeatherResponse
import com.example.weathertracker.data.toCityWeather
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WeatherUiState(
    val cities: List<String> = emptyList(),
    val weatherData: Map<String, com.example.weathertracker.data.CityWeather> = emptyMap(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val addCityError: String? = null
)

class WeatherViewModel(private val cityRepository: CityRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()
    
    init {
        loadCities()
    }
    
    fun loadCities() {
        val cities = cityRepository.getCities()
        _uiState.value = _uiState.value.copy(cities = cities)
        cities.forEach { city ->
            loadWeatherForCity(city)
        }
    }
    
    fun addCity(cityName: String) {
        if (cityName.isBlank()) {
            _uiState.value = _uiState.value.copy(addCityError = "City name cannot be empty")
            return
        }
        
        viewModelScope.launch {
            try {
                // First verify the city exists by trying to fetch weather
                val response = WeatherApi.service.getWeather(
                    cityName = cityName.trim(),
                    apiKey = WeatherApi.API_KEY
                )
                
                // If successful, add to repository
                val added = cityRepository.addCity(cityName.trim())
                if (added) {
                    loadCities()
                    _uiState.value = _uiState.value.copy(addCityError = null)
                } else {
                    _uiState.value = _uiState.value.copy(addCityError = "City already tracked")
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    addCityError = "City not found. Please check the city name."
                )
            }
        }
    }
    
    fun removeCity(cityName: String) {
        cityRepository.removeCity(cityName)
        loadCities()
    }
    
    fun refreshWeather() {
        _uiState.value.cities.forEach { city ->
            loadWeatherForCity(city)
        }
    }
    
    private fun loadWeatherForCity(cityName: String) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                val response = WeatherApi.service.getWeather(
                    cityName = cityName,
                    apiKey = WeatherApi.API_KEY
                )
                val cityWeather = response.toCityWeather()
                val currentData = _uiState.value.weatherData.toMutableMap()
                currentData[cityName] = cityWeather
                _uiState.value = _uiState.value.copy(
                    weatherData = currentData,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load weather for $cityName: ${e.message}"
                )
            }
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null, addCityError = null)
    }
}
