package ba.untz.weatherapproom.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ba.untz.weatherapproom.data.City
import ba.untz.weatherapproom.data.WeatherClient
import ba.untz.weatherapproom.data.WeatherResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okio.IOException
import retrofit2.HttpException

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(val weather: WeatherResponse): WeatherUiState
    data class Error(val message: String): WeatherUiState
}

class WeatherViewModel : ViewModel(){

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)

    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _city = MutableStateFlow(City.TUZLA)
    val city: StateFlow<City> = _city.asStateFlow()

    fun selectCity(newCity: City){
        _city.value = newCity
        loadWeather()
    }

    init {
        loadWeather()
    }

    fun loadWeather(){
        _uiState.value = WeatherUiState.Loading
        viewModelScope.launch {
            _uiState.value = try{
                val c = _city.value
                val weather = WeatherClient.api.getCurrentWeather(
                    longitude = c.lon,
                    latitude = c.lat
                )
                WeatherUiState.Success(weather)
            } catch (e: IOException){
                WeatherUiState.Error("no Internet connection")
            } catch (e: HttpException){
                WeatherUiState.Error("server error: ${e.message}")
            }
        }
    }


}