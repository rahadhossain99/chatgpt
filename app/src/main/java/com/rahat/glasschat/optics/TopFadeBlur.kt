package com.rahat.glasschat.optics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun TopFadeBlur(
    modifier: Modifier = Modifier,
    height: Dp = 88.dp,
    surfaceColor: Color = LocalAppleColors.current.background,
    scrollProgress: Float = 1f
) {
    val p = scrollProgress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.verticalGradient(
                    0.00f to surfaceColor.copy(alpha = 0.94f * p.coerceAtLeast(0.75f)),
                    0.42f to surfaceColor.copy(alpha = 0.72f * p.coerceAtLeast(0.50f)),
                    0.75f to surfaceColor.copy(alpha = 0.28f * p),
                    1.00f to Color.Transparent
                )
            )
    )
}

@Composable
fun BottomFadeBlur(
    modifier: Modifier = Modifier,
    height: Dp = 96.dp,
    surfaceColor: Color = LocalAppleColors.current.background
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.verticalGradient(
                    0.00f to Color.Transparent,
                    0.35f to surfaceColor.copy(alpha = 0.45f),
                    0.72f to surfaceColor.copy(alpha = 0.86f),
                    1.00f to surfaceColor.copy(alpha = 0.98f)
                )
            )
    )
}
