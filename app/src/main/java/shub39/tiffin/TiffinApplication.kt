package shub39.tiffin

import android.app.Application
import shub39.tiffin.data.AppContainer
import shub39.tiffin.data.DefaultAppContainer

class TiffinApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
