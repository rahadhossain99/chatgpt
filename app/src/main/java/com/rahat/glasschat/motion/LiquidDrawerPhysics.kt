package com.rahat.glasschat.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Stable
class LiquidDrawerState(
    private val scope: CoroutineScope
) {
    private val animProgress = Animatable(0f)

    val progress: Float
        get() = animProgress.value.coerceIn(0f, 1f)

    val isOpen: Boolean
        get() = animProgress.value > 0.5f

    val backgroundScale: Float
        get() = 1f - (0.06f * progress)

    val backgroundCornerRadius: Dp
        get() = (30f * progress).dp

    fun open(initialVelocityFraction: Float = 0f) {
        scope.launch {
            animProgress.animateTo(
                targetValue = 1f,
                initialVelocity = initialVelocityFraction,
                animationSpec = AppleMotion.smooth(duration = 0.38f, bounce = 0.04f)
            )
        }
    }

    fun close(initialVelocityFraction: Float = 0f) {
        scope.launch {
            animProgress.animateTo(
                targetValue = 0f,
                initialVelocity = initialVelocityFraction,
                animationSpec = AppleMotion.smooth(duration = 0.34f, bounce = 0.0f)
            )
        }
    }

    fun toggle() {
        if (isOpen) close() else open()
    }

    fun dragBy(deltaPx: Float, drawerWidthPx: Float) {
        if (drawerWidthPx <= 1f || !deltaPx.isFinite()) return
        val next = (animProgress.value + deltaPx / drawerWidthPx).coerceIn(0f, 1f)
        scope.launch { animProgress.snapTo(next) }
    }

    fun settle(velocityPxPerSec: Float, drawerWidthPx: Float, thresholdVelocityPx: Float) {
        val safeWidth = drawerWidthPx.coerceAtLeast(1f)
        val normalizedVelocity = (velocityPxPerSec / safeWidth).coerceIn(-6f, 6f)
        val shouldOpen = when {
            velocityPxPerSec > thresholdVelocityPx -> true
            velocityPxPerSec < -thresholdVelocityPx -> false
            else -> animProgress.value > 0.35f
        }
        if (shouldOpen) open(normalizedVelocity) else close(normalizedVelocity)
    }
}

@Composable
fun rememberLiquidDrawerState(): LiquidDrawerState {
    val scope = rememberCoroutineScope()
    return remember(scope) { LiquidDrawerState(scope) }
}

/**
 * Full-screen iOS 26 horizontal swipe gesture for the Liquid Drawer:
 * - Swipe RIGHT anywhere on the screen to smoothly pull open the sidebar (never fights Android's left-edge back gesture!)
 * - Swipe LEFT anywhere when open to smoothly close the sidebar with true VelocityTracker momentum handoff
 * - Never blocks vertical scrolling inside LazyColumn!
 */
fun Modifier.liquidDrawerGestures(
    drawerState: LiquidDrawerState,
    drawerWidthPx: Float,
    thresholdVelocityPx: Float,
    onSnapFeedback: () -> Unit
): Modifier = this.pointerInput(drawerState, drawerWidthPx, thresholdVelocityPx) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val velocityTracker = VelocityTracker()
        velocityTracker.addPosition(down.uptimeMillis, down.position)
        var initialDelta = 0f

        val drag = awaitHorizontalTouchSlopOrCancellation(down.id) { change, over ->
            initialDelta = over
            val movingRight = over > 0f
            val movingLeft = over < 0f
            // Allow swiping right when closed (or mid-open), or swiping left when open
            val shouldCapture = (movingRight && drawerState.progress < 0.99f) ||
                (movingLeft && drawerState.progress > 0.01f)
            if (shouldCapture) {
                change.consume()
            }
        }

        if (drag != null) {
            val movingRight = initialDelta > 0f
            val movingLeft = initialDelta < 0f
            val shouldCapture = (movingRight && drawerState.progress < 0.99f) ||
                (movingLeft && drawerState.progress > 0.01f)

            if (shouldCapture) {
                val wasOpen = drawerState.isOpen
                drawerState.dragBy(initialDelta, drawerWidthPx)
                velocityTracker.addPosition(drag.uptimeMillis, drag.position)

                horizontalDrag(drag.id) { change ->
                    val dx = change.positionChange().x
                    if (dx != 0f) {
                        change.consume()
                        drawerState.dragBy(dx, drawerWidthPx)
                        velocityTracker.addPosition(change.uptimeMillis, change.position)
                    }
                }

                val velocityX = velocityTracker.calculateVelocity().x
                drawerState.settle(velocityX, drawerWidthPx, thresholdVelocityPx)
                val willBeOpen = when {
                    velocityX > thresholdVelocityPx -> true
                    velocityX < -thresholdVelocityPx -> false
                    else -> drawerState.progress > 0.35f
                }
                if (willBeOpen != wasOpen) {
                    onSnapFeedback()
                }
            }
        }
    }
}
