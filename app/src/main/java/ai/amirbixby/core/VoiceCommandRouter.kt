package ai.amirbixby.core

enum class LocalCommand {
    TORCH_ON, TORCH_OFF, VOLUME_UP, VOLUME_DOWN, OPEN_SETTINGS, UNKNOWN
}

/** Maps explicit, wake-prefixed Persian/English requests to a small allow-list. */
object VoiceCommandRouter {
    fun route(command: String): LocalCommand {
        val value = command.trim().lowercase()
            .replace('ي', 'ی')
            .replace('ك', 'ک')
        if (value.isBlank()) return LocalCommand.UNKNOWN

        return when {
            listOf("چراغ قوه روشن", "چراغ‌قوه روشن", "فلش روشن", "flashlight on", "torch on")
                .any(value::contains) -> LocalCommand.TORCH_ON
            listOf("چراغ قوه خاموش", "چراغ‌قوه خاموش", "فلش خاموش", "flashlight off", "torch off")
                .any(value::contains) -> LocalCommand.TORCH_OFF
            listOf("صدا رو زیاد", "صدای گوشی رو زیاد", "volume up", "صدای رسانه رو زیاد")
                .any(value::contains) -> LocalCommand.VOLUME_UP
            listOf("صدا رو کم", "صدای گوشی رو کم", "volume down", "صدای رسانه رو کم")
                .any(value::contains) -> LocalCommand.VOLUME_DOWN
            listOf("تنظیمات رو باز", "باز کن تنظیمات", "open settings")
                .any(value::contains) -> LocalCommand.OPEN_SETTINGS
            Regex("""^.+?\\s*(?:رو|را)?\\s*باز\\s*کن$""").matches(value) ||
                Regex("""^open\\s+.+$""", RegexOption.IGNORE_CASE).matches(value) -> LocalCommand.OPEN_APP
            else -> LocalCommand.UNKNOWN
        }
    }
}
