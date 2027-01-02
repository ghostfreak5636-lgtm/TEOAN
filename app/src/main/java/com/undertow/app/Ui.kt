package com.undertow.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object P {
    val bg = Color(0xFF07080A)
    val card = Color(0xFF111417)
    val line = Color(0xFF1E2427)
    val text = Color(0xFFE6EAE8)
    val muted = Color(0xFF7A8886)
    val accent = Color(0xFF4FE3C1)
    val amber = Color(0xFFE0A94B)
}

private val label = 11.sp
private val body = 15.sp

@Composable
fun Header() {
    Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 8.dp)) {
        Text(
            "UNDERTOW",
            color = P.muted,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 3.sp
        )
        Spacer(Modifier.height(4.dp))
        Text("log the pull. ride it out.", color = P.muted, fontSize = 12.sp)
    }
}

@Composable
fun Card(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier
            .background(P.card, RoundedCornerShape(14.dp))
            .border(1.dp, P.line, RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) { content() }
}

@Composable
fun HomeScreen(todayLogs: Int, todayRodeCount: Int, onLog: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Spacer(Modifier.height(24.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(P.card, RoundedCornerShape(20.dp))
                .border(1.dp, P.line, RoundedCornerShape(20.dp))
                .clickable { onLog() },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("It's here", color = P.text, fontSize = 26.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                Text("tap to log the pull", color = P.muted, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "$todayLogs logged today · $todayRodeCount rode out",
            color = P.muted,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(28.dp))
        Text(
            "No streaks. No notifications. No nudging.\nThis only shows you what you logged.",
            color = P.muted,
            fontSize = 12.sp,
            lineHeight = 19.sp
        )
    }
}

@Composable
fun DetailScreen(
    intensity: Int,
    tags: List<String>,
    onIntensity: (Int) -> Unit,
    onToggleTag: (String) -> Unit,
    onStartSurf: () -> Unit,
    onJustLog: () -> Unit,
    onCancel: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Spacer(Modifier.height(8.dp))
        Text("HOW STRONG", color = P.muted, fontSize = label, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            INTENSITY_WORDS.forEachIndexed { i, word ->
                val level = i + 1
                val on = intensity == level
                Box(
                    Modifier
                        .weight(1f)
                        .height(64.dp)
                        .background(if (on) P.accent else P.card, RoundedCornerShape(12.dp))
                        .border(1.dp, if (on) P.accent else P.line, RoundedCornerShape(12.dp))
                        .clickable { onIntensity(level) },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "$level",
                            color = if (on) P.bg else P.text,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            word,
                            color = if (on) P.bg else P.muted,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Text("WHAT'S AROUND IT", color = P.muted, fontSize = label, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            TAGS.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { tag ->
                        val on = tags.contains(tag)
                        Box(
                            Modifier
                                .weight(1f)
                                .background(if (on) P.accent else P.card, RoundedCornerShape(10.dp))
                                .border(1.dp, if (on) P.accent else P.line, RoundedCornerShape(10.dp))
                                .clickable { onToggleTag(tag) }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                tag,
                                color = if (on) P.bg else P.text,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        Spacer(Modifier.height(28.dp))
        Button(
            onClick = onStartSurf,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = P.accent, contentColor = P.bg)
        ) {
            Text("Start the surf · ${clock(SURF_SECONDS)}", fontSize = body, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onJustLog, modifier = Modifier.fillMaxWidth()) {
            Text("Just log it", color = P.muted, fontSize = 14.sp)
        }
        TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
            Text("Cancel", color = P.muted, fontSize = 13.sp)
        }
    }
}

@Composable
fun SurfScreen(remaining: Int, fraction: Float, onDoneEarly: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(20.dp))
        Box(Modifier.size(240.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(240.dp)) {
                val stroke = 10.dp.toPx()
                drawArc(
                    color = P.line,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                drawArc(
                    color = P.accent,
                    startAngle = -90f,
                    sweepAngle = 360f * fraction.coerceIn(0f, 1f),
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
            Text(
                clock(remaining),
                color = P.text,
                fontSize = 40.sp,
                fontWeight = FontWeight.Light
            )
        }
        Spacer(Modifier.height(24.dp))
        Text("BREATHE", color = P.accent, fontSize = 12.sp, letterSpacing = 3.sp)
        Spacer(Modifier.height(10.dp))
        Text(
            "Nothing to decide for three minutes. Just watch it crest.",
            color = P.muted,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(28.dp))
        TextButton(onClick = onDoneEarly) {
            Text("Done early", color = P.text, fontSize = 14.sp)
        }
    }
}

@Composable
fun OutcomeScreen(onRode: () -> Unit, onGave: () -> Unit, onStill: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Spacer(Modifier.height(32.dp))
        Text("SURFED", color = P.accent, fontSize = 12.sp, letterSpacing = 3.sp)
        Spacer(Modifier.height(10.dp))
        Text(
            "However that went, it's data. Nothing here is a score.",
            color = P.muted,
            fontSize = 13.sp,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(28.dp))
        Button(
            onClick = onRode,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = P.accent, contentColor = P.bg)
        ) { Text("Rode it out", fontSize = body) }
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = onGave,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = P.card, contentColor = P.amber)
        ) { Text("Gave in", fontSize = body) }
        Spacer(Modifier.height(10.dp))
        TextButton(onClick = onStill, modifier = Modifier.fillMaxWidth()) {
            Text("Still going — 3 more minutes", color = P.muted, fontSize = 14.sp)
        }
    }
}

@Composable
fun StatCard(value: String, unit: String, key: String, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column {
            Text(key, color = P.muted, fontSize = 10.sp, letterSpacing = 1.2.sp)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(value, color = P.text, fontSize = 24.sp, fontWeight = FontWeight.Medium)
                if (unit.isNotEmpty()) {
                    Spacer(Modifier.width(3.dp))
                    Text(unit, color = P.muted, fontSize = 11.sp, modifier = Modifier.padding(bottom = 4.dp))
                }
            }
        }
    }
}

@Composable
fun PatternsScreen(events: List<Event>, now: Long) {
    val pct = rodePercent(events)
    val d = decided(events)
    val longest = longestSurf(events)
    val peak = peakHour(events)
    val days = last14Days(events, now)
    val maxDay = days.maxOfOrNull { it.second } ?: 0
    val tags = topTags(events, 6)
    val maxTag = tags.maxOfOrNull { it.second } ?: 0

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("${weekCount(events, now)}", "logs", "THIS WEEK", Modifier.weight(1f))
                StatCard(
                    if (pct == null) "—" else "$pct",
                    if (pct == null) "${d.size}/$MIN_SAMPLE" else "%",
                    "RODE IT OUT",
                    Modifier.weight(1f)
                )
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(
                    if (longest == 0) "—" else clock(longest),
                    "",
                    "LONGEST SURF",
                    Modifier.weight(1f)
                )
                StatCard(
                    if (peak == null) "—" else hourLabel(peak),
                    "",
                    "PEAK HOUR",
                    Modifier.weight(1f)
                )
            }
        }
        item {
            Spacer(Modifier.height(8.dp))
            Text("LAST 14 DAYS", color = P.muted, fontSize = label, letterSpacing = 1.5.sp)
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth().height(64.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                days.forEachIndexed { i, pair ->
                    val frac = if (maxDay == 0) 0f else pair.second.toFloat() / maxDay
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(Color.Transparent),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(if (frac == 0f) 0.03f else frac)
                                .background(
                                    if (i == days.lastIndex) P.accent else P.card,
                                    RoundedCornerShape(3.dp)
                                )
                        )
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(8.dp))
            Text("WHAT IT SHOWS UP WITH", color = P.muted, fontSize = label, letterSpacing = 1.5.sp)
            Spacer(Modifier.height(10.dp))
        }
        if (tags.isEmpty()) {
            item { Text("Nothing tagged yet.", color = P.muted, fontSize = 13.sp) }
        } else {
            items(tags) { entry ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(entry.first, color = P.text, fontSize = 12.sp, modifier = Modifier.width(96.dp))
                    Box(
                        Modifier
                            .weight(1f)
                            .height(6.dp)
                            .background(P.line, RoundedCornerShape(3.dp))
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(if (maxTag == 0) 0f else entry.second.toFloat() / maxTag)
                                .fillMaxHeight()
                                .background(P.accent, RoundedCornerShape(3.dp))
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text("${entry.second}", color = P.muted, fontSize = 11.sp, modifier = Modifier.width(20.dp))
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

private fun dayLabel(t: Long, now: Long): String {
    val day = startOfDay(t)
    val today = startOfDay(now)
    return when {
        day == today -> "today"
        day == today - 86_400_000L -> "yest"
        else -> SimpleDateFormat("MM/dd", Locale.getDefault()).format(Date(t))
    }
}

@Composable
fun HistoryScreen(events: List<Event>, now: Long, onDelete: (String) -> Unit, onClear: () -> Unit) {
    if (events.isEmpty()) {
        Column(Modifier.fillMaxSize().padding(24.dp)) {
            Text("Nothing logged yet.", color = P.muted, fontSize = 13.sp)
        }
        return
    }
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items(events) { e ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${dayLabel(e.t, now)} ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(e.t))}",
                    color = P.muted,
                    fontSize = 11.sp,
                    modifier = Modifier.width(88.dp)
                )
                Text("•".repeat(e.intensity.coerceIn(1, 5)), color = P.text, fontSize = 12.sp)
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    if (e.tags.isNotEmpty()) {
                        Text(e.tags.joinToString(" · "), color = P.muted, fontSize = 11.sp)
                    }
                    if (e.surf > 0) {
                        Text("${clock(e.surf)} surf", color = P.muted, fontSize = 11.sp)
                    }
                }
                val (badge, color) = when (e.outcome) {
                    "rode" -> "rode it out" to P.accent
                    "gave" -> "gave in" to P.amber
                    else -> "logged" to P.muted
                }
                Text(badge, color = color, fontSize = 11.sp)
                Spacer(Modifier.width(10.dp))
                Text(
                    "×",
                    color = P.muted,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { onDelete(e.id) }.padding(4.dp)
                )
            }
        }
        item {
            Spacer(Modifier.height(16.dp))
            TextButton(onClick = onClear) {
                Text("Clear all data", color = P.muted, fontSize = 12.sp)
            }
            Text(
                "Stored only on this device. Nothing leaves it.",
                color = P.muted,
                fontSize = 11.sp
            )
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
fun TabBar(current: Screen, onSelect: (Screen) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(P.bg)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        listOf(
            Screen.Home to "LOG",
            Screen.Patterns to "PATTERNS",
            Screen.History to "HISTORY"
        ).forEach { (screen, text) ->
            TextButton(onClick = { onSelect(screen) }) {
                Text(
                    text,
                    color = if (current == screen) P.text else P.muted,
                    fontSize = 11.sp,
                    letterSpacing = 1.5.sp,
                    fontWeight = if (current == screen) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}
