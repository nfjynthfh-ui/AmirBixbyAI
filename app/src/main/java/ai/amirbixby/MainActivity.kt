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
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 56, 40, 40)
        }
        status = TextView(this).apply {
            textSize = 18f
            text = "Amir Bixby AI\nسرویس دستیار در حال حاضر خاموش است."
        }
        val start = Button(this).apply {
            text = "روشن کردن سرویس"
            setOnClickListener { requestPermissionsAndStart() }
        }
        val stop = Button(this).apply {
            text = "خاموش کردن سرویس"
            setOnClickListener {
                stopService(Intent(this@MainActivity, VoiceService::class.java))
                status.text = "سرویس دستیار خاموش شد."
            }
        }
        layout.addView(status)
        layout.addView(start)
        layout.addView(stop)
        setContentView(layout)
    }

    private fun requestPermissionsAndStart() {
        val permissions = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= 33) {
            permissions += Manifest.permission.POST_NOTIFICATIONS
        }
        val missing = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missing.toTypedArray(), REQUEST_PERMISSIONS)
            return
        }
        ContextCompat.startForegroundService(
            this,
            Intent(this, VoiceService::class.java)
        )
        status.text = "سرویس پایه روشن شد؛ تشخیص کلمه بیدارباش هنوز پیاده‌سازی نشده است."
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_PERMISSIONS &&
            grantResults.isNotEmpty() &&
            grantResults.all { it == PackageManager.PERMISSION_GRANTED }
        ) {
            requestPermissionsAndStart()
        } else if (requestCode == REQUEST_PERMISSIONS) {
            status.text = "برای روشن کردن سرویس، مجوز میکروفون و اعلان لازم است."
        }
    }

    companion object {
        private const val REQUEST_PERMISSIONS = 410
    }
}
