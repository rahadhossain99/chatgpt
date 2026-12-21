package com.rahat.glasschat.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.launch
import kotlin.math.abs

fun iosRubberBand(x: Float, d: Float, c: Float = 0.55f): Float {
    if (!x.isFinite() || !d.isFinite() || !c.isFinite() || d <= 0f || c <= 0f) return 0f
    val absX = abs(x)
    val denominator = d + c * absX
    if (!denominator.isFinite() || denominator <= 0f) return 0f
    val mag = (absX * d * c) / denominator
    return if (!mag.isFinite()) 0f else if (x < 0f) -mag else mag
}

@Composable
fun AppleRubberBandContainer(
    modifier: Modifier = Modifier,
    resistance: Float = 0.55f,
    onScrollOffsetChange: ((Float) -> Unit)? = null,
    onScrollingChange: ((Boolean) -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val scope = rememberCoroutineScope()
    val visualOffset = remember { Animatable(0f) }
    var viewportHeight by remember { mutableFloatStateOf(0f) }
    var cumulativeOffset by remember { mutableFloatStateOf(0f) }

    val connection = remember(resistance) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (consumed.y != 0f) {
                    cumulativeOffset = (cumulativeOffset - consumed.y).coerceAtLeast(0f)
                    onScrollOffsetChange?.invoke(cumulativeOffset)
                    onScrollingChange?.invoke(true)
                }
                if (source == NestedScrollSource.UserInput && available.y != 0f && viewportHeight > 0f) {
                    val damped = iosRubberBand(visualOffset.value + available.y, viewportHeight, resistance)
                    scope.launch { visualOffset.snapTo(damped) }
                    onScrollingChange?.invoke(true)
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                visualOffset.animateTo(0f, animationSpec = AppleMotion.smooth())
                onScrollingChange?.invoke(false)
                return Velocity.Zero
            }
        }
    }

    Box(
        modifier = modifier
            .onSizeChanged { viewportHeight = it.height.toFloat().coerceAtLeast(1f) }
            .nestedScroll(connection)
            .graphicsLayer { translationY = visualOffset.value },
        content = content
    )
}
