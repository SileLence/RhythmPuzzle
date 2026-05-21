package dv.trunov.rhythmpuzzle.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dv.trunov.rhythmpuzzle.audio.MidiPianoPlayer
import dv.trunov.rhythmpuzzle.model.Note
import dv.trunov.rhythmpuzzle.model.PlacedNote
import dv.trunov.rhythmpuzzle.model.createLevels
import dv.trunov.rhythmpuzzle.model.russianNoteName
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private const val NOTE_BUTTONS_PER_ROW = 4
private const val MELODY_SPEED_MULTIPLIER = 1.5
private const val MIN_MELODY_NOTE_MS = 90L
private const val MELODY_NOTE_GAP_MS = 40L
private const val DEFAULT_MESSAGE = "Собери такт нужной длительности"
private const val SUCCESS_MESSAGE = "Все верно"

@Composable
fun RhythmPuzzleApp() {
    val piano = remember { MidiPianoPlayer() }
    DisposableEffect(Unit) {
        piano.initAsync()
        onDispose { piano.close() }
    }

    val levels = remember { createLevels() }
    var levelIndex by remember { mutableIntStateOf(0) }

    var hasStarted by remember { mutableStateOf(false) }
    if (!hasStarted) {
        StartScreen(
            onStart = { hasStarted = true },
            onExit = { kotlin.system.exitProcess(0) },
            levelsCount = levels.size,
            selectedLevelIndex = levelIndex,
            onSelectLevel = { levelIndex = it }
        )
        return
    }

    val currentLevel = levels[levelIndex]
    val levelOptions = currentLevel.options

    var showLevelCompleteDialog by remember { mutableStateOf(false) }
    var showGameCompleteDialog by remember { mutableStateOf(false) }

    val placedNotes = remember(levelIndex) { mutableStateListOf<PlacedNote>() }
    var message by remember(levelIndex) { mutableStateOf(DEFAULT_MESSAGE) }

    val placedNotesList = placedNotes.toList()
    val selectedOptionIndexes = placedNotesList.map { it.optionIndex }.toSet()
    val usedUnits = placedNotesList.sumOf { it.note.value.units }
    val targetUnits = currentLevel.signature.targetUnits

    LaunchedEffect(showLevelCompleteDialog, levelIndex) {
        if (showLevelCompleteDialog) {
            playMelody(placedNotesList.map { it.note }, piano)
        }
    }
    LaunchedEffect(showGameCompleteDialog, levelIndex) {
        if (showGameCompleteDialog) {
            playMelody(placedNotesList.map { it.note }, piano)
        }
    }

    if (showLevelCompleteDialog) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Уровень пройден") },
            text = { Text("Все верно! Готов(а) перейти к следующему уровню?") },
            confirmButton = {
                Button(onClick = {
                    levelIndex += 1
                    showLevelCompleteDialog = false
                }) {
                    Text("Следующий уровень")
                }
            },
            dismissButton = {
                Button(onClick = {
                    placedNotes.clear()
                    message = DEFAULT_MESSAGE
                    showLevelCompleteDialog = false
                }) {
                    Text("Сыграть ещё раз")
                }
            }
        )
    }

    if (showGameCompleteDialog) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Игра завершена") },
            text = { Text("Все уровни пройдены верно.") },
            confirmButton = {
                Button(onClick = {
                    levelIndex = 0
                    showGameCompleteDialog = false
                }) {
                    Text("Начать заново")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        placedNotes.clear()
                        message = DEFAULT_MESSAGE
                        showGameCompleteDialog = false
                    }) {
                        Text("Сыграть ещё раз")
                    }
                    Button(onClick = { kotlin.system.exitProcess(0) }) {
                        Text("Выход")
                    }
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(UiTokens.backgroundBrush)
            .padding(UiTokens.contentPadding)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Уровень ${levelIndex + 1}",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = UiTokens.levelTitle
        )

        Text(
            text = currentLevel.signature.toString(),
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = UiTokens.meterTitle
        )

        Card(
            shape = RoundedCornerShape(18.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFBFF)),
            modifier = Modifier.fillMaxWidth()
        ) {
            StaffView(notes = placedNotesList.map { it.note })
        }

        Text(text = message, color = UiTokens.bodyText)

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            maxItemsInEachRow = minOf(levelOptions.size, NOTE_BUTTONS_PER_ROW),
            horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            levelOptions.forEachIndexed { optionIndex, note ->
                NoteOptionButton(
                    note = note,
                    isSelected = optionIndex in selectedOptionIndexes,
                    onPress = {
                        if (optionIndex in selectedOptionIndexes) {
                            placedNotes.removeAll { it.optionIndex == optionIndex }
                        } else {
                            placedNotes += PlacedNote(optionIndex, note)
                            note.playSound(piano)
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.size(4.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = {
                    placedNotes.clear()
                    message = DEFAULT_MESSAGE
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = UiTokens.primaryAction,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp, pressedElevation = 2.dp)
            ) {
                Text("Сброс")
            }

            Button(
                onClick = {
                    message = when {
                        usedUnits < targetUnits -> "Такт ещё не заполнен"
                        usedUnits > targetUnits -> "Слишком длинный такт"
                        levelIndex < levels.lastIndex -> {
                            showLevelCompleteDialog = true
                            SUCCESS_MESSAGE
                        }
                        else -> {
                            showGameCompleteDialog = true
                            SUCCESS_MESSAGE
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = UiTokens.secondaryAction,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp, pressedElevation = 2.dp)
            ) {
                Text("Проверить")
            }
        }

        Button(
            onClick = {
                hasStarted = false
                showLevelCompleteDialog = false
                showGameCompleteDialog = false
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = UiTokens.exitAction,
                contentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp, pressedElevation = 2.dp)
        ) {
            Text("В меню")
        }
    }
}

@Composable
private fun NoteOptionButton(
    note: Note,
    isSelected: Boolean,
    onPress: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val onPressUpdated by rememberUpdatedState(onPress)
    val isPressed by interactionSource.collectIsPressedAsState()
    val buttonColor by animateColorAsState(
        if (isSelected) UiTokens.noteButtonSelected else UiTokens.noteButtonIdle
    )

    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Press) {
                onPressUpdated()
            }
        }
    }

    Button(
        onClick = {},
        interactionSource = interactionSource,
        modifier = Modifier.size(UiTokens.noteButtonSize),
        shape = RoundedCornerShape(UiTokens.noteButtonCorner),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = if (isPressed) 4.dp else 10.dp,
            pressedElevation = 4.dp
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = buttonColor,
            contentColor = Color(0xFF1A2442)
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            NoteGlyph(note = note, modifier = Modifier.size(UiTokens.noteGlyphSize), showStaffHint = false)
            Text(
                text = russianNoteName(note.midi),
                fontSize = 11.sp,
                color = UiTokens.noteLabel
            )
        }
    }
}

private suspend fun playMelody(notes: List<Note>, piano: MidiPianoPlayer) {
    notes.forEach { note ->
        val scaledDuration = maxOf(MIN_MELODY_NOTE_MS, (note.durationMs / MELODY_SPEED_MULTIPLIER).toLong())
        piano.play(midiNote = note.midi, durationMs = scaledDuration)
        delay((scaledDuration + MELODY_NOTE_GAP_MS).milliseconds)
    }
}
