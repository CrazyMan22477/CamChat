# Android CamSwap

[English](README.md) | [简体中文](README_zh.md)

Android CamSwap is an Xposed-based virtual camera module for Android. It intercepts camera preview and capture feeds, redirecting them to user-specified local videos, images, or live network streams.

Built with Kotlin and Jetpack Compose, CamSwap features cross-process IPC communication and full compatibility with modern Android versions (Android 8.0+).

## Features

- Camera API Support: Compatible with both Camera1 and Camera2 APIs.
- Video and Stream Replacement: Replace camera feeds with local video files (MP4) or live streams (RTSP, RTMP, HLS, DASH).
- Audio Replacement: Synchronize audio with the replaced video or play custom audio tracks.
- Real-Time Controls: Notification bar shortcuts for switching media, adjusting rotation (+90° / -90°), and toggling playback options.
- Auto Rotation: Automatically parses video orientation metadata and applies correct OpenGL ES rendering.
- Target App Filtering: Limit hook activation to specific applications.
- Modern Management UI: Clean Material Design 3 interface built with Jetpack Compose.

## Modifications in this repository

This is a modified copy of upstream [MirageCam](https://github.com/abooda-elhelw/MirageCam)
(release v1.7, commit `3fba2ee`), maintained by
[CrazyMan22477](https://github.com/CrazyMan22477). Modifications copyright (C) 2026
CrazyMan22477, under the same GPL-3.0 license. Upstream notices are unchanged; see
[NOTICE.md](NOTICE.md).

- **The clip's audio now reaches the other party.** The module serves the clip through its
  own ContentProvider, which leaves `current_video_path` empty. The video players read the
  provider directly, so the picture worked, but the microphone path only looked for a real
  file, found none, and filled every capture buffer with silence. The audio side now asks
  the same provider for the same bytes (`AudioDataProvider`, `MicrophoneHandler`,
  `VideoManager`).
- **The microphone hook is no longer tied to "play video sound".** Turning the local
  speaker off used to switch audio replacement off silently, so the other side heard the
  real microphone.
- **Settings changes apply immediately.** Changing the audio file or the microphone mode
  reloads the clip and re-arms the native gate instead of waiting for an app restart
  (`ConfigWatcher`).
- **No real microphone leaks into the replacement.** The OpenSL ES hook filled the last
  enqueued buffer instead of the one that completed (double buffering), and a read that was
  not a whole number of frames kept the real microphone bytes in its tail. Both are fixed
  (`hook_opensles.cpp`, `hook_audiorecord.cpp`), and the Java fill methods zero their tails.
- **Decoder output format is taken from the decoder.** HE-AAC and similar clips no longer
  play at the wrong speed when the decoder's output rate or channel count differs from the
  container's.
- **Builds.** A universal APK is produced next to the per-ABI splits, so a 32-bit target
  app gets a matching `armeabi-v7a` library, and the native library loader tries the ABI of
  the current process first. The GitHub Actions workflow builds and uploads all of them.

## Prerequisites

- Android 8.0 (API 26) or higher (Android 11+ recommended)
- Root access
- Xposed framework (LSPosed recommended)

## Quick Start

### 1. Installation and Activation
1. Download and install the latest APK release on your device (most modern devices use `arm64-v8a`).
2. Open LSPosed Manager and enable the **CamSwap** module.
3. In LSPosed scope settings, select the target applications that require camera redirection.
4. Restart the target applications.

### 2. Configuration
1. Open the **CamSwap** app and grant the necessary storage permissions.
2. In the management tab, import your video or media files.
3. In the settings tab, choose your default media and configure audio or playback options as needed.

### 3. Usage
Open any selected target application that uses the camera. The preview and capture feeds will be replaced with your selected media.

## Storage Path

Configuration and media files are located at:
```
/sdcard/DCIM/Camera1/
```
Configuration file: `cs_config.json`

## Disclaimer

This project is intended solely for security research, software testing, and educational purposes. Do not use this project for any illegal or unauthorized activities (including but not limited to biometric authentication bypass or identity fraud). Users are solely responsible for compliance with applicable laws and regulations.

## Credits & License

- Inspired by [android_virtual_cam](https://github.com/w2016561536/android_virtual_cam).
- Licensed under the [GPL-3.0 License](LICENSE).
