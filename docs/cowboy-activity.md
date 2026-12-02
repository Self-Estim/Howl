# Cowboy Activity prototype

Cowboy is an experimental Activity based on the channel panning in Infinite
Licks, especially its manual mode with start/end at their extremes. The aim is
continuous travel with a glide component and an offset pressure-like component.
Wetness, tightness, and two separately perceived points are targets for user
evaluation, not established effects of these settings.

## Controls

Choose **Activity > Cowboy**. Manual controls are always available and update
during playback. They are saved across activity changes and app restarts.
Cowboy does not alter device power levels, power limits, frequency balance,
calibration, or Bluetooth packet timing.
It stays out of random selection until explicitly enabled with **Available for
random select**, including on installations with an older saved exclusion list.

- **Start / end point:** relative positions between the channel A and B ends,
  defaulting to the full span. Reversing the endpoints reverses the path.
- **Average speed:** 0.005–3 round trips per simulation second, default 0.05.
  A round trip includes both strokes. At the minimum, each stroke takes 100
  seconds. The scale is logarithmic so slow settings are easy to select.
  The app's global playback speed also affects this timing.
- **Speed transition:** approximately the time to complete 95% of a speed
  change (0.5–30 seconds, default 6). Phase is preserved during edits.
- **Turnaround rounding:** short rounded acceleration/deceleration near each
  end, default 0.12 seconds per end (0.02–1 second). At high speeds it is
  limited to a quarter of the stroke duration. Most of each stroke travels
  at a steady speed; the turn duration no longer grows with a slow stroke.
- **Travel preview:** intended Glide and Tightness positions, direction toward
  A/B, and current seconds per stroke. It follows both outbound and return
  strokes and preserves its position on pause/resume. It does not measure
  perceived location or electrical output.
- **Overall level:** caps each generated channel's normalized amplitude;
  default 65%. This is not a percentage of physical current or perceived force.
- **Glide / tightness strength:** relative contributions to a bounded blend.
  Set either to zero to evaluate the other component alone.
  Increasing one can reduce the relative prominence of the other.
  The extended Tightness dial allows a 4:1 contribution relative to Glide at
  their respective maximums; the first version stopped at equal shares.
  Existing saved contributions are preserved, so an old Tightness maximum
  appears at 25% on the extended dial. Overall level and device power ceilings
  do not increase. A different blend may still feel different in strength.
- **Tightness offset:** signed fraction of the full A–B span, up to 50% in
  either direction. Positive is toward B, negative toward A. This is not an
  inch/centimetre measurement and does not automatically flip at reversals.
  With both components present, the shared path shortens to keep both in
  range. They retain the same velocity and separation without one being
  clipped or held at an endpoint. Disabling either component removes the
  offset so the remaining component can use the full selected travel.
- **Texture controls:** Consistent, Lick, Dip, Ramp, or Flicks envelope;
  envelope depth; glide frequencies at the A/B ends; tightness frequency;
  and tightness build/release depth. Frequencies are normalized positions in
  the configured output range, not Hz. Envelope names resemble Infinite Licks
  but these versions are continuous on the return and do not insert silence.
- **Speed variation:** defaults to 0 (manual speed). When enabled, new targets
  are chosen at the selected interval around the average, within the chosen
  percentage and speed limits. Changes use the same gradual transition.
- **Component mixing** (under Texture): Blended is the default. Alternating
  crossfades between the components with a rounded complementary envelope,
  0.5–8 glide/tightness pairs per simulation second, default 2. At the ends of
  that crossfade, one texture's frequency is presented without averaging it
  with the other. This is a comparison option for separation, not proof of
  simultaneous independent sensations. It may feel more pulsed. Both virtual
  positions keep moving together; neither stroke is paused by the alternation.

The travel now has near-constant-speed strokes with short rounded reversals.
The first version's full-stroke cosine slowed through a broad arc near the
endpoints, which could feel like a pause. There is no hold interval, random
timing jitter, or unidirectional jump back to the start. Texture options are
folded away to keep the main controls usable on a phone.

| Glide envelope | Strength pattern |
| --- | --- |
| Consistent | Constant on both strokes |
| Lick | Builds in the middle, gentler near the ends |
| Dip | Gentler in the middle |
| Ramp | Builds toward the end point, fades on the return |
| Flicks | Three peaks along each stroke |

Envelope depth scales these changes. For evaluating uninterrupted movement,
use Blended and Consistent first. Alternating introduces repeated handovers
between components and can feel pulsed. The path keeps reversing in either
mixing mode, but amplitude variation can make a return harder to perceive.
Tightness build/release modulation retains at least a 60% envelope base through
the reversals, even at maximum depth, instead of falling to zero.

## Signal and perceptual limits

At zero tightness strength, default frequency range, and a Consistent envelope,
the glide uses Infinite Licks' amplitude panning curve and frequency mapping:
`A = (1-position)^curve`, `B = position^curve`, with the existing positional
calibration curve; frequencies are `0.5+0.5*position` and `0.48+0.52*position`.
Cowboy deliberately uses continuous bidirectional motion and omits the random
phrase changes and jitter of Infinite Licks.

With tightness enabled, two virtual positions follow a shared path. Each produces
channel weights using the same calibration curve. Their contributions are
normalized by at least their total configured strength; they are never simply
added at full output. Each channel receives an amplitude-weighted blend of the
two frequency targets, because the device accepts only one amplitude/frequency
pair per channel per sample. This does not create two independently addressable
physical sources. It may produce one broadened or shifted sensation rather than
two points. A lower tightness frequency is an adjustable initial hypothesis, not
a validated recipe for pressure or muscle contraction.
Alternating mode varies the layer weights before this same bounded mix. The
combined app's optional smoothing can soften/attenuate this variation too.

Changes to positions, offsets, frequencies, envelope selection, and upward
levels blend over time. Level and component-strength reductions are immediate.
Playback start/resume (zero elapsed time from PlayerService) begins a gradual
level attack without resetting stroke position. Invalid elapsed time silences
the frame; stalls advance at most 100 ms. Parameters and output are finite and
bounded. These numerical properties do not establish physical safety or equal
perceived intensity: subsequent output calibration, frequency mapping, and the
electrode setup still affect the delivered sensation.

The user-facing component name is Tightness. The original JSON keys
`squeezeStrength`, `squeezeOffset`, `squeezeFrequency`, and `squeezeDepth` are
retained as serialization names so the first APK's saved settings still load.
No physical distance or force calibration is implied by the new name.

## Contribution layout and evaluation

`codex/cowboy-activity` starts at upstream snapshot `9a17d10`. It contains the
new engine, Activity controls, preference, selector entry, tests, and this
document. It does not require the separate Smooth change, installation identity,
or a new shared Activity framework. The combined testing branch merges it with
the existing smoothing and separate app identity. An upstream pull request can
therefore propose Cowboy alone.

First compare glide alone with the familiar Infinite Licks manual setup. Then
adjust tightness strength and offset separately. Useful observations are whether
travel remains continuous, whether the components feel separate or fused, where
each endpoint is perceived, and whether a texture becomes abrasive. No device
connection, electrical output measurement, or subjective hardware test is part
of the automated verification. The prototype does not claim X-Toys equivalence.

JVM tests cover the original panning/frequency reference, slow timing, rounded
reversals, paired-position velocity/separation, live edits, speed transitions,
all envelopes, optional variation, startup/resume, malformed values, stalls,
saved-setting compatibility, and 100,000 deterministic live-edit samples.
