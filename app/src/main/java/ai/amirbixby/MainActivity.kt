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

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants[Manifest.permission.RECORD_AUDIO] == true) {
            startAssistant()
        } else {
            status.text = "برای روشن کردن دستیار، مجوز میکروفون لازم است."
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
            text = "Amir Bixby AI\nهشدار شارژ در ۹۰٪ هنگام فعال بودن سرویس آماده است."
        }
        val start = Button(this).apply {
            text = "روشن کردن دستیار"
            setOnClickListener { requestPermissionsAndStart() }
        }
        val stop = Button(this).apply {
            text = "خاموش کردن دستیار"
            setOnClickListener {
                stopService(Intent(this@MainActivity, VoiceService::class.java))
                status.text = "دستیار خاموش شد."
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
            permissionLauncher.launch(missing.toTypedArray())
        } else {
            startAssistant()
        }
    }

    private fun startAssistant() {
        ContextCompat.startForegroundService(
            this,
            Intent(this, VoiceService::class.java)
        )
        status.text = "دستیار روشن شد. هشدار شارژ ۹۰٪ فعال است؛ شنود کلمه بیدارباش هنوز در حال توسعه است."
    }
}
