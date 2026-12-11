package com.korsanhazinesi.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun TreasureChestIcon(
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
    isHighlighted: Boolean = true
) {
    val woodDark = if (isHighlighted) Color(0xFF5D3A1A) else Color(0xFF7A6855)
    val woodLight = if (isHighlighted) Color(0xFF8B5A2B) else Color(0xFF9C8B7A)
    val gold = if (isHighlighted) Color(0xFFFFC107) else Color(0xFFBDB094)
    val goldDark = if (isHighlighted) Color(0xFFB8860B) else Color(0xFF8C806B)

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Sandık gövdesi
        drawRoundRect(
            color = woodDark,
            topLeft = Offset(w * 0.08f, h * 0.36f),
            size = Size(w * 0.84f, h * 0.54f),
            cornerRadius = CornerRadius(w * 0.1f, w * 0.1f)
        )

        // Sandık kapağı
        drawRoundRect(
            color = woodLight,
            topLeft = Offset(w * 0.06f, h * 0.14f),
            size = Size(w * 0.88f, h * 0.30f),
            cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
        )

        // Altın dikey şeritler
        val bandWidth = w * 0.09f
        drawRect(
            color = gold,
            topLeft = Offset(w * 0.22f, h * 0.14f),
            size = Size(bandWidth, h * 0.76f)
        )
        drawRect(
            color = gold,
            topLeft = Offset(w * 0.69f, h * 0.14f),
            size = Size(bandWidth, h * 0.76f)
        )

        // Kapak ayırıcı altın çizgi
        drawLine(
            color = goldDark,
            start = Offset(w * 0.06f, h * 0.44f),
            end = Offset(w * 0.94f, h * 0.44f),
            strokeWidth = h * 0.06f
        )

        // Orta kilit
        drawRoundRect(
            color = gold,
            topLeft = Offset(w * 0.41f, h * 0.37f),
            size = Size(w * 0.18f, h * 0.20f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        drawRoundRect(
            color = goldDark,
            topLeft = Offset(w * 0.41f, h * 0.37f),
            size = Size(w * 0.18f, h * 0.20f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
            style = Stroke(width = w * 0.03f)
        )
    }
}