package com.continuum.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.continuum.domain.*
import org.koin.androidx.compose.koinViewModel

@Composable
fun RemoteScreen(vm: RemoteViewModel = koinViewModel()) {
    val state by vm.state.collectAsState()
    var address by remember { mutableStateOf("192.168.1.10:4433") }
    var code by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Remote Desktop", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        StatusChip(if (state.connected) "Connected" else "Disconnected", if (state.connected) Color.Green else Color.Gray)
        Spacer(Modifier.height(12.dp))
        Text("Pair & connect", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Host:port") }, singleLine = true)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Pairing code") }, singleLine = true)
        Spacer(Modifier.height(8.dp))
        Row {
            Button(onClick = { vm.connect(address, code) }) { Text("Connect") }
            Spacer(Modifier.width(8.dp))
            Button(onClick = { vm.disconnect() }) { Text("Disconnect") }
        }
        Spacer(Modifier.height(12.dp))
        Text("Simulated remote view (Milestone 1). Real QUIC streaming is the follow-on transport.",
            style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(12.dp))
        Text("Input (sent to remote):", style = MaterialTheme.typography.labelLarge)
        var key by remember { mutableStateOf("") }
        Row {
            OutlinedTextField(value = key, onValueChange = { key = it }, modifier = Modifier.weight(1f), label = { Text("Key") })
            Button(onClick = { vm.input(InputEvent("key", key = key)); key = "" }) { Text("Send") }
        }
        Spacer(Modifier.height(8.dp))
        Row {
            Button(onClick = { vm.input(InputEvent("click", x = 0.5f, y = 0.5f, button = 1)) }) { Text("Left click") }
            Spacer(Modifier.width(8.dp))
            Button(onClick = { vm.input(InputEvent("click", x = 0.5f, y = 0.5f, button = 3)) }) { Text("Right click") }
        }
    }
}

@Composable
fun AddressBookScreen(vm: AddressBookViewModel = koinViewModel()) {
    val entries by vm.entries.collectAsState()
    var name by remember { mutableStateOf("") }
    var addr by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Address Book", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Row {
            OutlinedTextField(value = name, onValueChange = { name = it }, modifier = Modifier.weight(1f), label = { Text("Name") })
            Spacer(Modifier.width(8.dp))
            OutlinedTextField(value = addr, onValueChange = { addr = it }, modifier = Modifier.weight(1f), label = { Text("Address") })
        }
        Spacer(Modifier.height(8.dp))
        Button(onClick = { if (name.isNotBlank() && addr.isNotBlank()) { vm.add(name, addr); name = ""; addr = "" } }) { Text("Add") }
        Spacer(Modifier.height(8.dp))
        LazyColumn {
            items(entries) { e ->
                Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(e.displayName, style = MaterialTheme.typography.bodyLarge)
                        Text(e.lastAddress, style = MaterialTheme.typography.bodySmall)
                    }
                    StatusChip(e.status.name, if (e.status == ConnectionStatus.ONLINE) Color.Green else Color.Gray)
                    IconButton(onClick = { vm.remove(e.machineId) }) { Icon(Icons.Filled.Delete, contentDescription = "Remove") }
                }
            }
        }
    }
}

@Composable
fun HistoryScreen(vm: HistoryViewModel = koinViewModel()) {
    val entries by vm.entries.collectAsState()
    val bytes by vm.totalBytes.collectAsState()
    val dur by vm.totalDuration.collectAsState()
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Connection History", style = MaterialTheme.typography.headlineSmall)
        Text("Total bytes: $bytes  |  Total time: ${dur}s", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(8.dp))
        LazyColumn {
            items(entries) { e ->
                Column(Modifier.fillMaxWidth().padding(8.dp)) {
                    Text("${e.peerName} (${e.direction.name})", style = MaterialTheme.typography.bodyLarge)
                    Text("dur ${e.durationSec}s  bytes ${e.bytesTransferred}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(vm: SettingsViewModel = koinViewModel()) {
    val settings by vm.settings.collectAsState()
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text("General", style = MaterialTheme.typography.titleMedium)
        Row(verticalAlignment = Alignment.CenterVertically) { Text("Auto start"); Spacer(Modifier.weight(1f)); Switch(checked = settings.general.autoStart, onCheckedChange = { v -> vm.update { s -> s.copy(general = s.general.copy(autoStart = v)) } }) }
        Row(verticalAlignment = Alignment.CenterVertically) { Text("Notifications"); Spacer(Modifier.weight(1f)); Switch(checked = settings.general.showNotifications, onCheckedChange = { v -> vm.update { s -> s.copy(general = s.general.copy(showNotifications = v)) } }) }
        Spacer(Modifier.height(12.dp))
        Text("Video", style = MaterialTheme.typography.titleMedium)
        Row(verticalAlignment = Alignment.CenterVertically) { Text("Hardware acceleration"); Spacer(Modifier.weight(1f)); Switch(checked = settings.video.hardwareAcceleration, onCheckedChange = { v -> vm.update { s -> s.copy(video = s.video.copy(hardwareAcceleration = v)) } }) }
        Spacer(Modifier.height(12.dp))
        Text("Security", style = MaterialTheme.typography.titleMedium)
        Row(verticalAlignment = Alignment.CenterVertically) { Text("Require pairing"); Spacer(Modifier.weight(1f)); Switch(checked = settings.security.requirePairing, onCheckedChange = { v -> vm.update { s -> s.copy(security = s.security.copy(requirePairing = v)) } }) }
        Spacer(Modifier.height(12.dp))
        Text("Network: port ${settings.network.port}, STUN ${settings.network.stunServers.size}", style = MaterialTheme.typography.bodySmall)
    }
}
