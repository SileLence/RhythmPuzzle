package dv.trunov.rhythmpuzzle.ui

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object UiTokens {
    val backgroundBrush: Brush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFF5F7FB),
            Color(0xFFECEFF7)
        )
    )

    val primaryAction = Color(0xFF3E5AB5)
    val secondaryAction = Color(0xFF2F4A9E)
    val exitAction = Color(0xFF2F3E68)

    val noteButtonIdle = Color(0xFFFFFFFF)
    val noteButtonSelected = Color(0xFFDCE4FF)

    val levelTitle = Color(0xFF253252)
    val meterTitle = Color(0xFF1B2640)
    val bodyText = Color(0xFF2D3C60)
    val noteLabel = Color(0xFF33466F)

    val contentPadding = 20.dp
    val noteButtonSize = 88.dp
    val noteGlyphSize = 42.dp
    val noteButtonCorner = 10.dp
}
