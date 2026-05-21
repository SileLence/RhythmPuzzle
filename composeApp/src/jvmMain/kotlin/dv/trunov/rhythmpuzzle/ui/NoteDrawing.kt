package dv.trunov.rhythmpuzzle.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import dv.trunov.rhythmpuzzle.model.Note
import dv.trunov.rhythmpuzzle.model.NoteValue
import kotlin.math.min

@Composable
fun StaffView(notes: List<Note>) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .border(1.dp, Color(0xFFBDBDBD))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val lineGap = size.height / 8f
            val staffTop = lineGap * 1.5f
            val lineColor = Color(0xFF5E5E5E)

            repeat(5) { index ->
                val y = staffTop + index * lineGap
                drawLine(
                    color = lineColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.8f
                )
            }

            if (notes.isEmpty()) return@Canvas

            val startX = 20f
            val spacing = lineGap * 2.8f

            notes.forEachIndexed { idx, note ->
                val x = startX + spacing * idx
                val y = staffYForMidiInCMajor(note.midi, staffTop, lineGap)
                drawNote(this, note.value, x, y, lineGap)
                drawLedgerLines(this, x, y, lineGap, note.midi)
            }
        }
    }
}

@Composable
fun NoteGlyph(note: Note, modifier: Modifier, showStaffHint: Boolean) {
    Canvas(modifier = modifier) {
        if (showStaffHint) {
            repeat(2) { i ->
                val y = size.height * (0.35f + i * 0.25f)
                drawLine(
                    color = Color(0xFFB0B0B0),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.2f
                )
            }
        }
        val x = size.width * 0.45f
        val y = size.height * 0.62f
        drawNote(this, note.image, x, y, min(size.height, size.width) / 4.8f)
    }
}

private fun drawNote(scope: DrawScope, value: NoteValue, x: Float, y: Float, lineGap: Float) = with(scope) {
    val headW = lineGap * 1.15f
    val headH = lineGap * 0.8f
    val headTopLeft = Offset(x - headW / 2f, y - headH / 2f)
    val headFill = value != NoteValue.WHOLE && value != NoteValue.HALF

    if (headFill) {
        drawOval(color = Color(0xFF1F1F1F), topLeft = headTopLeft, size = Size(headW, headH))
    } else {
        drawOval(
            color = Color(0xFF1F1F1F),
            topLeft = headTopLeft,
            size = Size(headW, headH),
            style = Stroke(width = 2.2f)
        )
    }

    if (value == NoteValue.WHOLE) return@with

    val stemX = x + headW / 2f - 1f
    val stemTop = y - lineGap * 3.2f
    val stemBottom = y
    drawLine(
        color = Color(0xFF1F1F1F),
        start = Offset(stemX, stemBottom),
        end = Offset(stemX, stemTop),
        strokeWidth = 2f
    )

    when (value) {
        NoteValue.EIGHTH -> drawFlag(this, stemX, stemTop, lineGap, 1)
        NoteValue.SIXTEENTH -> drawFlag(this, stemX, stemTop, lineGap, 2)
        else -> Unit
    }
}

private fun drawFlag(scope: DrawScope, stemX: Float, stemTop: Float, lineGap: Float, count: Int) = with(scope) {
    repeat(count) { idx ->
        val y = stemTop + idx * (lineGap * 0.8f)
        drawLine(
            color = Color(0xFF1F1F1F),
            start = Offset(stemX, y),
            end = Offset(stemX + lineGap * 1.25f, y + lineGap * 0.55f),
            strokeWidth = 2f
        )
    }
}

private fun staffYForMidiInCMajor(midi: Int, staffTop: Float, lineGap: Float): Float {
    val bottomLineY = staffTop + 4f * lineGap // E4 for treble clef
    val stepFromE4 = diatonicStepFromE4(midi)
    return bottomLineY - stepFromE4 * (lineGap / 2f)
}

private fun diatonicStepFromE4(midi: Int): Int {
    // C major mapping: only white keys have fixed staff positions.
    val cMajorOffsets = intArrayOf(0, 2, 4, 5, 7, 9, 11) // C D E F G A B
    val octave = midi / 12 - 1
    val noteClass = midi % 12

    val degree = cMajorOffsets.indexOf(noteClass).let { if (it == -1) nearestCMajorDegree(noteClass) else it }
    val cMajorIndex = octave * 7 + degree

    val e4Octave = 4
    val e4Degree = 2 // E
    val e4Index = e4Octave * 7 + e4Degree
    return cMajorIndex - e4Index
}

private fun nearestCMajorDegree(noteClass: Int): Int {
    val cMajorOffsets = intArrayOf(0, 2, 4, 5, 7, 9, 11)
    var bestIndex = 0
    var bestDistance = Int.MAX_VALUE
    cMajorOffsets.forEachIndexed { index, offset ->
        val distance = kotlin.math.abs(offset - noteClass)
        if (distance < bestDistance) {
            bestDistance = distance
            bestIndex = index
        }
    }
    return bestIndex
}

private fun drawLedgerLines(scope: DrawScope, x: Float, y: Float, lineGap: Float, midi: Int) = with(scope) {
    val step = diatonicStepFromE4(midi)
    val bottomLineStep = 0
    val topLineStep = 8
    val ledgerHalf = lineGap * 0.62f

    if (step < bottomLineStep) {
        var s = -2
        while (s >= step) {
            val ly = yForStep(s, y, step, lineGap)
            drawLine(
                color = Color(0xFF1F1F1F),
                start = Offset(x - ledgerHalf, ly),
                end = Offset(x + ledgerHalf, ly),
                strokeWidth = 1.8f
            )
            s -= 2
        }
    } else if (step > topLineStep) {
        var s = 10
        while (s <= step) {
            val ly = yForStep(s, y, step, lineGap)
            drawLine(
                color = Color(0xFF1F1F1F),
                start = Offset(x - ledgerHalf, ly),
                end = Offset(x + ledgerHalf, ly),
                strokeWidth = 1.8f
            )
            s += 2
        }
    }
}

private fun yForStep(targetStep: Int, noteY: Float, noteStep: Int, lineGap: Float): Float {
    val delta = targetStep - noteStep
    return noteY - delta * (lineGap / 2f)
}
