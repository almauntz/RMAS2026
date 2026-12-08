package ba.untz.weatherapproom.data

import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.SerializationException
import okio.IOException
import retrofit2.HttpException

sealed interface RefreshResult{
    data object Success: RefreshResult
    data class Error(val message: String): RefreshResult
}

class WeatherRepository(
    private val api: WeatherAPI,
    private val dao: WeatherDAO,
    private val settings: SettingsStore
){
    val selectedCity: Flow<City> = settings.city

    suspend fun selectCity(city: City) = settings.saveCity(city)

    fun observeWeather(city: City): Flow<WeatherEntity?> =
        dao.observeWeather(city.name)

    suspend fun refresh(city: City) : RefreshResult =
        try{
            val response = api.getCurrentWeather(latitude = city.lat, longitude = city.lon)
            dao.saveWeather(response.toEntity(city))
            RefreshResult.Success
        }
        catch (e: IOException){
            RefreshResult.Error("No internet connection")
        } catch (e: HttpException){
            RefreshResult.Error("Server error: ${e.code()}")
        } catch (e: SerializationException){
            RefreshResult.Error("Unexpected data from server")
        }

}