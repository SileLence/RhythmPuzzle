package dv.trunov.rhythmpuzzle.model

import dv.trunov.rhythmpuzzle.audio.MidiPianoPlayer

data class Note(
    val value: NoteValue,
    val midi: Int,
    val image: NoteValue = value
) {
    val durationMs: Long = value.playDurationMs

    fun playSound(player: MidiPianoPlayer) {
        player.play(midiNote = midi, durationMs = durationMs)
    }
}
