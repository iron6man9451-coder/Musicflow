package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.EqualizerPreset
import com.example.model.PlayerUiState
import com.example.model.UserPreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EqualizerScreen(
    playerState: PlayerUiState,
    preferences: UserPreferences,
    onBack: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectPreset: (EqualizerPreset) -> Unit,
    onBandLevelChange: (Int, Int) -> Unit
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val bandLevels = playerState.equalizerBandLevelsMb
    val bandFreqs = playerState.equalizerBandsHz
    val minMb = playerState.equalizerMinMb
    val maxMb = playerState.equalizerMaxMb

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Audio Equalizer") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("eq_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("equalizer_screen")
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Master Equalizer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = if (playerState.equalizerAvailable) "Hardware DSP active" else "Profile saved (DSP activates on audio session)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = preferences.equalizerEnabled,
                        onCheckedChange = onToggleEnabled,
                        modifier = Modifier.testTag("eq_master_switch")
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Animated Response Curve Canvas
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    val midY = size.height / 2f
                    drawLine(
                        color = primaryColor.copy(alpha = 0.25f),
                        start = Offset(0f, midY),
                        end = Offset(size.width, midY),
                        strokeWidth = 2f
                    )
                    if (bandLevels.size >= 2) {
                        val stepX = size.width / (bandLevels.size - 1).coerceAtLeast(1)
                        val span = (maxMb - minMb).coerceAtLeast(1).toFloat()
                        val path = Path()
                        val points = bandLevels.mapIndexed { idx, mb ->
                            val norm = ((mb - minMb) / span).coerceIn(0f, 1f)
                            val y = size.height * (1f - norm)
                            Offset(idx * stepX, y)
                        }
                        path.moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            val prev = points[i - 1]
                            val curr = points[i]
                            val ctrlX = (prev.x + curr.x) / 2f
                            path.cubicTo(ctrlX, prev.y, ctrlX, curr.y, curr.x, curr.y)
                        }
                        drawPath(
                            path = path,
                            brush = Brush.horizontalGradient(listOf(primaryColor, secondaryColor)),
                            style = Stroke(width = 6f, cap = StrokeCap.Round)
                        )
                        points.forEach { pt ->
                            drawCircle(color = primaryColor, radius = 9f, center = pt)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Presets", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(EqualizerPreset.entries) { preset ->
                    FilterChip(
                        selected = preferences.equalizerPreset == preset,
                        onClick = { onSelectPreset(preset) },
                        label = { Text(preset.label) },
                        modifier = Modifier.testTag("eq_preset_${preset.name}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Frequency Bands", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            bandLevels.forEachIndexed { idx, levelMb ->
                val hz = bandFreqs.getOrElse(idx) { 1000 }
                val freqLabel = if (hz >= 1000) "${hz / 1000}.${(hz % 1000) / 100} kHz" else "$hz Hz"
                val dbText = "${if (levelMb >= 0) "+" else ""}${levelMb / 100} dB"

                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(freqLabel, style = MaterialTheme.typography.labelLarge)
                        Text(dbText, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    }
                    Slider(
                        value = levelMb.toFloat(),
                        onValueChange = { onBandLevelChange(idx, it.toInt()) },
                        valueRange = minMb.toFloat()..maxMb.toFloat(),
                        enabled = preferences.equalizerEnabled,
                        modifier = Modifier.testTag("eq_band_slider_$idx")
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
