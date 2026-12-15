# Beacon

Native Android competition demo combining Beacon Flood and Beacon Heat.

## Build

- JDK 17
- Android SDK Platform 35 and Build Tools 35
- `gradle :app:assembleDebug` (Gradle 8.13)

The project requests no runtime permissions and has no account, backend, internet access, GPS, or map requirement. Building requires the Android toolchain and dependency resolution.

## Data and safety boundaries

- Flood values, route/shelter data, and hazard timing are synthetic competition-demo scenarios. They are not live observations, an official warning, or a calibrated forecast. No SAYL-NET weights or training set are included.
- No trained SAYL-NET or HEAT-NET weights/data were supplied. The flood simulator is an explicit demo interpolation, and the local assistant uses fixed intents and templates rather than a neural network or language model.
- Heat's displayed WBGT is an estimate from the published Ono et al. (2014) regression using the editable demo weather inputs. The source equation is documented by Japan's Ministry of the Environment; it has not been locally validated for Qena and is not a station measurement.
- Case counts, hydration amounts, role plans, and work/rest suggestions are illustrative demo outputs, not an individual diagnosis, medical instruction, or certified occupational safety plan.

## Sources

- Japan Ministry of the Environment, WBGT estimation method: https://www.wbgt.env.go.jp/wbgt_detail.php
- Ono et al. (2014), DOI: https://doi.org/10.11227/seikisho.50.147
- Design and simulation limits: `PRODUCT.md`
