package tr.canugur.phone

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import tr.canugur.phone.di.appKoinModules

class PhoneApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@PhoneApplication)
            modules(appKoinModules)
        }
    }
}
