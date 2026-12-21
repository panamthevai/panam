package com.panamthevai.panam

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private val billItems = mutableListOf<Pair<String, Double>>()
    private var totalAmount = 0.0
    private lateinit var totalText: TextView
    private lateinit var billListLayout: LinearLayout
    private lateinit var webView: WebView
    private lateinit var posContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
        }

        // 1. நவீன மேல் தலைப்பு (Modern Header)
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(36, 36, 36, 36)
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#1E293B"))
        }
        val appTitle = TextView(this).apply {
            text = "🛒 SMART SHOP POS"
            setTextColor(Color.parseColor("#38BDF8"))
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val modeBtn = Button(this).apply {
            text = "🌐 WEB STORE"
            setTextColor(Color.WHITE)
            background = roundBg("#0284C7", 20f)
            setPadding(24, 10, 24, 10)
        }
        header.addView(appTitle)
        header.addView(modeBtn)
        root.addView(header)

        // 2. பில்லிங் பகுதி (POS Container)
        posContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 24, 28, 24)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        }

        // மொத்தத் தொகை கார்டு (Total Amount Card)
        val totalCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 36, 36, 36)
            background = roundBg("#1E293B", 28f)
        }
        val totalLabel = TextView(this).apply {
            text = "மொத்த பில் தொகை (TOTAL BILL)"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 13f
        }
        totalText = TextView(this).apply {
            text = "₹ 0.00"
            setTextColor(Color.parseColor("#4ADE80"))
            textSize = 34f
            setTypeface(null, Typeface.BOLD)
        }
        totalCard.addView(totalLabel)
        totalCard.addView(totalText)
        posContainer.addView(totalCard)

        // பொருள் சேர்க்கும் உள்ளீடுகள் (Item Inputs)
        val inputRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 24, 0, 16)
        }
        val itemInput = EditText(this).apply {
            hint = "பொருள் பெயர்"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            background = roundBg("#1E293B", 18f)
            setPadding(24, 24, 24, 24)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.4f).apply {
                marginEnd = 12
            }
        }
        val priceInput = EditText(this).apply {
            hint = "விலை ₹"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            background = roundBg("#1E293B", 18f)
            setPadding(24, 24, 24, 24)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        inputRow.addView(itemInput)
        inputRow.addView(priceInput)
        posContainer.addView(inputRow)

        val addBtn = Button(this).apply {
            text = "+ பில்லில் சேர் (ADD ITEM)"
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            background = roundBg("#16A34A", 20f)
            setPadding(0, 24, 0, 24)
        }
        posContainer.addView(addBtn)

        // பொருட்கள் பட்டியல் (Scrollable Bill List)
        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f).apply {
                topMargin = 20
            }
        }
        billListLayout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(billListLayout)
        posContainer.addView(scroll)

        // கீழ் பொத்தான்கள் (Clear & Share Bill)
        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 16, 0, 0)
        }
        val clearBtn = Button(this).apply {
            text = "🗑️ அழி (CLEAR)"
            setTextColor(Color.WHITE)
            background = roundBg("#DC2626", 18f)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = 12 }
        }
        val shareBtn = Button(this).apply {
            text = "📤 பில் அனுப்பு (SHARE)"
            setTextColor(Color.WHITE)
            background = roundBg("#2563EB", 18f)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        actionRow.addView(clearBtn)
        actionRow.addView(shareBtn)
        posContainer.addView(actionRow)

        root.addView(posContainer)

        // 3. Web Store View (மறைக்கப்பட்ட நிலையில்)
        webView = WebView(this).apply {
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            settings.javaScriptEnabled = true
            webViewClient = WebViewClient()
            loadUrl("https://github.io")
        }
        root.addView(webView)

        setContentView(root)

        // செயல்பாடுகள் (Actions)
        addBtn.setOnClickListener {
            val name = itemInput.text.toString().trim().ifEmpty { "பொருள் #${billItems.size + 1}" }
            val price = priceInput.text.toString().toDoubleOrNull() ?: 0.0
            if (price > 0) {
                billItems.add(name to price)
                totalAmount += price
                updateBillUI()
                itemInput.text.clear()
                priceInput.text.clear()
            } else {
                Toast.makeText(this, "சரியான விலையை உள்ளிடவும்!", Toast.LENGTH_SHORT).show()
            }
        }

        clearBtn.setOnClickListener {
            billItems.clear()
            totalAmount = 0.0
            updateBillUI()
        }

        shareBtn.setOnClickListener {
            if (billItems.isEmpty()) return@setOnClickListener
            val date = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(Date())
            val sb = StringBuilder("🧾 *SMART SHOP BILL*\n📅 $date\n------------------\n")
            billItems.forEachIndexed { i, p -> sb.append("${i + 1}. ${p.first} - ₹${String.format("%.2f", p.second)}\n") }
            sb.append("------------------\n💰 *மொத்தம்: ₹${String.format("%.2f", totalAmount)}*")
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, sb.toString())
            }
            startActivity(Intent.createChooser(intent, "பில்லைப் பகிரவும்"))
        }

        modeBtn.setOnClickListener {
            if (posContainer.visibility == View.VISIBLE) {
                posContainer.visibility = View.GONE
                webView.visibility = View.VISIBLE
                modeBtn.text = "🧾 POS BILL"
            } else {
                webView.visibility = View.GONE
                posContainer.visibility = View.VISIBLE
                modeBtn.text = "🌐 WEB STORE"
            }
        }
    }

    private fun updateBillUI() {
        totalText.text = "₹ ${String.format("%.2f", totalAmount)}"
        billListLayout.removeAllViews()
        billItems.forEachIndexed { idx, pair ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(24, 18, 24, 18)
                background = roundBg("#1E293B", 14f)
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    bottomMargin = 10
                }
            }
            val t1 = TextView(this).apply {
                text = "${idx + 1}. ${pair.first}"
                setTextColor(Color.WHITE)
                textSize = 15f
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val t2 = TextView(this).apply {
                text = "₹ ${String.format("%.2f", pair.second)}"
                setTextColor(Color.parseColor("#38BDF8"))
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
            }
            row.addView(t1)
            row.addView(t2)
            billListLayout.addView(row)
        }
    }

    private fun roundBg(hex: String, radius: Float) = GradientDrawable().apply {
        setColor(Color.parseColor(hex))
        cornerRadius = radius
    }
}
