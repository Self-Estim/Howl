# Install Waveform on your phone and Control on your watch

This is the Windows setup guide for a Pixel Watch 4 already paired with a Galaxy phone.
You do not need Android Studio, a developer account, or programming experience. You will
use PowerShell for three short steps: pair, connect, and install. Other Wear OS watches may
use different menu labels. Apple Watch is not supported.

The pictures below are **illustrations of the screens**, not captured screenshots. Settings
can look different after an OS update. Illustrated addresses and codes are examples only.

## 1. Check you have both apps

There are **two APK files** (Android installation packages). Install one on each device.

| Device | File in the current build 213 package | Name in the device's app list |
| --- | --- | --- |
| Galaxy phone | `Waveform-Watch-213-debug.apk` | **Waveform** |
| Pixel Watch | `Control-Waveform-1-debug.apk` | **Control** |

Despite its filename, **Waveform-Watch-213-debug.apk goes on the phone**. The word Watch
means that this phone build supports the controller. The watch file is the one beginning
with **Control**. Do not rename files while following this edition of the guide.

The developer build filename `wear-debug.apk` refers to the same watch app before its
distribution copy is renamed. Use the named file supplied with your download, not a missing
file from a developer's build folder. You do not need to build anything yourself.

Use the matching pair from the same release. This Waveform pair uses application ID
`com.example.howl.waveform` and matching signing certificates. **Keep your existing phone
installation and its data:** install an update over it; do not uninstall it to fix an error.
The official Howl download is a different app and does not substitute for this phone APK.

## 2. Update the phone first

1. Copy **Waveform-Watch-213-debug.apk** to the phone's **Download** folder. One option is
   to connect the unlocked phone to the PC with a USB data cable, choose **File transfer**
   in the phone's USB notification, and copy the file using Windows File Explorer.
2. On the phone, open **My Files → Downloads**, then tap that APK.
3. If Android asks whether My Files may install apps, open the offered **Settings** page
   and enable **Allow from this source** for **My Files**. Return and tap **Install** or
   **Update**. This permission belongs to the app opening the file, not Waveform.
4. Wait for installation to finish, then open **Waveform**. Existing settings should remain.
   You can turn the My Files installation permission off again after installation.

If Samsung **Auto Blocker** prevents installation, read the message rather than repeatedly
tapping the APK. For a trusted APK you deliberately choose to install, Samsung documents
the setting under **Settings → Security and privacy → Auto Blocker**. If you temporarily
turn it off, restore it after installation. Do not disable Play Protect or a managed-device
policy to work around a different error. See [Samsung's installation guidance](https://www.samsung.com/us/support/troubleshoot/TSG10001913/)
and [Auto Blocker explanation](https://www.samsung.com/us/support/answer/ANS10003636/).

## 3. Prepare the computer

Put the two APKs in a convenient folder. In File Explorer, open that folder, click the
address bar, type `powershell`, and press Enter. Leave this window open for the following steps.
Administrator mode is not required.

You also need Google's **ADB** tool (Android Debug Bridge). Choose one option:

- **Already set up for this project:** locate `adb.exe` under
  `.waveform-tools\android-sdk\platform-tools` in the original Waveform project folder.
- **Another computer:** download **SDK Platform-Tools for Windows** from
  [Google's official page](https://developer.android.com/tools/releases/platform-tools).
  Right-click the downloaded ZIP, choose **Extract All**, and keep the extracted
  `platform-tools` folder.

Run this line, typing or pasting the full path to the actual `adb.exe` file at the prompt:

```powershell
$adb = (Read-Host 'Full path to adb.exe').Trim().Trim('"').Trim("'"); Test-Path -LiteralPath $adb
```

The command must print **True**. If it prints False, check that you extracted the ZIP and
selected the actual file, not a shortcut or the ZIP itself. You can drag the file from
Explorer into the terminal to enter its path.

Check the tool starts:

```powershell
& $adb version
```

It should print an Android Debug Bridge version. The `&` is part of each command; copy it too.
Run these commands on the computer, not on the phone or watch. A PC connected to your router
by Ethernet can work if it is on the same home network as the watch's Wi-Fi.

## 4. Enable debugging on the watch

1. Connect the watch to the same trusted home Wi-Fi network as the computer. On Pixel Watch,
   Wi-Fi settings are under **Settings → Connectivity → Wi-Fi**. Avoid an isolated guest network.
2. On the watch face, swipe down and tap the **Settings gear**.
3. Open **System → About → Versions → Build number**.
4. Tap **Build number seven times**, until the watch confirms developer options are enabled.
5. Return to the **main Settings list**, scroll to the bottom, and open **Developer options**.
6. Enable **ADB debugging**. Then open and enable **Wireless debugging** and allow your trusted
   network when asked. Keep the watch awake during installation.

![Illustrated Pixel Watch settings path, pairing screen and connection screen](images/watch-setup.png)

These are [Google's Pixel Watch developer menu instructions](https://developer.android.com/studio/debug/dev-options)
and [wireless pairing instructions](https://developer.android.com/training/wearables/get-started/debug-wifi).
This computer pairing is separate from the watch's existing phone pairing; keep the latter intact.

## 5. Pair the computer once

1. On the watch, open **Settings → Developer options → Wireless debugging → Pair new device**.
   Some versions call this **Pair device with pairing code**.
2. Keep that screen open. Find its **IP address and pairing port** and **six-digit pairing code**.
3. Copy this complete line into PowerShell:

   ```powershell
   $pairAddress = Read-Host 'Type the watch PAIRING address and port, then press Enter'; & $adb pair $pairAddress
   ```

4. At the first prompt, enter the watch's actual pairing address, including its colon and port,
   without quotes. For example, the shape is `192.168.1.50:37123`, but use your watch's values.
5. When ADB prints **Enter pairing code:**, enter the six-digit code and press Enter.
6. Wait for **Successfully paired to ...** before continuing.

If the watch changes its pairing code or port, use the new values. If PowerShell displays only
`>>`, it is waiting for an unfinished command, usually a missing quote. Press **Ctrl+C**, then
copy the complete command again. `>>` is **not** the pairing-code prompt.

## 6. Connect using the other port

1. Go **back one screen** on the watch to the main **Wireless debugging** page.
2. Find **Device addresses & Port** or **IP address & port**. Tap it if necessary to see all
   addresses. Prefer the numeric Wi-Fi IPv4 address. On some versions the main page initially
   displays a name ending in `.local` and **and 4 more**; the expanded list includes other addresses.
3. This page's **connection port usually differs from the pairing port**. Use the connection
   address here, not the address from Pair new device.
4. Run:

   ```powershell
   $watchAddress = Read-Host 'Type the watch CONNECTION address and port, then press Enter'; & $adb connect $watchAddress; & $adb devices -l
   ```

5. Look for **connected to ...** (or **already connected**) and an entry with status **device**.
   Do not continue if it says offline or unauthorized. If the connection fails, see troubleshooting.

![Illustrated PowerShell pairing and connection prompts, with different ports](images/watch-terminal.png)

The variables above hold your actual addresses. **Never type `WATCH_IP:DEBUG_PORT`, angle
brackets, `PS C:\...>`, or `>>` as part of a command.** Those are placeholders or terminal prompts,
not a device address. The commands here ask you for the values instead.

## 7. Install the watch app

Copy this whole block into the same PowerShell window. At the prompt, you can drag
**Control-Waveform-1-debug.apk** from File Explorer into the window to enter its full path.
Press Enter after the path. The command accepts a path with or without surrounding quotes.

```powershell
& {
    $watchApk = (Read-Host 'Full path to Control-Waveform-1-debug.apk').Trim().Trim('"').Trim("'")
    if (Test-Path -LiteralPath $watchApk) {
        & $adb -s $watchAddress install -r $watchApk
    } else {
        Write-Host 'File not found. Check the APK path and repeat this step.'
    }
}
```

Wait for **Success**. The `-s` selects the watch explicitly, so the phone is not accidentally
selected if it also appears in the device list. `-r` updates an existing installation.
On the watch, press the crown to open the app list and find **Control**.

## 8. Allow watch control inside Waveform

On the **phone, inside Waveform**, rather than the Android Settings app:

1. Find the tab row **Player / Generator / Activity / Manual / Settings**. Swipe the row left
   if **Settings** is off-screen, then tap **Settings**.
2. In the second row of settings tabs, tap **Remote access**. This row also scrolls sideways.
3. Turn on **Allow paired watch control**. It is off on a fresh installation.
4. Leave the separate **Allow remote access** switch off unless you separately use the network API.
   You do not need an API key for the watch.
5. **Show app and activity names on watch** is optional. Leaving it off keeps the watch UI generic.

![Illustrated Waveform Settings tab and Remote access switches](images/watch-phone-settings.png)

If **Allow paired watch control** is missing, the phone has not been updated to a build with
watch support. Return to step 2 and install the **phone** APK. Updating only the watch is insufficient.

## 9. Make the first connection

1. Keep Waveform open on the phone and choose the source/activity you want to use there.
2. Open **Control** on the watch. Wait for current A/B values and enabled controls.
3. Check that the watch's displayed values follow changes made on the phone. Then try individual
   adjustments, the chain link, Mute and Stop as appropriate to your normal setup.
4. **Activity selection is not included in this version.** Select the activity on the phone;
   the watch adjusts that source. Enabling activity names displays a name, not a selector.

For **Play** while the phone app is closed or the phone is locked, open Waveform's
**Settings → Remote access → Phone battery settings**. That button opens Android's app information
page; on Galaxy, choose **Battery → Unrestricted** if available. Without the exemption, background
Play asks you to open the phone. You can finish the first connection with the phone open before
changing this optional setting. Stop, Mute and power adjustment do not require this exemption.

When finished installing, turn **Wireless debugging** off on the watch. You may turn **ADB debugging**
off too. Normal control does not need the computer, ADB, or the installation Wi-Fi network.
Leave the normal phone/watch pairing and **Allow paired watch control** enabled.

The controller uses Wear OS Data Layer and Google Play services. It can use an **end-to-end encrypted
Google relay**, so it is not strictly local. There is no extra phone companion, API server, account
registration or paid cloud service to configure. Losing the watch connection leaves phone playback
running; wait for fresh feedback after reconnecting. Failed power increases are not queued for replay.

## If something goes wrong

| What you see | What to do |
| --- | --- |
| PowerShell shows `>>` | Press Ctrl+C; copy the complete command, including closing quotes. |
| `unknown host service 'DEBUG_PORT:features'` | A placeholder was copied. Repeat step 6 with the real connection address and port. |
| Pairing fails or waits | Keep Pair new device open; check the current pairing port/code, same Wi-Fi and guest-network isolation. Ctrl+C cancels a waiting command. |
| Paired, but connect fails | Return to the main Wireless debugging page; use its connection port. Toggling debugging can change it. Pairing is not itself a connection. |
| Only a `.local` device name is visible | Tap Device addresses & Port to find the numeric address; use it with the same displayed connection port. |
| ADB is not found | Set `$adb` again in this PowerShell window; verify `Test-Path -LiteralPath $adb` returns True. |
| APK file not found | Check the actual file and folder in Explorer. Use the Control APK for the watch. |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | Stop: this is a signing mismatch. Ask for a correctly signed update; do not uninstall the phone app or replace its key. |
| `INSTALL_FAILED_VERSION_DOWNGRADE` | Stop: check device and release. Do not force a downgrade or uninstall to bypass it. |
| Phone installation is blocked | Check the exact Android message and step 2. Share the message if unsure; preserve the existing app and data. |
| Control says phone unavailable, connecting, or disabled | Open updated Waveform, check Allow paired watch control, and confirm the ordinary Pixel Watch phone connection is healthy. Reopen Control. |
| Play asks you to open the phone | Open Waveform, or configure the optional unrestricted battery setting in step 9. |
| Stale feedback / Delivery unconfirmed | Check the phone and normal watch connection. Do not keep tapping increases; wait for fresh values. |

For a Windows firewall prompt, verify that it identifies the **adb.exe you selected**. Only allow
access on a trusted **Private** network if needed; do not enable Public access. If pairing/connect
still fails, record the exact error before changing firewall settings.

## Next-release packaging checklist (for the maintainer)

Before delivering another version:

- Supply both tested APKs together with an obvious **PHONE / WATCH** file mapping, this guide
  and its `images` folder. Prefer filenames containing Phone and Watch respectively; update the
  table and installation prompt here to match the actual delivered files, rather than assuming
  Gradle's output names. This edition documents build 213; do not silently present it as a newer build.
- Verify matching app IDs and signing certificates, phone signing continuity, version codes and
  checksums. An independent upstream contribution must retain its own build instructions.
- Walk through this guide from a fresh PowerShell window, including file transfer, both installation
  targets, pairing vs connection ports, enabled phone preference, first launch and cleanup.
- Check menu labels on the target OS versions. Replace or revise the labelled illustrations when
  screens change; do not present mockups as captured screenshots.
- Include optional background Play, no-watch users, existing-installation updates, and troubleshooting.
  Do not require Android Studio, developer jargon, API credentials, or a build from source.
