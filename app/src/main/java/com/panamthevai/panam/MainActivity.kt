package com.panamthevai.panam

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class MainActivity : AppCompatActivity() {
    private lateinit var urlInput: EditText
    private lateinit var webView: WebView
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
            webViewClient = WebViewClient()
        }
        val openButton = Button(this).apply {
            text = "🌐 OPEN URL"
            setOnClickListener { openLink(urlInput.text.toString()) }
        }

        content.addView(urlInput)
        content.addView(openButton)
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
        val json = assets.open("app_config.json").bufferedReader().use {
            JSONObject(it.readText())
        }
        val buttons = json.getJSONArray("buttons")
        val links = buildList {
            for (index in 0 until buttons.length()) {
                val button = buttons.getJSONObject(index)
                add(AppLink(button.getString("name"), button.getString("url")))
            }
        }
        return AppConfig(json.getString("web_url"), links)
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
        webView.loadUrl(url)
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
