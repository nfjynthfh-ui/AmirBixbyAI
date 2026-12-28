package ai.amirbixby.battery

import org.junit.Assert.*
import org.junit.Test

class BatteryAlertPolicyTest {
    @Test fun alertsOnceAtNinetyPercentOrMore() {
        val policy = BatteryAlertPolicy()
        assertFalse(policy.shouldSpeak(BatterySnapshot(89, true)))
        assertTrue(policy.shouldSpeak(BatterySnapshot(90, true)))
        assertFalse(policy.shouldSpeak(BatterySnapshot(100, true)))
    }

    @Test fun unpluggingResetsTheAlert() {
        val policy = BatteryAlertPolicy()
        assertTrue(policy.shouldSpeak(BatterySnapshot(95, true)))
        assertFalse(policy.shouldSpeak(BatterySnapshot(40, false)))
        assertTrue(policy.shouldSpeak(BatterySnapshot(90, true)))
    }

    @Test fun persistedAlertStatePreventsDuplicateAfterRestart() {
        val restarted = BatteryAlertPolicy(initiallyAlerted = true)
        assertFalse(restarted.shouldSpeak(BatterySnapshot(98, true)))
    }
}
