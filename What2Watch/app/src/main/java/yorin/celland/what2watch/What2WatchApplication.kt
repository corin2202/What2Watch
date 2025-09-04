package yorin.celland.what2watch

import android.app.Application
import yorin.celland.what2watch.data.AppContainer
import yorin.celland.what2watch.data.AppDataContainer


// app container
class What2WatchApplication: Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppDataContainer(this)
    }
}