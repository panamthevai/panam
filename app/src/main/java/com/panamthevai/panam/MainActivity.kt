package com.panamthevai.panam
import android.os.Bundle; import android.webkit.WebView; import android.widget.*; import androidx.appcompat.app.AppCompatActivity; import java.net.URLEncoder
class MainActivity : AppCompatActivity() {
    override fun onCreate(b: Bundle?) { super.onCreate(b)
        val l = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(30,30,30,30) }
        val ed = EditText(this).apply { hint = "QR மாற்ற வேண்டிய பெயர் / URL" }
        val w = WebView(this)
        val btn = Button(this).apply { text = "🏁 QR CODE உருவாக்கு"; setOnClickListener {
            val q = URLEncoder.encode(ed.text.toString(), "UTF-8")
            w.loadUrl("https://qrserver.com")
        } }
        l.addView(ed); l.addView(btn); l.addView(w, LinearLayout.LayoutParams(-1, 0, 1f)); setContentView(l)
    }
}
