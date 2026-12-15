# Beacon Android Implementation Plan

**Goal:** Build the first native Android competition demo combining Beacon Flood and Beacon Heat in one offline Compose app, with repeatable cloud builds.

**Architecture:** A single-activity Compose app with local profile preferences and pure Kotlin demo calculators. The home prioritizes the nearest onset and links to separate flood/heat flows. GitHub Actions runs unit tests and assembles a debug APK on every push, pull request, or manual dispatch.

**Tech Stack:** Kotlin, Android Gradle Plugin, Jetpack Compose, Material 3, Android API 35, JUnit 4, GitHub Actions.

**Spec:** `/home/omar/mohamed_app/SAYLGUARD-HEATPULSE.md` and `/home/omar/mohamed_app/PRODUCT.md`.

## Global Constraints

- App id `eg.beacon.app`; single app named Beacon; Kotlin + Jetpack Compose; min/target API 35.
- English UI; system light/dark theme; roles Resident, Farmer, Worker/Supervisor, Operator; user-selected manual region.
- Offline operation at runtime: no server, account, API, GPS, map, or INTERNET permission.
- Flood and heat identities remain distinct.
- Flood risk, arrival, route, and shelter are simulation/demo values, not live observations, official warning, or calibrated forecast.
- No trained SAYL-NET/HEAT-NET weights/data were supplied. Flood uses labeled scenario interpolation; assistant uses local fixed intent answers.
- Heat uses Ono et al. (2014)'s WBGT regression documented by Japan's Ministry of the Environment. Its fit is not locally validated for Qena; label every output as an estimate.
- Cases/10k, water, and work/rest recommendations are illustrative only, not medical advice or certified workplace rules.
- Qift is the only region with sample weather/route values. Other region selections must show a no-local-data warning.
- Home prioritizes nearest onset; equal onsets display both. Simulator sliders demonstrate both states.
- Use Material 3 controls, ≥48dp targets, system theme, font scaling, native Back behavior, and explicit text labels in addition to color.

## Files

- `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`
- `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, resources, vector app icon
- `app/src/main/java/eg/beacon/app/MainActivity.kt`: app shell, navigation, and all first-version screens
- `app/src/main/java/eg/beacon/app/model/BeaconModels.kt`
- `app/src/main/java/eg/beacon/app/domain/{WbgtEstimate,FloodDemo,HazardPriority}.kt`
- `app/src/main/java/eg/beacon/app/data/{DemoData,LocalPreferences}.kt`
- `app/src/test/java/eg/beacon/app/domain/{WbgtEstimateTest,FloodDemoTest,HazardPriorityTest}.kt`
- `.github/workflows/android.yml`, `.gitignore`, `README.md`

## Review Focus

- Profile role/region persists locally; workflow runner requires no secrets and runtime has no network permission.
- Dashboard priority changes when simulator times change; exact ties show both.
- Slider updates recompute WBGT and simulated flood output deterministically.
- Qift-only demo resources never appear as if localized to other selected regions.
- Workflow runs unit tests before assemble and uploads the resulting debug APK as an artifact.

### Task 1: Android scaffold and cloud workflow

**Interfaces:** Package/app id `eg.beacon.app`, launcher activity `.MainActivity`, `minSdk=35`, `targetSdk=35`; GitHub Actions installs SDK Platform 35 and Build Tools 35.

- [ ] Add version-catalog plugin and dependency configuration.
- [ ] Add launcher manifest and app theme; omit INTERNET permission.
- [ ] Add workflow for pushes to `main`/`master`, pull requests, and manual dispatch; run `:app:testDebugUnitTest` and `:app:assembleDebug`, then upload `app-debug.apk`.
- [ ] Verify the remote workflow succeeds and stores the APK artifact.

### Task 2: Domain data and calculators

**Interfaces:**
- `WbgtEstimate.calculate(airC: Double, relativeHumidity: Double, solarKwM2: Double, windMps: Double): Double`.
- `FloodDemo.calculatePeakRisk(rainMm: Double, peakMmPerHour: Double, blockagePercent: Double): Int`; demo baseline 24.7mm/6.2mm-h/30% → 77.
- `HazardPriority.select(floodMinutes: Int, heatMinutes: Int): Set<Hazard>`; lower time wins, ties return both.
- `LocalPreferences` stores profile role/region in Android SharedPreferences.

- [ ] Implement and unit-test the published Ono equation: `0.735*Ta + 0.0374*RH + 0.00292*Ta*RH + 7.619*SR - 4.557*SR² - 0.0572*WS - 4.064`.
- [ ] Default heat demo 44.3°C, 20%, 0.45 kW/m², 0.8 m/s → 34.29°C (display 34.3°C), 4.1 illustrative cases/10k, 950mL/h sample.
- [ ] Implement monotonic bounded flood interpolation; preserve the supplied 77 peak and label as simulated.
- [ ] Unit-test formula baseline, finite/rejected input bounds, flood baseline/clamping, nearer onset, and tie.

### Task 3: Compose demo journeys

- [ ] Implement role-then-region onboarding and local preference updates.
- [ ] Implement nearest-onset Decision Card, dual tie state, bottom navigation, and no-local-data labels.
- [ ] Implement Flood current/peak/depth/arrival sample, role-specific actions, Qift-only sample route, and rain/blockage controls.
- [ ] Implement Heat estimate, editable weather inputs, demo band, illustrative planning outputs, source/limitations copy.
- [ ] Implement Simulator with flood/heat input sliders and onset sliders that immediately update Home priority.
- [ ] Implement fixed-intent local assistant, interactive readiness checklist, and Settings.
- [ ] Verify semantic controls, dark/light schemes, small-screen scrolling, and font scaling when a device/emulator is available.

### Task 4: Final verification

- [ ] Run `gh workflow run android.yml` against the private Beacon GitHub repository after push; watch the run to completion.
- [ ] Confirm all unit tests pass, debug APK is assembled, and the artifact is available.
- [ ] If no emulator/device is available, report that visual/device verification remains unavailable; do not claim it was completed.
