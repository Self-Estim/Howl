# Combined debug app

The combined branch is `codex/enhanced-activity-waveforms`. It includes the
existing optional Activity smoothing and the independently developed Cowboy
Activity. Cowboy's branch is `codex/cowboy-activity`, based on original app
snapshot `9a17d10`; it does not require smoothing or fork packaging changes.
The original smoothing contribution is also available at
`codex/smooth-activity-waveforms`, now including the Classic / Smooth wording
correction. The saved `ENHANCED` enum name remains compatible. Cowboy's
contribution does not depend on that feature.

The combined app's launcher label is **Waveform**. This complies with the
original project's README stipulation that distributed forks use a distinct
name. Original Howl attribution and source package names are retained.

The Android installation package remains `com.example.howl.waveform`, so it
can coexist with official Howl and update the previous Howl Waveform fork
installation without moving its app data. Version code is **212**, version
name **2.1.1-waveform-cowboy.2**. The APK must use the same signing certificate
as the earlier fork build for Android to accept it as an update.

The locally built APK is `app/build/outputs/apk/debug/app-debug.apk`. A named
copy is kept in the ignored local tools folder as
`.waveform-tools/artifacts/Waveform-Cowboy-212-debug.apk`, with another named
copy in the regular APK output folder. APKs and tool/build logs
are not committed or published. The official upstream APK does not contain
Cowboy or this fork's smoothing option.

Open Activity and select **Cowboy**, **Blended**, and **Consistent** for the next
comparison. Start with Tightness strength at zero to compare the glide with
Infinite Licks, then adjust Tightness separately.
Texture controls include Blended/Alternating comparison modes. Relative offset
is not a calibrated physical distance. Wetness, tightness, and separately
perceived travelling points require subjective device evaluation.

## Revision 2 changes

Tightness replaces the former component name throughout Cowboy's controls.
Its old JSON keys still load. The extended dial can give Tightness a 4:1
contribution relative to Glide at their maximums, versus equal shares before.
Old values are preserved: the old maximum appears at 25% on the extended dial.
The overall normalized amplitude ceiling and device power limits are unchanged.
The changed mixture can nevertheless feel different in strength.

The path now has near-constant-speed strokes and short, adjustable rounded
turns. It explicitly goes out and returns without restarting from the first
end. A live preview shows intended positions and direction, not measured
perception. Tightness retains a sustained base through reversals. In-app
envelope descriptions explain why Ramp may obscure the return and Alternating
may feel pulsed. Tests include both directions at 1.1 seconds per stroke.

## Build 212 verification

The combined debug build passed **43 JVM tests**: 25 Cowboy, 16 waveform
conditioning/label-compatibility, one combined Cowboy/Smooth regression, and
the existing example. Cowboy's independent branch passed its 26 tests without
the smoothing feature. The combined regression checks both travel directions
through Smooth processing at 1.1 seconds per stroke and at slow speed.

The APK manifest identifies package `com.example.howl.waveform`, label
`Waveform`, and version code 212. Signature verification passed with the same
certificate as build 211. Cowboy, direction-preview, and waveform-mode classes
were checked inside the APK. The versioned copy is **18,460,091 bytes** with
SHA-256:
`34B325A27BEDC9B5D6B5A26EE278BDEEF4C6489743A76C5B2A4EC84F20434B6F`.

Named version 212 copies are present in both the regular APK output directory
and the ignored artifacts folder. The unversioned named copies now point to
212 too; a copy of build 211 is preserved in the ignored artifacts folder.

## Previous build 211 verification

The previous combined Android debug build passed all **34 JVM tests** (18 Cowboy, 15
smoothing, and the existing example). Cowboy's standalone branch also passed
its 19 tests without the smoothing feature. Signature verification passed;
the built manifest identifies package `com.example.howl.waveform`, label
`Waveform`, version code 211. Cowboy Activity and waveform classes were also
checked inside the APK.

The prior build 211 APK is 18,443,699 bytes with SHA-256:
`F5C340DA0B408AC7E5E8C568213F128D8DB2268C2F24EA0A518807801C2E2CC0`.

No physical Coyote, phone installation, or electrode test has been performed
by the agent. The external security-scanning tool is unavailable; no APK/source
is submitted to external scanning services.
