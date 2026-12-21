package com.panamthevai.panam
import android.graphics.Color; import android.os.Bundle; import android.widget.*; import androidx.appcompat.app.AppCompatActivity; import java.io.File
class MainActivity : AppCompatActivity() {
    override fun onCreate(b: Bundle?) { super.onCreate(b)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.parseColor("#0F172A")); setPadding(24,24,24,24) }
        val assetName = assets.list("")?.firstOrNull() ?: "script.txt"
        val localFile = File(filesDir, assetName)
        if (!localFile.exists()) localFile.writeText(assets.open(assetName).bufferedReader().readText())

        val title = TextView(this).apply { text = "⚡ SCRIPT STUDIO: $assetName"; setTextColor(Color.CYAN); textSize = 16f }
        val editor = EditText(this).apply { setText(localFile.readText()); setTextColor(Color.WHITE); setBackgroundColor(Color.parseColor("#1E293B")); minLines = 8 }
        val outTv = TextView(this).apply { text = "▶ Output இங்கே தெரியும்..."; setTextColor(Color.GREEN); setBackgroundColor(Color.BLACK); setPadding(16,16,16,16); minLines = 5 }

        val btns = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val btnSave = Button(this).apply { text = "💾 SAVE"; setOnClickListener { localFile.writeText(editor.text.toString()); Toast.makeText(this@MainActivity, "Saved!", Toast.LENGTH_SHORT).show() } }
        val btnRun = Button(this).apply { text = "▶ RUN"; setOnClickListener {
            localFile.writeText(editor.text.toString())
            outTv.text = try {
                val p = ProcessBuilder("sh", localFile.absolutePath).redirectErrorStream(true).start()
                p.inputStream.bufferedReader().readText().ifEmpty { "✅ Executed (No stdout)" }
            } catch (e: Exception) { "ℹ️ Code Saved (${localFile.length()} bytes)\nNote: ${e.message}" }
        } }
        btns.addView(btnSave, LinearLayout.LayoutParams(0, -2, 1f))
        btns.addView(btnRun, LinearLayout.LayoutParams(0, -2, 1f))

        root.addView(title); root.addView(editor); root.addView(btns); root.addView(outTv)
        val wrap = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }; wrap.addView(root, LinearLayout.LayoutParams(-1, 0, 1f)); val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setBackgroundColor(android.graphics.Color.parseColor("#1E293B")); setPadding(10,10,10,10) }; val bM = Button(this).apply { text = "☰ MENU"; setOnClickListener { recreate() } }; val bB = Button(this).apply { text = "⬅ BACK"; setOnClickListener { onBackPressedDispatcher.onBackPressed() } }; val bE = Button(this).apply { text = "✖ EXIT"; setOnClickListener { finishAffinity() } }; bar.addView(bM, LinearLayout.LayoutParams(0,-2,1f)); bar.addView(bB, LinearLayout.LayoutParams(0,-2,1f)); bar.addView(bE, LinearLayout.LayoutParams(0,-2,1f)); wrap.addView(bar); setContentView(wrap)
    }
}
