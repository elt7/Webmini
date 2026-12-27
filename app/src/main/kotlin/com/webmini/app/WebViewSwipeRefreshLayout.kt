package com.webmini.app

import android.content.Context
import android.util.AttributeSet
import android.webkit.WebView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

/**
 * Pull-to-refresh that only starts when the page (and Gemini's inner chat
 * scroller) are at the top. [pageCanScrollUp] is reported from the injected
 * page script; [blocked] is true while a popup or the loading overlay is up.
 */
internal class WebViewSwipeRefreshLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : SwipeRefreshLayout(context, attrs) {

    var webView: WebView? = null
    var pageCanScrollUp: Boolean = false
    var blocked: Boolean = false

    override fun canChildScrollUp(): Boolean {
        if (blocked) return true
        val view = webView
        if (view != null && (view.scrollY > 0 || view.canScrollVertically(-1))) return true
        if (pageCanScrollUp) return true
        return super.canChildScrollUp()
    }
}
