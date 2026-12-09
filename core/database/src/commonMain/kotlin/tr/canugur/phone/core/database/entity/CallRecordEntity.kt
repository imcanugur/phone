package tr.canugur.phone.core.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "call_records")
data class CallRecordEntity(
    @PrimaryKey val id: String,
    val phoneNumber: String,
    val contactName: String?,
    val direction: String,
    val startedAtEpochMs: Long,
    val durationSeconds: Long,
    val localFilePath: String,
    val fileSizeBytes: Long,
    val syncState: String,
    val driveFileId: String?,
    val driveWebViewLink: String?,
    val calendarEventId: String?,
)
