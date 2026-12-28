package ai.amirbixby.core

import org.junit.Assert.*
import org.junit.Test

class WakePhraseParserTest {
    @Test fun acceptsEnglishWakePhraseAtStart() {
        val result = WakePhraseParser.parse("Bixby, open Minecraft")
        assertTrue(result.activated)
        assertEquals("open Minecraft", result.command)
    }

    @Test fun acceptsPersianWakePhraseAtStart() {
        val result = WakePhraseParser.parse("بیکس‌بی لطفاً چراغ‌قوه را روشن کن")
        assertTrue(result.activated)
        assertEquals("لطفاً چراغ‌قوه را روشن کن", result.command)
    }

    @Test fun rejectsWakePhraseInMiddle() {
        assertFalse(WakePhraseParser.parse("لطفاً Bixby چراغ را روشن کن").activated)
    }

    @Test fun rejectsSpeechWithoutWakePhrase() {
        assertFalse(WakePhraseParser.parse("سلام، حالت چطوره؟").activated)
    }
}
