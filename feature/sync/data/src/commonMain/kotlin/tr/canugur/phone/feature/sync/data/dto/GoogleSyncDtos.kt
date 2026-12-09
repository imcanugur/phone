package tr.canugur.phone.feature.sync.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class DriveFileResponseDto(
    val id: String,
    val name: String = "",
    val webViewLink: String = "",
)

@Serializable
internal data class CalendarEventDateTimeDto(
    val dateTime: String,
)

@Serializable
internal data class CalendarAttachmentDto(
    val fileUrl: String,
    val title: String,
    val mimeType: String = "audio/mp4",
)

@Serializable
internal data class CalendarEventRequestDto(
    val summary: String,
    val description: String,
    val start: CalendarEventDateTimeDto,
    val end: CalendarEventDateTimeDto,
    val attachments: List<CalendarAttachmentDto>,
)

@Serializable
internal data class CalendarEventResponseDto(
    val id: String,
)
