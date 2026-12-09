package tr.canugur.phone.feature.sync.data.di

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.dsl.module
import tr.canugur.phone.feature.sync.data.GoogleDriveCalendarSyncAdapter
import tr.canugur.phone.feature.sync.domain.SyncRepository

val syncDataModule = module {
    single {
        HttpClient(OkHttp) {
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        encodeDefaults = true
                    },
                )
            }
        }
    }
    single<SyncRepository> { GoogleDriveCalendarSyncAdapter(get(), get(), get()) }
}
