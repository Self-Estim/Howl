# Combined debug app

The combined branch is `codex/enhanced-activity-waveforms`. It includes the
existing optional Activity smoothing and the independently developed Cowboy
Activity. Cowboy's branch is `codex/cowboy-activity`, based on original app
snapshot `9a17d10`; it does not require smoothing or fork packaging changes.
The original smoothing contribution is also available at
`codex/smooth-activity-waveforms` (the original feature snapshot, with its
original Enhanced display/identifier). The later Smooth wording review is
separate pending work and is not part of the Cowboy contribution.

The combined app's launcher label is **Waveform**. This complies with the
original project's README stipulation that distributed forks use a distinct
name. Original Howl attribution and source package names are retained.

The Android installation package remains `com.example.howl.waveform`, so it
can coexist with official Howl and update the previous Howl Waveform fork
installation without moving its app data. Version code is **211**, version
name **2.1.1-waveform-cowboy**. The APK must use the same signing certificate
as the earlier fork build for Android to accept it as an update.

The locally built APK is `app/build/outputs/apk/debug/app-debug.apk`. A named
copy is kept in the ignored local tools folder as
`.waveform-tools/artifacts/Waveform-Cowboy-debug.apk`. APKs and tool/build logs
are not committed or published. The official upstream APK does not contain
Cowboy or this fork's smoothing option.

Open Activity and select **Cowboy**. Start with squeeze strength at zero to
compare the glide with Infinite Licks, then adjust the squeeze separately.
Texture controls include Blended/Alternating comparison modes. Relative offset
is not a calibrated physical distance. Wetness, squeezing, and separately
perceived travelling points require subjective device evaluation.

The combined Android debug build passed all **34 JVM tests** (18 Cowboy, 15
smoothing, and the existing example). Cowboy's standalone branch also passed
its 19 tests without the smoothing feature. Signature verification passed;
the built manifest identifies package `com.example.howl.waveform`, label
`Waveform`, version code 211. Cowboy Activity and waveform classes were also
checked inside the APK.

The named APK is 18,443,699 bytes with SHA-256:
`F5C340DA0B408AC7E5E8C568213F128D8DB2268C2F24EA0A518807801C2E2CC0`.

No physical Coyote, phone installation, or electrode test has been performed
by the agent. The external security-scanning tool is unavailable; no APK/source
is submitted to external scanning services.
