package com.panamthevai.panam

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.os.Environment
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class MainActivity : AppCompatActivity() {
    private var currentDir: File = Environment.getExternalStorageDirectory()
    private lateinit var pathTv: TextView
    private lateinit var listLayout: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(24, 24, 24, 24)
        }

        pathTv = TextView(this).apply {
            setTextColor(Color.parseColor("#38BDF8"))
            textSize = 14f
            setPadding(10, 10, 10, 16)
        }
        root.addView(pathTv)

        // Top Action Buttons (New File, Up Folder, App Internal Storage)
        val topBtns = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val btnNew = Button(this).apply {
            text = "➕ NEW SCRIPT"
            setOnClickListener { showEditorDialog(File(currentDir, "new_script_${System.currentTimeMillis() % 1000}.sh"), true) }
        }
        val btnUp = Button(this).apply {
            text = "⬆️ UP"
            setOnClickListener { currentDir.parentFile?.let { currentDir = it; loadFiles() } }
        }
        val btnAppDir = Button(this).apply {
            text = "📁 APP DIR"
            setOnClickListener { currentDir = filesDir; loadFiles() }
        }
        topBtns.addView(btnNew, LinearLayout.LayoutParams(0, -2, 1.3f))
        topBtns.addView(btnUp, LinearLayout.LayoutParams(0, -2, 0.8f))
        topBtns.addView(btnAppDir, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(topBtns)

        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = 16 }
        }
        listLayout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(listLayout)
        root.addView(scroll)

        val wrap = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }; wrap.addView(root, LinearLayout.LayoutParams(-1, 0, 1f)); val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setBackgroundColor(android.graphics.Color.parseColor("#1E293B")); setPadding(10,10,10,10) }; val bM = Button(this).apply { text = "☰ MENU"; setOnClickListener { recreate() } }; val bB = Button(this).apply { text = "⬅ BACK"; setOnClickListener { onBackPressedDispatcher.onBackPressed() } }; val bE = Button(this).apply { text = "✖ EXIT"; setOnClickListener { finishAffinity() } }; bar.addView(bM, LinearLayout.LayoutParams(0,-2,1f)); bar.addView(bB, LinearLayout.LayoutParams(0,-2,1f)); bar.addView(bE, LinearLayout.LayoutParams(0,-2,1f)); wrap.addView(bar); setContentView(wrap)
        loadFiles()
    }

    private fun loadFiles() {
        pathTv.text = "📂 Path: ${currentDir.absolutePath}"
        listLayout.removeAllViews()
        val files = currentDir.listFiles()?.sortedWith(compareBy({ !it.isDirectory }, { it.name })) ?: emptyList()

        if (files.isEmpty()) {
            listLayout.addView(TextView(this).apply {
                text = "⚠️ கோப்புகள் இல்லை (அல்லது App Settings-இல் Storage அனுமதி வழங்கவும்)"
                setTextColor(Color.YELLOW)
                setPadding(20, 40, 20, 20)
            })
            return
        }

        for (file in files) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setBackgroundColor(Color.parseColor("#1E293B"))
                setPadding(20, 16, 20, 16)
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 10 }
            }
            val nameTv = TextView(this).apply {
                text = if (file.isDirectory) "📁 ${file.name}" else "📄 ${file.name}"
                setTextColor(Color.WHITE)
                textSize = 15f
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                setOnClickListener {
                    if (file.isDirectory) { currentDir = file; loadFiles() }
                    else showEditorDialog(file, false)
                }
            }
            val delBtn = Button(this).apply {
                text = "🗑️"
                setBackgroundColor(Color.parseColor("#DC2626"))
                setTextColor(Color.WHITE)
                setOnClickListener {
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle("Delete ${file.name}?")
                        .setPositiveButton("DELETE") { _, _ -> file.deleteRecursively(); loadFiles() }
                        .setNegativeButton("CANCEL", null)
                        .show()
                }
            }
            row.addView(nameTv)
            if (!file.isDirectory) {
                val editBtn = Button(this).apply {
                    text = "✏️ EDIT"
                    setOnClickListener { showEditorDialog(file, false) }
                }
                row.addView(editBtn)
            }
            row.addView(delBtn)
            listLayout.addView(row)
        }
    }

    private fun showEditorDialog(file: File, isNew: Boolean) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(30, 20, 30, 20) }
        val nameEd = EditText(this).apply { setText(file.name); hint = "File Name" }
        val codeEd = EditText(this).apply {
            setText(if (!isNew && file.exists()) runCatching { file.readText() }.getOrDefault("") else "#!/bin/bash\necho 'Hello'")
            minLines = 10
            setTextColor(Color.BLACK)
        }
        box.addView(nameEd)
        box.addView(codeEd)

        AlertDialog.Builder(this)
            .setTitle(if (isNew) "➕ Create New Script" else "✏️ Edit / Modify File")
            .setView(box)
            .setPositiveButton("💾 SAVE") { _, _ ->
                val target = File(currentDir, nameEd.text.toString().trim())
                if (!isNew && target.name != file.name) file.delete()
                runCatching { target.writeText(codeEd.text.toString()) }
                Toast.makeText(this, "✅ Saved: ${target.name}", Toast.LENGTH_SHORT).show()
                loadFiles()
            }
            .setNegativeButton("CLOSE", null)
            .show()
    }
}
