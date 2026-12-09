package tr.canugur.phone.core.database.di

import org.koin.dsl.module
import tr.canugur.phone.core.database.AndroidPhoneDatabaseFactory
import tr.canugur.phone.core.database.PhoneDatabase
import tr.canugur.phone.core.database.PhoneDatabaseFactory

val coreDatabaseModule = module {
    single<PhoneDatabaseFactory> { AndroidPhoneDatabaseFactory(get(), get()) }
    single<PhoneDatabase> { get<PhoneDatabaseFactory>().create() }
    single { get<PhoneDatabase>().callRecordDao() }
}
