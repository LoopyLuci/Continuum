package com.continuum.domain

import kotlinx.serialization.Serializable
import kotlinx.coroutines.flow.StateFlow

@Serializable enum class ConnectionStatus { ONLINE, OFFLINE, AWAY, BUSY }
@Serializable enum class ConnectionDirection { INBOUND, OUTBOUND }
@Serializable enum class ConnectionState { DISCONNECTED, CONNECTING, CONNECTED, RECONNECTING, FAILED }

@Serializable
data class AddressBookEntry(
    val machineId: String,
    val displayName: String,
    val lastAddress: String,
    val status: ConnectionStatus = ConnectionStatus.OFFLINE,
    val notes: String = "",
    val lastConnected: Long? = null,
)

@Serializable
data class HistoryEntry(
    val timestamp: Long,
    val peerName: String,
    val peerId: String,
    val durationSec: Long,
    val bytesTransferred: Long,
    val direction: ConnectionDirection,
)

@Serializable
data class GeneralSettings(
    val autoStart: Boolean = false,
    val minimizeToTray: Boolean = true,
    val showNotifications: Boolean = true,
    val language: String = "en",
)

@Serializable
data class NetworkSettings(
    val listenAddress: String = "0.0.0.0",
    val port: Int = 4433,
    val enableUpnp: Boolean = true,
    val stunServers: List<String> = listOf("stun:stun1.l.google.com:19302"),
    val turnServers: List<String> = emptyList(),
)

@Serializable
data class VideoSettings(
    val codec: String = "jpeg",
    val quality: Int = 80,
    val fps: Int = 30,
    val hardwareAcceleration: Boolean = true,
    val maxBitrateKbps: Int = 0,
)

@Serializable
data class SecuritySettings(
    val requirePairing: Boolean = true,
    val autoAccept: Boolean = false,
    val sessionTimeoutSec: Long = 3600,
    val enableAuditLog: Boolean = true,
)

@Serializable
data class SettingsPanel(
    val general: GeneralSettings = GeneralSettings(),
    val network: NetworkSettings = NetworkSettings(),
    val video: VideoSettings = VideoSettings(),
    val security: SecuritySettings = SecuritySettings(),
)

@Serializable
data class InputEvent(
    val type: String,           // "touch_move" | "click" | "key" | "scroll"
    val x: Float? = null,
    val y: Float? = null,
    val key: String? = null,
    val button: Int = 0,
)

/** Transport abstraction: the real QUIC/ APQ transport is the follow-on; SimulatedTransport runs Milestone 1. */
interface Transport {
    val state: StateFlow<ConnectionState>
    suspend fun connect(address: String, pairingCode: String): Boolean
    suspend fun disconnect()
    suspend fun sendInput(event: InputEvent): Boolean
}

sealed class UiState<out T> {
    object Idle : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}
