package com.example.weathertracker.data

data class WeatherResponse(
    val name: String,
    val main: Main,
    val weather: List<Weather>,
    val wind: Wind,
    val sys: Sys
)

data class Main(
    val temp: Double,
    val feels_like: Double,
    val temp_min: Double,
    val temp_max: Double,
    val humidity: Int,
    val pressure: Int
)

data class Weather(
    val main: String,
    val description: String,
    val icon: String
)

data class Wind(
    val speed: Double
)

data class Sys(
    val country: String
)

data class CityWeather(
    val cityName: String,
    val country: String,
    val temperature: Double,
    val feelsLike: Double,
    val minTemp: Double,
    val maxTemp: Double,
    val humidity: Int,
    val pressure: Int,
    val windSpeed: Double,
    val condition: String,
    val description: String,
    val icon: String
)

// Extension function to convert WeatherResponse to CityWeather
fun WeatherResponse.toCityWeather(): CityWeather {
    return CityWeather(
        cityName = this.name,
        country = this.sys.country,
        temperature = this.main.temp,
        feelsLike = this.main.feels_like,
        minTemp = this.main.temp_min,
        maxTemp = this.main.temp_max,
        humidity = this.main.humidity,
        pressure = this.main.pressure,
        windSpeed = this.wind.speed,
        condition = this.weather.firstOrNull()?.main ?: "Unknown",
        description = this.weather.firstOrNull()?.description ?: "Unknown",
        icon = this.weather.firstOrNull()?.icon ?: "01d"
    )
}
