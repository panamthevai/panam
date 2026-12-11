package com.panamthevai.panam

import android.app.AlertDialog
import android.content.*
import android.graphics.Color
import android.net.Uri
import android.os.*
import android.text.TextUtils
import android.view.Gravity
import android.webkit.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {
    private lateinit var webView: WebView
    private lateinit var topBar: LinearLayout
    private lateinit var tickerText: TextView
    private lateinit var dynamicBtnBar: LinearLayout
    private lateinit var bottomBar: LinearLayout
    private lateinit var titleText: TextView
    private lateinit var prefs: SharedPreferences

    private var homeUrl = "https://github.io"
    private val jsonUrl = "https://githubusercontent.com"
    private val colors = listOf("#1E88E5", "#43A047", "#8E24AA", "#E53935", "#FB8C00", "#00897B", "#3949AB")
    private var colorIndex = 0
    private val currentVersion = 6

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        prefs = getSharedPreferences("panam_live_studio", MODE_PRIVATE)

        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        topBar = LinearLayout(this).apply {
            setBackgroundColor(Color.parseColor(colors[0]))
            setPadding(20, 20, 20, 20)
            gravity = Gravity.CENTER_VERTICAL
        }

        val logoIcon = ImageView(this).apply {
            setImageResource(R.drawable.ic_launcher_fg)
            layoutParams = LinearLayout.LayoutParams(75, 75)
        }

        titleText = TextView(this).apply {
            text = "  Panam Public Service"
            setTextColor(Color.WHITE)
            textSize = 17f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val studioBtn = Button(this).apply {
            text = "🛠️ Studio"
            textSize = 11f
            setOnClickListener { openLiveStudio() }
        }

        val colorBtn = Button(this).apply {
            text = "🎨"
            textSize = 12f
            setOnClickListener {
                colorIndex = (colorIndex + 1) % colors.size
                applyThemeColor(colors[colorIndex])
            }
        }

        topBar.addView(logoIcon)
        topBar.addView(titleText)
        topBar.addView(studioBtn)
        topBar.addView(colorBtn)

        tickerText = TextView(this).apply {
            text = "🔴 நேரலை: Panam 24/7 பொதுச் சேவை மையம் செயல்படுகிறது..."
            setBackgroundColor(Color.parseColor("#FFF8E1"))
            setTextColor(Color.parseColor("#D84315"))
            textSize = 13f
            setPadding(16, 10, 16, 10)
            isSingleLine = true
            ellipsize = TextUtils.TruncateAt.MARQUEE
            marqueeRepeatLimit = -1
            isSelected = true
        }

        val hScroll = HorizontalScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#E3F2FD"))
            setPadding(10, 8, 10, 8)
            isHorizontalScrollBarEnabled = false
        }
        dynamicBtnBar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        hScroll.addView(dynamicBtnBar)

        webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val u = request?.url.toString()
                    if (u.startsWith("tel:") || u.startsWith("whatsapp:") || u.contains("wa.me")) {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(u)))
                        return true
                    }
                    return false
                }
            }
        }

        bottomBar = LinearLayout(this).apply {
            setBackgroundColor(Color.parseColor(colors[0]))
            setPadding(6, 10, 6, 10)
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
        root.addView(tickerText)
        root.addView(hScroll)
        root.addView(webView)
        root.addView(bottomBar)
        setContentView(root)

        val savedLocal = prefs.getString("local_config", null)
        if (savedLocal != null) {
            applyJsonConfig(JSONObject(savedLocal), false)
        } else {
            webView.loadUrl(homeUrl)
        }

        val svc = Intent(this, PublicBackgroundService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(svc) else startService(svc)

        syncConfig(false)
    }

    private fun applyThemeColor(hex: String) {
        try {
            val c = Color.parseColor(hex)
            topBar.setBackgroundColor(c)
            bottomBar.setBackgroundColor(c)
        } catch (_: Exception) {}
    }

    private fun openLiveStudio() {
        val options = arrayOf(
            "➕ புதிய பொத்தான் சேர் (0 MB Live Test)",
            "🗑️ பொத்தான்களை நீக்கு / Reset செய்",
            "📢 ஓடும் செய்தி (Ticker) மாற்று",
            "🌐 முகப்பு URL மாற்று",
            "📋 All OK! Config-ஐ Copy செய்",
            "🔄 GitHub நேரலை நிலைக்கு மாற்று (Reset)"
        )
        AlertDialog.Builder(this)
            .setTitle("🛠️ Live Studio (Build இல்லாமல் சோதனை)")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> addLocalButton()
                    1 -> clearLocalButtons()
                    2 -> editLocalTicker()
                    3 -> askCustomUrl()
                    4 -> copyLocalConfig()
                    5 -> {
                        prefs.edit().remove("local_config").apply()
                        syncConfig(true)
                    }
                }
            }.show()
    }

    private fun getWorkingJson(): JSONObject {
        val s = prefs.getString("local_config", null)
        return if (s != null) JSONObject(s) else JSONObject().apply {
            put("app_name", titleText.text.toString().trim())
            put("ticker_text", tickerText.text.toString())
            put("web_url", homeUrl)
            put("theme_color", colors[colorIndex])
            put("buttons", JSONArray())
        }
    }

    private fun saveAndApplyLocal(json: JSONObject) {
        prefs.edit().putString("local_config", json.toString()).apply()
        applyJsonConfig(json, false)
        Toast.makeText(this, "✅ மாற்றம் உடனடியாகப் பொருத்தப்பட்டது! (0 MB செலவு)", Toast.LENGTH_SHORT).show()
    }

    private fun addLocalButton() {
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 20, 40, 10) }
        val nameIn = EditText(this).apply { hint = "பொத்தான் பெயர் (எ.கா: 🆕 புதிய சேவை)" }
        val urlIn = EditText(this).apply { hint = "இணைப்பு (https://... அல்லது tel:108)" }
        layout.addView(nameIn); layout.addView(urlIn)

        AlertDialog.Builder(this)
            .setTitle("புதிய பொத்தான் (Live Test)")
            .setView(layout)
            .setPositiveButton("சேர் & Play") { _, _ ->
                val json = getWorkingJson()
                val arr = json.optJSONArray("buttons") ?: JSONArray()
                arr.put(JSONObject().apply {
                    put("name", nameIn.text.toString().ifEmpty { "🆕 சேவை" })
                    put("url", urlIn.text.toString().ifEmpty { homeUrl })
                })
                json.put("buttons", arr)
                saveAndApplyLocal(json)
            }.show()
    }

    private fun clearLocalButtons() {
        val json = getWorkingJson()
        json.put("buttons", JSONArray())
        saveAndApplyLocal(json)
    }

    private fun editLocalTicker() {
        val input = EditText(this).apply { setText(tickerText.text.toString()) }
        AlertDialog.Builder(this)
            .setTitle("ஓடும் செய்தி (Ticker) மாற்று")
            .setView(input)
            .setPositiveButton("மாற்று") { _, _ ->
                val json = getWorkingJson()
                json.put("ticker_text", input.text.toString())
                saveAndApplyLocal(json)
            }.show()
    }

    private fun copyLocalConfig() {
        val data = getWorkingJson().toString(2)
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("app_config", data))
        Toast.makeText(this, "📋 Copy ஆகிவிட்டது! Termux அல்லது GitHub-ல் Paste செய்யலாம்.", Toast.LENGTH_LONG).show()
    }

    private fun showMenu() {
        val items = arrayOf(
            "🛠️ Live Studio (Build இல்லாமல் புதிய வசதி சேர்க்க)",
            "🔄 GitHub நேரலைத் தகவல் Sync",
            "📤 நண்பர்களுக்கு App பகிர் (Share)",
            "⬆️ App Upgrade சரிபார்",
            "❌ வெளியேறு (Exit)"
        )
        AlertDialog.Builder(this)
            .setTitle("Panam சேவை பட்டி (Menu)")
            .setItems(items) { _, which ->
                when (which) {
                    0 -> openLiveStudio()
                    1 -> syncConfig(true)
                    2 -> {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Panam 24/7 Public Service App: $homeUrl")
                        }
                        startActivity(Intent.createChooser(sendIntent, "பகிர்க"))
                    }
                    3 -> syncConfig(true)
                    4 -> finishAffinity()
                }
            }.show()
    }

    private fun askCustomUrl() {
        val input = EditText(this).apply { setText(homeUrl) }
        AlertDialog.Builder(this)
            .setTitle("புதிய இணையதள முகவரி (URL)")
            .setView(input)
            .setPositiveButton("திற") { _, _ ->
                val json = getWorkingJson()
                json.put("web_url", input.text.toString())
                saveAndApplyLocal(json)
            }.show()
    }

    private fun applyJsonConfig(json: JSONObject, checkUpgrade: Boolean) {
        val newName = json.optString("app_name", "Panam Public Service")
        val newTicker = json.optString("ticker_text", "")
        val newUrl = json.optString("web_url", homeUrl)
        val newColor = json.optString("theme_color", "#1E88E5")
        val latestVer = json.optInt("version_code", currentVersion)
        val apkUrl = json.optString("apk_url", "")
        val btns = json.optJSONArray("buttons")

        titleText.text = "  $newName"
        if (newTicker.isNotEmpty()) tickerText.text = newTicker
        applyThemeColor(newColor)

        if (btns != null) {
            dynamicBtnBar.removeAllViews()
            for (i in 0 until btns.length()) {
                val bObj = btns.getJSONObject(i)
                val bName = bObj.optString("name", "Button")
                val bUrl = bObj.optString("url", homeUrl)
                val btn = Button(this).apply {
                    text = bName
                    textSize = 12f
                    setOnClickListener {
                        if (bUrl.startsWith("tel:") || bUrl.startsWith("whatsapp:") || bUrl.contains("wa.me")) {
                            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(bUrl)))
                        } else {
                            webView.loadUrl(bUrl)
                        }
                    }
                }
                dynamicBtnBar.addView(btn)
            }
        }

        if (newUrl.isNotEmpty()) {
            homeUrl = newUrl
            webView.loadUrl(homeUrl)
        }

        if (checkUpgrade && latestVer > currentVersion && apkUrl.isNotEmpty()) {
            AlertDialog.Builder(this)
                .setTitle("புதிய அப்டேட் உள்ளது! (v$latestVer)")
                .setMessage("புதிய வசதிகளுடன் கூடிய APK-ஐ பதிவிறக்கம் செய்யலாமா?")
                .setPositiveButton("Update செய்") { _, _ ->
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl)))
                }
                .setNegativeButton("பிறகு", null)
                .show()
        }
    }

    private fun syncConfig(manual: Boolean) {
        thread {
            try {
                val json = JSONObject(URL(jsonUrl).readText())
                runOnUiThread {
                    prefs.edit().putString("local_config", json.toString()).apply()
                    applyJsonConfig(json, true)
                    if (manual) Toast.makeText(this, "✅ நேரலைத் தகவல்கள் புதுப்பிக்கப்பட்டன!", Toast.LENGTH_SHORT).show()
                }
            } catch (_: Exception) {}
        }
    }
}
