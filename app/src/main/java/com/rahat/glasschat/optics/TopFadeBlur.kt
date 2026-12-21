package com.rahat.glasschat.optics

import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * True hardware progressive scroll-edge Gaussian blur + smooth fade scrim.
 * Replays the recorded [backdrop] through RenderEffect.createBlurEffect on API 31+
 * and masks it cleanly via DstIn alpha gradient so scrolling text genuinely melts into blur.
 */
@Composable
fun TopFadeBlur(
    backdrop: LayerBackdropState,
    modifier: Modifier = Modifier,
    height: Dp = 96.dp,
    surfaceColor: Color = LocalAppleColors.current.background,
    config: AppleGlassConfig = LocalAppleGlassConfig.current
) {
    ProgressiveEdgeBlur(
        backdrop = backdrop,
        isTop = true,
        height = height,
        surfaceColor = surfaceColor,
        config = config,
        modifier = modifier
    )
}

@Composable
fun BottomFadeBlur(
    backdrop: LayerBackdropState,
    modifier: Modifier = Modifier,
    height: Dp = 104.dp,
    surfaceColor: Color = LocalAppleColors.current.background,
    config: AppleGlassConfig = LocalAppleGlassConfig.current
) {
    ProgressiveEdgeBlur(
        backdrop = backdrop,
        isTop = false,
        height = height,
        surfaceColor = surfaceColor,
        config = config,
        modifier = modifier
    )
}

@Composable
private fun ProgressiveEdgeBlur(
    backdrop: LayerBackdropState,
    isTop: Boolean,
    height: Dp,
    surfaceColor: Color,
    config: AppleGlassConfig,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val tier = remember(context, config.style) { resolveGlassRenderTier(context, config.style) }
    val blurLayer = rememberGraphicsLayer()
    var selfPositionInWindow by remember { mutableStateOf(Offset.Zero) }

    val maskBrush = remember(isTop) {
        if (isTop) {
            Brush.verticalGradient(
                0.00f to Color.Black,
                0.55f to Color.Black.copy(alpha = 0.85f),
                0.85f to Color.Black.copy(alpha = 0.28f),
                1.00f to Color.Transparent
            )
        } else {
            Brush.verticalGradient(
                0.00f to Color.Transparent,
                0.20f to Color.Black.copy(alpha = 0.30f),
                0.55f to Color.Black.copy(alpha = 0.88f),
                1.00f to Color.Black
            )
        }
    }

    val scrimBrush = remember(isTop, surfaceColor) {
        if (isTop) {
            Brush.verticalGradient(
                0.00f to surfaceColor.copy(alpha = 0.84f),
                0.48f to surfaceColor.copy(alpha = 0.45f),
                1.00f to Color.Transparent
            )
        } else {
            Brush.verticalGradient(
                0.00f to Color.Transparent,
                0.45f to surfaceColor.copy(alpha = 0.42f),
                1.00f to surfaceColor.copy(alpha = 0.88f)
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .onGloballyPositioned { coords ->
                selfPositionInWindow = coords.positionInWindow()
            }
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawBehind {
                if (size.width <= 1f || size.height <= 1f) return@drawBehind
                @Suppress("UNUSED_VARIABLE")
                val tick = backdrop.frameVersion

                val useHardwareBlur =
                    backdrop.hasRecorded &&
                        (tier == GlassRenderTier.LIQUID_AGSL || tier == GlassRenderTier.BLUR_RENDER_EFFECT) &&
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

                if (useHardwareBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val effect = buildScrollBlurRenderEffect(
                        blurRadiusDp = config.scrollBlurRadiusDp,
                        density = density.density
                    )
                    blurLayer.renderEffect = effect.asComposeRenderEffect()
                    val delta = backdrop.originInWindow - selfPositionInWindow
                    blurLayer.record {
                        translate(left = delta.x, top = delta.y) {
                            drawLayer(backdrop.layer)
                        }
                    }
                    drawLayer(blurLayer)
                    drawRect(brush = scrimBrush, size = size)
                    drawRect(brush = maskBrush, size = size, blendMode = BlendMode.DstIn)
                } else {
                    drawRect(brush = scrimBrush, size = size)
                }
            }
    )
}
