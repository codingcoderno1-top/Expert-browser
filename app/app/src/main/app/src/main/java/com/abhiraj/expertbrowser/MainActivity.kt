
package com.abhiraj.expertbrowser

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color

class MainActivity : Activity() {

    private lateinit var browser: WebView
    private lateinit var addressBar: EditText

    private fun openAddress(value: String) {
        val text = value.trim()
        if (text.isEmpty()) return

        val url = when {
            text.startsWith("https://") || text.startsWith("http://") -> text
            text.contains(" ") || !text.contains(".") ->
                "https://www.google.com/search?q=" +
                java.net.URLEncoder.encode(text, "UTF-8")
            else -> "https://$text"
        }

        browser.loadUrl(url)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(15, 15, 22))
        }

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(6, 8, 6, 8)
        }

        fun makeButton(label: String, action: () -> Unit): Button {
            return Button(this).apply {
                text = label
                textSize = 12f
                setOnClickListener { action() }
            }
        }

        val back = makeButton("‹") {
            if (browser.canGoBack()) browser.goBack()
        }

        val forward = makeButton("›") {
            if (browser.canGoForward()) browser.goForward()
        }

        addressBar = EditText(this).apply {
            hint = "Search or enter website"
            textSize = 14f
            singleLine = true
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setBackgroundColor(Color.rgb(40, 40, 52))
            imeOptions = EditorInfo.IME_ACTION_GO
            setPadding(12, 4, 12, 4)

            setOnEditorActionListener { _, actionId, event ->
                if (actionId == EditorInfo.IME_ACTION_GO ||
                    event?.keyCode == KeyEvent.KEYCODE_ENTER) {
                    openAddress(text.toString())
                    true
                } else false
            }
        }

        val go = makeButton("GO") {
            openAddress(addressBar.text.toString())
        }

        val refresh = makeButton("↻") {
            browser.reload()
        }

        toolbar.addView(back)
        toolbar.addView(forward)
        toolbar.addView(
            addressBar,
            LinearLayout.LayoutParams(0, 48, 1f)
        )
        toolbar.addView(go)
        toolbar.addView(refresh)

        browser = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.mixedContentMode =
                android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest
                ): Boolean = false

                override fun onPageFinished(
                    view: WebView,
                    url: String
                ) {
                    addressBar.setText(url)
                }
            }

            webChromeClient = WebChromeClient()
        }

        root.addView(toolbar)
        root.addView(
            browser,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)

        if (savedInstanceState == null) {
            browser.loadUrl("https://www.google.com")
        } else {
            browser.restoreState(savedInstanceState)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        browser.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (::browser.isInitialized && browser.canGoBack()) {
            browser.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (::browser.isInitialized) {
            browser.destroy()
        }
        super.onDestroy()
    }
}
