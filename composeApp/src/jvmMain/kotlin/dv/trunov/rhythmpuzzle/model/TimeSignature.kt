package dv.trunov.rhythmpuzzle.model

private const val WHOLE_UNITS = 16

data class TimeSignature(
    val top: Int,
    val bottom: Int
) {
    val targetUnits: Int = top * (WHOLE_UNITS / bottom)

    override fun toString(): String = "$top/$bottom"
}
