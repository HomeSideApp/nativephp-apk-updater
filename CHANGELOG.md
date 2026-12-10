# Changelog

All notable changes to this project are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and this project adheres
to [Semantic Versioning](https://semver.org/spec/v2.0.0.html). The tag is the
source of truth: there is no `version` field in `composer.json`.

## [Unreleased]

## [1.0.0] - 2026-12-08

First published version.

### Added

- `ApkUpdater::download()` — enqueues an APK in Android's `DownloadManager`,
  with optional file name, title and SHA-256.
- `ApkUpdater::status()` — progress and state of a download.
- `ApkUpdater::install()` — verifies the checksum and opens the system package
  installer with a temporary read grant on the finished file.
- `ApkUpdater::clear()` and `ApkUpdater::openInstallSettings()`.
- `REQUEST_INSTALL_PACKAGES` declared through the plugin manifest, so the
  compiler merges it into the app.
- Errors returned as `error`/`message` pairs instead of exceptions, so a failed
  install can be shown to the user.
- `resources/js/index.js` — a JavaScript client with one named export per bridge
  function (`Download`, `Status`, `Install`, `Clear`, `OpenSettings`) for
  Inertia + Vue/React apps.
- Laravel Boost guidelines under `resources/boost/guidelines/core.blade.php`.
- Testing helpers for host apps: `withApkUpdaterDownloaded()`,
  `withApkUpdaterStatus()`, `withApkUpdaterDownloadError()`,
  `withApkUpdaterInstallError()` and the `assertApkUpdater*` /
  `assertNoApkUpdaterCalls` macros.
- `ApkUpdaterLogic` — every decision in the Android layer (percentage maths, id
  parsing, checksum comparison, filename sanitising, state mapping) as pure
  Kotlin, with a JVM test module under `tests/native` that needs no emulator.
- `extra.nativephp.manifest` and a `support` block in `composer.json`.

### Changed

- The package is `homeside/nativephp-apk-updater` (during development it was
  `homeside/apk-updater`), so it reads parallel to `homeside/nativephp-network`
  and matches the repository name. As this is the first published version, no
  released consumer is affected; the PHP namespace `Homeside\ApkUpdater` and the
  facade alias `ApkUpdater` were always the same.
- `nativephp.json` declares `android.min_version` 29, matching NativePHP's
  baseline, and an explicit `ios.min_version` so `native:plugin:validate` passes
  with zero errors. The plugin still compiles for Android only.
- Removed a redundant `FLAG_ACTIVITY_NEW_TASK` branch in `Install`: the flag was
  already set unconditionally on the same intent.
- Every comment and docblock is in English.

[Unreleased]: https://github.com/HomeSideApp/nativephp-apk-updater/compare/v1.0.0...HEAD
[1.0.0]: https://github.com/HomeSideApp/nativephp-apk-updater/releases/tag/v1.0.0
