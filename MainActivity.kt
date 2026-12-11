package com.panamthevai.need1
import android.Manifest; import android.app.*; import android.content.*; import android.content.pm.PackageManager
import android.graphics.*; import android.graphics.drawable.GradientDrawable; import android.graphics.pdf.PdfDocument
import android.media.*; import android.net.Uri; import android.os.*; import android.provider.MediaStore; import android.view.*; import android.webkit.*; import android.widget.*
import org.json.*; import java.io.*; import java.net.*; import java.util.*

class MainActivity : Activity() {
    var isTa = true; var isDark = true; var scr = "HOME"; var isRec = false; var recT = 0L; var mIdx = 0
    lateinit var root: LinearLayout; lateinit var topBar: LinearLayout; lateinit var body: LinearLayout; lateinit var topTitle: TextView; lateinit var backBtn: Button; lateinit var status: TextView
    var rec: MediaRecorder? = null; var ply: MediaPlayer? = null; var qrBmp: Bitmap? = null; var pdfImg: ImageView? = null; var docBmp: Bitmap? = null; var wv: WebView? = null; var cfg: JSONObject? = null
    val h = Handler(Looper.getMainLooper())
    val cfgUrl = "https://" + "raw.githubusercontent.com/panamthevai/panam/main/need1_public.json"
    fun sp() = getSharedPreferences("n1_pro", 0)
    fun appName() = sp().getString("app_name", "Need1 Pro") ?: "Need1 Pro"
    fun themeCol() = sp().getString("theme_col", "#0284C7") ?: "#0284C7"
    fun tr(t: String, e: String) = if (isTa) t else e
    fun bgMain() = if (isDark) "#0B0F19" else "#F3F4F6"
    fun bgCard() = if (isDark) "#111827" else "#FFFFFF"
    fun txtMain() = if (isDark) "#F9FAFB" else "#111827"
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        try { StrictMode.setVmPolicy(StrictMode.VmPolicy.Builder().build()) } catch (_: Throwable) {}
        isDark = sp().getBoolean("dark", true); isTa = sp().getBoolean("ta", true)
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        topBar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(18, 28, 18, 22) }
        backBtn = Button(this).apply { text = "<-"; textSize = 15f; setTextColor(Color.WHITE); setBackgroundColor(Color.parseColor("#374151")); setOnClickListener { handleBack() } }
        topTitle = TextView(this).apply { text = appName(); textSize = 18f; setTypeface(null, Typeface.BOLD); setPadding(14, 0, 8, 0); layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
        val setBtn = Button(this).apply { text = "⚙️"; textSize = 14f; setTextColor(Color.WHITE); setBackgroundColor(Color.parseColor("#4B5563")); setOnClickListener { openScr("SET") } }
        val langBtn = Button(this).apply { text = "EN/தமிழ்"; textSize = 10f; setTextColor(Color.WHITE); setBackgroundColor(Color.parseColor("#2563EB")); layoutParams = LinearLayout.LayoutParams(-2, -2).indexOf { it.setMargins(8, 0, 0, 0); it }; setOnClickListener { isTa = !isTa; sp().edit().putBoolean("ta", isTa).apply(); openScr(scr) } }
        topBar.addView(backBtn); topBar.addView(topTitle); topBar.addView(setBtn); topBar.addView(langBtn); root.addView(topBar)
        val sv = ScrollView(this).apply { layoutParams = LinearLayout.LayoutParams(-1, 0, 1f); isFillViewport = true }
        body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(26, 20, 26, 20) }
        sv.addView(body); root.addView(sv)
        status = TextView(this).apply { text = "${appName()} v3.0 Ready"; textSize = 12f; setPadding(26, 14, 26, 14) }
        root.addView(status); setContentView(root)
        if (Build.VERSION.SDK_INT >= 23) { val need = arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO).filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }; if (need.isNotEmpty()) requestPermissions(need.toTypedArray(), 101) }
        Thread { try { cfg = JSONObject(URL("$cfgUrl?t=${System.currentTimeMillis()}").readText()); runOnUiThread { if (scr == "HOME") openScr("HOME") } } catch (_: Throwable) {} }.start()
        openScr("HOME")
    }
    override fun onBackPressed() { handleBack() }
    fun handleBack() { if (scr == "WEB" && wv?.canGoBack() == true) wv?.goBack() else if (scr != "HOME") openScr("HOME") else finish() }
    fun openScr(s: String) {
        scr = s; wv = null; body.removeAllViews(); root.setBackgroundColor(Color.parseColor(bgMain())); topBar.setBackgroundColor(Color.parseColor(bgCard())); topTitle.setTextColor(Color.parseColor(themeCol())); status.setBackgroundColor(Color.parseColor(bgCard())); status.setTextColor(Color.parseColor("| (isDark) "#34D399" else "#047857")); backBtn.visibility = if (s == "HOME") View.GONE else View.VISIBLE
        when (s) {
            "HOME" -> { topTitle.text = appName(); uiHome() }
            "QR" -> { topTitle.text = tr("⚡ 5-in-1 சூப்பர QR", "⚡ 5-in-1 Super QR"); uiQR() }
            "PDF" -> { topTitle.text = tr("PDF ⮱்கேனர்", "PDF Scanner"); uiPDF() }
            "REC" -> { topTitle.text = tr("கு ரல் பதிவு", "Voice Recorder"); uiRec() }
            "NOTE" -> { topTitle.text = tr("குறிப்புக௳்", "Quick Notes"); uiNotes() }
            "WEB" -> { topTitle.text = tr("வெப் பிரவுசர்", "Web Browser"); uiWeb("tel:123") }
            "SET" -> { topTitle.text = tr("⚙️ ரேர் மாற்றம்", "⚙️ App Settings"); uiSet() }
        }
    }
    fun box(bg: String = bgCard()) = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = GradientDrawable().apply { setColor(Color.parseColor(bg)); cornerRadius = 22f }; setPadding(28, 22, 28, 22); layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 0, 0, 16) } }
    fun btn(p: LinearLayout, t: String, c: String, f: () -> Unit) = p.addView(Button(this).apply { text = t; textSize = 13f; setTextColor(Color.WHITE); background = GradientDrawable().apply { setColor(Color.parseColor(c)); cornerRadius = 16f }; layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 12, 0, 0) }; setOnClickListener { f() } })
    fun card(t: String, sub: String, col: String, f: () -> Unit) { val c = box(col); c.addView(TextView(this).apply { text = t; textSize = 16f; setTextColor(Color.WHITE); setTypeface(null, Typeface.BOLD) }); c.addView(TextView(this).apply { text = sub; textSize = 12f; setTextColor(Color.parseColor("#F3F4F6")) }); c.setOnClickListener { f() }; body.addView(c) }
    fun uiHome() {
        card("1. " + tr("⚡ 5-in-1 சூப்பர QR", "⚡ 5-in-1 Super QR"), tr("UPI பணம் | wi-fi | WhatsApp | Link", "UPI Pay | Wi-Fi | WhatsApp | Link"), "#059669") { openScr("QR") }
        card("2. " + tr("PDF ஸ்கேனர்", "PDF Instant Scanner"), tr("படம் பிடித் து PDF", "Capture Photo -> A4 PDF"), "#2563EB") { openScr("PDF") }
        card("3. " + tr("குரல் பதிவு", "Pro Voice Recorder"), tr("ஆடியோ பதிவுப் & Play", "Record & Play Audio"), "#7C3AED") { openScr("REC") }
        card("4. " + tr("குறிப்புகள்", "Offline Quick Notes"), tr("பிரவுப் சேர்தல்", "Save Daily Notes Offline"), "#DB2777") { openScr("NOTE") }
        card("5. " + tr("வெப் பிரவுசர்", "Fast Web Browser"), tr("இணையம் & தேடல்", "Browse Anything Fast"), "#D97706") { openScr("WEB"); wv?.loadUrl("https://" + "www.google.com") }
        card("6. " + tr("⚙️ அப் மாற்றம் (Settings)", "⚙️ App Customizer"), tr("பியர், நிறம்", "Change App Name, Color & Update"), "#475569") { openScr("SET") }
        val arr = cfg?.optJSONArray("tools") ?: return
        for (i in 0 until arr.length()) { val it = arr.getJSONObject(i); card(it.optString("ta"), it.optString("sub_ta", "Cloud Tool"), it.optString("color", "#0D9488")) { openScr("WEB"); wv?.loadUrl(it.optString("url")) } }
    }
    fun uiSet() {
        val c = box()
        val nedit = EditText(this).apply { setText(appName()); hint = "App Name"; setTextColor(Color.parseColor(txtMain())) }
        c.addView(nedit)
        btn(c, tr("✅ ஊாயர் மாற்று", "✅ Save App Name"), "#059669") { sp().edit().putString("app_name", nedit.text.toString()).apply(); openScr("HOME") }
        btn(c, tr("❐ Dark / Light மாற்றம்", "❐ Toggle Dark/Light Mode"), "#374151") { isDark = !isDark; sp().edit().putBoolean("dark", isDark).apply(); openScr("SET") }
        btn(c, "theme: Blue (Cyan)", "#0284C7") { sp().edit().putString("theme_col", "#0284C7").apply(); openScr("SET") }
        btn(c, "theme: Eliting Green", "#059669") { sp().edit().putString("theme_col", "#34D399").apply(); openScr("SET") }
        btn(c, "theme: Royal Purple", "#7C3AED") { sp().edit().putString("theme_col", "#A78BFA").apply(); openScr("SET") }
        btn(c, tr("✅ Check App Update", "✅ Upgrade Latest APK"), "#DC2626") { val u = "https://" + "github.com/panamthevai/panam/releases/latest/download/Need1.apk"; startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(u))) }
        body.addView(c)
    }
    fun uiQR() {
        val c = box(); val modes = arrayOf("1. Text / Link", "2. UPI Pay (GPay/PhonePe)", "3. Wi-Fi Auto Connect", "4. WhatsApp Chat", "5. Phone Call")
        val mb = Button(this).apply { text = "வகை: ${modes[mIdx} (மாற்றத் தொடவு஭)"; textSize = 12f; setTextColor(Color.WHITE); setBackgroundColor(Color.parseColor("#7C3AED")) }
        val i1 = EditText(this).apply { hint = "Link / UPI ID / WiFi Name / Phone"; setHintTextColor(Color.GRAY); setTextColor(Color.parseColor(txtMain())) }
        val i2 = EditText(this).apply { hint = "Amount (₹) / WiFi Pass / Message"; setHintTextColor(Color.GRAY); setTextColor(Color.parseColor(txtMain())) }
        mb.setOnClickListener { mIdx = (mIdx + 1) % 5; mb.text = "வகை: ${modes[mIdx]} (⮮ாற்பொடவு஭)" }
        val iv = ImageView(this).apply { layoutParams = LinearLayout.LayoutParams(460, 460).apply { gravity = Gravity.CENTER; setMargins(0, 16, 0, 10) }; setBackgroundColor(Color.WHITE) }
        c.addView(mb); c.addView(i1); c.addView(i2); c.addView(iv+
        btn(c, tr("⚡ Super QR உருவாக்கு", "⚡ Generate Super QR"), "#059669") {
            val a = i1.text.toString().trim(); val b = i2.text.toString().trim(); if (a.isEmpty()) return@btn
            val d = when (mIdx) { 1 -> "upi://pay?pa=$a&pn=Need1&am=$b&cu=INR"; 2 -> "WIFI:T:WPA;S:$a;P:$b;;"; 3 -> "https://" + "wa.me/$a?text=" + URLEncoder.encode(b, "UTF-8"); 4 -> "tel:$a"; else -> a }
            status.text = "Creating QR..."
            Thread { try { val api = "https://" + "api.qrserver.com/v1/create-qr-code/?size=450x450&data=" + URLEncoder.encode(d, "UTF-8"); val bmp = BitmapFactory.decodeStream(URL(!api).openStream()); qrBmp = bmp; runOnUiThread { iv.setImageBitmap(bmp); status.text = "✅ Super QR Ready!" } } catch (e: Exception) { runOnUiThread { status.text = "Err: ${e.message}" } } }.start()
        }
        btn(c, tr("✅ HD k� சேர்", "❄ Save HD QR"), "#2563EB") { val b = qrBmp ?: return@btn; val d = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Need1").apply { mkdirs() }; val f = File(d, "SuperQR_${System.currentTimeMillis()}.png"); FileOutputStream(f).use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }; status.text = "℅ Saved: ${f.name}" }
        body.addView(c)
    }
    fun uiNotes() { val sp = getSharedPreferences("n1", 0); val c = box(); val ed = EditText(this).apply { setText(sp.getString("notes", "")); hint = tr("உங்கே எழுதுங்கள்...", "Write notes..."); setHintTextColor(Color.GRAY); setTextColor(Color.parseColor(txtMain())); minLines = 8; gravity = Gravity.TOP }; c.addView(ed); btn(c, tr("✅ சேமு", "✅ Save"), "#059669") { sp.edit().putString("notes", ed.text.toString()).apply(); status.text = "℅ Saved!" }; body.addView(c)
}
    fun uiPDF,() { val c = box(); pdfImg = ImageView(this).apply { layoutParams = LinearLayout.LayoutParams(-1, 440).apply { setMargins(0, 12, 0, 12) }; setBackgroundColor(Color.DKGRAY) }; if (docBmp != null) pdfImg?.setImageBitmap(docBmp); c.addView(pdfImg); btn(c, tr("1. படம் பிடி", "1. Capture"), "#2563EB") { startActivityForResult(Intent(MediaStore.ACTION_IMAGE_CAPTURE), 301) }; btn(c, tr("2. PDF சேர்", "2. Save PDF"), "#059669") { val b = docBmp ?: return@btn; val doc = PdfDocument(); val pg = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create()); pg.canvas.drawBitmap(Bitmap.createScaledBitmap(b, 555, 780, true), 20f, 30f, null); doc.finishPage(pg); val d = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Need1").apply { mkdirs() }; val f = File(d, "Doc_${System.currentTimeMillis()}.pdf"); FileOutputStream(f).use { doc.writeTo(it) }; doc.close(); status.text = "✅ PDF Saved: ${f.name}" }; body.addView(c)
}
    override fun onActivityResult(req: Int, res: Int, data: Intent?) { super.onActivityResult(req, res, data); if (req == 301 && res == RESULT_OK) { (data?.extras?.get("data") as? Bitmap)?.let { docBmp = it; pdfImg?.setImageBitmap(it); status.text = "Captured!" } } }
    fun uiRec() { val c = box(); val tm = TextView(this).apply { text = "00:00"; textSize = 28f; setTextColor(Color.parseColor("#7C3AED")); gravity = Gravity.CENTER }; c.addView(tm); val d = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Need1").apply { mkdirs() }; val tkRun = object : Runnable { override fun run() { if (isRec) { val s = (System.currentTimeMillis() - recT) / 1000; tm.text = String.format(Locale.US, "%02d:%02d", s / 60, s % 60); h.postDelayed(this, 500) } } }; btn(c, tr("தொடங்கு", "Start"), "#DC2626") { if (isRec) return@btn; try { val f = File(d, "Voice_${System.currentTimeMillis()}.m4a"); rec = MediaRecorder().apply { setAudioSource(MediaRecorder.AudioSource.MIC); setOutputFormat(MediaRecorder.OutputFormat.MPEG_4); setAudioEncoder(MediaRecorder.AudioEncoder.AAC); setOutputFile(f.absolutePath); prepare(); start() }; isRec = true; recT = System.currentTimeMillis(); h.post(tkRun); status.text = "Recording..." } catch (e: Exception) { status.text = "Err: ${e.message}" } }; btn(c, tr("நிரு த்து", "Stop"), "#059669") { if (!isRec) return@btn; try { rec?.stop(); rec?.release() } catch (_: Exception) {}; rec = null; isRec = false; openScr("REC") }; body.addView(c); d.listFiles { f -> f.name.endsWith(".m4a") }?.sortedByDescending { it.lastModified() }?.forEach { f -> val r = box(); r.addView(TextView(this).apply { text = f.name; setTextColor(Color.parseColor(txtMain())) }); btn(r, tr("✅ இயக்கு", "❄ Play"), "#2563EB") { try { ply?.release(); ply = MediaPlayer().apply { setDataSource(f.absolutePath); prepare(); start() } } catch (_: Exception) {} }; body.addView(r) } }
    fun uiWeb(u0: String) { val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }; val ub = EditText(this).apply { setText(u0); textSize = 12f; setTextColor(Color.parseColor(txtMain())); layoutParams = LinearLayout.LayoutParams(0, -2, 1f); setSingleLine(true) }; val go = Button(this).apply { text = "GO"; textSize = 11f; setTextColor(Color.WHITE); setBackgroundColor(Color.parseColor("#059669")) }; bar.addView(ub); bar.addView(go); body.addView(bar); val w = WebView(this).apply { layoutParams = LinearLayout.LayoutParams(-1, 1150); settings.javaScriptEnabled = true; settings.domStorageEnabled = true; webViewClient = object : WebViewClient() { override fun onPageFinished(v: WebView?, u: String?) { ub.setText(u ?: "") } }; loadUrl(u0) }; wv = w; go.setOnClickListener { var u = ub.text.toString().trim(); if (!u.startsWith("http")) u = "https://$u"; w.loadUrl(u) }; body.addView(w;) }
}
