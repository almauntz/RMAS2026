package ba.untz.weatherapproom.ui
import androidx.compose.foundation.layout.Arrangement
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
import ba.untz.weatherapproom.data.WeatherEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Stateful: talks to the ViewModel
@Composable
fun WeatherScreen(
    modifier: Modifier = Modifier,
    viewModel: WeatherViewModel = viewModel(factory = WeatherViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically)
    ) {
        CityChips(state.city, onSelect = viewModel::selectCity)

        val weather = state.weather
        when {
            weather != null ->
                WeatherContent(state, weather, onRefresh = viewModel::refresh)
            state.isRefreshing ->
                CircularProgressIndicator()
            else ->
                ErrorContent(
                    message = state.error ?: "No saved data yet.",
                    onRetry = viewModel::refresh
                )
        }
    }
}

@Composable
fun CityChips(selected: City, onSelect: (City) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        City.entries.forEach { city ->
            FilterChip(
                selected = city == selected,
                onClick = { onSelect(city) },
                label = { Text(city.displayName) }
            )
        }
    }
}

// Stateless: only shows data and reports clicks
@Composable
fun WeatherContent(state: WeatherUiState, weather: WeatherEntity, onRefresh: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(state.city.displayName, style = MaterialTheme.typography.headlineMedium)
        Text("${weather.temperature} °C", style = MaterialTheme.typography.displayLarge)
        Text(weatherDescription(weather.weatherCode), style = MaterialTheme.typography.titleMedium)
        Text("Wind: ${weather.windSpeed} km/h")

        val error = state.error
        if (error != null) {
            Text(error, color = MaterialTheme.colorScheme.error)
        }
        Text(
            statusText(weather.fetchedAt, state.isRefreshing),
            style = MaterialTheme.typography.bodySmall
        )
        Button(onClick = onRefresh, enabled = !state.isRefreshing) { Text("Refresh") }
    }
}

@Composable
fun ErrorContent(message: String, onRetry: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(message, color = MaterialTheme.colorScheme.error)
        Button(onClick = onRetry) { Text("Try again") }
    }
}

const val STALE_AFTER_MS = 60 * 60 * 1000L   // 1 hour

fun statusText(fetchedAt: Long, isRefreshing: Boolean): String {
    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(fetchedAt))
    val age = System.currentTimeMillis() - fetchedAt
    return when {
        isRefreshing -> "Refreshing…"
        age > STALE_AFTER_MS -> "Old data · updated at $time"
        age < 60_000 -> "Updated just now"
        else -> "Updated at $time"
    }
}

// WMO weather codes from the Open-Meteo docs (same as in Lecture 7)
fun weatherDescription(code: Int): String = when (code) {
    0 -> "Clear sky"
    1, 2 -> "Partly cloudy"
    3 -> "Overcast"
    45, 48 -> "Fog"
    in 51..57 -> "Drizzle"
    in 61..67 -> "Rain"
    in 71..77 -> "Snow"
    in 80..82 -> "Rain showers"
    85, 86 -> "Snow showers"
    in 95..99 -> "Thunderstorm"
    else -> "Unknown"
}