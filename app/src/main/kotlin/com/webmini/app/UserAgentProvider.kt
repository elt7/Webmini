package com.webmini.app

import android.content.Context
import android.webkit.WebSettings

/**
 * Builds the User-Agent the WebView (and native downloads) send to Gemini.
 *
 * Reads the device WebView's default UA so the Chromium version matches the
 * installed provider, then strips the tokens that mark it as an embedded
 * WebView. A blank or throwing default falls back to [UserAgentSanitizer.FALLBACK].
 */
internal object UserAgentProvider {

    fun forWebView(context: Context): String {
        val raw = try {
            WebSettings.getDefaultUserAgent(context)
        } catch (_: Throwable) {
            null
        }
        return UserAgentSanitizer.sanitize(raw)
    }
}
