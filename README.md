# KitchenLab

A local-first cooking app with two sections:

- **DoughLab:** dough calculators for pizza (Napoletana and Teglia alla Romana) and focaccia, topping planning, and prep timelines.
- **Recipes:** written recipes that scale by their main ingredient or servings. Still being built.

The app used to be called DoughLab. Versions up to 1.2.0 have a different application ID, so they can't be updated to KitchenLab: uninstall them and install the new one.

Built with Kotlin Multiplatform and Compose Multiplatform. Android 17 (API 37) is the first target.

## Documentation

- [SPEC.md](SPEC.md): architecture and feature specification
- [DESIGN.md](DESIGN.md): visual design and screen specifications
- [PLAN.md](PLAN.md): implementation tasks and progress

## Build

```sh
./gradlew :androidApp:assembleDebug
```

## Releases

1. Raise the version, `kitchenlab` in [libs.versions.toml](gradle/libs.versions.toml), and push it to `main`.
2. On GitHub, open Actions > Release and choose Run workflow.

[The workflow](.github/workflows/release.yml) tests the app, builds a signed APK and publishes it as a [GitHub release](https://github.com/buszi/KitchenLab/releases). It stops if that version is already released. Nothing runs on ordinary pushes.

The installed app looks for a newer release when it is opened, at most once an hour, and offers it on the Home screen.

The APK is signed with the key in the repository's `SIGNING_KEYSTORE_BASE64` and `SIGNING_PASSWORD` secrets. A version signed with another key can't update the installed app.

Debug builds don't look for updates, and a release can't be installed over one because their signatures differ.

## End-to-end tests

They need Python 3.10 or newer and a running [Appium](https://appium.io) server with the `uiautomator2` driver. Use an API 37 emulator without KitchenLab on it: the tests install the app and remove it afterwards. If it is already installed they stop, unless you pass `--wipe`, which deletes the app and its plans. That works only on a temporary copy of an emulator, started with `-read-only -port <port>`.

```sh
./gradlew :androidApp:assembleDebug
python3 e2e/mvp_smoke_test.py --udid emulator-5586
```

Add a test's name to run only that one. Screenshots of failed tests go to `e2e/build/`.
