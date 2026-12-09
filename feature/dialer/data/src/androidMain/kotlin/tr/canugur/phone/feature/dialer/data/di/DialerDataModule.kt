package tr.canugur.phone.feature.dialer.data.di

import org.koin.dsl.module
import tr.canugur.phone.feature.dialer.data.AndroidCallLogAdapter
import tr.canugur.phone.feature.dialer.data.AndroidContactsAdapter
import tr.canugur.phone.feature.dialer.data.AndroidInlineRecordingPlayerAdapter
import tr.canugur.phone.feature.dialer.data.TelecomDialerAdapter
import tr.canugur.phone.feature.dialer.domain.CallLogPort
import tr.canugur.phone.feature.dialer.domain.ContactsPort
import tr.canugur.phone.feature.dialer.domain.DialerPort
import tr.canugur.phone.feature.dialer.domain.InlineRecordingPlayerPort

val dialerDataModule = module {
    single<DialerPort> { TelecomDialerAdapter(get(), get(), get(), get()) }
    single<CallLogPort> { AndroidCallLogAdapter(get(), get(), get()) }
    single<ContactsPort> { AndroidContactsAdapter(get(), get()) }
    single<InlineRecordingPlayerPort> { AndroidInlineRecordingPlayerAdapter(get()) }
}
