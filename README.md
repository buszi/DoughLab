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

## Releases

1. Raise the version, `doughlab` in [libs.versions.toml](gradle/libs.versions.toml), and push it to `main`.
2. On GitHub, open Actions > Release and choose Run workflow.

[The workflow](.github/workflows/release.yml) tests the app, builds a signed APK and publishes it as a [GitHub release](https://github.com/buszi/DoughLab/releases). It stops if that version is already released. Nothing runs on ordinary pushes.

The installed app looks for a newer release when it is opened, at most once an hour, and offers it on the Home screen.

The workflow needs a signing key. Create it once, outside of the repository, and choose a password of at least 6 characters when asked:

```sh
keytool -genkeypair -keystore ~/doughlab-release.p12 -storetype PKCS12 -alias doughlab -keyalg RSA -keysize 4096 -validity 10000 -dname "CN=DoughLab"
base64 -i ~/doughlab-release.p12 | pbcopy
```

Then add two secrets in the repository's Settings > Secrets and variables > Actions:

- `SIGNING_KEYSTORE_BASE64`: what the second command copied
- `SIGNING_PASSWORD`: the password

Keep a backup of the key and its password. Without them, a new version can only be installed after removing the app and its saved plans.

Debug builds don't look for updates, and a release can't be installed over one because their signatures differ.

## End-to-end tests

They need Python 3.10 or newer and a running [Appium](https://appium.io) server with the `uiautomator2` driver. Use an API 37 emulator without DoughLab on it: the tests install the app and remove it afterwards. If it is already installed they stop, unless you pass `--wipe`, which deletes your saved plans.

```sh
./gradlew :androidApp:assembleDebug
python3 e2e/mvp_smoke_test.py --udid emulator-5586
```

Add a test's name to run only that one. Screenshots of failed tests go to `e2e/build/`.
