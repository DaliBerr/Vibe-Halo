package com.vibe.halo.mobile

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val repository get() = (application as VibeHaloApplication).repository
    private val target = mutableStateOf<Triple<String, String, String>?>(null)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState); enableEdgeToEdge(); route(intent)
        lifecycleScope.launch {
            repository.load()
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                repository.resume()
                launch { repository.updates.collect { repository.refresh(); repository.checkReceipts() } }
                while (true) { repository.refresh(); repository.checkReceipts(); delay(30000) }
            }
        }
        if (FirebaseApp.getApps(this).isNotEmpty()) FirebaseMessaging.getInstance().token.addOnSuccessListener { token -> lifecycleScope.launch { repository.registerPushToken(token) } }
        setContent { HaloTheme { CompanionApp(repository, target.value) { target.value = null } } }
    }
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); route(intent); lifecycleScope.launch { repository.refresh() } }
    private fun route(intent: Intent?) {
        val pcId = intent?.getStringExtra("pcId"); val eventId = intent?.getStringExtra("eventId")
        val epoch = intent?.getStringExtra("pcSessionEpoch")
        if (pcId != null && eventId != null && epoch != null && pcId.length <= 100 && eventId.length <= 240 && epoch.length <= 100) {
            target.value = Triple(pcId, eventId, epoch)
            com.vibe.halo.mobile.notifications.CompanionNotifications.dismissEvent(this, pcId, eventId)
        }
    }
    override fun onStop() { super.onStop(); repository.close() }
}

@Composable fun HaloTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) darkColorScheme(
        primary = Color(0xff84e0c3), onPrimary = Color(0xff00382c),
        primaryContainer = Color(0xff164638), onPrimaryContainer = Color(0xffa4f5d9),
        background = Color(0xff101615), surface = Color(0xff1a2321), surfaceVariant = Color(0xff283431),
        onSurface = Color(0xffeef6f3), onBackground = Color(0xffeef6f3),
        onSurfaceVariant = Color(0xffb0c2bc), outlineVariant = Color(0xff34453f),
        secondaryContainer = Color(0xff304740), onSecondaryContainer = Color(0xffcee9df),
        surfaceContainerHighest = Color(0xff32403c), surfaceContainer = Color(0xff1e2b27), outline = Color(0xff90a59e)
    ) else lightColorScheme(
        primary = Color(0xff00684f), onPrimary = Color.White,
        primaryContainer = Color(0xffcef4e6), onPrimaryContainer = Color(0xff005740),
        background = Color(0xfff3f6f5), surface = Color.White, surfaceVariant = Color(0xffe6eeeb),
        onSurface = Color(0xff14231f), onBackground = Color(0xff14231f),
        onSurfaceVariant = Color(0xff536660), outlineVariant = Color(0xffdce6e2),
        secondaryContainer = Color(0xffdbeae5), onSecondaryContainer = Color(0xff1c3b32),
        surfaceContainerHighest = Color(0xffe6eeeb), surfaceContainer = Color(0xfff0f6f4), outline = Color(0xff70847e)
    )
    MaterialTheme(colorScheme = colors, content = content)
}
