package com.example.howl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.serialization.json.Json
import java.util.Locale
import kotlin.math.ln
import kotlin.math.pow

object CowboySettingsAdapter : PreferenceAdapter<CowboySettings> {
    private val json = Json { ignoreUnknownKeys = true }
    override fun serialise(value: CowboySettings) = json.encodeToString(value.bounded())
    override fun deserialise(value: String) = json.decodeFromString<CowboySettings>(value).bounded()
}

class CowboyActivity : Activity() {
    private val waveform = CowboyWaveform(Prefs.activityCowboySettings.value)
    private var frame = CowboyFrame()

    override fun runSimulation(deltaSimulationTime: Double) {
        frame = waveform.step(deltaSimulationTime, Prefs.activityCowboySettings.value,
            Prefs.calibrationPositionalEffectCurve.value.toDouble())
    }

    override fun getPulse() = Pulse(
        ampA = frame.ampA, ampB = frame.ampB, freqA = frame.freqA, freqB = frame.freqB
    )

    override val permanentSettings: @Composable () -> Unit = { CowboyControls() }
}

@Composable
private fun CowboyControls() {
    val saved by Prefs.activityCowboySettings.collectAsStateWithLifecycle()
    val settings = saved.bounded()
    fun edit(value: CowboySettings) { Prefs.activityCowboySettings.value = value.bounded() }
    fun save() { Prefs.activityCowboySettings.save() }
    var showTexture by rememberSaveable { mutableStateOf(false) }
    var showVariation by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Manual controls stay available during playback. Changes blend in gradually; " +
            "reducing a component's strength takes effect immediately.", style = MaterialTheme.typography.bodySmall)
        Text("Travel", style = MaterialTheme.typography.titleMedium)
        CowboySlider("Start point", settings.start, 0.0..1.0,
            { edit(settings.copy(start = it)) }, ::save, ::positionText)
        CowboySlider("End point", settings.end, 0.0..1.0,
            { edit(settings.copy(end = it)) }, ::save, ::positionText)
        CowboySlider("Average speed", settings.speed, CowboySettings.MIN_SPEED..CowboySettings.MAX_SPEED,
            { edit(settings.copy(speed = it)) }, ::save,
            { String.format(Locale.US, "%.3f round trips/s · %.1f s/stroke", it, 0.5 / it) }, logarithmic = true)
        CowboySlider("Speed transition", settings.speedTransition, 0.5..30.0,
            { edit(settings.copy(speedTransition = it)) }, ::save,
            { String.format(Locale.US, "%.1f s to approach the new speed", it) })
        CowboySlider("Overall level", settings.level, 0.0..1.0,
            { edit(settings.copy(level = it)) }, ::save, ::percentText)

        Text("Glide — wetness target", style = MaterialTheme.typography.titleMedium)
        CowboySlider("Glide strength", settings.glideStrength, 0.0..1.0,
            { edit(settings.copy(glideStrength = it)) }, ::save, ::percentText)
        Text("Squeeze — experimental", style = MaterialTheme.typography.titleMedium)
        CowboySlider("Squeeze strength", settings.squeezeStrength, 0.0..1.0,
            { edit(settings.copy(squeezeStrength = it)) }, ::save, ::percentText)
        CowboySlider("Squeeze offset", settings.squeezeOffset, -0.5..0.5,
            { edit(settings.copy(squeezeOffset = it)) }, ::save, {
                if (kotlin.math.abs(it) < 0.005) "Same position" else
                    "${percentText(kotlin.math.abs(it))} of A–B span toward ${if (it < 0) "A" else "B"}"
            })
        Text("Offset is relative, not inches. It shortens the shared travel so both components " +
            "stay in range. Two distinct points, wetness, and squeezing are experimental targets; " +
            "the components may blend into one sensation.", style = MaterialTheme.typography.bodySmall)

        Button(onClick = { showTexture = !showTexture }) {
            Text(if (showTexture) "Hide texture controls" else "Show texture controls")
        }
        if (showTexture) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Component mixing", modifier = Modifier.weight(1f))
                OptionPicker(currentValue = settings.mix,
                    onValueChange = { edit(settings.copy(mix = it)); save() },
                    options = CowboyMix.entries, getText = { it.displayName })
            }
            Text("Blended may feel fused. Alternating may make the components easier to " +
                "distinguish, but can feel more pulsed.", style = MaterialTheme.typography.bodySmall)
            if (settings.mix == CowboyMix.ALTERNATING) {
                CowboySlider("Alternation rate", settings.alternationRate, 0.5..8.0,
                    { edit(settings.copy(alternationRate = it)) }, ::save,
                    { String.format(Locale.US, "%.1f glide/squeeze pairs per second", it) })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Stroke envelope", modifier = Modifier.weight(1f))
                OptionPicker(currentValue = settings.envelope,
                    onValueChange = { edit(settings.copy(envelope = it)); save() },
                    options = CowboyEnvelope.entries, getText = { it.displayName })
            }
            Text("Envelope shapes keep rounded reversals and do not insert pauses.",
                style = MaterialTheme.typography.bodySmall)
            CowboySlider("Glide envelope depth", settings.envelopeDepth, 0.0..1.0,
                { edit(settings.copy(envelopeDepth = it)) }, ::save, ::percentText)
            CowboySlider("Glide frequency at A", settings.frequencyLow, 0.0..1.0,
                { edit(settings.copy(frequencyLow = it)) }, ::save, ::frequencyText)
            CowboySlider("Glide frequency at B", settings.frequencyHigh, 0.0..1.0,
                { edit(settings.copy(frequencyHigh = it)) }, ::save, ::frequencyText)
            CowboySlider("Squeeze frequency", settings.squeezeFrequency, 0.0..1.0,
                { edit(settings.copy(squeezeFrequency = it)) }, ::save, ::frequencyText)
            CowboySlider("Squeeze build/release depth", settings.squeezeDepth, 0.0..1.0,
                { edit(settings.copy(squeezeDepth = it)) }, ::save, ::percentText)
            Text("Frequency values select within your configured output range. Both components " +
                "share a bounded blend; increasing one can reduce the other's prominence.",
                style = MaterialTheme.typography.bodySmall)
        }
        Button(onClick = { showVariation = !showVariation }) {
            Text(if (showVariation) "Hide speed variation" else "Show speed variation")
        }
        if (showVariation) {
            CowboySlider("Automatic speed variation", settings.speedVariation, 0.0..0.9,
                { edit(settings.copy(speedVariation = it)) }, ::save, ::percentText)
            CowboySlider("Choose a new speed target every", settings.variationPeriod, 2.0..120.0,
                { edit(settings.copy(variationPeriod = it)) }, ::save,
                { String.format(Locale.US, "%.0f s", it) })
            Text("0% keeps the manual speed. Other values choose targets around the average; " +
                "all changes use Speed transition.", style = MaterialTheme.typography.bodySmall)
        }
        Text("Settings are saved when you release a slider. Restart keeps your settings. " +
            "Existing device power limits and calibration still apply.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun CowboySlider(
    label: String, value: Double, range: ClosedFloatingPointRange<Double>,
    onChange: (Double) -> Unit, onFinished: () -> Unit,
    display: (Double) -> String, logarithmic: Boolean = false,
) {
    fun toPosition(v: Double): Double = if (logarithmic)
        ln(v / range.start) / ln(range.endInclusive / range.start)
    else (v - range.start) / (range.endInclusive - range.start)
    fun fromPosition(p: Double): Double = if (logarithmic)
        range.start * (range.endInclusive / range.start).pow(p)
    else range.start + (range.endInclusive - range.start) * p
    // Put the readout above the slider; long speed/offset readouts must not squeeze
    // the slider off a narrow phone screen.
    Text("$label: ${display(value)}", style = MaterialTheme.typography.labelLarge)
    SliderWithLabel(label = "", value = toPosition(value).toFloat().coerceIn(0f, 1f),
        onValueChange = { onChange(fromPosition(it.toDouble())) },
        onValueChangeFinished = onFinished, valueRange = 0f..1f, steps = 0,
        valueDisplay = { "" }, modifier = Modifier.fillMaxWidth())
}

private fun percentText(value: Double) = String.format(Locale.US, "%.0f%%", value * 100)
private fun positionText(value: Double) = "${percentText(value)} (A → B)"
private fun frequencyText(value: Double) = "${percentText(value)} of configured range"
