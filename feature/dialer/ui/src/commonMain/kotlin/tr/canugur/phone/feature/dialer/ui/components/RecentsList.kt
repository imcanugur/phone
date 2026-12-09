package tr.canugur.phone.feature.dialer.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import tr.canugur.phone.core.designsystem.ContactAvatar
import tr.canugur.phone.core.designsystem.resources.Res
import tr.canugur.phone.core.designsystem.resources.action_add_contact
import tr.canugur.phone.core.designsystem.resources.action_block_or_report
import tr.canugur.phone.core.designsystem.resources.action_history
import tr.canugur.phone.core.designsystem.resources.action_pause
import tr.canugur.phone.core.designsystem.resources.action_play
import tr.canugur.phone.core.designsystem.resources.action_send_message
import tr.canugur.phone.core.designsystem.resources.action_video_call_full
import tr.canugur.phone.core.designsystem.resources.call_direction_incoming
import tr.canugur.phone.core.designsystem.resources.call_direction_missed
import tr.canugur.phone.core.designsystem.resources.call_direction_outgoing
import tr.canugur.phone.core.designsystem.resources.call_type_mobile
import tr.canugur.phone.core.designsystem.resources.cd_call
import tr.canugur.phone.core.designsystem.resources.cd_cloud_sync
import tr.canugur.phone.core.designsystem.resources.cd_recorded
import tr.canugur.phone.core.designsystem.resources.ic_block
import tr.canugur.phone.core.designsystem.resources.ic_call_made
import tr.canugur.phone.core.designsystem.resources.ic_call_missed
import tr.canugur.phone.core.designsystem.resources.ic_call_received
import tr.canugur.phone.core.designsystem.resources.ic_cloud_done
import tr.canugur.phone.core.designsystem.resources.ic_cloud_sync
import tr.canugur.phone.core.designsystem.resources.ic_graphic_eq
import tr.canugur.phone.core.designsystem.resources.ic_history
import tr.canugur.phone.core.designsystem.resources.ic_message
import tr.canugur.phone.core.designsystem.resources.ic_pause
import tr.canugur.phone.core.designsystem.resources.ic_person_add
import tr.canugur.phone.core.designsystem.resources.ic_phone
import tr.canugur.phone.core.designsystem.resources.ic_play_arrow
import tr.canugur.phone.core.designsystem.resources.ic_videocam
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

private val IncomingGreen = Color(0xFF1E8E3E)

@Composable
fun CallLogCard(
    call: RecentCall,
    index: Int,
    totalCount: Int,
    isExpanded: Boolean,
    inlinePlayback: InlinePlaybackState,
    onRowClick: () -> Unit,
    onCall: () -> Unit,
    onToggleInlinePlay: (CallRecord) -> Unit,
    onSeekInline: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = if (isExpanded) {
        RoundedCornerShape(22.dp)
    } else {
        groupedCardShape(index = index, totalCount = totalCount)
    }
    val title = call.contactName ?: call.phoneNumber.ifEmpty { stringResource(Res.string.unknown_caller) }
    val (directionRes, directionLabelRes, accentColor) = when (call.direction) {
        CallDirection.INCOMING -> Triple(
            Res.drawable.ic_call_received,
            Res.string.call_direction_incoming,
            IncomingGreen,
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
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .clip(shape)
            .clickable(onClick = onRowClick),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ContactAvatar(
                    name = call.contactName ?: "",
                    size = 44.dp,
                )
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
                    Spacer(modifier = Modifier.height(2.dp))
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
                            text = "${stringResource(Res.string.call_type_mobile)} • ${call.formattedTime}",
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
                IconButton(onClick = onCall) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_phone),
                        contentDescription = stringResource(Res.string.cd_call),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            // Unknown caller quick pills ("Add contact" + "Block or report") matching reference screen2
            if (call.contactName == null && !isExpanded) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 74.dp, end = 16.dp, bottom = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    UnknownActionChip(
                        iconRes = Res.drawable.ic_person_add,
                        label = stringResource(Res.string.action_add_contact),
                        onClick = onRowClick,
                    )
                    UnknownActionChip(
                        iconRes = Res.drawable.ic_block,
                        label = stringResource(Res.string.action_block_or_report),
                        onClick = onRowClick,
                    )
                }
            }

            // Expanded card content matching reference screen4: Inline Audio Player + 3 stacked tonal action rows
            if (isExpanded) {
                val recording = call.recording
                if (recording != null) {
                    InlineRecordingPlayer(
                        record = recording,
                        playback = inlinePlayback,
                        onTogglePlay = { onToggleInlinePlay(recording) },
                        onSeek = onSeekInline,
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    StackedExpandedActionRow(
                        iconRes = Res.drawable.ic_videocam,
                        label = stringResource(Res.string.action_video_call_full),
                        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 4.dp, bottomEnd = 4.dp),
                        onClick = onCall,
                    )
                    StackedExpandedActionRow(
                        iconRes = Res.drawable.ic_message,
                        label = stringResource(Res.string.action_send_message),
                        shape = RoundedCornerShape(4.dp),
                        onClick = onCall,
                    )
                    StackedExpandedActionRow(
                        iconRes = Res.drawable.ic_history,
                        label = stringResource(Res.string.action_history),
                        shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 18.dp, bottomEnd = 18.dp),
                        onClick = onRowClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun UnknownActionChip(
    iconRes: DrawableResource,
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun StackedExpandedActionRow(
    iconRes: DrawableResource,
    label: String,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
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

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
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
}

internal fun groupedCardShape(index: Int, totalCount: Int): RoundedCornerShape {
    return when {
        totalCount == 1 -> RoundedCornerShape(20.dp)
        index == 0 -> RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
        index == totalCount - 1 -> RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
        else -> RoundedCornerShape(4.dp)
    }
}

private fun formatMs(ms: Long): String {
    val totalSec = (ms / 1_000L).coerceAtLeast(0L)
    val mins = (totalSec / 60).toString().padStart(2, '0')
    val secs = (totalSec % 60).toString().padStart(2, '0')
    return "$mins:$secs"
}
