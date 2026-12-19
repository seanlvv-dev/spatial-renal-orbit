# Spatial Renal Orbit

**肾轨** is a PICO spatial bedside cockpit for renal-dose review, built for the
[Build with AI Competition – PICO Space Program](https://pico-space-program.devpost.com/).
It turns a small set of frequently encountered renal dosing decisions into a floating,
glanceable board for ward rounds and medication-history review.

## What is implemented

- Continuous eGFR band from 5 to 120 mL/min/1.73 m² with one-point and five-point controls.
- Eight adult medication examples spanning routine, review, dose reduction and avoid tiers:
  metformin, rivaroxaban, apixaban, dabigatran, enoxaparin, gabapentin, levofloxacin and
  ceftriaxone.
- Rule engine that selects the first renal threshold above the current eGFR, with explicit
  boundary behavior and unit tests for each decision tier.
- Live summary counts for routine / adjust / avoid medications.
- Spatial card grid and detail view with recommended action, review cautions, usual adult
  dose reference and dialysis notes.
- PICO `SpatialView`/ECS anchor loading the bundled `box.usdz` as a placeholder for a future
  kidney or drug-molecule USD asset.

## Clinical safety scope

This is an educational prototype, not a medical device and not a prescribing system. The
rules are deliberately simplified to demonstrate the spatial interaction. Real prescribing
requires indication, body weight, age, creatinine clearance, dialysis schedule, liver
function and interacting drugs to be reviewed against the current local formulary and
product label.

## Built with

- PICO Spatial SDK 6.3.4 BOM, Compose for PICO, Kotlin 2.1.20, AGP 8.13.2
- Android compileSdk 35 / minSdk 35, `arm64-v8a`
- Scaffold structure compatible with `pico-cli project create --sdk-type spatial`

## Build and test

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

`local.properties` needs `sdk.dir` pointing to Android SDK API 35, and the PICO SDK is
resolved after `pico-cli setup` configures the Volcengine artifact repository.

## Next experiments

- Drive the 3D layer from selected drug via ECS instead of only swapping Compose content.
- Add Cockcroft–Gault input and continuous renal replacement therapy modes.
- Replace the placeholder box with a stylised nephron and formulary-source citations.

MIT licensed.

