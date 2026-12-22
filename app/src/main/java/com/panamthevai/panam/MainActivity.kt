package com.panamthevai.panam

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class MainActivity : AppCompatActivity() {
    private companion object {
        const val DEFAULT_WEB_URL = "https://github.io"
    }

    private lateinit var urlInput: EditText
    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar
    private lateinit var appConfig: AppConfig

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appConfig = readAppConfig()

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        urlInput = EditText(this).apply {
            setText(appConfig.webUrl)
        }
        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            webViewClient = object : WebViewClient() {
                override fun onReceivedError(
                    view: WebView,
                    request: WebResourceRequest,
                    error: WebResourceError
                ) {
                    if (request.isForMainFrame) {
                        showOfflinePage()
                    }
                }

                override fun onReceivedHttpError(
                    view: WebView,
                    request: WebResourceRequest,
                    errorResponse: android.webkit.WebResourceResponse
                ) {
                    if (request.isForMainFrame) {
                        showOfflinePage()
                    }
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView, newProgress: Int) {
                    progressBar.progress = newProgress
                    progressBar.visibility =
                        if (newProgress < 100) View.VISIBLE else View.GONE
                }
            }
        }
        progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = 0
            visibility = View.GONE
        }
        val openButton = Button(this).apply {
            text = "🌐 OPEN URL"
            setOnClickListener { openLink(urlInput.text.toString()) }
        }

        content.addView(urlInput)
        content.addView(openButton)
        content.addView(progressBar)
        content.addView(webView, LinearLayout.LayoutParams(-1, 0, 1f))

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        root.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))

        val navigation = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(android.graphics.Color.parseColor("#1E293B"))
            setPadding(10, 10, 10, 10)
        }
        val menuButton = Button(this).apply {
            text = "☰ MENU"
            setOnClickListener { showLinksMenu() }
        }
        val backButton = Button(this).apply {
            text = "⬅ BACK"
            setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        }
        val exitButton = Button(this).apply {
            text = "✖ EXIT"
            setOnClickListener { finishAffinity() }
        }
        navigation.addView(menuButton, LinearLayout.LayoutParams(0, -2, 1f))
        navigation.addView(backButton, LinearLayout.LayoutParams(0, -2, 1f))
        navigation.addView(exitButton, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(navigation)
        setContentView(root)

        openLink(appConfig.webUrl)
    }

    private fun readAppConfig(): AppConfig {
        val json = try {
            assets.open("app_config.json").bufferedReader().use {
                JSONObject(it.readText())
            }
        } catch (_: Exception) {
            JSONObject()
        }
        val buttons = if (json.has("buttons")) json.getJSONArray("buttons") else null
        val links = buildList {
            if (buttons != null) {
                for (index in 0 until buttons.length()) {
                    val button = buttons.getJSONObject(index)
                    add(AppLink(button.getString("name"), button.getString("url")))
                }
            }
        }
        val webUrl = if (json.has("web_url")) json.getString("web_url") else DEFAULT_WEB_URL
        return AppConfig(webUrl.ifBlank { DEFAULT_WEB_URL }, links)
    }

    private fun showLinksMenu() {
        val labels = appConfig.links.map { it.name }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("மெனு")
            .setItems(labels) { _, index -> openLink(appConfig.links[index].url) }
            .show()
    }

    private fun openLink(value: String) {
        val url = normalizeUrl(value)
        val uri = Uri.parse(url)
        if (uri.scheme.equals("tel", ignoreCase = true)) {
            startActivity(Intent(Intent.ACTION_DIAL, uri))
            return
        }
        urlInput.setText(url)
        progressBar.progress = 0
        progressBar.visibility = View.VISIBLE
        webView.loadUrl(url)
    }

    private fun showOfflinePage() {
        progressBar.visibility = View.GONE
        val offlineHtml = """
            <!doctype html>
            <html>
            <head>
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <style>
                    body { margin: 0; min-height: 100vh; display: grid; place-items: center;
                           background: #f1f5f9; color: #1e293b; font-family: sans-serif; text-align: center; }
                    .card { max-width: 420px; padding: 32px; }
                    .icon { font-size: 56px; }
                    h1 { margin-bottom: 8px; }
                    p { color: #64748b; }
                </style>
            </head>
            <body>
                <div class="card">
                    <div class="icon">📴</div>
                    <h1>இணைய இணைப்பு இல்லை</h1>
                    <p>இணைப்பைச் சரிபார்த்து மீண்டும் முயற்சிக்கவும்.</p>
                </div>
            </body>
            </html>
        """.trimIndent()
        webView.loadDataWithBaseURL(null, offlineHtml, "text/html", "UTF-8", null)
    }

    private fun normalizeUrl(value: String): String {
        val url = value.trim()
        return if (url.startsWith("http://", ignoreCase = true) ||
            url.startsWith("https://", ignoreCase = true) ||
            url.startsWith("tel:", ignoreCase = true)
        ) {
            url
        } else {
            "https://$url"
        }
    }

    private data class AppConfig(val webUrl: String, val links: List<AppLink>)

    private data class AppLink(val name: String, val url: String)
}
