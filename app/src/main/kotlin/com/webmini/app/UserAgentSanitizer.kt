package com.webmini.app

/**
 * Turns a stock Android WebView User-Agent into a Chrome-like one.
 *
 * Google treats the `; wv` token and the `Version/<n>` token as "embedded
 * WebView" and can refuse sign-in. Stripping those two tokens keeps the real
 * device Chromium version, Android version and model, so the UA stays honest
 * without looking like a WebView.
 *
 * Pure string logic: no Android APIs, so JVM unit tests can cover it.
 */
internal object UserAgentSanitizer {

    /**
     * Used when [android.webkit.WebSettings.getDefaultUserAgent] throws or
     * returns blank. Modern enough for Gemini and Google sign-in, and free of
     * the WebView tokens.
     */
    const val FALLBACK =
        "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"

    private val VERSION_TOKEN = Regex("""\s*Version/\S+""")
    private val MULTI_SPACE = Regex("""\s{2,}""")

    /**
     * @return a Chrome-like UA, or [FALLBACK] when [raw] is null or blank
     * after sanitization.
     */
    fun sanitize(raw: String?): String {
        if (raw.isNullOrBlank()) return FALLBACK
        var ua = raw.replace("; wv", "")
        ua = VERSION_TOKEN.replace(ua, "")
        ua = MULTI_SPACE.replace(ua, " ").trim()
        ua = ua.replace(" )", ")")
        return ua.ifBlank { FALLBACK }
    }
}
