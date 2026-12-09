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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import tr.canugur.phone.core.designsystem.GooglePhoneAvatar
import tr.canugur.phone.core.designsystem.resources.Res
import tr.canugur.phone.core.designsystem.resources.action_block
import tr.canugur.phone.core.designsystem.resources.action_history
import tr.canugur.phone.core.designsystem.resources.action_message
import tr.canugur.phone.core.designsystem.resources.action_pause
import tr.canugur.phone.core.designsystem.resources.action_play
import tr.canugur.phone.core.designsystem.resources.action_video_call
import tr.canugur.phone.core.designsystem.resources.call_direction_incoming
import tr.canugur.phone.core.designsystem.resources.call_direction_missed
import tr.canugur.phone.core.designsystem.resources.call_direction_outgoing
import tr.canugur.phone.core.designsystem.resources.call_type_mobile
import tr.canugur.phone.core.designsystem.resources.cd_call
import tr.canugur.phone.core.designsystem.resources.cd_cloud_sync
import tr.canugur.phone.core.designsystem.resources.cd_recorded
import tr.canugur.phone.core.designsystem.resources.empty_recent_calls
import tr.canugur.phone.core.designsystem.resources.group_older
import tr.canugur.phone.core.designsystem.resources.group_today
import tr.canugur.phone.core.designsystem.resources.group_yesterday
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
import tr.canugur.phone.feature.dialer.domain.CallDayBucket
import tr.canugur.phone.feature.dialer.domain.InlinePlaybackState
import tr.canugur.phone.feature.dialer.domain.RecentCall

private val IncomingGreen = Color(0xFF1EA446)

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

    val grouped = remember(recents) {
        listOf(CallDayBucket.TODAY, CallDayBucket.YESTERDAY, CallDayBucket.OLDER)
            .mapNotNull { bucket ->
                val items = recents.filter { it.dayBucket == bucket }
                if (items.isEmpty()) null else bucket to items
            }
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        grouped.forEach { (bucket, calls) ->
            item(key = "header_${bucket.name}") {
                Text(
                    text = stringResource(
                        when (bucket) {
                            CallDayBucket.TODAY -> Res.string.group_today
                            CallDayBucket.YESTERDAY -> Res.string.group_yesterday
                            CallDayBucket.OLDER -> Res.string.group_older
                        },
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 6.dp),
                )
            }

            itemsIndexed(calls, key = { _, call -> call.id }) { index, call ->
                val isExpanded = expandedCallId == call.id
                val shape = if (isExpanded) {
                    RoundedCornerShape(24.dp)
                } else {
                    groupedCardShape(index = index, totalCount = calls.size)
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
                        MaterialTheme.colorScheme.primary,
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
                            GooglePhoneAvatar(name = title, size = 40.dp)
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
                            }
                            // Google Phone expanded quick action bar: Video, Message, History, Block
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                ExpandedQuickAction(
                                    iconRes = Res.drawable.ic_videocam,
                                    label = stringResource(Res.string.action_video_call),
                                    onClick = { onCall(call.phoneNumber) },
                                )
                                ExpandedQuickAction(
                                    iconRes = Res.drawable.ic_message,
                                    label = stringResource(Res.string.action_message),
                                    onClick = { onCall(call.phoneNumber) },
                                )
                                ExpandedQuickAction(
                                    iconRes = Res.drawable.ic_history,
                                    label = stringResource(Res.string.action_history),
                                    onClick = { onRowClick(call.id) },
                                )
                                ExpandedQuickAction(
                                    iconRes = Res.drawable.ic_block,
                                    label = stringResource(Res.string.action_block),
                                    onClick = { onRowClick(call.id) },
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
private fun ExpandedQuickAction(
    iconRes: DrawableResource,
    label: String,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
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
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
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

private fun formatMs(ms: Long): String {
    val totalSec = (ms / 1_000L).coerceAtLeast(0L)
    val mins = (totalSec / 60).toString().padStart(2, '0')
    val secs = (totalSec % 60).toString().padStart(2, '0')
    return "$mins:$secs"
}
