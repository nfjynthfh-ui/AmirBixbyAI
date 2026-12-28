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
import ai.amirbixby.device.DeviceActionController

class MainActivity : ComponentActivity() {
    private lateinit var status: TextView
    private lateinit var deviceActions: DeviceActionController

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

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) setTorch(true) else status.text = "برای چراغ‌قوه باید مجوز دوربین را از خود اندروید بدهی."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        deviceActions = DeviceActionController(this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 56, 40, 40)
        }
        status = TextView(this).apply {
            textSize = 18f
            text = "Amir Bixby AI\nهسته‌ی کنترل دستگاه در حال توسعه است. فرمان صوتی و اتصال ChatGPT هنوز فعال نیست."
        }
        val start = Button(this).apply {
            text = "فعال‌سازی هشدار شارژ"
            setOnClickListener { requestNotificationPermissionAndStart() }
        }
        val torchOn = Button(this).apply {
            text = "روشن کردن چراغ‌قوه"
            setOnClickListener { requestTorchPermissionIfNeeded() }
        }
        val torchOff = Button(this).apply {
            text = "خاموش کردن چراغ‌قوه"
            setOnClickListener { setTorch(false) }
        }
        val volumeUp = Button(this).apply {
            text = "زیاد کردن صدای رسانه"
            setOnClickListener { runDeviceAction(deviceActions.adjustMediaVolume(true), "صدا زیاد شد.") }
        }
        val volumeDown = Button(this).apply {
            text = "کم کردن صدای رسانه"
            setOnClickListener { runDeviceAction(deviceActions.adjustMediaVolume(false), "صدا کم شد.") }
        }
        val stop = Button(this).apply {
            text = "خاموش کردن سرویس هشدار شارژ"
            setOnClickListener {
                stopService(Intent(this@MainActivity, VoiceService::class.java))
                status.text = "سرویس هشدار شارژ خاموش شد."
            }
        }
        listOf(status, start, torchOn, torchOff, volumeUp, volumeDown, stop).forEach(layout::addView)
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
        ContextCompat.startForegroundService(this, Intent(this, VoiceService::class.java))
    }

    private fun requestTorchPermissionIfNeeded() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            setTorch(true)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun setTorch(enabled: Boolean) {
        runDeviceAction(deviceActions.setTorch(enabled), if (enabled) "چراغ‌قوه روشن شد." else "چراغ‌قوه خاموش شد.")
    }

    private fun runDeviceAction(result: Result<Unit>, successMessage: String) {
        status.text = result.fold(
            onSuccess = { successMessage },
            onFailure = { "انجام نشد: ${it.message ?: "خطای نامشخص"}" }
        )
    }
}
