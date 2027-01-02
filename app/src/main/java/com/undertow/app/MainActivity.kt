package com.undertow.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.UUID

enum class Screen { Home, Detail, Surf, Outcome, Patterns, History }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme { UndertowApp() }
        }
    }
}

@Composable
fun UndertowApp() {
    val ctx = LocalContext.current
    val store = remember { Store(ctx.applicationContext) }
    val events = remember { mutableStateListOf<Event>().also { it.addAll(store.load()) } }

    var screen by remember { mutableStateOf(Screen.Home) }
    var intensity by remember { mutableStateOf(0) }
    val tags = remember { mutableStateListOf<String>() }
    var surfAcc by remember { mutableStateOf(0) }
    var surfStart by remember { mutableStateOf(0L) }
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    var flash by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(screen) {
        now = System.currentTimeMillis()
        if (screen == Screen.Surf) {
            while (true) {
                now = System.currentTimeMillis()
                delay(250)
            }
        }
    }

    LaunchedEffect(flash) {
        if (flash != null) {
            delay(1800)
            flash = null
        }
    }

    fun blockElapsed(): Int =
        ((System.currentTimeMillis() - surfStart) / 1000).toInt().coerceIn(0, SURF_SECONDS)

    fun resetDraft() {
        intensity = 0
        tags.clear()
        surfAcc = 0
        surfStart = 0L
    }

    fun commit(surf: Int, outcome: String?) {
        events.add(
            0,
            Event(
                id = UUID.randomUUID().toString(),
                t = System.currentTimeMillis(),
                intensity = intensity.coerceAtLeast(1),
                tags = tags.toList(),
                surf = surf,
                outcome = outcome
            )
        )
        store.save(events)
        resetDraft()
    }

    val elapsedSec = if (screen == Screen.Surf) {
        ((now - surfStart) / 1000).toInt().coerceIn(0, SURF_SECONDS)
    } else 0

    Box(Modifier.fillMaxSize().background(P.bg)) {
        Column(Modifier.fillMaxSize()) {
            Header()
            Box(Modifier.weight(1f)) {
                when (screen) {
                    Screen.Home -> HomeScreen(
                        todayLogs = todayCount(events, now),
                        todayRodeCount = todayRode(events, now),
                        onLog = { screen = Screen.Detail }
                    )

                    Screen.Detail -> DetailScreen(
                        intensity = intensity,
                        tags = tags,
                        onIntensity = { intensity = it },
                        onToggleTag = { tag ->
                            if (tags.contains(tag)) tags.remove(tag) else tags.add(tag)
                        },
                        onStartSurf = {
                            surfAcc = 0
                            surfStart = System.currentTimeMillis()
                            screen = Screen.Surf
                        },
                        onJustLog = {
                            commit(0, null)
                            screen = Screen.Home
                            flash = "Logged."
                        },
                        onCancel = {
                            resetDraft()
                            screen = Screen.Home
                        }
                    )

                    Screen.Surf -> SurfScreen(
                        remaining = SURF_SECONDS - elapsedSec,
                        fraction = elapsedSec.toFloat() / SURF_SECONDS,
                        onDoneEarly = { screen = Screen.Outcome }
                    )

                    Screen.Outcome -> OutcomeScreen(
                        onRode = {
                            commit(surfAcc + blockElapsed(), "rode")
                            screen = Screen.Home
                            flash = "Saved."
                        },
                        onGave = {
                            commit(surfAcc + blockElapsed(), "gave")
                            screen = Screen.Home
                            flash = "Saved."
                        },
                        onStill = {
                            surfAcc += blockElapsed()
                            surfStart = System.currentTimeMillis()
                            screen = Screen.Surf
                        }
                    )

                    Screen.Patterns -> PatternsScreen(events, now)

                    Screen.History -> HistoryScreen(
                        events = events,
                        now = now,
                        onDelete = { id ->
                            events.removeAll { it.id == id }
                            store.save(events)
                        },
                        onClear = {
                            events.clear()
                            store.save(events)
                        }
                    )
                }
            }
            if (screen == Screen.Home || screen == Screen.Patterns || screen == Screen.History) {
                TabBar(screen) { target ->
                    now = System.currentTimeMillis()
                    screen = target
                }
            }
        }

        flash?.let { message ->
            Text(
                message,
                color = P.accent,
                fontSize = 12.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 64.dp)
            )
        }
    }
}
