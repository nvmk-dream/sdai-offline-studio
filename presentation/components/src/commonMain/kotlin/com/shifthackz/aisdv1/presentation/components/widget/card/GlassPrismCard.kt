package com.shifthackz.aisdv1.presentation.components.widget.card

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Frosted prism glass card designed to float transparently over the sunset butterfly background
 * while maintaining high text legibility and crisp crystalline edge highlights.
 */
@Composable
fun GlassPrismCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    contentPadding: PaddingValues = PaddingValues(14.dp),
    tintTop: Color = Color(0xFF281D3A).copy(alpha = 0.50f),
    tintBottom: Color = Color(0xFF141022).copy(alpha = 0.40f),
    highlightAccent: Color = Color(0xFFF3B8FF),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.56f),
            highlightAccent.copy(alpha = 0.24f),
            Color(0xFFFFCBA4).copy(alpha = 0.42f),
        ),
    )
    val fillBrush = Brush.verticalGradient(
        colors = listOf(tintTop, tintBottom),
    )
    val baseModifier = modifier
        .fillMaxWidth()
        .clip(shape)
        .background(fillBrush)
        .border(BorderStroke(1.1.dp, borderBrush), shape)
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }

    Box(modifier = baseModifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun GlassPrismPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = Color(0xFFE8A4FF),
    minHeight: Dp = 36.dp,
) {
    val shape = RoundedCornerShape(50)
    val bgBrush = if (selected) {
        Brush.horizontalGradient(
            listOf(
                accentColor.copy(alpha = 0.42f),
                Color(0xFFFFB899).copy(alpha = 0.30f),
            ),
        )
    } else {
        Brush.horizontalGradient(
            listOf(
                Color.White.copy(alpha = 0.14f),
                Color.White.copy(alpha = 0.08f),
            ),
        )
    }
    val borderColor = if (selected) {
        Color.White.copy(alpha = 0.72f)
    } else {
        Color.White.copy(alpha = 0.24f)
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(bgBrush)
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 8.dp),
    ) {
        androidx.compose.material3.Text(
            text = label,
            color = if (selected) Color.White else Color(0xFFF3ECFF),
            style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
            maxLines = 1,
        )
    }
}
