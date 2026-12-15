package com.adtrafficbot // Apna package name yahan paste karna

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.webkit.WebView
import android.webkit.WebViewClient

class CustomWebView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : WebView(context, attrs, defStyleAttr) {

    init {
        webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                // Hide progress bar when loaded
                parent?.findViewById<ProgressBar>(R.id.progress_bar)?.visibility = android.view.View.GONE
            }
        }
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        // Allow touch events
        isHorizontalScrollBarEnabled = false
        isVerticalScrollBarEnabled = false
    }

    fun startLoading(url: String) {
        visibility = android.view.View.VISIBLE
        parent?.findViewById<ProgressBar>(R.id.progress_bar)?.visibility = android.view.View.VISIBLE
        loadUrl(url)
    }
}
