package ai.amirbixby.core

import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceCommandRouterTest {
    @Test fun mapsPersianTorchAndVolumeCommands() {
        assertEquals(LocalCommand.TORCH_ON, VoiceCommandRouter.route("چراغ‌قوه روشن کن"))
        assertEquals(LocalCommand.TORCH_OFF, VoiceCommandRouter.route("فلش خاموش"))
        assertEquals(LocalCommand.VOLUME_UP, VoiceCommandRouter.route("صدای گوشی رو زیاد کن"))
        assertEquals(LocalCommand.VOLUME_DOWN, VoiceCommandRouter.route("صدا رو کم کن"))
    }

    @Test fun unknownCommandsDoNotTriggerActions() {
        assertEquals(LocalCommand.UNKNOWN, VoiceCommandRouter.route("پیام‌های من را بخوان"))
        assertEquals(LocalCommand.UNKNOWN, VoiceCommandRouter.route(""))
    }
}
