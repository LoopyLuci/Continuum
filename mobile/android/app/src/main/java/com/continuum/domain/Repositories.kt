package com.continuum.domain

interface AddressBookRepository {
    fun entries(): List<AddressBookEntry>
    fun add(entry: AddressBookEntry)
    fun remove(machineId: String)
}

interface HistoryRepository {
    fun entries(): List<HistoryEntry>
    fun add(entry: HistoryEntry)
    fun totalBytes(): Long
    fun totalDurationSec(): Long
}

interface SettingsRepository {
    fun get(): SettingsPanel
    suspend fun update(block: (SettingsPanel) -> SettingsPanel)
}
