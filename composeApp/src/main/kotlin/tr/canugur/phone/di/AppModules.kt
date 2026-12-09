package tr.canugur.phone.di

import org.koin.dsl.module
import tr.canugur.phone.core.common.coreCommonModule
import tr.canugur.phone.core.database.di.coreDatabaseModule
import tr.canugur.phone.core.navigation.AppNavigator
import tr.canugur.phone.core.navigation.DefaultAppNavigator
import tr.canugur.phone.core.recorder.di.coreRecorderEngineModule
import tr.canugur.phone.feature.dialer.data.di.dialerDataModule
import tr.canugur.phone.feature.dialer.ui.dialerUiModule
import tr.canugur.phone.feature.recordings.data.di.recordingsDataModule
import tr.canugur.phone.feature.recordings.ui.recordingsUiModule
import tr.canugur.phone.feature.sync.data.di.syncDataModule
import tr.canugur.phone.feature.sync.ui.syncUiModule

private val appNavigationModule = module {
    single<AppNavigator> { DefaultAppNavigator() }
}

val appKoinModules = listOf(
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
