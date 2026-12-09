package tr.canugur.phone.feature.dialer.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract
import kotlinx.coroutines.withContext
import tr.canugur.phone.core.common.DispatcherProvider
import tr.canugur.phone.core.model.AppError
import tr.canugur.phone.core.model.AppResult
import tr.canugur.phone.feature.dialer.domain.ContactItem
import tr.canugur.phone.feature.dialer.domain.ContactsPort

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
                ContactsContract.CommonDataKinds.Phone.STARRED,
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
                val starIdx = cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.STARRED)
                while (cursor.moveToNext() && results.size < limit) {
                    val number = cursor.getString(numIdx)?.trim().orEmpty()
                    val name = cursor.getString(nameIdx)?.trim().orEmpty()
                    val normalized = number.filter { it.isDigit() || it == '+' }
                    if (number.isNotEmpty() && seenNumbers.add("$name:$normalized")) {
                        results += ContactItem(
                            id = cursor.getString(idIdx).orEmpty(),
                            displayName = name.ifEmpty { number },
                            phoneNumber = number,
                            isStarred = cursor.getInt(starIdx) == 1,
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
