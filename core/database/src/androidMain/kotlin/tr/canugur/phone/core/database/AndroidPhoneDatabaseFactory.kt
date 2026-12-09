package tr.canugur.phone.core.database

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import org.koin.dsl.module
import tr.canugur.phone.core.common.DispatcherProvider

class AndroidPhoneDatabaseFactory(
    private val context: Context,
    private val dispatchers: DispatcherProvider,
) : PhoneDatabaseFactory {
    override fun create(): PhoneDatabase {
        val dbFile = context.applicationContext.getDatabasePath("phone_recordings.db")
        return Room.databaseBuilder<PhoneDatabase>(
            context = context.applicationContext,
            name = dbFile.absolutePath,
        )
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(dispatchers.io)
            .build()
    }
}

val coreDatabaseModule = module {
    single<PhoneDatabaseFactory> { AndroidPhoneDatabaseFactory(get(), get()) }
    single<PhoneDatabase> { get<PhoneDatabaseFactory>().create() }
    single { get<PhoneDatabase>().callRecordDao() }
}
