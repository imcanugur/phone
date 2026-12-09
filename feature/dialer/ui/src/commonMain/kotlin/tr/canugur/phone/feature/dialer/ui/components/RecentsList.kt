package tr.canugur.phone.feature.dialer.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import tr.canugur.phone.core.designsystem.resources.Res
import tr.canugur.phone.core.designsystem.resources.action_pause
import tr.canugur.phone.core.designsystem.resources.action_play
import tr.canugur.phone.core.designsystem.resources.call_direction_incoming
import tr.canugur.phone.core.designsystem.resources.call_direction_missed
import tr.canugur.phone.core.designsystem.resources.call_direction_outgoing
import tr.canugur.phone.core.designsystem.resources.cd_call
import tr.canugur.phone.core.designsystem.resources.cd_cloud_sync
import tr.canugur.phone.core.designsystem.resources.cd_recorded
import tr.canugur.phone.core.designsystem.resources.empty_recent_calls
import tr.canugur.phone.core.designsystem.resources.ic_call_made
import tr.canugur.phone.core.designsystem.resources.ic_call_missed
import tr.canugur.phone.core.designsystem.resources.ic_call_received
import tr.canugur.phone.core.designsystem.resources.ic_cloud_done
import tr.canugur.phone.core.designsystem.resources.ic_cloud_sync
import tr.canugur.phone.core.designsystem.resources.ic_graphic_eq
import tr.canugur.phone.core.designsystem.resources.ic_pause
import tr.canugur.phone.core.designsystem.resources.ic_phone
import tr.canugur.phone.core.designsystem.resources.ic_play_arrow
import tr.canugur.phone.core.designsystem.resources.no_call_recording
import tr.canugur.phone.core.designsystem.resources.sync_status_failed
import tr.canugur.phone.core.designsystem.resources.sync_status_pending
import tr.canugur.phone.core.designsystem.resources.sync_status_synced
import tr.canugur.phone.core.designsystem.resources.sync_status_syncing
import tr.canugur.phone.core.designsystem.resources.unknown_caller
import tr.canugur.phone.core.model.CallDirection
import tr.canugur.phone.core.model.CallRecord
import tr.canugur.phone.core.model.SyncState
import tr.canugur.phone.feature.dialer.domain.InlinePlaybackState
import tr.canugur.phone.feature.dialer.domain.RecentCall

@Composable
fun RecentsList(
    recents: List<RecentCall>,
    expandedCallId: String?,
    inlinePlayback: InlinePlaybackState,
    onRowClick: (String) -> Unit,
    onCall: (String) -> Unit,
    onToggleInlinePlay: (CallRecord) -> Unit,
    onSeekInline: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (recents.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(Res.string.empty_recent_calls),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        itemsIndexed(recents, key = { _, call -> call.id }) { index, call ->
            val isExpanded = expandedCallId == call.id
            val shape = if (isExpanded) {
                RoundedCornerShape(24.dp)
            } else {
                groupedCardShape(index = index, totalCount = recents.size)
            }
            val title = call.contactName ?: call.phoneNumber.ifEmpty { stringResource(Res.string.unknown_caller) }
            val (directionRes, directionLabelRes, accentColor) = when (call.direction) {
                CallDirection.INCOMING -> Triple(
                    Res.drawable.ic_call_received,
                    Res.string.call_direction_incoming,
                    MaterialTheme.colorScheme.primary,
                )
                CallDirection.OUTGOING -> Triple(
                    Res.drawable.ic_call_made,
                    Res.string.call_direction_outgoing,
                    MaterialTheme.colorScheme.onSurfaceVariant,
                )
                CallDirection.MISSED -> Triple(
                    Res.drawable.ic_call_missed,
                    Res.string.call_direction_missed,
                    MaterialTheme.colorScheme.error,
                )
            }

            Surface(
                shape = shape,
                color = if (isExpanded) {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
                    .clip(shape)
                    .clickable { onRowClick(call.id) },
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ContactAvatar(name = title, sizeDp = 40)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (call.direction == CallDirection.MISSED) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    painter = painterResource(directionRes),
                                    contentDescription = stringResource(directionLabelRes),
                                    tint = accentColor,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "${call.formattedTime} • ${formatDurationShort(call.durationSeconds)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (call.recording != null) {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_graphic_eq),
                                        contentDescription = stringResource(Res.string.cd_recorded),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { onCall(call.phoneNumber) }) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_phone),
                                contentDescription = stringResource(Res.string.cd_call),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }

                    if (isExpanded) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                        val recording = call.recording
                        if (recording != null) {
                            InlineRecordingPlayer(
                                record = recording,
                                playback = inlinePlayback,
                                onTogglePlay = { onToggleInlinePlay(recording) },
                                onSeek = onSeekInline,
                            )
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = call.phoneNumber,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = stringResource(Res.string.no_call_recording),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineRecordingPlayer(
    record: CallRecord,
    playback: InlinePlaybackState,
    onTogglePlay: () -> Unit,
    onSeek: (Float) -> Unit,
) {
    val isThisRecord = playback.playingRecordId == record.id
    val isPlaying = isThisRecord && playback.isPlaying
    val totalMs = if (isThisRecord && playback.durationMs > 0L) {
        playback.durationMs
    } else {
        (record.durationSeconds * 1_000L).coerceAtLeast(1_000L)
    }
    val currentMs = if (isThisRecord) playback.positionMs else 0L
    val sliderFraction = (currentMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FilledTonalIconButton(
                onClick = onTogglePlay,
                modifier = Modifier.size(40.dp),
            ) {
                Icon(
                    painter = painterResource(
                        if (isPlaying) Res.drawable.ic_pause else Res.drawable.ic_play_arrow,
                    ),
                    contentDescription = stringResource(
                        if (isPlaying) Res.string.action_pause else Res.string.action_play,
                    ),
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Slider(
                    value = sliderFraction,
                    onValueChange = onSeek,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = formatMs(currentMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = formatMs(totalMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Icon(
                        painter = painterResource(
                            if (record.syncState == SyncState.SYNCED) {
                                Res.drawable.ic_cloud_done
                            } else {
                                Res.drawable.ic_cloud_sync
                            },
                        ),
                        contentDescription = stringResource(Res.string.cd_cloud_sync),
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = stringResource(
                            when (record.syncState) {
                                SyncState.SYNCED -> Res.string.sync_status_synced
                                SyncState.SYNCING -> Res.string.sync_status_syncing
                                SyncState.FAILED -> Res.string.sync_status_failed
                                SyncState.PENDING -> Res.string.sync_status_pending
                            },
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
            Text(
                text = "${record.fileSizeBytes / 1024} KB",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

internal fun groupedCardShape(index: Int, totalCount: Int): RoundedCornerShape {
    return when {
        totalCount == 1 -> RoundedCornerShape(24.dp)
        index == 0 -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
        index == totalCount - 1 -> RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
        else -> RoundedCornerShape(6.dp)
    }
}

private fun formatDurationShort(seconds: Long): String {
    if (seconds <= 0L) return "0s"
    val mins = seconds / 60
    val secs = seconds % 60
    return if (mins > 0) "${mins}m ${secs}s" else "${secs}s"
}

private fun formatMs(ms: Long): String {
    val totalSec = (ms / 1_000L).coerceAtLeast(0L)
    val mins = (totalSec / 60).toString().padStart(2, '0')
    val secs = (totalSec % 60).toString().padStart(2, '0')
    return "$mins:$secs"
}
