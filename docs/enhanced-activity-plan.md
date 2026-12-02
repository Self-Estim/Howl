# Smooth Activity waveform implementation

Target: Coyote 3, on contribution branch `codex/enhanced-activity-waveforms`.

## Evidence and scope

The supplied research document is background material, not a specification or
instructions to replace this Android application with Python. Its explanation of
X-Toys' internal DSP, cubic interpolation, gain management, and BLE scheduling is
speculative. No source code or packet captures establishing those claims were
provided. Smooth must be described as an experimental Howl implementation,
not a reproduction of X-Toys or a verified improvement in perceived quality.

Howl already generates pulses at 40 Hz in `PlayerService`, using a monotonic
deadline and an overrun guard. `BaseOutput` batches four pulses for Coyote 3.
`BluetoothHandler` serializes GATT operations and drops streaming writes when
busy. `CyclicalWave` already supports Hermite interpolation. Frequency-dependent
amplitude calibration and the Coyote's BF balance settings already exist.

The manufacturer's current [V3 protocol](https://github.com/dungeonlab-open/dglab-bluetooth-protocol/blob/main/coyote/v3/README.md)
specifies one 20-byte B0 packet per **100 ms**, containing four **25 ms** samples
per channel. It does not prescribe sending a B0 packet every 25 ms. Hardware
frequency/intensity balance settings persist; this feature must not change them
automatically. [X-Toys' public guide](https://guide.xtoys.app/getting-started/using-patterns.html)
describes patterns but does not establish the DSP claims in the research paper.

## First implementation

1. Add a saved Classic / Smooth selector to Activity, defaulting to Classic.
2. Apply bounded, causal transition conditioning to Activity's normalized pulse
   envelope and frequency. Smooth upward amplitude transitions, allow immediate
   reductions and silence, and keep channels independent. Use elapsed simulation
   time so playback speed changes remain meaningful. Do not introduce spline
   overshoot, look-ahead, amplification, or a different BLE packet cadence.
3. Reset conditioning when activities, mode, or playback sessions change. Bypass
   calibration activities so calibration remains repeatable. Explain the
   experimental behavior in the interface and project documentation.
4. Verify Classic identity, numerical bounds, immediate silence/reductions,
   independent channels, reset behavior, different time steps, invalid values,
   and long-running generated sequences with deterministic JVM tests.
5. Build an APK and run Android unit tests using an isolated local toolchain.
   Review the final diff and commit author/committer identities before pushing
   only this contribution branch through origin's dedicated SSH configuration.

## Follow-up evidence

The user's X-Toys public reference patterns are: Penelope, Lilith's Punishment,
On the Edge of the World, Estim pleasure pattern, wowstereohmmm.freightgod69,
Kiss of Venus (Extended), Path to Nirvana, and Algea. These are comparison targets,
not bundled assets. Their public metadata was inspected in an isolated browser
session with the user's authorization to accept X-Toys' notices. All eight are
listed as **Audio**, with two E-Stim channels, in the
[public library](https://xtoys.app/patterns):

| Reference | Listed duration |
| --- | --- |
| Penelope | 51m 28s |
| Lilith's Punishment | 25m |
| On the edge of the world | 36m 54s |
| Estim pleasure pattern | 32m 21s |
| wowstereohmmm.freightgod69 | 4m 15s |
| Kiss of Venus (Extended) | 1h 2m 13s |
| 01 Path to Nirvana | 12m 48s |
| Algea | 59m 26s |

These are the matching titles, excluding similarly named variants such as
Penelope Reloaded. Search the public library by title. No account was used,
no patterns were saved, and no audio content was copied into the repository.

X-Toys' [pattern guide](https://guide.xtoys.app/getting-started/using-patterns.html)
explains that Audio patterns use source audio on audio outputs and a simplified
interpretation on other devices. This does **not** specify its Coyote conversion
algorithm. The evidence changes the next implementation priority: inspect
audio-to-pulse translation and source content, rather than assume smoothing
alone will reproduce the user's preferred experience.

## Next implementation phase

1. Establish a matched reference: an authorized source-audio file and the
   corresponding X-Toys Coyote settings or a sanitized BLE capture. Compare the
   same passage on the same hardware. The titles/metadata alone do not determine
   the transmitted frequencies, amplitudes, or BF balance parameters.
2. Benchmark the existing `python/hwl.py` audio converter and HWL playback path.
   That converter already uses Aubio pitch detection (`yinfft` by default), a
   4096-sample analysis window at 40960 Hz, 128-sample hops, 40 Hz binning, and
   file-wide amplitude/frequency normalization. These are real implementation
   differences to measure against the reference, rather than invent a new
   multimedia framework.
3. Use synthetic stereo tones, frequency sweeps, amplitude steps, silence, and
   short bursts to measure pitch tracking, envelope preservation, analysis delay,
   normalization, and channel separation. Check high/low frequency mapping and
   balance settings independently from Bluetooth delivery timing.
4. Implement a separate Enhanced audio conversion option only after those
   measurements identify useful changes. Reuse HWL initially to avoid coupling
   audio decoding, device transport, and the Activity simulation in one change.
5. For Activity, retain the selector as the comparison seam, then evaluate
   texture/envelope changes against the measured reference traits. The current
   conditioning prototype is a bounded first experiment, not the final matching
   engine. Exact content reproduction and subjective quality remain unverified.

Exact X-Toys matching requires a named pattern and settings or a controlled BLE
capture. Compare equal power, frequency range, balance parameters, and electrode
setup, changing only one variable per trial. Record B0/BF bytes and timestamps;
check amplitude envelopes, frequency trajectories, sample timing, packet loss,
and stop/reconnect behavior. Strip device addresses and other personal data from
captures before sharing them. Hardware feel, radio timing, screen-off behavior,
and reconnect behavior cannot be validated from JVM tests.

The multimedia/AI, video player, packet-catalog, and Python application proposals
in the research document are separate future projects outside this first change.

## Build environment

Initial inspection found no available Java executable or Android SDK. Toolchain
downloads belong in the ignored `.waveform-tools` directory; do not modify global
PATH, global Git settings, SSH configuration, or credentials. The user authorized
project-local toolchain provisioning and Android SDK license acceptance. Preserve
the repository's existing
Gradle and dependency versions unless a verified compatibility issue requires a
separately documented change.

## Prototype behavior

The selector is saved as `activity_waveform_mode` using the existing preferences
database. Classic returns the original pulse unchanged. Smooth uses causal
exponential conditioning with a 50 ms amplitude attack time constant and a 35 ms
frequency time constant; a step approaches 95% in approximately three time
constants. Falling amplitude and silence pass through immediately. A channel
retunes while silent before its next attack. Channels are processed independently.
These are initial engineering choices to evaluate, not measured X-Toys settings.

Conditioning occurs in Activity before channel swapping, output tweaks,
calibration, frequency mapping, and existing Coyote power limits. Thus it affects
all outputs playing Activity, including Activity recordings. It does not affect
Player files, Generator, Manual, or any of the three calibration activities.
Selecting a method during Activity playback pauses it; press Play to compare.
New playback sessions, activity replacements/restarts, and mode changes reset
the conditioning state. The BLE implementation and BF settings are unchanged.

There is no claim of exact X-Toys parity, improved radio stability, or proven
subjective quality. Hardware comparison remains necessary before promoting
Smooth to a default or extending it to file playback.

## Verification

The debug APK build and all 16 JVM tests passed (15 new waveform tests and the
existing example test). The new tests include 100,000 deterministic randomized
pulses, exact Classic passthrough, calibration bypass, channel isolation,
immediate silence and reductions, elapsed-time consistency, reset behavior,
invalid input recovery, and numerical bounds. A final offline build also passed.
No dependency versions or Bluetooth code were changed. Existing compiler and
Gradle deprecation warnings remain outside this feature's scope.

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk` and is
not committed. No connected-device, emulator UI, or physical waveform comparison
has been performed. In particular, passing these tests does not establish a
subjective improvement over Classic or equivalence to the named X-Toys patterns.

## Independent installation

Fork builds use application ID `com.example.howl.waveform`, launcher name
**Howl Waveform**, and version name `2.1.1-waveform`. This allows installation
alongside official Howl (`com.example.howl`) without replacing it or uninstalling
it. The source namespace remains `com.example.howl`; manifest component class
names must still resolve to the existing source classes. Playback notifications
use the app-name resource so the two apps are distinguishable while playing.

The fork has its own app-data sandbox, settings database, runtime permissions,
and file-access grants. It starts with independent defaults; settings are not
automatically copied from official Howl or from an earlier same-ID test APK.
Switching between apps requires disconnecting the Coyote from the first app.
No waveform, power-limit, or Bluetooth behavior changes accompany this packaging
change. The APK package ID, launcher label, and launch activity are checked in
the built artifact before delivery.

To repeat the build with the provisioned local tools from the repository root:

```powershell
$env:JAVA_HOME = (Get-ChildItem .waveform-tools/java -Directory | Select-Object -First 1).FullName
$env:GRADLE_USER_HOME = Join-Path (Get-Location) '.waveform-tools/gradle-home'
$env:ANDROID_HOME = Join-Path (Get-Location) '.waveform-tools/android-sdk'
$env:ANDROID_USER_HOME = Join-Path (Get-Location) '.waveform-tools/android-user'
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --offline --max-workers=2
```

The user-facing name is Smooth. The saved enum identifier ENHANCED is retained so existing selections continue to load; signal processing is unchanged.
