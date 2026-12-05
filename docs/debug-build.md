# Debug app builds

## Watch controller validation build 213

The isolated validation branch is `codex/wear-controller-waveform`, based on combined
baseline `ec85b8c`. The shared `codex/enhanced-activity-waveforms` branch remains at
build 212. The independent contribution branch is `codex/wear-controller`, based on
original snapshot `9a17d10`, without Smooth, Cowboy, or fork packaging changes.

The phone app remains **Waveform**, package `com.example.howl.waveform`, version code
**213**, version name **2.1.1-waveform-watch.1**. The watch launcher is **Control**,
version code **1**, version name **0.1.0**, with the same application ID and signing
certificate as the phone. The validation branch sets `controllerApplicationId` in
`gradle.properties`; the upstream contribution defaults to `com.example.howl`.

Build both artifacts with the original signing environment. Named copies are kept
under the ignored `.waveform-tools/artifacts/` directory as
`Waveform-Watch-213-debug.apk` and `Control-Waveform-1-debug.apk`. Do not install the
upstream-compatible phone APK as a Waveform update. APKs, SDK files, screenshots,
and tool logs are not committed or published.

The updated combined JVM suite passes **83 tests**: the previous 43, eight phone
watch-control tests, and 32 shared contract/client tests. Both apps build and watch
lint passes. All six watch UI tests passed on a Wear OS 5 (API 34) small round emulator at 192dp, including 1.3x fonts and an explicit three-digit overflow check.
Both app signatures verify with the same certificate as build 212:
`7592e9e06e0de6a698ac82a658097909cae1458d03ba252308128d645af3cf56` (SHA-256).

Start with the **[illustrated installation guide](watch-installation.md)** for the exact delivered
filenames, watch menus, pairing/connect commands, and the phone's watch-control switch.
See [watch controls and device checks](watch-controller.md) and the
[reusable interface](controller-interface.md). Enable **Allow paired watch control**
on the phone. For Play while the phone app is closed/locked, Android 12+ requires
unrestricted battery use; otherwise the watch asks you to open the phone. No paid
Google developer account or Cloud project is needed for ADB installation.

The user reports successful installation and basic watch control on Pixel Watch 4 / Galaxy S23
Ultra. The full physical acceptance checklist and output-device verification remain pending.
The external Aikido scanner is unavailable; no source has been sent for external scanning.

## Artifact checksums (watch build 213)

- **Waveform-Watch-213-debug.apk**: 19256759 bytes; SHA-256 `3B5804D525E1C57056F21FAA2AF62978C818E984D109AB13C50566BD75493EE2`.
- **Control-Waveform-1-debug.apk**: 31309963 bytes; SHA-256 `CA62596598EFC1FBFF2FD6BEC4F90DB3F26A20AD8478567947B0AA49A75EFF25`.

## Historical combined build 212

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
