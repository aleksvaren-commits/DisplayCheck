# DisplayCheck by Geckotouch

Android diagnostic application for interactive and professional displays.

## First target
- SoC platform: Amlogic A311D2
- Language: Kotlin
- UI: Jetpack Compose
- Build: Gradle + GitHub Actions

## Product structure
- Diagnostics — performance, Android/firmware, display, touch, ports and connectivity.
- Testing — visual panel tests, touch tests, connectivity and peripheral checks.
- Reports — declared specifications, detected capabilities and test results are kept separate.

## Important accuracy rule
A port being present does not prove its protocol version or maximum capability. DisplayCheck reports the source and confidence of each detected property. HDMI/USB-C capabilities may require vendor drivers, HAL access, external test equipment or board documentation.

## Build
Pushes to main and pull requests trigger the Android CI workflow. Debug APKs are uploaded as workflow artifacts.


## Versioning

DisplayCheck uses semantic versioning (`MAJOR.MINOR.PATCH`). The Android `versionCode` is incremented by one for every APK build; `versionName` contains the semantic version. APK artifacts should be identified by both values, for example `DisplayCheck-0.2.3-build6.apk`.

### Version history

| Version | Android versionCode (build) | Changes |
|---|---:|---|
| 0.1.0 | 1 | Initial application version. |
| 0.1.1 | 2 | Touch-counting correction. |
| 0.2.0 | 3 | Touch input processing migrated to Android `MotionEvent`. |
| 0.2.1 | 4 | Touch input capture expanded to the full test surface. |
| 0.2.2 | 5 | Multitouch test and edge/corner trace test added. |
| 0.2.3 | 6 | Edge-test completion logic corrected: a side is marked tested only after a continuous pointer path covers at least 45% of that edge. A brief touch in an edge or corner zone is not sufficient. |

**Current development target:** 0.2.3 (versionCode 6 / build 6). GitHub Actions verifies compilation; touch behavior and edge coverage still require validation on the target panel.


## DisplayCheck 0.3.0 — local panel controls

- Added a dedicated Management tab for local use on the panel.
- Added app-window brightness control (does not claim to change global panel brightness).
- Added multimedia volume control through the standard Android AudioManager API.
- Added shortcuts to Android Wi-Fi, network, display, sound, date/time and general settings.
- Scope remains standard Android permissions; privileged operations such as device reboot, force-stopping other apps and global hardware brightness are not claimed.
- Local controls are available on the device. Remote CMS control is a separate planned integration and is not included in this build.
