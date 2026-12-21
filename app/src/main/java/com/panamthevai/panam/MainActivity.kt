package com.panamthevai.panam
import android.graphics.Color; import android.os.*; import android.view.Gravity; import android.widget.*; import androidx.appcompat.app.AppCompatActivity
class MainActivity : AppCompatActivity() {
    override fun onCreate(b: Bundle?) { super.onCreate(b); var sec = 0; var run = false; val h = Handler(Looper.getMainLooper())
        val l = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setBackgroundColor(Color.parseColor("#0C4A6E")) }
        val tv = TextView(this).apply { text = "00:00"; textSize = 60f; setTextColor(Color.WHITE); gravity = Gravity.CENTER }
        val r = object : Runnable { override fun run() { if (run) { sec++; tv.text = String.format("%02d:%02d", sec/60, sec%60); h.postDelayed(this, 1000) } } }
        val s1 = Button(this).apply { text = "▶️ START"; setOnClickListener { if(!run){ run=true; h.post(r) } } }
        val s2 = Button(this).apply { text = "⏸️ STOP"; setOnClickListener { run=false } }
        l.addView(tv); l.addView(s1); l.addView(s2); val wrap = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }; wrap.addView(l, LinearLayout.LayoutParams(-1, 0, 1f)); val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setBackgroundColor(android.graphics.Color.parseColor("#1E293B")); setPadding(10,10,10,10) }; val bM = Button(this).apply { text = "☰ MENU"; setOnClickListener { recreate() } }; val bB = Button(this).apply { text = "⬅ BACK"; setOnClickListener { onBackPressedDispatcher.onBackPressed() } }; val bE = Button(this).apply { text = "✖ EXIT"; setOnClickListener { finishAffinity() } }; bar.addView(bM, LinearLayout.LayoutParams(0,-2,1f)); bar.addView(bB, LinearLayout.LayoutParams(0,-2,1f)); bar.addView(bE, LinearLayout.LayoutParams(0,-2,1f)); wrap.addView(bar); setContentView(wrap)
    }
}
