/**
 * JavaScript client for `homeside/nativephp-apk-updater`.
 *
 * One named export per bridge function in `nativephp.json`, so an Inertia +
 * Vue/React app can call the plugin without going through Livewire. Every
 * function returns the same array the PHP facade returns, including its
 * `error` / `message` pair on failure.
 */

const baseUrl = '/_native/api/call';

async function bridgeCall(method, params = {}) {
    const response = await fetch(baseUrl, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ method, params }),
    });

    return response.json();
}

/**
 * Enqueues an APK download through Android's DownloadManager.
 *
 * @param {string} url
 * @param {{ fileName?: string, sha256?: string, title?: string }} options
 * @returns {Promise<{ id?: string, status?: string, file_name?: string, error?: string, message?: string }>}
 */
export async function Download(url, options = {}) {
    return bridgeCall('ApkUpdater.Download', {
        url,
        file_name: options.fileName,
        sha256: options.sha256,
        title: options.title,
    });
}

/**
 * Progress and state of a download.
 *
 * @param {string|number} id
 * @returns {Promise<{ id?: string, status?: string, progress?: string, reason?: string, error?: string }>}
 */
export async function Status(id) {
    return bridgeCall('ApkUpdater.Status', { id: String(id) });
}

/**
 * Verifies the checksum and opens the system package installer.
 *
 * @param {string|number} id
 * @returns {Promise<{ started?: string, error?: string, message?: string }>}
 */
export async function Install(id) {
    return bridgeCall('ApkUpdater.Install', { id: String(id) });
}

/**
 * Removes a download and its file.
 *
 * @param {string|number} id
 * @returns {Promise<{ removed?: string, error?: string, message?: string }>}
 */
export async function Clear(id) {
    return bridgeCall('ApkUpdater.Clear', { id: String(id) });
}

/**
 * Opens the "install unknown apps" settings for this app.
 *
 * @returns {Promise<{ opened?: string, error?: string, message?: string }>}
 */
export async function OpenSettings() {
    return bridgeCall('ApkUpdater.OpenSettings');
}

export default {
    Download,
    Status,
    Install,
    Clear,
    OpenSettings,
};
