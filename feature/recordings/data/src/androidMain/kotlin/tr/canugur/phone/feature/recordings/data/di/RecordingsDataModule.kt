package tr.canugur.phone.feature.recordings.data.di

import org.koin.dsl.module
import tr.canugur.phone.feature.recordings.data.AndroidAudioPlayerAdapter
import tr.canugur.phone.feature.recordings.data.RecordingsRepositoryImpl
import tr.canugur.phone.feature.recordings.data.ShizukuControlAdapter
import tr.canugur.phone.feature.recordings.domain.AudioPlayerPort
import tr.canugur.phone.feature.recordings.domain.RecordingsRepository
import tr.canugur.phone.feature.recordings.domain.ShizukuControlPort

val recordingsDataModule = module {
    single<RecordingsRepository> { RecordingsRepositoryImpl(get(), get()) }
    single<AudioPlayerPort> { AndroidAudioPlayerAdapter(get()) }
    single<ShizukuControlPort> { ShizukuControlAdapter(get()) }
}
