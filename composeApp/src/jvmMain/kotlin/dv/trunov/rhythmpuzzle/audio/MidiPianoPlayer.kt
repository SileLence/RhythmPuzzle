package dv.trunov.rhythmpuzzle.audio

import javax.sound.midi.MidiChannel
import javax.sound.midi.MidiSystem
import javax.sound.midi.Synthesizer
import kotlin.concurrent.thread

class MidiPianoPlayer {
    @Volatile
    private var initialized = false

    @Volatile
    private var initializing = false

    private var synthesizer: Synthesizer? = null
    private var channel: MidiChannel? = null

    fun initAsync() {
        if (initialized || initializing) return
        initializing = true
        thread(isDaemon = true) {
            initBlocking()
        }
    }

    private fun initBlocking() {
        if (initialized) return
        runCatching {
            val synth = MidiSystem.getSynthesizer()
            synth.open()
            val channels = synth.channels
            channels[0].programChange(0)
            synthesizer = synth
            channel = channels[0]
            initialized = true
            initializing = false
        }.onFailure {
            initializing = false
        }
    }

    fun play(midiNote: Int, durationMs: Long) {
        if (!initialized) initAsync()
        val currentChannel = channel ?: return
        thread(isDaemon = true) {
            runCatching {
                currentChannel.noteOn(midiNote, 90)
                Thread.sleep(durationMs)
                currentChannel.noteOff(midiNote)
            }
        }
    }

    fun close() {
        runCatching { synthesizer?.close() }
    }
}
