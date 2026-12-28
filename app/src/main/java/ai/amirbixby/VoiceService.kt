package ai.amirbixby

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.IBinder
import android.speech.tts.TextToSpeech
import androidx.core.content.ContextCompat
import java.util.Locale

class VoiceService : Service(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var alertPending = false
    private var receiverRegistered = false
    private var hasAlertedThisCharge = false

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != Intent.ACTION_BATTERY_CHANGED) return

            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
            val percent = if (level >= 0) (level * 100) / scale else -1
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL ||
                plugged != 0

            if (!isCharging) {
                hasAlertedThisCharge = false
                getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                    .putBoolean(KEY_ALERTED, false).apply()
                return
            }

            if (percent >= 90 && !hasAlertedThisCharge) {
                hasAlertedThisCharge = true
                getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                    .putBoolean(KEY_ALERTED, true).apply()
                speakChargeAlert()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        hasAlertedThisCharge = getSharedPreferences(PREFS, MODE_PRIVATE)
            .getBoolean(KEY_ALERTED, false)
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        tts = TextToSpeech(this, this)

        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        ContextCompat.registerReceiver(
            this,
            batteryReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )
        receiverRegistered = true
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Battery monitoring is local and works without internet.
        // Offline wake-word recognition and the online ChatGPT connection are separate milestones.
        return START_STICKY
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("fa", "IR"))
            ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                result != TextToSpeech.LANG_NOT_SUPPORTED
            if (alertPending && ttsReady) speakChargeAlert()
        }
    }

    private fun speakChargeAlert() {
        if (!ttsReady) {
            alertPending = true
            return
        }
        alertPending = false
        tts?.speak(
            "ماهاننننننن! ماهاننننننن! گوشیت شارژ شد، بیا بکن!",
            TextToSpeech.QUEUE_FLUSH,
            null,
            "battery-90-alert"
        )
    }

    override fun onDestroy() {
        if (receiverRegistered) {
            unregisterReceiver(batteryReceiver)
            receiverRegistered = false
        }
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Amir Bixby AI service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Visible status for Amir Bixby AI background service"
            }
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setContentTitle("Amir Bixby AI")
            .setContentText("دستیار فعال است؛ هشدار شارژ ۹۰٪ روشن است.")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "amir_bixby_service"
        private const val NOTIFICATION_ID = 1001
        private const val PREFS = "amir_bixby_settings"
        private const val KEY_ALERTED = "battery_alerted_this_charge"
    }
}
