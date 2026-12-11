package com.panamthevai.panam

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.*
import android.view.Gravity
import android.webkit.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {
    private lateinit var webView: WebView
    private lateinit var topBar: LinearLayout
    private lateinit var dynamicBtnBar: LinearLayout
    private lateinit var bottomBar: LinearLayout
    private lateinit var titleText: TextView
    private var homeUrl = "https://panamthevai.github.io/panam/"
    private val colors = listOf("#1E88E5", "#43A047", "#8E24AA", "#E53935", "#FB8C00", "#00897B")
    private var colorIndex = 0
    private val currentVersion = 3

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()

        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        topBar = LinearLayout(this).apply {
            setBackgroundColor(Color.parseColor(colors[0]))
            setPadding(24, 24, 24, 24)
            gravity = Gravity.CENTER_VERTICAL
        }

        val logoIcon = ImageView(this).apply {
            setImageResource(R.drawable.ic_launcher_fg)
            layoutParams = LinearLayout.LayoutParams(80, 80)
        }

        titleText = TextView(this).apply {
            text = "  Panam Public Service"
            setTextColor(Color.WHITE)
            textSize = 18f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val colorBtn = Button(this).apply {
            text = "🎨 நிறம்"
            setOnClickListener {
                colorIndex = (colorIndex + 1) % colors.size
                val c = Color.parseColor(colors[colorIndex])
                topBar.setBackgroundColor(c)
                bottomBar.setBackgroundColor(c)
            }
        }

        topBar.addView(logoIcon)
        topBar.addView(titleText)
        topBar.addView(colorBtn)

        val hScroll = HorizontalScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#E3F2FD"))
            setPadding(12, 8, 12, 8)
        }
        dynamicBtnBar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        hScroll.addView(dynamicBtnBar)

        webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = WebViewClient()
            loadUrl(homeUrl)
        }

        bottomBar = LinearLayout(this).apply {
            setBackgroundColor(Color.parseColor(colors[0]))
            setPadding(8, 12, 8, 12)
        }

        fun navBtn(label: String, action: () -> Unit): Button {
            return Button(this).apply {
                text = label
                textSize = 11f
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.TRANSPARENT)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                setOnClickListener { action() }
            }
        }

        bottomBar.addView(navBtn("☰ Menu") { showMenu() })
        bottomBar.addView(navBtn("🏠 Home") { webView.loadUrl(homeUrl) })
        bottomBar.addView(navBtn("🔄 Sync") { syncConfig(true) })
        bottomBar.addView(navBtn("⬅ Back") { if (webView.canGoBack()) webView.goBack() })
        bottomBar.addView(navBtn("❌ Exit") { finishAffinity() })

        root.addView(topBar)
        root.addView(hScroll)
        root.addView(webView)
        root.addView(bottomBar)
        setContentView(root)

        val svc = Intent(this, PublicBackgroundService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(svc) else startService(svc)

        syncConfig()
    }

    private fun showMenu() {
        val items = arrayOf("🔄 புதிய தகவல் & பொத்தான்கள் Sync", "🌐 இணையதள URL மாற்று", "⬆️ App Upgrade சரிபார்", "❌ வெளியேறு (Exit)")
        AlertDialog.Builder(this)
            .setTitle("Panam சேவை பட்டி (Menu)")
            .setItems(items) { _, which ->
                when (which) {
                    0 -> syncConfig(true)
                    1 -> askCustomUrl()
                    2 -> syncConfig(true)
                    3 -> finishAffinity()
                }
            }.show()
    }

    private fun askCustomUrl() {
        val input = EditText(this).apply { setText(homeUrl) }
        AlertDialog.Builder(this)
            .setTitle("புதிய இணையதள முகவரி (URL)")
            .setView(input)
            .setPositiveButton("திற") { _, _ ->
                homeUrl = input.text.toString()
                webView.loadUrl(homeUrl)
            }.show()
    }

    private fun syncConfig(manual: Boolean = false) {
        thread {
            try {
                val jsonUrl = "https://raw." + "https://raw.githubusercontent.com/panamthevai/panam/main/app_config.json"
                val json = JSONObject(URL(jsonUrl).readText())
                val newName = json.optString("app_name", "Panam Public Service")
                val newUrl = json.optString("web_url", homeUrl)
                val newColor = json.optString("theme_color", "#1E88E5")
                val latestVer = json.optInt("version_code", currentVersion)
                val apkUrl = json.optString("apk_url", "")
                val btns = json.optJSONArray("buttons")

                runOnUiThread {
                    titleText.text = "  $newName"
                    try {
                        val c = Color.parseColor(newColor)
                        topBar.setBackgroundColor(c)
                        bottomBar.setBackgroundColor(c)
                    } catch (_: Exception) {}

                    if (btns != null) {
                        dynamicBtnBar.removeAllViews()
                        for (i in 0 until btns.length()) {
                            val bObj = btns.getJSONObject(i)
                            val bName = bObj.optString("name", "Button")
                            val bUrl = bObj.optString("url", homeUrl)
                            val btn = Button(this).apply {
                                text = bName
                                textSize = 12f
                                setOnClickListener { webView.loadUrl(bUrl) }
                            }
                            dynamicBtnBar.addView(btn)
                        }
                    }

                    if (newUrl != homeUrl) {
                        homeUrl = newUrl
                        webView.loadUrl(homeUrl)
                    }

                    if (latestVer > currentVersion && apkUrl.isNotEmpty()) {
                        AlertDialog.Builder(this)
                            .setTitle("புதிய அப்டேட் உள்ளது! (v$latestVer)")
                            .setMessage("புதிய வசதிகளுடன் கூடிய APK-ஐ பதிவிறக்கம் செய்யலாமா?")
                            .setPositiveButton("Update செய்") { _, _ ->
                                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl)))
                            }
                            .setNegativeButton("பிறகு", null)
                            .show()
                    } else if (manual) {
                        Toast.makeText(this, "புதிய தகவல்கள் & பொத்தான்கள் புதுப்பிக்கப்பட்டன!", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (_: Exception) {}
        }
    }
}
