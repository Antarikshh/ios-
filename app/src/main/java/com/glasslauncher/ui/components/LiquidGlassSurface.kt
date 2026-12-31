package com.glasslauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

private val Tint = Brush.verticalGradient(
    listOf(Color.White.copy(alpha = 0.26f), Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.06f))
)
private val Rim = Brush.verticalGradient(
    listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.30f))
)

/** Glass look made from gradients only, so it costs no per-frame blur. */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    scrim: Float = 0.22f,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color.Black.copy(alpha = scrim))
            .background(Tint)
            .border(1.dp, Rim, shape),
        content = content,
    )
}
