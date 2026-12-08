package ba.untz.weatherapproom.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// One DataStore file for the whole app. Top level, only once.
private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsStore(private val context: Context) {

    private val cityKey = stringPreferencesKey("city")

    val city: Flow<City> = context.dataStore.data.map { prefs ->
        City.entries.find { it.name == prefs[cityKey] } ?: City.TUZLA
    }

    suspend fun saveCity(city: City) {
        context.dataStore.edit { prefs -> prefs[cityKey] = city.name }
    }
}