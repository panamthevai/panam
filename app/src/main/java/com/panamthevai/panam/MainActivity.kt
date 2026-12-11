package com.panamthevai.panam

import android.app.AlertDialog
import android.content.*
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.*
import android.print.PrintManager
import android.speech.tts.TextToSpeech
import android.text.TextUtils
import android.view.*
import android.webkit.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.*
import java.net.URL
import java.util.*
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
    private var homeUrl = "https://github.io"
    private val btnColors = listOf("#E53935", "#8E24AA", "#1E88E5", "#00897B", "#43A047", "#FB8C00", "#D81B60", "#3949AB")
    private var colorIndex = 0
    private var pageBg = ""
    private var letterFg = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        prefs = getSharedPreferences("panam_live_studio", MODE_PRIVATE)
        tts = TextToSpeech(this) { if (it == TextToSpeech.SUCCESS) tts?.language = Locale("ta", "IN") }

        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        topBar = LinearLayout(this).apply {
            setBackgroundColor(Color.parseColor("#1E88E5")); setPadding(14, 14, 14, 14); gravity = Gravity.CENTER_VERTICAL
        }

        logoBtn = TextView(this).apply {
            text = "🏛️"; textSize = 22f; setPadding(10, 4, 10, 4); background = roundBg("#FFFFFF", 16f)
            setOnClickListener { changeMainAppIconDialog() }
        }

        titleText = TextView(this).apply {
            text = " Panam 24/7"; setTextColor(Color.WHITE); textSize = 15f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val termuxBtn = Button(this).apply {
            text = ">_ Termux"; textSize = 11f; setTextColor(Color.GREEN); background = roundBg("#000000", 14f)
            setOnClickListener { loadTermuxHome() }
        }

        val studioBtn = Button(this).apply {
            text = "🛠️ Studio"; textSize = 11f; setTextColor(Color.WHITE); background = roundBg("#FF6F00", 14f)
            setOnClickListener { openLiveStudio() }
        }

        val dotsBtn = Button(this).apply {
            text = "⋮"; textSize = 20f; setTextColor(Color.WHITE); setBackgroundColor(Color.TRANSPARENT)
            layoutParams = LinearLayout.LayoutParams(80, LinearLayout.LayoutParams.WRAP_CONTENT)
            setOnClickListener { showThreeDotsMenu() }
        }

        topBar.addView(logoBtn); topBar.addView(titleText); topBar.addView(termuxBtn); topBar.addView(studioBtn); topBar.addView(dotsBtn)

        tickerText = TextView(this).apply {
            text = "🔴 Panam 24/7 Terminal & Public Service • ⋮ Menu தொட்டு Online Sites, Coding, App Icon மாற்றுங்கள்!"
            setBackgroundColor(Color.parseColor("#FFEB3B")); setTextColor(Color.parseColor("#B71C1C"))
            textSize = 12f; setPadding(14, 8, 14, 8); isSingleLine = true
            ellipsize = TextUtils.TruncateAt.MARQUEE; marqueeRepeatLimit = -1; isSelected = true
        }

        val hScroll = HorizontalScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#E8EAF6")); setPadding(8, 8, 8, 8); isHorizontalScrollBarEnabled = false
        }
        dynamicBtnBar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        hScroll.addView(dynamicBtnBar)

        webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            settings.javaScriptEnabled = true; settings.domStorageEnabled = true
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    if (pageBg.isNotEmpty() || letterFg.isNotEmpty()) {
                        val js = "document.body.style.background='$pageBg';document.body.style.color='$letterFg';"
                        webView.evaluateJavascript(js, null)
                    }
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

        bottomBar = LinearLayout(this).apply { setBackgroundColor(Color.parseColor("#212121")); setPadding(6, 8, 6, 8) }
        fun navBtn(label: String, bg: String, act: () -> Unit): Button {
            return Button(this).apply {
                text = label; textSize = 10f; setTextColor(Color.WHITE); background = roundBg(bg, 12f)
                val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                lp.setMargins(4, 0, 4, 0); layoutParams = lp; setOnClickListener { act() }
            }
        }

        bottomBar.addView(navBtn("☰ Menu", "#E53935") { showThreeDotsMenu() })
        bottomBar.addView(navBtn("🌐 Sites", "#1E88E5") { openOnlineSitesList() })
        bottomBar.addView(navBtn("💻 Code", "#43A047") { openAllLangCodeRunner() })
        bottomBar.addView(navBtn("⬅ Back", "#8E24AA") { if (webView.canGoBack()) webView.goBack() })
        bottomBar.addView(navBtn("❌ Exit", "#D84315") { finishAffinity() })

        root.addView(topBar); root.addView(tickerText); root.addView(hScroll); root.addView(webView); root.addView(bottomBar)
        setContentView(root)

        val saved = prefs.getString("local_config", null)
        if (saved != null) applyJsonConfig(JSONObject(saved)) else loadTermuxHome()

        val svc = Intent(this, PublicBackgroundService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(svc) else startService(svc)
        syncConfig(false)
    }

    private fun roundBg(hex: String, r: Float) = GradientDrawable().apply { setColor(Color.parseColor(hex)); cornerRadius = r }

    private fun loadTermuxHome() {
        val html = """<html><body style='background:#0d1117;color:#00ff41;font-family:monospace;padding:12px;'>
        <h3>root@panam-24x7:~$ Multi-Use Home</h3>
        <input id='c' style='width:95%;padding:10px;background:#000;color:#0f0;border:1px solid #0f0;' placeholder='கட்டளை அல்லது கணக்கு (எ.கா: 450*12, date)'>
        <br><br><button onclick="document.getElementById('o').innerText=eval(document.getElementById('c').value)" style='padding:10px;background:#238636;color:#fff;border:none;'>▶ Run Command</button>
        <pre id='o' style='background:#000;padding:10px;color:#58a6ff;margin-top:10px;'>Ready...</pre></body></html>"""
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    private fun changeMainAppIconDialog() {
        val list = arrayOf("🏛️ Default Main Icon", "🔴 Red Service Icon", "🟢 Green Service Icon", "🟣 Purple Service Icon", "🟠 Orange Service Icon")
        AlertDialog.Builder(this).setTitle("📱 மொபைல் Main App Icon மாற்று").setItems(list) { _, idx ->
            val pm = packageManager
            val names = listOf(".MainActivity", ".Alias1", ".Alias2", ".Alias3", ".Alias4")
            for (i in names.indices) {
                val state = if (i == idx) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                pm.setComponentEnabledSetting(ComponentName(packageName, packageName + names[i]), state, PackageManager.DONT_KILL_APP)
            }
            Toast.makeText(this, "✅ Main App Icon மாற்றப்பட்டது!", Toast.LENGTH_LONG).show()
        }.show()
    }

    private fun openOnlineSitesList() {
        val sites = arrayOf("🏛️ தமிழ்நாடு அரசு (TN Gov)", "🇮🇳 இந்திய அரசு (India Gov)", "🔍 Google Search", "📰 செய்திகள்", "🚂 ரயில் (IRCTC)", "⚡ TNEB", "🌤️ வானிலை", "🏥 மருத்துவம்")
        val urls = arrayOf("https://tn.gov.in", "https://india.gov.in", "https://google.com", "https://google.com", "https://irctc.co.in", "https://tangedco.org", "https://accuweather.com", "https://nhp.gov.in")
        AlertDialog.Builder(this).setTitle("🌐 Online Sites List").setItems(sites) { _, i -> webView.loadUrl(urls[i]) }.show()
    }

    private fun openAllLangCodeRunner() {
        val l = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(30, 20, 30, 10) }
        val langSpin = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                arrayOf("HTML / CSS / Web", "JavaScript / Math", "Python / C / Java (Online Compiler)", "JSON Formatter"))
        }
        val codeBox = EditText(this).apply { hint = "Coding-ஐ இங்கு போடவும்..."; minLines = 5 }
        l.addView(langSpin); l.addView(codeBox)

        AlertDialog.Builder(this).setTitle("💻 All Languages Code Runner").setView(l).setPositiveButton("▶ Run") { _, _ ->
            val code = codeBox.text.toString()
            when (langSpin.selectedItemPosition) {
                0 -> webView.loadDataWithBaseURL(null, code, "text/html", "UTF-8", null)
                1 -> webView.evaluateJavascript("alert(eval(`$code`))", null)
                2 -> webView.loadUrl("https://programiz.com")
                3 -> try { AlertDialog.Builder(this).setTitle("Valid JSON").setMessage(JSONObject(code).toString(2)).show() } catch (e: Exception) { Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show() }
            }
        }.show()
    }

    private fun showThreeDotsMenu() {
        val items = arrayOf(
            "1. >_ Termux Multi-Use Home", "2. 📱 Main APK Logo மாற்று", "3. 🌐 Online Sites List",
            "4. 💻 All Languages Coding Input", "5. 🎨 Page & Letter Colours மாற்று", "6. ✉️ SMS அனுப்பு",
            "7. 📧 Email அனுப்பு", "8. 🔊 செய்தியைப் படி (Voice)", "9. 🔦 டார்ச் Light",
            "10. 🧮 கால்குலேட்டர்", "11. 🔐 Password Generator", "12. 📝 குறிப்பேடு (Notes)",
            "13. 🖨️ PDF சேமி", "14. 🔄 GitHub Sync", "15. ❌ Exit"
        )
        AlertDialog.Builder(this).setTitle("⋮ Panam Extra Advance Menu").setItems(items) { _, w ->
            when (w) {
                0 -> loadTermuxHome(); 1 -> changeMainAppIconDialog(); 2 -> openOnlineSitesList()
                3 -> openAllLangCodeRunner(); 4 -> openColorDialog()
                5 -> sendIntentDialog("smsto:", "✉️ SMS எண்"); 6 -> sendIntentDialog("mailto:", "📧 Email")
                7 -> tts?.speak(tickerText.text.toString(), TextToSpeech.QUEUE_FLUSH, null, null)
                8 -> toggleTorch(); 9 -> openCalc()
                10 -> AlertDialog.Builder(this).setTitle("🔐 Password").setMessage("Panam@${(1000..9999).random()}#24x7").setPositiveButton("OK", null).show()
                11 -> openNotes(); 12 -> (getSystemService(Context.PRINT_SERVICE) as PrintManager).print("Panam", webView.createPrintDocumentAdapter("Doc"), null)
                13 -> syncConfig(true); 14 -> finishAffinity()
            }
        }.show()
    }

    private fun openLiveStudio() {
        val opts = arrayOf("➕ புதிய பொத்தான் சேர்", "🗑️ கடைசி பொத்தான் நீக்கு", "🎨 App நிறம் மாற்று", "📢 Ticker செய்தி மாற்று", "📋 Config Copy செய்")
        AlertDialog.Builder(this).setTitle("🛠️ Live Studio (0 MB)").setItems(opts) { _, w ->
            when (w) {
                0 -> { val i = EditText(this).apply { hint = "பெயர்|URL" }
                    AlertDialog.Builder(this).setTitle("சேர்").setView(i).setPositiveButton("OK") { _, _ ->
                        val p = i.text.toString().split("|"); val j = getWorkingJson(); val a = j.optJSONArray("buttons") ?: JSONArray()
                        a.put(JSONObject().apply { put("name", p[0]); put("url", p.getOrElse(1) { homeUrl }) }); j.put("buttons", a); saveLocal(j)
                    }.show() }
                1 -> { val j = getWorkingJson(); val a = j.optJSONArray("buttons") ?: JSONArray(); if (a.length() > 0) a.remove(a.length() - 1); j.put("buttons", a); saveLocal(j) }
                2 -> { colorIndex = (colorIndex + 1) % btnColors.size; topBar.setBackgroundColor(Color.parseColor(btnColors[colorIndex])) }
                3 -> { val i = EditText(this); AlertDialog.Builder(this).setTitle("செய்தி").setView(i).setPositiveButton("OK") { _, _ -> tickerText.text = i.text.toString() }.show() }
                4 -> { (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("cfg", getWorkingJson().toString(2))); Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show() }
            }
        }.show()
    }

    private fun openColorDialog() {
        val t = arrayOf("🌙 Dark Mode", "👑 Gold & Black", "🌿 Green & Yellow", "☀️ Reset")
        AlertDialog.Builder(this).setTitle("🎨 Page & Letter Colours").setItems(t) { _, i ->
            when (i) { 0 -> { pageBg = "#121212"; letterFg = "#FFFFFF" }; 1 -> { pageBg = "#000000"; letterFg = "#FFD700" }; 2 -> { pageBg = "#E8F5E9"; letterFg = "#1B5E20" }; 3 -> { pageBg = ""; letterFg = "" } }
            webView.reload()
        }.show()
    }

    private fun sendIntentDialog(prefix: String, hintTxt: String) {
        val i = EditText(this).apply { hint = hintTxt }
        AlertDialog.Builder(this).setTitle(hintTxt).setView(i).setPositiveButton("திற") { _, _ -> startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(prefix + i.text.toString()))) }.show()
    }

    private fun toggleTorch() {
        try { val cm = getSystemService(Context.CAMERA_SERVICE) as CameraManager; torchOn = !torchOn; cm.setTorchMode(cm.cameraIdList[0], torchOn) } catch (_: Exception) {}
    }

    private fun openCalc() {
        val i = EditText(this).apply { hint = "கணக்கு (எ.கா: 5000*12/100)" }
        AlertDialog.Builder(this).setTitle("🧮 Calculator").setView(i).setPositiveButton("விடை") { _, _ -> webView.evaluateJavascript("alert(eval('${i.text}'))", null) }.show()
    }

    private fun openNotes() {
        val i = EditText(this).apply { setText(prefs.getString("notes", "")) }
        AlertDialog.Builder(this).setTitle("📝 Notes").setView(i).setPositiveButton("சேமி") { _, _ -> prefs.edit().putString("notes", i.text.toString()).apply() }.show()
    }

    private fun getWorkingJson() = JSONObject(prefs.getString("local_config", "{\"buttons\":[]}"))
    private fun saveLocal(j: JSONObject) { prefs.edit().putString("local_config", j.toString()).apply(); applyJsonConfig(j) }

    private fun applyJsonConfig(json: JSONObject) {
        val btns = json.optJSONArray("buttons") ?: return
        dynamicBtnBar.removeAllViews()
        for (i in 0 until btns.length()) {
            val b = btns.getJSONObject(i)
            val btn = Button(this).apply {
                text = b.optString("name"); textSize = 11f; setTextColor(Color.WHITE); background = roundBg(btnColors[i % btnColors.size], 16f)
                setOnClickListener { webView.loadUrl(b.optString("url")) }
            }
            dynamicBtnBar.addView(btn)
        }
    }

    private fun syncConfig(manual: Boolean) {
        thread {
            try {
                val u = "https://raw." + "https://githubusercontent.com"
                val j = JSONObject(URL(u).readText())
                runOnUiThread { saveLocal(j); if (manual) Toast.makeText(this, "Synced!", Toast.LENGTH_SHORT).show() }
            } catch (_: Exception) {}
        }
    }
    override fun onDestroy() { tts?.shutdown(); super.onDestroy() }
}
