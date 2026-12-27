package com.webmini.app.webview

import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.webkit.CookieManager
import android.webkit.WebView
import androidx.webkit.WebViewCompat
import com.webmini.app.SiteConfig

/**
 * Starts WebView work that would otherwise land on the first Activity frame.
 *
 * Safe Browsing initialization is asynchronous. Provider load (CookieManager)
 * is posted to the main looper so [android.app.Application.onCreate] can
 * return, and every step swallows its own failures: a missing or broken
 * WebView must never crash process start.
 */
internal object WebViewWarmup {

    private const val TAG = SiteConfig.LOG_TAG

    fun start(context: Context) {
        val app = context.applicationContext
        startSafeBrowsing(app)
        Handler(Looper.getMainLooper()).post { initProvider(app) }
    }

    private fun startSafeBrowsing(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O_MR1) return
        try {
            WebViewCompat.startSafeBrowsing(context) { success ->
                Log.i(TAG, "Safe Browsing warm-up finished: $success")
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Safe Browsing warm-up skipped", t)
        }
    }

    private fun initProvider(context: Context) {
        try {
            CookieManager.getInstance()
        } catch (t: Throwable) {
            Log.w(TAG, "CookieManager warm-up skipped", t)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                WebView.getCurrentWebViewPackage()
            } catch (t: Throwable) {
                Log.w(TAG, "WebView package warm-up skipped", t)
            }
        }
    }
}
