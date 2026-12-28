package ai.amirbixby.device

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager

/**
 * Small, permission-gated bridge to Android APIs.
 * Call only after an explicit user action or a confirmed assistant command.
 */
class DeviceActionController(context: Context) {
    private val appContext = context.applicationContext
    private val cameraManager = appContext.getSystemService(CameraManager::class.java)
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    fun setTorch(enabled: Boolean): Result<Unit> = runCatching {
        val cameraId = cameraManager.cameraIdList.firstOrNull { id ->
            cameraManager.getCameraCharacteristics(id)
                .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        } ?: error("چراغ‌قوه در این گوشی پیدا نشد.")
        cameraManager.setTorchMode(cameraId, enabled)
    }

    fun adjustMediaVolume(raise: Boolean): Result<Unit> = runCatching {
        audioManager.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            if (raise) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER,
            AudioManager.FLAG_SHOW_UI
        )
    }
}
