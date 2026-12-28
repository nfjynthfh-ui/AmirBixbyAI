package ai.amirbixby.battery

data class BatterySnapshot(val percent: Int, val charging: Boolean)

/**
 * Emits one alert when a charging session reaches 90%.
 * Unplugging resets the session; callers persist hasAlerted between service restarts.
 */
class BatteryAlertPolicy(initiallyAlerted: Boolean = false) {
    var hasAlerted: Boolean = initiallyAlerted
        private set

    fun shouldSpeak(snapshot: BatterySnapshot): Boolean {
        if (!snapshot.charging) {
            hasAlerted = false
            return false
        }
        if (snapshot.percent >= 90 && !hasAlerted) {
            hasAlerted = true
            return true
        }
        return false
    }
}
