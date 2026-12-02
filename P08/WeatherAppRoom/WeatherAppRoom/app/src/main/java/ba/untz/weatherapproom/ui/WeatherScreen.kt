package ba.untz.weatherapproom.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ba.untz.weatherapproom.data.City
import ba.untz.weatherapproom.data.WeatherResponse


@Composable
fun WeatherScreen(
    modifier: Modifier = Modifier,
    viewModel: WeatherViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val city by viewModel.city.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically)
    ) {

        CityChips(selected = city, onSelect = viewModel::selectCity)
        when (val s = state) {
            WeatherUiState.Loading -> CircularProgressIndicator()
            is WeatherUiState.Success -> WeatherContent(
                weather = s.weather,
                city.displayName,
                onRefresh = viewModel::loadWeather)
            is WeatherUiState.Error -> ErrorContent(
                message = s.message,
                onRetry = viewModel::loadWeather
            )
        }

    }
}

@Composable
fun CityChips(selected: City, onSelect: (City) -> Unit){
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        City.entries.forEach { city ->
            FilterChip(
                selected = city == selected,
                onClick = {onSelect(city)},
                label = { Text(city.displayName)}
            )
        }
    }
}

@Composable
fun WeatherContent(
    weather: WeatherResponse,
    cityName: String,
    onRefresh: () -> Unit
){
    Column(
        modifier = Modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(cityName, style = MaterialTheme.typography.titleMedium)
        Text("${weather.current.temperature} ${weather.currentUnits.temperature}",
            style = MaterialTheme.typography.displayMedium)
        Text("Wind: ${weather.current.windSpeed} ${weather.currentUnits.windSpeed}")
        Button(onClick =  onRefresh) {
            Text("Refresh")
        }
    }


}

@Composable
fun ErrorContent(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(message, color = MaterialTheme.colorScheme.error)
        Button(onRetry) {
            Text("Try again")
        }
    }
}



