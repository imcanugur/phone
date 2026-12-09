package tr.canugur.phone.core.recorder.di

import org.koin.dsl.module
import tr.canugur.phone.core.recorder.CallRecorderPort
import tr.canugur.phone.core.recorder.ShizukuCallRecorderAdapter

val coreRecorderEngineModule = module {
    single<CallRecorderPort> { ShizukuCallRecorderAdapter(get(), get()) }
}
