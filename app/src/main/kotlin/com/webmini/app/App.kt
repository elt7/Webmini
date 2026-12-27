package com.webmini.app

import android.app.Application
import android.util.Log
import com.webmini.app.webview.CrashTracker
import com.webmini.app.webview.Hooker
import com.webmini.app.webview.WebViewUtil
import com.webmini.app.webview.WebViewWarmup

/**
 * Application subclass.
 *
 * The WebView switcher MUST be initialized here, before any Activity can
 * construct a WebView. Android's WebViewFactory loads the WebView
 * implementation lazily on the first `WebView(ctx)` call. After that the
 * provider is locked in for the process and only a process kill can change it.
 *
 * Boot order:
 *  1. [WebViewUtil.init] captures the default provider, reads the user's choice
 *     and installs the ServiceManager hook if a custom provider is selected.
 *  2. [Hooker.hookPackageManager] runs only when a custom provider is selected
 *     or "Optimize WebView performance" is on. The default system WebView with
 *     the optimize switch off skips the reflection hook.
 *  3. [Hooker.hookInstallContentProviders] runs only when "Optimize WebView
 *     performance" is on, so the chosen WebView gets GPU blocklist bypass and
 *     SurfaceControl.
 *  4. [WebViewWarmup.start] kicks Safe Browsing and a non-blocking provider
 *     init so the first Activity does not pay that cost on its first frame.
 *  5. [CrashTracker.init] bumps the crash counter. It is reset after the first
 *     successful page load.
 *
 * The hooks log and swallow their own failures, so no extra try/catch is needed
 * around them.
 */
class App : Application() {

    override fun onCreate() {
        super.onCreate()

        // No-op below API 26: WebView.getCurrentWebViewPackage() does not exist there.
        runCatching { WebViewUtil.init(applicationContext) }
            .onFailure { Log.e(TAG, "WebViewUtil.init failed", it) }

        val optimize = appPrefs.getBoolean(PREF_WEBVIEW_OPTIMIZE, false)
        val customProvider = WebViewUtil.customProvider != null
        // Default system WebView + optimize off: skip the PackageManager
        // reflection hook. A custom provider or the performance hook still
        // needs it (low-latency audio lie, DeveloperModeState).
        if (customProvider || optimize) {
            Hooker.hookPackageManager(applicationContext)
        }

        if (optimize) {
            Hooker.hookInstallContentProviders(applicationContext)
        }

        WebViewWarmup.start(applicationContext)

        CrashTracker.init(applicationContext)
    }

    companion object {
        private const val TAG = SiteConfig.LOG_TAG
        const val PREFS_NAME = "webmini_prefs"
        const val PREF_WEBVIEW_OPTIMIZE = "webview_optimize"
        const val PREF_LOADING_PROGRESS = "loading_progress"
        const val PREF_TEXT_ZOOM = "text_zoom"
    }
}
