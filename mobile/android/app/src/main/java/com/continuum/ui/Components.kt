package com.continuum.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.continuum.domain.UiState

@Composable
fun StatusChip(text: String, color: Color) {
    Surface(color = color.copy(alpha = 0.2f), shape = MaterialTheme.shapes.small) {
        Text(text = text, color = color, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(6.dp))
    }
}

@Composable
fun <T> UiStateSurface(state: UiState<T>, content: @Composable (T) -> Unit) {
    when (state) {
        is UiState.Loading -> LoadingScreen("Loading...")
        is UiState.Error -> ErrorScreen(state.message) { }
        is UiState.Success -> content(state.data)
        UiState.Idle -> LoadingScreen()
    }
}

@Composable
fun LoadingScreen(message: String = "") {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            if (message.isNotEmpty()) { Spacer(Modifier.height(8.dp)); Text(message, style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

@Composable
fun ErrorScreen(message: String, onRetry: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Error", style = MaterialTheme.typography.titleMedium)
            Text(message, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(8.dp))
            Button(onClick = onRetry) { Text("Retry") }
        }
    }
}
