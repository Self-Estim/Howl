package com.example.howl

import org.junit.Assert.assertTrue
import org.junit.Test

/** Combined-app regression: Cowboy's return must survive optional Activity smoothing. */
class CowboySmoothIntegrationTest {
    @Test fun smoothOutputKeepsBothTravelDirectionsWithoutSilentReversals() {
        for (speed in listOf(0.05, 1.0 / 2.2)) {
            val settings = CowboySettings(speed = speed, tightnessStrength = 0.0)
            val engine = CowboyWaveform(settings)
            val conditioner = ActivityWaveformConditioner()
            var previousPosition = 0.0
            var forwardSamples = 0
            var returnSamples = 0
            repeat(2000) { index ->
                val frame = engine.step(0.025, settings, 0.5)
                val pulse = conditioner.process(Pulse(
                    ampA = frame.ampA, ampB = frame.ampB, freqA = frame.freqA, freqB = frame.freqB
                ), 0.025)
                assertTrue(pulse.ampA.isFinite() && pulse.ampB.isFinite())
                assertTrue(pulse.ampA <= settings.level && pulse.ampB <= settings.level)
                val a = pulse.ampA.toDouble()
                val b = pulse.ampB.toDouble()
                val position = if (a * a + b * b > 0.0) b * b / (a * a + b * b) else 0.0
                if (index > 80) {
                    assertTrue("No reversal should insert silence", maxOf(a, b) > 0.35)
                    when (engine.phase) {
                        in 0.05..0.45 -> {
                            assertTrue(position >= previousPosition - 1e-6)
                            forwardSamples++
                        }
                        in 0.55..0.95 -> {
                            assertTrue(position <= previousPosition + 1e-6)
                            returnSamples++
                        }
                    }
                }
                previousPosition = position
            }
            assertTrue(forwardSamples > 0 && returnSamples > 0)
        }
    }
}
