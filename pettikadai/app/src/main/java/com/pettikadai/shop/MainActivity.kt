package com.pettikadai.shop

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.webkit.*
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var wv: WebView
    private var tts: TextToSpeech? = null

    inner class ShopBridge {
        @JavascriptInterface
        fun exitApp() { finishAffinity() }

        @JavascriptInterface
        fun speak(msg: String) {
            tts?.speak(msg, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this) { if (it == TextToSpeech.SUCCESS) tts?.language = Locale("ta", "IN") }

        wv = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            addJavascriptInterface(ShopBridge(), "Android")
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val u = request?.url.toString()
                    if (u.startsWith("https://wa.me") || u.startsWith("tel:")) {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(u)))
                        return true
                    }
                    return false
                }
            }
            loadUrl("file:///android_asset/shop.html")
        }
        setContentView(wv)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        wv.evaluateJavascript("goBack()", null)
    }

    override fun onDestroy() {
        tts?.shutdown()
        super.onDestroy()
    }
}
