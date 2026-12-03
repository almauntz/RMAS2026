package ba.untz.weatherapproom.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ba.untz.weatherapproom.data.AppDatabase
import ba.untz.weatherapproom.data.City
import ba.untz.weatherapproom.data.SettingsStore
import ba.untz.weatherapproom.data.WeatherClient
import ba.untz.weatherapproom.data.WeatherEntity
import ba.untz.weatherapproom.data.WeatherResponse
import ba.untz.weatherapproom.data.toEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import okio.IOException
import retrofit2.HttpException

/*sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(val weather: WeatherResponse): WeatherUiState
    data class Error(val message: String): WeatherUiState
}*/
// The fields can be true together: old data AND an error
data class WeatherUiState(
    val city: City = City.TUZLA,
    val weather: WeatherEntity? = null,
    val isRefreshing: Boolean = false,
    val error: String? = null
)

//class WeatherViewModel : ViewModel(){
class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).weatherDao()

    private val settings = SettingsStore(application)
    private val _uiState = MutableStateFlow(WeatherUiState(isRefreshing = true))
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private var observeJob: Job? = null

    init {
        viewModelScope.launch {
            showCity(settings.city.first())
        }
    }

    fun selectCity(city: City) {
        viewModelScope.launch { settings.saveCity(city) }
        showCity(city)
    }

    private fun showCity(city: City) {
        _uiState.update {
            it.copy(city = city, weather = null, error = null)
        }
        // The screen reads only from the database
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            dao.observeWeather(city.name).collect { saved ->
                _uiState.update { it.copy(weather = saved) }
            }
        }
        refresh()
    }

    fun refresh() {
        val city = _uiState.value.city
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, error = null) }
            try {
                val response = WeatherClient.api.getCurrentWeather(
                    latitude = city.lat, longitude = city.lon)
                // The network writes only into the database
                dao.saveWeather(response.toEntity(city))
            } catch (e: IOException) {
                showError("No internet connection.")
            } catch (e: HttpException) {
                showError("Server error: ${e.code()}")
            } catch (e: SerializationException) {
                showError("Unexpected data from server.")
            } finally {
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    private fun showError(message: String) =
        _uiState.update { it.copy(error = message) }
}