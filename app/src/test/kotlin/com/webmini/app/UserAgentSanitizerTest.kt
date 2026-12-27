package com.webmini.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UserAgentSanitizerTest {

    @Test
    fun standardAndroidWebViewUa_stripsWvAndVersion_keepsChromeVersion() {
        val raw =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8 Build/AP1A.240505.004; wv) " +
                "AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/131.0.6778.135 Mobile Safari/537.36"
        val sanitized = UserAgentSanitizer.sanitize(raw)
        assertEquals(
            "Mozilla/5.0 (Linux; Android 14; Pixel 8 Build/AP1A.240505.004) " +
                "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.6778.135 Mobile Safari/537.36",
            sanitized,
        )
        assertFalse(sanitized.contains("; wv"))
        assertFalse(sanitized.contains("Version/"))
        assertTrue(sanitized.contains("Chrome/131.0.6778.135"))
    }

    @Test
    fun missingWvToken_stillStripsVersionAndKeepsChrome() {
        val raw =
            "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Version/4.0 Chrome/120.0.6099.144 Mobile Safari/537.36"
        val sanitized = UserAgentSanitizer.sanitize(raw)
        assertEquals(
            "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/120.0.6099.144 Mobile Safari/537.36",
            sanitized,
        )
        assertFalse(sanitized.contains("Version/4.0"))
        assertTrue(sanitized.contains("Chrome/120.0.6099.144"))
    }

    @Test
    fun version40Token_isRemovedEvenWithoutWv() {
        val raw =
            "Mozilla/5.0 (Linux; Android 12; SM-G991B) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Version/4.0 Chrome/119.0.6045.163 Mobile Safari/537.36"
        val sanitized = UserAgentSanitizer.sanitize(raw)
        assertFalse(sanitized.contains("Version/4.0"))
        assertTrue(sanitized.contains("Chrome/119.0.6045.163"))
        assertTrue(sanitized.contains("Android 12"))
    }

    @Test
    fun blankFallsBack() {
        assertEquals(UserAgentSanitizer.FALLBACK, UserAgentSanitizer.sanitize(""))
        assertEquals(UserAgentSanitizer.FALLBACK, UserAgentSanitizer.sanitize("   "))
    }

    @Test
    fun nullFallsBack() {
        assertEquals(UserAgentSanitizer.FALLBACK, UserAgentSanitizer.sanitize(null))
    }

    @Test
    fun alreadyChromeLikeUa_isUnchanged() {
        val raw =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
        assertEquals(raw, UserAgentSanitizer.sanitize(raw))
    }
}
