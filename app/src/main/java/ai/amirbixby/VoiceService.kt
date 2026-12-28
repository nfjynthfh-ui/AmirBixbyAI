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
import ai.amirbixby.battery.BatteryAlertPolicy
import ai.amirbixby.battery.BatterySnapshot
import java.util.Locale

/** Current foreground service milestone: battery alert only; no microphone capture yet. */
class VoiceService : Service(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingAlert = false
    private var receiverRegistered = false
    private lateinit var batteryPolicy: BatteryAlertPolicy

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != Intent.ACTION_BATTERY_CHANGED) return

            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
            if (level < 0) return

            val percent = (level * 100) / scale
            val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
            val charging = plugged != 0
            val shouldSpeak = batteryPolicy.shouldSpeak(BatterySnapshot(percent, charging))

            getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putBoolean(KEY_ALERTED, batteryPolicy.hasAlerted)
                .apply()

            if (shouldSpeak) speakChargeAlert()
        }
    }

    override fun onCreate() {
        super.onCreate()
        batteryPolicy = BatteryAlertPolicy(
            initiallyAlerted = getSharedPreferences(PREFS, MODE_PRIVATE)
                .getBoolean(KEY_ALERTED, false)
        )
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        tts = TextToSpeech(this, this)

        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val sticky = ContextCompat.registerReceiver(
            this,
            batteryReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )
        receiverRegistered = true
        sticky?.let { batteryReceiver.onReceive(this, it) }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        val languageStatus = tts?.setLanguage(Locale("fa", "IR"))
        ttsReady = languageStatus != TextToSpeech.LANG_MISSING_DATA &&
            languageStatus != TextToSpeech.LANG_NOT_SUPPORTED
        if (pendingAlert && ttsReady) speakChargeAlert()
    }

    private fun speakChargeAlert() {
        if (!ttsReady) {
            pendingAlert = true
            return
        }
        pendingAlert = false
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
                "Amir Bixby AI",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "وضعیت سرویس هشدار شارژ"
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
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
            .setContentText("هشدار شارژ ۹۰٪ فعال است؛ شنود صوتی هنوز فعال نشده.")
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
