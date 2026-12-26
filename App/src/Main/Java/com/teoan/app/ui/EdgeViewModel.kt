package com.teoan.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EdgeState(
    val isEdging: Boolean = false,
    val totalSeconds: Int = 0,
    val longestEdge: Int = 0,
    val ruins: Int = 0
)

class EdgeViewModel : ViewModel() {

    private val _edgeState = MutableStateFlow(EdgeState())
    val edgeState: StateFlow<EdgeState> = _edgeState.asStateFlow()

    private val _intensity = MutableStateFlow(35)
    val intensity: StateFlow<Int> = _intensity.asStateFlow()

    private val _feed = MutableStateFlow(generateFeed(35))
    val feed: StateFlow<List<String>> = _feed.asStateFlow()

    private val _isPossessing = MutableStateFlow(false)
    val isPossessing: StateFlow<Boolean> = _isPossessing.asStateFlow()

    fun startEdge() {
        _edgeState.update { it.copy(isEdging = true) }
    }

    fun stopEdge(ruin: Boolean) {
        _edgeState.update { current ->
            val newLongest = maxOf(current.longestEdge, current.totalSeconds)
            val newRuins = if (ruin) current.ruins + 1 else current.ruins
            current.copy(
                isEdging = false,
                longestEdge = newLongest,
                ruins = newRuins
            )
        }

        if (ruin) {
            // Punishment: drop intensity
            _intensity.update { maxOf(10, it - 15) }
            _feed.value = generateFeed(_intensity.value)
        } else {
            // Reward: raise intensity
            _intensity.update { minOf(100, it + 8) }
            _feed.value = generateFeed(_intensity.value)
        }
    }

    fun tick() {
        _edgeState.update { it.copy(totalSeconds = it.totalSeconds + 1) }
    }

    fun makeItWorse() {
        _intensity.update { minOf(100, it + 12) }
        _feed.value = generateFeed(_intensity.value)
    }

    fun togglePossession() {
        _isPossessing.update { !it }
        // In a real build this would start/stop PossessionService
    }

    fun testFlash() {
        // Placeholder - real version triggers overlay or notification
    }

    private fun generateFeed(intensity: Int): List<String> {
        val soft = listOf(
            "soft breathing against your ear",
            "slow teasing, almost nothing",
            "just the idea of being watched",
            "warmth building with nowhere to go"
        )
        val mid = listOf(
            "edge denial language that makes your stomach drop",
            "being told to hold it while something worse is described",
            "public use framing that hits too clean",
            "the exact tone that short-circuits your brain"
        )
        val hard = listOf(
            "complete loss of control, no escape offered",
            "breeding language delivered like a calm fact",
            "forced orgasm denial loop that keeps tightening",
            "psychological ownership that feels permanent",
            "the app already knows what breaks you and is using it"
        )

        val pool = when {
            intensity < 30 -> soft
            intensity < 65 -> soft + mid
            else -> mid + hard
        }

        return List(6) { pool.random() }
    }
}
