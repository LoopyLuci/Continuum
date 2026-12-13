package com.continuum.di

import com.continuum.data.*
import com.continuum.domain.*
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import com.continuum.ui.*

val appModule = module {
    single<Transport> { SimulatedTransport() }
    single { PairingStore(androidContext()) }
    single<AddressBookRepository> { InMemoryAddressBookRepository() }
    single<HistoryRepository> { InMemoryHistoryRepository() }
    single<SettingsRepository> { InMemorySettingsRepository() }
    viewModel { RemoteViewModel(get()) }
    viewModel { AddressBookViewModel(get()) }
    viewModel { HistoryViewModel(get()) }
    viewModel { SettingsViewModel(get()) }
}
