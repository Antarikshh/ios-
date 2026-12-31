package com.glasslauncher.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.data.AppInfo
import com.glasslauncher.ui.theme.Motion

val Squircle = RoundedCornerShape(24)

private val LabelStyle = TextStyle(
    color = Color.White,
    fontSize = 11.sp,
    shadow = Shadow(Color.Black.copy(alpha = 0.7f), Offset(0f, 1f), 4f),
)

/** Icon with press-scale. onClick receives the icon bounds for the launch zoom. */
@Composable
fun AppIcon(
    app: AppInfo,
    size: Dp,
    showLabel: Boolean,
    modifier: Modifier = Modifier,
    onClick: (AppInfo, Rect) -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale = animateFloatAsState(if (pressed) 0.86f else 1f, Motion.spec(), label = "press")
    val bounds = remember { mutableStateOf(Rect.Zero) }

    Column(
        modifier = modifier.clickable(interaction, indication = null) { onClick(app, bounds.value) },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            bitmap = app.icon,
            contentDescription = app.label,
            modifier = Modifier
                .size(size)
                .onGloballyPositioned { bounds.value = it.boundsInRoot() }
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                }
                .clip(Squircle),
        )
        if (showLabel) {
            Text(
                text = app.label,
                style = LabelStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp, start = 2.dp, end = 2.dp),
            )
        }
    }
}
