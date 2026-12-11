package com.example.player

import android.media.audiofx.Equalizer
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class EqualizerHardwareState(
    val available: Boolean = false,
    val enabled: Boolean = false,
    val bandCenterHz: List<Int> = listOf(60, 230, 910, 3600, 14000),
    val bandLevelsMb: List<Int> = listOf(0, 0, 0, 0, 0),
    val minLevelMb: Int = -1500,
    val maxLevelMb: Int = 1500
)

object EqualizerBridge {
    private const val TAG = "EqualizerBridge"
    private var equalizer: Equalizer? = null
    private var currentSessionId: Int = 0

    private val _state = MutableStateFlow(EqualizerHardwareState())
    val state: StateFlow<EqualizerHardwareState> = _state.asStateFlow()

    fun attachToAudioSession(audioSessionId: Int, enabled: Boolean, bandLevelsMb: List<Int>) {
        if (audioSessionId <= 0) return
        if (currentSessionId == audioSessionId && equalizer != null) {
            setEnabled(enabled)
            setBandLevels(bandLevelsMb)
            return
        }
        release()
        currentSessionId = audioSessionId
        try {
            val eq = Equalizer(0, audioSessionId)
            val numBands = eq.numberOfBands.toInt().coerceAtLeast(1)
            val range = eq.bandLevelRange
            val minMb = range[0].toInt()
            val maxMb = range[1].toInt()
            val freqs = (0 until numBands).map { band ->
                eq.getCenterFreq(band.toShort()) / 1000
            }
            eq.enabled = enabled
            val clampedLevels = (0 until numBands).map { idx ->
                val target = bandLevelsMb.getOrElse(idx) { 0 }.coerceIn(minMb, maxMb)
                eq.setBandLevel(idx.toShort(), target.toShort())
                target
            }
            equalizer = eq
            _state.value = EqualizerHardwareState(
                available = true,
                enabled = enabled,
                bandCenterHz = freqs,
                bandLevelsMb = clampedLevels,
                minLevelMb = minMb,
                maxLevelMb = maxMb
            )
        } catch (e: Exception) {
            Log.w(TAG, "Hardware Equalizer unavailable on this device, using software state", e)
            equalizer = null
            _state.value = EqualizerHardwareState(
                available = false,
                enabled = enabled,
                bandLevelsMb = bandLevelsMb.take(5).ifEmpty { listOf(0, 0, 0, 0, 0) }
            )
        }
    }

    fun setEnabled(enabled: Boolean) {
        try {
            equalizer?.enabled = enabled
        } catch (e: Exception) {
            Log.w(TAG, "Failed to toggle hardware EQ", e)
        }
        _state.value = _state.value.copy(enabled = enabled)
    }

    fun setBandLevel(bandIndex: Int, levelMb: Int) {
        val current = _state.value
        val clamped = levelMb.coerceIn(current.minLevelMb, current.maxLevelMb)
        try {
            val eq = equalizer
            if (eq != null && bandIndex in 0 until eq.numberOfBands.toInt()) {
                eq.setBandLevel(bandIndex.toShort(), clamped.toShort())
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to set EQ band $bandIndex", e)
        }
        val updated = current.bandLevelsMb.toMutableList()
        if (bandIndex in updated.indices) {
            updated[bandIndex] = clamped
            _state.value = current.copy(bandLevelsMb = updated)
        }
    }

    fun setBandLevels(levelsMb: List<Int>) {
        val current = _state.value
        val updated = current.bandLevelsMb.toMutableList()
        for (i in updated.indices) {
            val clamped = levelsMb.getOrElse(i) { 0 }.coerceIn(current.minLevelMb, current.maxLevelMb)
            updated[i] = clamped
            try {
                val eq = equalizer
                if (eq != null && i < eq.numberOfBands.toInt()) {
                    eq.setBandLevel(i.toShort(), clamped.toShort())
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to apply EQ band $i", e)
            }
        }
        _state.value = current.copy(bandLevelsMb = updated)
    }

    fun release() {
        try {
            equalizer?.release()
        } catch (_: Exception) {
        }
        equalizer = null
        currentSessionId = 0
    }
}
