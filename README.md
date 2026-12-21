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
