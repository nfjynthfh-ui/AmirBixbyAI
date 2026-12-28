package ai.amirbixby

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    private lateinit var status: TextView

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        startBatteryMonitor()
        status.text = if (granted || Build.VERSION.SDK_INT < 33) {
            "سرویس هشدار شارژ فعال شد."
        } else {
            "سرویس فعال شد؛ برای دیدن اعلان دائمی، مجوز اعلان را هم روشن کن."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 56, 40, 40)
        }
        status = TextView(this).apply {
            textSize = 18f
            text = "Amir Bixby AI\nنسخه بازسازی‌شده؛ فعلاً هسته‌های قابل‌آزمایش و هشدار شارژ."
        }
        val start = Button(this).apply {
            text = "فعال‌سازی هشدار شارژ"
            setOnClickListener { requestNotificationPermissionAndStart() }
        }
        val stop = Button(this).apply {
            text = "خاموش کردن سرویس"
            setOnClickListener {
                stopService(Intent(this@MainActivity, VoiceService::class.java))
                status.text = "سرویس خاموش شد."
            }
        }
        layout.addView(status)
        layout.addView(start)
        layout.addView(stop)
        setContentView(layout)
    }

    private fun requestNotificationPermissionAndStart() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            startBatteryMonitor()
            status.text = "سرویس هشدار شارژ فعال شد."
        }
    }

    private fun startBatteryMonitor() {
        ContextCompat.startForegroundService(
            this,
            Intent(this, VoiceService::class.java)
        )
    }
}
