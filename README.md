<p align="center">
  <img src="images/wishifiles1.svg" alt="Wishi Files icon" width="96">
</p>

<h1 align="center">Wishi Files</h1>

<p align="center">
  <img src="images/store/banner-1-every-file.png" alt="Every file: the photo viewer, music player, file selection and storage screens" width="100%">
</p>

<br>

<p align="center">
  Browse storage, send files to and from any phone over your home Wi-Fi,<br>
  and inspect APKs before you install them.
</p>

<br>

<p align="center">
  <a href="https://github.com/wishissue/WishiFiles/releases"><img src="images/readme/btn-download.svg" height="48" alt="Download the APK"></a>
  &nbsp;&nbsp;
  <a href="https://wishissue.github.io/wishy-apps/donate.html"><img src="images/readme/btn-support.svg" height="48" alt="Support Wishi Files"></a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-6%2B%20%7C%20Android%20TV-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 6+ and Android TV">
  <img src="https://img.shields.io/badge/Made%20with-Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Made with Java">
  <img src="https://img.shields.io/badge/License-GPL--3.0-A8330F?style=flat-square" alt="GPL-3.0 license">
</p>

<p align="center">
  <sub>
    <a href="#screenshots">Screenshots</a> &nbsp;·&nbsp;
    <a href="#what-it-does">What it does</a> &nbsp;·&nbsp;
    <a href="#install">Install</a> &nbsp;·&nbsp;
    <a href="#build-from-source">Build</a> &nbsp;·&nbsp;
    <a href="#privacy-and-security">Privacy</a> &nbsp;·&nbsp;
    <a href="https://github.com/wishissue/WishiFiles/issues">Report a bug</a>
  </sub>
</p>

<br>

## Screenshots

<p align="center">
  <img src="images/store/banner-2-send-anything.png" alt="Send it over: the transfer screen with its QR code, the web page it serves, and received files" width="100%">
</p>

<p align="center">
  <img src="images/store/banner-3-install-safely.png" alt="Install safely: the list of app files, compatibility checks, blocked installs and success" width="100%">
</p>

<p align="center">
  <img src="images/store/banner-4-truly-yours.png" alt="Truly yours: the theme picker, the home screen in other themes, and privacy settings" width="100%">
</p>

<p align="center"><sub>App screens are mockups with sample data. The web page in the second banner is a browser capture.</sub></p>

<br>

## What it does

<table>
  <tr>
    <td width="25%" align="center" valign="top">
      <img src="images/readme/tile-files.svg" width="64" height="64" alt=""><br>
      <b>Browse</b><br>
      <sub>Storage, USB drives and the folders you use most, built for a D-pad and for touch.</sub>
    </td>
    <td width="25%" align="center" valign="top">
      <img src="images/readme/tile-transfer.svg" width="64" height="64" alt=""><br>
      <b>Transfer</b><br>
      <sub>Phone to TV with a QR code. No app on the other device.</sub>
    </td>
    <td width="25%" align="center" valign="top">
      <img src="images/readme/tile-install.svg" width="64" height="64" alt=""><br>
      <b>Install</b><br>
      <sub>Inspect APK, APKS, XAPK and APKM files before they go on your TV.</sub>
    </td>
    <td width="25%" align="center" valign="top">
      <img src="images/readme/tile-private.svg" width="64" height="64" alt=""><br>
      <b>Stay private</b><br>
      <sub>No Google services, no telemetry, nothing leaves your network.</sub>
    </td>
  </tr>
</table>

### Why Wishi Files?

Most TV file managers are heavy, ad-supported or awkward with a remote, and moving a file from your phone to a TV is still harder than it should be. Wishi Files keeps it small and clear.

| Good to know | In practice |
| --- | --- |
| **Made for the remote** | Every screen works with a D-pad and with touch, and the layout scales from a phone to a 4K TV. |
| **Folders you can read at a glance** | The folders you use most are the biggest and sit highest, like quick settings. An empty folder looks hollow, a full one shows papers peeking out. |
| **Phone to TV with a QR code** | Scan it, pick files in any browser, done. No app on the other device. |
| **Private** | No Google services, no telemetry, nothing leaves your network. |
| **Tiny and open source** | The whole app is under 250 KB, built with plain Android views. No AndroidX, no libraries. |

<details>
<summary><b>Files</b></summary>
<br>

- Internal storage and USB drives, plus Downloads, Pictures, Movies, Music, Documents and Received shortcuts
- Folder tiles ranked by priority: how full a folder is, how often and how recently you open it. Empty folders are small and last
- Folders swing open as you enter them, with a zoom transition; Back zooms out
- Breadcrumb trail, search (recursive), sort by name, size, date or type, hidden files toggle
- Grid with previews (pictures, video frames, album art, APK icons, PDF first pages) or a plain list
- Multi-select, copy, cut, paste with progress and cancel, rename, delete, new folder, details
- Built-in viewers for pictures and for video and audio. Anything else opens in another app

</details>

<details>
<summary><b>Transfer</b></summary>
<br>

- The TV hosts a small web page. Scan the QR code and send files from any browser, or download files you shared from the TV
- Resumable 4 MB chunks that survive Wi-Fi drops, Range downloads
- Random session code, lockout after repeated bad tries, auto-stop when idle

</details>

<details>
<summary><b>Install</b></summary>
<br>

- Inspects APK, APKS, XAPK and APKM files with its own manifest parser
- Checks Android version, CPU, split APKs, target SDK, storage, downgrades and signature conflicts **before** installing
- Installs through Android's PackageInstaller (Android always asks you to confirm) and explains failures in plain language

</details>

<details>
<summary><b>Look and feel</b></summary>
<br>

- Shows up as a file chooser in other apps (Choose a file / Open from): pick a file in Wishi Files and it goes back to the app that asked, filtered to the file types that app accepts
- Material 3: the full set of colour roles, the type and shape scales, state layers, a 3dp focus indicator for remotes, segmented lists, bottom sheets, snackbars and the system Roboto typeface
- Material 3 Expressive shapes and Material Symbols Rounded icons, taken from [Orion Store](https://github.com/RookieEnough/Orion-Store)
- 47 colour themes in Dark, Light, Dusk and AMOLED (the Wishy Apps palette from the website is the default, Expressive is second), plus a wallpaper-based Dynamic theme on Android 12 and newer
- Follows the system light or dark setting on first run

</details>

<br>

## Install

1. Go to [Wishi Files Releases](https://github.com/wishissue/WishiFiles/releases).
2. Download the latest APK.
3. Move it to your Android TV or phone and open it. You may need to allow installs from the app you use to open the APK.
4. On first launch, allow file access. Android 11 and newer opens the **All files access** page. If your TV has no such page (most Android TVs), the app shows the normal Android permission popup for photos, videos and music, then a dialog with the exact `adb` commands (including the TV's IP address) to unlock every folder once.

## Build from source

<details>
<summary><b>Requirements and build steps</b></summary>
<br>

**Requirements**

- JDK 17 or newer
- `aapt`, `apksigner`, `zipalign`, `dalvik-exchange` and an API 23 `android.jar`

On Ubuntu:

```bash
sudo apt install aapt apksigner zipalign dalvik-exchange libandroid-23-java openjdk-21-jdk-headless
```

**Build the APK**

```bash
git clone https://github.com/wishissue/WishiFiles.git
cd WishiFiles
./build.sh
```

The signed APK is written to `build/WishiFiles.apk`. A debug-grade keystore is generated on the first build in `tools/release.keystore`. Use your own key for releases.

There is no Gradle. That keeps the build dependency-free and the APK tiny.

**Automatic releases**

Every push runs `.github/workflows/release.yml`, which builds and signs the APK and publishes it as a GitHub release (pushes to other branches become pre-releases). The version number comes from `VERSION`, the build number is added to it. Add these repository secrets once so the APK is signed with your own key and can update earlier installs:

| Secret | Value |
| --- | --- |
| `KEYSTORE_BASE64` | your keystore, from `base64 -w0 release.keystore` |
| `KEYSTORE_PASSWORD` | the keystore password |
| `KEY_ALIAS` | the key alias |
| `KEY_PASSWORD` | the key password (optional if it matches the keystore password) |

Also set Settings > Actions > General > Workflow permissions to "Read and write permissions". Without the secrets the build still runs but is signed with a throwaway key.

**Rebuild the design assets**

The generated files are checked in, so this is only needed when changing them. All three scripts read an [Orion Store](https://github.com/RookieEnough/Orion-Store) checkout.

```bash
npm i @material-symbols/svg-400 @material/material-color-utilities@0.4.0 esbuild
npx esbuild node_modules/@material/material-color-utilities/index.js --bundle --format=esm --platform=node --outfile=mcu.mjs
node tools/build_themes.mjs mcu.mjs ../Orion-Store          # assets/themes.bin
python3 tools/build_icons.py ../Orion-Store node_modules/@material-symbols/svg-400/rounded   # assets/icons.bin
python3 tools/build_shapes.py ../Orion-Store                # M3Shapes.java
python3 tools/build_launcher.py roboto-latin-500-normal.woff2   # launcher icons from images/wishifiles1.svg
```

</details>

## Privacy and security

Wishi Files does **not** collect anything. It has no analytics, no accounts and no network access except the transfer server you switch on yourself.

- Storage access is only used to browse, copy and save files you choose.
- The transfer server uses a random 128-bit session code that only appears in the QR code, constant-time comparison, a 5 minute lockout after 10 bad tries, and "New code" to lock out old links.
- Uploads go to one folder with sanitised names and never overwrite. Downloads only serve files you explicitly shared, by random id, never by path.
- Installing apps always shows Android's own confirmation. Nothing installs silently.
- Traffic is plain HTTP on your local network, so anyone who can see that traffic could read a transfer. The session code limits who can connect, but it is not encryption. Use trusted networks.

> [!NOTE]
> **The Android UI has not been run on a device or emulator by its author yet.** The layers below it are tested (see below). Expect first-run bugs, and please [report them](https://github.com/wishissue/WishiFiles/issues).

<details>
<summary><b>Tests</b></summary>
<br>

Logic below the UI is tested on a desktop JVM and headless Chromium (see `tests/`).

| Area | Result |
| --- | --- |
| QR encoder vs OpenCV decoder | 4/4 decode |
| Transfer server (auth, traversal, resume, Range, lockout, idle stop) | 22/22 pass |
| Web page in Chromium: 12 MB upload with a dropped connection, shared download | byte-identical |
| APK parser vs `aapt dump badging` and crafted edge cases | all correct |
| File operations (copy, move, delete, collisions, cancel, search, sort) | 10/10 pass |
| Layout rules (scale, safe margins, focus zoom, dialog and QR sizes) on 24 screen sizes, phone and TV | all pass |
| Build: aligned and signed, `apksigner verify` v1/v2/v3 | OK |

</details>

<details>
<summary><b>Known limitations</b></summary>
<br>

- The transfer server only runs while the app is open.
- Android 11 and newer needs "All files access". USB drives appear only when Android mounts them under `/storage`.
- No folder download, SMB, FTP or cloud. No animated GIFs or subtitles in the player.
- Bundle installs skip OBB data and install all non-ABI splits.
- Signature-conflict detection uses legacy signatures and may miss key-rotation cases. Android's own error is then explained.

If you run into a problem, open an [issue](https://github.com/wishissue/WishiFiles/issues) with your device model, Android version, what you did and what happened.

</details>

## Contributing

Bug reports, compatibility testing and screenshots from real devices are welcome.

1. Check the [existing issues](https://github.com/wishissue/WishiFiles/issues).
2. Describe the problem or improvement clearly.
3. Include device details and screenshots or logs when useful.

## Support the project

Wishi Files is free, has no ads and no tracking. If it is useful to you, a tip helps keep it going. It is completely optional.

<p align="center">
  <a href="https://wishissue.github.io/wishy-apps/donate.html"><img src="images/readme/btn-support.svg" height="48" alt="Support Wishi Files"></a>
</p>

## Credits

- [Wishy Browser](https://github.com/wishissue/WishyBrowser): pages and palette list (GPL-3.0)
- [Orion Store](https://github.com/RookieEnough/Orion-Store): 14 colour palettes, expressive shapes and icon paths (GPL-3.0)
- [Material Symbols](https://github.com/google/material-design-icons): icons (Apache-2.0)
- [Material Color Utilities](https://github.com/material-foundation/material-color-utilities): the other colour themes (Apache-2.0)
- [Wishy Apps](https://github.com/wishissue/wishy-apps): the default colour palette, taken from the website
- [Expressive Kit](https://github.com/dinoy-raj/material-3-expressive-skill): colour tokens behind the Expressive palette (MIT, Copyright (c) 2026 Dinoy Raj)
- Studied for behaviour only, no code copied: Fossify File Manager, Aurora Store, dropX, android-wifi-fileserver

## License

GPL-3.0. See the [`LICENSE`](LICENSE) file.

<br>

<p align="center">
  <b>Wishi Files: your files, on your TV.</b><br>
  <sub>
    <a href="https://github.com/wishissue/WishiFiles">GitHub repository</a> ·
    <a href="https://github.com/wishissue/WishiFiles/releases">Releases</a> ·
    <a href="https://github.com/wishissue/WishiFiles/issues">Issues</a>
  </sub>
</p>
