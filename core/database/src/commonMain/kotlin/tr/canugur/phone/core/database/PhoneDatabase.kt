package tr.canugur.phone.core.database

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import tr.canugur.phone.core.database.dao.CallRecordDao
import tr.canugur.phone.core.database.entity.CallRecordEntity

@Database(
    entities = [CallRecordEntity::class],
    version = 1,
    exportSchema = true,
)
@ConstructedBy(PhoneDatabaseConstructor::class)
abstract class PhoneDatabase : RoomDatabase() {
    abstract fun callRecordDao(): CallRecordDao
}

@Suppress("KotlinNoActualForExpect", "NO_ACTUAL_FOR_EXPECT")
expect object PhoneDatabaseConstructor : RoomDatabaseConstructor<PhoneDatabase> {
    override fun initialize(): PhoneDatabase
}

interface PhoneDatabaseFactory {
    fun create(): PhoneDatabase
}
