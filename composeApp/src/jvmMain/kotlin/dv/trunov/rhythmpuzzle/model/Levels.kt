package dv.trunov.rhythmpuzzle.model

fun createLevels(): List<Level> {
    return listOf(
        Level(
            signature = TimeSignature(4, 4),
            options = listOf(
                Note(NoteValue.WHOLE, 60)
            )
        ),
        Level(
            signature = TimeSignature(4, 4),
            options = listOf(
                Note(NoteValue.HALF, 64),
                Note(NoteValue.HALF, 67)
            )
        ),
        Level(
            signature = TimeSignature(4, 4),
            options = listOf(
                Note(NoteValue.QUARTER, 62),
                Note(NoteValue.QUARTER, 65),
                Note(NoteValue.QUARTER, 67),
                Note(NoteValue.QUARTER, 69)
            )
        ),
        Level(
            signature = TimeSignature(4, 4),
            options = listOf(
                Note(NoteValue.QUARTER, 60),
                Note(NoteValue.QUARTER, 62),
                Note(NoteValue.EIGHTH, 60),
                Note(NoteValue.EIGHTH, 64),
                Note(NoteValue.EIGHTH, 65),
                Note(NoteValue.EIGHTH, 67)
            )
        ),
        Level(
            signature = TimeSignature(4, 4),
            options = listOf(
                Note(NoteValue.HALF, 60),
                Note(NoteValue.QUARTER, 62),
                Note(NoteValue.EIGHTH, 65),
                Note(NoteValue.EIGHTH, 67),
                Note(NoteValue.SIXTEENTH, 64),
                Note(NoteValue.SIXTEENTH, 69),
                Note(NoteValue.SIXTEENTH, 71),
                Note(NoteValue.SIXTEENTH, 72)
            )
        ),
        Level(
            signature = TimeSignature(4, 4),
            options = listOf(
                Note(NoteValue.SIXTEENTH, 72),
                Note(NoteValue.SIXTEENTH, 69),
                Note(NoteValue.QUARTER, 67),
                Note(NoteValue.QUARTER, 65),
                Note(NoteValue.HALF, 64),
                Note(NoteValue.EIGHTH, 62),
                Note(NoteValue.SIXTEENTH, 60),
                Note(NoteValue.SIXTEENTH, 71)
            )
        )
    )
}
