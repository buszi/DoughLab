# KitchenLab

A local-first cooking app. Its Home shows everything being made or planned, and it has two sections:

- **DoughLab:** dough calculators for pizza (Napoletana and Teglia alla Romana) and focaccia, topping planning, and prep timelines.
- **Recipes:** written recipes that scale by their main ingredient or servings.

The app used to be called DoughLab. Versions up to 1.2.0 have a different application ID, so they can't be updated to KitchenLab: uninstall them and install the new one.

Built with Kotlin Multiplatform and Compose Multiplatform. Android 17 (API 37) is the first target.

## Documentation

- [SPEC.md](SPEC.md): architecture and feature specification
- [DESIGN.md](DESIGN.md): visual design and screen specifications
- [PLAN.md](PLAN.md): implementation tasks and progress
- [server/README.md](server/README.md): running your own backup server

## Build

```sh
./gradlew :androidApp:assembleDebug
```

## Releases

1. Raise the version, `kitchenlab` in [libs.versions.toml](gradle/libs.versions.toml), and push it to `main`.
2. On GitHub, open Actions > Release and choose Run workflow.

[The workflow](.github/workflows/release.yml) tests the app, builds a signed APK and publishes it as a [GitHub release](https://github.com/buszi/KitchenLab/releases). It stops if that version is already released. Nothing runs on ordinary pushes.

The installed app looks for a newer release when it is opened, at most every 10 minutes, and offers it on Home.

The APK is signed with the key in the repository's `SIGNING_KEYSTORE_BASE64` and `SIGNING_PASSWORD` secrets. A version signed with another key can't update the installed app.

Debug builds don't look for updates, and a release can't be installed over one because their signatures differ.

## Test app

`./gradlew :androidApp:assembleTrial` builds `KitchenLab Test`, for trying a version on a phone before releasing it. It is shrunk like a release, but has its own id, so it installs next to the real app, has its own data and never updates itself. The APK is `androidApp/build/outputs/apk/trial/androidApp-trial.apk`.

Its floating `LOG` button copies the app's logs, such as the AI's answers about tags, which include the titles of recipes. Drag it away if it covers something.

It is the default build in Android Studio. The `release` build type exists only with `-Pkitchenlab.release=true`, which the release workflow passes, so that no release is built by accident.

## End-to-end tests

They need Python 3.10 or newer and a running [Appium](https://appium.io) server with the `uiautomator2` driver. Use an API 37 emulator without the test app on it: the tests install it and remove it afterwards. If it is already installed they stop, unless you pass `--wipe`, which deletes the test app and its data. That works only on a temporary copy of an emulator, started with `-read-only -port <port>`. The real app is left alone.

```sh
./gradlew :androidApp:assembleTrial
python3 e2e/mvp_smoke_test.py --udid emulator-5586
```

Syncing has tests of its own, which need `openssl` too:

```sh
python3 e2e/sync_test.py --udid emulator-5586
```

They run the server from this repository on your computer and build an app for it, `io.buszi.kitchenlab.synctest`, which trusts a certificate made for these tests. It takes the place of the test app's APK, so build that again afterwards.

Add a test's name to run only that one. Screenshots of failed tests go to `e2e/build/`.
