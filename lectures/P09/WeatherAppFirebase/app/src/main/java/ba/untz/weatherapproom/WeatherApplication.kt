package ba.untz.weatherapproom

import android.app.Application

class WeatherApplication : Application(){
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}