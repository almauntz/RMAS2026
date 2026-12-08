package ba.untz.weatherapproom.ui


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ba.untz.weatherapproom.WeatherApplication
import ba.untz.weatherapproom.data.AppDatabase
import ba.untz.weatherapproom.data.City
import ba.untz.weatherapproom.data.RefreshResult
import ba.untz.weatherapproom.data.SettingsStore
import ba.untz.weatherapproom.data.WeatherEntity
import ba.untz.weatherapproom.data.WeatherRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY



data class WeatherUiState(
    val city: City = City.TUZLA,
    val weather: WeatherEntity? = null,
    val isRefreshing: Boolean = false,
    val error: String? = null
)

//class WeatherViewModel : ViewModel(){
class WeatherViewModel(
    private val repository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState(isRefreshing = true))
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private var observeJob: Job? = null

    init {
        viewModelScope.launch {
            showCity(repository.selectedCity.first())
        }
    }

    fun selectCity(city: City) {
        viewModelScope.launch { repository.selectCity(city) }
        showCity(city)
    }

    private fun showCity(city: City) {
        _uiState.update {
            it.copy(city = city, weather = null, error = null)
        }
        // The screen reads only from the database
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            repository.observeWeather(city).collect { saved ->
                _uiState.update { it.copy(weather = saved) }
            }
        }
        refresh()
    }

    fun refresh() {
        val city = _uiState.value.city
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, error = null) }
            val result = repository.refresh(city)
            _uiState.update {
                it.copy(
                    isRefreshing = false,
                    error = (result as? RefreshResult.Error)?.message
                )
            }
        }
    }

    companion object{
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as WeatherApplication
                WeatherViewModel(app.container.weatherRepository)
            }
        }
    }
}