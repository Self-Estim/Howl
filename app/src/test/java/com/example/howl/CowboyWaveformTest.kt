package com.example.howl

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sqrt
import kotlin.random.Random

class CowboyWaveformTest {
    private fun run(engine: CowboyWaveform, settings: CowboySettings, seconds: Double,
                    dt: Double = 0.025, curve: Double = 0.5): CowboyFrame {
        var frame = CowboyFrame()
        repeat((seconds / dt).toInt()) { frame = engine.step(dt, settings, curve) }
        return frame
    }

    @Test fun glideAloneMatchesInfiniteLicksPositionAndFrequencyMapping() {
        val settings = CowboySettings(speed = 0.25, squeezeStrength = 0.0, level = 0.7)
        val engine = CowboyWaveform(settings)
        run(engine, settings, 20.0)
        repeat(160) {
            val f = engine.step(0.025, settings, 0.5)
            val p = (1.0 - cos(2.0 * PI * engine.phase)) / 2.0
            assertEquals(p, f.glidePosition, 1e-10)
            assertEquals(0.7 * sqrt(1 - p), f.ampA.toDouble(), 1e-6)
            assertEquals(0.7 * sqrt(p), f.ampB.toDouble(), 1e-6)
            assertEquals(0.5 + p * 0.5, f.freqA.toDouble(), 1e-6)
            assertEquals(0.48 + p * 0.52, f.freqB.toDouble(), 1e-6)
        }
    }

    @Test fun speedMinimumCanTakeOneHundredSecondsPerStroke() {
        val settings = CowboySettings(speed = CowboySettings.MIN_SPEED, squeezeStrength = 0.0)
        val engine = CowboyWaveform(settings)
        val end = run(engine, settings, 100.0)
        assertEquals(1.0, end.glidePosition, 1e-9)
        assertEquals(CowboySettings.MIN_SPEED, engine.currentSpeed, 0.0)
    }

    @Test fun reversalsAreContinuousWithoutSilentGaps() {
        val settings = CowboySettings(speed = 0.25, squeezeStrength = 0.0)
        val engine = CowboyWaveform(settings)
        run(engine, settings, 20.0)
        var previous = engine.step(0.025, settings, 0.5)
        repeat(320) {
            val f = engine.step(0.025, settings, 0.5)
            assertTrue(maxOf(f.ampA, f.ampB) > 0.4f)
            assertTrue(abs(f.glidePosition - previous.glidePosition) < 0.021)
            assertTrue(abs(f.ampA - previous.ampA) < 0.03f)
            assertTrue(abs(f.ampB - previous.ampB) < 0.03f)
            previous = f
        }
    }

    @Test fun pairedComponentsKeepTheirSeparationAndVelocityAtBothReversals() {
        for (offset in listOf(-0.5, -0.15, 0.0, 0.15, 0.5)) {
            val settings = CowboySettings(speed = 0.25, squeezeOffset = offset)
            val engine = CowboyWaveform(settings)
            var previous: CowboyFrame? = null
            repeat(320) {
                val f = engine.step(0.025, settings, 0.5)
                assertEquals(offset, f.squeezePosition - f.glidePosition, 1e-10)
                assertTrue(f.glidePosition in -1e-10..1.0000000001)
                assertTrue(f.squeezePosition in -1e-10..1.0000000001)
                previous?.let { p ->
                    assertEquals(f.glidePosition - p.glidePosition,
                        f.squeezePosition - p.squeezePosition, 1e-10)
                }
                previous = f
            }
        }
    }

    @Test fun speedEditsPreservePhaseAndApproachTargetGradually() {
        val slow = CowboySettings(speed = 0.05, speedTransition = 6.0)
        val fast = slow.copy(speed = 1.0)
        val engine = CowboyWaveform(slow)
        run(engine, slow, 2.0)
        val phaseBefore = engine.phase
        engine.step(0.025, fast, 0.5)
        assertTrue(engine.currentSpeed in 0.05..0.07)
        assertTrue(engine.phase > phaseBefore && engine.phase - phaseBefore < 0.002)
        run(engine, fast, 6.0)
        assertTrue(engine.currentSpeed in 0.95..1.0)
        engine.step(0.025, slow, 0.5)
        assertTrue(engine.currentSpeed > 0.9)
    }

    @Test fun speedAndTravelAreConsistentAtDifferentTickSizes() {
        val initial = CowboySettings(speed = 0.05)
        val target = initial.copy(speed = 0.8)
        val a = CowboyWaveform(initial)
        val b = CowboyWaveform(initial)
        run(a, target, 3.0, dt = 0.025)
        run(b, target, 3.0, dt = 0.01)
        assertEquals(a.currentSpeed, b.currentSpeed, 1e-10)
        assertEquals(a.phase, b.phase, 1e-10)
    }

    @Test fun amplitudeStartsGraduallyAndZeroLevelCutsImmediately() {
        val settings = CowboySettings()
        val engine = CowboyWaveform(settings)
        val first = engine.step(0.025, settings, 0.5)
        assertTrue(maxOf(first.ampA, first.ampB) < 0.05f)
        assertTrue(maxOf(run(engine, settings, 3.0).ampA, first.ampB) > first.ampA)
        val off = engine.step(0.025, settings.copy(level = 0.0), 0.5)
        assertEquals(0f, off.ampA, 0f)
        assertEquals(0f, off.ampB, 0f)
    }

    @Test fun eachComponentCanBeIsolatedOrMuted() {
        val bothOff = CowboySettings(glideStrength = 0.0, squeezeStrength = 0.0)
        val engine = CowboyWaveform(bothOff)
        val off = run(engine, bothOff, 2.0)
        assertEquals(0f, off.ampA, 0f)
        assertEquals(0f, off.ampB, 0f)
        val squeeze = bothOff.copy(squeezeStrength = 1.0, squeezeFrequency = 0.2)
        val f = run(engine, squeeze, 6.0)
        assertEquals(0.2f, f.freqA, 1e-6f)
        assertEquals(0.2f, f.freqB, 1e-6f)
        assertTrue(f.ampA + f.ampB > 0f)
        val muted = engine.step(0.025, bothOff, 0.5)
        assertEquals(0f, muted.ampA, 0f)
        assertEquals(0f, muted.ampB, 0f)
    }

    @Test fun endpointAndOffsetEditsBlendInsteadOfTeleporting() {
        val settings = CowboySettings(speed = 0.005, squeezeOffset = 0.0)
        val engine = CowboyWaveform(settings)
        val before = run(engine, settings, 2.0)
        val after = engine.step(0.025,
            settings.copy(start = 1.0, end = 0.0, squeezeOffset = 0.5), 0.5)
        assertTrue(abs(after.glidePosition - before.glidePosition) < 0.08)
        assertTrue(abs(after.squeezePosition - before.squeezePosition) < 0.12)
    }

    @Test fun everyEnvelopeContinuesThroughTheReversals() {
        for (shape in CowboyEnvelope.entries) {
            val settings = CowboySettings(speed = 0.25, envelope = shape,
                envelopeDepth = 1.0, squeezeStrength = 0.0)
            val engine = CowboyWaveform(settings)
            run(engine, settings, 20.0)
            repeat(160) {
                val f = engine.step(0.025, settings, 0.5)
                assertTrue("$shape must not insert silence", maxOf(f.ampA, f.ampB) > 0.1f)
            }
        }
    }

    @Test fun automaticVariationIsGradualAndStaysInRange() {
        val settings = CowboySettings(speed = 0.2, speedVariation = 0.9,
            variationPeriod = 2.0, speedTransition = 6.0)
        val engine = CowboyWaveform(settings, Random(17))
        var speed = engine.currentSpeed
        val observed = mutableSetOf<Int>()
        repeat(4000) {
            engine.step(0.025, settings, 0.5)
            assertTrue(abs(engine.currentSpeed - speed) < 0.005)
            assertTrue(engine.currentSpeed in 0.02..0.38)
            speed = engine.currentSpeed
            observed.add((speed * 100).toInt())
        }
        assertTrue(observed.size > 5)
    }

    @Test fun pauseResumeAndInvalidTimesRestartAttackWithoutAdvancingPhase() {
        val settings = CowboySettings()
        val engine = CowboyWaveform(settings)
        run(engine, settings, 3.0)
        for (dt in listOf(0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY)) {
            val before = engine.phase
            val f = engine.step(dt, settings, 0.5)
            assertEquals(0f, f.ampA, 0f)
            assertEquals(0f, f.ampB, 0f)
            assertEquals(before, engine.phase, 0.0)
            val next = engine.step(0.025, settings, 0.5)
            assertTrue(maxOf(next.ampA, next.ampB) < 0.05f)
        }
    }

    @Test fun stalledTickIsCapped() {
        val settings = CowboySettings(speed = 1.0)
        val engine = CowboyWaveform(settings)
        engine.step(10000.0, settings, 0.5)
        assertEquals(0.1, engine.phase, 1e-10)
    }

    @Test fun malformedSettingsFailQuietlyAndRecover() {
        val settings = CowboySettings(level = Double.NaN, glideStrength = Double.POSITIVE_INFINITY,
            squeezeStrength = Double.NaN, speed = Double.NaN, start = Double.NaN,
            end = Double.NEGATIVE_INFINITY, frequencyLow = Double.NaN,
            frequencyHigh = Double.POSITIVE_INFINITY, squeezeOffset = Double.NaN,
            squeezeFrequency = Double.NaN, envelopeDepth = Double.NaN, squeezeDepth = Double.NaN,
            speedTransition = Double.NaN, speedVariation = Double.NaN, variationPeriod = Double.NaN)
        val engine = CowboyWaveform(settings)
        val f = engine.step(0.025, settings, Double.NaN)
        assertEquals(0f, f.ampA, 0f)
        assertEquals(0f, f.ampB, 0f)
        val recovered = run(engine, CowboySettings(), 3.0)
        assertTrue(recovered.ampA + recovered.ampB > 0f)
    }

    @Test fun longRandomLiveEditsRemainFiniteAndInsideTheRequestedLevel() {
        val random = Random(42)
        val engine = CowboyWaveform(random = Random(43))
        var settings = CowboySettings()
        repeat(100000) { i ->
            if (i % 83 == 0) settings = settings.copy(
                start = random.nextDouble(), end = random.nextDouble(),
                speed = random.nextDouble(0.005, 3.0), level = random.nextDouble(),
                glideStrength = random.nextDouble(), squeezeStrength = random.nextDouble(),
                squeezeOffset = random.nextDouble(-0.5, 0.5),
                frequencyLow = random.nextDouble(), frequencyHigh = random.nextDouble(),
                squeezeFrequency = random.nextDouble(), envelope = CowboyEnvelope.entries.random(random),
                envelopeDepth = random.nextDouble(), squeezeDepth = random.nextDouble())
            val frame = engine.step(0.025, settings, random.nextDouble(0.1, 1.0))
            for (v in listOf(frame.ampA, frame.ampB, frame.freqA, frame.freqB)) {
                assertTrue(v.isFinite() && v in 0f..1f)
            }
            assertTrue(frame.ampA <= settings.level.toFloat() + 1e-6f)
            assertTrue(frame.ampB <= settings.level.toFloat() + 1e-6f)
            assertTrue(frame.glidePosition in -1e-10..1.0000000001)
            assertTrue(frame.squeezePosition in -1e-10..1.0000000001)
        }
    }

    @Test fun settingsRoundTripAndMissingFieldsUseDefaults() {
        val value = CowboySettings(speed = 0.012, squeezeOffset = -0.2, envelope = CowboyEnvelope.DIP)
        assertEquals(value, CowboySettingsAdapter.deserialise(CowboySettingsAdapter.serialise(value)))
        val old = CowboySettingsAdapter.deserialise("{\"speed\":0.02,\"futureOption\":42}")
        assertEquals(0.02, old.speed, 0.0)
        assertEquals(CowboySettings().squeezeStrength, old.squeezeStrength, 0.0)
    }

    @Test fun alternatingModeCanPresentEachFrequencyInsteadOfAlwaysAveraging() {
        val settings = CowboySettings(speed = 0.05, mix = CowboyMix.ALTERNATING,
            alternationRate = 2.0, squeezeStrength = 0.5, squeezeDepth = 0.0)
        val engine = CowboyWaveform(settings)
        run(engine, settings, 20.0)
        val squeeze = run(engine, settings, 0.25)
        assertEquals(settings.squeezeFrequency, squeeze.freqA.toDouble(), 1e-6)
        assertEquals(settings.squeezeFrequency, squeeze.freqB.toDouble(), 1e-6)
        val glide = run(engine, settings, 0.25)
        assertEquals(0.5 + 0.5 * glide.glidePosition, glide.freqA.toDouble(), 1e-6)
        assertEquals(0.48 + 0.52 * glide.glidePosition, glide.freqB.toDouble(), 1e-6)
    }

    @Test fun alternatingComponentsStayBoundedAndDoNotInsertTotalSilence() {
        val settings = CowboySettings(mix = CowboyMix.ALTERNATING, alternationRate = 8.0,
            squeezeStrength = 0.5, squeezeOffset = 0.5)
        val engine = CowboyWaveform(settings)
        run(engine, settings, 5.0)
        repeat(4000) {
            val f = engine.step(0.025, settings, 0.5)
            assertTrue(maxOf(f.ampA, f.ampB) > 0.01f)
            assertTrue(f.ampA in 0f..settings.level.toFloat())
            assertTrue(f.ampB in 0f..settings.level.toFloat())
        }
    }
}
