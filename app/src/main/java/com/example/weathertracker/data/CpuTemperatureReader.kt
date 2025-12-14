package com.example.weathertracker.data

import java.io.File
import java.io.FileReader
import java.io.BufferedReader

object CpuTemperatureReader {
    private val thermalZones = listOf(
        "/sys/class/thermal/thermal_zone0/temp",
        "/sys/class/thermal/thermal_zone1/temp",
        "/sys/class/thermal/thermal_zone2/temp",
        "/sys/class/thermal/thermal_zone3/temp",
        "/sys/devices/virtual/thermal/thermal_zone0/temp",
        "/sys/devices/virtual/thermal/thermal_zone1/temp",
        "/sys/devices/virtual/thermal/thermal_zone2/temp",
        "/sys/devices/virtual/thermal/thermal_zone3/temp",
        "/sys/class/hwmon/hwmon0/temp1_input",
        "/sys/class/hwmon/hwmon1/temp1_input",
        "/sys/class/hwmon/hwmon2/temp1_input"
    )
    
    fun getCpuTemperature(): Float? {
        val temperatures = mutableListOf<Float>()
        
        thermalZones.forEach { path ->
            try {
                val file = File(path)
                if (file.exists() && file.canRead()) {
                    val reader = BufferedReader(FileReader(file))
                    val tempString = reader.readLine()?.trim()
                    reader.close()
                    
                    tempString?.toFloatOrNull()?.let { temp ->
                        // Most thermal zones report in millidegrees, convert to Celsius
                        val tempCelsius = if (temp > 1000) temp / 1000f else temp
                        if (tempCelsius in -50f..150f) { // Sanity check
                            temperatures.add(tempCelsius)
                        }
                    }
                }
            } catch (e: Exception) {
                // Ignore errors and try next file
            }
        }
        
        // Return the maximum temperature found (hottest core)
        return temperatures.maxOrNull()
    }
    
    fun getAverageTemperature(): Float? {
        val temperatures = mutableListOf<Float>()
        
        thermalZones.forEach { path ->
            try {
                val file = File(path)
                if (file.exists() && file.canRead()) {
                    val reader = BufferedReader(FileReader(file))
                    val tempString = reader.readLine()?.trim()
                    reader.close()
                    
                    tempString?.toFloatOrNull()?.let { temp ->
                        val tempCelsius = if (temp > 1000) temp / 1000f else temp
                        if (tempCelsius in -50f..150f) {
                            temperatures.add(tempCelsius)
                        }
                    }
                }
            } catch (e: Exception) {
                // Ignore errors
            }
        }
        
        return if (temperatures.isNotEmpty()) {
            temperatures.average().toFloat()
        } else {
            null
        }
    }
}
