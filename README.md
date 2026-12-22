# DoughLab

A local-first culinary and fermentation planner, starting with pizza: Napoletana and Teglia alla Romana dough calculators, topping planning, and prep timelines.

Built with Kotlin Multiplatform and Compose Multiplatform. Android 17 (API 37) is the first target.

## Documentation

- [SPEC.md](SPEC.md): architecture and feature specification
- [DESIGN.md](DESIGN.md): visual design and screen specifications
- [PLAN.md](PLAN.md): implementation tasks and progress

## Build

```sh
./gradlew :androidApp:assembleDebug
```

## End-to-end tests

They need Python 3.10 or newer and a running [Appium](https://appium.io) server with the `uiautomator2` driver. Use an API 37 emulator without DoughLab on it: the tests install the app and remove it afterwards. If it is already installed they stop, unless you pass `--wipe`, which deletes your saved plans.

```sh
./gradlew :androidApp:assembleDebug
python3 e2e/mvp_smoke_test.py --udid emulator-5586
```

Add a test's name to run only that one. Screenshots of failed tests go to `e2e/build/`.
