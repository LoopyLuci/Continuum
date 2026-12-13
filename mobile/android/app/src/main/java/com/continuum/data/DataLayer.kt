package com.continuum.data

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.continuum.domain.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec

class SimulatedTransport : Transport {
    private val _state = MutableStateFlow(ConnectionState.DISCONNECTED)
    override val state: StateFlow<ConnectionState> = _state
    override suspend fun connect(address: String, pairingCode: String): Boolean {
        _state.value = ConnectionState.CONNECTING
        delay(700)
        _state.value = ConnectionState.CONNECTED
        return true
    }
    override suspend fun disconnect() { _state.value = ConnectionState.DISCONNECTED }
    override suspend fun sendInput(event: InputEvent): Boolean = true
}

class InMemoryAddressBookRepository : AddressBookRepository {
    private val entries = mutableListOf(
        AddressBookEntry("machine-1", "Desktop", "192.168.1.10:4433", ConnectionStatus.ONLINE, "work", System.currentTimeMillis() - 3_600_000),
        AddressBookEntry("machine-2", "Laptop", "192.168.1.11:4433", ConnectionStatus.OFFLINE, "", null),
    )
    override fun entries() = entries.toList()
    override fun add(entry: AddressBookEntry) { entries.removeIf { it.machineId == entry.machineId }; entries.add(0, entry) }
    override fun remove(machineId: String) { entries.removeIf { it.machineId == machineId } }
}

class InMemoryHistoryRepository : HistoryRepository {
    private val entries = mutableListOf(
        HistoryEntry(System.currentTimeMillis() - 7_200_000, "Desktop", "machine-1", 612, 48_200_000, ConnectionDirection.INBOUND),
        HistoryEntry(System.currentTimeMillis() - 3_600_000, "Laptop", "machine-2", 120, 900_000, ConnectionDirection.OUTBOUND),
    )
    override fun entries() = entries.toList()
    override fun add(entry: HistoryEntry) { entries.add(0, entry) }
    override fun totalBytes() = entries.sumOf { it.bytesTransferred }
    override fun totalDurationSec() = entries.sumOf { it.durationSec }
}

class InMemorySettingsRepository : SettingsRepository {
    private var state = SettingsPanel()
    override fun get() = state
    override suspend fun update(block: (SettingsPanel) -> SettingsPanel) { state = block(state) }
}

class PairingStore(private val context: Context) {
    private val prefs by lazy {
        EncryptedSharedPreferences.create(
            context, "continuum_prefs",
            MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }
    var pairedHost: String?
        get() = prefs.getString("host", null); set(v) { prefs.edit().putString("host", v).apply() }
    var pairedCode: String?
        get() = prefs.getString("code", null); set(v) { prefs.edit().putString("code", v).apply() }
    fun isPaired(): Boolean = pairedHost != null
    fun clear() { prefs.edit().clear().apply() }
}

object PairingCrypto {
    fun generateKeyPair(): Pair<ByteArray, ByteArray> {
        val kp = KeyPairGenerator.getInstance("Ed25519").generateKeyPair()
        return kp.private.encoded to kp.public.encoded
    }
    fun sign(privateEncoded: ByteArray, payload: ByteArray): ByteArray {
        val kf = KeyFactory.getInstance("Ed25519")
        val priv = kf.generatePrivate(PKCS8EncodedKeySpec(privateEncoded))
        val sig = Signature.getInstance("Ed25519"); sig.initSign(priv); sig.update(payload); return sig.sign()
    }
    fun verify(publicEncoded: ByteArray, payload: ByteArray, sigBytes: ByteArray): Boolean {
        val kf = KeyFactory.getInstance("Ed25519")
        val pub = kf.generatePublic(X509EncodedKeySpec(publicEncoded))
        val sig = Signature.getInstance("Ed25519"); sig.initVerify(pub); sig.update(payload); return sig.verify(sigBytes)
    }
}
