package x9.phantom

import android.app.Application
import x9.phantom.di.AppContainer

class X9Application : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
