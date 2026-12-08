## homeside/nativephp-apk-updater

Self-hosted APK updates for NativePHP Mobile on **Android only**. The plugin
downloads an APK through Android's `DownloadManager`, verifies its SHA-256 and
hands it to the system package installer. It never decides whether an update
exists — the host app fetches its own manifest and compares versions.

- Facade: `Homeside\ApkUpdater\Facades\ApkUpdater` (alias `ApkUpdater`).
- Every call returns an array. Failures carry `error` (a stable code) and
  `message`; they never throw, except `InvalidArgumentException` for programmer
  errors (empty URL, malformed checksum).
- Required permission, merged automatically: `android.permission.REQUEST_INSTALL_PACKAGES`.
  The user must still allow "install unknown apps" for the app itself; the app
  cannot grant that to itself, and `Install` answers `unknown_sources_disabled`
  until it is enabled.

### Usage

```php
use Homeside\ApkUpdater\Facades\ApkUpdater;

$download = ApkUpdater::download($manifest['apk_url'], [
    'sha256' => $manifest['sha256'],
    'file_name' => 'app-'.$manifest['version'].'.apk',
    'title' => 'App update',
]);

$status = ApkUpdater::status($download['id']);   // status, progress, reason

if ($status['status'] === 'successful') {
    $result = ApkUpdater::install($download['id']);

    if (($result['error'] ?? null) === 'unknown_sources_disabled') {
        ApkUpdater::openInstallSettings();
    }
}
```

Methods: `download(string $url, array $options = [])`, `status(string|int $id)`,
`install(string|int $id)`, `clear(string|int $id)`, `openInstallSettings()`,
`isSupported()`.

Statuses: `pending`, `running`, `paused`, `successful`, `failed`, `unknown`.
Error codes: `missing_url`, `download_failed`, `missing_id`, `status_failed`,
`not_ready`, `checksum_mismatch`, `checksum_unreadable`,
`unknown_sources_disabled`, `no_installer`, `clear_failed`,
`settings_unavailable`, `unsupported_platform`, `no_response`.

### JavaScript

```js
import { Download, Status, Install, OpenSettings } from 'homeside/nativephp-apk-updater';

const download = await Download(url, { sha256, fileName: 'app-1.2.0.apk' });
const status = await Status(download.id);

if (status.status === 'successful') {
    const result = await Install(download.id);

    if (result.error === 'unknown_sources_disabled') {
        await OpenSettings();
    }
}
```

### Testing without a device

The package registers NativePHP test macros automatically:

```php
Native::fakeBridge()->withApkUpdaterDownloaded(id: '7');

Native::test(Profile::class)
    ->press('Download update')
    ->assertApkUpdaterDownloaded('https://example.test/app.apk')
    ->assertApkUpdaterInstalled('7');
```

Available: `withApkUpdaterDownloaded()`, `withApkUpdaterStatus()`,
`withApkUpdaterDownloadError()`, `withApkUpdaterInstallError()`,
`assertApkUpdaterDownloaded()`, `assertApkUpdaterInstalled()`,
`assertApkUpdaterSettingsOpened()`, `assertNoApkUpdaterCalls()`.

### Gotchas

- Keep the signing keystore stable: Android refuses an update signed with a
  different key, and the only way forward is an uninstall.
- Always publish a checksum. The installer validates the APK signature, not the
  download's integrity; `install()` deletes a file that does not match.
- Serve APKs over HTTPS. The URL is handed to the system downloader.
- There is no silent install: Android always shows its own confirmation screen.
- Progress is polled with `status()`; the plugin dispatches no events.
