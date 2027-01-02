package com.undertow.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

const val SURF_SECONDS = 180

val INTENSITY_WORDS = listOf("faint", "mild", "clear", "strong", "loud")

val TAGS = listOf(
    "bored", "lonely", "stressed", "late night", "alone",
    "doomscroll", "cant sleep", "angry", "restless", "procrastinating"
)

data class Event(
    val id: String,
    val t: Long,
    val intensity: Int,
    val tags: List<String>,
    val surf: Int,
    val outcome: String?
)

class Store(context: Context) {
    private val prefs = context.getSharedPreferences("undertow", Context.MODE_PRIVATE)

    fun load(): List<Event> {
        val raw = prefs.getString(KEY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val tagArr = o.optJSONArray("tags") ?: JSONArray()
                Event(
                    id = o.getString("id"),
                    t = o.getLong("t"),
                    intensity = o.getInt("intensity"),
                    tags = (0 until tagArr.length()).map { tagArr.getString(it) },
                    surf = o.optInt("surf", 0),
                    outcome = if (o.isNull("outcome")) null else o.optString("outcome").ifEmpty { null }
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(events: List<Event>) {
        val arr = JSONArray()
        for (e in events) {
            arr.put(
                JSONObject()
                    .put("id", e.id)
                    .put("t", e.t)
                    .put("intensity", e.intensity)
                    .put("tags", JSONArray(e.tags))
                    .put("surf", e.surf)
                    .put("outcome", e.outcome ?: JSONObject.NULL)
            )
        }
        prefs.edit().putString(KEY, arr.toString()).apply()
    }

    private companion object {
        const val KEY = "events.v1"
    }
}

fun startOfDay(t: Long): Long = Calendar.getInstance().apply {
    timeInMillis = t
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

fun hourOf(t: Long): Int = Calendar.getInstance().apply { timeInMillis = t }.get(Calendar.HOUR_OF_DAY)

fun clock(total: Int): String = "%d:%02d".format(total / 60, total % 60)

fun hourLabel(h: Int): String = when {
    h == 0 -> "12am"
    h < 12 -> "${h}am"
    h == 12 -> "12pm"
    else -> "${h - 12}pm"
}

fun decided(events: List<Event>): List<Event> =
    events.filter { it.outcome == "rode" || it.outcome == "gave" }

/** Percentage is withheld below a meaningful sample so the app never reports noise as fact. */
fun rodePercent(events: List<Event>): Int? {
    val d = decided(events)
    if (d.size < MIN_SAMPLE) return null
    return Math.round(d.count { it.outcome == "rode" } * 100f / d.size)
}

const val MIN_SAMPLE = 8

fun longestSurf(events: List<Event>): Int = events.maxOfOrNull { it.surf } ?: 0

fun peakHour(events: List<Event>): Int? {
    if (events.isEmpty()) return null
    return events.groupingBy { hourOf(it.t) }.eachCount().maxByOrNull { it.value }?.key
}

fun last14Days(events: List<Event>, now: Long): List<Pair<Long, Int>> {
    val today = startOfDay(now)
    return (13 downTo 0).map { back ->
        val day = today - back * 86_400_000L
        day to events.count { it.t >= day && it.t < day + 86_400_000L }
    }
}

fun topTags(events: List<Event>, limit: Int): List<Pair<String, Int>> =
    events.flatMap { it.tags }
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .take(limit)
        .map { it.key to it.value }

fun todayCount(events: List<Event>, now: Long): Int {
    val day = startOfDay(now)
    return events.count { it.t >= day && it.t < day + 86_400_000L }
}

fun todayRode(events: List<Event>, now: Long): Int {
    val day = startOfDay(now)
    return events.count { it.t >= day && it.t < day + 86_400_000L && it.outcome == "rode" }
}

fun weekCount(events: List<Event>, now: Long): Int {
    val day = startOfDay(now)
    return events.count { it.t >= day - 6 * 86_400_000L }
}
