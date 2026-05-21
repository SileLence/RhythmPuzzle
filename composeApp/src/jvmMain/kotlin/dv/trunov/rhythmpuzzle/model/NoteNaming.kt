package dv.trunov.rhythmpuzzle.model

private val RUSSIAN_NOTE_NAMES = mapOf(
    0 to "до",
    1 to "до#",
    2 to "ре",
    3 to "ре#",
    4 to "ми",
    5 to "фа",
    6 to "фа#",
    7 to "соль",
    8 to "соль#",
    9 to "ля",
    10 to "ля#",
    11 to "си"
)

fun russianNoteName(midi: Int): String = RUSSIAN_NOTE_NAMES[midi.mod(12)] ?: "нота"
