package com.panamthevai.panam

import android.app.AlertDialog
import android.content.*
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.*
import android.print.PrintManager
import android.speech.tts.TextToSpeech
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.webkit.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.net.URL
import java.util.Locale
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
    private var tts: TextToSpeech? = null
    private var torchOn = false

    private var homeUrl = "https://panamthevai.github.io/panam/"
    private val jsonUrl = "https://raw.githubusercontent.com/panamthevai/panam/main/app_config.json"
    private val btnColors = listOf("#E53935", "#8E24AA", "#1E88E5", "#00897B", "#43A047", "#FB8C00", "#D81B60", "#3949AB")
    private val logos = listOf("🏛️", "💰", "📢", "🇮🇳", "⭐", "🛡️", "🌐", "🚀", "🤝", "💡")
    private var colorIndex = 0
    private var pageBgColor = ""
    private var letterColor = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        prefs = getSharedPreferences("panam_live_studio", MODE_PRIVATE)
        tts = TextToSpeech(this) { if (it == TextToSpeech.SUCCESS) tts?.language = Locale("ta", "IN") }

        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        topBar = LinearLayout(this).apply {
            setBackgroundColor(Color.parseColor(btnColors[2]))
            setPadding(16, 16, 16, 16)
            gravity = Gravity.CENTER_VERTICAL
        }

        logoBtn = TextView(this).apply {
            text = "🏛️"; textSize = 24f; setPadding(10, 4, 10, 4)
            background = roundBg("#FFFFFF", 18f)
            setOnClickListener { changeLogoDialog() }
        }

        titleText = TextView(this).apply {
            text = "  Panam Public Service"; setTextColor(Color.WHITE); textSize = 15f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { editTextProp("app_name", "App பெயர் மாற்று", text.toString().trim()) }
        }

        val studioBtn = Button(this).apply {
            text = "🛠️ Studio"; textSize = 11f; setTextColor(Color.WHITE)
            background = roundBg("#FF6F00", 16f)
            setOnClickListener { openLiveStudioAll() }
        }

        val threeDotsBtn = Button(this).apply {
            text = "⋮"; textSize = 20f; setTextColor(Color.WHITE); setBackgroundColor(Color.TRANSPARENT)
            layoutParams = LinearLayout.LayoutParams(85, LinearLayout.LayoutParams.WRAP_CONTENT)
            setOnClickListener { showThreeDotsMenu() }
        }

        topBar.addView(logoBtn); topBar.addView(titleText); topBar.addView(studioBtn); topBar.addView(threeDotsBtn)

        tickerText = TextView(this).apply {
            text = "🔴 நேரலை: Panam 24/7 பொதுச் சேவை • ⋮ அல்லது Studio தொட்டு Coding, SMS, Email, Colours மாற்றுங்கள்!"
            setBackgroundColor(Color.parseColor("#FFEB3B")); setTextColor(Color.parseColor("#B71C1C"))
            textSize = 13f; setPadding(16, 10, 16, 10); isSingleLine = true
            ellipsize = TextUtils.TruncateAt.MARQUEE; marqueeRepeatLimit = -1; isSelected = true
            setOnClickListener { tts?.speak(text.toString(), TextToSpeech.QUEUE_FLUSH, null, null) }
        }

        val hScroll = HorizontalScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#F3E5F5")); setPadding(10, 10, 10, 10); isHorizontalScrollBarEnabled = false
        }
        dynamicBtnBar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        hScroll.addView(dynamicBtnBar)

        webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            settings.javaScriptEnabled = true; settings.domStorageEnabled = true
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    applyPageAndLetterColors()
                }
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

        bottomBar = LinearLayout(this).apply { setBackgroundColor(Color.parseColor("#263238")); setPadding(6, 10, 6, 10) }

        fun navBtn(label: String, bgHex: String, action: () -> Unit): Button {
            return Button(this).apply {
                text = label; textSize = 10f; setTextColor(Color.WHITE); background = roundBg(bgHex, 14f)
                val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                lp.setMargins(5, 0, 5, 0); layoutParams = lp; setOnClickListener { action() }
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

    private fun applyPageAndLetterColors() {
        if (pageBgColor.isNotEmpty() || letterColor.isNotEmpty()) {
            val bg = if (pageBgColor.isNotEmpty()) pageBgColor else "inherit"
            val fg = if (letterColor.isNotEmpty()) letterColor else "inherit"
            val js = "document.body.style.backgroundColor='$bg'; document.body.style.color='$fg'; document.querySelectorAll('*').forEach(e=>{if('$fg'!=='inherit')e.style.color='$fg';});"
            webView.evaluateJavascript(js, null)
        }
    }

    private fun showThreeDotsMenu() {
        val menuItems = arrayOf(
            "🛠️ Live Studio (All Options & Coding)",
            "💻 புதிய Coding சேர் (Custom HTML/JS)",
            "🎨 Page & Letter Colours மாற்று",
            "✉️ SMS அனுப்பு (Send SMS)",
            "📧 Email அனுப்பு (Send Email)",
            "🔊 செய்தியைப் படி (Voice Read)",
            "🔦 டார்ச் Light (On/Off)",
            "🧮 வட்டி / சதவீத கால்குலேட்டர்",
            "📝 அவசர குறிப்பேடு (Quick Notes)",
            "🖨️ பக்கத்தை PDF ஆக சேமி (Print)",
            "🖥️ முழுத்திரை (Fullscreen Toggle)",
            "❌ வெளியேறு (Exit)"
        )
        AlertDialog.Builder(this).setTitle("⋮ Panam Advance Menu").setItems(menuItems) { _, which ->
            when (which) {
                0 -> openLiveStudioAll()
                1 -> openCustomCodingDialog()
                2 -> openPageLetterColorDialog()
                3 -> sendSmsDialog()
                4 -> sendEmailDialog()
                5 -> tts?.speak(tickerText.text.toString(), TextToSpeech.QUEUE_FLUSH, null, null)
                6 -> toggleTorch()
                7 -> openCalculatorDialog()
                8 -> openNotesDialog()
                9 -> (getSystemService(Context.PRINT_SERVICE) as PrintManager).print("PanamPage", webView.createPrintDocumentAdapter("PanamDoc"), null)
                10 -> { val v = if (topBar.visibility == View.VISIBLE) View.GONE else View.VISIBLE; topBar.visibility = v; bottomBar.visibility = v }
                11 -> finishAffinity()
            }
        }.show()
    }

    private fun openLiveStudioAll() {
        val items = arrayOf(
            "1. 💻 புதிய Coding சேர் (HTML/CSS/JS Run)",
            "2. 🎨 Page & Letter Colours மாற்று",
            "3. ✉️ SMS பொத்தான் சேர் (Add SMS Button)",
            "4. 📧 Email பொத்தான் சேர் (Add Email Button)",
            "5. ➕ புதிய பொத்தான் சேர் (Custom Button)",
            "6. 🖼️ Logo மாற்று (Change Logo)",
            "7. 🏷️ App பெயர் & எழுத்து நிறம் மாற்று",
            "8. 📢 ஓடும் செய்தி (Ticker) மாற்று",
            "9. 🌐 முகப்பு URL மாற்று",
            "10. 🔍 எழுத்து அளவு பெரிதாக்கு (Zoom +)",
            "11. 🔎 எழுத்து அளவு சிறிதாக்கு (Zoom -)",
            "12. 🗑️ கடைசி பொத்தானை நீக்கு",
            "13. 🧹 அனைத்து பொத்தான்களையும் நீக்கு",
            "14. 📋 All OK! Config Copy செய்",
            "15. 🔄 GitHub நேரலை நிலைக்கு மாற்று (Reset)"
        )
        AlertDialog.Builder(this).setTitle("🛠️ Live Studio (0 MB Test)").setItems(items) { _, w ->
            when (w) {
                0 -> openCustomCodingDialog()
                1 -> openPageLetterColorDialog()
                2 -> sendSmsDialog()
                3 -> sendEmailDialog()
                4 -> addCustomBtnDialog()
                5 -> changeLogoDialog()
                6 -> editTextProp("app_name", "புதிய App பெயர்", titleText.text.toString().trim())
                7 -> editTextProp("ticker_text", "புதிய ஓடும் செய்தி", tickerText.text.toString())
                8 -> editTextProp("web_url", "புதிய Home URL", homeUrl)
                9 -> webView.settings.textZoom += 15
                10 -> webView.settings.textZoom -= 15
                11 -> removeLastBtn()
                12 -> { val j = getWorkingJson(); j.put("buttons", JSONArray()); saveAndApplyLocal(j) }
                13 -> copyLocalConfig()
                14 -> { prefs.edit().remove("local_config").apply(); syncConfig(true) }
            }
        }.show()
    }

    private fun openCustomCodingDialog() {
        val codeIn = EditText(this).apply {
            hint = "<h1>வணக்கம்</h1><button onclick=\"alert('OK')\">Click</button>"
            minLines = 4
            setText(prefs.getString("custom_html", ""))
        }
        AlertDialog.Builder(this).setTitle("💻 New Coding சேர் (HTML/JS)").setView(codeIn)
            .setPositiveButton("Run Code") { _, _ ->
                val html = codeIn.text.toString()
                prefs.edit().putString("custom_html", html).apply()
                webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
            }
            .setNeutralButton("JS மட்டும் Run") { _, _ -> webView.evaluateJavascript(codeIn.text.toString(), null) }
            .setNegativeButton("ரத்து", null).show()
    }

    private fun openPageLetterColorDialog() {
        val themes = arrayOf(
            "🌙 Dark Mode (கருப்பு பக்கம் + வெள்ளை எழுத்து)",
            "👑 Royal Gold (கருப்பு பக்கம் + தங்க எழுத்து)",
            "🌿 Nature Green (இளம் பச்சை பக்கம் + அடர் பச்சை எழுத்து)",
            "🌊 Ocean Blue (நீல பக்கம் + வெள்ளை எழுத்து)",
            "☀️ Normal (சாதாரண நிலை)"
        )
        AlertDialog.Builder(this).setTitle("🎨 Page & Letter Colours").setItems(themes) { _, i ->
            when (i) {
                0 -> { pageBgColor = "#121212"; letterColor = "#FFFFFF"; titleText.setTextColor(Color.WHITE) }
                1 -> { pageBgColor = "#1A1A1A"; letterColor = "#FFD700"; titleText.setTextColor(Color.YELLOW) }
                2 -> { pageBgColor = "#E8F5E9"; letterColor = "#1B5E20"; titleText.setTextColor(Color.GREEN) }
                3 -> { pageBgColor = "#0D47A1"; letterColor = "#E3F2FD"; titleText.setTextColor(Color.CYAN) }
                4 -> { pageBgColor = ""; letterColor = ""; titleText.setTextColor(Color.WHITE); webView.reload() }
            }
            applyPageAndLetterColors()
        }.show()
    }

    private fun sendSmsDialog() {
        val l = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 20, 40, 10) }
        val num = EditText(this).apply { hint = "மொபைல் எண் (எ.கா: 9876543210)" }
        val msg = EditText(this).apply { hint = "SMS செய்தி..." }
        l.addView(num); l.addView(msg)
        AlertDialog.Builder(this).setTitle("✉️ SMS அனுப்பு").setView(l)
            .setPositiveButton("SMS செயலி திற") { _, _ ->
                startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${num.text}")).apply { putExtra("sms_body", msg.text.toString()) })
            }
            .setNeutralButton("பொத்தானாக சேர்") { _, _ -> quickAddBtn("✉️ SMS (${num.text})", "smsto:${num.text}") }.show()
    }

    private fun sendEmailDialog() {
        val l = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 20, 40, 10) }
        val mail = EditText(this).apply { hint = "Email முகவரி (example@gmail.com)" }
        val sub = EditText(this).apply { hint = "தலைப்பு (Subject)" }
        val body = EditText(this).apply { hint = "Email செய்தி..." }
        l.addView(mail); l.addView(sub); l.addView(body)
        AlertDialog.Builder(this).setTitle("📧 Email அனுப்பு").setView(l)
            .setPositiveButton("Email திற") { _, _ ->
                startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${mail.text}")).apply {
                    putExtra(Intent.EXTRA_SUBJECT, sub.text.toString()); putExtra(Intent.EXTRA_TEXT, body.text.toString())
                })
            }
            .setNeutralButton("பொத்தானாக சேர்") { _, _ -> quickAddBtn("📧 Email", "mailto:${mail.text}") }.show()
    }

    private fun toggleTorch() {
        try {
            val cm = getSystemService(Context.CAMERA_SERVICE) as CameraManager
            torchOn = !torchOn
            cm.setTorchMode(cm.cameraIdList[0], torchOn)
            Toast.makeText(this, if (torchOn) "🔦 டார்ச் ON" else "🔦 டார்ச் OFF", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) { Toast.makeText(this, "Flash கிடைக்கவில்லை", Toast.LENGTH_SHORT).show() }
    }

    private fun openCalculatorDialog() {
        val l = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 20, 40, 10) }
        val amt = EditText(this).apply { hint = "தொகை (Amount)" }
        val pct = EditText(this).apply { hint = "சதவீதம் % (Percentage)" }
        l.addView(amt); l.addView(pct)
        AlertDialog.Builder(this).setTitle("🧮 உடனடி கணக்கீடு").setView(l).setPositiveButton("கணக்கிடு") { _, _ ->
            val a = amt.text.toString().toDoubleOrNull() ?: 0.0
            val p = pct.text.toString().toDoubleOrNull() ?: 0.0
            val res = (a * p) / 100.0
            AlertDialog.Builder(this).setTitle("விடை").setMessage("$a-ல் $p% = $res\nமொத்தம் = ${a + res}").setPositiveButton("OK", null).show()
        }.show()
    }

    private fun openNotesDialog() {
        val note = EditText(this).apply { minLines = 4; setText(prefs.getString("user_notes", "")) }
        AlertDialog.Builder(this).setTitle("📝 அவசர குறிப்பேடு").setView(note).setPositiveButton("சேமி") { _, _ ->
            prefs.edit().putString("user_notes", note.text.toString()).apply()
            Toast.makeText(this, "✅ குறிப்பு சேமிக்கப்பட்டது!", Toast.LENGTH_SHORT).show()
        }.show()
    }

    private fun changeLogoDialog() {
        AlertDialog.Builder(this).setTitle("🖼️ புதிய Logo தேர்ந்தெடு").setItems(logos.toTypedArray()) { _, i ->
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
        Toast.makeText(this, "✅ மாற்றம் பொருத்தப்பட்டது!", Toast.LENGTH_SHORT).show()
    }

    private fun addCustomBtnDialog() {
        val l = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(40, 20, 40, 10) }
        val n = EditText(this).apply { hint = "பொத்தான் பெயர்" }; val u = EditText(this).apply { hint = "URL (https://...)" }
        l.addView(n); l.addView(u)
        AlertDialog.Builder(this).setTitle("புதிய பொத்தான்").setView(l).setPositiveButton("சேர்") { _, _ ->
            quickAddBtn(n.text.toString().ifEmpty { "🆕 சேவை" }, u.text.toString().ifEmpty { homeUrl })
        }.show()
    }

    private fun copyLocalConfig() {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("app_config", getWorkingJson().toString(2)))
        Toast.makeText(this, "📋 Copy ஆகிவிட்டது!", Toast.LENGTH_LONG).show()
    }

    private fun applyJsonConfig(json: JSONObject, checkUpgrade: Boolean) {
        titleText.text = "  " + json.optString("app_name", "Panam Public Service")
        logoBtn.text = json.optString("logo_icon", "🏛️")
        val t = json.optString("ticker_text", ""); if (t.isNotEmpty()) tickerText.text = t
        try { topBar.setBackgroundColor(Color.parseColor(json.optString("theme_color", "#1E88E5"))) } catch (_: Exception) {}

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

    override fun onDestroy() { tts?.shutdown(); super.onDestroy() }
}
