# Building iDriveOS

A short companion to the README's Build section: exact commands, signing, and
the knobs the Gradle files expose.

## Requirements

- **JDK 17** (`java -version` must show 17; the Gradle wrapper needs
  `JAVA_HOME` pointing at it).
- **Android SDK with platform 37** (compile/target SDK per
  `gradle/libs.versions.toml`), plus build-tools. Point the build at your SDK
  with `sdk.dir` in a local `local.properties` (not committed) or the
  `ANDROID_HOME` environment variable.
- ~4 GB free disk for Gradle caches and build outputs on first build.

## Everyday commands

```bash
./gradlew assemblePlayDebug        # debug APK (Play flavor) — for devices/emulators
./gradlew assembleGithubRelease    # release APK (GitHub flavor, in-app updater)
./gradlew lint test                # lint + unit tests
```

Full CI parity (same as the release workflow):

```bash
./gradlew assemblePlayDebug assembleGithubRelease :benchmark:assembleBenchmark lint test
```

## Flavors and versions

- `play` and `github` are the same code and application ID
  (`com.idriveos.carplay`); they differ only in update channel and a couple of
  service endpoints. Install only one of them on a device.
- The version lives **only** in `version.properties` (`VERSION_NAME`, e.g.
  `1.0.0`). `versionCode` is computed from it in `app/build.gradle.kts`
  (MAJOR×10 000 000 + MINOR×100 000 + PATCH×100 + 99) — never edit it by hand.

## Release signing (never commit secrets)

Without signing configuration, release builds fall back to the debug key —
fine for sideload testing, useless for publication. To sign for real, either:

- create `key.properties` in the project root (git-ignored), or
- set environment variables:

```bash
export IDRIVEOS_STORE_FILE=/path/to/release.keystore
export IDRIVEOS_STORE_PASSWORD=...
export IDRIVEOS_KEY_ALIAS=...
export IDRIVEOS_KEY_PASSWORD=...
```

The legacy upstream names (`LITEDASH_STORE_FILE`, …) are also accepted.
`key.properties`, `*.jks` and `*.keystore` are git-ignored; double-check
`git status` before committing anything build-related.

## Local test servers (optional)

Three upstream-hosted services can be redirected at a local server for
development (see the comments in `app/build.gradle.kts`):

- `-Pcatalog=http://10.0.2.2:8765/catalogo.json` — 3D car catalog.
- `-Planguages=http://10.0.2.2:8765/` — downloadable language packs (debug
  builds only may use plain http).
- `-PpassKey=<base64 X.509 public key>` — account-pass verification key
  (public key only; the private key never ships in the APK).

Defaults (kept for v1, re-hosting planned): catalog from this repo's GitHub
releases, language packs and map packs from the upstream hosts listed in
NOTICE.md.

## Troubleshooting

- `JAVA_HOME is not set` — install JDK 17 and set `JAVA_HOME`.
- SDK license prompts — accept them once (`sdkmanager --licenses`) or via
  Android Studio's SDK Manager.
- Stale resources after editing strings — `./gradlew clean`.
- Transformation/Compose compiler errors after a Kotlin upgrade — the Compose
  plugin version is pinned to Kotlin in `gradle/libs.versions.toml`; change
  them together.
