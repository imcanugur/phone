package tr.canugur.phone.feature.dialer.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CallLog
import android.provider.ContactsContract
import kotlinx.coroutines.withContext
import tr.canugur.phone.core.common.DispatcherProvider
import tr.canugur.phone.core.model.AppError
import tr.canugur.phone.core.model.AppResult
import tr.canugur.phone.core.model.CallDirection
import tr.canugur.phone.feature.dialer.domain.CallLogPort
import tr.canugur.phone.feature.dialer.domain.ContactItem
import tr.canugur.phone.feature.dialer.domain.ContactsPort
import tr.canugur.phone.feature.dialer.domain.RecentCall

class AndroidCallLogAdapter(
    private val context: Context,
    private val dispatchers: DispatcherProvider,
) : CallLogPort {

    override suspend fun loadRecentCalls(limit: Int): AppResult<List<RecentCall>> = withContext(dispatchers.io) {
        if (context.checkSelfPermission(Manifest.permission.READ_CALL_LOG) != PackageManager.PERMISSION_GRANTED) {
            return@withContext AppResult.Error(AppError.PermissionDenied(Manifest.permission.READ_CALL_LOG))
        }
        try {
            val projection = arrayOf(
                CallLog.Calls._ID,
                CallLog.Calls.NUMBER,
                CallLog.Calls.CACHED_NAME,
                CallLog.Calls.TYPE,
                CallLog.Calls.DATE,
                CallLog.Calls.DURATION,
            )
            val results = mutableListOf<RecentCall>()
            context.contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                projection,
                null,
                null,
                "${CallLog.Calls.DATE} DESC",
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(CallLog.Calls._ID)
                val numIdx = cursor.getColumnIndexOrThrow(CallLog.Calls.NUMBER)
                val nameIdx = cursor.getColumnIndexOrThrow(CallLog.Calls.CACHED_NAME)
                val typeIdx = cursor.getColumnIndexOrThrow(CallLog.Calls.TYPE)
                val dateIdx = cursor.getColumnIndexOrThrow(CallLog.Calls.DATE)
                val durIdx = cursor.getColumnIndexOrThrow(CallLog.Calls.DURATION)
                while (cursor.moveToNext() && results.size < limit) {
                    val direction = when (cursor.getInt(typeIdx)) {
                        CallLog.Calls.INCOMING_TYPE -> CallDirection.INCOMING
                        CallLog.Calls.OUTGOING_TYPE -> CallDirection.OUTGOING
                        else -> CallDirection.MISSED
                    }
                    results += RecentCall(
                        id = cursor.getString(idIdx).orEmpty(),
                        phoneNumber = cursor.getString(numIdx).orEmpty(),
                        contactName = cursor.getString(nameIdx)?.takeIf { it.isNotBlank() },
                        direction = direction,
                        timestampEpochMs = cursor.getLong(dateIdx),
                        durationSeconds = cursor.getLong(durIdx),
                    )
                }
            }
            AppResult.Success(results)
        } catch (t: Throwable) {
            AppResult.Error(AppError.Unknown(t.message ?: "Failed to read call log"))
        }
    }
}

class AndroidContactsAdapter(
    private val context: Context,
    private val dispatchers: DispatcherProvider,
) : ContactsPort {

    override suspend fun loadContacts(limit: Int): AppResult<List<ContactItem>> = withContext(dispatchers.io) {
        if (context.checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            return@withContext AppResult.Error(AppError.PermissionDenied(Manifest.permission.READ_CONTACTS))
        }
        try {
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone._ID,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
            )
            val seenNumbers = hashSetOf<String>()
            val results = mutableListOf<ContactItem>()
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY} ASC",
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone._ID)
                val nameIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME_PRIMARY)
                val numIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
                while (cursor.moveToNext() && results.size < limit) {
                    val number = cursor.getString(numIdx)?.trim().orEmpty()
                    val name = cursor.getString(nameIdx)?.trim().orEmpty()
                    val normalized = number.filter { it.isDigit() || it == '+' }
                    if (number.isNotEmpty() && seenNumbers.add("$name:$normalized")) {
                        results += ContactItem(
                            id = cursor.getString(idIdx).orEmpty(),
                            displayName = name.ifEmpty { number },
                            phoneNumber = number,
                        )
                    }
                }
            }
            AppResult.Success(results)
        } catch (t: Throwable) {
            AppResult.Error(AppError.Unknown(t.message ?: "Failed to read contacts"))
        }
    }
}
