package com.panamthevai.panam

import android.app.*
import android.content.*
import android.os.*
import androidx.core.app.NotificationCompat
import org.json.JSONObject
import java.net.URL
import kotlin.concurrent.thread

class PublicBackgroundService : Service() {
    private var running = true
    private val jsonUrl = "https://raw.githubusercontent.com/panamthevai/panam/main/app_config.json"

    override fun onCreate() {
        super.onCreate()
        createChannel("service_ch", "24/7 Service", NotificationManager.IMPORTANCE_LOW)
        createChannel("alert_ch", "Public Alerts", NotificationManager.IMPORTANCE_HIGH)

        val notif = NotificationCompat.Builder(this, "service_ch")
            .setContentTitle("Panam 24/7 Public Service")
            .setContentText("நேரலைத் தகவல்கள் கண்காணிக்கப்படுகின்றன...")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()
        startForeground(1, notif)

        thread {
            while (running) {
                try {
                    val data = URL(jsonUrl).readText()
                    val json = JSONObject(data)
                    val id = json.optString("notice_id", "")
                    val prefs = getSharedPreferences("panam_prefs", MODE_PRIVATE)
                    if (id.isNotEmpty() && id != prefs.getString("last_id", "")) {
                        prefs.edit().putString("last_id", id).apply()
                        showAlert(json.optString("notice_title", "புதிய தகவல்"), json.optString("notice_msg", ""))
                    }
                } catch (_: Exception) {}
                Thread.sleep(60000)
            }
        }
    }

    private fun showAlert(title: String, msg: String) {
        val intent = Intent(this, MainActivity::class.java)
        val pi = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
        val alert = NotificationCompat.Builder(this, "alert_ch")
            .setContentTitle(title)
            .setContentText(msg)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        getSystemService(NotificationManager::class.java).notify(2, alert)
    }

    private fun createChannel(id: String, name: String, imp: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(id, name, imp))
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_STICKY
    override fun onDestroy() { running = false; super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null
}
