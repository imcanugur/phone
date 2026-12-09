package tr.canugur.phone.feature.sync.ui

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import tr.canugur.phone.core.model.CallRecord

@Immutable
data class SyncUiState(
    val pendingRecords: ImmutableList<CallRecord> = persistentListOf(),
    val accessToken: String = "",
    val calendarId: String = "primary",
    val isSyncing: Boolean = false,
    val lastSyncedCount: Int = 0,
)

sealed interface SyncIntent {
    data class AccessTokenChanged(val value: String) : SyncIntent
    data class CalendarIdChanged(val value: String) : SyncIntent
    data class SyncSingle(val recordId: String) : SyncIntent
    data object SyncAllPending : SyncIntent
}

sealed interface SyncEffect {
    data class ShowMessage(val message: String) : SyncEffect
}
