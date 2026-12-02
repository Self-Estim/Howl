package com.example.howl

import kotlinx.serialization.Serializable
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

@Serializable
enum class CowboyEnvelope(val displayName: String) {
    CONSISTENT("Consistent"), LICK("Lick"), DIP("Dip"), RAMP("Ramp"), FLICKS("Flicks")
}

@Serializable
enum class CowboyMix(val displayName: String) {
    BLENDED("Blended"), ALTERNATING("Alternating")
}

/** All positions and frequencies are normalized, not centimetres, Hz, or device power. */
@Serializable
data class CowboySettings(
    val start: Double = 0.0,
    val end: Double = 1.0,
    val speed: Double = 0.05,
    val speedTransition: Double = 6.0,
    val speedVariation: Double = 0.0,
    val variationPeriod: Double = 20.0,
    val level: Double = 0.65,
    val glideStrength: Double = 1.0,
    val frequencyLow: Double = 0.5,
    val frequencyHigh: Double = 1.0,
    val envelope: CowboyEnvelope = CowboyEnvelope.CONSISTENT,
    val envelopeDepth: Double = 0.15,
    val squeezeStrength: Double = 0.25,
    val squeezeOffset: Double = 0.15,
    val squeezeFrequency: Double = 0.35,
    val squeezeDepth: Double = 0.25,
    val mix: CowboyMix = CowboyMix.BLENDED,
    val alternationRate: Double = 2.0,
) {
    fun bounded() = copy(
        start = start.limit(0.0, 1.0, 0.0), end = end.limit(0.0, 1.0, 1.0),
        speed = speed.limit(MIN_SPEED, MAX_SPEED, MIN_SPEED),
        speedTransition = speedTransition.limit(0.5, 30.0, 6.0),
        speedVariation = speedVariation.limit(0.0, 0.9, 0.0),
        variationPeriod = variationPeriod.limit(2.0, 120.0, 20.0),
        level = level.limit(0.0, 1.0, 0.0),
        glideStrength = glideStrength.limit(0.0, 1.0, 0.0),
        frequencyLow = frequencyLow.limit(0.0, 1.0, 0.5),
        frequencyHigh = frequencyHigh.limit(0.0, 1.0, 0.5),
        envelopeDepth = envelopeDepth.limit(0.0, 1.0, 0.0),
        squeezeStrength = squeezeStrength.limit(0.0, 1.0, 0.0),
        squeezeOffset = squeezeOffset.limit(-0.5, 0.5, 0.0),
        squeezeFrequency = squeezeFrequency.limit(0.0, 1.0, 0.5),
        squeezeDepth = squeezeDepth.limit(0.0, 1.0, 0.0),
        alternationRate = alternationRate.limit(0.5, 8.0, 2.0),
    )

    companion object {
        const val MIN_SPEED = 0.005
        const val MAX_SPEED = 3.0
    }
}

private fun Double.limit(low: Double, high: Double, fallback: Double): Double =
    if (isFinite()) coerceIn(low, high) else fallback

/** Kept independent of Pulse so Cowboy can also be adopted without the Smooth feature. */
data class CowboyFrame(
    val ampA: Float = 0f, val ampB: Float = 0f,
    val freqA: Float = 0f, val freqB: Float = 0f,
    val glidePosition: Double = 0.0, val squeezePosition: Double = 0.0,
)

/**
 * Continuous bidirectional travel with two virtual, offset components. They are blended
 * into the device's two available amplitude/frequency pairs, not independent physical
 * stimulation sites. A perceived second point or wetness is an experimental target.
 */
class CowboyWaveform(
    initial: CowboySettings = CowboySettings(),
    private val random: Random = Random.Default,
) {
    private var current = initial.bounded().copy(level = 0.0)
    var currentSpeed: Double = current.speed
        private set
    var phase: Double = 0.0
        private set
    private var variation = 0.0
    private var variationTime = 0.0
    private var envelopeValue = 1.0
    private var offsetPresence = min(1.0, min(current.squeezeStrength, current.glideStrength) / 0.05)
    private var mixPhase = 0.0
    private var alternationAmount = if (current.mix == CowboyMix.ALTERNATING) 1.0 else 0.0

    fun step(deltaTime: Double, requested: CowboySettings, positionalCurve: Double): CowboyFrame {
        // PlayerService supplies zero elapsed time on playback start/resume.
        if (!deltaTime.isFinite() || deltaTime <= 0.0) {
            current = current.copy(level = 0.0)
            return CowboyFrame()
        }
        // A stalled player must not jump several strokes ahead when it recovers.
        val dt = min(deltaTime, 0.1)
        val target = requested.bounded()
        if (target.speedVariation == 0.0) {
            variation = 0.0
            variationTime = 0.0
        } else {
            variationTime += dt
            if (variationTime >= target.variationPeriod) {
                variationTime %= target.variationPeriod
                variation = random.nextDouble(-1.0, 1.0)
            }
        }
        val desiredSpeed = (target.speed * (1.0 + variation * target.speedVariation))
            .coerceIn(CowboySettings.MIN_SPEED, CowboySettings.MAX_SPEED)
        // Exact integral of an exponentially changing speed: no phase reset on edits,
        // and speed/phase do not depend on the number of player ticks.
        val tau = target.speedTransition / 3.0
        val decay = exp(-dt / tau)
        val phaseAdvance = desiredSpeed * dt +
            (currentSpeed - desiredSpeed) * tau * (1.0 - decay)
        currentSpeed = desiredSpeed + (currentSpeed - desiredSpeed) * decay
        phase = (phase + phaseAdvance) % 1.0

        val blend = 1.0 - exp(-dt / 0.35)
        fun move(a: Double, b: Double) = a + (b - a) * blend
        // Cuts take effect immediately, while upward changes are gradual.
        fun strength(a: Double, b: Double) = min(b, move(a, b))
        current = target.copy(
            start = move(current.start, target.start), end = move(current.end, target.end),
            level = strength(current.level, target.level),
            glideStrength = strength(current.glideStrength, target.glideStrength),
            squeezeStrength = strength(current.squeezeStrength, target.squeezeStrength),
            frequencyLow = move(current.frequencyLow, target.frequencyLow),
            frequencyHigh = move(current.frequencyHigh, target.frequencyHigh),
            envelopeDepth = move(current.envelopeDepth, target.envelopeDepth),
            squeezeOffset = move(current.squeezeOffset, target.squeezeOffset),
            squeezeFrequency = move(current.squeezeFrequency, target.squeezeFrequency),
            squeezeDepth = move(current.squeezeDepth, target.squeezeDepth),
            alternationRate = move(current.alternationRate, target.alternationRate),
        )

        // Cosine has zero velocity at both reversals, without any hold interval.
        val stroke = (1.0 - cos(2.0 * PI * phase)) / 2.0
        val rawPosition = current.start + (current.end - current.start) * stroke
        // Shrink the shared path instead of clipping one component at an endpoint.
        // Both components retain the same velocity and a fixed signed separation.
        // Fade the offset out when either component is being removed.
        offsetPresence = move(offsetPresence,
            min(1.0, min(current.squeezeStrength, current.glideStrength) / 0.05))
        val offset = current.squeezeOffset * offsetPresence
        val lower = max(0.0, -offset)
        val upper = min(1.0, 1.0 - offset)
        val glidePosition = lower + (upper - lower) * rawPosition
        val squeezePosition = glidePosition + offset

        // Envelope changes are crossfaded too; selecting an option cannot introduce
        // an instantaneous step. Every envelope remains nonzero at the reversals.
        val targetEnvelope = envelope(target.envelope, stroke)
        envelopeValue = move(envelopeValue, targetEnvelope)
        val glideEnvelope = 1.0 - current.envelopeDepth * (1.0 - envelopeValue)
        val squeezeEnvelope = 1.0 - current.squeezeDepth * (1.0 - sin(PI * stroke).pow(2))
        mixPhase = (mixPhase + dt * current.alternationRate) % 1.0
        val alternate = target.mix == CowboyMix.ALTERNATING &&
            current.glideStrength > 0.0 && current.squeezeStrength > 0.0
        alternationAmount = move(alternationAmount, if (alternate) 1.0 else 0.0)
        val gate = (1.0 + cos(2.0 * PI * mixPhase)) / 2.0
        // Alternating mode preserves each texture at the extremes of the crossfade,
        // instead of always averaging their frequencies. No square-wave switching.
        val glide = current.glideStrength * glideEnvelope *
            (1.0 - alternationAmount * (1.0 - gate))
        val squeeze = current.squeezeStrength * squeezeEnvelope *
            (1.0 - alternationAmount * gate)
        // Normalize by the configured contributions, not their instantaneous envelopes:
        // pressure modulation must remain visible instead of being normalized away.
        val denominator = max(1.0, current.glideStrength + current.squeezeStrength)
        val curve = positionalCurve.limit(0.1, 1.0, 0.5)
        fun pan(position: Double, channelA: Boolean) =
            (if (channelA) 1.0 - position else position).coerceIn(0.0, 1.0).pow(curve)
        val glideA = glide * pan(glidePosition, true)
        val glideB = glide * pan(glidePosition, false)
        val squeezeA = squeeze * pan(squeezePosition, true)
        val squeezeB = squeeze * pan(squeezePosition, false)
        val glideFreqA = current.frequencyLow +
            (current.frequencyHigh - current.frequencyLow) * glidePosition
        // Match Infinite Licks' small A/B frequency difference at the default range.
        val lowB = (current.frequencyLow - 0.02).coerceAtLeast(0.0)
        val glideFreqB = lowB + (current.frequencyHigh - lowB) * glidePosition
        fun frequency(g: Double, s: Double, f: Double): Float =
            if (g + s == 0.0) f.toFloat() else
                ((g * f + s * current.squeezeFrequency) / (g + s)).coerceIn(0.0, 1.0).toFloat()
        return CowboyFrame(
            ampA = (current.level * (glideA + squeezeA) / denominator).coerceIn(0.0, 1.0).toFloat(),
            ampB = (current.level * (glideB + squeezeB) / denominator).coerceIn(0.0, 1.0).toFloat(),
            freqA = frequency(glideA, squeezeA, glideFreqA),
            freqB = frequency(glideB, squeezeB, glideFreqB),
            glidePosition = glidePosition, squeezePosition = squeezePosition,
        )
    }

    private fun envelope(type: CowboyEnvelope, stroke: Double): Double = when (type) {
        CowboyEnvelope.CONSISTENT -> 1.0
        CowboyEnvelope.LICK -> 0.25 + 0.75 * sin(PI * stroke).pow(2)
        CowboyEnvelope.DIP -> 1.0 - 0.4 * sin(PI * stroke).pow(2)
        CowboyEnvelope.RAMP -> 0.4 + 0.6 * stroke
        CowboyEnvelope.FLICKS -> 0.4 + 0.6 * sin(3.0 * PI * stroke).pow(2)
    }
}
