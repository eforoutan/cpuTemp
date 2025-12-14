package com.example.weathertracker.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class CityRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "weather_tracker_prefs",
        Context.MODE_PRIVATE
    )
    private val gson = Gson()
    private val CITIES_KEY = "tracked_cities"
    private val FIRST_RUN_KEY = "first_run"
    
    private val defaultCities = listOf("New York", "London", "Tokyo", "Bangkok")
    
    init {
        if (isFirstRun()) {
            setCities(defaultCities)
            prefs.edit().putBoolean(FIRST_RUN_KEY, false).apply()
        }
    }
    
    private fun isFirstRun(): Boolean {
        return prefs.getBoolean(FIRST_RUN_KEY, true)
    }
    
    fun getCities(): List<String> {
        val citiesJson = prefs.getString(CITIES_KEY, null)
        return if (citiesJson != null) {
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson(citiesJson, type) ?: emptyList()
        } else {
            emptyList()
        }
    }
    
    fun addCity(cityName: String): Boolean {
        val cities = getCities().toMutableList()
        if (!cities.contains(cityName)) {
            cities.add(cityName)
            setCities(cities)
            return true
        }
        return false
    }
    
    fun removeCity(cityName: String) {
        val cities = getCities().toMutableList()
        cities.remove(cityName)
        setCities(cities)
    }
    
    private fun setCities(cities: List<String>) {
        val citiesJson = gson.toJson(cities)
        prefs.edit().putString(CITIES_KEY, citiesJson).apply()
    }
}
