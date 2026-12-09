package tr.canugur.phone.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow
import tr.canugur.phone.core.database.entity.CallRecordEntity

@Dao
interface CallRecordDao {
    @Query("SELECT * FROM call_records ORDER BY startedAtEpochMs DESC")
    fun observeAll(): Flow<List<CallRecordEntity>>

    @Query("SELECT * FROM call_records WHERE syncState = :syncState ORDER BY startedAtEpochMs DESC")
    fun observeBySyncState(syncState: String): Flow<List<CallRecordEntity>>

    @Query("SELECT * FROM call_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CallRecordEntity?

    @Upsert
    suspend fun upsert(entity: CallRecordEntity)

    @Query(
        """
        UPDATE call_records
        SET syncState = :syncState,
            driveFileId = :driveFileId,
            driveWebViewLink = :driveWebViewLink,
            calendarEventId = :calendarEventId
        WHERE id = :id
        """,
    )
    suspend fun updateSyncMetadata(
        id: String,
        syncState: String,
        driveFileId: String?,
        driveWebViewLink: String?,
        calendarEventId: String?,
    )

    @Query("DELETE FROM call_records WHERE id = :id")
    suspend fun deleteById(id: String)
}
