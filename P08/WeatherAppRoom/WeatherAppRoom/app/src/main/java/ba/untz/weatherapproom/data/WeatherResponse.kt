package ba.untz.weatherapproom.data


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherResponse(
    val latitude: Double,
    val longitude:  Double,
    val timezone: String,
    @SerialName("current_units") val currentUnits: CurrentUnits,
    val current: Current
)

@Serializable
data class CurrentUnits(
    @SerialName("temperature_2m") val temperature: String,
    @SerialName("wind_speed_10m") val windSpeed: String
)

@Serializable
data class Current(
    val time: String,
    @SerialName("temperature_2m") val temperature: Double,
    @SerialName("wind_speed_10m") val windSpeed: Double,
    @SerialName("weather_code") val weatherCode: Int
)