package dv.trunov.rhythmpuzzle.model

enum class NoteValue(
    val units: Int,
    val playDurationMs: Long
) {
    WHOLE(units = 16, playDurationMs = 1000L),
    HALF(units = 8, playDurationMs = 700L),
    QUARTER(units = 4, playDurationMs = 450L),
    EIGHTH(units = 2, playDurationMs = 280L),
    SIXTEENTH(units = 1, playDurationMs = 180L)
}
