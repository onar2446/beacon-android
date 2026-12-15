# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Stack

Kotlin + Jetpack Compose. User-selected minimum Android API 35 (Android 15+). A single native Android app.

## Users

The competition demo supports residents, farmers, workers/supervisors, and operators with equal priority. The first-run flow asks for role, then a region selected manually. No single primary role has been selected.

## Product Purpose

Beacon combines two offline decision-support modes in one app: Beacon Flood turns flash-flood scenario data into an immediate evacuation-oriented next step; Beacon Heat turns heat-exposure inputs into an estimated WBGT and a practical work/rest and hydration plan. Success for the first version means a complete, interactive competition demo whose next action is clear without internet access.

## Positioning

One offline app surfaces whichever modeled hazard is nearest in time, while keeping flood and heat as distinct workflows. The product explains and labels its evidence rather than presenting a demo value as an official warning, measurement, or diagnosis.

## Operating Context

The demo starts with the documented sequence: a resident viewing a flood scenario, then a worker viewing a heat scenario. The home dashboard prioritizes the next hazard onset; if both hazards have the same onset, it presents both without directly comparing FFRI and WBGT. Users can change roles and manually select from the union of regions listed in the concept file. The supplied route/weather demo values are for Qift only; selecting another region must not imply localized measurements, routes, or warnings. Both hazard modes include interactive scenarios. The home screen uses one primary decision card for the nearer event, with the other hazard summarized beside/below it; role and region changes live in Settings. These layout decisions were delegated to the implementer.

## Capabilities and Constraints

- Single app named Beacon, with Beacon Flood and Beacon Heat as distinct in-app modes.
- English-only UI. System light/dark theme.
- Offline operation; no account, server, API, internet permission, or GPS requirement.
- User-selected minimum Android API 35.
- Flood outputs and scenario assets are demo data and must remain explicitly labeled as simulated. No trained network weights or training/validation datasets are present, so the app must not claim to run SAYL-NET or show its demo output as a calibrated forecast.
- Heat inputs are editable demo values. WBGT uses the published Ono et al. (2014) estimate documented by Japan's Ministry of the Environment: air temperature, relative humidity, global solar radiation, and wind speed. Label it as an estimate/simulation, never as a station measurement; it is not locally validated for Qena.
- No trained flood/heat model weights or training/validation datasets are present. Do not claim the demo runs SAYL-NET or HEAT-NET; simulated flood outputs must be explicitly labeled and must not be described as a forecast.
- No maps in the first version.
- The dashboard prioritizes the hazard with the nearest onset. At equal onset, show both as simultaneous priorities without comparing unlike index scales.
- The Android source project does not yet exist; Gradle and Android platform/build-tools are not installed. `/opt/android-sdk` contains platform-tools only.

## Brand Commitments

The product name is Beacon. The two modes retain distinct identities and color systems. The app is English-only by explicit user choice.

## Evidence on Hand

`SAYLGUARD-HEATPULSE.md` contains the user-provided concept, demo scenarios, role descriptions, and proposed numeric values. The document marks many outputs and resources as simulated. The Ono et al. (2014) WBGT estimation equation is documented by Japan's Ministry of the Environment at https://www.wbgt.env.go.jp/wbgt_detail.php (DOI: https://doi.org/10.11227/seikisho.50.147); that method's fit has not been validated for Qena. Other references and scientific/model claims have not been independently verified. No trained weights or screenshot assets are present in the project directory; do not fabricate or imply they are included.

## Product Principles

- Offline-first; all first-version computation and state remain on-device.
- Action before explanation: show the next step, then the supporting indicator.
- Keep flood and heat workflows distinct inside one app.
- Clearly distinguish estimates and simulated data from real measurements and official warnings.
- Support all confirmed roles without claiming operational or safety certification.

## Accessibility & Inclusion

Use native Compose semantics and controls, support system font scaling and light/dark themes, and keep touch targets at least 48 dp. Do not encode hazard meaning by color alone.
