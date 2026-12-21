package com.panamthevai.panam
import android.os.Bundle; import android.webkit.*; import android.widget.*; import androidx.appcompat.app.AppCompatActivity
class MainActivity : AppCompatActivity() {
    override fun onCreate(b: Bundle?) { super.onCreate(b)
        val l = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val u = EditText(this).apply { setText("https://google.com") }
        val w = WebView(this).apply { settings.javaScriptEnabled = true; webViewClient = WebViewClient(); loadUrl("https://google.com") }
        val go = Button(this).apply { text = "🌐 OPEN URL"; setOnClickListener { var s = u.text.toString(); if(!s.startsWith("http")) s="https://$s"; w.loadUrl(s) } }
        l.addView(u); l.addView(go); l.addView(w, LinearLayout.LayoutParams(-1, 0, 1f)); val wrap = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }; wrap.addView(l, LinearLayout.LayoutParams(-1, 0, 1f)); val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setBackgroundColor(android.graphics.Color.parseColor("#1E293B")); setPadding(10,10,10,10) }; val bM = Button(this).apply { text = "☰ MENU"; setOnClickListener { recreate() } }; val bB = Button(this).apply { text = "⬅ BACK"; setOnClickListener { onBackPressedDispatcher.onBackPressed() } }; val bE = Button(this).apply { text = "✖ EXIT"; setOnClickListener { finishAffinity() } }; bar.addView(bM, LinearLayout.LayoutParams(0,-2,1f)); bar.addView(bB, LinearLayout.LayoutParams(0,-2,1f)); bar.addView(bE, LinearLayout.LayoutParams(0,-2,1f)); wrap.addView(bar); setContentView(wrap)
    }
}
