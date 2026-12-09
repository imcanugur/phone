package tr.canugur.phone

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.dsl.module
import tr.canugur.phone.core.common.coreCommonModule
import tr.canugur.phone.core.database.coreDatabaseModule
import tr.canugur.phone.core.navigation.AppNavigator
import tr.canugur.phone.core.navigation.DefaultAppNavigator
import tr.canugur.phone.core.recorder.coreRecorderEngineModule
import tr.canugur.phone.feature.dialer.data.dialerDataModule
import tr.canugur.phone.feature.dialer.ui.dialerUiModule
import tr.canugur.phone.feature.recordings.data.recordingsDataModule
import tr.canugur.phone.feature.recordings.ui.recordingsUiModule
import tr.canugur.phone.feature.sync.data.syncDataModule
import tr.canugur.phone.feature.sync.ui.syncUiModule

private val appNavigationModule = module {
    single<AppNavigator> { DefaultAppNavigator() }
}

class PhoneApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@PhoneApplication)
            modules(
                coreCommonModule,
                coreDatabaseModule,
                coreRecorderEngineModule,
                appNavigationModule,
                dialerDataModule,
                dialerUiModule,
                recordingsDataModule,
                recordingsUiModule,
                syncDataModule,
                syncUiModule,
            )
        }
    }
}
