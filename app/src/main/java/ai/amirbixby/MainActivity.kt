package ai.amirbixby

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import ai.amirbixby.core.LocalCommand
import ai.amirbixby.core.VoiceCommandRouter
import ai.amirbixby.core.WakePhraseParser
import ai.amirbixby.device.DeviceActionController
import java.util.Locale

/**
 * User-started Persian voice control. Continuous background hotword listening
 * is intentionally not claimed or enabled in this build.
 */
class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private lateinit var status: TextView
    private lateinit var deviceActions: DeviceActionController
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingTorch: Boolean? = null

    private val speechLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        val transcript = matches?.firstOrNull().orEmpty()
        if (transcript.isBlank()) {
            respond("صدایی دریافت نکردم.")
            return@registerForActivityResult
        }
        handleTranscript(transcript)
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        startBatteryMonitor()
        status.text = if (granted || Build.VERSION.SDK_INT < 33) {
            "سرویس هشدار شارژ فعال شد."
        } else {
            "سرویس فعال شد؛ مجوز اعلان را هم از تنظیمات روشن کن."
        }
    }

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val requested = pendingTorch
        pendingTorch = null
        if (granted && requested != null) setTorch(requested)
        else if (!granted) respond("برای چراغ‌قوه باید مجوز دوربین را بدهی.")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        deviceActions = DeviceActionController(this)
        tts = TextToSpeech(this, this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 56, 40, 40)
        }
        status = TextView(this).apply {
            textSize = 18f
            text = "Amir Bixby AI\nبرای فرمان صوتی، دکمه را بزن و جمله را با «بیکس‌بی» شروع کن."
        }
        val voice = Button(this).apply {
            text = "🎙 گفتن فرمان با بیکس‌بی"
            setOnClickListener { startVoiceInput() }
        }
        val start = Button(this).apply {
            text = "فعال‌سازی هشدار شارژ"
            setOnClickListener { requestNotificationPermissionAndStart() }
        }
        val torchOn = Button(this).apply {
            text = "روشن کردن چراغ‌قوه"
            setOnClickListener { requestTorchPermissionIfNeeded(true) }
        }
        val torchOff = Button(this).apply {
            text = "خاموش کردن چراغ‌قوه"
            setOnClickListener { requestTorchPermissionIfNeeded(false) }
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
                respond("سرویس هشدار شارژ خاموش شد.")
            }
        }
        listOf(status, voice, start, torchOn, torchOff, volumeUp, volumeDown, stop).forEach(layout::addView)
        setContentView(layout)
    }

    private fun startVoiceInput() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            respond("سرویس تشخیص گفتار روی گوشی در دسترس نیست.")
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "fa-IR")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "اول بگو بیکس‌بی و بعد فرمانت را بگو")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        runCatching { speechLauncher.launch(intent) }
            .onFailure { respond("باز کردن تشخیص گفتار ممکن نشد.") }
    }

    private fun handleTranscript(transcript: String) {
        val parsed = WakePhraseParser.parse(transcript)
        if (!parsed.activated) {
            status.text = "فرمان نادیده گرفته شد؛ جمله باید با «بیکس‌بی» شروع شود."
            return
        }
        when (VoiceCommandRouter.route(parsed.command)) {
            LocalCommand.TORCH_ON -> requestTorchPermissionIfNeeded(true)
            LocalCommand.TORCH_OFF -> requestTorchPermissionIfNeeded(false)
            LocalCommand.VOLUME_UP ->
                runDeviceAction(deviceActions.adjustMediaVolume(true), "صدای رسانه زیاد شد.")
            LocalCommand.VOLUME_DOWN ->
                runDeviceAction(deviceActions.adjustMediaVolume(false), "صدای رسانه کم شد.")
            LocalCommand.OPEN_APP -> openRequestedApp(parsed.command)
            LocalCommand.OPEN_SETTINGS -> {
                startActivity(Intent(Settings.ACTION_SETTINGS))
                respond("تنظیمات گوشی را باز کردم.")
            }
            LocalCommand.UNKNOWN -> respond("این فرمان را هنوز بلد نیستم.")
        }
    }


    private fun openRequestedApp(command: String) {
        val normalized = command.trim().replace('ي', 'ی').replace('ك', 'ک')
        val appName = Regex("""^(.+?)\\s*(?:رو|را)?\\s*باز\\s*کن$""", RegexOption.IGNORE_CASE)
            .find(normalized)?.groupValues?.get(1)?.trim()
            ?: Regex("""^open\\s+(.+)$""", RegexOption.IGNORE_CASE)
                .find(normalized)?.groupValues?.get(1)?.trim()
        if (appName.isNullOrBlank()) {
            respond("اسم برنامه را متوجه نشدم. بگو مثلاً بیکس‌بی، ماینکرفت رو باز کن.")
            return
        }
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(launcherIntent, 0)
        fun clean(value: String) = value.lowercase()
            .replace('ي', 'ی').replace('ك', 'ک')
            .replace(Regex("""[\\s‌_\\-]+"""), "")
        val target = clean(appName)
        val match = apps.firstOrNull { clean(it.loadLabel(packageManager).toString()) == target }
            ?: apps.firstOrNull { clean(it.loadLabel(packageManager).toString()).startsWith(target) }
            ?: apps.firstOrNull { clean(it.loadLabel(packageManager).toString()).contains(target) }
        if (match == null) {
            respond("برنامهٔ " + appName + " را در فهرست برنامه‌های قابل اجرا پیدا نکردم.")
            return
        }
        val launchIntent = packageManager.getLaunchIntentForPackage(match.activityInfo.packageName)
        if (launchIntent == null) {
            respond("این برنامه از راه معمول اندروید قابل اجرا نیست.")
            return
        }
        respond(match.loadLabel(packageManager).toString() + " را باز می‌کنم.")
        runCatching { startActivity(launchIntent) }
            .onFailure { respond("باز کردن برنامه ممکن نشد.") }
    }

    private fun requestNotificationPermissionAndStart() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            startBatteryMonitor()
            respond("هشدار شارژ فعال شد.")
        }
    }

    private fun startBatteryMonitor() {
        ContextCompat.startForegroundService(this, Intent(this, VoiceService::class.java))
    }

    private fun requestTorchPermissionIfNeeded(enabled: Boolean) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            setTorch(enabled)
        } else {
            pendingTorch = enabled
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun setTorch(enabled: Boolean) {
        runDeviceAction(
            deviceActions.setTorch(enabled),
            if (enabled) "چراغ‌قوه روشن شد." else "چراغ‌قوه خاموش شد."
        )
    }

    private fun runDeviceAction(result: Result<Unit>, successMessage: String) {
        result.fold(
            onSuccess = { respond(successMessage) },
            onFailure = { respond("انجام نشد: ${it.message ?: "خطای نامشخص"}") }
        )
    }

    private fun respond(message: String) {
        status.text = message
        if (ttsReady) tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "amir-response")
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("fa", "IR"))
            ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                result != TextToSpeech.LANG_NOT_SUPPORTED
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }
}
