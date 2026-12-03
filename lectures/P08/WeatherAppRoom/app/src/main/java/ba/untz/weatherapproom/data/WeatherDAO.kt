package ba.untz.weatherapproom.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDAO{
    @Query("SELECT * FROM weather WHERE city = :city")
    fun observeWeather(city: String) : Flow<WeatherEntity?>

    @Upsert
    suspend fun saveWeather(weather: WeatherEntity)
}