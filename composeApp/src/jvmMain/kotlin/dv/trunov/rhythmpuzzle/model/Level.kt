package dv.trunov.rhythmpuzzle.model

data class Level(
    val signature: TimeSignature,
    val options: List<Note> = emptyList()
)
