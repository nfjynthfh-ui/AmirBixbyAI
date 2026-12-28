package ai.amirbixby.core

enum class DeviceLockState { LOCKED, UNLOCKED }

enum class AssistantAction {
    WAKE_ACKNOWLEDGEMENT,
    GENERAL_ANSWER,
    DEVICE_CONTROL,
    PERSONAL_DATA,
    SEND_MESSAGE,
    PLACE_CALL
}

/** Locked mode is intentionally restricted to the wake acknowledgement only. */
object AssistantPrivacyGate {
    fun isAllowed(lockState: DeviceLockState, action: AssistantAction): Boolean =
        lockState == DeviceLockState.UNLOCKED ||
            action == AssistantAction.WAKE_ACKNOWLEDGEMENT
}
