package ba.untz.weatherapproom.data

import android.health.connect.datatypes.units.Temperature
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather")
data class WeatherEntity(
    @PrimaryKey val city: String,
    val temperature: Double,
    val windSpeed: Double,
    val weatherCode: Int,
    val humidity: Int = 0,
    val fetchedAt: Long
)

fun WeatherResponse.toEntity(city: City) = WeatherEntity(
    city = city.name,
    temperature = current.temperature,
    windSpeed = current.windSpeed,
    weatherCode = current.weatherCode,
    fetchedAt = System.currentTimeMillis()
)