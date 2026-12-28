package ai.amirbixby.core

import org.junit.Assert.*
import org.junit.Test

class AssistantPrivacyGateTest {
    @Test fun lockedDeviceAllowsOnlyWakeAcknowledgement() {
        assertTrue(AssistantPrivacyGate.isAllowed(DeviceLockState.LOCKED, AssistantAction.WAKE_ACKNOWLEDGEMENT))
        AssistantAction.values().filter { it != AssistantAction.WAKE_ACKNOWLEDGEMENT }
            .forEach { assertFalse(AssistantPrivacyGate.isAllowed(DeviceLockState.LOCKED, it)) }
    }

    @Test fun unlockedDeviceAllowsActions() {
        AssistantAction.values().forEach {
            assertTrue(AssistantPrivacyGate.isAllowed(DeviceLockState.UNLOCKED, it))
        }
    }
}
