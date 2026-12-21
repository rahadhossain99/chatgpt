package com.rahat.glasschat.optics

import android.os.Build
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

@Stable
class LayerBackdropState(
    val layer: GraphicsLayer
) {
    var originInWindow: Offset by mutableStateOf(Offset.Zero)
    var hasRecorded: Boolean by mutableStateOf(false)
}

@Composable
fun rememberLayerBackdropState(): LayerBackdropState {
    val graphicsLayer = rememberGraphicsLayer()
    return remember(graphicsLayer) { LayerBackdropState(graphicsLayer) }
}

fun Modifier.recordBackdrop(state: LayerBackdropState): Modifier = this
    .onGloballyPositioned { coords ->
        state.originInWindow = coords.positionInWindow()
    }
    .drawWithContent {
        state.layer.record {
            this@drawWithContent.drawContent()
        }
        state.hasRecorded = true
        drawLayer(state.layer)
    }

@Composable
fun Modifier.appleLiquidGlass(
    backdrop: LayerBackdropState,
    config: AppleGlassConfig = LocalAppleGlassConfig.current,
    shape: CornerBasedShape = RoundedCornerShape(percent = 50),
    tintColor: Color = LocalAppleColors.current.glassTint,
    frozen: Boolean = false
): Modifier {
    val context = LocalContext.current
    val colors = LocalAppleColors.current
    val density = LocalDensity.current
    val tier = remember(context, config.style) { resolveGlassRenderTier(context, config.style) }
    val samplerLayer = rememberGraphicsLayer()
    var selfPositionInWindow by remember { mutableStateOf(Offset.Zero) }
    var selfSize by remember { mutableStateOf(Size.Zero) }

    val specularBrush = remember(colors.isLight) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (colors.isLight) 0.90f else 0.36f),
                Color.White.copy(alpha = if (colors.isLight) 0.18f else 0.08f),
                Color.White.copy(alpha = if (colors.isLight) 0.45f else 0.18f)
            )
        )
    }
    val outerRimColor = remember(colors.isLight, config.outerRimAlphaLight, config.outerRimAlphaDark) {
        if (colors.isLight) {
            Color.Black.copy(alpha = config.outerRimAlphaLight)
        } else {
            Color.Black.copy(alpha = config.outerRimAlphaDark)
        }
    }

    return this
        .onGloballyPositioned { coords ->
            selfPositionInWindow = coords.positionInWindow()
            selfSize = Size(coords.size.width.toFloat(), coords.size.height.toFloat())
        }
        .clip(shape)
        .drawBehind {
            val w = size.width
            val h = size.height
            if (w <= 1f || h <= 1f) return@drawBehind

            val canUseLiveBackdrop =
                backdrop.hasRecorded &&
                    (tier == GlassRenderTier.LIQUID_AGSL || tier == GlassRenderTier.BLUR_RENDER_EFFECT) &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

            if (canUseLiveBackdrop && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val tl = shape.topStart.toPx(size, density)
                val tr = shape.topEnd.toPx(size, density)
                val br = shape.bottomEnd.toPx(size, density)
                val bl = shape.bottomStart.toPx(size, density)

                if (!frozen) {
                    val effect = buildLiquidGlassRenderEffect(
                        widthPx = w,
                        heightPx = h,
                        topLeftRadiusPx = tl,
                        topRightRadiusPx = tr,
                        bottomRightRadiusPx = br,
                        bottomLeftRadiusPx = bl,
                        density = density.density,
                        config = config,
                        enableRefraction = (tier == GlassRenderTier.LIQUID_AGSL)
                    )
                    samplerLayer.renderEffect = effect.asComposeRenderEffect()
                    val delta = backdrop.originInWindow - selfPositionInWindow
                    samplerLayer.record {
                        translate(left = delta.x, top = delta.y) {
                            drawLayer(backdrop.layer)
                        }
                    }
                }
                drawLayer(samplerLayer)
                drawRect(color = tintColor, size = size)
            } else {
                val fallbackAlpha = if (tier == GlassRenderTier.OPAQUE_ACCESSIBLE) 0.98f else 0.90f
                drawRect(
                    color = colors.surface.copy(alpha = fallbackAlpha),
                    size = size
                )
            }
        }
        .border(width = 1.0.dp, color = outerRimColor, shape = shape)
        .border(width = 0.8.dp, brush = specularBrush, shape = shape)
}
