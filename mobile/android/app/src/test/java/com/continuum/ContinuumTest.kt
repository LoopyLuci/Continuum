package com.continuum

import com.continuum.data.InMemoryAddressBookRepository
import com.continuum.data.InMemoryHistoryRepository
import com.continuum.data.PairingCrypto
import com.continuum.data.SimulatedTransport
import com.continuum.domain.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ContinuumTest {
    @Test fun addressBookAddRemoveRecent() {
        val repo = InMemoryAddressBookRepository()
        val n = repo.entries().size
        repo.add(AddressBookEntry("new", "New", "1.2.3.4:4433", ConnectionStatus.ONLINE))
        assertEquals(n + 1, repo.entries().size)
        assertEquals("New", repo.entries().first().displayName)
        repo.remove("new")
        assertFalse(repo.entries().any { it.machineId == "new" })
    }

    @Test fun historyTotals() {
        val repo = InMemoryHistoryRepository()
        val beforeBytes = repo.totalBytes()
        val beforeDur = repo.totalDurationSec()
        repo.add(HistoryEntry(System.currentTimeMillis(), "X", "p", 100, 1000, ConnectionDirection.OUTBOUND))
        assertEquals(beforeBytes + 1000, repo.totalBytes())
        assertEquals(beforeDur + 100, repo.totalDurationSec())
    }

    @Test fun settingsDefaultsMatchDesktop() {
        val s = SettingsPanel()
        assertEquals("jpeg", s.video.codec)
        assertEquals(4433, s.network.port)
        assertTrue(s.security.requirePairing)
        assertEquals("en", s.general.language)
    }

    @Test fun simulatedTransportConnects() = runBlocking {
        val t = SimulatedTransport()
        assertFalse(t.state.value == ConnectionState.CONNECTED)
        assertTrue(t.connect("addr", "code"))
        assertEquals(ConnectionState.CONNECTED, t.state.value)
        assertTrue(t.sendInput(InputEvent("key", key = "a")))
        t.disconnect()
        assertEquals(ConnectionState.DISCONNECTED, t.state.value)
    }

    @Test fun ed25519SignVerifyRoundtrip() {
        val (priv, pub) = PairingCrypto.generateKeyPair()
        val payload = "pair-payload".toByteArray()
        val sig = PairingCrypto.sign(priv, payload)
        assertTrue(PairingCrypto.verify(pub, payload, sig))
        assertFalse(PairingCrypto.verify(pub, "tampered".toByteArray(), sig))
    }
}
