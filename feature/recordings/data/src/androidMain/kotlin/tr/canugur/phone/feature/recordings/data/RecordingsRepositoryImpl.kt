package tr.canugur.phone.feature.recordings.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import tr.canugur.phone.core.common.DispatcherProvider
import tr.canugur.phone.core.database.dao.CallRecordDao
import tr.canugur.phone.core.model.AppError
import tr.canugur.phone.core.model.AppResult
import tr.canugur.phone.core.model.CallRecord
import tr.canugur.phone.feature.recordings.data.mapper.toDomain
import tr.canugur.phone.feature.recordings.domain.RecordingsRepository
import java.io.File

class RecordingsRepositoryImpl(
    private val dao: CallRecordDao,
    private val dispatchers: DispatcherProvider,
) : RecordingsRepository {

    override fun observeRecordings(): Flow<List<CallRecord>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun deleteRecording(id: String): AppResult<Unit> = withContext(dispatchers.io) {
        try {
            val entity = dao.getById(id)
                ?: return@withContext AppResult.Error(AppError.NotFound("Recording $id not found"))
            try {
                File(entity.localFilePath).delete()
            } catch (_: Throwable) {
            }
            dao.deleteById(id)
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(AppError.StorageError(t.message ?: "Failed to delete recording"))
        }
    }
}
