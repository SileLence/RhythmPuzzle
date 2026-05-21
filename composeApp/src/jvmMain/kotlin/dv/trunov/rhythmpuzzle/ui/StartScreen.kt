package dv.trunov.rhythmpuzzle.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StartScreen(
    onStart: () -> Unit,
    onExit: () -> Unit,
    levelsCount: Int,
    selectedLevelIndex: Int,
    onSelectLevel: (Int) -> Unit
) {
    var showLevelDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(UiTokens.backgroundBrush)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Rhythm Puzzle",
            fontSize = 44.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Button(
            onClick = onStart,
            modifier = Modifier.width(260.dp).height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = UiTokens.primaryAction,
                contentColor = Color.White
            )
        ) {
            Text("Начать игру", fontSize = 20.sp)
        }

        Button(
            onClick = { showLevelDialog = true },
            modifier = Modifier.padding(top = 14.dp).width(260.dp).height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = UiTokens.secondaryAction,
                contentColor = Color.White
            )
        ) {
            Text("Уровень: ${selectedLevelIndex + 1}", fontSize = 20.sp)
        }

        Button(
            onClick = onExit,
            modifier = Modifier.padding(top = 14.dp).width(260.dp).height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = UiTokens.exitAction,
                contentColor = Color.White
            )
        ) {
            Text("Выход", fontSize = 20.sp)
        }
    }

    if (showLevelDialog) {
        AlertDialog(
            onDismissRequest = { showLevelDialog = false },
            title = {
                Text(
                    text = "Выбор уровня",
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    repeat(levelsCount) { index ->
                        Button(
                            onClick = {
                                showLevelDialog = false
                                onSelectLevel(index)
                            },
                            modifier = Modifier.width(220.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (index == selectedLevelIndex) UiTokens.primaryAction else UiTokens.secondaryAction,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Уровень ${index + 1}")
                        }
                    }

                    Button(
                        onClick = { showLevelDialog = false },
                        modifier = Modifier
                            .padding(top = 10.dp)
                            .align(Alignment.CenterHorizontally),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UiTokens.exitAction,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Закрыть")
                    }
                }
            },
            confirmButton = {}
        )
    }
}
