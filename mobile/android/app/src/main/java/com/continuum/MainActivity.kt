package com.continuum

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.continuum.ui.AppNavHost
import com.continuum.ui.ContinuumTheme

object PairingDeepLink {
    @Volatile var pending: String? = null
    @Synchronized fun consume(): String? = pending.also { pending = null }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { ContinuumTheme { AppNavHost() } }
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.data?.let { uri ->
            if (uri.scheme == "continuum" && uri.host == "pair") {
                uri.getQueryParameter("code")?.let { PairingDeepLink.pending = it }
            }
        }
    }
}
