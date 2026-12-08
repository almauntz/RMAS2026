package ba.untz.weatherapproom

import android.content.Context
import ba.untz.weatherapproom.data.AppDatabase
import ba.untz.weatherapproom.data.SettingsStore
import ba.untz.weatherapproom.data.WeatherClient
import ba.untz.weatherapproom.data.WeatherRepository

class AppContainer(context: Context){
    private val database = AppDatabase.getInstance(context)
    private val settings = SettingsStore(context)

    val weatherRepository = WeatherRepository(
        api = WeatherClient.api,
        dao = database.weatherDao(),
        settings = settings
    )


}