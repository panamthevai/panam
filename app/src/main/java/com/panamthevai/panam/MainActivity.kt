package com.panamthevai.panam

import android.app.AlertDialog
import android.content.*
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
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
    private lateinit var logoBtn: TextView
    private lateinit var prefs: SharedPreferences

    private var homeUrl = "https://panamthevai.github.io/panam/"
    private val jsonUrl = "https://raw.githubusercontent.com/panamthevai/panam/main/app_config.json"
    private val btnColors = listOf("#E53935", "#8E24AA", "#1E88E5", "#00897B", "#43A047", "#FB8C00", "#D81B60", "#3949AB")
    private val logos = listOf("🏛️", "💰", "📢", "🇮🇳", "⭐", "🛡️", "🌐", "🚀", "🤝", "💡")
    private var colorIndex = 0
    private val currentVersion = 7

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        prefs = getSharedPreferences("panam_live_studio", MODE_PRIVATE)

        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        topBar = LinearLayout(this).apply {
            setBackgroundColor(Color.parseColor(btnColors[2]))
            setPadding(18, 18, 18, 18)
            gravity = Gravity.CENTER_VERTICAL
        }

        logoBtn = TextView(this).apply {
            text = "🏛️"
            textSize = 26f
            setPadding(12, 6, 12, 6)
            background = roundBg("#FFFFFF", 20f)
            setOnClickListener { changeLogoDialog() }
        }

        titleText = TextView(this).apply {
            text = "  Panam Public Service"
            setTextColor(Color.WHITE)
            textSize = 16f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { editTextProp("app_name", "App பெயர் மாற்று", titleText.text.toString().trim()) }
        }

        val studioBtn = Button(this).apply {
            text = "🛠️ Studio"
            textSize = 11f
            setTextColor(Color.WHITE)
            background = roundBg("#FF6F00", 16f)
            setOnClickListener { openLiveStudio20() }
        }

        val threeDotsBtn = Button(this).apply {
            text = "⋮"
            textSize = 20f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.TRANSPARENT)
            layoutParams = LinearLayout.LayoutParams(90, LinearLayout.LayoutParams.WRAP_CONTENT)
            setOnClickListener { showThreeDotsMenu() }
        }

        topBar.addView(logoBtn); topBar.addView(titleText); topBar.addView(studioBtn); topBar.addView(threeDotsBtn)

        tickerText = TextView(this).apply {
            text = "🔴 நேரலை: Panam 24/7 பொதுச் சேவை மையம் • எல்லாவற்றையும் மாற்ற ⋮ அல்லது Studio தொடவும்!"
            setBackgroundColor(Color.parseColor("#FFEB3B"))
            setTextColor(Color.parseColor("#B71C1C"))
            textSize = 13f
            setPadding(16, 10, 16, 10)
            isSingleLine = true
            ellipsize = TextUtils.TruncateAt.MARQUEE
            marqueeRepeatLimit = -1
            isSelected = true
            setOnClickListener { editTextProp("ticker_text", "ஓடும் செய்தி மாற்று", text.toString()) }
        }

        val hScroll = HorizontalScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#F3E5F5"))
            setPadding(10, 10, 10, 10)
            isHorizontalScrollBarEnabled = false
        }
        dynamicBtnBar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        hScroll.addView(dynamicBtnBar)

        webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val u = request?.url.toString()
                    if (!u.startsWith("http")) {
                        try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(u))) } catch (_: Exception) {}
                        return true
                    }
                    return false
                }
            }
        }

        bottomBar = LinearLayout(this).apply {
            setBackgroundColor(Color.parseColor("#263238"))
            setPadding(8, 10, 8, 10)
        }

        fun navBtn(label: String, bgHex: String, action: () -> Unit): Button {
            return Button(this).apply {
                text = label
                textSize = 10f
                setTextColor(Color.WHITE)
                background = roundBg(bgHex, 14f)
                val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                lp.setMargins(6, 0, 6, 0)
                layoutParams = lp
                setOnClickListener { action() }
            }
        }

        bottomBar.addView(navBtn("☰ Menu", "#E53935") { showThreeDotsMenu() })
        bottomBar.addView(navBtn("🏠 Home", "#1E88E5") { webView.loadUrl(homeUrl) })
        bottomBar.addView(navBtn("🔄 Sync", "#43A047") { syncConfig(true) })
        bottomBar.addView(navBtn("⬅ Back", "#8E24AA") { if (webView.canGoBack()) webView.goBack() })
        bottomBar.addView(navBtn("❌ Exit", "#D84315") { finishAffinity() })

        root.addView(topBar); root.addView(tickerText); root.addView(hScroll); root.addView(webView); root.addView(bottomBar)
        setContentView(root)

        val savedLocal = prefs.getString("local_config", null)
        if (savedLocal != null) applyJsonConfig(JSONObject(savedLocal), false) else webView.loadUrl(homeUrl)

        val svc = Intent(this, PublicBackgroundService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(svc) else startService(svc)
        syncConfig(false)
    }

    private fun roundBg(hex: String, radius: Float): GradientDrawable {
        return GradientDrawable().apply { setColor(Color.parseColor(hex)); cornerRadius = radius }
    }

    private fun showThreeDotsMenu() {
        val menuItems = arrayOf(
            "🛠️ Live Studio (20+ புதிய வசதிகள் சேர்க்க)",
            "🖼️ Logo மாற்று (Change Logo)",
            "🎨 நிறம் மாற்று (Change Multi-Colour)",
            "🔄 GitHub நேரலை Sync செய்",
            "📤 App பகிர் (Share App)",
            "🗑️ Cache சுத்தம் செய் (Clear Cache)",
            "ℹ️ App விவரம் (About)",
            "❌ வெளியேறு (Exit)"
        )
        AlertDialog.Builder(this).setTitle("⋮ Panam முதன்மை பட்டி (Menu)").setItems(menuItems) { _, which ->
            when (which) {
                0 -> openLiveStudio20()
                1 -> changeLogoDialog()
                2 -> { colorIndex = (colorIndex + 1) % btnColors.size; applyThemeColor(btnColors[colorIndex]) }
                3 -> syncConfig(true)
                4 -> startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"; putExtra(Intent.EXTRA_TEXT, "Panam 24/7 App: $homeUrl")
                }, "பகிர்க"))
                5 -> { webView.clearCache(true); Toast.makeText(this, "Cache சுத்தம் செய்யப்பட்டது!", Toast.LENGTH_SHORT).show() }
                6 -> AlertDialog.Builder(this).setTitle("Panam 24/7").setMessage("Version 7.0 • 24/7 Public Service").setPositiveButton("OK", null).show()
                7 -> finishAffinity()
            }
        }.show()
    }

    private fun openLiveStudio20() {
        val options20 = arrayOf(
            "1. ➕ புதிய பொத்தான் சேர் (Add Custom Button)",
            "2. 🖼️ Logo ஐகான் மாற்று (Change Logo)",
            "3. 🏷️ App பெயர் மாற்று (Change Title)",
            "4. 🎨 மேல் & கீழ் நிறம் மாற்று (Theme Colour)",
            "5. 📢 ஓடும் செய்தி (Ticker Text) மாற்று",
            "6. 🟨 Ticker பின்னணி நிறம் மாற்று",
            "7. 🌐 முகப்பு இணையதளம் (Home URL) மாற்று",
            "8. 📞 அவசர அழைப்பு (Call 108) பொத்தான் சேர்",
            "9. 💬 WhatsApp உதவி பொத்தான் சேர்",
            "10. 🏛️ அரசு சேவை (TN Gov) பொத்தான் சேர்",
            "11. 📰 தினசரி செய்திகள் பொத்தான் சேர்",
            "12. 🌤️ வானிலை தகவல் பொத்தான் சேர்",
            "13. 🚂 ரயில் நேரம் (IRCTC) பொத்தான் சேர்",
            "14. 🏥 மருத்துவ உதவி பொத்தான் சேர்",
            "15. ⚡ மின்சார வாரியம் (TNEB) பொத்தான் சேர்",
            "16. 🔍 Google தேடல் பொத்தான் சேர்",
            "17. 🗑️ கடைசி பொத்தானை நீக்கு (Remove Last)",
            "18. 🧹 அனைத்து பொத்தான்களையும் நீக்கு (Clear All)",
            "19. 📋 All OK! Config Copy செய் (GitHub-ல் போட)",
            "20. 🔄 GitHub நேரலை நிலைக்கு மாற்று (Reset)"
        )
        AlertDialog.Builder(this).setTitle("🛠️ Live Studio (20+ Options - 0 MB Test)").setItems(options20) { _, which ->
            when (which) {
                0 -> addCustomBtnDialog()
                1 -> changeLogoDialog()
                2 -> editTextProp("app_name", "புதிய App பெயர்", titleText.text.toString().trim())
                3 -> { colorIndex = (colorIndex + 1) % btnColors.size; val j = getWorkingJson(); j.put("theme_color", btnColors[colorIndex]); saveAndApplyLocal(j) }
                4 -> editTextProp("ticker_text", "புதிய ஓடும் செய்தி", tickerText.text.toString())
                5 -> { val j = getWorkingJson(); j.put("ticker_bg", btnColors[(colorIndex + 3) % btnColors.size]); saveAndApplyLocal(j) }
                6 -> editTextProp("web_url", "புதிய Home URL (https://...)", homeUrl)
                7 -> quickAddBtn("🚑 108 உதவி", "tel:108")
                8 -> quickAddBtn("💬 WhatsApp", "https://wa.me")
                9 -> quickAddBtn("🏛️ அரசு சேவை", "https://tn.gov.in")
                10 -> quickAddBtn("📰 செய்திகள்", "https://google.com")
                11 -> quickAddBtn("🌤️ வானிலை", "https://accuweather.com")
                12 -> quickAddBtn("🚂 ரயில்", "https://irctc.co.in")
                13 -> quickAddBtn("🏥 மருத்துவம்", "https://nhp.gov.in")
                14 -> quickAddBtn("⚡ TNEB", "https://tangedco.org")
                15 -> quickAddBtn("🔍 Google", "https://google.com")
                16 -> removeLastBtn()
                17 -> { val j = getWorkingJson(); j.put("buttons", JSONArray()); saveAndApplyLocal(j) }
                18 -> copyLocalConfig()
                19 -> { prefs.edit().remove("local_config").apply(); syncConfig(true) }
            }
        }.show()
    }

    private fun changeLogoDialog() {
        AlertDialog.Builder(this).setTitle("🖼️ புதிய Logo தேர்ந்தெடுக்கவும்").setItems(logos.toTypedArray()) { _, i ->
            val j = getWorkingJson(); j.put("logo_icon", logos[i]); saveAndApplyLocal(j)
        }.show()
    }

    private fun quickAddBtn(name: String, url: String) {
        val j = getWorkingJson(); val arr = j.optJSONArray("buttons") ?: JSONArray()
        arr.put(JSONObject().apply { put("name", name); put("url", url) })
        j.put("buttons", arr); saveAndApplyLocal(j)
    }

    private fun removeLastBtn() {
        val j = getWorkingJson(); val arr = j.optJSONArray("buttons") ?: JSONArray()
        if (arr.length() > 0) arr.remove(arr.length() - 1)
        j.put("buttons", arr); saveAndApplyLocal(j)
    }

    private fun editTextProp(key: String, title: String, current: String) {
        val input = EditText(this).apply { setText(current) }
        AlertDialog.Builder(this).setTitle(title).setView(input).setPositiveButton("சேமி") { _, _ ->
            val j = getWorkingJson(); j.put(key, input.text.toString()); saveAndApplyLocal(j)
        }.show()
    }

    private fun getWorkingJson(): JSONObject {
        val s = prefs.getString("local_config", null)
        return if (s != null) JSONObject(s) else JSONObject().apply {
            put("app_name", titleText.text.toString().trim()); put("logo_icon", logoBtn.text.toString())
            put("ticker_text", tickerText.text.toString()); put("web_url", homeUrl)
            put("theme_color", btnColors[colorIndex]); put("buttons", JSONArray())
        }
    }

    private fun saveAndApplyLocal(json: JSONObject) {
        prefs.edit().putString("local_config", json.toString()).apply()
        applyJsonConfig(json, false)
        Toast.makeText(this, "✅ மாற்றம் உடனடியாகப் பொருத்தப்பட்டது!", Toast.LENGTH_SHORT).show()
    }

    private fun addCustomBtnDialog() {
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 20, 40, 10) }
        val nameIn = EditText(this).apply { hint = "பொத்தான் பெயர் (எ.கா: 🆕 சேவை)" }
        val urlIn = EditText(this).apply { hint = "இணைப்பு (https://...)" }
        layout.addView(nameIn); layout.addView(urlIn)
        AlertDialog.Builder(this).setTitle("புதிய பொத்தான்").setView(layout).setPositiveButton("சேர்") { _, _ ->
            quickAddBtn(nameIn.text.toString().ifEmpty { "🆕 சேவை" }, urlIn.text.toString().ifEmpty { homeUrl })
        }.show()
    }

    private fun copyLocalConfig() {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("app_config", getWorkingJson().toString(2)))
        Toast.makeText(this, "📋 Copy ஆகிவிட்டது!", Toast.LENGTH_LONG).show()
    }

    private fun applyThemeColor(hex: String) {
        try { topBar.setBackgroundColor(Color.parseColor(hex)) } catch (_: Exception) {}
    }

    private fun applyJsonConfig(json: JSONObject, checkUpgrade: Boolean) {
        titleText.text = "  " + json.optString("app_name", "Panam Public Service")
        logoBtn.text = json.optString("logo_icon", "🏛️")
        val t = json.optString("ticker_text", ""); if (t.isNotEmpty()) tickerText.text = t
        val tBg = json.optString("ticker_bg", "")
        if (tBg.isNotEmpty()) try { tickerText.setBackgroundColor(Color.parseColor(tBg)); tickerText.setTextColor(Color.WHITE) } catch (_: Exception) {}
        applyThemeColor(json.optString("theme_color", "#1E88E5"))

        val btns = json.optJSONArray("buttons")
        if (btns != null) {
            dynamicBtnBar.removeAllViews()
            for (i in 0 until btns.length()) {
                val bObj = btns.getJSONObject(i)
                val bName = bObj.optString("name", "Button"); val bUrl = bObj.optString("url", homeUrl)
                val btn = Button(this).apply {
                    text = bName; textSize = 12f; setTextColor(Color.WHITE)
                    background = roundBg(btnColors[i % btnColors.size], 20f)
                    val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                    lp.setMargins(8, 0, 8, 0); layoutParams = lp; setPadding(24, 10, 24, 10)
                    setOnClickListener {
                        if (!bUrl.startsWith("http")) startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(bUrl)))
                        else webView.loadUrl(bUrl)
                    }
                }
                dynamicBtnBar.addView(btn)
            }
        }
        val newUrl = json.optString("web_url", homeUrl)
        if (newUrl.isNotEmpty()) { homeUrl = newUrl; webView.loadUrl(homeUrl) }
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
