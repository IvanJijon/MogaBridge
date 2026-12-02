package io.github.ivanjijon.mogabridge

/** High-level link state for the on-screen badge. */
enum class LinkPhase {
    Searching,
    Pairing,
    Connecting,
    Linking,
    GameMode,
    Retrying,

    /** Auto-connect stopped after N failures — user must tap Try again. */
    NeedsAttention,
}

/** Snapshot the UI observes from [MogaLink]. */
data class MogaUiState(
    val statusText: String =
        "Looking for MOGA Pocket…\n\n" +
                "If the LED is off, press PowerA once so it blinks blue.\n\n" +
                "Note: the controller won't appear in your phone's Bluetooth settings — this app connects directly.",
    val phase: LinkPhase = LinkPhase.Searching,
    val controller: MogaState = MogaState(),
)
