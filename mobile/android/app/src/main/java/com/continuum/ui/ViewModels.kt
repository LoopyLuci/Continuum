package com.continuum.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.continuum.domain.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RemoteViewModel(private val transport: Transport) : ViewModel() {
    private val _state = MutableStateFlow(RemoteUi())
    val state: StateFlow<RemoteUi> = _state.asStateFlow()
    init { viewModelScope.launch { transport.state.collect { _state.value = _state.value.copy(connected = it == ConnectionState.CONNECTED) } } }
    fun connect(address: String, code: String) = viewModelScope.launch { transport.connect(address, code) }
    fun disconnect() = viewModelScope.launch { transport.disconnect() }
    fun input(event: InputEvent) = viewModelScope.launch { transport.sendInput(event) }
}
data class RemoteUi(val connected: Boolean = false, val address: String = "")

class AddressBookViewModel(private val repo: AddressBookRepository) : ViewModel() {
    private val _entries = MutableStateFlow(repo.entries())
    val entries = _entries.asStateFlow()
    fun add(displayName: String, address: String) {
        val e = AddressBookEntry("m-${System.currentTimeMillis()}", displayName, address)
        repo.add(e); _entries.value = repo.entries()
    }
    fun remove(id: String) { repo.remove(id); _entries.value = repo.entries() }
}
data class AddressBookUi(val entries: List<AddressBookEntry> = emptyList())

class HistoryViewModel(private val repo: HistoryRepository) : ViewModel() {
    private val _entries = MutableStateFlow(repo.entries())
    val entries = _entries.asStateFlow()
    val totalBytes = MutableStateFlow(repo.totalBytes())
    val totalDuration = MutableStateFlow(repo.totalDurationSec())
    fun add(entry: HistoryEntry) { repo.add(entry); _entries.value = repo.entries(); totalBytes.value = repo.totalBytes(); totalDuration.value = repo.totalDurationSec() }
}

class SettingsViewModel(private val repo: SettingsRepository) : ViewModel() {
    private val _settings = MutableStateFlow(repo.get())
    val settings = _settings.asStateFlow()
    fun update(block: (SettingsPanel) -> SettingsPanel) {
        viewModelScope.launch { repo.update(block); _settings.value = repo.get() }
    }
}
